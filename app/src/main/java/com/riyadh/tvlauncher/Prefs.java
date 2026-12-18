package com.riyadh.tvlauncher;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** All launcher settings, stored on the box. */
final class Prefs {
    static final String[] DEFAULT_FAVS = {
        "net.mbc.shahidTV", "com.osn.go", "com.disney.disneyplus", "com.netflix.ninja",
        "com.google.android.youtube.tv", "com.thmanyah.shasha.tv", "com.easy.forview.unv", "com.overpass.racing"};
    static final String[] DEFAULT_KIDS = {"com.yodo1.crossyroad", "com.FDGEntertainment.redball4.gp", "com.overpass.racing"};

    static final int[] PHOTO_SECONDS = {10, 20, 30, 60, 300};
    static final int[] SAVER_MINUTES = {2, 5, 10, 15, 30};

    private Prefs() {}

    static SharedPreferences sp(Context c) { return c.getSharedPreferences("launcher", Context.MODE_PRIVATE); }

    static List<String> list(Context c, String key, String[] def) {
        String s = sp(c).getString(key, null);
        if (s == null) return new ArrayList<>(Arrays.asList(def));
        List<String> out = new ArrayList<>();
        for (String p : s.split(",")) if (!p.isEmpty()) out.add(p);
        return out;
    }
    static void saveList(Context c, String key, List<String> l) { sp(c).edit().putString(key, String.join(",", l)).apply(); }

    static List<String> favs(Context c) { return list(c, "favs", DEFAULT_FAVS); }
    static void setFavs(Context c, List<String> l) { saveList(c, "favs", l); }
    static List<String> kids(Context c) { return list(c, "kids", DEFAULT_KIDS); }
    static void setKids(Context c, List<String> l) { saveList(c, "kids", l); }

    static int photoSeconds(Context c) { return PHOTO_SECONDS[idx(c, "photoIdx", 2, PHOTO_SECONDS.length)]; }
    static int saverMinutes(Context c) { return SAVER_MINUTES[idx(c, "saverIdx", 1, SAVER_MINUTES.length)]; }
    static int city(Context c) { return idx(c, "city", 0, Prayer.CITIES.length); }
    static boolean flash(Context c) { return sp(c).getBoolean("flash", true); }
    static boolean clock24(Context c) { return sp(c).getBoolean("clock24", false); }
    static boolean weather(Context c) { return sp(c).getBoolean("weather", true); }

    static int idx(Context c, String key, int def, int n) { int v = sp(c).getInt(key, def); return v < 0 || v >= n ? def : v; }
    static void put(Context c, String key, int v) { sp(c).edit().putInt(key, v).apply(); }
    static void put(Context c, String key, boolean v) { sp(c).edit().putBoolean(key, v).apply(); }
}
