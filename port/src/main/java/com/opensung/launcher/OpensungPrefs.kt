package com.opensung.launcher

import android.content.Context
import android.util.Log
import com.android.launcher3.InvariantDeviceProfile
import com.android.launcher3.LauncherAppState
import com.android.launcher3.LauncherPrefs
import com.android.launcher3.graphics.ThemeManager
import com.android.launcher3.shapes.ShapesProvider

/**
 * Opensung Launcher preferences and bridges into Launcher3's own preference system.
 * Everything written here takes effect live in Launcher3.
 */
object OpensungPrefs {
    private const val TAG = "OpensungPrefs"
    private const val SP = "opensung_launcher"
    private const val CURRENT_SETUP = 2
    const val MODE_VANILLA = "vanilla"
    const val MODE_OPENSUng = "opensung"

    @JvmStatic
    fun prefs(c: Context) = c.getSharedPreferences(SP, Context.MODE_PRIVATE)

    @JvmStatic
    fun isSetupDone(c: Context): Boolean {
        val p = prefs(c)
        return p.getBoolean("setup_done", false) && p.getInt("setup_version", 0) >= CURRENT_SETUP
    }

    @JvmStatic
    fun finishSetup(c: Context) {
        prefs(c).edit().putBoolean("setup_done", true).putInt("setup_version", CURRENT_SETUP).apply()
    }

    @JvmStatic
    fun resetSetup(c: Context) {
        prefs(c).edit().putBoolean("setup_done", false).apply()
    }

    @JvmStatic
    fun mode(c: Context): String = prefs(c).getString("mode", "") ?: ""

    @JvmStatic
    fun setMode(c: Context, mode: String) {
        prefs(c).edit().putString("mode", mode).apply()
    }

    @JvmStatic
    fun hideTaskbar(c: Context): Boolean = prefs(c).getBoolean("hide_taskbar", true)

    @JvmStatic
    fun setHideTaskbar(c: Context, hide: Boolean) {
        prefs(c).edit().putBoolean("hide_taskbar", hide).apply()
    }

    @JvmStatic
    fun iconPack(c: Context): String = prefs(c).getString("icon_pack", "") ?: ""

    @JvmStatic
    fun setIconPack(c: Context, pkg: String) {
        prefs(c).edit().putString("icon_pack", pkg).apply()
        reloadModel(c)
    }

    // --- Launcher3 prefs -------------------------------------------------------

    @JvmStatic
    fun showDesktopLabels(c: Context): Boolean = LauncherPrefs.get(c).get(LauncherPrefs.SHOW_DESKTOP_LABELS)

    @JvmStatic
    fun setShowDesktopLabels(c: Context, on: Boolean) {
        LauncherPrefs.get(c).putSync(LauncherPrefs.SHOW_DESKTOP_LABELS to on)
        reloadModel(c)
    }

    @JvmStatic
    fun showDrawerLabels(c: Context): Boolean = LauncherPrefs.get(c).get(LauncherPrefs.SHOW_DRAWER_LABELS)

    @JvmStatic
    fun setShowDrawerLabels(c: Context, on: Boolean) {
        LauncherPrefs.get(c).putSync(LauncherPrefs.SHOW_DRAWER_LABELS to on)
        reloadModel(c)
    }

    @JvmStatic
    fun workspaceLock(c: Context): Boolean = LauncherPrefs.get(c).get(LauncherPrefs.WORKSPACE_LOCK)

    @JvmStatic
    fun setWorkspaceLock(c: Context, on: Boolean) {
        LauncherPrefs.get(c).putSync(LauncherPrefs.WORKSPACE_LOCK to on)
    }

    @JvmStatic
    fun drawerOpenKeyboard(c: Context): Boolean = LauncherPrefs.get(c).get(LauncherPrefs.DRAWER_OPEN_KEYBOARD)

    @JvmStatic
    fun setDrawerOpenKeyboard(c: Context, on: Boolean) {
        LauncherPrefs.get(c).putSync(LauncherPrefs.DRAWER_OPEN_KEYBOARD to on)
        reloadModel(c)
    }

    @JvmStatic
    fun allowRotation(c: Context): Boolean = LauncherPrefs.get(c).get(LauncherPrefs.ALLOW_ROTATION)

    @JvmStatic
    fun setAllowRotation(c: Context, on: Boolean) {
        LauncherPrefs.get(c).putSync(LauncherPrefs.ALLOW_ROTATION to on)
    }

    @JvmStatic
    fun autoAddIcons(c: Context): Boolean = c.getSharedPreferences("com.android.launcher3.prefs", Context.MODE_PRIVATE)
        .getBoolean("pref_add_icon_to_home", true)

