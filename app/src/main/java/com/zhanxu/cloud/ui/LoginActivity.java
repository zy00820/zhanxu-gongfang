package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.zhanxu.cloud.MainActivity;
import com.zhanxu.cloud.R;
import com.zhanxu.cloud.net.Api;
import com.zhanxu.cloud.util.Session;
import com.zhanxu.cloud.util.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 登录：账号或邮箱 + 密码。
 * 口令校验与网页端一致（sha256 对 profiles.password_hash / user-accounts.json 的 hash），
 * 通过后用同一邮箱密码绑定 Supabase Auth 会话，私信等受 RLS 保护的数据随之可用。
 */
public class LoginActivity extends Activity {

    private EditText etUser, etPwd;
    private TextView tvErr;
    private Button btnLogin;
    private final ExecutorService es = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Session.init(this);
        setContentView(R.layout.activity_login);
        etUser = findViewById(R.id.etUser);
        etPwd = findViewById(R.id.etPwd);
        tvErr = findViewById(R.id.tvErr);
        btnLogin = findViewById(R.id.btnLogin);
        btnLogin.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { doLogin(); }
        });
    }

    private void doLogin() {
        final String raw = etUser.getText().toString().trim();
        final String pwd = etPwd.getText().toString();
        if (TextUtils.isEmpty(raw) || TextUtils.isEmpty(pwd)) {
            tvErr.setText("请输入账号或邮箱和密码");
            return;
        }
        btnLogin.setEnabled(false);
        btnLogin.setText("登录中…");
        tvErr.setText("");
        es.execute(new Runnable() {
            public void run() {
                String err = "";
                String uid = "";
                String name = "";
                String email = "";
                String level = "用户";
                String token = "";
                try {
                    JSONObject profile = null;
                    if (raw.contains("@")) {
                        JSONArray rows = Api.sbGet("profiles",
                                "select=uid,username,email,level,password_hash&email=eq." + raw.replace("@", "%40"), null);
                        if (rows.length() > 0) profile = rows.optJSONObject(0);
                    } else {
                        JSONArray rows = Api.sbGet("profiles",
                                "select=uid,username,email,level,password_hash&uid=eq." + raw, null);
                        if (rows.length() > 0) profile = rows.optJSONObject(0);
                    }
                    String hash = "";
                    if (profile != null) {
                        uid = profile.optString("uid", "");
                        name = profile.optString("username", "");
                        email = profile.optString("email", "");
                        level = profile.optString("level", "用户");
                        hash = profile.optString("password_hash", "");
                    }
                    if (uid.isEmpty() || hash.isEmpty()) {
                        // 回落到仓库账号表
                        Api.GhFile f = Api.ghRead(Api.USER_RECORDS);
                        JSONObject acc = Api.find(f.arr, "uid", raw);
                        if (acc != null) {
                            uid = acc.optString("uid", "");
                            name = acc.optString("name", "");
                            email = acc.optString("email", "");
                            level = acc.optString("level", "用户");
                            hash = acc.optString("hash", "");
                        }
                    }
                    if (uid.isEmpty() || hash.isEmpty()) {
                        err = "账号不存在，请检查账号或邮箱";
                    } else if (!hash.equalsIgnoreCase(Api.sha256(pwd))) {
                        err = "密码不正确";
                    } else {
                        if (!email.isEmpty()) {
                            try {
                                token = Api.sbSignIn(email, pwd);
                            } catch (Exception e) {
                                token = "";
                            }
                            if (token.isEmpty()) {
                                try {
                                    token = Api.sbSignUp(email, pwd, uid, name);
                                } catch (Exception e) {
                                    token = "";
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    err = "网络异常：" + (e.getMessage() == null ? "请稍后重试" : e.getMessage());
                }
                final String e1 = err, u = uid, n = name, em = email, lv = level, tk = token;
                runOnUiThread(new Runnable() {
                    public void run() {
                        btnLogin.setEnabled(true);
                        btnLogin.setText("登 录");
                        if (!TextUtils.isEmpty(e1)) {
                            tvErr.setText(e1);
                            return;
                        }
                        Session.save(u, n, em, lv, tk);
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    }
                });
            }
        });
    }
}
