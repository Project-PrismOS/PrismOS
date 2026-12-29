# Implementation status

[V12](V12.txt) preserves the complete feature list. Only changes in the middle column have source in this repository. No feature has passed device acceptance. Device examples in the specification are testing targets.

| V12 | Present in this branch | Still open |
|---|---|---|
| 1 Multitasking | Recents, Clear all exceptions, freeform launch sizes, EdgeGo task minimization, File Dock, per-app media and game gain, Android clone profiles for five packages | Clone lifecycle, audio compatibility, concurrent playback and task restore tests |
| 2 Premium UI | Glass preview, About phone and dock backgrounds, QS panel order, tile corners, status clock, traffic meter, volume springs, three QS media layouts and Prism Island chip styles | Full shade layouts, notifications, expanded live activities and volume panel design |
| 3 Lock screen | Three font presets for the built-in variable clock with native lock settings and wired charging ripples | Depth, parallax, additional clocks, widgets, AOD, lighting and animations |
| 4 Launcher | Motion, portrait Recents, folder grids, 2 × 2 and 3 × 3 home folders with app shortcuts, 2 × 2 Super Icons, alphabetical list, grouped and paged personal drawers, home widget stacks, drawer favorites, folder motion, folder glass, drag protection and one-app folders | Gesture tests, widget restore and rotation tests, visual review |
| 5 Gaming | Prism GameSpace with system game modes, optional render scale, frame caps and status bar game FPS | Full-screen metrics, driver selection, thermal controls, HAL checks and performance tests |
| 6 Utilities | Studio route to the installed system backup settings, upstream Seedvault reference | Validate backup, app lock, weather, phone icons, power menu and build variants |
| 7 Xiaomi apps | Deferred | Successful baseline boot, authorized packages and rights review first |
| 8 Infinity X | Source manifest identified | Verify each of the 35 selections, including exclusions and preferred donors |
| 9 PenguinOS | Framework branch identified | Verify the 16 selections, dependencies, licences and shader behavior |
| 10 Shared features | Four panel orders and four Recents choices | Named donor layouts, drawer styles and single-service ownership checks |
| 11 Setup | Animated Hello and Prism OS introduction, direct completion on eligible personal Lineage builds | Device verification, Google-owned setup and managed flows |
| 12 Phone and contacts | Upstream | Verify donor, calling UI, multi-SIM, IMS, emergency and routing tests |
| 13 Miscellaneous | No changes to integrity checks | Verify project identity and review compatible utilities |
| 14 Prism Glass | Shared renderer, Studio preview, per-user quality, separate Settings, Quick Settings, dock and folder switches, low RAM cap and power/contrast fallback | Validate shader on hardware, cover remaining SystemUI surfaces and benchmark |
| 15 Source review | Provenance and patch checks | Verify individual donor commits, licences and dependencies before porting |
| 16 Quality | Source checks, reversible patches and read-only post-boot checker | Boot, enforcing policy, stability, privacy, accessibility, OTA, power and frame timing |
| 17 Original Xiaomi packages | Stock providers retained | After baseline boot, test authorized apps and dependencies. No silent substitutes |
| 18 Prism Motion | Icon and widget opening duration and easing, fallback close duration, return springs, presets and interactive previews | Geometry, gesture and interruption tests, timing on hardware |
| 19 Brand | Approved monochrome reference | Vector master, asset clearance and remaining brand surfaces |
| 20 Boot | Five-layer logo entrance, repeating light sweep and product hook | Display scaling, boot handoff, frame pacing and memory testing |
| 21 Prism Studio | Searchable adaptive dashboard, installed app shortcuts, material, Control Centre, motion and Recents previews with resets, category icons and nine Settings search destinations | Search and navigation tests, remaining categories and layout review |
| 22 Settings | Three homepage routes, row typography, theme spacing, About phone mark and device model | Complete secondary screens, alternate metadata routes and visual review |
| 23 Credits | Logo and two current upstream projects | Confirm founder display name and audit actual donors before release |
| 24 Design review | Pending | Compare reference images with device captures and review code and assets |

The first runtime gate is a clean boot on a maintainer-selected target using the shared product. Record the exact device revisions separately. An unsupported effect must fall back to standard rendering. Keep security, ownership verification, media providers and hardware protections intact.

## Six remaining stages

These stages group the outstanding items in the table. Source checks cover only part of each stage. The first device boot is still pending.

| Stage | Work remaining |
|---|---|
| 6 · Multitasking and launcher | EdgeGo gesture tests, file transfer tests, task restore, clone and per-app audio checks, widget compatibility and drawer gesture tests |
| 7 · System UI | Notification shade, full panel layouts, media testing, volume controls, expanded live activities, status icons and remaining glass integration |
| 8 · Lock screen | Clock and charging verification, wallpaper depth, widgets, lighting and always-on display |
| 9 · Apps and utilities | Game mode verification, gaming overlays, utilities, backup, phone and contacts, donor reviews and authorized app integration after baseline boot |
| 10 · Setup and design | Provisioning, Settings and Studio coverage, search tests, credits, branding and motion review |
| 11 · Device validation | Boot and regression testing, accessibility, performance, security, OTA and release checks |

## EdgeGo and File Dock

In Prism Studio, open **EdgeGo**. Choose up to 12 personal apps and 12 documents. Switch sides and add the panel to Quick Settings. The tile requests unlock before opening the panel. Enable Swipe to open EdgeGo in the panel. Swipe inward at least 88 dp from the middle fifth of the selected edge and release. A configured Lineage long-swipe action takes priority.

On a device, verify that service binding, unlock and user switching keep each profile separate. Check that selections survive a restart. Test open, share and dragging to another app that accepts files. Removing an entry releases the persisted read grant and leaves the original file intact. Check removal with an offline provider and a revoked grant.

