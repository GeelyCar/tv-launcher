package com.riyadh.tvlauncher;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;

/** Shows the screensaver right away (from Settings → Preview). Any button closes it. */
public class PreviewActivity extends Activity {
    private SaverLayout layout;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        layout = new SaverLayout(this);
        setContentView(layout);
    }
    @Override protected void onResume() { super.onResume(); layout.start(); }
    @Override protected void onPause() { layout.stop(); super.onPause(); }
    @Override public boolean onKeyDown(int code, KeyEvent e) { finish(); return true; }
}
