package com.riyadh.tvlauncher;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

/** App tiles: the app's TV banner when it has one, else its icon on a coloured card. */
final class Tiles {
    private static final int[] COLORS = {0xFF0F7A4A, 0xFF11285E, 0xFF8F1018, 0xFF3D2C6B, 0xFF24527A, 0xFF1E6BFF, 0xFFA35A00, 0xFF455A64, 0xFF2F8F2F, 0xFFC62828};

    private Tiles() {}

    static FrameLayout make(Context c, Apps.App a, int wDp, int hDp, boolean labelInside) {
        FrameLayout f = new FrameLayout(c);
        float r = Ui.dp(c, 12);
        int color = COLORS[Math.abs(a.pkg.hashCode()) % COLORS.length];
        f.setBackground(Ui.round(color, r));
        f.setClipToOutline(true);
        if (a.banner != null) {
            ImageView iv = new ImageView(c);
            iv.setImageDrawable(a.banner);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            f.addView(iv, new FrameLayout.LayoutParams(-1, -1));
        } else {
            ImageView iv = new ImageView(c);
            iv.setImageDrawable(a.icon);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int s = Ui.dp(c, Math.min(hDp - 22, 44));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(s, s, Gravity.CENTER);
            lp.bottomMargin = labelInside ? Ui.dp(c, 10) : 0;
            f.addView(iv, lp);
            if (labelInside) {
                TextView t = Ui.text(c, a.label, 11, Color.WHITE, Ui.BOLD);
                t.setSingleLine(true);
                FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
                tp.setMargins(Ui.dp(c, 8), 0, Ui.dp(c, 6), Ui.dp(c, 5));
                f.addView(t, tp);
            }
        }
        View ring = new View(c);
        ring.setTag("ring");
        ring.setBackground(Ui.round(0x00000000, r, Ui.dp(c, 3), Color.WHITE));
        ring.setVisibility(View.INVISIBLE);
        f.addView(ring, new FrameLayout.LayoutParams(-1, -1));
        f.setFocusable(true); f.setClickable(true); f.setLongClickable(true);
        Ui.focusZoom(f, r, Ui.dp(c, 3));
        f.setContentDescription(a.label);
        return f;
    }

    static Drawable unused() { return null; }
}
