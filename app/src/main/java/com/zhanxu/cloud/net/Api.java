package com.zhanxu.cloud.net;

import android.util.Base64;

import com.zhanxu.cloud.BuildConfig;
import com.zhanxu.cloud.util.Session;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 恒擎云原生客户端后端适配层。
 * 作品 / 商店 / 积分 / 激活码等数据仍放在 GitHub 仓库的 JSON 文件里，
 * 账号与私信走 Supabase，与网页端同一套后端、同一套数据。
 *
 * 读取走公开接口，不需要令牌；写入（积分购买、激活码兑换、作品设置、生成激活码）
 * 需要 GitHub 令牌：可在 App「我的 → 开发者令牌」里填写，或构建时用
 * local.properties 的 zx.gh.token / 环境变量 ZX_GH_TOKEN 注入。
 */
public class Api {

    public static final String REPO = "zy00820/zhanxu-gongfang";
    public static final String GH_API = "https://api.github.com/repos/" + REPO + "/contents/";
    public static final String GH_RAW = "https://raw.githubusercontent.com/" + REPO + "/main/";
    public static final String SB_URL = "https://dtqvmhknipzqbuflutob.supabase.co";
    public static final String SB_KEY = "sb_publishable_csJKpjMoN2IN4Vezf6wfTw_jtQiEUF9";

    public static final String DEV_RECORDS = "dev-records.json";
    public static final String EXCH_RECORDS = "exchange-records.json";
    public static final String CHECKIN_RECORDS = "checkin-records.json";
    public static final String ACT_RECORDS = "activation-records.json";
    public static final String AUTH_RECORDS = "dev-auth-records.json";
    public static final String USER_RECORDS = "user-accounts.json";

    public static class GhFile {
        public JSONArray arr = new JSONArray();
        public String sha = "";
    }

    /** 写入令牌：App 内设置优先，其次构建时注入 */
    public static String token() {
        String t = Session.get("gh_token", "");
        if (t != null && t.trim().length() > 0) return t.trim();
        if (BuildConfig.GH_TOKEN == null) return "";
        return BuildConfig.GH_TOKEN.trim();
    }

    public static Map<String, String> ghHeaders() {
        Map<String, String> h = new LinkedHashMap<String, String>();
        String t = token();
        if (!t.isEmpty()) h.put("Authorization", "Bearer " + t);
        h.put("Accept", "application/vnd.github+json");
        return h;
    }

    public static Map<String, String> sbHeaders(String token) {
        Map<String, String> h = new LinkedHashMap<String, String>();
        h.put("apikey", SB_KEY);
        h.put("Authorization", "Bearer " + (token == null || token.isEmpty() ? SB_KEY : token));
        h.put("Content-Type", "application/json");
        return h;
    }

    public static String http(String method, String url, String body, Map<String, String> headers) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setRequestMethod(method);
            c.setConnectTimeout(15000);
            c.setReadTimeout(30000);
            c.setRequestProperty("User-Agent", "ZhanxuApp/1.3.4");
            if (headers != null) {
                for (Map.Entry<String, String> e : headers.entrySet()) {
                    c.setRequestProperty(e.getKey(), e.getValue());
                }
            }
            if (body != null) {
                c.setDoOutput(true);
                byte[] raw = body.getBytes("UTF-8");
                c.setFixedLengthStreamingMode(raw.length);
                OutputStream os = c.getOutputStream();
                os.write(raw);
                os.flush();
                os.close();
            }
            int code = c.getResponseCode();
            InputStream is = code >= 400 ? c.getErrorStream() : c.getInputStream();
            String text = readAll(is);
            if (code >= 400) throw new IOException("HTTP " + code + " " + text);
            return text;
        } finally {
            c.disconnect();
        }
    }

    private static String readAll(InputStream is) throws IOException {
        if (is == null) return "";
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
        is.close();
        return bo.toString("UTF-8");
    }

    /** 读取仓库里的 JSON 记录文件；没有令牌时回落到公开 raw 地址 */
    public static GhFile ghRead(String path) {
        GhFile f = new GhFile();
        try {
            String t = http("GET", GH_API + path, null, ghHeaders());
            JSONObject o = new JSONObject(t);
            String b64 = o.optString("content", "").replace("
", "").replace("
", "");
            if (!b64.isEmpty()) {
                byte[] raw = Base64.decode(b64, Base64.DEFAULT);
                f.arr = new JSONArray(new String(raw, "UTF-8"));
            }
            f.sha = o.optString("sha", "");
            return f;
        } catch (Exception e) {
            try {
                String raw = http("GET", GH_RAW + path, null, null);
                f.arr = new JSONArray(raw);
            } catch (Exception e2) {
                f.arr = new JSONArray();
            }
            f.sha = "";
            return f;
        }
    }

    /** 写回仓库里的 JSON 记录文件 */
    public static void ghWrite(String path, JSONArray arr, String sha, String message) throws IOException {
        if (token().isEmpty()) {
            throw new IOException("未配置 GitHub 令牌，无法写入（我的 → 开发者令牌）");
        }
        JSONObject body = new JSONObject();
        try {
            body.put("message", message);
            body.put("content", Base64.encodeToString(arr.toString().getBytes("UTF-8"), Base64.NO_WRAP));
            body.put("branch", "main");
            if (sha != null && sha.length() > 0) body.put("sha", sha);
        } catch (Exception e) {
            throw new IOException("参数构造失败", e);
        }
        http("PUT", GH_API + path, body.toString(), ghHeaders());
    }

    public static JSONArray sbGet(String table, String query, String token) throws IOException {
        String url = SB_URL + "/rest/v1/" + table + (query == null || query.isEmpty() ? "" : "?" + query);
        return new JSONArray(http("GET", url, null, sbHeaders(token)));
    }

    public static JSONObject sbPost(String table, JSONObject body, String token) throws IOException {
        Map<String, String> h = sbHeaders(token);
        h.put("Prefer", "return=representation");
        String t = http("POST", SB_URL + "/rest/v1/" + table, body.toString(), h);
        return t.trim().isEmpty() ? new JSONObject() : new JSONObject(t);
    }

    public static String sbSignIn(String email, String password) throws Exception {
        JSONObject b = new JSONObject();
        b.put("email", email);
        b.put("password", password);
        String t = http("POST", SB_URL + "/auth/v1/token?grant_type=password", b.toString(), sbHeaders(null));
        return new JSONObject(t).optString("access_token", "");
    }

    public static String sbSignUp(String email, String password, String uid, String username) throws Exception {
        JSONObject b = new JSONObject();
        b.put("email", email);
        b.put("password", password);
        JSONObject data = new JSONObject();
        data.put("uid", uid);
        data.put("username", username);
        b.put("data", data);
        String t = http("POST", SB_URL + "/auth/v1/signup", b.toString(), sbHeaders(null));
        String tok = new JSONObject(t).optString("access_token", "");
        if (tok.isEmpty()) tok = sbSignIn(email, password);
        return tok;
    }

    public static String sha256(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] d = md.digest(s.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < d.length; i++) {
            String h = Integer.toHexString(d[i] & 0xff);
            if (h.length() == 1) sb.append('0');
            sb.append(h);
        }
        return sb.toString();
    }

    /** 按字段取值找记录 */
    public static JSONObject find(JSONArray arr, String key, String value) {
        if (arr == null) return null;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null) continue;
            if (value.equals(o.optString(key, ""))) return o;
        }
        return null;
    }

    public static long now() { return System.currentTimeMillis(); }

    /** 与网页端一致的显示时间 */
    public static String dmTime(long ts) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm");
        return f.format(new java.util.Date(ts));
    }
}
