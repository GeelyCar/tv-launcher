package com.riyadh.tvlauncher;

import android.app.Notification;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

import java.util.ArrayList;
import java.util.List;

/** Counts the box's notifications for the bell in the top bar. */
public class NotifListener extends NotificationListenerService {
    static final String CHANGED = "com.riyadh.tvlauncher.NOTIFS";
    static volatile List<String[]> items = new ArrayList<>();   // {app, title, text}
    static volatile NotifListener instance;

    @Override public void onListenerConnected() { instance = this; refresh(); }
    @Override public void onListenerDisconnected() { instance = null; }
    @Override public void onNotificationPosted(StatusBarNotification sbn) { refresh(); }
    @Override public void onNotificationRemoved(StatusBarNotification sbn) { refresh(); }

    private void refresh() {
        List<String[]> out = new ArrayList<>();
        try {
            StatusBarNotification[] all = getActiveNotifications();
            if (all != null) for (StatusBarNotification s : all) {
                if (s.isOngoing() || !s.isClearable()) continue;
                if (s.getPackageName().equals(getPackageName())) continue;
                Notification n = s.getNotification();
                CharSequence t = n.extras.getCharSequence(Notification.EXTRA_TITLE), x = n.extras.getCharSequence(Notification.EXTRA_TEXT);
                String app = s.getPackageName();
                try { PackageManager pm = getPackageManager(); app = String.valueOf(pm.getApplicationLabel(pm.getApplicationInfo(app, 0))); } catch (Exception ignored) { }
                out.add(new String[]{app, t == null ? "" : t.toString(), x == null ? "" : x.toString()});
            }
        } catch (Exception ignored) { }
        items = out;
        sendBroadcast(new Intent(CHANGED).setPackage(getPackageName()));
    }

    static void clearAll() { NotifListener l = instance; if (l != null) try { l.cancelAllNotifications(); } catch (Exception ignored) { } }
}
