# Porting notes — LineageOS Launcher3 lineage-23.0 to universal Android 12+ user APK

Base source: `LineageOS/android_packages_apps_Launcher3`, branch `lineage-23.0`,
commit `ffcf81e` (Android 16 base).
Target: `com.opensung.launcher` (**Opensung Launcher** 2.0.0), minSdk 31
(Android 12), targetSdk 35, compileSdk 36, non-Quickstep. Base code namespace
stays `com.android.launcher3`.

## Structure

| Path | Purpose |
|---|---|
| `source/` | Official LineageOS Launcher3 source (Apache 2.0) with the small build-compat patches listed below |
| `dependencies/iconloaderlib/` | AOSP iconloaderlib resource/source needed by Launcher3 (Apache 2.0) |
| `port/` | Manifest, compatibility shims, port resources |
| `app/build.gradle` | Gradle app module wiring the source roots and signing |
| `gradlew` | Gradle 8.11.1 wrapper |

## Compatibility shims (port/src/main/java)

- `com.android.launcher3.Flags` — replaces aconfig-generated flags class;
  platform-only/experimental flags default off, core user features stay on.
- `com.android.launcher3.taskbar.TaskbarManager` — exposes `ENABLE_TASKBAR`
  URI for `DeviceProfile` without pulling Quickstep taskbar classes.
- `lineageos.providers.LineageSettings` — maps LineageSettings.System calls
  to standard `Settings.System` (the Lineage provider is not accessible to a
  regular app on non-Lineage ROMs).
- `com.android.launcher3.icons.R` — resource shim for iconloaderlib.
- `com.android.systemui.plugins.*` — plugin interfaces no-op for user app.
- `com.android.systemui.shared.system.SysUiStatsLog`,
  `com.android.systemui.shared.Flags` (`newCustomizationPickerUi()` returns
  true so `ShapesProvider` exposes the full shape list),
  `com.android.wm.shell.*`, `com.android.window.flags.Flags` — user-app-safe
  no-op/disabled shims for SystemUI/Shell dependencies.
- `com.android.launcher3.util.TaskbarHider` — tablet taskbar hide helper (see
  section 6).
- `com.opensung.launcher.*` — Opensung feature layer:
  - `OpensungPrefs` — `opensung_launcher` SharedPreferences (setup done,
    setup version, mode, hide_taskbar, icon_pack) plus Kotlin/Java bridges to
    real `LauncherPrefs` items (`SHOW_DESKTOP_LABELS`, `SHOW_DRAWER_LABELS`,
    `WORKSPACE_LOCK`, `DRAWER_OPEN_KEYBOARD`, `ALLOW_ROTATION`,
    `ALLAPPS_THEMED_ICONS`, `ThemeManager.THEMED_ICONS`,
    `ThemeManager.PREF_ICON_SHAPE`), auto-add pref, grid via
    `InvariantDeviceProfile.parseAllGridOptions` / `setCurrentGrid`, and
    `applyModePreset` for Vanilla / Opensung. `reloadModel()` calls
    `iconProvider.updateSystemState()`, `iconCache.updateIconParams()` and
    `model.forceReload()`.
  - `OpensungIconPack` — ADW/Nova/GO icon pack discovery and
    `appfilter.xml` parsing (`res/xml`, `res/raw`, `assets`), normalises
    `ComponentInfo{pkg/cls}` entries, maps component then package fallback to
    pack drawables.
  - `OpensungUi` — Jetpack Compose Material 3 theme (dynamic colours on
    Android 12+, custom typography/shapes), cards, switch rows, chip rows,
    radio rows and shape previews.
  - `OpensungSetupActivity` — 6-page Compose setup wizard (welcome, mode,
    home/app drawer, icons & shapes, taskbar, summary) with live preference
    writes. `Skip` and passing page 2 without a choice apply Vanilla defaults.
  - `OpensungSettingsActivity` — full Compose settings screen exposing all of
    the above plus intents to Lineage Trust, system Home settings and Opensung
    Manager; exported via `com.opensung.launcher.action.OPEN_SETTINGS`.
