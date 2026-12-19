package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.zhanxu.cloud.R;
import com.zhanxu.cloud.net.Api;
import com.zhanxu.cloud.util.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 激活码管理：批量生成、复制、删除 */
public class ActCodesActivity extends Activity {

    private String appId = "";
    private String appName = "";
    private LinearLayout listBox;
    private TextView tvTitle, tvSub;
    private EditText etCount;
    private final ExecutorService es = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_codes);
        appId = getIntent().getStringExtra("appId");
        appName = getIntent().getStringExtra("appName");
        if (appId == null) appId = "";
        if (appName == null) appName = "";
        listBox = findViewById(R.id.listBox);
        tvTitle = findViewById(R.id.tvTitle);
        tvSub = findViewById(R.id.tvSub);
        etCount = findViewById(R.id.etCount);
        tvTitle.setText(appName + " · 激活码");
        findViewById(R.id.btnGen).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { generate(); }
        });
        load();
    }

    private void load() {
        es.execute(new Runnable() {
            public void run() {
                Api.GhFile f = Api.ghRead(Api.ACT_RECORDS);
                final JSONArray arr = f.arr;
                runOnUiThread(new Runnable() {
                    public void run() { render(arr); }
                });
            }
        });
    }

    private void render(JSONArray arr) {
        listBox.removeAllViews();
        int total = 0;
        int used = 0;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject c = arr.optJSONObject(i);
            if (c == null) continue;
            if (!appId.equals(c.optString("appId", ""))) continue;
            total++;
            if (c.optBoolean("used", false)) used++;
        }
        tvSub.setText("共 " + total + " 个，已兑换 " + used + " 个，未使用 " + (total - used) + " 个");
        for (int i = 0; i < arr.length(); i++) {
            final JSONObject c = arr.optJSONObject(i);
            if (c == null) continue;
            if (!appId.equals(c.optString("appId", ""))) continue;
            final String code = c.optString("code", "");
            final boolean isUsed = c.optBoolean("used", false);
            LinearLayout row = Ui.row(ActCodesActivity.this);
            row.setPadding(0, Ui.dp(ActCodesActivity.this, 10), 0, Ui.dp(ActCodesActivity.this, 10));
            LinearLayout col = Ui.col(ActCodesActivity.this);
            LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            col.setLayoutParams(colLp);
            col.addView(Ui.text(ActCodesActivity.this, code, 13, Ui.TEXT));
            col.addView(Ui.text(ActCodesActivity.this, isUsed ? ("已兑换 " + c.optString("usedName", "")) : "未使用", 11, Ui.SUB));
            row.addView(col);

            Button bCopy = new Button(ActCodesActivity.this);
            bCopy.setText("复制");
            bCopy.setTextSize(12);
            bCopy.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { copy(code); }
            });
            row.addView(bCopy);
            if (!isUsed) {
                Button bDel = new Button(ActCodesActivity.this);
                bDel.setText("删除");
                bDel.setTextSize(12);
                bDel.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View v) { remove(code); }
                });
                row.addView(bDel);
            }
            listBox.addView(row);
        }
        if (total == 0) {
            TextView t = Ui.text(ActCodesActivity.this, "还没有激活码，点上方按钮批量生成", 13, Ui.SUB);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(ActCodesActivity.this, 20), 0, Ui.dp(ActCodesActivity.this, 20));
            listBox.addView(t);
        }
    }

    private void copy(String code) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("code", code));
            Ui.toast(this, "激活码已复制");
        } catch (Exception e) {
            Ui.toast(this, "复制失败，请手动记录：" + code);
        }
    }

    private void generate() {
        final int n = countInput();
        if (n <= 0) {
            Ui.toast(this, "请填写要生成的激活码数量");
            return;
        }
        if (n > 200) {
            Ui.toast(this, "一次最多生成 200 个");
            return;
        }
        es.execute(new Runnable() {
            public void run() {
                String err = "";
                try {
                    Api.GhFile f = Api.ghRead(Api.ACT_RECORDS);
                    long ts = Api.now();
                    for (int i = 0; i < n; i++) {
                        JSONObject c = new JSONObject();
                        c.put("code", newCode());
                        c.put("appId", appId);
                        c.put("appName", appName);
                        c.put("devUid", com.zhanxu.cloud.util.Session.uid());
                        c.put("devName", com.zhanxu.cloud.util.Session.name());
                        c.put("used", false);
                        c.put("usedBy", "");
                        c.put("usedName", "");
                        c.put("usedAt", 0);
                        c.put("time", Api.dmTime(ts));
                        c.put("ts", ts);
                        f.arr.put(c);
                    }
                    Api.ghWrite(Api.ACT_RECORDS, f.arr, f.sha, "data: 生成激活码");
                } catch (Exception e) {
                    err = "生成失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (fErr.isEmpty()) {
                            Ui.toast(ActCodesActivity.this, "已生成 " + n + " 个激活码");
                            load();
                        } else {
                            Ui.toast(ActCodesActivity.this, fErr);
                        }
                    }
                });
            }
        });
    }

    private int countInput() {
        try {
            return Integer.parseInt(etCount.getText().toString().trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private String newCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) sb.append(chars.charAt((int) (Math.random() * chars.length())));
        return "ZX-" + sb.substring(0, 5) + "-" + sb.substring(5);
    }

    private void remove(final String code) {
        es.execute(new Runnable() {
            public void run() {
                String err = "";
                try {
                    Api.GhFile f = Api.ghRead(Api.ACT_RECORDS);
                    JSONArray keep = new JSONArray();
                    for (int i = 0; i < f.arr.length(); i++) {
                        JSONObject c = f.arr.optJSONObject(i);
                        if (c == null) continue;
                        if (c.optString("code", "").equals(code)) continue;
                        keep.put(c);
                    }
                    Api.ghWrite(Api.ACT_RECORDS, keep, f.sha, "data: 删除激活码");
                } catch (Exception e) {
                    err = "删除失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (fErr.isEmpty()) {
                            Ui.toast(ActCodesActivity.this, "激活码已删除");
                            load();
                        } else {
                            Ui.toast(ActCodesActivity.this, fErr);
                        }
                    }
                });
            }
        });
    }
}
