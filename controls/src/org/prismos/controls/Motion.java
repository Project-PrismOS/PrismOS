package org.prismos.controls;

public final class Motion {
    private Motion() {}

    /** Monotonic ease-out curves shared by Quickstep and the Studio demonstration. */
    public static float ease(int curve, float t) {
        float u = 1f - Math.min(1, Math.max(0, t));
        return curve == 2 ? 1 - u*u*u*u : 1 - u*u*u;
    }

    public static int closeTime(int ms) {
        return Math.max(160, Math.min(500, ms));
    }
}
