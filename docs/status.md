# Implementation status

[V12](V12.txt) preserves the complete feature list. Only changes in the middle column have source in this repository. No feature has passed device acceptance. Device examples in the specification are testing targets.

| V12 | Present in this branch | Still open |
|---|---|---|
| 1 Multitasking | Recents, Clear all exceptions, freeform launch sizes, EdgeGo task minimization, File Dock with multiple-file sharing, per-app media and game gain, Android clone profiles for five packages | Clone lifecycle, audio compatibility, concurrent playback and task restore tests |
| 2 Premium UI | Glass preview, About phone and dock backgrounds, QS panel order, layered backing cards for collapsed notification groups, portrait grid columns, optional media-volume slider, screenshot mute where allowed, tile corners, status clock, traffic meter, glass volume panel with four alternative slider styles, three QS media layouts, compact Island and optional long-press expansion with matching media controls | Shade and notification layout review, wider activity support, volume and media device tests |
| 3 Lock screen | Three presets and a four-axis editor with a live clock sample, thin and condensed always-on styles, charging ripples, battery readings, notification edge lighting, sleep reveal choices and Now Bar activity labels on the lock screen and AOD | Depth, parallax, additional clocks, widgets, Now Bar, AOD, notification pulse and sleep transition tests |
| 4 Launcher | Motion, portrait Recents, folder grids, 2 × 2 and 3 × 3 home folders with app shortcuts, 2 × 2 Super Icons, alphabetical list, grouped and paged personal drawers, home widget stacks, resizable Prism Clock, personal app labels, drawer favorites, folder motion, folder glass, drag protection and one-app folders | Gesture tests, widget restore and rotation tests, visual review |
| 5 Gaming | Standalone crDroid Game Space, detected and manually selected games, edge panel with FPS, performance profiles, brightness, media and quick controls | ROM build, game transitions, device-specific controls and FPS testing |
| 6 Utilities | Searchable personal app controls for background activity, data, alerts, links and volume. Studio routes to system backup and Lineage power menu, button and status bar settings | Validate backup, app lock, weather, phone icons, power menu and build variants |
| 7 Xiaomi apps | Deferred | Successful baseline boot, authorized packages and rights review first |
| 8 Infinity X | Source manifest identified | Verify each of the 35 selections, including exclusions and preferred donors |
| 9 PenguinOS | Framework branch identified | Verify the 16 selections, dependencies, licences and shader behavior |
| 10 Shared features | Six panel orders, card styles, iOS-style Control Centre with a clock, battery and vertical sliders, three horizontal brightness styles and four Recents choices, card size and effect strength with swipe preview | Named donor layouts, drawer styles and single-service ownership checks |
| 11 Setup | Animated Hello and Prism OS introduction, direct completion on eligible personal Lineage builds | Device verification, Google-owned setup and managed flows |
| 12 Phone and contacts | Upstream | Verify donor, calling UI, multi-SIM, IMS, emergency and routing tests |
| 13 Miscellaneous | No changes to integrity checks | Verify project identity and review compatible utilities |
| 14 Prism Glass | Shared renderer, Studio preview, per-user quality, separate Settings, Quick Settings, notification shade, volume panel, dock and folder switches, low RAM cap and power/contrast fallback | Validate shader on hardware, cover remaining SystemUI surfaces and benchmark |
| 15 Source review | Provenance and patch checks | Verify individual donor commits, licences and dependencies before porting |
| 16 Quality | Source checks, reversible patches and read-only post-boot checker | Boot, enforcing policy, stability, privacy, accessibility, OTA, power and frame timing |
| 17 Original Xiaomi packages | Stock providers retained | After baseline boot, test authorized apps and dependencies. No silent substitutes |
| 18 Prism Motion | Icon and widget opening duration and easing, fallback close duration, return springs, presets and interactive previews | Geometry, gesture and interruption tests, timing on hardware |
| 19 Brand | Approved monochrome reference | Vector master, asset clearance and remaining brand surfaces |
| 20 Boot | Five-layer logo entrance, repeating light sweep and product hook | Display scaling, boot handoff, frame pacing and memory testing |
| 21 Prism Studio | Searchable adaptive dashboard, installed app shortcuts, material, Control Centre, motion and Recents previews with resets, category icons and ten Settings search destinations | Search and navigation tests, remaining categories and layout review |
| 22 Settings | Three homepage routes, themed home icons, row typography, theme spacing, About phone model, storage usage, processor, memory, battery, display and an optional updater link | Complete secondary screens, alternate metadata routes and visual review |
| 23 Credits | Logo, project list, GitHub and optional founder and Telegram rows | Confirm founder display name and audit actual donors before release |
| 24 Design review | Pending | Compare reference images with device captures and review code and assets |

The first runtime gate is a clean boot on a maintainer-selected target using the shared product. Record the exact device revisions separately. An unsupported effect must fall back to standard rendering. Keep security, ownership verification, media providers and hardware protections intact.

## Six remaining stages

These stages group the outstanding items in the table. Source checks cover only part of each stage. The first device boot is still pending.

