package org.prismos.controls;

public final class EdgeSwipe {
    private EdgeSwipe() {}
    public static final String SETTING = "prism_edgego_swipe";
    public static final int OFF = 0, LEFT = 1, RIGHT = 2;
    public static final int DEFAULT = RIGHT;

    public static boolean matches(int side, boolean left, float startY, int height,
            float dx, float dy, float density) {
        if (side != (left ? LEFT : RIGHT) || height <= 0 || density <= 0) return false;
        float inward = left ? dx : -dx;
        // Relaxed trigger zone (middle 56% height, >= 48dp inward, generous angle)
        return startY >= height * .22f && startY <= height * .78f
                && inward >= density * 48f && Math.abs(dy) <= inward * .65f;
    }
}