- Compose support: `org.jetbrains.kotlin.plugin.compose` 2.0.21, Compose BOM
  2024.12.01 (ui, foundation, material3, material-icons-extended) and
  `androidx.activity:activity-compose:1.10.0`; theme
  `@style/Theme.OpensungCompose` in `port/src/main/res/values/opensung_styles.xml`.
- `com.google.android.msdl.*` — no-op haptics runtime (MSDL is proprietary).
- `com.android.launcher3.settings.OpenSourceLicenseActivity` — in-app license
  viewer for the launcher settings (paired with
  `source/res/raw/open_source_license.txt` and strings).
- `com.android.app.animation.Interpolators` — platform interpolator helpers
  for user-app build.

## Source patches applied on top of LineageOS lineage-23.0

These are minimal and kept inside `source/`:

1. **API 33+/34 back callback removal from class signatures** — Android 12
   does not have `android.window.OnBackAnimationCallback` / `BackEvent`. The
   launcher previously crashed at Activity instantiation with
   `NoClassDefFoundError`.
   - `src/com/android/launcher3/util/BackPressHandler.java` now defines a
     local interface (`canHandleBack`, `onBackInvoked`, default no-op
     predictive-back methods).
   - `AbstractFloatingView` implements the local `BackPressHandler`.
   - `Launcher.getOnBackAnimationCallback()` returns `BackPressHandler`; the
     dispatch logic is unchanged. Predictive animation details are omitted,
     normal back handling works on all supported versions.
   - `AbstractSlideInView.onBackStarted()/onBackProgressed(float)` adapted.
2. **Java 16 `Stream.toList()`** (missing on Android 12 runtime) replaced with
   `Collectors.toList()` in `LoaderTask` and `WidgetRecommendationsView`.
3. **User app flags**:
   - `android.multiuser.Flags.enableMovingContentIntoPrivateSpace` mapped to
     `com.android.launcher3.Flags`.
   - `android.appwidget.flags.Flags.generatedPreviews` mapped to
     `com.android.launcher3.Flags`.
4. **Hidden framework APIs removed**:
   - `UserManager.get(context)` -> `context.getSystemService(UserManager.class)`.
   - `ActivityInfo.getComponentName()` -> `new ComponentName(pkg, name)`.
   - `SettingsActivity` auto-rotation check no longer references
     `com.android.internal.R.bool.config_supportAutoRotation` (rotation option
     is offered; default value comes from `RotationHelper`).
5. **App identity**:
   - `src_build_config/.../BuildConfig.java`: `APPLICATION_ID` changed to
     `com.opensung.launcher` for model/provider checks.
   - `res/values/lineage_strings.xml`: Lineage launcher label changed to
     `Opensung Launcher`.
   - New adaptive launcher icon (`res/mipmap-anydpi/ic_launcher.xml` with
     `res/drawable-nodpi/ic_opensung_bg.png` / `ic_opensung_fg.png` copied from
     the Opensung Manager icon).
   - Added `res/raw/open_source_license.txt` and license strings for the
     port's OpenSourceLicenseActivity.
6. **Taskbar hiding by default** (`port/src/main/java/com/android/launcher3/util/TaskbarHider.java`, called from `Launcher.onCreate/onResume` and from Opensung settings):
   - Reads `OpensungPrefs.hideTaskbar()` (default `true`).
   - Non-root, tablets only (`smallestScreenWidthDp >= 600`): hide
     `WindowInsets.Type.navigationBars()` with
     `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE` on the Launcher window; phones
     are untouched. Toggling off calls `show(navigationBars())`.
   - Root (only when `com.smileyface.opensung` Manager versionCode >= 71000 is
     installed, so the module already granted policy): run a short root script
     setting `secure/global taskbar_enabled=0`,
     `secure/global taskbar_show_apps_in_app=0`, and Lineage
     `content://lineagesettings/system enable_taskbar=0`. On other devices no
     `su` is ever started, so there is no root prompt.
