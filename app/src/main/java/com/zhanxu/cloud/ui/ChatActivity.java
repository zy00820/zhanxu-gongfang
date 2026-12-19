package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.zhanxu.cloud.R;
import com.zhanxu.cloud.net.Api;
import com.zhanxu.cloud.util.Session;
import com.zhanxu.cloud.util.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 私信会话 */
public class ChatActivity extends Activity {

    private String peer = "";
    private String peerName = "";
    private LinearLayout listBox;
    private ScrollView scroll;
    private EditText etMsg;
    private final ExecutorService es = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        peer = getIntent().getStringExtra("peer");
        peerName = getIntent().getStringExtra("name");
        if (peer == null) peer = "";
        if (peerName == null) peerName = "";
        listBox = findViewById(R.id.listBox);
        scroll = findViewById(R.id.scroll);
        etMsg = findViewById(R.id.etMsg);
        ((TextView) findViewById(R.id.tvPeer)).setText(peerName);
        findViewById(R.id.btnSend).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { send(); }
        });
        load();
    }

    private void load() {
        es.execute(new Runnable() {
            public void run() {
                final String me = Session.uid();
                JSONArray msgs = new JSONArray();
                String err = "";
                try {
                    msgs = Api.sbGet("dm_messages",
                            "select=id,from_uid,to_uid,text,created_at&or=(from_uid.eq." + me + ",to_uid.eq." + peer + ")&order=created_at.asc&limit=200",
                            Session.token());
                } catch (Exception e) {
                    err = "加载失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final JSONArray fMsgs = msgs;
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() {
                        render(fMsgs, fErr);
                    }
                });
            }
        });
    }

    private void render(JSONArray msgs, String err) {
        listBox.removeAllViews();
        if (!err.isEmpty()) {
            listBox.addView(Ui.text(ChatActivity.this, err, 13, Ui.SUB));
            return;
        }
        String me = Session.uid();
        for (int i = 0; i < msgs.length(); i++) {
            JSONObject m = msgs.optJSONObject(i);
            if (m == null) continue;
            boolean mine = m.optString("from_uid", "").equals(me);
            String text = m.optString("text", "");
            TextView bubble = Ui.text(ChatActivity.this, text, 13, mine ? 0xFFFFFFFF : Ui.TEXT);
            bubble.setPadding(Ui.dp(ChatActivity.this, 12), Ui.dp(ChatActivity.this, 9), Ui.dp(ChatActivity.this, 12), Ui.dp(ChatActivity.this, 9));
            GradientDrawableHolder.set(bubble, mine ? Ui.BRAND : Ui.CARD, Ui.dp(ChatActivity.this, 14));
            LinearLayout row = Ui.row(ChatActivity.this);
            row.setGravity(mine ? Gravity.RIGHT : Gravity.LEFT);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(ChatActivity.this, 8);
            row.setLayoutParams(lp);
            row.addView(bubble);
            listBox.addView(row);
        }
        scroll.post(new Runnable() {
            public void run() {
                scroll.fullScroll(ScrollView.FOCUS_DOWN);
            }
        });
    }

    private void send() {
        final String text = etMsg.getText().toString().trim();
        if (text.isEmpty()) {
            Ui.toast(this, "说点什么再发");
            return;
        }
        etMsg.setText("");
        final String me = Session.uid();
        es.execute(new Runnable() {
            public void run() {
                String err = "";
                try {
                    JSONObject body = new JSONObject();
                    body.put("from_uid", me);
                    body.put("to_uid", peer);
                    body.put("text", text);
                    Api.sbPost("dm_messages", body, Session.token());
                } catch (Exception e) {
                    err = "发送失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (!fErr.isEmpty()) {
                            Ui.toast(ChatActivity.this, fErr);
                            etMsg.setText(text);
                            return;
                        }
                        load();
                    }
                });
            }
        });
    }
}
