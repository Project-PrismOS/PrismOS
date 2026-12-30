# PrismOS

Android 17 · LineageOS 24.0 · `prism-17`

All features and device manifests use `prism-17`. Use a fresh directory. The default checkout selects no phone, SoC, kernel or vendor blobs. Prism uses the existing LineageOS product definitions, so keep the product names and hardware configuration from your device tree. Each target still needs a compatible device port. For Xiaomi air and tornado, see [the optional device manifests](#device-manifests).

## Working on Prism

A regular Git clone of this repository contains the product configuration, Studio, glass renderer, [boot animation and download](artwork/README.md) and Android patches. Run `python3 tools/check` to check these files offline. [Source status](docs/status.md) tracks the [V12 specification](docs/V12.txt). No system image has been built or booted.

## Preparing Android source

Use a fresh directory on a Linux workstation with Repo, Git LFS, Python 3, a desktop JDK 17 or newer. Keep credentials out of manifest URLs. A full sync downloads the Android source.

```sh
repo init -u https://github.com/Project-PrismOS/PrismOS.git -b prism-17 --git-lfs
```

## Tornado build server

On an Android build host with Byobu, run `bash tools/build-tornado`. It opens a window in session `main`, syncs the Tornado manifest, prepares the patches and runs the userdebug build. Files live in `~/prism-tornado`. Repeat runs sync changes and reuse existing output. To retry an interrupted compile with the same checkout and local fixes, run `bash tools/build-tornado --resume`. This skips sync and patch preparation. Both commands require the original disk to reuse progress. Read `build.log` for progress and `revisions.xml` for the source revisions. Use `SYNC_JOBS` and `BUILD_JOBS` to adjust parallelism.

## Device manifests

For a supported target, append one option below to the `repo init` command above. Existing checkouts can rerun initialization with the same URL and branch plus the chosen option before syncing. Use separate clean checkouts to test each phone when possible.

| Selection | Option | Additional projects |
|---|---|---|
| Generic | `-m default.xml` | None |
| Xiaomi air | `-m air.xml` | 11, including kernel source, modules, Mi Camera and Dolby |
| Xiaomi tornado | `-m tornado.xml` | 9, including the prebuilt kernel, headers and Mi Camera |
| Both phones | `-m mt6835.xml` | 16, sharing the four common projects |

For example, initialize both phones in one workspace with

```sh
repo init -u https://github.com/Project-PrismOS/PrismOS.git -b prism-17 -m mt6835.xml --git-lfs
```

The shared dependencies are MediaTek hardware, vendor SELinux policy, IMS and Xiaomi hardware. Projects follow `mt6835-devs` branch `lineage-24.0` except IMS and Dolby on `android-17-qpr0`. These manifests have been checked at the source level. Compilation and runtime compatibility remain untested, including possible module conflicts between the two cameras.

Do not clone over paths supplied by your selected manifest or duplicate them in local manifests. For other targets, add compatible projects under `.repo/local_manifests/` on your workstation. Reserve `vendor/prism` and `vendor/extra/product.mk` for Prism. The latter is a Repo link, so move any existing custom additions into a separate inherited makefile before syncing.

```sh
repo sync -c
python3 vendor/prism/tools/prepare --check
python3 vendor/prism/tools/prepare
python3 vendor/prism/tools/check
```

Preparation checks all five patch sets before modifying any project. It renders the boot animation locally and applies the SetupWizard, SystemUI, GameSpace, Settings and Quickstep changes to the working tree. It does not create commits or launch a build. The Studio package is selected when the Settings integration is present. For a lightweight manifest test, sync only `vendor/prism` and run `tools/check` from that directory. Skip preparation until frameworks/base, SetupWizard, Settings, GameSpace, Launcher3 and vendor/lineage are available.

Open **Game Space** from the app drawer. Games are detected from their Android category, and **Add game** accepts manual selections. Inside a registered game, tap the edge handle and then the dashboard icon. The panel has its own quick controls. The regular Quick Settings shade stays separate.

Before a later sync, save your edits and run `python3 vendor/prism/tools/prepare --undo`. This reverses the five source patches. Run preparation again after syncing. The generated ZIP is ignored by Git. Move it out of `vendor/prism/artwork/` to restore the upstream animation.

[Upstream inputs](docs/upstream.md) · [Source and test records](docs/verification.md)
