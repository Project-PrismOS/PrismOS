# Inherited by vendor/lineage/config/common.mk. Keep the upstream fallback
# during bring-up if the workstation hasn't rendered the animation.
ifneq ($(wildcard vendor/extra/artwork/bootanimation.zip),)
TARGET_BOOTANIMATION := vendor/extra/artwork/bootanimation.zip
endif
