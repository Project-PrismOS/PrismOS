# Implementation status

[V12](V12.txt) preserves the complete feature list. Only changes in the middle column have source in this repository. No feature has passed device acceptance. Device examples in the specification are testing targets.

| V12 | Present in this branch | Still open |
|---|---|---|
| 1 Multitasking | LineageOS base | Prism Float, File Dock, EdgeGo, recents, clone profiles and independent audio |
| 2 Premium UI | Glass preview, About phone and dock backgrounds | SystemUI layouts, notifications, media, volume and Prism Island |
| 3 Lock screen | Upstream | Depth, parallax, clocks, widgets, AOD, lighting and animations |
| 4 Launcher | Quickstep hooks for motion | Original resizable folders, widgets, Super Icons, drawer and dock |
| 5 Gaming | Upstream | GameSpace, metrics, profiles, HAL capability checks and performance tests |
| 6 Utilities | Upstream Seedvault reference | Validate backup, app lock, weather, phone icons, power menu and build variants |
| 7 Xiaomi apps | Deferred | Successful baseline boot, authorized packages and rights review first |
| 8 Infinity X | Source manifest identified | Verify each of the 35 selections, including exclusions and preferred donors |
| 9 PenguinOS | Framework branch identified | Verify the 16 selections, dependencies, licences and shader behavior |
| 10 Shared features | Donor decisions preserved | One owner per service, four QS and recents layouts, three drawer styles |
| 11 Setup | Original setup remains | Two-screen welcome, provisioning, accessibility and ownership checks on both variants |
| 12 Phone and contacts | Upstream | Verify donor, calling UI, multi-SIM, IMS, emergency and routing tests |
| 13 Miscellaneous | No changes to integrity checks | Verify project identity and review compatible utilities |
| 14 Prism Glass | Shared renderer, Studio preview, per-user quality, supported-client switches for Settings and Launcher, low RAM cap and power/contrast fallback | Validate shader on hardware, integrate SystemUI and benchmark |
| 15 Source review | Provenance and patch checks | Verify individual donor commits, licences and dependencies before porting |
| 16 Quality | Source checks and reversible patches | Boot, enforcing policy, stability, privacy, accessibility, OTA, power and frame timing |
| 17 Original Xiaomi packages | Stock providers retained | After baseline boot, test authorized apps and dependencies. No silent substitutes |
| 18 Prism Motion | Launcher opening duration, return stiffness and damping | Closing duration, easing, geometry, presets, preview, gestures and interruption tests |
| 19 Brand | Approved monochrome reference | Vector master, asset clearance and remaining brand surfaces |
| 20 Boot | Five-layer logo entrance, repeating light sweep and product hook | Display scaling, boot handoff, frame pacing and memory testing |
| 21 Prism Studio | Searchable adaptive dashboard, installed app shortcuts, material preview, motion controls and reset | System search, remaining categories and layout review |
| 22 Settings | Three homepage routes, row typography, theme spacing, About phone mark and device model | Complete secondary screens, alternate metadata routes and visual review |
| 23 Credits | Logo and two current upstream projects | Confirm founder display name and audit actual donors before release |
| 24 Design review | Pending | Compare reference images with device captures and review code and assets |

The first runtime gate is a clean boot on a maintainer-selected target using the shared product. Record the exact device revisions separately. An unsupported effect must fall back to standard rendering. Keep security, ownership verification, media providers and hardware protections intact.
