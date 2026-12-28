# Inherited by vendor/lineage/config/common.mk. Keep the upstream fallback
# during bring-up if the workstation hasn't rendered the animation.
ifneq ($(wildcard vendor/prism/artwork/bootanimation.zip),)
TARGET_BOOTANIMATION := vendor/prism/artwork/bootanimation.zip
endif

ifneq ($(wildcard packages/apps/Settings/res/values/prism.xml),)
PRODUCT_PACKAGES += PrismStudio
endif
