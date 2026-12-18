package com.riyadh.tvlauncher;

import android.animation.ValueAnimator;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Fires at each prayer time and shows the silent flashing banner over any app. */
public class PrayerAlarm extends BroadcastReceiver {
    static final String ACTION = "com.riyadh.tvlauncher.PRAYER";
    private static View showing;

    @Override public void onReceive(Context c, Intent i) {
        if (ACTION.equals(i.getAction())) {
            int idx = i.getIntExtra("idx", -1);
            if (idx >= 0 && Prefs.flash(c)) showFlash(c.getApplicationContext(), idx);
        }
        schedule(c);
    }

    static void schedule(Context c) {
        try {
            long now = System.currentTimeMillis();
            long[] nx = Prayer.next(c, now + 5000);
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            Intent i = new Intent(c, PrayerAlarm.class).setAction(ACTION).putExtra("idx", (int) nx[0]);
            PendingIntent pi = PendingIntent.getBroadcast(c, 1, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) am.setWindow(AlarmManager.RTC_WAKEUP, nx[1], 30000, pi);
            else am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nx[1], pi);
        } catch (Exception ignored) { }
    }

    static void showFlash(Context c, int idx) {
        if (!Settings.canDrawOverlays(c)) return;
        final WindowManager wm = (WindowManager) c.getSystemService(Context.WINDOW_SERVICE);
        final Handler h = new Handler(Looper.getMainLooper());
        h.post(() -> {
            dismiss(wm);
            int[] t = Prayer.times(c, java.util.Calendar.getInstance());
            boolean h24 = Prefs.clock24(c);

            LinearLayout card = new LinearLayout(c);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setLayoutDirection(L.dir(c));
            card.setGravity(Gravity.CENTER);
            int p = Ui.dp(c, 22);
            card.setPadding(p * 2, p, p * 2, p);
            GradientDrawable bg = Ui.round(Ui.GOLD, Ui.dp(c, 24));
            card.setBackground(bg);
            card.setElevation(Ui.dp(c, 16));

            TextView a = Ui.text(c, L.t(c, "now_time"), 18, Ui.INK, Ui.BOLD); a.setShadowLayer(0, 0, 0, 0);
            TextView b = Ui.text(c, L.ar(c) ? "صلاة " + L.prayer(c, idx) : L.prayer(c, idx) + " prayer", 46, Ui.INK, Ui.BOLD); b.setShadowLayer(0, 0, 0, 0);
            TextView d = Ui.text(c, L.t(c, "by_city") + " " + L.city(c) + " · " + Prayer.clock(t[idx], h24), 18, Ui.INK, Ui.MEDIUM); d.setShadowLayer(0, 0, 0, 0);
            TextView e = Ui.text(c, L.t(c, "press_ok"), 14, 0xCC14110A, null); e.setShadowLayer(0, 0, 0, 0);
            for (TextView tv : new TextView[]{a, b, d, e}) { tv.setGravity(Gravity.CENTER); card.addView(tv); }
            ((LinearLayout.LayoutParams) b.getLayoutParams()).topMargin = Ui.dp(c, 4);
            ((LinearLayout.LayoutParams) d.getLayoutParams()).topMargin = Ui.dp(c, 8);
            ((LinearLayout.LayoutParams) e.getLayoutParams()).topMargin = Ui.dp(c, 10);

            card.setFocusable(true); card.setFocusableInTouchMode(true);
            card.setOnKeyListener((v, code, ev) -> {
                if (ev.getAction() == KeyEvent.ACTION_UP && (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                        || code == KeyEvent.KEYCODE_BACK || code == KeyEvent.KEYCODE_ESCAPE || code == KeyEvent.KEYCODE_BUTTON_A)) { dismiss(wm); return true; }
                return code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_BACK;
            });

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            lp.y = Ui.dp(c, 60);
            try { wm.addView(card, lp); } catch (Exception ex) { return; }
            showing = card;
            card.requestFocus();

            ValueAnimator va = ValueAnimator.ofArgb(Ui.GOLD, 0xFFFFE7A6);
            va.setDuration(500); va.setRepeatCount(5); va.setRepeatMode(ValueAnimator.REVERSE);
            va.addUpdateListener(an -> bg.setColor((Integer) an.getAnimatedValue()));
            va.start();
            final View mine = card;
            h.postDelayed(() -> { if (showing == mine) dismiss(wm); }, 120000);
        });
    }

    static void dismiss(WindowManager wm) {
        View v = showing; showing = null;
        if (v != null) try { wm.removeView(v); } catch (Exception ignored) { }
    }
}
