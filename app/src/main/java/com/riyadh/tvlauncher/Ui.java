package com.riyadh.tvlauncher;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;

/** Small helpers for building the screens in code. */
final class Ui {
    static final int GOLD = 0xFFF2C14E;
    static final int INK = 0xFF10141C;
    static final int GLASS = 0x8C0A101C;
    static final int SOFT = 0x24FFFFFF;
    static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);
    static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    static final Typeface LIGHT = Typeface.create("sans-serif-light", Typeface.NORMAL);

    private Ui() {}

    static int dp(Context c, float v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    static TextView text(Context c, String s, float sp, int color, Typeface tf) {
        TextView t = new TextView(c);
        t.setText(s); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); t.setTextColor(color);
        if (tf != null) t.setTypeface(tf);
        t.setShadowLayer(6, 0, 2, 0x99000000);
        t.setIncludeFontPadding(false);
        return t;
    }

    static GradientDrawable round(int color, float radiusPx) {
        GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(radiusPx); return g;
    }
    static GradientDrawable round(int color, float radiusPx, int strokePx, int strokeColor) {
        GradientDrawable g = round(color, radiusPx); g.setStroke(strokePx, strokeColor); return g;
    }

    /** A focusable pill button: gold when focused. */
    static TextView pill(Context c, String label) {
        TextView t = text(c, label, 15, Color.WHITE, MEDIUM);
        t.setShadowLayer(0, 0, 0, 0);
        int h = dp(c, 14), v = dp(c, 8);
        t.setPadding(h, v, h, v);
        t.setGravity(Gravity.CENTER);
        t.setFocusable(true); t.setClickable(true);
        t.setBackground(round(SOFT, dp(c, 22)));
        t.setOnFocusChangeListener((view, has) -> {
            view.setBackground(round(has ? GOLD : SOFT, dp(c, 22)));
            ((TextView) view).setTextColor(has ? INK : Color.WHITE);
        });
        return t;
    }

    /** Zoom + white ring on focus, for tiles. */
    static void focusZoom(View v, float radiusPx, int strokePx) {
        v.setOnFocusChangeListener((view, has) -> {
            view.animate().scaleX(has ? 1.08f : 1f).scaleY(has ? 1.08f : 1f).setDuration(140).start();
            view.setElevation(has ? 12 : 0);
            View ring = view.findViewWithTag("ring");
            if (ring != null) ring.setVisibility(has ? View.VISIBLE : View.INVISIBLE);
        });
    }
}
