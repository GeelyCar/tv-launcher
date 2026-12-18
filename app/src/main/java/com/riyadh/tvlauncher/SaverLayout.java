package com.riyadh.tvlauncher;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Screensaver screen: slideshow, big clock, dates, countdown to the next prayer. */
class SaverLayout extends FrameLayout {
    private final SlideshowView show;
    private final TextView clock, date, hijri, nextName, nextCount, caption;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() { @Override public void run() { update(); h.postDelayed(this, 1000); } };

    SaverLayout(Context c) {
        super(c);
        setLayoutDirection(L.dir(c));
        show = new SlideshowView(c);
        addView(show, new LayoutParams(-1, -1));
        View shade = new View(c);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0x99000000, 0x00000000}));
        addView(shade, new LayoutParams(-1, Ui.dp(c, 260), Gravity.BOTTOM));

        LinearLayout left = new LinearLayout(c); left.setOrientation(LinearLayout.VERTICAL);
        clock = Ui.text(c, "", 96, 0xFFFFFFFF, Ui.LIGHT);
        date = Ui.text(c, "", 20, 0xFFFFFFFF, null);
        hijri = Ui.text(c, "", 20, Ui.GOLD, Ui.BOLD);
        left.addView(clock); left.addView(date); left.addView(hijri);
        LayoutParams lp = new LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        lp.setMargins(Ui.dp(c, 44), 0, 0, Ui.dp(c, 40));
        addView(left, lp);

        LinearLayout box = new LinearLayout(c); box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.END);
        box.setBackground(Ui.round(0x730A101C, Ui.dp(c, 16)));
        box.setPadding(Ui.dp(c, 18), Ui.dp(c, 10), Ui.dp(c, 18), Ui.dp(c, 12));
        nextName = Ui.text(c, "", 16, 0xFFE8ECF3, null);
        nextCount = Ui.text(c, "", 32, 0xFFFFFFFF, Ui.MEDIUM);
        box.addView(nextName); box.addView(nextCount);
        LayoutParams bp = new LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
        bp.setMargins(0, 0, Ui.dp(c, 44), Ui.dp(c, 46));
        addView(box, bp);

        caption = Ui.text(c, "", 12, 0xD9FFFFFF, null);
        LayoutParams cp = new LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        cp.setMargins(0, Ui.dp(c, 28), Ui.dp(c, 44), 0);
        addView(caption, cp);
        show.setListener((i, n, cap) -> caption.setText(cap));
    }

    void start() { show.start(Math.min(30, Prefs.photoSeconds(getContext()))); h.removeCallbacks(tick); tick.run(); }
    void stop() { show.stop(); h.removeCallbacks(tick); }

    private void update() {
        Context c = getContext();
        long now = System.currentTimeMillis();
        Date d = new Date(now);
        clock.setText(new SimpleDateFormat(Prefs.clock24(c) ? "H:mm" : "h:mm", Locale.US).format(d));
        date.setText(new SimpleDateFormat("EEEE, d MMMM", L.locale(c)).format(d));
        hijri.setText(Prayer.hijri(d, L.ar(c), false));
        long[] nx = Prayer.next(c, now);
        nextName.setText(L.ar(c) ? L.prayer(c, (int) nx[0]) + " بعد" : L.prayer(c, (int) nx[0]) + " in");
        nextCount.setText(Prayer.countdown(nx[1] - now));
    }
}
