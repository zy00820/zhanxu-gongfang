package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.zhanxu.cloud.R;
import com.zhanxu.cloud.net.Api;
import com.zhanxu.cloud.util.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 发现：应用商店列表（读 dev-records.json） */
public class DiscoverPage {

    private final Activity act;
    private final LinearLayout chips;
    private final LinearLayout listBox;
    private final EditText etSearch;
    private final ExecutorService es = Executors.newSingleThreadExecutor();
    private JSONArray apps = new JSONArray();
    private String kw = "";
    private String cat = "全部";

    public DiscoverPage(Activity act, View root) {
        this.act = act;
        chips = root.findViewById(R.id.chips);
        listBox = root.findViewById(R.id.listBox);
        etSearch = root.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(Editable s) {
                kw = s.toString().trim();
                render();
            }
        });
    }

    public void refresh() {
        es.execute(new Runnable() {
            public void run() {
                Api.GhFile f = Api.ghRead(Api.DEV_RECORDS);
                final JSONArray arr = f.arr;
                act.runOnUiThread(new Runnable() {
                    public void run() {
                        apps = arr;
                        buildChips();
                        render();
                    }
                });
            }
        });
    }

    private void buildChips() {
        chips.removeAllViews();
        List<String> cats = new ArrayList<String>();
        cats.add("全部");
        for (int i = 0; i < apps.length(); i++) {
            JSONObject x = apps.optJSONObject(i);
            if (x == null) continue;
            if (!"已通过".equals(x.optString("status", "")) || x.optBoolean("hidden", false)) continue;
            String c = x.optString("category", x.optString("type", "应用"));
            if (c.isEmpty()) c = "应用";
            if (!cats.contains(c)) cats.add(c);
        }
        for (final String c : cats) {
            TextView chip = Ui.text(act, c, 13, c.equals(cat) ? Ui.BRAND : Ui.SUB);
            chip.setPadding(Ui.dp(act, 14), Ui.dp(act, 7), Ui.dp(act, 14), Ui.dp(act, 7));
            chip.setBackground(Ui.rounded(c.equals(cat) ? 0xFFE8F0FE : Ui.CARD, Ui.dp(act, 16)));
            chip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    cat = c;
                    buildChips();
                    render();
                }
            });
            chips.addView(chip);
        }
    }

    private JSONArray filtered() {
        JSONArray out = new JSONArray();
        for (int i = 0; i < apps.length(); i++) {
            JSONObject x = apps.optJSONObject(i);
            if (x == null) continue;
            if (!"已通过".equals(x.optString("status", "")) || x.optBoolean("hidden", false)) continue;
            String c = x.optString("category", x.optString("type", "应用"));
            if (!"全部".equals(cat) && !cat.equals(c)) continue;
            if (!kw.isEmpty()) {
                String hay = (x.optString("name", "") + x.optString("desc", "") + x.optString("byName", "")).toLowerCase();
                if (!hay.contains(kw.toLowerCase())) continue;
            }
            out.put(x);
        }
        return out;
    }

    private void render() {
        listBox.removeAllViews();
        JSONArray list = filtered();
        if (list.length() == 0) {
            TextView empty = Ui.text(act, "暂无上架的应用", 13, Ui.SUB);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, Ui.dp(act, 30), 0, Ui.dp(act, 30));
            listBox.addView(empty);
            return;
        }
        for (int i = 0; i < list.length(); i++) {
            final JSONObject x = list.optJSONObject(i);
            final String appId = x.optString("id", "");
            final String name = x.optString("name", "未命名");
            final String author = x.optString("byName", x.optString("by", "开发者"));
            final int points = x.optInt("points", 0);
            final boolean pointBuy = x.optBoolean("pointBuy", false) && points > 0;
            final boolean payBuy = x.optBoolean("payBuy", false) && !x.optString("payLink", "").trim().isEmpty();

            LinearLayout row = Ui.row(act);
            row.setPadding(Ui.dp(act, 12), Ui.dp(act, 12), Ui.dp(act, 12), Ui.dp(act, 12));
            Ui.cardBg(row, Ui.CARD, Ui.dp(act, 14));
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = Ui.dp(act, 10);
            row.setLayoutParams(rowLp);

            TextView icon = Ui.text(act, name.length() > 0 ? name.substring(0, 1) : "·", 16, 0xFFFFFFFF);
            icon.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(Ui.dp(act, 46), Ui.dp(act, 46));
            icon.setLayoutParams(iconLp);
            int[] pal = Ui.palette();
            GradientDrawableHolder.set(icon, pal[Math.abs(appId.hashCode()) % pal.length], Ui.dp(act, 14));
            row.addView(icon);

            LinearLayout col = Ui.col(act);
            LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            colLp.leftMargin = Ui.dp(act, 12);
            col.setLayoutParams(colLp);
            col.addView(Ui.text(act, name, 15, Ui.TEXT));
            col.addView(Ui.text(act, author, 12, Ui.SUB));

            StringBuilder meta = new StringBuilder();
            meta.append("↓ ").append(x.optInt("dl", 0)).append(" · ").append(x.optString("version", ""));
            if (pointBuy) meta.append(" · ").append(points).append(" 积分");
            if (payBuy) meta.append(" · 付费");
            TextView metaTv = Ui.text(act, meta.toString(), 11, Ui.SUB);
            metaTv.setPadding(0, Ui.dp(act, 4), 0, 0);
            col.addView(metaTv);
            row.addView(col);

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i2 = new Intent(act, AppDetailActivity.class);
                    i2.putExtra("id", appId);
                    act.startActivity(i2);
                }
            });
            listBox.addView(row);
        }
    }
}
