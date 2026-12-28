# Android 17 base

`lineage.xml` and `snippets/lineage.xml` come from [LineageOS/android](https://github.com/LineageOS/android/tree/ab90dc853a5a82f35d2ac31d52125b41740fb4df) on lineage-24.0. The GitHub fetch URL is absolute so a local manifest checkout also resolves upstream repositories correctly. The AOSP baseline is android-17.0.0_r1. The LineageOS branches move. Save a revision manifest from the checkout used for each device test.

Device support belongs in local manifests. Each maintainer selects the product, kernel, vendor binaries, hardware interfaces and device policy. None is imported from a specific maintainer here.

LineageOS loads `vendor/extra/product.mk` from [config/common.mk](https://github.com/LineageOS/android_vendor_lineage/blob/lineage-24.0/config/common.mk). Repo links the hook to `vendor/prism/product.mk` so the manifest and product changes can be maintained together. Preserve the upstream product and signing identity during bring-up.