## Quickstep checks for maintainers

In Prism Studio, open **Recent apps** and switch between Stock, Stacked, Compact and Lifted. Stacked hides Screenshot and removes the leading gap before Split. Check that switching back restores both. Compact and Lifted are original variants. OxygenOS and Kami parity is still open.

Test portrait paging in both layout directions. Check the running task, dismiss, Clear all, split selection, rotation, tablet grid and app launch. The running surface keeps its own transform while live. Test **Fluid motion** with an icon, a widget and an app launched from a notification. Check the fallback close duration separately from spring returns and repeat with animations disabled.


## Folder acceptance checks

* Turn on glass in Studio and enable **Launcher · Folders**. Check the open panel and enlarged folder icons with different wallpaper palettes. The effect uses a generated palette layer. Test the fallback with Battery Saver and high contrast.
* In **App drawer and folders**, test each motion setting. With **Keep apps inside folders** on by default, reorder within a folder, then drag outside or fling toward Remove. The item should return to its original rank. Check a one-app folder, pagination and a cancelled drag.
* Turn protection off to move an app out. Check that a one-app folder keeps its name, span and only app after restarting the launcher. Moving the last app out should remove the empty folder.

## Folders, favorites and Clear all

* Long-press the title or footer of an open folder. Pick a 2 × 2 or 3 × 3 limit and check page overflow, drag and drop, renaming, rotation and reopening after restart. Choose **Home screen size** for the separate desktop footprint. Test 1 × 1, 2 × 2 and 3 × 3 sizes. Tap an app to launch it or tap the dots for the full folder.
* Long-press a home screen app and select **Super Icon**. Check both sizes, a blocked expansion, dragging, a launcher restart and grid changes. Resize to one cell before moving it into the dock or a folder.
* In Studio, open **Recent apps** and select a floating window size. Try a resizable app on a device with freeform enabled. Check cutouts, landscape, a non-resizable app, desktop mode and system defaults. Android can adjust the requested bounds.
* In Studio, open **App drawer and folders**. Switch between the alphabetical list and each grid. Check scrolling, long labels, RTL, search and returning to the device default. Long-press a personal app in the drawer to pin or unpin it. Check alphabetical order within favorites, search, private space and work profile isolation.
* In the Recents app menu, choose **Keep when clearing all**. Check that Clear all keeps the app and its split pair, manual swipes still dismiss tasks, and **Include in Clear all** reverses the choice. While any exceptions are saved, Quickstep clears individual task IDs on the current display and leaves desktop groups alone. Android can still reclaim memory.

## Personal drawer and widget stacks

* Select **Grouped by letter** or **Four rows per page**. Confirm favorites come first. Change the grid, uninstall the final app on a page, use search, and check the work and private lists.
* Add **Widget stack** from the Launcher widget picker. In **Edit**, add a clock and a configurable third-party widget. Cancel configuration once and verify the previous widget remains. Add up to six personal widgets. Tap the counter or swipe its footer to switch, then move a widget to first position and remove another. Test hourly rotation, resize, reboot, provider removal and stack deletion. Check host cleanup with a second stack still present. Backup remapping is unverified.

## Device checks for the latest source

* In **Settings → Apps → Cloned apps**, the initial allowlist includes WhatsApp, Telegram, Instagram, Facebook and Messenger. No third-party APKs are included. The platform controls profile creation and removal. Check clone badges, notifications, isolation, reboot and deleting a clone without losing the original. Verify behavior on a restricted user and with device policy.
* In **Control Centre**, try weekday, date and device traffic. Check cutout clearance, notification icons, seconds, screen-off and changing the active user. The rate measures aggregate receive and transmit bytes, sampled every three seconds while the clock is visible. Verify **Prism Glass → Control Centre** with Battery Saver and high contrast.
* In **Lock screen**, try Bold round, Light wide and Slanted with the default variable clock. Check both sizes, a non-default clock, AOD, a user switch and restoration of the original picker style. Font support depends on the build.
* In **Prism GameSpace**, check a supported personal game and the empty state. Verify available modes and custom limits against the game service. Return to Standard. An FPS cap is a request to throttle frames. Measure actual frame timing separately.
* Search Android Settings for Prism Studio, Prism Glass, Fluid motion, Control Centre, Recent apps, App drawer and folders, Lock screen clock, Per-app volume and Prism GameSpace. Check the target, rotation and Back for each. Verify **Backup and restore** resolves the installed provider.
* After setup, run `python3 tools/device-check` from a host with an authorized ADB device. See [verification](verification.md). A passing smoke test leaves the rest of the release checklist open.

## Additional device acceptance checks

* From a personal task on the main display, choose **Minimize to EdgeGo**. Reopen from EdgeGo, then check long-press removal, two tasks from the same app, dismissal from Recents, switching profiles and reboot. The last 12 selections are kept until reboot. Dismissing a task can remove it from the panel. Test with Prism Launcher as default home.
* In **Per-app volume**, test a player at 30%, a second app at 100% and Reset. Test mute, a route change and interruptions from a call or alarm. The gain applies to compatible media and game players. The audio focus policy still determines concurrent playback. Shared UIDs are skipped.
* In **Control Centre**, compare Default, Two rows and Compact while playing music. Check **Prism Island** with an ongoing activity. It styles existing chips. Verify tap actions, privacy indicators, narrow screens and accessibility.
* For **Wired charging animation**, test the port pulse, center wave and Off while locked and unlocked. Check rotation, disabled animations, Battery Saver, wireless charging and a loose cable.
* Choose **Status bar clock → Game FPS**. Check a personal game with the status bar visible, then return Home. Compare the task counter with a frame trace. An immersive game hides the status bar. The counter must stop on a user switch or hidden clock.
