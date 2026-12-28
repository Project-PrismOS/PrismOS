package org.prismos.controls;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** Ordered shortcuts stored only in the current user's private Studio preferences. */
public final class Shelf {
    public static final int LIMIT = 12;
    private Shelf() {}

    public static List<String> read(String saved) {
        LinkedHashSet<String> keys = new LinkedHashSet<>();
        for (String key : saved.split("\n")) {
            if (!key.isEmpty()) keys.add(key);
            if (keys.size() == LIMIT) break;
        }
        return new ArrayList<>(keys);
    }

    public static boolean add(List<String> keys, String key) {
        if (key.isEmpty() || key.contains("\n")) return false;
        if (keys.contains(key)) return true;
        return keys.size() < LIMIT && keys.add(key);
    }
}
