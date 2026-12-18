package com.riyadh.tvlauncher;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The installed apps that can be opened, with their banners and icons. */
final class Apps {
    static final class App {
        String pkg, label; Drawable banner, icon; int category; boolean tv;
    }

    private Apps() {}

    static List<App> load(Context c) {
        PackageManager pm = c.getPackageManager();
        Map<String, App> map = new HashMap<>();
        for (String cat : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(cat);
            for (ResolveInfo ri : pm.queryIntentActivities(i, 0)) {
                String p = ri.activityInfo.packageName;
                if (p.equals(c.getPackageName()) || map.containsKey(p)) continue;
                if (p.equals("com.google.android.apps.tv.launcherx") || p.equals("com.google.android.tvlauncher")) continue;
                App a = new App();
                a.pkg = p;
                a.tv = cat.equals(Intent.CATEGORY_LEANBACK_LAUNCHER);
                a.label = String.valueOf(ri.loadLabel(pm));
                try { a.banner = ri.activityInfo.loadBanner(pm); } catch (Exception e) { a.banner = null; }
                if (a.banner == null) try { a.banner = pm.getApplicationBanner(p); } catch (Exception e) { a.banner = null; }
                a.icon = ri.loadIcon(pm);
                ApplicationInfo ai = ri.activityInfo.applicationInfo;
                a.category = ai.category;
                map.put(p, a);
            }
        }
        List<App> out = new ArrayList<>(map.values());
        Collections.sort(out, (x, y) -> x.label.compareToIgnoreCase(y.label));
        return out;
    }

    static App find(List<App> all, String pkg) { for (App a : all) if (a.pkg.equals(pkg)) return a; return null; }

    static void launch(Context c, String pkg) {
        PackageManager pm = c.getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        if (i == null) { Toast.makeText(c, "This app can't be opened", Toast.LENGTH_SHORT).show(); return; }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { c.startActivity(i); } catch (ActivityNotFoundException e) { Toast.makeText(c, "This app can't be opened", Toast.LENGTH_SHORT).show(); }
    }

    static void info(Context c, String pkg) {
        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + pkg)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { c.startActivity(i); } catch (Exception e) { Toast.makeText(c, "App info not available", Toast.LENGTH_SHORT).show(); }
    }

    static void uninstall(Context c, String pkg) {
        Intent i = new Intent(Intent.ACTION_DELETE, Uri.parse("package:" + pkg)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { c.startActivity(i); } catch (Exception e) { Toast.makeText(c, "Can't uninstall from here", Toast.LENGTH_SHORT).show(); }
    }

    /** Opens the TV's "pair a remote or accessory" screen (Bluetooth controllers). */
    static void pairController(Context c) {
        Intent[] tries = {
            new Intent().setClassName("com.android.tv.settings", "com.android.tv.settings.accessories.AddAccessoryActivity"),
            new Intent("android.settings.BLUETOOTH_PAIRING_SETTINGS"),
            new Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
            new Intent(Settings.ACTION_SETTINGS)};
        for (Intent i : tries) {
            try { c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return; } catch (Exception ignored) { }
        }
    }

    static void androidSettings(Context c) {
        try { c.startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
        catch (Exception e) { Toast.makeText(c, "Settings not available", Toast.LENGTH_SHORT).show(); }
    }

    /** 0 all, 1 watch, 2 games, 3 kids, 4 tools */
    static boolean inTab(Context c, App a, int tab, List<String> kids) {
        switch (tab) {
            case 1: return a.category == ApplicationInfo.CATEGORY_VIDEO || a.category == ApplicationInfo.CATEGORY_AUDIO || a.category == ApplicationInfo.CATEGORY_NEWS
                    || a.pkg.contains("shahid") || a.pkg.contains("osn") || a.pkg.contains("netflix") || a.pkg.contains("disney") || a.pkg.contains("youtube") || a.pkg.contains("thmanyah");
            case 2: return a.category == ApplicationInfo.CATEGORY_GAME;
            case 3: return kids.contains(a.pkg);
            case 4: return !inTab(c, a, 1, kids) && a.category != ApplicationInfo.CATEGORY_GAME;
            default: return true;
        }
    }
}
