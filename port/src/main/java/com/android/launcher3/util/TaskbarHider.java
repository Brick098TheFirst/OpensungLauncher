package com.android.launcher3.util;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import com.opensung.launcher.OpensungPrefs;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** Opensung port: hides the Android tablet taskbar on Home by default (toggleable in settings). */
public final class TaskbarHider {
    private static final String TAG = "TaskbarHider";
    private static final AtomicBoolean ROOT_APPLIED_HIDE = new AtomicBoolean(false);
    private static final AtomicBoolean ROOT_APPLIED_SHOW = new AtomicBoolean(false);

    private static String script(boolean hide) {
        String v = hide ? "0" : "1";
        return "/system/bin/settings put secure taskbar_enabled " + v + "; " +
                "/system/bin/settings put global taskbar_enabled " + v + "; " +
                "/system/bin/settings put secure taskbar_show_apps_in_app " + v + "; " +
                "/system/bin/settings put global taskbar_show_apps_in_app " + v + "; " +
                "C=/system/bin/content; " +
                "if $C query --uri content://lineagesettings/system --projection name " +
                "--where \"name='enable_taskbar'\" 2>/dev/null | grep -q enable_taskbar; then " +
                "$C update --uri content://lineagesettings/system --bind value:s:" + v + " " +
                "--where \"name='enable_taskbar'\" >/dev/null 2>&1; " +
                "else " +
                "$C insert --uri content://lineagesettings/system --bind name:s:enable_taskbar " +
                "--bind value:s:" + v + " >/dev/null 2>&1; " +
                "fi; exit 0";
    }

    private TaskbarHider() { }

    /** Call from Launcher onCreate/onResume and from Opensung settings. */
    public static void apply(Activity activity) {
        boolean hide = OpensungPrefs.hideTaskbar(activity);
        boolean isTablet = activity.getResources().getConfiguration().smallestScreenWidthDp >= 600;
        if (isTablet) {
            setNavigationBarHidden(activity, hide);
        }
        if (hide) {
            applyRootOnce(activity.getApplicationContext(), true);
        } else {
            applyRootOnce(activity.getApplicationContext(), false);
        }
    }

    private static void setNavigationBarHidden(Activity activity, boolean hide) {
        try {
            WindowInsetsController controller = activity.getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                if (hide) {
                    controller.hide(WindowInsets.Type.navigationBars());
                } else {
                    controller.show(WindowInsets.Type.navigationBars());
                }
            }
        } catch (Throwable t) {
            Log.d(TAG, "Could not change navigation bar", t);
        }
    }

    private static boolean hasUpdatedOpensungModule(Context context) {
        try {
            long version = context.getPackageManager()
                    .getPackageInfo("com.smileyface.opensung", 0).getLongVersionCode();
            return version >= 71000;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void applyRootOnce(Context context, boolean hide) {
        if (!hasUpdatedOpensungModule(context)) return;
        AtomicBoolean flag = hide ? ROOT_APPLIED_HIDE : ROOT_APPLIED_SHOW;
        if (!flag.compareAndSet(false, true)) return;
        Thread thread = new Thread(() -> {
            Process process = null;
            try {
                process = new ProcessBuilder("su", "-c", script(hide))
                        .redirectErrorStream(true).start();
                boolean finished = process.waitFor(6, TimeUnit.SECONDS);
                if (!finished) process.destroy();
            } catch (Throwable t) {
                Log.d(TAG, "Root taskbar change unavailable: " + t.getMessage());
            } finally {
                if (process != null) {
                    try { process.destroy(); } catch (Throwable ignored) { }
                }
            }
        }, "opensung-taskbar");
        thread.setDaemon(true);
        thread.start();
    }
}
