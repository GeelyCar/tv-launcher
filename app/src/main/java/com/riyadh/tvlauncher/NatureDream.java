package com.riyadh.tvlauncher;

import android.service.dreams.DreamService;

/** The system screensaver: nature slideshow with clock and next prayer. */
public class NatureDream extends DreamService {
    private SaverLayout layout;

    @Override public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        layout = new SaverLayout(this);
        setContentView(layout);
    }

    @Override public void onDreamingStarted() { super.onDreamingStarted(); if (layout != null) layout.start(); }
    @Override public void onDreamingStopped() { if (layout != null) layout.stop(); super.onDreamingStopped(); }
}
