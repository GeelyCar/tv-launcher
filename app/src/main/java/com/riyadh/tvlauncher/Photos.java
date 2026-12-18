package com.riyadh.tvlauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The built-in nature photos (assets/photos) and their credits. */
final class Photos {
    static final class Photo { String file, caption; }
    private static List<Photo> cache;

    private Photos() {}

    static synchronized List<Photo> all(Context c) {
        if (cache != null) return cache;
        List<Photo> out = new ArrayList<>();
        try (InputStream in = c.getAssets().open("photos/credits.json")) {
            byte[] b = new byte[in.available()]; int n = 0, r;
            while (n < b.length && (r = in.read(b, n, b.length - n)) > 0) n += r;
            JSONArray arr = new JSONArray(new String(b, 0, n, "UTF-8"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Photo p = new Photo(); p.file = o.getString("file");
                String t = o.optString("title", ""), a = o.optString("artist", ""), l = o.optString("license", "");
                p.caption = t + (a.isEmpty() ? "" : " · Photo: " + a) + (l.isEmpty() ? "" : " (" + l + ")");
                out.add(p);
            }
        } catch (Exception e) {
            try { for (String f : c.getAssets().list("photos")) if (f.endsWith(".jpg")) { Photo p = new Photo(); p.file = f; p.caption = ""; out.add(p); } }
            catch (Exception ignored) { }
        }
        Collections.shuffle(out);
        cache = out;
        return out;
    }

    /** Decodes a photo at screen size, using little memory. */
    static Bitmap load(Context c, Photo p, int targetW) {
        try (InputStream in = c.getAssets().open("photos/" + p.file)) {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap b = BitmapFactory.decodeStream(in, null, o);
            if (b != null && b.getWidth() > targetW * 1.5) {
                int h = Math.round(b.getHeight() * (targetW / (float) b.getWidth()));
                Bitmap s = Bitmap.createScaledBitmap(b, targetW, h, true); b.recycle(); b = s;
            }
            return b;
        } catch (Exception e) { return null; }
    }
}
