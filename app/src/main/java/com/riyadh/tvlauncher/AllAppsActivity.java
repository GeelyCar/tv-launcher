package com.riyadh.tvlauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Every installed app, with tabs and a hold-OK menu. */
public class AllAppsActivity extends Activity {
    private static final int COLS = 6;
    private GridLayout grid;
    private TextView count;
    private final TextView[] tabs = new TextView[5];
    private int tab = 0;
    private List<Apps.App> apps;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);
        root.setLayoutDirection(L.dir(this));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF1A3150, 0xFF0D1522}));
        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(36), dp(24), dp(36), dp(16));
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout head = new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(Ui.text(this, L.t(this, "all_apps"), 26, Color.WHITE, Ui.BOLD));
        count = Ui.text(this, "", 14, 0xB3FFFFFF, null);
        count.setPaddingRelative(dp(10), 0, 0, 0);
        head.addView(count);
        head.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        String[] keys = {"tab_all", "tab_watch", "tab_games", "tab_kids", "tab_tools"};
        for (int i = 0; i < 5; i++) {
            final int k = i;
            TextView t = Ui.pill(this, L.t(this, keys[i]));
            t.setOnClickListener(v -> { tab = k; fill(); });
            t.setOnFocusChangeListener((v, has) -> {
                boolean sel = k == tab;
                v.setBackground(Ui.round(has ? Ui.GOLD : sel ? 0x59F2C14E : Ui.SOFT, dp(22)));
                ((TextView) v).setTextColor(has ? Ui.INK : Color.WHITE);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2); lp.setMarginStart(dp(8));
            head.addView(t, lp);
            tabs[i] = t;
        }
        col.addView(head);

        ScrollView sv = new ScrollView(this);
        sv.setClipToPadding(false);
        grid = new GridLayout(this);
        grid.setColumnCount(COLS);
        grid.setPadding(dp(4), dp(14), dp(4), dp(14));
        grid.setClipChildren(false);
        sv.addView(grid);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, 0, 1f); sp.topMargin = dp(10);
        col.addView(sv, sp);

        TextView hint = Ui.text(this, L.t(this, "ok_open"), 12, 0xCCFFFFFF, null);
        hint.setBackground(Ui.round(0x1AFFFFFF, dp(10)));
        hint.setPadding(dp(14), dp(8), dp(14), dp(8));
        col.addView(hint);
        setContentView(root);
    }

    @Override protected void onResume() { super.onResume(); apps = Apps.load(this); fill(); }

    private int dp(float v) { return Ui.dp(this, v); }

    private void fill() {
        grid.removeAllViews();
        List<String> kids = Prefs.kids(this);
        List<Apps.App> shown = new ArrayList<>();
        for (Apps.App a : apps) if (Apps.inTab(this, a, tab, kids)) shown.add(a);
        count.setText(shown.size() + " " + L.t(this, "installed"));
        for (int i = 0; i < 5; i++) {
            boolean sel = i == tab;
            tabs[i].setBackground(Ui.round(sel ? 0x59F2C14E : Ui.SOFT, dp(22)));
        }
        int screenW = getResources().getDisplayMetrics().widthPixels - dp(80);
        int cellW = screenW / COLS - dp(14), cellH = Math.round(cellW * 9f / 16f);
        View first = null;
        for (Apps.App a : shown) {
            LinearLayout cell = new LinearLayout(this); cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER_HORIZONTAL);
            FrameLayout t = Tiles.make(this, a, Math.round(cellW / getResources().getDisplayMetrics().density), Math.round(cellH / getResources().getDisplayMetrics().density), false);
            cell.addView(t, new LinearLayout.LayoutParams(cellW, cellH));
            TextView name = Ui.text(this, a.label, 12, Color.WHITE, Ui.MEDIUM);
            name.setSingleLine(true); name.setEllipsize(android.text.TextUtils.TruncateAt.END); name.setMaxWidth(cellW);
            name.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-2, -2); np.topMargin = dp(6);
            cell.addView(name, np);
            GridLayout.LayoutParams gp = new GridLayout.LayoutParams();
            gp.width = cellW; gp.setMargins(dp(7), dp(7), dp(7), dp(9));
            grid.addView(cell, gp);
            t.setOnClickListener(v -> Apps.launch(this, a.pkg));
            t.setOnLongClickListener(v -> { menu(a); return true; });
            if (first == null) first = t;
        }
        if (first != null) first.requestFocus();
    }

    private void menu(Apps.App a) {
        List<String> favs = Prefs.favs(this), kids = Prefs.kids(this);
        boolean fav = favs.contains(a.pkg), kid = kids.contains(a.pkg);
        String[] items = {L.t(this, "open"), L.t(this, fav ? "remove_fav" : "add_fav"), L.t(this, kid ? "unmark_kids" : "mark_kids"), L.t(this, "app_info"), L.t(this, "uninstall")};
        new AlertDialog.Builder(this, R.style.Dialog).setTitle(a.label).setItems(items, (d, w) -> {
            switch (w) {
                case 0: Apps.launch(this, a.pkg); break;
                case 1: if (fav) favs.remove(a.pkg); else favs.add(a.pkg); Prefs.setFavs(this, favs); break;
                case 2: if (kid) kids.remove(a.pkg); else kids.add(a.pkg); Prefs.setKids(this, kids); fill(); break;
                case 3: Apps.info(this, a.pkg); break;
                default: Apps.uninstall(this, a.pkg);
            }
        }).show();
    }
}
