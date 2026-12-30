package com.android.launcher3.taskbar;

import android.net.Uri;
import lineageos.providers.LineageSettings;

/** Minimal taskbar constant shim for the non-Quickstep universal port. */
public final class TaskbarManager {
    private TaskbarManager() { }
    public static final Uri ENABLE_TASKBAR =
            LineageSettings.System.getUriFor(LineageSettings.System.ENABLE_TASKBAR);
}
