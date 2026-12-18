package com.riyadh.tvlauncher;

/**
 * Offline prayer-time calculation (Umm al-Qura method, as used in Saudi Arabia).
 * Fajr: sun 18.5° below horizon. Dhuhr: solar noon. Asr: Shafi'i (shadow = 1x).
 * Maghrib: sunset. Isha: 90 minutes after Maghrib (120 in Ramadan).
 * Based on the well-known PrayTimes.org astronomical formulas.
 */
public final class PrayerTimes {
    public static final String[] NAMES_AR = {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"};
    public static final String[] NAMES_EN = {"Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha"};

    private final double lat, lng, tz;
    private double jDate;

    public PrayerTimes(double lat, double lng, double tzHours) { this.lat = lat; this.lng = lng; this.tz = tzHours; }

    /** Returns minutes after local midnight for Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha. */
    public int[] compute(int year, int month, int day, boolean ramadan) {
        jDate = julian(year, month, day) - lng / (15 * 24.0);
        double[] t = {5, 6, 12, 13, 18};
        for (int i = 0; i < 2; i++) {
            double[] p = dayPortion(t);
            t = new double[]{
                sunAngleTime(18.5, p[0], true),
                sunAngleTime(0.833, p[1], true),
                midDay(p[2]),
                asrTime(1, p[3]),
                sunAngleTime(0.833, p[4], false)};
        }
        int[] out = new int[6];
        for (int i = 0; i < 5; i++) out[i] = (int) Math.round((t[i] + tz - lng / 15.0) * 60);
        out[5] = out[4] + (ramadan ? 120 : 90);
        return out;
    }

    private static double[] dayPortion(double[] t) { double[] r = new double[t.length]; for (int i = 0; i < t.length; i++) r[i] = t[i] / 24.0; return r; }

    private double midDay(double t) { double eqt = sunPosition(jDate + t)[1]; return fixHour(12 - eqt); }

    private double sunAngleTime(double angle, double t, boolean ccw) {
        double[] sp = sunPosition(jDate + t); double decl = sp[0];
        double noon = midDay(t);
        double v = (-dsin(angle) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat));
        v = Math.max(-1, Math.min(1, v));
        double tt = darccos(v) / 15.0;
        return noon + (ccw ? -tt : tt);
    }

    private double asrTime(double factor, double t) {
        double decl = sunPosition(jDate + t)[0];
        double angle = -darccot(factor + dtan(Math.abs(lat - decl)));
        return sunAngleTime(angle, t, false);
    }

    /** returns {declination, equationOfTime} */
    private static double[] sunPosition(double jd) {
        double d = jd - 2451545.0;
        double g = fixAngle(357.529 + 0.98560028 * d);
        double q = fixAngle(280.459 + 0.98564736 * d);
        double l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g));
        double e = 23.439 - 0.00000036 * d;
        double ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0;
        double eqt = q / 15.0 - fixHour(ra);
        double decl = darcsin(dsin(e) * dsin(l));
        return new double[]{decl, eqt};
    }

    private static double julian(int year, int month, int day) {
        if (month <= 2) { year -= 1; month += 12; }
        double a = Math.floor(year / 100.0), b = 2 - a + Math.floor(a / 4.0);
        return Math.floor(365.25 * (year + 4716)) + Math.floor(30.6001 * (month + 1)) + day + b - 1524.5;
    }

    private static double dsin(double d) { return Math.sin(Math.toRadians(d)); }
    private static double dcos(double d) { return Math.cos(Math.toRadians(d)); }
    private static double dtan(double d) { return Math.tan(Math.toRadians(d)); }
    private static double darcsin(double x) { return Math.toDegrees(Math.asin(x)); }
    private static double darccos(double x) { return Math.toDegrees(Math.acos(x)); }
    private static double darctan2(double y, double x) { return Math.toDegrees(Math.atan2(y, x)); }
    private static double darccot(double x) { return Math.toDegrees(Math.atan(1 / x)); }
    private static double fixAngle(double a) { a = a - 360 * Math.floor(a / 360.0); return a < 0 ? a + 360 : a; }
    private static double fixHour(double a) { a = a - 24 * Math.floor(a / 24.0); return a < 0 ? a + 24 : a; }
}
