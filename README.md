# Opensung Launcher (LineageOS Launcher3 universal port)

**Opensung Launcher** is a universal, normal-user-APK build of the real
**LineageOS Launcher3** source for Android 12+ (API 31+), rebranded and
extended with a first-run setup wizard, Samsung/One UI-inspired
customisation, icon packs, icon shapes and an extensive Opensung Settings app
— while staying a genuine Launcher3 workspace, model, database, widget host
and provider.

- App label: **Opensung Launcher**
- Package: **`com.opensung.launcher`**
- Version: **2.0.0** (versionCode 3)
- Min Android: **12 (API 31)**
- Target/compile SDK: **35 / 36**
- Variant: **non-Quickstep** (`src` + `src_no_quickstep` + `src_build_config` + `src_plugins` + `shared/src`)
- Signed with the stable Opensung key
- Release APK: `launcher3-universal-2.0.0.apk`

## Why this port exists

Official LineageOS Launcher3 is a Soong platform app (`Android.bp`,
`platform_apis: true`, `privileged: true`, `system_ext_specific: true`,
Quickstep/SystemUI coupling). It cannot be installed as a universal APK.

This repository keeps the **real LineageOS Launcher3 application source**
(workspace, all-apps, folders, icons, widgets, settings, provider, model,
Lineage hidden/trust apps feature) in `source/`, and adds a Gradle harness,
manifest, Opensung UI/feature layer and a small set of compatibility shims in
`port/` so it compiles against the public Android SDK and runs as an ordinary
user app on Android 12+ devices/ROMs.

## First-run setup (Vanilla or Opensung)

On first install the Launcher opens the **Opensung Setup** wizard (Jetpack
Compose):

1. Welcome and overview.
2. **Choose your starting point**:
   - **Opensung** (recommended) — One UI-inspired preset: squircle/4-sided
     cookie icons, themed icons (Home + drawer), labels on, taskbar hidden.
   - **Vanilla Launcher3** — stock LineageOS Launcher3 defaults (system icon
     shape, full-colour icons, labels on). Every Opensung feature can still be
     enabled later.
   - Skipping, or pressing Next without choosing, applies the **Vanilla**
     defaults.
3. **Home & app drawer** — pick a supported workspace grid, labels on Home /
   drawer, lock layout, rotation, auto-add new apps, keyboard on drawer open.
4. **Icons & shapes** — 14 selectable icon shapes with live previews, themed
   icons (Home + drawer), and ADW/Nova/Lawnchair-compatible icon packs.
5. **Samsung-style taskbar control** — hide the Android tablet taskbar (ON by
   default).
6. **Summary** — review choices and open the Launcher or Opensung Settings.

Every choice writes the real Launcher3 preferences (`LauncherPrefs`) or
Opensung preferences and takes effect live. The wizard can be replayed any
time from Opensung Settings, and opens automatically again after an upgrade
that bumps the setup version.

## Opensung Settings

Reachable from the wizard, from **Launcher settings → Opensung Launcher**, or
via the exported intent action
`com.opensung.launcher.action.OPEN_SETTINGS`. Sections:

- **Mode & setup** — switch between Opensung / Vanilla presets, replay setup.
- **Home layout** — grid picker (`idp_grid_name` via
  `InvariantDeviceProfile.setCurrentGrid`), labels, lock layout, rotation,
  auto-add icons, drawer keyboard, themed drawer icons.
- **Icons & shapes** — 14 adaptive icon shapes (Circle, Stock square, 4-sided
  cookie, 7-sided cookie, Arch, Squircle, Rounded square, Teardrop, Hexagon,
  Octagon, Diamond, Leaf, Shield, Star) with custom Compose previews; shape is
  applied by Launcher3's ThemeManager.
- **Theme & Material You** — themed icons on Home and drawer, shortcut to
  system wallpaper/colours.
- **Icon packs** — detects installed ADW (`org.adw.launcher.THEMES`), Nova and
  GO launcher icon packs, parses `appfilter.xml` from `res/xml`, `res/raw` or
  `assets`, maps component/package entries to pack drawables through
  `LauncherIconProvider`, and rebuilds the icon cache when changed.
- **Taskbar & display** — hide Android tablet taskbar toggle.
- **Companions** — Launch Lineage Trust (Hidden & Protected apps), system
  Home settings, Opensung Manager.
- **About** — version and build provenance.

## Features implemented as real Launcher3 hooks