    @JvmStatic
    fun setAutoAddIcons(c: Context, on: Boolean) {
        c.getSharedPreferences("com.android.launcher3.prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("pref_add_icon_to_home", on).apply()
    }

    @JvmStatic
    fun themedIcons(c: Context): Boolean = LauncherPrefs.get(c).get(ThemeManager.THEMED_ICONS)

    @JvmStatic
    fun setThemedIcons(c: Context, on: Boolean) {
        LauncherPrefs.get(c).putSync(ThemeManager.THEMED_ICONS to on)
    }

    @JvmStatic
    fun themedDrawerIcons(c: Context): Boolean = LauncherPrefs.get(c).get(LauncherPrefs.ALLAPPS_THEMED_ICONS)

    @JvmStatic
    fun setThemedDrawerIcons(c: Context, on: Boolean) {
        LauncherPrefs.get(c).putSync(LauncherPrefs.ALLAPPS_THEMED_ICONS to on)
        reloadModel(c)
    }

    @JvmStatic
    fun iconShape(c: Context): String = LauncherPrefs.get(c).get(ThemeManager.PREF_ICON_SHAPE)

    @JvmStatic
    fun setIconShape(c: Context, key: String) {
        LauncherPrefs.get(c).putSync(ThemeManager.PREF_ICON_SHAPE to key)
    }

    data class ShapeChoice(val key: String, val title: String)
    data class PackChoice(val packageName: String, val label: String, val mappedCount: Int)
    data class GridChoice(val name: String, val label: String)

    @JvmStatic
    fun shapeChoices(): List<ShapeChoice> {
        val out = ArrayList<ShapeChoice>()
        out.add(ShapeChoice("", "System default"))
        val titles = mapOf(
            "squircle" to "Squircle",
            "circle" to "Circle",
            "square" to "Stock square",
            "four_sided_cookie" to "4-sided cookie",
            "seven_sided_cookie" to "7-sided cookie",
            "arch" to "Arch",
            "teardrop" to "Teardrop",
            "hexagon" to "Hexagon",
            "octagon" to "Octagon",
            "diamond" to "Diamond",
            "leaf" to "Leaf",
            "shield" to "Shield",
            "star" to "Star",
        )
        for (shape in ShapesProvider.iconShapes) {
            out.add(ShapeChoice(shape.key, titles[shape.key] ?: shape.title.replaceFirstChar { it.uppercase() }))
        }
        return out
    }

    @JvmStatic
    fun installedPacks(c: Context): List<PackChoice> {
        val out = ArrayList<PackChoice>()
        out.add(PackChoice("", "System default", 0))
        for (pack in OpensungIconPack.installedPacks(c)) {
            out.add(PackChoice(pack.packageName, pack.label, pack.mappedCount))
        }
        return out
    }

    @JvmStatic
    fun gridChoices(c: Context): List<GridChoice> {
        val out = ArrayList<GridChoice>()
        return try {
            val idp = LauncherAppState.getIDP(c)
            val current = idp.numColumns.toString() + "x" + idp.numRows
            for (go in idp.parseAllGridOptions(c)) {
                out.add(GridChoice(go.name, "${go.numColumns} × ${go.numRows}"))
            }
            if (out.isEmpty()) out.add(GridChoice(current, current.replace("x", " × ")))
            out
        } catch (t: Throwable) {
            Log.w(TAG, "gridChoices failed", t)
            out
        }
    }

    @JvmStatic
    fun currentGridName(c: Context): String {
        return try {
            val idp = LauncherAppState.getIDP(c)
            val matches = idp.parseAllGridOptions(c).filter {
                it.numColumns == idp.numColumns && it.numRows == idp.numRows
            }
            matches.firstOrNull()?.name ?: ""
        } catch (t: Throwable) { "" }
    }

    @JvmStatic
    fun setGrid(c: Context, name: String) {
        try {
            LauncherAppState.getIDP(c).setCurrentGrid(c, name)
        } catch (t: Throwable) {
            Log.w(TAG, "setGrid failed", t)
            c.getSharedPreferences("com.android.launcher3.prefs", Context.MODE_PRIVATE)
                .edit().putString("idp_grid_name", name).apply()
        }
    }

    @JvmStatic
    fun applyModePreset(c: Context, mode: String) {
        setMode(c, mode)
        val lp = LauncherPrefs.get(c)
        val opensung = mode == MODE_OPENSUng
        lp.putSync(
            LauncherPrefs.SHOW_DESKTOP_LABELS to true,
            LauncherPrefs.SHOW_DRAWER_LABELS to true,
            LauncherPrefs.WORKSPACE_LOCK to false,
            LauncherPrefs.DRAWER_OPEN_KEYBOARD to false,
            LauncherPrefs.ALLAPPS_THEMED_ICONS to opensung,
            ThemeManager.THEMED_ICONS to opensung,
            ThemeManager.PREF_ICON_SHAPE to if (opensung) "four_sided_cookie" else "",
        )
        c.getSharedPreferences("com.android.launcher3.prefs", Context.MODE_PRIVATE)
            .edit().putBoolean("pref_add_icon_to_home", true).apply()
        if (!opensung) {
            prefs(c).edit().putString("icon_pack", "").apply()
        }
        reloadModel(c)
    }

    @JvmStatic
    fun reloadModel(c: Context) {
        try {
            val app = LauncherAppState.getInstance(c)
            app.iconProvider.updateSystemState()
            val idp = app.invariantDeviceProfile
            app.iconCache.updateIconParams(idp.fillResIconDpi, idp.iconBitmapSize)
            app.model.forceReload()
        } catch (t: Throwable) {
            Log.w(TAG, "reloadModel skipped", t)
        }
    }
}
