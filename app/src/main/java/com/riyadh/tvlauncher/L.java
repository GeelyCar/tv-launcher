package com.riyadh.tvlauncher;

import android.content.Context;
import android.view.View;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** English / Arabic text for the launcher. Language is chosen in launcher settings. */
final class L {
    private static final Map<String, String[]> S = new HashMap<>();
    private static void p(String k, String en, String ar) { S.put(k, new String[]{en, ar}); }
    static {
        p("favourites", "Favourites", "المفضلة");
        p("fav_hint", "Hold OK to move or remove", "اضغط مطولاً على OK للنقل أو الحذف");
        p("all_apps", "All apps", "كل التطبيقات");
        p("settings", "Settings", "الإعدادات");
        p("screensaver", "Screensaver", "شاشة التوقف");
        p("next_prayer", "Next prayer", "الصلاة القادمة");
        p("left", "left", "المتبقي");
        p("now_time", "It is now time for", "حان الآن موعد");
        p("prayer", "prayer", "صلاة");
        p("press_ok", "Press OK to close", "اضغط OK للإغلاق");
        p("by_city", "Times for", "حسب توقيت");
        p("in", "in", "بعد");
        p("photo", "Photo", "صورة");
        p("of", "of", "من");
        p("installed", "installed", "تطبيق");
        p("tab_all", "All", "الكل");
        p("tab_watch", "Watch", "مشاهدة");
        p("tab_games", "Games", "ألعاب");
        p("tab_kids", "Kids", "أطفال");
        p("tab_tools", "Tools", "أدوات");
        p("open", "Open", "فتح");
        p("add_fav", "Add to favourites", "إضافة إلى المفضلة");
        p("remove_fav", "Remove from favourites", "إزالة من المفضلة");
        p("move_left", "Move left", "تحريك لليسار");
        p("move_right", "Move right", "تحريك لليمين");
        p("mark_kids", "Show in Kids", "إظهار في قسم الأطفال");
        p("unmark_kids", "Remove from Kids", "إزالة من قسم الأطفال");
        p("app_info", "App info", "معلومات التطبيق");
        p("uninstall", "Uninstall", "إلغاء التثبيت");
        p("ok_open", "OK open · Hold OK for options", "OK للفتح · اضغط مطولاً للخيارات");
        p("notifications", "Notifications", "الإشعارات");
        p("no_notifs", "No notifications", "لا توجد إشعارات");
        p("clear_all", "Clear all", "مسح الكل");
        p("close", "Close", "إغلاق");
        p("launcher", "Launcher", "المشغّل");
        p("language", "Language", "اللغة");
        p("photo_every", "Change photo every", "تغيير الصورة كل");
        p("saver_after", "Screensaver after", "شاشة التوقف بعد");
        p("city", "Prayer city", "مدينة الصلاة");
        p("flash", "Flash at prayer time", "تنبيه وقت الصلاة");
        p("clock_fmt", "Clock", "الساعة");
        p("weather", "Weather", "الطقس");
        p("on", "On", "تشغيل");
        p("off", "Off", "إيقاف");
        p("h12", "12-hour", "١٢ ساعة");
        p("h24", "24-hour", "٢٤ ساعة");
        p("seconds", "seconds", "ثانية");
        p("minutes", "minutes", "دقائق");
        p("test_flash", "Test the prayer flash", "تجربة تنبيه الصلاة");
        p("preview_saver", "Preview screensaver", "معاينة شاشة التوقف");
        p("android_settings", "Open Android TV settings", "فتح إعدادات أندرويد تي في");
        p("method", "Method: Umm al-Qura", "طريقة الحساب: أم القرى");
        p("needs_perm", "Needs permission (run the setup script)", "يحتاج إذن (شغّل ملف الإعداد)");
        p("cant_open", "This app can't be opened", "لا يمكن فتح هذا التطبيق");
        p("silent", "silent", "بدون صوت");
        p("connect_ctrl", "Connect controller", "توصيل يد التحكم");
    }

    static final String[] PRAYERS_EN = {"Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha"};
    static final String[] PRAYERS_AR = {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"};

    static final String[] ADHKAR_AR = {
        "سبحان الله وبحمده، سبحان الله العظيم", "لا إله إلا الله وحده لا شريك له", "الحمد لله رب العالمين",
        "أستغفر الله وأتوب إليه", "اللهم صلِّ وسلم على نبينا محمد", "لا حول ولا قوة إلا بالله",
        "حسبي الله لا إله إلا هو عليه توكلت", "سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر",
        "رب اغفر لي ولوالدي", "اللهم إنك عفو تحب العفو فاعف عنا", "ربنا آتنا في الدنيا حسنة وفي الآخرة حسنة وقنا عذاب النار",
        "يا حي يا قيوم برحمتك أستغيث"};

    private L() {}

    static boolean ar(Context c) { return Prefs.sp(c).getInt("lang", 0) == 1; }
    static String t(Context c, String key) { String[] v = S.get(key); return v == null ? key : v[ar(c) ? 1 : 0]; }
    static String prayer(Context c, int i) { return ar(c) ? PRAYERS_AR[i] : PRAYERS_EN[i]; }
    static Locale locale(Context c) { return ar(c) ? new Locale("ar") : Locale.US; }
    static int dir(Context c) { return ar(c) ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR; }
    static String city(Context c) { return ar(c) ? Prayer.cityAr(c) : Prayer.cityEn(c); }
    static String until(Context c, long ms) {
        long min = Math.max(0, (ms + 59999) / 60000), h = min / 60, m = min % 60;
        if (ar(c)) return h == 0 ? "بعد " + m + " دقيقة" : "بعد " + h + " ساعة و " + m + " دقيقة";
        return h == 0 ? "in " + m + " min" : "in " + h + " h " + m + " min";
    }
}
