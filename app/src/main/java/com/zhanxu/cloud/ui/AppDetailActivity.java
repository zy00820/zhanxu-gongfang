package com.zhanxu.cloud.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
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

/** 应用详情：积分购买、激活码兑换、获取安装包 */
public class AppDetailActivity extends Activity {

    private String appId = "";
    private JSONObject app;
    private TextView tvName, tvMeta, tvDesc, tvNotice, tvMsg;
    private Button btnBuy, btnRedeem, btnDownload;
    private final ExecutorService es = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_detail);
        appId = getIntent().getStringExtra("id");
        if (appId == null) appId = "";
        tvName = findViewById(R.id.tvName);
        tvMeta = findViewById(R.id.tvMeta);
        tvDesc = findViewById(R.id.tvDesc);
        tvNotice = findViewById(R.id.tvNotice);
        tvMsg = findViewById(R.id.tvMsg);
        btnBuy = findViewById(R.id.btnBuy);
        btnRedeem = findViewById(R.id.btnRedeem);
        btnDownload = findViewById(R.id.btnDownload);
        btnBuy.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { confirmBuy(); }
        });
        btnRedeem.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { promptRedeem(); }
        });
        btnDownload.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { download(); }
        });
        load();
    }

    private void load() {
        es.execute(new Runnable() {
            public void run() {
                Api.GhFile f = Api.ghRead(Api.DEV_RECORDS);
                final JSONObject x = Api.find(f.arr, "id", appId);
                act_ui(x);
            }
        });
    }

    private void act_ui(final JSONObject x) {
        runOnUiThread(new Runnable() {
            public void run() {
                app = x;
                if (app == null) {
                    tvName.setText("应用不存在");
                    return;
                }
                String name = app.optString("name", "未命名");
                tvName.setText(name);
                tvMeta.setText(app.optString("byName", app.optString("by", "开发者"))
                        + " · 版本 " + app.optString("version", "-")
                        + " · 下载 " + app.optInt("dl", 0)
                        + " · " + app.optString("type", "应用"));
                tvDesc.setText(app.optString("desc", ""));
                int points = app.optInt("points", 0);
                boolean pointBuy = app.optBoolean("pointBuy", false) && points > 0;
                boolean payBuy = app.optBoolean("payBuy", false) && !app.optString("payLink", "").trim().isEmpty();
                boolean owner = app.optString("by", "").equals(Session.uid());
                StringBuilder tip = new StringBuilder();
                if (pointBuy) tip.append("积分售价 ").append(points).append(" 积分，购买后积分直接到账开发者账户。");
                if (payBuy) {
                    if (tip.length() > 0) tip.append("\n");
                    tip.append("付费应用：先通过开发者提供的购买链接付款，拿到激活码后在下方输入兑换。");
                    String note = app.optString("payNote", "");
                    if (!note.isEmpty()) tip.append("\n").append(note);
                }
                tvNotice.setText(tip.toString());
                btnBuy.setVisibility(pointBuy && !owner ? View.VISIBLE : View.GONE);
                if (pointBuy) btnBuy.setText("用 " + points + " 积分购买");
                btnRedeem.setVisibility(payBuy && !owner ? View.VISIBLE : View.GONE);
                boolean hasUrl = !app.optString("url", "").trim().isEmpty();
                btnDownload.setEnabled(hasUrl);
                btnDownload.setText(hasUrl ? "获取安装包" : "尚未上架安装包");
                tvMsg.setText("");
            }
        });
    }

    private void confirmBuy() {
        if (app == null) return;
        final int points = app.optInt("points", 0);
        final String name = app.optString("name", "该应用");
        new AlertDialog.Builder(this)
                .setTitle("积分购买")
                .setMessage("确认用 " + points + " 积分购买「" + name + "」？积分将直接转入开发者账户。")
                .setPositiveButton("确认购买", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { doBuy(); }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void doBuy() {
        if (app == null) return;
        final String me = Session.uid();
        final String name = app.optString("name", "");
        final String devUid = app.optString("by", "");
        final String devName = app.optString("byName", "");
        final int points = app.optInt("points", 0);
        es.execute(new Runnable() {
            public void run() {
                String err = "";
                try {
                    long ts = Api.now();
                    JSONObject rec = new JSONObject();
                    rec.put("uid", me);
                    rec.put("purchaseId", "APP" + ts);
                    rec.put("id", appId);
                    rec.put("name", name);
                    rec.put("cat", "应用");
                    rec.put("price", points);
                    rec.put("devUid", devUid);
                    rec.put("devName", devName);
                    rec.put("time", Api.dmTime(ts));
                    rec.put("ts", ts);
                    Api.GhFile ex = Api.ghRead(Api.EXCH_RECORDS);
                    ex.arr.put(rec);
                    Api.ghWrite(Api.EXCH_RECORDS, ex.arr, ex.sha, "data: 应用积分购买");

                    if (!devUid.isEmpty()) {
                        JSONObject adj = new JSONObject();
                        adj.put("uid", devUid);
                        adj.put("type", "adjust");
                        adj.put("coin", points);
                        adj.put("exp", 0);
                        adj.put("date", "adjust" + ts);
                        adj.put("time", Api.dmTime(ts));
                        adj.put("ts", ts);
                        adj.put("note", "应用积分购买：" + name);
                        Api.GhFile ck = Api.ghRead(Api.CHECKIN_RECORDS);
                        ck.arr.put(adj);
                        Api.ghWrite(Api.CHECKIN_RECORDS, ck.arr, ck.sha, "data: 应用积分到账");
                    }

                    Api.GhFile dv = Api.ghRead(Api.DEV_RECORDS);
                    JSONObject t = Api.find(dv.arr, "id", appId);
                    if (t != null) {
                        t.put("sales", t.optInt("sales", 0) + 1);
                        t.put("revenue", t.optInt("revenue", 0) + points);
                        Api.ghWrite(Api.DEV_RECORDS, dv.arr, dv.sha, "data: 更新作品销量收益");
                    }
                } catch (Exception e) {
                    err = "购买失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (fErr.isEmpty()) {
                            Ui.toast(AppDetailActivity.this, "购买成功，积分已转入开发者账户");
                            load();
                        } else {
                            Ui.toast(AppDetailActivity.this, fErr);
                        }
                    }
                });
            }
        });
    }

    private void promptRedeem() {
        if (app == null) return;
        final EditText input = new EditText(this);
        input.setHint("请输入激活码");
        final String payLink = app.optString("payLink", "");
        new AlertDialog.Builder(this)
                .setTitle("激活码兑换")
                .setView(input)
                .setPositiveButton("兑换", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        doRedeem(input.getText().toString().trim());
                    }
                })
                .setNeutralButton("去购买", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        openLink(payLink);
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void openLink(String link) {
        if (link == null || link.trim().isEmpty()) {
            Ui.toast(this, "开发者尚未提供购买链接");
            return;
        }
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(link.trim()));
            startActivity(i);
        } catch (Exception e) {
            Ui.toast(this, "无法打开该链接");
        }
    }

    private void doRedeem(final String code) {
        if (code == null || code.trim().isEmpty()) {
            Ui.toast(this, "请输入激活码");
            return;
        }
        final String me = Session.uid();
        es.execute(new Runnable() {
            public void run() {
                String err = "";
                try {
                    Api.GhFile f = Api.ghRead(Api.ACT_RECORDS);
                    JSONObject hit = null;
                    for (int i = 0; i < f.arr.length(); i++) {
                        JSONObject c = f.arr.optJSONObject(i);
                        if (c == null) continue;
                        if (c.optString("code", "").equalsIgnoreCase(code.trim())) {
                            hit = c;
                            break;
                        }
                    }
                    if (hit == null) {
                        err = "激活码不存在，请检查是否输入正确";
                    } else if (!appId.equals(hit.optString("appId", ""))) {
                        err = "该激活码不属于此应用";
                    } else if (hit.optBoolean("used", false)) {
                        err = "该激活码已被使用";
                    } else {
                        hit.put("used", true);
                        hit.put("usedBy", me);
                        hit.put("usedName", Session.name());
                        hit.put("usedAt", Api.now());
                        Api.ghWrite(Api.ACT_RECORDS, f.arr, f.sha, "data: 激活码兑换");
                    }
                } catch (Exception e) {
                    err = "兑换失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (fErr.isEmpty()) {
                            Ui.toast(AppDetailActivity.this, "兑换成功，现在可以获取应用");
                            load();
                        } else {
                            Ui.toast(AppDetailActivity.this, fErr);
                        }
                    }
                });
            }
        });
    }

    private void download() {
        if (app == null) return;
        final String url = app.optString("url", "");
        final String name = app.optString("name", "app");
        if (url.trim().isEmpty()) {
            Ui.toast(this, "尚未上架安装包");
            return;
        }
        final boolean pointBuy = app.optBoolean("pointBuy", false) && app.optInt("points", 0) > 0;
        final boolean payBuy = app.optBoolean("payBuy", false) && !app.optString("payLink", "").trim().isEmpty();
        final boolean owner = app.optString("by", "").equals(Session.uid());
        es.execute(new Runnable() {
            public void run() {
                String err = "";
                try {
                    if (!owner && pointBuy) {
                        Api.GhFile ex = Api.ghRead(Api.EXCH_RECORDS);
                        boolean bought = false;
                        for (int i = 0; i < ex.arr.length(); i++) {
                            JSONObject r = ex.arr.optJSONObject(i);
                            if (r == null) continue;
                            if (r.optString("uid", "").equals(Session.uid())
                                    && r.optString("id", "").equals(appId)
                                    && "应用".equals(r.optString("cat", ""))) {
                                bought = true;
                                break;
                            }
                        }
                        if (!bought) err = "该应用需先使用积分购买后再获取";
                    }
                    if (err.isEmpty() && !owner && payBuy) {
                        Api.GhFile ac = Api.ghRead(Api.ACT_RECORDS);
                        boolean redeemed = false;
                        for (int i = 0; i < ac.arr.length(); i++) {
                            JSONObject r = ac.arr.optJSONObject(i);
                            if (r == null) continue;
                            if (r.optString("appId", "").equals(appId)
                                    && r.optString("usedBy", "").equals(Session.uid())
                                    && r.optBoolean("used", false)) {
                                redeemed = true;
                                break;
                            }
                        }
                        if (!redeemed) err = "该应用需先使用激活码兑换后再获取";
                    }
                } catch (Exception e) {
                    err = "校验失败：" + (e.getMessage() == null ? "网络异常" : e.getMessage());
                }
                final String fErr = err;
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (!fErr.isEmpty()) {
                            Ui.toast(AppDetailActivity.this, fErr);
                            return;
                        }
                        startDownload(url, name);
                    }
                });
            }
        });
    }

    private void startDownload(String url, String name) {
        try {
            DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
            DownloadManager.Request req = new DownloadManager.Request(Uri.parse(url));
            req.setTitle(name);
            req.setDescription("恒擎云应用安装包");
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            String safe = name.replaceAll("[\\/:*?\"<>|]", "_");
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safe + ".rpk");
            dm.enqueue(req);
            Ui.toast(this, "已开始下载 " + name + ".rpk");
        } catch (Exception e) {
            Ui.toast(this, "下载失败，请稍后重试");
        }
    }
}
