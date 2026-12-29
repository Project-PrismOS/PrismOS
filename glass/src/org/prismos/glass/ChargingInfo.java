package org.prismos.glass;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import java.util.Locale;

public final class ChargingInfo {
    private ChargingInfo() {}

    /** Call on a worker. No polling, receiver registration or wake lock. */
    public static String read(Context context, int mode) {
        if (mode < 1 || mode > 3) return "";
        try {
            Intent battery = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (battery == null || battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    != BatteryManager.BATTERY_STATUS_CHARGING) return "";
            int ua = 0;
            if (mode != 1) {
                BatteryManager manager = context.getSystemService(BatteryManager.class);
                if (manager != null) ua = manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
            }
            return ChargeReading.format(mode,
                    battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE),
                    battery.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0), ua, Locale.getDefault());
        } catch (RuntimeException unavailable) {
            return "";
        }
    }
}
