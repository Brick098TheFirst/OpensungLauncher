# Porting notes — LineageOS Launcher3 lineage-23.0 to universal Android 12+ user APK

Base source: `LineageOS/android_packages_apps_Launcher3`, branch `lineage-23.0`,
commit `ffcf81e` (Android 16 base).
Target: `com.opensung.launcher`, minSdk 31 (Android 12), targetSdk 35,
compileSdk 36, non-Quickstep.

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
  `com.android.systemui.shared.Flags`,
  `com.android.wm.shell.*`, `com.android.window.flags.Flags` — user-app-safe
  no-op/disabled shims for SystemUI/Shell dependencies.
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
   - `res/values/lineage_strings.xml`: Lineage launcher label changed from
     `Trebuchet` to `Launcher3`.
   - Added `res/raw/open_source_license.txt` and license strings for the
     port's OpenSourceLicenseActivity.
6. **Taskbar hiding by default** (`port/src/main/java/com/android/launcher3/util/TaskbarHider.java`, called from `Launcher.onCreate/onResume`):
   - Non-root: hide `WindowInsets.Type.navigationBars()` with
     `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE` on the Launcher window.
   - Root (only when `com.smileyface.opensung` Manager versionCode >= 71000 is
     installed, so the module already granted policy): run a short root script
     setting `secure/global taskbar_enabled=0`,
     `secure/global taskbar_show_apps_in_app=0`, and Lineage
     `content://lineagesettings/system enable_taskbar=0`. On other devices no
     `su` is ever started, so there is no root prompt.
7. **Manifest** (`port/AndroidManifest.xml`): standard HOME/DEFAULT/MONKEY
   activity, user-installable providers with `${applicationId}` authorities,
   notification listener, settings, TrustAppsActivity; no privileged
   permissions (`BIND_APPWIDGET` etc. not required for a normal launcher
   widget host flow; widget picker uses the standard bind permission flow).

## Verification

Built with `:app:assembleRelease` and installed on a fresh
`system-images;android-31;default;x86_64` emulator (Android 12). Verified:

- install succeeds as a normal APK (no root/system image)
- default HOME role assigned via `cmd role add-role-holder`
- workspace/app icons load (`LoaderTask` completes; no crash)
- app drawer opens with swipe up, shows apps and search
- SettingsActivity launches and renders
- no `FATAL EXCEPTION` in logcat

## Rebuilding

```sh
./gradlew --no-daemon --max-workers=1 :app:assembleRelease
```

CI workflow builds/tests release APK and publishes
`launcher3-universal-<version>.apk` on tags.