| Stage | Work remaining |
|---|---|
| 6 · Multitasking and launcher | EdgeGo gesture tests, file transfer tests, task restore, clone and per-app audio checks, widget compatibility and drawer gesture tests |
| 7 · System UI | Notification shade, full panel layouts, media testing, volume controls, expanded live activities, status icons and remaining glass integration |
| 8 · Lock screen | Clock, edge lighting, Now Bar and charging verification, wallpaper depth, parallax, widget hosting and always-on display |
| 9 · Apps and utilities | Utilities, backup, phone and contacts, donor reviews and authorized app integration after baseline boot |
| 10 · Setup and design | Provisioning, Settings and Studio coverage, search tests, credits, branding and motion review |
| 11 · Device validation | Boot and regression testing, accessibility, performance, security, OTA and release checks |

## EdgeGo and File Dock

In Prism Studio, open **EdgeGo**. Add three documents, share two with **Share selected files** and verify the recipient can read only the chosen pair. Choose up to 12 personal apps and 12 documents. Switch sides and add the panel to Quick Settings. The tile requests unlock before opening the panel. Enable Swipe to open EdgeGo in the panel. Swipe inward at least 88 dp from the middle fifth of the selected edge and release. A configured Lineage long-swipe action takes priority.

On a device, verify that service binding, unlock and user switching keep each profile separate. Check that selections survive a restart. Test open, share and dragging to another app that accepts files. Removing an entry releases the persisted read grant and leaves the original file intact. Check removal with an offline provider and a revoked grant.

## Quickstep checks for maintainers

