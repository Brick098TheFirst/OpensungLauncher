package lineageos.providers;

import android.content.ContentResolver;
import android.net.Uri;
import android.provider.Settings;

/** Public user-app fallback for LineageSettings.System (uses standard Settings.System). */
public final class LineageSettings {
    private LineageSettings() { }

    public static final class System {
        private System() { }
        public static final String ENABLE_TASKBAR = "enable_taskbar";
        public static final String NAVIGATION_BAR_MODE = "navigation_bar_mode";
        public static final Uri CONTENT_URI = Settings.System.CONTENT_URI;

        public static Uri getUriFor(String key) {
            return Settings.System.getUriFor(key);
        }

        public static int getInt(ContentResolver cr, String key, int def) {
            return Settings.System.getInt(cr, key, def);
        }

        public static int getInt(ContentResolver cr, String key, int def, int userHandle) {
            return Settings.System.getInt(cr, key, def);
        }
    }
}
