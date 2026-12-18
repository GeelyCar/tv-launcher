package com.riyadh.tvlauncher;

import android.content.Context;
import android.hardware.BatteryState;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.view.InputDevice;

/** Network and game-controller status for the top bar. */
final class Status {
    private Status() {}

    /** e.g. "Wi-Fi · Excellent", "Ethernet · Connected", "No internet" */
    static String network(Context c) {
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network n = cm.getActiveNetwork();
            NetworkCapabilities nc = n == null ? null : cm.getNetworkCapabilities(n);
            if (nc == null) return "No connection";
            boolean online = nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return "Ethernet · " + (online ? "Connected" : "No internet");
            if (nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                WifiManager wm = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                WifiInfo wi = wm.getConnectionInfo();
                String name = wi == null ? "" : wi.getSSID();
                if (name == null || name.contains("unknown")) name = "Wi-Fi"; else name = name.replace("\"", "");
                int level = wi == null ? 0 : WifiManager.calculateSignalLevel(wi.getRssi(), 5);
                String[] words = {"Weak", "Weak", "Fair", "Good", "Excellent"};
                return name + " · " + (online ? words[Math.max(0, Math.min(4, level))] : "No internet");
            }
            return online ? "Connected" : "No internet";
        } catch (Exception e) { return "Network"; }
    }

    static boolean isEthernet(Context c) {
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkCapabilities nc = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return nc != null && nc.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET);
        } catch (Exception e) { return false; }
    }

    /** "PS4 · 80%" for the first connected game controller, or null. */
    static String controller() {
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice d = InputDevice.getDevice(id);
            if (d == null || d.isVirtual()) continue;
            int s = d.getSources();
            // a real controller has analogue sticks (joystick source); TV remotes only have a d-pad
            if ((s & InputDevice.SOURCE_JOYSTICK) != InputDevice.SOURCE_JOYSTICK) continue;
            String name = d.getName() == null ? "Controller" : d.getName();
            String low = name.toLowerCase();
            if (low.contains("remote") || low.contains("rc") && low.length() < 12 || low.contains("keyboard")) continue;
            String shortName = name.toLowerCase().contains("wireless controller") || name.toLowerCase().contains("dualshock") ? "PS4" : "Controller";
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    BatteryState b = d.getBatteryState();
                    if (b != null && b.isPresent() && !Float.isNaN(b.getCapacity())) return shortName + " · " + Math.round(b.getCapacity() * 100) + "%";
                } catch (Exception ignored) { }
            }
            return shortName;
        }
        return null;
    }
}
