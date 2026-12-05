package com.custom.nearbytoggle;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

public class ShizukuShell {
    public static final String PREFS = "toggle_prefs";
    public static final String KEY_PKG = "target_pkg";
    public static final String DEFAULT_PKG = "com.geely.galaxy";

    public static String getTargetPackage(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_PKG, DEFAULT_PKG);
    }

    public static void setTargetPackage(Context ctx, String pkg) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_PKG, pkg.trim()).apply();
    }

    public static boolean isShizukuReady() {
        try {
            return Shizuku.pingBinder() &&
                   Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable t) {
            return false;
        }
    }

    public static String runCommand(String cmd) {
        if (!isShizukuReady()) return "NO_SHIZUKU";
        try {
            Method newProcess = Shizuku.class.getDeclaredMethod(
                    "newProcess", String[].class, String[].class, String.class);
            newProcess.setAccessible(true);
            Process p = (Process) newProcess.invoke(null, new String[]{"sh", "-c", cmd}, null, null);

            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            StringBuilder out = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                out.append(line).append("\n");
            }
            p.waitFor();
            return out.toString().trim();
        } catch (Throwable t) {
            return "ERR: " + t.getMessage();
        }
    }

    public static boolean isAllowed(Context ctx) {
        String pkg = getTargetPackage(ctx);
        String res = runCommand("cmd appops get " + pkg + " BLUETOOTH_SCAN");
        return res.contains("allow");
    }

    public static boolean toggle(Context ctx) {
        String pkg = getTargetPackage(ctx);
        boolean currentlyAllowed = isAllowed(ctx);
        String nextMode = currentlyAllowed ? "deny" : "allow";
        runCommand("cmd appops set " + pkg + " BLUETOOTH_SCAN " + nextMode +
                   " && cmd appops set " + pkg + " NEARBY_WIFI_DEVICES " + nextMode);
        return !currentlyAllowed;
    }
}
