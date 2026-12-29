package org.prismos.controls;

/** Match each word anywhere in the localized title, summary or list of settings. */
public final class Search {
    private Search() {}

    public static boolean matches(String terms, String query) {
        for (String part : query.split("\\s+")) {
            if (!terms.contains(part)) return false;
        }
        return true;
    }
}