7. **Manifest** (`port/AndroidManifest.xml`): standard HOME/DEFAULT/MONKEY
   activity, user-installable providers with `${applicationId}` authorities,
   notification listener, settings, TrustAppsActivity, OpensungSetupActivity
   (non-exported), OpensungSettingsActivity (exported with
   `com.opensung.launcher.action.OPEN_SETTINGS`); no privileged permissions
   (`BIND_APPWIDGET` etc. not required for a normal launcher widget host flow;
   widget picker uses the standard bind permission flow).
8. **Opensung feature hooks**:
   - `Launcher.onCreate`: if `OpensungPrefs.isSetupDone(this)` is false, start
     `OpensungSetupActivity` with `NEW_TASK | CLEAR_TASK` and `finish()`
     before model initialization. `onStart`/`onResume`/`onPause`/`onStop`/
     `onDestroy`/`onSaveInstanceState`/`onNewIntent` return early (after
     `super`) when `mModel == null` so the redirect path tears down cleanly
     without NPEs. `TaskbarHider.apply(this)` runs in `onCreate` and
     `onResume`.
   - `icons/LauncherIconProvider.java`: overrides `getIcon(ComponentInfo, int)`,
     `getIcon(ApplicationInfo, int)` and `loadAppInfoIcon` to return icon-pack
     drawables from `OpensungIconPack` when a pack is selected; appends the
     selected pack name to `updateSystemState()` so icon cache freshness
     changes and icons are reloaded when switching packs.
   - `shapes/ShapesProvider.kt`: keeps the 5 upstream shapes (Circle, Square,
     4-sided cookie, 7-sided cookie, Arch) and adds 9 more
     (`squircle`, `rounded_square`, `teardrop`, `hexagon`, `octagon`,
     `diamond`, `leaf`, `shield`, `star`) with paths and scales, exposed when
     `Flags.newCustomizationPickerUi()` and `enableLauncherIconShapes()` are
     true.
   - `res/xml/launcher_preferences.xml`: adds an "Opensung Launcher"
     preference row at the end that launches OpensungSettingsActivity via
     `com.opensung.launcher.action.OPEN_SETTINGS`.
   - `res/xml/launcher_preferences.xml` and setup summary rely on existing
     Launcher3 preference keys: `pref_workspace_lock`,
     `pref_allapps_themed_icons`, `pref_drawer_open_keyboard`,
     `pref_desktop_show_labels`, `pref_drawer_show_labels`, `themed_icons`,
     `icon_shape_model`, `idp_grid_name`, `pref_add_icon_to_home`,
     `pref_allowRotation`.

## Verification

Built with `:app:assembleRelease` (Opensung Launcher 2.0.0) and tested on fresh
`system-images;android-31;default;x86_64` emulators (Android 12):

- Phone AVD (320×640):
  - install succeeds as a normal APK; default HOME role assigned; first launch
    redirects to OpensungSetupActivity with no crash.
  - setup wizard pages all render; selecting Opensung persists squircle/cookie
    shape, themed icons and writes LauncherPrefs (dialog summaries confirm
    "Opensung", "four_sided_cookie", "Themed icons On").
  - Vanilla flow / Skip keeps stock icon look; setup does not reappear.
  - Launcher home and app drawer load; squircle shape visually confirmed.
  - Opensung Settings opens from the action intent and from Launcher
    Settings → Opensung Launcher; presets, 14 shape previews, grid chips,
    toggles and all sections scroll without crash.
  - Synthetic ADW icon pack (appfilter.xml with 3 component entries) detected,
    selected, and Settings/Gallery/Clock icons replaced live on Home and in
    the drawer; no crash.
- Tablet AVD (1280×800, 800dp smallest width):
  - setup wizard renders and completes; home screen shows 4-sided cookie
    icons and no Android taskbar visible; no root/module installed and no root
    prompt.
- No `FATAL EXCEPTION` in logcat for any flow above.

## Rebuilding

```sh
./gradlew --no-daemon --max-workers=1 :app:assembleRelease
```

CI workflow builds/tests release APK and publishes
`launcher3-universal-<version>.apk` on tags.
