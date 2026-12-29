package org.prismos.glass;

/** Classify activities without looking at the notification's title, extras or package. */
public final class NowBarPolicy {
    private NowBarPolicy() {}

    public static final int NONE = 0, CALL = 1, DIRECTIONS = 2, TIMER = 3, MEDIA = 4,
            PROGRESS = 5, LIVE = 6;

    public static int classify(String category, boolean media, boolean promoted) {
        if ("call".equals(category)) return CALL;
        if ("navigation".equals(category)) return DIRECTIONS;
        if ("alarm".equals(category) || "stopwatch".equals(category)) return TIMER;
        if (media) return MEDIA;
        if ("progress".equals(category)) return PROGRESS;
        return promoted ? LIVE : NONE;
    }

    public static int visible(int mode, boolean dozing, int owner, int current, int kind) {
        if (owner < 0 || owner != current || (mode != 1 && mode != 2)) return NONE;
        if (dozing && mode != 2) return NONE;
        return kind >= CALL && kind <= LIVE ? kind : NONE;
    }
}