| Feature | Where it hooks in Launcher3 |
|---|---|
| First-run wizard redirect | `Launcher.onCreate` -> `OpensungSetupActivity` (lifecycle methods guarded when model is null) |
| Vanilla / Opensung presets | `LauncherPrefs.putSync` for labels, lock, drawer keyboard, themed icons, icon shape, auto-add, icon pack |
| Icon shapes (14) | `ShapesProvider` + existing `ThemeManager.PREF_ICON_SHAPE`; `Flags.newCustomizationPickerUi()` enabled |
| Icon packs | `LauncherIconProvider.getIcon(ComponentInfo, int)`, `getIcon(ApplicationInfo, int)` and `loadAppInfoIcon`; icon pack name included in `updateSystemState()` so cached icons refresh |
| Themed icons | `ThemeManager.THEMED_ICONS` + `LauncherPrefs.ALLAPPS_THEMED_ICONS` |
| Grid picker | `InvariantDeviceProfile.parseAllGridOptions` / `setCurrentGrid` |
| Labels, lock, rotation, auto-add, drawer keyboard | `LauncherPrefs.SHOW_DESKTOP_LABELS`, `SHOW_DRAWER_LABELS`, `WORKSPACE_LOCK`, `ALLOW_ROTATION`, `SessionCommitReceiver` auto-add pref, `DRAWER_OPEN_KEYBOARD` |
| Live reload | `LauncherAppState` model `forceReload`, icon cache param update, `iconProvider.updateSystemState()` |
| Tablet taskbar hiding | `TaskbarHider` (tablet-only insets hide on Home + module-gated root script) |

## Hides the Android tablet taskbar by default

`OpensungPrefs.hideTaskbar` defaults to **true**. On tablets (smallest width
>= 600dp) the Launcher window hides the navigation-bar/taskbar inset on Home
(transient bars can still be revealed with a bottom-edge swipe); phones are
unaffected. In addition `TaskbarHider` writes the platform/LineageOS
taskbar-off settings through root **only** when the Opensung Manager module
7.1.0+ is installed (it pre-grants root policy to `com.opensung.launcher`),
keeping the Android taskbar hidden across apps and reboots as well. On devices
without root/module no `su` process is ever started, so there is never a root
prompt. The switch can be turned off in Setup or Opensung Settings.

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
  intent filter, OpensungSetupActivity / OpensungSettingsActivity, providers
  using `${applicationId}`, Lineage trust-apps activity, no privileged
  permissions.
- `port/src/main/java/com/opensung/launcher/`: `OpensungPrefs` (prefs +
  LauncherPrefs bridge), `OpensungIconPack` (ADW/Nova/Lawnchair appfilter
  parser and drawable loader), `OpensungSetupActivity`, `OpensungSettingsActivity`,
  `OpensungUi` (Compose theme/components/shape previews).
- `port/src/main/java/com/android/launcher3/Flags.java`: user-app-safe values
  for AOSP aconfig flags; `newCustomizationPickerUi()` enabled so additional
  shapes are exposed. `com.android.systemui.shared.Flags` compatibility shim
  likewise enables `newCustomizationPickerUi()`.
- `port/src/main/java/com/android/launcher3/taskbar/TaskbarManager.java` and
  `lineageos/providers/LineageSettings.java`: compatibility shims for Lineage
  taskbar/settings references (standard `Settings.System` fallback).
- `port/src/main/java/com/android/systemui/...`, `com/android/wm/shell/...`,
  `com/google/android/msdl/...`: no-op SystemUI plugin / stats / MSDL haptics
  shims.
- `source/src/...` small patches for hidden/public SDK differences and
  Opensung hooks, detailed in docs/PORTING_NOTES.md.
- Jetpack Compose (BOM 2024.12.01, Material 3) and activity-compose added for
  the wizard and settings UI; general AndroidX dependencies from Maven.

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

Then choose **Opensung Launcher** as the default Home app (Settings → Apps →
Default apps → Home app, or the Home button chooser). The setup wizard opens
on first launch. No root, no system partition mount and no privileged
permissions are required.

## Verified

Smoke-tested on clean **Android 12 (API 31) x86_64 emulators** with the 2.0.0
release build:

- phone AVD (320×640): first launch shows Opensung Setup; Opensung mode
  applies 4-sided cookie shape + themed icons, Vanilla mode keeps stock
  defaults, Skip defaults to Vanilla; setup does not reappear after finishing;
  Launcher home + app drawer work; Launcher settings → Opensung Launcher opens
  Opensung Settings; preset switching, grid list, 14 shape previews, squircle
  shape (visually confirmed on Home), taskbar toggle state and all settings
  sections scroll without crashes.
- icon pack end-to-end: installed a synthetic ADW icon pack (`appfilter.xml`
  with component entries), it was detected ("1 installed, 3 mapped icons"),
  selecting it replaced Settings/Gallery/Clock icons on Home and in the drawer
  live; no crashes.
- tablet AVD (1280×800, 800dp smallest width): setup wizard renders, choosing
  Opensung and finishing loads the home screen with 4-sided cookie icons and
  no Android taskbar visible; no root installed and no root prompt.
- no `FATAL EXCEPTION` in logcat in any of the flows above.

## Limitations (inherent to universal user apps)

- **No Quickstep/Recents provider.** Quickstep requires platform signature,
  SystemUI/WindowManager-Shell integration and system_ext install. This port
  builds LineageOS's `src_no_quickstep` Launcher3 variant. Recents/gesture
  integration on ROMs that require Quickstep for recents is handled by the
  ROM's own fallback (or Lawnchair-style QuickSwitch on rooted devices).
- Icon pack drawables that are legacy (non-adaptive) icons are wrapped by
  Launcher3's standard legacy icon treatment (white shaped backing) rather
  than full-bleed; packs that ship adaptive/108dp icons mask cleanly.
