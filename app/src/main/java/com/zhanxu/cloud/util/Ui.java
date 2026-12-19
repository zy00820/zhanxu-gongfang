package com.zhanxu.cloud.util;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 一些省事的视图工具 */
public class Ui {

    public static final int TEXT = 0xFF111827;
    public static final int SUB = 0xFF6B7280;
    public static final int BRAND = 0xFF2563EB;
    public static final int WARN = 0xFFB45309;
    public static final int OK = 0xFF059669;
    public static final int CARD = 0xFFF7F8FA;
    public static final int LINE = 0xFFE5E7EB;

    public static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    public static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }

    public static TextView text(Context c, String s, float size, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    public static GradientDrawable rounded(int color, int radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusPx);
        g.setStroke(1, LINE);
        return g;
    }

    /** 生成一块卡片背景 */
    public static void cardBg(View v, int color, int radiusPx) {
        v.setBackground(rounded(color, radiusPx));
    }

    /** 竖直间距 */
    public static LinearLayout.LayoutParams vParams(int heightDp, float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (weight > 0) p.height = 0;
        return p;
    }

    public static LinearLayout.LayoutParams weightParams(float weight) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        return p;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static int[] palette() {
        return new int[]{0xFF2563EB, 0xFF7C3AED, 0xFF059669, 0xFFEA580C, 0xFF0891B2, 0xFFDB2777};
    }
}
