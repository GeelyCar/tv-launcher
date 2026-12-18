package com.riyadh.tvlauncher;

import android.content.Context;
import android.icu.text.SimpleDateFormat;
import android.icu.util.IslamicCalendar;
import android.icu.util.ULocale;

import java.util.Calendar;
import java.util.Date;

/** Today's prayer times for the chosen city, the next prayer, and the Hijri date. */
final class Prayer {
    /** name (Arabic), name (English), latitude, longitude */
    static final Object[][] CITIES = {
        {"الرياض", "Riyadh", 24.7136, 46.6753}, {"جدة", "Jeddah", 21.5433, 39.1728}, {"مكة المكرمة", "Makkah", 21.4225, 39.8262},
        {"المدينة المنورة", "Madinah", 24.5247, 39.5692}, {"الدمام", "Dammam", 26.4207, 50.0888}, {"الطائف", "Taif", 21.2703, 40.4158},
        {"أبها", "Abha", 18.2465, 42.5117}, {"تبوك", "Tabuk", 28.3835, 36.5662}, {"بريدة", "Buraidah", 26.3260, 43.9750},
    };
    /** indices into PrayerTimes results that are actual prayers (no sunrise) */
    static final int[] FIVE = {0, 2, 3, 4, 5};

    static final ULocale HIJRI = new ULocale("ar_SA@calendar=islamic-umalqura");
    static final ULocale HIJRI_EN = new ULocale("en@calendar=islamic-umalqura");

    private Prayer() {}

    static String cityAr(Context c) { return (String) CITIES[Prefs.city(c)][0]; }
    static String cityEn(Context c) { return (String) CITIES[Prefs.city(c)][1]; }
    static double lat(Context c) { return (Double) CITIES[Prefs.city(c)][2]; }
    static double lng(Context c) { return (Double) CITIES[Prefs.city(c)][3]; }

    static boolean isRamadan(Calendar day) {
        IslamicCalendar ic = new IslamicCalendar(HIJRI);
        ic.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
        ic.setTime(day.getTime());
        return ic.get(IslamicCalendar.MONTH) == IslamicCalendar.RAMADAN;
    }

    /** Minutes after midnight for Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha on that day. */
    static int[] times(Context c, Calendar day) {
        double tz = day.getTimeZone().getOffset(day.getTimeInMillis()) / 3600000.0;
        return new PrayerTimes(lat(c), lng(c), tz).compute(day.get(Calendar.YEAR), day.get(Calendar.MONTH) + 1, day.get(Calendar.DAY_OF_MONTH), isRamadan(day));
    }

    /** {index into PrayerTimes order, epoch millis} of the next prayer after 'now'. */
    static long[] next(Context c, long now) {
        Calendar day = Calendar.getInstance(); day.setTimeInMillis(now);
        for (int d = 0; d < 2; d++) {
            int[] t = times(c, day);
            Calendar mid = (Calendar) day.clone();
            mid.set(Calendar.HOUR_OF_DAY, 0); mid.set(Calendar.MINUTE, 0); mid.set(Calendar.SECOND, 0); mid.set(Calendar.MILLISECOND, 0);
            for (int i : FIVE) {
                long at = mid.getTimeInMillis() + t[i] * 60000L;
                if (at > now) return new long[]{i, at};
            }
            day.add(Calendar.DAY_OF_MONTH, 1);
        }
        return new long[]{0, now + 3600000L};
    }

    /** {index, epoch millis} of the prayer whose time started in the last 'withinMs', or null. */
    static long[] current(Context c, long now, long withinMs) {
        Calendar day = Calendar.getInstance(); day.setTimeInMillis(now);
        int[] t = times(c, day);
        Calendar mid = (Calendar) day.clone();
        mid.set(Calendar.HOUR_OF_DAY, 0); mid.set(Calendar.MINUTE, 0); mid.set(Calendar.SECOND, 0); mid.set(Calendar.MILLISECOND, 0);
        for (int i : FIVE) {
            long at = mid.getTimeInMillis() + t[i] * 60000L;
            if (now >= at && now - at < withinMs) return new long[]{i, at};
        }
        return null;
    }

    static String hijri(Date d) { return hijri(d, true, true); }

    static String hijri(Date d, boolean arabic, boolean weekday) {
        try {
            SimpleDateFormat f = new SimpleDateFormat((weekday ? "EEEE " : "") + "d MMMM y", arabic ? HIJRI : HIJRI_EN);
            return f.format(d) + (arabic ? " هـ" : " AH");
        } catch (Exception e) { return ""; }
    }

    static String clock(int minutes, boolean h24) {
        int h = minutes / 60 % 24, m = minutes % 60;
        if (h24) return String.format(java.util.Locale.US, "%d:%02d", h, m);
        int hh = h % 12 == 0 ? 12 : h % 12;
        return String.format(java.util.Locale.US, "%d:%02d", hh, m);
    }

    static String countdown(long ms) {
        long s = Math.max(0, ms / 1000);
        return String.format(java.util.Locale.US, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }

    static String untilArabic(long ms) {
        long min = Math.max(0, (ms + 59999) / 60000), h = min / 60, m = min % 60;
        if (h == 0) return "بعد " + m + " دقيقة";
        return "بعد " + h + " ساعة و " + m + " دقيقة";
    }
}
