package org.prismos.controls;

/** Keep the device profile as the upper bound, including in landscape. */
public final class Home {
    private Home() {}
    public static final String LABELS = "prism_app_labels";

    /** One line, with no directional overrides or partial surrogate pairs. */
    public static String cleanLabel(String input) {
        StringBuilder label = new StringBuilder();
        input.codePoints().filter(c -> !Character.isISOControl(c)
                && c != 0x2028 && c != 0x2029 && !(c >= 0x202a && c <= 0x202e)
                && !(c >= 0x2066 && c <= 0x2069) && !(c >= 0xd800 && c <= 0xdfff))
                .limit(40).forEachOrdered(label::appendCodePoint);
        return label.toString().strip();
    }

    public static final String DRAWER = "prism_drawer_columns";

    public static final String LOCK_FOLDERS = "prism_folder_lock";
    public static final String FOLDER_MOTION = "prism_folder_motion";

    public static boolean allowDrop(boolean locked, boolean sameFolder) {
        return !locked || sameFolder;
    }

    public static float folderStiffness(int motion, float original) {
        return motion == 1 ? 425f : motion == 2 ? 560f : original;
    }

    public static float folderDamping(int motion, float original) {
        return motion == 1 ? .91f : motion == 2 ? .77f : original;
    }

    public static final String FLOAT = "prism_float_size";

    public static int floatPercent(int choice) {
        return choice == 1 ? 50 : choice == 2 ? 68 : choice == 3 ? 84 : 0;
    }

    public static int span(int x, int y, boolean folder) {
        return x == y && x >= 1 && x <= (folder ? 3 : 2) ? x : 1;
    }

    public static boolean fits(int x, int y, int size, int columns, int rows) {
        return size > 0 && x >= 0 && y >= 0 && x <= columns - size && y <= rows - size;
    }

    public static final int DRAWER_LIST = 3, GROUPED = 4, PAGED = 5;

    /** Keep a page reachable after rotation or removal of the last app. */
    public static int pageCount(int count, int columns) {
        return 1 + Math.max(0, count - 1) / (4 * Math.max(1, columns));
    }

    public static int page(int requested, int count, int columns) {
        return Math.max(0, Math.min(requested, pageCount(count, columns) - 1));
    }

    public static int columns(int stock, int choice) {
        if (choice == DRAWER_LIST) return 1;
        if (choice == 1) return Math.min(stock, 3);
        if (choice == 2) return Math.min(stock, 4);
        return stock;
    }

    public static int folderLimit(int stock, int choice) {
        return choice == 1 || choice == 2 ? Math.min(stock, choice + 1) : stock;
    }

    public static String keepKey(int user, String pkg) {
        return "keep:" + user + ":" + pkg;
    }
}
