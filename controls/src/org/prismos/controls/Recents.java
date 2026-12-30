package org.prismos.controls;

/**
 * Logarithmic card-stacking physics ported from PenguinOS / Lunaris RecentsStyle.
 * Zero jump across page=0, monotonic z-order and depth fade for smooth iOS deck motion.
 */
public final class Recents {
    private Recents() {}
    public static final String STYLE = "prism_recents_style";
    public static final String STRENGTH = "prism_recents_strength";
    public static final String SIZE = "prism_recents_size";
    public static final String SCREENSHOT = "prism_recents_screenshot";
    public static final String CLEAR_ALL = "prism_recents_clear_all";
    public static final String MEMINFO = "prism_recents_meminfo";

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

    // PenguinOS / Lunaris logarithmic deck compression (in page-stride units).
    public static float shift(int style, float page) {
        switch (style) {
            case STACK: { // iOS deck: smooth log10 compression behind current card
                if (page < 0f) {
                    float abs = -page;
                    float excess = Math.max(0f, abs - 0.10f);
                    float squish = Math.min(excess, (float) (Math.log10(1f + excess * 4f) * 0.42f));
                    return excess - squish;
                }
                return 0f;
            }
            case COMPACT: { // OxygenOS-inspired tight fan
                if (page < 0f) {
                    float abs = -page;
                    float bend = 0.08f;
                    float vis = (2f * abs) / ((float) Math.sqrt(1f + abs / bend) + 1f);
                    return abs - vis;
                }
                return -0.10f * bound(page);
            }
            case LIFT: { // Staple / centered squish
                float abs = Math.abs(page);
                float excess = Math.max(0f, abs - 0.55f);
                float squish = Math.min(excess, (float) (Math.log10(1f + excess * 3f) * 0.25f));
                return -Math.signum(page) * (excess - squish);
            }
            default: return 0f;
        }
    }

    public static float shrink(int style, float page) {
        float abs = Math.abs(page);
        switch (style) {
            case STACK: {
                float base = 0.12f * Math.min(1f, abs);
                if (page < 0f) {
                    float excess = Math.max(0f, abs - 0.10f);
                    float depth = Math.min(1f, excess / 1.5f);
                    return Math.min(0.32f, base + depth * 0.14f);
                }
                return base * 0.5f;
            }
            case COMPACT: {
                return Math.min(0.24f, 0.08f * Math.min(1f, abs) + (page < 0f ? Math.min(0.14f, abs * 0.045f) : 0f));
            }
            case LIFT: {
                float excess = Math.max(0f, abs - 0.55f);
                return Math.min(0.28f, 0.10f * Math.min(1f, abs) + excess * 0.06f);
            }
            default: return 0f;
        }
    }

    public static float drop(int style, float page) {
        return style == LIFT ? 0.06f * Math.abs(bound(page)) : 0f;
    }

    public static float z(int style, float page) {
        if (style == STOCK) return 0f;
        if (page < 0f) {
            float excess = Math.max(0f, -page - (style == STACK ? 0.10f : 0f));
            return Math.max(-28f, -excess * (style == STACK ? 12f : 8f));
        }
        return Math.min(10f, page * 4f);
    }

    public static float alpha(int style, float page) {
        if (style != STACK || page >= -1.2f) return 1f;
        if (page <= -3.8f) return 0f;
        return 1f - ((-page - 1.2f) / 2.6f) * 0.65f;
    }

    private static float bound(float page) {
        return Math.min(1f, Math.max(-1f, page));
    }
}