In Prism Studio, open **Recent apps** and switch between Lineage Stock and Infinity X Stacked. Swipe the sample horizontally, then scroll the settings vertically. Check card sizes at 85% and 100% and effect strength at 40% and 100%. Confirm Reset restores Stock. Infinity X Stacked uses the Android 17 [Launcher3 iOS layout](https://gitea.com/projectInfinity-x/packages_apps_Launcher3/src/commit/5a1e81993e4bb481a207b1431fd38670b5e71367/quickstep/src/com/android/quickstep/views/RecentsView.java). By default it hides Screenshot and removes the leading gap before Split. Check that switching back restores both.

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

* Long-press a personal app and select **Rename app**. Confirm the new label on the home screen, in a folder and in drawer search. Check TalkBack, restart the launcher and try **Use original name**. Work and private profiles should retain their own names. The launcher stores labels by component, so a reinstall with the same component can reuse its label.

* Add **Prism Clock** from the widget picker. Resize between one and two rows, switch time zones and 12/24-hour formats, then try it in a stack. Verify the date rolls over at midnight. It also declares support for existing keyguard widget hosts where available.
* In Studio, check that **Status bar** and **Buttons** open the matching Lineage screens. Verify changes to battery style, icon visibility and hardware key actions, then restore defaults. Missing destinations should stay hidden.

* Select **Grouped by letter** or **Four rows per page**. Confirm favorites come first. Change the grid, uninstall the final app on a page, use search, and check the work and private lists.
* Add **Widget stack** from the Launcher widget picker. In **Edit**, add a clock and a configurable third-party widget. Cancel configuration once and verify the previous widget remains. Add up to six personal widgets. Tap the counter or swipe its footer to switch, then move a widget to first position and remove another. Test hourly rotation, resize, reboot, provider removal and stack deletion. Check host cleanup with a second stack still present. Backup remapping is unverified.

## Device checks for the latest source

* In **Prism Glass**, toggle **Volume panel** with glass enabled. Compare the vertical and horizontal hardware volume dialogs. Verify the corners stay within the stock shape, and check ringer, captions, multiple streams, Bluetooth and volume limits. Repeat after switching users, with Battery Saver, high contrast and a low-memory device. The newer SystemUI volume dialog has the glass layer. Legacy dialogs retain their original background.

* In **Lock screen → Now Bar**, try Off, Lock screen and both displays. With a public ongoing navigation, media or call notification, check that one generic category appears in the normal lock screen message rotation. Verify dismissal, screen sharing protection, DND, hidden notifications, private channels and user switches. Message text and app names stay out of the label. On AOD, check the battery percentage remains visible and charging, alignment and unlock messages take priority. This version has no live text or playback actions.

* Open **App controls** from Studio and Settings search. Look up two apps with the same label by package name. Verify battery, data, alerts, links, volume and app info target the selected app. Test a missing handler, a removed app and a restricted user. Confirm work and private apps stay separate.

* In **Lock screen**, compare the live clock sample with the selected face. The sample uses system fonts and may lack the roundness axis. Test all **Screen-off animation** choices on a device with light reveal support. Try power, face, fingerprint, tap wake, an interrupted sleep and Battery Saver. Check that the screen always clears on wake.

* Open **Control Centre → Notification groups**. Compare two and three messages in a collapsed group with System, Layered and wallpaper color. Check expansion, dismiss, launch, keyguard, heads-up and Clear all. The extra layers use only existing spacing, so narrow gaps can make the effect subtle.

* In **Settings → Apps → Cloned apps**, the initial allowlist includes WhatsApp, Telegram, Instagram, Facebook and Messenger. No third-party APKs are included. The platform controls profile creation and removal. Check clone badges, notifications, isolation, reboot and deleting a clone without losing the original. Verify behavior on a restricted user and with device policy.
* In **About phone**, compare the reported capacity with system storage and check processor, memory, battery and display values against the device. Try rotating during loading, using 200% font size and returning from the updater. Confirm missing values and unavailable updater entries stay hidden. In Credits, test blank optional fields and a missing browser.
* Enable **Prism Glass → Notification shade** and compare the panel with glass off. Verify it stays off on the lock screen, during doze, on low-RAM devices, in Battery Saver and at high contrast. Check grouping, dismiss, inline reply, empty state and user changes. The layer uses a palette behind existing rows and never reads notification text.
* In **Control Centre → Brightness and media volume**, compare brightness alone, side by side and separate rows. Test a narrow window and large text. Use hardware volume keys, change the audio route, check the fixed-volume fallback and close the shade during a drag. Verify brightness restrictions, TalkBack and user switching.
* Try all six panel orders. Compare four and six Quick Settings columns in portrait, then check landscape, split panels, large text, a narrow display and Reset. Test **Screenshot sound** with system defaults, optional sound muted and a forced camera shutter policy. The forced sound takes priority.
* In **Control Centre**, try weekday, date and device traffic. Check cutout clearance, notification icons, seconds, screen-off and changing the active user. The rate measures aggregate receive and transmit bytes, sampled every three seconds while the clock is visible. Verify **Prism Glass → Control Centre** with Battery Saver and high contrast.
* In **Lock screen**, try Bold round, Light wide, Slanted and Custom with the default variable clock. Check both sizes, a non-default clock, AOD, a user switch and restoration of the original picker style. Try both ends of every slider and reset. On an always-on display test Thin and Condensed, including the transition to the lock screen and burn-in movement. Font support depends on the build.
* Search Android Settings for Prism Studio, Prism Glass, Fluid motion, Control Centre, Recent apps, App drawer and folders, Lock screen clock, App controls, Per-app volume and EdgeGo. Check the target, rotation and Back for each. Verify **Backup and restore** resolves the installed provider. Check **Power menu** opens the Lineage action list or the available system fallback.
* After setup, run `python3 tools/device-check` from a host with an authorized ADB device. See [verification](verification.md). A passing smoke test leaves the rest of the release checklist open.

## Additional device acceptance checks

* From a personal task on the main display, choose **Minimize to EdgeGo**. Reopen from EdgeGo, then check long-press removal, two tasks from the same app, dismissal from Recents, switching profiles and reboot. The last 12 selections are kept until reboot. Dismissing a task can remove it from the panel. Test with Prism Launcher as default home.
* Open **Game Space** from the launcher. Verify automatic detection of installed games and try **Add game** with a different app. Remove a detected game and confirm the choice survives a reboot. With detection off, new installs should stay out of the library.
* Launch a registered game, tap the edge handle, then tap the dashboard icon. Check the FPS graph, modes, brightness, music and quick controls. Check that the regular Quick Settings shade is unchanged. Switch games, go home, lock the screen and switch users. Confirm the panel closes and session settings restore when leaving a game.
* In **Per-app volume**, test a player at 30%, a second app at 100% and Reset. Test mute, a route change and interruptions from a call or alarm. The gain applies to compatible media and game players. The audio focus policy still determines concurrent playback. Shared UIDs are skipped.
* In **Prism Studio → Control Centre → Quick Settings card style**, select **Control Centre · iOS style**. Verify the date, time, battery and both vertical sliders in portrait. Test a narrow screen, large text and fixed-volume output. Check horizontal brightness styles with **System** selected. Try each volume style with the hardware keys.
* For **Prism Island → Expand on long press**, play music while a different app has a timer running. Holding the timer should show the timer without the other app’s playback controls. Check that short taps still open the app and long presses only expand the chip. Verify dismissal on screen off and user switch.
* In **Control Centre**, compare Default, Two rows and Compact while playing music. Check **Prism Island** with an ongoing activity. In compact mode a clickable chip with an icon should shrink after six seconds. Text changes should reveal new information. Screen sharing, countdowns, privacy indicators and accessibility services retain their text. Verify tap actions, privacy indicators, narrow screens and accessibility.
* For **Wired charging animation**, test the port pulse, center wave and Off while locked and unlocked. Check rotation, disabled animations, Battery Saver, wireless charging and a loose cable.
* On the lock screen, try each **Charging information** mode. Check small screens and large fonts, unplug, full charge, protection warnings, unsupported sensors and user changes. Power is estimated from battery voltage and net positive current. An unplugged or dozing display should show no extra readings.
* Preview **Edge lighting** in Studio and trigger a notification pulse. Test pulse cancellation, tap-to-wake, disabled notification pulses, Battery Saver and disabled animations. There should be no extra wakes or lingering overlays.
