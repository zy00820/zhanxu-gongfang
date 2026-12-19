package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import com.zhanxu.cloud.R;
import com.zhanxu.cloud.net.Api;
import com.zhanxu.cloud.util.Session;
import com.zhanxu.cloud.util.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 我的：资料、积分、开发者中心入口 */
public class MePage {

    private final Activity act;
    private final TextView tvProfile, tvBalance;
    private final ExecutorService es = Executors.newSingleThreadExecutor();

    public MePage(Activity act, View root) {
        this.act = act;
        tvProfile = root.findViewById(R.id.tvProfile);
        tvBalance = root.findViewById(R.id.tvBalance);
        final EditText etToken = root.findViewById(R.id.etToken);
        etToken.setText(Session.get("gh_token", ""));
        root.findViewById(R.id.btnToken).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String t = etToken.getText().toString().trim();
                Session.put("gh_token", t);
                Ui.toast(act, t.isEmpty() ? "已清除令牌" : "令牌已保存");
            }
        });
        root.findViewById(R.id.btnDev).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { openDev(); }
        });
        root.findViewById(R.id.btnLogout).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Session.clear();
                Intent i2 = new Intent(act, LoginActivity.class);
                i2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                act.startActivity(i2);
                act.finish();
            }
        });
    }

    private void openDev() {
        es.execute(new Runnable() {
            public void run() {
                final String me = Session.uid();
                boolean allowed = false;
                try {
                    Api.GhFile f = Api.ghRead(Api.AUTH_RECORDS);
                    for (int i = 0; i < f.arr.length(); i++) {
                        Object o = f.arr.opt(i);
                        String uid = o instanceof String ? (String) o : "";
                        if (uid.equals(me)) allowed = true;
                    }
                } catch (Exception e) {
                    allowed = false;
                }
                final boolean ok = allowed;
                act.runOnUiThread(new Runnable() {
                    public void run() {
                        if (ok) {
                            act.startActivity(new Intent(act, DevActivity.class));
                        } else {
                            Ui.toast(act, "还没有开发者权限，先在网页端申请后由超管授权");
                        }
                    }
                });
            }
        });
    }

    public void refresh() {
        es.execute(new Runnable() {
            public void run() {
                final String me = Session.uid();
                String name = Session.name();
                String email = Session.email();
                String level = Session.level();
                String balance = "0";
                String coin = "0";
                try {
                    JSONArray ps = Api.sbGet("profiles",
                            "select=uid,username,email,level,balance,coin,watch_id&uid=eq." + me, Session.token());
                    if (ps.length() > 0) {
                        JSONObject p = ps.optJSONObject(0);
                        if (p != null) {
                            name = p.optString("username", name);
                            email = p.optString("email", email);
                            level = p.optString("level", level);
                            balance = p.optString("balance", "0");
                            coin = p.optString("coin", "0");
                        }
                    }
                } catch (Exception e) {
                    // 读取失败时退回本地缓存
                }
                try {
                    Api.GhFile ck = Api.ghRead(Api.CHECKIN_RECORDS);
                    int sum = 0;
                    for (int i = 0; i < ck.arr.length(); i++) {
                        JSONObject r = ck.arr.optJSONObject(i);
                        if (r == null) continue;
                        if (!r.optString("uid", "").equals(me)) continue;
                        sum += r.optInt("coin", 0);
                    }
                    Api.GhFile ex = Api.ghRead(Api.EXCH_RECORDS);
                    int spent = 0;
                    for (int i = 0; i < ex.arr.length(); i++) {
                        JSONObject r = ex.arr.optJSONObject(i);
                        if (r == null) continue;
                        if (!r.optString("uid", "").equals(me)) continue;
                        spent += r.optInt("price", 0);
                    }
                    coin = String.valueOf(Math.max(0, sum - spent));
                } catch (Exception e) {
                    // 保持兜底值
                }
                final String fName = name, fEmail = email, fLevel = level, fBal = balance, fCoin = coin;
                act.runOnUiThread(new Runnable() {
                    public void run() {
                        tvProfile.setText("昵称：" + fName + "\nUID：" + Session.uid() + "\n等级：" + fLevel
                                + "\n余额：" + fBal + "\n邮箱：" + (fEmail.isEmpty() ? "未绑定" : fEmail));
                        tvBalance.setText("积分：" + fCoin);
                        String tk = Session.get("gh_token", "");
                        tvBalance.setText(tvBalance.getText() + (tk.isEmpty() ? " · 未配置开发者令牌（写入操作不可用）" : " · 已配置开发者令牌"));
                    }
                });
            }
        });
    }
}
