package org.prismos.controls;

/** The preview and SystemUI share one ordering decision. Zero restores upstream behavior. */
public final class Centre {
    private Centre() {}
    public static final String SLIDERS = "prism_centre_sliders";
    public static final int BRIGHTNESS_ONLY = 0, PAIRED = 1, ROWS = 2;

    public static int sliders(int choice, int availableDp, float fontScale) {
        if (choice == PAIRED && availableDp >= 300 && fontScale <= 1.25f) return PAIRED;
        return choice == PAIRED || choice == ROWS ? ROWS : BRIGHTNESS_ONLY;
    }

    public static final String GRID = "prism_centre_columns";

    public static int columns(int stock, int choice, int widthDp, float fontScale) {
        int count = choice == 1 ? 4 : choice == 2 ? 6 : 0;
        if (count == 0 || widthDp < 300 || fontScale > 1.30f) return stock;
        return count;
    }

    public static final String LAYOUT = "prism_centre_layout";
    public static final String PLAYER = "prism_media_layout";
    public static final String ISLAND = "prism_activity_island";
    public static final String CLOCK = "prism_status_clock";
    public static final String CLOCK_CHIP = "prism_status_clock_chip";
    public static final String QS_TILE_ANIM = "prism_qs_tile_anim";
    public static final String QS_HIDE_LABEL = "prism_qs_hide_label";

    /** Ignore unavailable, stale or reset device counters. Rates are decimal bytes/s. */
    public static long bytesPerSecond(long before, long now, long elapsedMs) {
        if (before < 0 || now < before || elapsedMs < 1000 || elapsedMs > 15000) return 0;
        return Math.round((now - before) * (1000.0 / elapsedMs));
    }

    public static final String SHAPE = "prism_centre_tile_shape";
    public static final String VOLUME = "prism_volume_motion";
    public static final String VOLUME_STYLE = "prism_volume_style";
    public static final String PANEL_STYLE = "prism_centre_panel_style";
    public static final String SLIDER_STYLE = "prism_centre_slider_style";
    public static final String SPLIT_SHADE = "prism_split_shade";
    public static final int CONTROL_CENTRE = 6;

    public static int clampStyle(int value, int max) {
        return value >= 0 && value <= max ? value : 0;
    }

    /** Remap retired stock QS (0) to ColorOS 17 Control Centre (4). */
    public static int prismPanelStyle(int raw) {
        return (raw >= 1 && raw <= 4) ? raw : 4;
    }

    public static int panelOrder(int panel, int savedOrder) {
        switch (panel) {
            case 1: return 4;
            case 3: return 1;
            case 4: return CONTROL_CENTRE;
            default: return clampStyle(savedOrder, 5);
        }
    }

    public static boolean verticalControls(int style, int width, int height, float scale) {
        return style == CONTROL_CENTRE && width >= 296 && height >= 520 && scale <= 1.3f;
    }

    public static boolean filledVolume(int style) {
        return style == 1 || style == 4;
    }

    public static final int LIGHT = 0, TILES = 1, MEDIA = 2;
    private static final int[][] ORDER = {
        {LIGHT, TILES, MEDIA},
        {TILES, LIGHT, MEDIA},
        {MEDIA, LIGHT, TILES},
        {TILES, MEDIA, LIGHT},
        {LIGHT, MEDIA, TILES},
        {MEDIA, TILES, LIGHT},
        {LIGHT, MEDIA, TILES}
    };

    public static int[] order(int style) {
        return ORDER[style >= 0 && style < ORDER.length ? style : 0].clone();
    }

    public static boolean sliderBelow(int style) { return style == 1 || style == 3 || style == 5; }
    public static boolean mediaFirst(int style) { return style == 2 || style == 4 || style == 5 || style == CONTROL_CENTRE; }
    public static int cornerDp(int shape) {
        switch (shape) {
            case 1: return 16;
            case 2: return 26;
            case 3: return 50;
            case 4: return 8;
            case 5: return 20;
            case 6: return 28;
            default: return 0;
        }
    }

    public static float stiffness(int preset, float original) {
        return preset == 1 ? 1050f : preset == 2 ? 490f : original;
    }

    public static float damping(int preset, float original) {
        return preset == 1 ? 1f : preset == 2 ? 0.82f : original;
    }
}
