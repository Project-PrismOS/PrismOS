package org.prismos.controls;

/** One page is the distance between two adjacent snap positions. */
public final class Recents {
    private Recents() {}
    public static final String STYLE = "prism_recents_style";
    public static final String STRENGTH = "prism_recents_strength";
    public static final String SIZE = "prism_recents_size";
    public static final String SCREENSHOT = "prism_recents_screenshot";
    public static final String CLEAR_ALL = "prism_recents_clear_all";
    public static final String MEMINFO = "prism_recents_meminfo";

    /** Fade the extra scale out during transitions into fullscreen, grid or modal views. */
    public static float scale(int style, float page, int size, float effect, float progress) {
        if (style == STOCK) return 1f;
        float base = Math.min(100, Math.max(85, size)) / 100f;
        float target = base * (1f - effect * shrink(style, page));
        return 1f - (1f - target) * Math.max(0f, Math.min(1f, progress));
    }

    public static float strength(int percent) {
        return Math.max(40, Math.min(100, percent)) / 100f;
    }

    public static final int STOCK = 0, STACK = 1, COMPACT = 2, LIFT = 3;

    public static int style(int raw) {
        return raw >= STOCK && raw <= LIFT ? raw : STOCK;
    }

    /**
     * Smooth monotonic card offset in page-stride units.
     * STACK forms a tight iOS-style horizontal deck with progressive peeks behind the front card:
     * page=0 -> vis 0.00, page=-1 -> vis -0.16, page=-2 -> vis -0.27, page=-3 -> vis -0.35.
     */
    public static float shift(int style, float page) {
        switch (style) {
            case STACK:
                if (page < 0f) {
                    float d = -page;
                    float peek = 0.50f * (d / (1f + 2.1f * d));
                    return d - peek;
                }
                return -0.14f * bound(page);
            case COMPACT: return -0.24f * bound(page);
            case LIFT: return -0.14f * bound(page);
            default: return 0f;
        }
    }

    public static float shrink(int style, float page) {
        switch (style) {
            case STACK:
                if (page < 0f) {
                    float d = Math.min(4f, -page);
                    return 0.08f * (d / (1f + 0.18f * d));
                }
                return 0.04f * bound(page);
            case COMPACT: return 0.16f * Math.abs(bound(page));
            case LIFT: return 0.07f * Math.abs(bound(page));
            default: return 0f;
        }
    }

    public static float drop(int style, float page) {
        return style == LIFT ? 0.09f * Math.abs(bound(page)) : 0f;
    }

    /** Monotonic depth ordering (dp) so swiped cards never overlap backwards. */
    public static float z(int style, float page) {
        if (style != STACK) return 0f;
        if (page < 0f) return Math.max(-24f, page * 6f);
        return Math.min(12f, page * 4f);
    }

    /** Subtle alpha depth fade for deeply stacked older cards. */
    public static float alpha(int style, float page) {
        if (style != STACK || page >= -1.5f) return 1f;
        if (page <= -4.0f) return 0f;
        return 1f - ((-page - 1.5f) / 2.5f) * 0.72f;
    }

    private static float bound(float page) {
        return Math.min(1f, Math.max(-1f, page));
    }
}
