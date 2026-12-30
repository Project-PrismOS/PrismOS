# Source and test records

The manifest pins the five LineageOS inputs below and [crDroid GameSpace](https://github.com/crdroidandroid/android_packages_apps_GameSpace/tree/c027b60e38dccf926f3a89cb8f0d26748c4504b0). Git history and licence headers remain in the original projects.

`patches/gamespace.patch` connects GameSpace’s existing persistent process to foreground task events and the per-user library. The app uses platform task permissions for its in-game overlay. Controls that depend on unavailable services are hidden, including gesture lock, three-finger suppression, pulse bass, Smart Pixels and crDroid screen recording. To omit the app, remove its product entry and prepare step together with its manifest project after undoing the patches.

| LineageOS project · lineage-24.0 | Integration | Revert |
|---|---|---|
| [Settings](https://github.com/LineageOS/android_packages_apps_Settings/tree/3e01adbaf64049d4a67ee492739eed8257da0565) | Three homepage XML resources, shared library, row typography, theme, About phone header, search index, clone controller, local strings and a vector menu icon in `patches/settings.patch` | `tools/prepare --undo` |
| [Launcher3](https://github.com/LineageOS/android_packages_apps_Launcher3/tree/09d6825267129355be19677e3caf513ba3e7b3ef) | `QuickstepTransitionManager` and `RectFSpringAnim` plus the hotseat, folder paging, workspace sizing, drawer layouts, widget stack, pin menu, minimized task provider, freeform bounds, Recents actions and task transforms in `patches/launcher.patch` | Use `tools/prepare --undo` |
| [SystemUI](https://github.com/LineageOS/android_frameworks_base/tree/a13cf5bff16adc794aabde96c1855f2851fcbd4f/packages/SystemUI) | Expanded panel order, glass, tile shape, volume spring, status bar, clock styles, wired charging, activity chips, media layouts, single-panel grid sizing, optional screenshot mute, always-on clock styles, framework clone allowlist and audio gain in `patches/systemui.patch` | Reset Control Centre or use `tools/prepare --undo` |
| [SetupWizard](https://github.com/LineageOS/android_packages_apps_SetupWizard/tree/9a2bbee9594c1adddb5c70fbf994faf79f1d8b6f) | Two welcome pages in `patches/welcome.patch` and `welcome/` | Use `tools/prepare --undo` |
| [Vendor](https://github.com/LineageOS/android_vendor_lineage/tree/39b0e18717003d60942340aa9de88c89c1103424) | Reuse product inheritance and the existing animation override. No vendor diff | Omit generated artwork for the default animation |

The boot renderer reads the five PNG layers extracted from the supplied PrismOS Motion HTML. The displayed name for the founder remains undecided. The ROM has no release version assigned.

The Studio power menu uses the Lineage [parts catalog](https://github.com/LineageOS/android_packages_apps_LineageParts/blob/lineage-24.0/res/xml/parts_catalog.xml) and [PartsActivity](https://github.com/LineageOS/android_packages_apps_LineageParts/blob/lineage-24.0/src/org/lineageos/lineageparts/PartsActivity.java). It delegates action selection to the installed provider.

## Candidate sources

* [PenguinOS](https://github.com/Project-PenguinOS/frameworks_base/tree/203731bf8f434a55c65131ec8f769914269d2a58) exposed `celerity`. The branch alone gives no evidence of a reusable glass shader.
* [Lunaris](https://github.com/Lunaris-AOSP/frameworks_base/tree/cc58a650753708f65785baa3ad782f97f1a44ab3) defaulted to `16.2`. Check Android 17 dependencies before porting.
* [Infinity X](https://github.com/ProjectInfinity-X/manifest/blob/17/snippets/infinity.xml) tracks its framework, launcher and Settings on the Gitea remote for branch 17.
* AxionAOSP and crDroid framework repositories exposed `lineage-23.2` and `17.0` respectively. The intended MistOS donor still needs confirmation.

For every port, record the feature, original author, licence, public commit URL, branch, prerequisite commits, changed files, target paths, adaptation, conflicts, test evidence and revert commit. Keep notices and authorship in the source.

## Checks completed

* Android Repo initialized the project manifest and selectively synced the Prism project. Termux needed a local scratch path for Repo's temporary socket directory. No Android project tree was synced in full.
* LineageOS source files used in the patch checks matched the pinned Git blobs. All five patches applied, were recognized on a repeat run and reversed in isolated checkouts. GameSpace resources compiled with AAPT2. Host-side Java tests exercised discovery, exclusions, saved modes and user filtering. The full app and its live overlay still need an Android build and device tests.
* AAPT2 linked Studio and widget stack resources. Java checks used Android 17 public and system stubs. This does not exercise Android 17 Soong, Quickstep compilation, signed permissions or the runtime shader.
* The host renderer produced a stored ZIP with 239 PNGs at 60 fps. The last entrance frame and both endpoints of the light sweep matched byte for byte.

Before any release, repeat the checks on the full pinned projects, test the stock fallback, then test Studio on-device in each profile and in battery saver. Confirm the actual system package, launcher, boot animation and Settings routes on each supported target.


## Android 17 QPR0 checks

Use `bash tools/test /path/to/api-37/android.jar` for offline checks. Without the JAR the tests cover the manifest, source contracts, glass policy, grid bounds, profile-specific keys, Recents card ordering, motion curves and Control Centre defaults. Power saver, high contrast and global off take precedence over client preferences. The clients draw their own wallpaper-colored layers. No wallpaper pixels or cross-window content are sampled.

The four manifests were expanded with Repo. Tests used isolated Git checkouts of the affected upstream files for preparation, repeat application, Settings resource compilation and rollback. Full platform compilation, device boot, shader execution, screenshots and thermal profiling remain outstanding.

## Read-only boot check

Run `python3 tools/device-check` on the host once setup finishes. Use `-s SERIAL` for multiple ADB devices and `--seconds 60` to extend the default 30-second observation. The command checks API level, boot and setup flags, SELinux, Studio package and permission records, Studio and Credits, EdgeGo and per-app volume components, lock screen, backup, app control and Lineage status bar and button handlers, the home handler and stable SystemUI and system server process IDs. It leaves settings and apps untouched. Exit 0 means these checks passed, 1 indicates a failed check and 2 indicates a tool or device query error.

Only the checker’s offline fixtures have run. They cover successful responses, a missing permission, permissive SELinux, incomplete boot, an invalid or changing user and a SystemUI restart. No connected device result has been recorded. Check setup transitions, actual screen rendering, frame pacing, thermal behavior, crash logs and OTA separately before release.
