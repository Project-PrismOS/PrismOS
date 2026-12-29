package org.prismos.controls;

import java.util.TreeSet;

public final class GameRates {
    private GameRates() {}

    /** Hardware modes often report 59.94 or 119.88 rather than a whole number. */
    public static int[] limits(float... refreshRates) {
        TreeSet<Integer> caps = new TreeSet<>();
        caps.add(0);
        for (float rate : refreshRates) {
            if (!Float.isFinite(rate) || rate < 29.9f || rate > 1000) continue;
            for (int divisor = 1; divisor <= Math.round(rate) / 30; divisor++) {
                float fps = rate / divisor;
                int whole = Math.round(fps);
                if (Math.abs(whole - fps) <= whole * .0015f) caps.add(whole);
            }
        }
        return caps.stream().mapToInt(Integer::intValue).toArray();
    }
}
