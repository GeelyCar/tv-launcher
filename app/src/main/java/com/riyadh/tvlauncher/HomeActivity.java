package com.riyadh.tvlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** The home screen. */
public class HomeActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private SlideshowView show;
    private TextView net, ctrl, weather, badge, clock, ampm, date, hijri, nextLabel, nextName, nextIn, dhikr, caption, favLabel, favHint;
    private ImageView netIcon;
    private RingView ring;
    private LinearLayout card, favRow, prayerGrid;
    private HorizontalScrollView favScroll;
    private List<Apps.App> apps;
    private int dhikrIdx, lastMinute = -1, lastDay = -1;
    private long lastStatus, lastWeather;
    private String langBuilt = "";

    private final Runnable tick = new Runnable() { @Override public void run() { onTick(); h.postDelayed(this, 1000); } };
    private final BroadcastReceiver notifs = new BroadcastReceiver() { @Override public void onReceive(Context c, Intent i) { updateBadge(); } };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        build();
    }

    private void build() {
        langBuilt = L.ar(this) ? "ar" : "en";
        FrameLayout root = new FrameLayout(this);
        root.setLayoutDirection(L.dir(this));
        show = new SlideshowView(this);
        root.addView(show, new FrameLayout.LayoutParams(-1, -1));
        View side = new View(this);
        side.setBackground(new GradientDrawable(L.ar(this) ? GradientDrawable.Orientation.RIGHT_LEFT : GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xC70A0E18, 0x590A0E18, 0x260A0E18}));
        root.addView(side, new FrameLayout.LayoutParams(-1, -1));
        View bottom = new View(this);
        bottom.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xD90A0E18, 0x8C0A0E18, 0x000A0E18}));
        root.addView(bottom, new FrameLayout.LayoutParams(-1, dp(190), Gravity.BOTTOM));

        root.addView(topBar(), lp(-1, -2, Gravity.TOP, 30, 16, 30, 0));
        root.addView(clockBlock(), lp(-2, -2, Gravity.TOP | Gravity.START, 36, 70, 0, 0));
        root.addView(prayerCard(), lp(dp(330), -2, Gravity.TOP | Gravity.END, 0, 66, 30, 0));

        LinearLayout favHead = new LinearLayout(this);
        favHead.setGravity(Gravity.BOTTOM);
        favLabel = Ui.text(this, L.t(this, "favourites"), 16, Color.WHITE, Ui.BOLD);
        favHint = Ui.text(this, "  " + L.t(this, "fav_hint"), 11, 0xBFFFFFFF, null);
        favHead.addView(favLabel); favHead.addView(favHint);
        root.addView(favHead, lp(-2, -2, Gravity.BOTTOM | Gravity.START, 32, 0, 0, 132));

        favScroll = new HorizontalScrollView(this);
        favScroll.setHorizontalScrollBarEnabled(false);
        favScroll.setClipToPadding(false); favScroll.setClipChildren(false);
        favRow = new LinearLayout(this);
        favRow.setPadding(dp(30), dp(8), dp(30), dp(8));
        favRow.setClipChildren(false);
        favScroll.addView(favRow);
        root.addView(favScroll, lp(-1, -2, Gravity.BOTTOM, 0, 0, 0, 44));

        LinearLayout links = new LinearLayout(this);
        links.setGravity(Gravity.CENTER_VERTICAL);
        TextView all = Ui.pill(this, L.t(this, "all_apps"));
        all.setOnClickListener(v -> startActivity(new Intent(this, AllAppsActivity.class)));
        TextView set = Ui.pill(this, L.t(this, "settings"));
        set.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        TextView saver = Ui.pill(this, L.t(this, "screensaver"));
        saver.setOnClickListener(v -> startActivity(new Intent(this, PreviewActivity.class)));
        for (TextView t : new TextView[]{all, set, saver}) { links.addView(t); ((LinearLayout.LayoutParams) t.getLayoutParams()).setMarginEnd(dp(10)); }
        root.addView(links, lp(-2, -2, Gravity.BOTTOM | Gravity.START, 30, 0, 0, 10));

        caption = Ui.text(this, "", 11, 0xCCFFFFFF, null);
        caption.setMaxWidth(dp(430)); caption.setSingleLine(true); caption.setEllipsize(android.text.TextUtils.TruncateAt.END);
        root.addView(caption, lp(-2, -2, Gravity.BOTTOM | Gravity.END, 0, 0, 30, 18));
        show.setListener((i, n, cap) -> caption.setText(L.t(this, "photo") + " " + (i + 1) + " " + L.t(this, "of") + " " + n + (cap.isEmpty() ? "" : " · " + cap)));

        setContentView(root);
        fillFavs();
    }

    private FrameLayout.LayoutParams lp(int w, int hh, int g, int l, int t, int r, int bt) {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(w, hh, g);
        p.setMarginStart(dp(l)); p.topMargin = dp(t); p.setMarginEnd(dp(r)); p.bottomMargin = dp(bt);
        return p;
    }
    private int dp(float v) { return Ui.dp(this, v); }

    private View topBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        netIcon = new ImageView(this); netIcon.setImageResource(R.drawable.ic_wifi);
        bar.addView(netIcon, new LinearLayout.LayoutParams(dp(18), dp(18)));
        net = Ui.text(this, "", 13, Color.WHITE, Ui.MEDIUM);
        net.setPaddingRelative(dp(6), 0, 0, 0);
        bar.addView(net);
        bar.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        ctrl = Ui.pill(this, L.t(this, "connect_ctrl"));
        ctrl.setTextSize(12);
        ctrl.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_gamepad, 0, 0, 0);
        ctrl.setCompoundDrawablePadding(dp(6));
        ctrl.setPadding(dp(12), dp(6), dp(12), dp(6));
        ctrl.setOnClickListener(v -> Apps.pairController(this));
        bar.addView(ctrl);
        weather = Ui.text(this, "", 12, Color.WHITE, null);
        weather.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, R.drawable.ic_sun, 0);
        weather.setCompoundDrawablePadding(dp(4));
        weather.setPaddingRelative(dp(14), 0, dp(10), 0);
        bar.addView(weather);

        FrameLayout bell = roundButton(R.drawable.ic_bell, L.t(this, "notifications"));
        badge = Ui.text(this, "", 9, Ui.INK, Ui.BOLD);
        badge.setShadowLayer(0, 0, 0, 0);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(Ui.round(Ui.GOLD, dp(8)));
        badge.setMinWidth(dp(15)); badge.setPadding(dp(3), dp(1), dp(3), dp(1));
        FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        bell.addView(badge, bp);
        bell.setOnClickListener(v -> showNotifications());
        bar.addView(bell);
        FrameLayout gear = roundButton(R.drawable.ic_gear, L.t(this, "settings"));
        gear.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        ((LinearLayout.LayoutParams) gear.getLayoutParams()).setMarginStart(dp(8));
        bar.addView(gear, gear.getLayoutParams());
        return bar;
    }

    private FrameLayout roundButton(int icon, String desc) {
        FrameLayout f = new FrameLayout(this);
        f.setFocusable(true); f.setClickable(true);
        f.setContentDescription(desc);
        f.setBackground(Ui.round(Ui.SOFT, dp(18)));
        f.setOnFocusChangeListener((v, has) -> v.setBackground(Ui.round(has ? Ui.GOLD : Ui.SOFT, dp(18))));
        ImageView iv = new ImageView(this); iv.setImageResource(icon);
        f.addView(iv, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
        f.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        return f;
    }

    private View clockBlock() {
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.BOTTOM);
        clock = Ui.text(this, "", 78, Color.WHITE, Ui.MEDIUM);
        ampm = Ui.text(this, "", 26, 0xD9FFFFFF, null);
        ampm.setPaddingRelative(dp(8), 0, 0, dp(10));
        row.addView(clock); row.addView(ampm);
        date = Ui.text(this, "", 17, Color.WHITE, Ui.MEDIUM);
        hijri = Ui.text(this, "", 19, Ui.GOLD, Ui.BOLD);
        col.addView(row); col.addView(date); col.addView(hijri);
        ((LinearLayout.LayoutParams) date.getLayoutParams()).topMargin = dp(8);
        ((LinearLayout.LayoutParams) hijri.getLayoutParams()).topMargin = dp(4);
        return col;
    }

    private View prayerCard() {
        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(L.dir(this));
        card.setBackground(Ui.round(Ui.GLASS, dp(18), 1, 0x2EFFFFFF));
        card.setPadding(dp(16), dp(14), dp(16), dp(12));
        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        ring = new RingView(this);
        top.addView(ring, new LinearLayout.LayoutParams(dp(66), dp(66)));
        LinearLayout texts = new LinearLayout(this); texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutDirection(L.dir(this));
        nextLabel = Ui.text(this, L.t(this, "next_prayer"), 13, 0xFFD6DBE6, null);
        nextName = Ui.text(this, "", 26, Color.WHITE, Ui.BOLD);
        nextIn = Ui.text(this, "", 12, 0xFFD6DBE6, null);
        texts.addView(nextLabel); texts.addView(nextName); texts.addView(nextIn);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f); tp.setMarginStart(dp(14));
        top.addView(texts, tp);
        card.addView(top);
        prayerGrid = new LinearLayout(this);
        prayerGrid.setLayoutDirection(L.dir(this));
        for (int k = 0; k < 5; k++) {
            LinearLayout cell = new LinearLayout(this); cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER);
            cell.setPadding(0, dp(6), 0, dp(6));
            TextView cn = Ui.text(this, "", 12, Color.WHITE, Ui.BOLD), ct = Ui.text(this, "", 12, Color.WHITE, null);
            cn.setGravity(Gravity.CENTER); ct.setGravity(Gravity.CENTER);
            cell.addView(cn, new LinearLayout.LayoutParams(-1, -2));
            cell.addView(ct, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, -2, 1f); cp.setMargins(dp(2), 0, dp(2), 0);
            prayerGrid.addView(cell, cp);
        }
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, -2); gp.topMargin = dp(12);
        card.addView(prayerGrid, gp);
        dhikr = Ui.text(this, "", 12, 0xFFE8ECF3, null);
        dhikr.setGravity(Gravity.CENTER); dhikr.setSingleLine(true); dhikr.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2); dlp.topMargin = dp(10);
        card.addView(dhikr, dlp);
        return card;
    }

    private void fillFavs() {
        favRow.removeAllViews();
        apps = Apps.load(this);
        List<String> favs = Prefs.favs(this);
        View first = null;
        for (String p : favs) {
            final Apps.App a = Apps.find(apps, p);
            if (a == null) continue;
            FrameLayout t = Tiles.make(this, a, 112, 63, true);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(dp(112), dp(63));
            tp.setMarginEnd(dp(12));
            favRow.addView(t, tp);
            t.setOnClickListener(v -> Apps.launch(this, a.pkg));
            t.setOnLongClickListener(v -> { favMenu(a); return true; });
            if (first == null) first = t;
        }
        if (first != null) first.requestFocus();
        scrollFavsToStart();
    }

    /** Shows the first favourites: the left end in English, the right end in Arabic. */
    private void scrollFavsToStart() {
        favScroll.post(() -> {
            if (L.ar(this)) favScroll.fullScroll(View.FOCUS_RIGHT); else favScroll.scrollTo(0, 0);
            if (favRow.getChildCount() > 0) favRow.getChildAt(0).requestFocus();
        });
    }

    private void favMenu(Apps.App a) {
        String[] items = {L.t(this, "move_left"), L.t(this, "move_right"), L.t(this, "remove_fav"), L.t(this, "app_info")};
        new AlertDialog.Builder(this, R.style.Dialog).setTitle(a.label).setItems(items, (d, which) -> {
            List<String> f = Prefs.favs(this); int i = f.indexOf(a.pkg);
            boolean rtl = L.ar(this);
            if (which == 0 || which == 1) {
                int dir = (which == 0) != rtl ? -1 : 1, j = i + dir;
                if (i >= 0 && j >= 0 && j < f.size()) { f.set(i, f.get(j)); f.set(j, a.pkg); Prefs.setFavs(this, f); fillFavs(); }
            } else if (which == 2) { f.remove(a.pkg); Prefs.setFavs(this, f); fillFavs(); }
            else Apps.info(this, a.pkg);
        }).show();
    }

    private void showNotifications() {
        List<String[]> items = NotifListener.items;
        StringBuilder sb = new StringBuilder();
        for (String[] n : items) sb.append("• ").append(n[0]).append(": ").append(n[1]).append(n[2].isEmpty() ? "" : " — " + n[2]).append("\n\n");
        AlertDialog.Builder b = new AlertDialog.Builder(this, R.style.Dialog).setTitle(L.t(this, "notifications"))
                .setMessage(items.isEmpty() ? L.t(this, "no_notifs") : sb.toString().trim())
                .setPositiveButton(L.t(this, "close"), null);
        if (!items.isEmpty()) b.setNegativeButton(L.t(this, "clear_all"), (d, w) -> NotifListener.clearAll());
        b.show();
    }

    private void updateBadge() {
        int n = NotifListener.items.size();
        badge.setText(String.valueOf(n));
        badge.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
    }

    private void onTick() {
        long now = System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        boolean h24 = Prefs.clock24(this);
        int minute = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
        if (minute != lastMinute) {
            lastMinute = minute;
            Date d = new Date(now);
            clock.setText(Prayer.clock(minute, h24));
            ampm.setText(h24 ? "" : new SimpleDateFormat("a", L.locale(this)).format(d));
            date.setText(new SimpleDateFormat("EEEE, d MMMM", L.locale(this)).format(d));
            hijri.setText(Prayer.hijri(d, L.ar(this), false));
            String[] ad = L.ADHKAR_AR; dhikr.setText(ad[dhikrIdx++ % ad.length]);
            int day = cal.get(Calendar.DAY_OF_YEAR);
            if (day != lastDay) { lastDay = day; PrayerAlarm.schedule(this); }
        }
        // prayer card
        int[] t = Prayer.times(this, cal);
        long[] nx = Prayer.next(this, now);
        long[] cur = Prayer.current(this, now, 120000);
        int nextIdx = (int) nx[0];
        Calendar mid = (Calendar) cal.clone();
        mid.set(Calendar.HOUR_OF_DAY, 0); mid.set(Calendar.MINUTE, 0); mid.set(Calendar.SECOND, 0); mid.set(Calendar.MILLISECOND, 0);
        long prev = mid.getTimeInMillis() - 3 * 3600000L;
        for (int i : Prayer.FIVE) { long at = mid.getTimeInMillis() + t[i] * 60000L; if (at <= now) prev = at; }
        float frac = 1f - (now - prev) / (float) Math.max(1, nx[1] - prev);
        if (cur != null) {
            boolean on = (now / 500) % 2 == 0;
            card.setBackground(Ui.round(on ? Ui.GOLD : 0xFFFFE7A6, dp(18)));
            nextLabel.setText(L.t(this, "now_time")); nextLabel.setTextColor(Ui.INK);
            nextName.setText(L.prayer(this, (int) cur[0])); nextName.setTextColor(Ui.INK);
            nextIn.setText(L.city(this)); nextIn.setTextColor(Ui.INK);
            ring.setColor(Ui.INK); ring.set(1f, Prayer.clock(t[(int) cur[0]], h24), "");
        } else {
            card.setBackground(Ui.round(Ui.GLASS, dp(18), 1, 0x2EFFFFFF));
            nextLabel.setText(L.t(this, "next_prayer")); nextLabel.setTextColor(0xFFD6DBE6);
            Calendar nc = Calendar.getInstance(); nc.setTimeInMillis(nx[1]);
            nextName.setText(L.prayer(this, nextIdx) + "  " + Prayer.clock(nc.get(Calendar.HOUR_OF_DAY) * 60 + nc.get(Calendar.MINUTE), h24)); nextName.setTextColor(Color.WHITE);
            nextIn.setText(L.until(this, nx[1] - now) + " · " + L.city(this)); nextIn.setTextColor(0xFFD6DBE6);
            long left = nx[1] - now;
            ring.setColor(Ui.GOLD);
            ring.set(frac, left >= 3600000 ? String.format(Locale.US, "%d:%02d", left / 3600000, left / 60000 % 60) : String.format(Locale.US, "%d:%02d", left / 60000, left / 1000 % 60), L.t(this, "left"));
        }
        int k = 0;
        for (int i : Prayer.FIVE) {
            LinearLayout cell = (LinearLayout) prayerGrid.getChildAt(k++);
            boolean hi = cur == null && i == nextIdx;
            cell.setBackground(Ui.round(hi ? Ui.GOLD : 0x14FFFFFF, dp(10)));
            TextView n = (TextView) cell.getChildAt(0), tm = (TextView) cell.getChildAt(1);
            n.setText(L.prayer(this, i)); tm.setText(Prayer.clock(t[i], h24));
            n.setTextColor(hi ? Ui.INK : Color.WHITE); tm.setTextColor(hi ? Ui.INK : Color.WHITE);
            n.setShadowLayer(hi ? 0 : 6, 0, 2, 0x99000000); tm.setShadowLayer(hi ? 0 : 6, 0, 2, 0x99000000);
        }
        // status every 10 s, weather every 30 min
        if (now - lastStatus > 10000) {
            lastStatus = now;
            net.setText(Status.network(this));
            netIcon.setImageResource(Status.isEthernet(this) ? R.drawable.ic_ethernet : R.drawable.ic_wifi);
            String cs = Status.controller();
            ctrl.setText(cs == null ? L.t(this, "connect_ctrl") : L.ar(this) ? cs.replace("Controller", "يد التحكم") : cs);
            updateBadge();
        }
        if (Prefs.weather(this) && now - lastWeather > 1800000) {
            lastWeather = now;
            final double la = Prayer.lat(this), lo = Prayer.lng(this);
            new Thread(() -> {
                double[] w = Weather.fetch(la, lo);
                h.post(() -> { if (w != null) weather.setText(L.city(this) + " " + Math.round(w[0]) + "°"); else lastWeather = 0; });
            }).start();
        }
        weather.setVisibility(Prefs.weather(this) ? View.VISIBLE : View.GONE);
    }

    @Override protected void onResume() {
        super.onResume();
        if (!langBuilt.equals(L.ar(this) ? "ar" : "en")) { build(); lastMinute = -1; lastStatus = 0; lastWeather = 0; }
        else fillFavs();
        show.start(Prefs.photoSeconds(this));
        h.removeCallbacks(tick); lastMinute = -1; lastStatus = 0; tick.run();
        IntentFilter f = new IntentFilter(NotifListener.CHANGED);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(notifs, f, Context.RECEIVER_NOT_EXPORTED); else registerReceiver(notifs, f);
        PrayerAlarm.schedule(this);
    }

    @Override protected void onPause() {
        show.stop(); h.removeCallbacks(tick);
        try { unregisterReceiver(notifs); } catch (Exception ignored) { }
        super.onPause();
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        scrollFavsToStart();
    }

    @Override public void onBackPressed() { /* home stays home */ }

    @Override public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_MENU) { startActivity(new Intent(this, SettingsActivity.class)); return true; }
        return super.onKeyDown(code, e);
    }
}
