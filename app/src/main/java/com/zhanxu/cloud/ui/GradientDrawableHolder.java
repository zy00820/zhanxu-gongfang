package com.zhanxu.cloud.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

/** 给圆形/圆角背景上色的小工具 */
public class GradientDrawableHolder {

    public static void set(View v, int color, int radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusPx);
        v.setBackground(g);
    }

    public static void circle(View v, int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setShape(GradientDrawable.OVAL);
        v.setBackground(g);
    }
}
