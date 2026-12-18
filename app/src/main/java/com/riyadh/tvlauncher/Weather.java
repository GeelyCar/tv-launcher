package com.riyadh.tvlauncher;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

/** Current weather from Open-Meteo (free, no account needed). Call off the main thread. */
final class Weather {
    private Weather() {}

    /** {temperature °C, weather code, isDay} or null */
    static double[] fetch(double lat, double lng) {
        HttpURLConnection con = null;
        try {
            URL u = new URL(String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code,is_day", lat, lng));
            con = (HttpURLConnection) u.openConnection();
            con.setConnectTimeout(8000); con.setReadTimeout(8000);
            try (InputStream in = con.getInputStream()) {
                StringBuilder sb = new StringBuilder(); byte[] buf = new byte[2048]; int n;
                while ((n = in.read(buf)) > 0) sb.append(new String(buf, 0, n, "UTF-8"));
                JSONObject cur = new JSONObject(sb.toString()).getJSONObject("current");
                return new double[]{cur.getDouble("temperature_2m"), cur.getInt("weather_code"), cur.optInt("is_day", 1)};
            }
        } catch (Exception e) { return null; } finally { if (con != null) con.disconnect(); }
    }

    static String describe(int code) {
        if (code == 0) return "Clear";
        if (code <= 3) return "Partly cloudy";
        if (code == 45 || code == 48) return "Fog";
        if (code >= 51 && code <= 67) return "Rain";
        if (code >= 80 && code <= 82) return "Showers";
        if (code >= 95) return "Thunderstorm";
        if (code >= 71 && code <= 77) return "Snow";
        return "Cloudy";
    }
}
