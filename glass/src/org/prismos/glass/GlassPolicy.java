package org.prismos.glass;

/** Per-user Prism material. Optional clients may opt out but cannot turn on a disabled material. */
public final class GlassPolicy {
    public static final int STUDIO = 0, SETTINGS = 1, DOCK = 2, FOLDERS = 3, PANEL = 4, SHADE = 5,
            VOLUME = 6;
    public static final String VOLUME_ENABLED = "prism_glass_volume";
    public static final String GROUP_STYLE = "prism_notification_groups";

    public static int layers(int style, int children) {
        if ((style != 1 && style != 2) || children < 2) return 0;
        return Math.min(children - 1, 2);
    }

    public static final String SHADE_ENABLED = "prism_glass_shade";
    public static final String PANEL_ENABLED = "prism_glass_panel";
    public static final String QUALITY = "prism_glass_quality";
    public static final String SETTINGS_ENABLED = "prism_glass_settings";
    public static final String DOCK_ENABLED = "prism_glass_dock";

    public static final String FOLDERS_ENABLED = "prism_glass_folders";

    private GlassPolicy() {}

    public static float strength(int enabled, int intensity, boolean client,
            boolean batterySaver, boolean highContrast) {
        if (enabled != 1 || !client || batterySaver || highContrast) return 0;
        return Math.max(0, Math.min(100, intensity)) / 100f;
    }

    public static int blurLimit(int quality, boolean lowRam) {
        if (lowRam || quality == 0) return 12;
        return quality == 2 ? 60 : 32;
    }
}
