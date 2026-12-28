# Android 17 base

`lineage.xml` and `snippets/lineage.xml` come from [LineageOS/android](https://github.com/LineageOS/android/tree/ab90dc853a5a82f35d2ac31d52125b41740fb4df) on lineage-24.0. The GitHub fetch URL is absolute so a local manifest checkout also resolves upstream repositories correctly. The AOSP baseline is android-17.0.0_r1. The LineageOS branches move. Save a revision manifest from the checkout used for each device test.

`air.xml` adds 11 pinned references from the air build recipe. Revisions were resolved from the indicated remote branches. The camera vendor project uses lineage-23.2. Check its ABI and permissions on Android 17. Hardware, kernel and proprietary repositories stay with their owners. Nothing here grants permission to distribute their binaries.

LineageOS loads `vendor/extra/product.mk` from [config/common.mk](https://github.com/LineageOS/android_vendor_lineage/blob/lineage-24.0/config/common.mk). This repository doubles as that project so the manifest and product changes can be maintained together. Preserve the upstream product and signing identity during bring-up.
