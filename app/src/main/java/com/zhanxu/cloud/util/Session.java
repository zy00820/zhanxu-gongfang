package com.zhanxu.cloud.util;

import android.content.Context;
import android.content.SharedPreferences;

/** 登录会话：uid / 昵称 / 邮箱 / 等级 / Supabase access_token */
public class Session {

    private static SharedPreferences sp;

    public static void init(Context ctx) {
        if (sp == null) {
            sp = ctx.getApplicationContext().getSharedPreferences("zx_session", Context.MODE_PRIVATE);
        }
    }

    public static String get(String key, String def) {
        return sp == null ? def : sp.getString(key, def);
    }

    public static void put(String key, String value) {
        if (sp != null) sp.edit().putString(key, value).apply();
    }

    public static String uid() { return get("uid", ""); }
    public static String token() { return get("token", ""); }
    public static String name() { return get("name", ""); }
    public static String email() { return get("email", ""); }
    public static String level() { return get("level", "用户"); }
    public static boolean logged() { return !uid().isEmpty(); }

    public static void save(String uid, String name, String email, String level, String token) {
        put("uid", uid);
        put("name", name);
        put("email", email);
        put("level", level);
        put("token", token);
    }

    public static void clear() {
        if (sp != null) sp.edit().clear().apply();
    }
}
