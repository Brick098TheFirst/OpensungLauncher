package com.android.launcher3.util;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Opensung port: hides the Android tablet taskbar on the Home screen by default.
 *
 * Two layers:
 *  1. Non-root fallback: hide the navigation-bar inset on the Launcher window
 *     (transient bars can still be revealed by swiping from the bottom edge).
 *  2. Root helper: when root is available (the Opensung Manager module pre-grants
 *     policy to this package), disable the platform/LineageOS tablet taskbar
 *     settings persistently so it stays gone across apps and reboots too.
 *     On non-root devices the su call fails immediately and silently.
 */
public final class TaskbarHider {
    private static final String TAG = "TaskbarHider";
    private static final AtomicBoolean ROOT_ATTEMPTED = new AtomicBoolean(false);

    private static final String SCRIPT =
            "/system/bin/settings put secure taskbar_enabled 0; " +
            "/system/bin/settings put global taskbar_enabled 0; " +
            "/system/bin/settings put secure taskbar_show_apps_in_app 0; " +
            "/system/bin/settings put global taskbar_show_apps_in_app 0; " +
            "C=/system/bin/content; " +
            "if $C query --uri content://lineagesettings/system --projection name " +
            "--where \"name='enable_taskbar'\" 2>/dev/null | grep -q enable_taskbar; then " +
            "$C update --uri content://lineagesettings/system --bind value:s:0 " +
            "--where \"name='enable_taskbar'\" >/dev/null 2>&1; " +
            "else " +
            "$C insert --uri content://lineagesettings/system --bind name:s:enable_taskbar " +
            "--bind value:s:0 >/dev/null 2>&1; " +
            "fi; " +
            "exit 0";

    private TaskbarHider() { }

    /** Call from Launcher onCreate/onResume. */
    public static void apply(Activity activity) {
        hideNavigationBar(activity);
        disableTaskbarWithRootOnce(activity.getApplicationContext());
    }

    private static void hideNavigationBar(Activity activity) {
        try {
            WindowInsetsController controller = activity.getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsBehavior(
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                controller.hide(WindowInsets.Type.navigationBars());
            }
        } catch (Throwable t) {
            Log.d(TAG, "Could not hide navigation bar", t);
        }
    }

    private static boolean hasUpdatedOpensungModule(Context context) {
        try {
            long version = context.getPackageManager()
                    .getPackageInfo("com.smileyface.opensung", 0).getLongVersionCode();
            // Module 7.1.0+ grants root policy to com.opensung.launcher.
            return version >= 71000;
        } catch (Throwable t) {
            return false;
        }
    }

    private static void disableTaskbarWithRootOnce(Context context) {
        if (!hasUpdatedOpensungModule(context)) return;
        if (!ROOT_ATTEMPTED.compareAndSet(false, true)) return;
        Thread thread = new Thread(() -> {
            Process process = null;
            try {
                process = new ProcessBuilder("su", "-c", SCRIPT)
                        .redirectErrorStream(true)
                        .start();
                boolean finished = process.waitFor(6, TimeUnit.SECONDS);
                if (!finished) {
                    process.destroy();
                }
            } catch (Throwable t) {
                // No su on this device (or the user declined); the non-root
                // navigation-bar hide above is still active on Home.
                Log.d(TAG, "Root taskbar disable unavailable: " + t.getMessage());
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
