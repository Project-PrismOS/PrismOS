package org.prismos.controls;

public final class EdgeSwipe {
    private EdgeSwipe() {}
    public static final String SETTING = "prism_edgego_swipe";
    public static final int OFF = 0, LEFT = 1, RIGHT = 2;

    public static boolean matches(int side, boolean left, float startY, int height,
            float dx, float dy, float density) {
        if (side != (left ? LEFT : RIGHT) || height <= 0 || density <= 0) return false;
        float inward = left ? dx : -dx;
        return startY >= height * .40f && startY <= height * .60f
                && inward >= density * 88 && Math.abs(dy) <= inward * .45f;
    }
}
