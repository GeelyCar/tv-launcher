package com.riyadh.tvlauncher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Countdown ring: shows how much of the time to the next prayer is left. */
class RingView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG), arc = new Paint(Paint.ANTI_ALIAS_FLAG), txt = new Paint(Paint.ANTI_ALIAS_FLAG), sub = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private float fraction = 1f;
    private String main = "", label = "";

    RingView(Context c) {
        super(c);
        float d = c.getResources().getDisplayMetrics().density;
        track.setStyle(Paint.Style.STROKE); track.setStrokeWidth(5 * d); track.setColor(0x33FFFFFF);
        arc.setStyle(Paint.Style.STROKE); arc.setStrokeWidth(5 * d); arc.setColor(Ui.GOLD); arc.setStrokeCap(Paint.Cap.ROUND);
        txt.setColor(0xFFFFFFFF); txt.setTextAlign(Paint.Align.CENTER); txt.setTextSize(17 * d); txt.setTypeface(Ui.BOLD);
        sub.setColor(0xFFD6DBE6); sub.setTextAlign(Paint.Align.CENTER); sub.setTextSize(10 * d);
    }

    void set(float fraction, String main, String label) { this.fraction = fraction; this.main = main; this.label = label; invalidate(); }
    void setColor(int c) { arc.setColor(c); invalidate(); }

    @Override protected void onDraw(Canvas c) {
        float s = Math.min(getWidth(), getHeight()), pad = track.getStrokeWidth();
        r.set(pad, pad, s - pad, s - pad);
        c.drawArc(r, 0, 360, false, track);
        c.drawArc(r, -90, 360 * Math.max(0.01f, Math.min(1f, fraction)), false, arc);
        c.drawText(label, s / 2, s / 2 - txt.getTextSize() * 0.45f, sub);
        c.drawText(main, s / 2, s / 2 + txt.getTextSize() * 0.6f, txt);
    }
}
