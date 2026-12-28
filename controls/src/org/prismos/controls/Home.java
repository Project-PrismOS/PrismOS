package org.prismos.controls;

/** Keep the device profile as the upper bound, including in landscape. */
public final class Home {
    private Home() {}
    public static final String DRAWER = "prism_drawer_columns";

    public static int columns(int stock, int choice) {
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
