package com.riyadh.tvlauncher;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Full-screen nature photos that cross-fade from one to the next. */
class SlideshowView extends FrameLayout {
    interface Listener { void onPhoto(int index, int count, String caption); }

    private final ImageView a, b;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private List<Photos.Photo> photos;
    private int index = -1, intervalMs = 30000;
    private boolean showingA = true, running;
    private Bitmap bmA, bmB;
    private Listener listener;

    private final Runnable tick = new Runnable() { @Override public void run() { next(); h.postDelayed(this, intervalMs); } };

    SlideshowView(Context c) {
        super(c);
        a = img(c); b = img(c); b.setAlpha(0f);
        addView(a, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(b, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        setBackgroundColor(0xFF1D3B5A);
    }

    private static ImageView img(Context c) { ImageView v = new ImageView(c); v.setScaleType(ImageView.ScaleType.CENTER_CROP); return v; }

    void setListener(Listener l) { listener = l; }

    void start(int intervalSeconds) {
        intervalMs = Math.max(5, intervalSeconds) * 1000;
        if (photos == null) photos = Photos.all(getContext());
        if (photos.isEmpty()) return;
        running = true;
        h.removeCallbacks(tick);
        if (index < 0) next();
        h.postDelayed(tick, intervalMs);
    }

    void stop() { running = false; h.removeCallbacks(tick); }

    void next() {
        if (photos == null || photos.isEmpty()) return;
        final int i = (index + 1) % photos.size();
        final Photos.Photo p = photos.get(i);
        final int w = Math.max(960, getResources().getDisplayMetrics().widthPixels);
        io.execute(() -> {
            final Bitmap bm = Photos.load(getContext(), p, w);
            h.post(() -> show(i, p, bm));
        });
    }

    private void show(int i, Photos.Photo p, Bitmap bm) {
        if (bm == null) { index = i; return; }
        index = i;
        final ImageView in = showingA ? b : a, out = showingA ? a : b;
        final Bitmap old = showingA ? bmB : bmA;
        in.setImageBitmap(bm);
        if (showingA) bmB = bm; else bmA = bm;
        in.animate().alpha(1f).setDuration(1600).start();
        out.animate().alpha(0f).setDuration(1600).withEndAction(() -> {
            out.setImageDrawable(null);
            if (old != null && old != bm) old.recycle();
            if (showingA) bmA = null; else bmB = null;
        }).start();
        showingA = !showingA;
        if (listener != null) listener.onPhoto(i, photos.size(), p.caption);
    }

    @Override protected void onDetachedFromWindow() { super.onDetachedFromWindow(); stop(); }
}
