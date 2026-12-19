package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import com.zhanxu.cloud.R;
import com.zhanxu.cloud.net.Api;
import com.zhanxu.cloud.util.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 编辑应用：积分售价、限购次数、付费链接与购买说明 */
public class DevEditActivity extends Activity {

    private String appId = "";
    private TextView tvApp, tvCodes;
    private CheckBox cbPointBuy, cbPayBuy;
    private EditText etPoints, etLimit, etPayLink, etPayNote;
    private final ExecutorService es = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev_edit);
        appId = getIntent().getStringExtra("id");
        if (appId == null) appId = "";
        tvApp = findViewById(R.id.tvApp);
        tvCodes = findViewById(R.id.tvCodes);
        cbPointBuy = findViewById(R.id.cbPointBuy);
        cbPayBuy = findViewById(R.id.cbPayBuy);
        etPoints = findViewById(R.id.etPoints);
        etLimit = findViewById(R.id.etLimit);
        etPayLink = findViewById(R.id.etPayLink);
        etPayNote = findViewById(R.id.etPayNote);
        findViewById(R.id.btnSave).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });
        load();
    }

    private void load() {
        es.execute(new Runnable() {
            public void run() {
                Api.GhFile f = Api.ghRead(Api.DEV_RECORDS);
                final JSONObject x = Api.find(f.arr, "id", appId);
                int codes = 0;
                try {
                    Api.GhFile ac = Api.ghRead(Api.ACT_RECORDS);
                    for (int i = 0; i < ac.arr.length(); i++) {
                        JSONObject c = ac.arr.optJSONObject(i);
                        if (c == null) continue;
                        if (appId.equals(c.optString("appId", ""))) codes++;
                    }
                } catch (Exception e) {
                    codes = 0;
                }
                final int fCodes = codes;
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (x == null) {
                            tvApp.setText("应用不存在");
                            return;
                        }
                        tvApp.setText(x.optString("name", "未命名") + " · " + x.optString("version", "-")
                                + " · 状态 " + x.optString("status", ""));
                        cbPointBuy.setChecked(x.optBoolean("pointBuy", false));
                        etPoints.setText(String.valueOf(x.optInt("points", 0)));
                        etLimit.setText(String.valueOf(x.optInt("pointLimit", 0)));
                        cbPayBuy.setChecked(x.optBoolean("payBuy", false));
                        etPayLink.setText(x.optString("payLink", ""));
                        etPayNote.setText(x.optString("payNote", ""));
                        tvCodes.setText("已生成激活码 " + fCodes + " 个（可在「激活码」页管理与生成）");
                    }
                });
            }
        });
    }

    private void save() {
        final boolean pointBuy = cbPointBuy.isChecked();
        final boolean payBuy = cbPayBuy.isChecked();
        final int points = parse(etPoints);
        final int limit = parse(etLimit);
        final String payLink = etPayLink.getText().toString().trim();
        final String payNote = etPayNote.getText().toString().trim();
        if (pointBuy && points <= 0) {
            Ui.toast(this, "开启积分购买后需设置大于 0 的积分售价");
            return;
        }
        if (payBuy && payLink.isEmpty()) {
            Ui.toast(this, "开启付费购买后需填写付费链接");
            return;
        }
        if (payBuy && !payLink.toLowerCase().startsWith("http")) {
            Ui.toast(this, "付费链接需以 http:// 或 https:// 开头");
            return;
        }
        es.execute(new Runnable() {
            public void run() {
                String err = "";
                try {
                    Api.GhFile f = Api.ghRead(Api.DEV_RECORDS);
                    JSONObject t = Api.find(f.arr, "id", appId);
                    if (t == null) {
                        err = "应用不存在";
                    } else {
                        t.put("pointBuy", pointBuy);
                        t.put("points", pointBuy ? points : 0);
                        t.put("pointLimit", pointBuy ? limit : 0);
                        t.put("payBuy", payBuy);
                        t.put("payLink", payBuy ? payLink : "");
                        t.put("payNote", payBuy ? payNote : "");
                        Api.ghWrite(Api.DEV_RECORDS, f.arr, f.sha, "data: 更新应用设置");
                    }
                } catch (Exception e) {
                    err = "保存失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (fErr.isEmpty()) {
                            Ui.toast(DevEditActivity.this, "应用信息已保存");
                            finish();
                        } else {
                            Ui.toast(DevEditActivity.this, fErr);
                        }
                    }
                });
            }
        });
    }

    private int parse(EditText et) {
        try {
            return Integer.parseInt(et.getText().toString().trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
