package com.riyadh.tvlauncher;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Launcher settings: ◀ ▶ change a value, OK runs an action. */
public class SettingsActivity extends Activity {
    private LinearLayout list;

    @Override protected void onCreate(Bundle b) { super.onCreate(b); build(); }

    private int dp(float v) { return Ui.dp(this, v); }

    private void build() {
        FrameLayout root = new FrameLayout(this);
        root.setLayoutDirection(L.dir(this));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF1A3150, 0xFF0D1522}));
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(120), dp(26), dp(120), dp(20));
        col.addView(Ui.text(this, L.t(this, "launcher") + " · " + L.t(this, "settings"), 26, Color.WHITE, Ui.BOLD));
        TextView sub = Ui.text(this, L.t(this, "method") + " · " + "Riyadh Home 1.0", 12, 0xB3FFFFFF, null);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-2, -2); sl.topMargin = dp(4); sl.bottomMargin = dp(12);
        col.addView(sub, sl);
        ScrollView sv = new ScrollView(this);
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(list);
        col.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        fill(0);
    }

    private interface Change { void by(int d); }

    private void fill(int focus) {
        list.removeAllViews();
        String[] cities = new String[Prayer.CITIES.length];
        for (int i = 0; i < cities.length; i++) cities[i] = (String) Prayer.CITIES[i][L.ar(this) ? 0 : 1];
        int photo = Prefs.idx(this, "photoIdx", 2, Prefs.PHOTO_SECONDS.length), saver = Prefs.idx(this, "saverIdx", 1, Prefs.SAVER_MINUTES.length);

        row(L.t(this, "language"), L.ar(this) ? "العربية" : "English", d -> { Prefs.put(this, "lang", L.ar(this) ? 0 : 1); build(); });
        row(L.t(this, "photo_every"), Prefs.PHOTO_SECONDS[photo] + " " + L.t(this, "seconds"), d -> { Prefs.put(this, "photoIdx", (photo + d + Prefs.PHOTO_SECONDS.length) % Prefs.PHOTO_SECONDS.length); fill(1); });
        row(L.t(this, "saver_after"), Prefs.SAVER_MINUTES[saver] + " " + L.t(this, "minutes"), d -> {
            int n = (saver + d + Prefs.SAVER_MINUTES.length) % Prefs.SAVER_MINUTES.length;
            Prefs.put(this, "saverIdx", n);
            applySaverTimeout(Prefs.SAVER_MINUTES[n]);
            fill(2);
        });
        row(L.t(this, "city"), cities[Prefs.city(this)], d -> { Prefs.put(this, "city", (Prefs.city(this) + d + cities.length) % cities.length); PrayerAlarm.schedule(this); fill(3); });
        row(L.t(this, "flash"), Prefs.flash(this) ? L.t(this, "on") + " · " + L.t(this, "silent") : L.t(this, "off"), d -> { Prefs.put(this, "flash", !Prefs.flash(this)); fill(4); });
        row(L.t(this, "clock_fmt"), Prefs.clock24(this) ? L.t(this, "h24") : L.t(this, "h12"), d -> { Prefs.put(this, "clock24", !Prefs.clock24(this)); fill(5); });
        row(L.t(this, "weather"), Prefs.weather(this) ? L.t(this, "on") : L.t(this, "off"), d -> { Prefs.put(this, "weather", !Prefs.weather(this)); fill(6); });
        action(L.t(this, "test_flash"), () -> {
            if (!Settings.canDrawOverlays(this)) { Toast.makeText(this, L.t(this, "needs_perm"), Toast.LENGTH_LONG).show(); return; }
            long[] nx = Prayer.next(this, System.currentTimeMillis());
            PrayerAlarm.showFlash(getApplicationContext(), (int) nx[0]);
        });
        action(L.t(this, "preview_saver"), () -> startActivity(new Intent(this, PreviewActivity.class)));
        action(L.t(this, "android_settings"), () -> Apps.androidSettings(this));
        View f = list.getChildAt(Math.min(focus, list.getChildCount() - 1));
        if (f != null) f.requestFocus();
    }

    private void applySaverTimeout(int minutes) {
        try {
            if (Settings.System.canWrite(this)) Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_OFF_TIMEOUT, minutes * 60000);
            else Toast.makeText(this, L.t(this, "needs_perm"), Toast.LENGTH_LONG).show();
        } catch (Exception e) { Toast.makeText(this, L.t(this, "needs_perm"), Toast.LENGTH_LONG).show(); }
    }

    private LinearLayout base(String label) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(16), dp(9), dp(16), dp(9));
        r.setFocusable(true); r.setClickable(true);
        r.setBackground(Ui.round(0x14FFFFFF, dp(10)));
        TextView l = Ui.text(this, label, 15, Color.WHITE, Ui.MEDIUM);
        r.addView(l, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(6);
        list.addView(r, lp);
        return r;
    }

    private void paint(LinearLayout r, boolean has) {
        r.setBackground(Ui.round(has ? Ui.GOLD : 0x14FFFFFF, dp(10)));
        for (int i = 0; i < r.getChildCount(); i++) if (r.getChildAt(i) instanceof TextView) {
            TextView t = (TextView) r.getChildAt(i); t.setTextColor(has ? Ui.INK : Color.WHITE); t.setShadowLayer(has ? 0 : 6, 0, 2, 0x99000000);
        }
    }

    private void row(String label, String value, Change ch) {
        LinearLayout r = base(label);
        TextView v = Ui.text(this, "‹   " + value + "   ›", 15, Color.WHITE, null);
        v.setGravity(Gravity.CENTER); v.setMinWidth(dp(220));
        r.addView(v);
        r.setOnFocusChangeListener((x, has) -> paint(r, has));
        r.setOnKeyListener((x, code, e) -> {
            if (e.getAction() != KeyEvent.ACTION_DOWN) return false;
            boolean rtl = L.ar(this);
            if (code == KeyEvent.KEYCODE_DPAD_LEFT) { ch.by(rtl ? 1 : -1); return true; }
            if (code == KeyEvent.KEYCODE_DPAD_RIGHT) { ch.by(rtl ? -1 : 1); return true; }
            return false;
        });
        r.setOnClickListener(x -> ch.by(1));
    }

    private void action(String label, Runnable run) {
        LinearLayout r = base(label);
        r.addView(Ui.text(this, "›", 18, Color.WHITE, Ui.BOLD));
        r.setOnFocusChangeListener((x, has) -> paint(r, has));
        r.setOnClickListener(x -> run.run());
    }
}
