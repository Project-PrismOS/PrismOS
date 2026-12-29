package org.prismos.controls;

/** One page is the distance between two adjacent snap positions. */
public final class Recents {
    private Recents() {}
    public static final String STYLE = "prism_recents_style";
    public static final String STRENGTH = "prism_recents_strength";

    public static final String SIZE = "prism_recents_size";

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

    // Compress the pages behind the current card. Keep movement monotonic during swipes.
    public static float shift(int style, float page) {
        switch (style) {
            case STACK:
                return page < 0 ? Math.min(1.12f, -.62f * page) : -.18f * bound(page);
            case COMPACT: return -.24f * bound(page);
            case LIFT: return -.14f * bound(page);
            default: return 0;
        }
    }

    public static float shrink(int style, float page) {
        float d = Math.abs(bound(page));
        switch (style) {
            case STACK: return .09f * d;
            case COMPACT: return .16f * d;
            case LIFT: return .07f * d;
            default: return 0;
        }
    }

    public static float drop(int style, float page) {
        return style == LIFT ? .09f * Math.abs(bound(page)) : 0;
    }

    private static float bound(float page) {
        return Math.min(1, Math.max(-1, page));
    }
}
