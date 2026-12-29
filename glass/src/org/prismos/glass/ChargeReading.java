package org.prismos.glass;

import java.util.Locale;
import java.util.StringJoiner;

/** One battery sample. Android reports tenths of a degree, millivolts and microamps. */
public final class ChargeReading {
    private ChargeReading() {}

    public static String format(int mode, int tenths, int mv, int ua, Locale locale) {
        StringJoiner parts = new StringJoiner(" · ");
        boolean voltage = mv > 0 && mv <= 20000;
        // A negative value means net discharge. Never present it as incoming power.
        boolean current = ua > 0 && ua <= 50000000;
        if ((mode == 1 || mode == 3) && tenths >= -500 && tenths <= 1000) {
            parts.add(String.format(locale, "%.1f °C", tenths / 10.0));
        }
        if (mode == 2) {
            if (voltage) parts.add(String.format(locale, "%.2f V", mv / 1000.0));
            if (current) parts.add(String.format(locale, "%.2f A", ua / 1e6));
        }
        if (mode == 3 && voltage && current) {
            parts.add(String.format(locale, "≈%.1f W", mv * (double) ua / 1e9));
        }
        return parts.toString();
    }
}
