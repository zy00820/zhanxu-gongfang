package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.zhanxu.cloud.R;
import com.zhanxu.cloud.net.Api;
import com.zhanxu.cloud.util.Session;
import com.zhanxu.cloud.util.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 开发者中心：我的作品 */
public class DevActivity extends Activity {

    private LinearLayout listBox;
    private final ExecutorService es = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dev);
        listBox = findViewById(R.id.listBox);
        load();
    }

    private void load() {
        es.execute(new Runnable() {
            public void run() {
                Api.GhFile f = Api.ghRead(Api.DEV_RECORDS);
                final JSONArray arr = f.arr;
                runOnUiThread(new Runnable() {
                    public void run() { render(arr); }
                });
            }
        });
    }

    private void render(JSONArray arr) {
        listBox.removeAllViews();
        final String me = Session.uid();
        int count = 0;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject x = arr.optJSONObject(i);
            if (x == null) continue;
            if (!x.optString("by", "").equals(me)) continue;
            count++;
            final String appId = x.optString("id", "");
            final String name = x.optString("name", "未命名");
            LinearLayout row = Ui.col(DevActivity.this);
            row.setPadding(Ui.dp(DevActivity.this, 12), Ui.dp(DevActivity.this, 12), Ui.dp(DevActivity.this, 12), Ui.dp(DevActivity.this, 12));
            Ui.cardBg(row, Ui.CARD, Ui.dp(DevActivity.this, 14));
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = Ui.dp(DevActivity.this, 10);
            row.setLayoutParams(rowLp);
            row.addView(Ui.text(DevActivity.this, name, 15, Ui.TEXT));
            StringBuilder meta = new StringBuilder();
            meta.append(x.optString("version", "")).append(" · 下载 ").append(x.optInt("dl", 0));
            if (x.optBoolean("pointBuy", false)) meta.append(" · 积分 ").append(x.optInt("points", 0)).append(" 积分");
            if (x.optBoolean("payBuy", false)) meta.append(" · 付费激活码");
            meta.append(" · ").append(x.optString("status", ""));
            row.addView(Ui.text(DevActivity.this, meta.toString(), 11, Ui.SUB));

            LinearLayout btns = Ui.row(DevActivity.this);
            btns.setPadding(0, Ui.dp(DevActivity.this, 8), 0, 0);
            Button bEdit = new Button(DevActivity.this);
            bEdit.setText("编辑");
            bEdit.setTextSize(12);
            bEdit.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i2 = new Intent(DevActivity.this, DevEditActivity.class);
                    i2.putExtra("id", appId);
                    startActivity(i2);
                }
            });
            btns.addView(bEdit);
            Button bCode = new Button(DevActivity.this);
            bCode.setText("激活码");
            bCode.setTextSize(12);
            bCode.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i2 = new Intent(DevActivity.this, ActCodesActivity.class);
                    i2.putExtra("appId", appId);
                    i2.putExtra("appName", name);
                    startActivity(i2);
                }
            });
            btns.addView(bCode);
            row.addView(btns);
            listBox.addView(row);
        }
        if (count == 0) {
            TextView t = Ui.text(DevActivity.this, "还没有提交过作品", 13, Ui.SUB);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(DevActivity.this, 30), 0, Ui.dp(DevActivity.this, 30));
            listBox.addView(t);
        }
    }
}
