package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.zhanxu.cloud.R;
import com.zhanxu.cloud.net.Api;
import com.zhanxu.cloud.util.Session;
import com.zhanxu.cloud.util.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 消息：私信会话列表（Supabase dm_messages，与网页端同表） */
public class DmPage {

    private final Activity act;
    private final LinearLayout listBox;
    private final ExecutorService es = Executors.newSingleThreadExecutor();

    public DmPage(Activity act, View root) {
        this.act = act;
        listBox = root.findViewById(R.id.listBox);
    }

    public void refresh() {
        listBox.removeAllViews();
        TextView loading = Ui.text(act, "正在加载会话…", 13, Ui.SUB);
        loading.setGravity(Gravity.CENTER);
        loading.setPadding(0, Ui.dp(act, 30), 0, Ui.dp(act, 30));
        listBox.addView(loading);
        es.execute(new Runnable() {
            public void run() {
                final String me = Session.uid();
                final String token = Session.token();
                JSONArray msgs = new JSONArray();
                Map<String, String> names = new HashMap<String, String>();
                String err = "";
                try {
                    if (token.isEmpty()) {
                        err = "登录会话已失效，请重新登录";
                    } else {
                        msgs = Api.sbGet("dm_messages",
                                "select=id,from_uid,to_uid,text,created_at&or=(from_uid.eq." + me + ",to_uid.eq." + me + ")&order=created_at.desc&limit=200",
                                token);
                        JSONArray ps = Api.sbGet("profiles", "select=uid,username", token);
                        for (int i = 0; i < ps.length(); i++) {
                            JSONObject p = ps.optJSONObject(i);
                            if (p == null) continue;
                            names.put(p.optString("uid", ""), p.optString("username", ""));
                        }
                    }
                } catch (Exception e) {
                    err = "加载失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final JSONArray fMsgs = msgs;
                final Map<String, String> fNames = names;
                final String fErr = err;
                act.runOnUiThread(new Runnable() {
                    public void run() {
                        render(fMsgs, fNames, fErr);
                    }
                });
            }
        });
    }

    private void render(JSONArray msgs, Map<String, String> names, String err) {
        listBox.removeAllViews();
        if (!err.isEmpty()) {
            TextView t = Ui.text(act, err, 13, Ui.SUB);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(act, 30), 0, Ui.dp(act, 30));
            listBox.addView(t);
            return;
        }
        // 每个会话只保留最新一条
        Map<String, JSONObject> latest = new HashMap<String, JSONObject>();
        for (int i = 0; i < msgs.length(); i++) {
            JSONObject m = msgs.optJSONObject(i);
            if (m == null) continue;
            String me = Session.uid();
            String peer = m.optString("from_uid", "").equals(me) ? m.optString("to_uid", "") : m.optString("from_uid", "");
            if (peer.isEmpty()) continue;
            if (!latest.containsKey(peer)) latest.put(peer, m);
        }
        if (latest.isEmpty()) {
            TextView t = Ui.text(act, "还没有私信，去社区打个招呼吧", 13, Ui.SUB);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, Ui.dp(act, 30), 0, Ui.dp(act, 30));
            listBox.addView(t);
            return;
        }
        for (Map.Entry<String, JSONObject> e : latest.entrySet()) {
            final String peer = e.getKey();
            final JSONObject m = e.getValue();
            String peerName = names.containsKey(peer) ? names.get(peer) : peer;
            final String name = peerName;
            LinearLayout row = Ui.row(act);
            row.setPadding(Ui.dp(act, 12), Ui.dp(act, 12), Ui.dp(act, 12), Ui.dp(act, 12));
            Ui.cardBg(row, Ui.CARD, Ui.dp(act, 14));
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = Ui.dp(act, 10);
            row.setLayoutParams(rowLp);

            TextView avatar = Ui.text(act, name.length() > 0 ? name.substring(0, 1) : "·", 15, 0xFFFFFFFF);
            avatar.setGravity(Gravity.CENTER);
            avatar.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(act, 42), Ui.dp(act, 42)));
            int[] pal = Ui.palette();
            GradientDrawableHolder.circle(avatar, pal[Math.abs(peer.hashCode()) % pal.length]);
            row.addView(avatar);

            LinearLayout col = Ui.col(act);
            LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            colLp.leftMargin = Ui.dp(act, 12);
            col.setLayoutParams(colLp);
            col.addView(Ui.text(act, name, 14, Ui.TEXT));
            String body = m.optString("text", "");
            if (body.length() > 24) body = body.substring(0, 24) + "…";
            col.addView(Ui.text(act, body, 12, Ui.SUB));
            row.addView(col);

            row.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i2 = new Intent(act, ChatActivity.class);
                    i2.putExtra("peer", peer);
                    i2.putExtra("name", name);
                    act.startActivity(i2);
                }
            });
            listBox.addView(row);
        }
    }
}
