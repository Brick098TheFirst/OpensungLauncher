# Launcher3 Universal (Opensung port)

A **universal, normal-user-APK build of LineageOS Launcher3** for Android 12+
(API 31+), using the official LineageOS `android_packages_apps_Launcher3`
`lineage-23.0` source as the application code.

- Package: **`com.opensung.launcher`**
- App label: **Launcher3**
- Min Android: **12 (API 31)**
- Target/compile SDK: 35 / 36
- Variant: **non-Quickstep** (`src` + `src_no_quickstep` + `src_build_config` + `src_plugins` + `shared/src`)
- Signed with the stable Opensung key
- Release APK: `launcher3-universal-1.1.0.apk` (version 1.1.0)

## Why this port exists

Official LineageOS Launcher3 is a Soong platform app (`Android.bp`,
`platform_apis: true`, `privileged: true`, `system_ext_specific: true`,
Quickstep/SystemUI coupling). It cannot be installed as a universal APK.

This repository keeps the **real LineageOS Launcher3 application source**
(workspace, all-apps, folders, icons, widgets, settings, provider, model,
Lineage hidden/trust apps feature) in `source/`, and adds a Gradle harness,
manifest, and a small set of compatibility shims in `port/` so it compiles
against the public Android SDK and runs as an ordinary user app on Android 12+
devices/ROMs.

## Source basis

- Upstream: https://github.com/LineageOS/android_packages_apps_Launcher3
- Branch: `lineage-23.0` (commit `ffcf81e` at time of port)
- Original code: kept under `source/` with the Apache 2.0 license
- Supporting source: AOSP `frameworks/libs/systemui/iconloaderlib` under
  `dependencies/iconloaderlib`
- Gradle harness/adapter concept based on the public
  `PolandBallHub-Operator/Launcher3-UserPort` approach (Apache 2.0), adjusted
  for LineageOS source and the `com.opensung.launcher` package.

## What was changed for the universal user-app build

See [docs/PORTING_NOTES.md](docs/PORTING_NOTES.md) for the full file-by-file
list. In short:

- `port/AndroidManifest.xml`: standard user-app manifest with HOME/DEFAULT
  intent filter, providers using `${applicationId}`, Lineage trust-apps
  activity, no privileged permissions.
- `port/src/main/java/com/android/launcher3/Flags.java`: user-app-safe values
  for AOSP aconfig flags (`Flags` generated class replacement).
- `port/src/main/java/com/android/launcher3/taskbar/TaskbarManager.java` and
  `lineageos/providers/LineageSettings.java`: compatibility shims for Lineage
  taskbar/settings references (standard `Settings.System` fallback).
- `port/src/main/java/com/android/systemui/...`, `com/android/wm/shell/...`,
  `com/google/android/msdl/...`: no-op SystemUI plugin / stats / MSDL haptics
  shims.
- `source/src/...` small compatibility patches for hidden/public SDK differences
  (detailed in docs/PORTING_NOTES.md), including:
  - `OnBackAnimationCallback`/`BackEvent` API 33+ replaced with a local
    `BackPressHandler` interface so Android 12 does not crash at class load.
  - `Stream.toList()` (Java 16) replaced with `Collectors.toList()`.
  - `android.multiuser.Flags` and `android.appwidget.flags.Flags` mapped to
    local launcher `Flags`.
  - `UserManager.get(context)` -> `getSystemService(UserManager.class)`.
  - `ActivityInfo.getComponentName()` -> explicit `ComponentName`.
  - removed `com.android.internal.R` auto-rotation check.
  - BuildConfig `APPLICATION_ID` updated to `com.opensung.launcher`.
  - app label set to `Launcher3`.
- General AndroidX dependencies from Maven (activity, fragment, preference,
  recyclerview, lifecycle, material, etc.) so the APK is self-contained.

## Build

Requirements: JDK 17, Android SDK Platform 36 + Build Tools 36.0.0.

```sh
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
printf 'storeFile=/path/to/opensung-release.jks\nstorePassword=...\nkeyAlias=opensung\nkeyPassword=...\n' > keystore.properties
./gradlew --no-daemon --max-workers=1 :app:assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

Without `keystore.properties`, the release build falls back to the local debug
keystore so it remains installable for testing.

## Install

```sh
adb install -r app/build/outputs/apk/release/app-release.apk
```

Then choose **Launcher3** as the default Home app (Settings → Apps → Default
apps → Home app, or the Home button chooser). No root, no system partition
mount and no privileged permissions are required.

## Hides the Android tablet taskbar by default

The Launcher window hides the navigation-bar/taskbar inset on Home (transient
bars can still be revealed with a bottom-edge swipe). In addition
`TaskbarHider` writes the platform/LineageOS taskbar-off settings through root
when the Opensung Manager module 7.1.0+ is installed (it pre-grants root policy
to `com.opensung.launcher`), keeping the Android taskbar hidden across apps and
reboots as well. On devices without root/module the launcher still works and
uses the non-root Home-screen hide only — never showing a root prompt.

## Verified

Smoke-tested on clean **Android 12 (API 31) x86_64 emulators**:
- phone AVD (320×640): installed as a normal APK, default HOME role, workspace
  + app icons loaded, app drawer opened via swipe up, SettingsActivity launched
  — no crashes in logcat.
- tablet AVD (1280×800, 800dp smallest width): installed, default HOME role,
  Launcher3 home rendered with dock icons and no Android taskbar visible.

## Limitations (inherent to universal user apps)

- **No Quickstep/Recents provider.** Quickstep requires platform signature,
  SystemUI/WindowManager-Shell integration and system_ext install. This port
  builds LineageOS's `src_no_quickstep` Launcher3 variant. Recents/gesture
  integration on ROMs that require Quickstep for recents is handled by the
  ROM's own fallback (or Lawnchair-style QuickSwitch on rooted devices).
- Some platform-only AOSP flags/features (private space, desktop windowing,
  taskbar overlays, generated widget previews, MSDL haptics) are disabled via
  compatibility stubs; their user-facing entry points are hidden/off.
- Widevine/Google feed is not included.
