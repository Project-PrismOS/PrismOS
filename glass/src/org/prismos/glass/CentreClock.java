package org.prismos.glass;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.text.format.DateFormat;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;
import java.text.NumberFormat;

/** A glanceable clock, date and battery level. Only listens while QS is visible. */
public final class CentreClock extends LinearLayout {
    private final TextView battery;
    private boolean listening;
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            if (scale <= 0 || level < 0 || level > scale) {
                battery.setVisibility(GONE);
                return;
            }
            battery.setVisibility(VISIBLE);
            String percent = NumberFormat.getPercentInstance().format((double) level / scale);
            battery.setText(context.getString(R.string.prism_centre_battery, percent));
        }
    };

    public CentreClock(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(16);
        setPadding(pad, dp(10), pad, dp(10));
        var shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{context.getColor(android.R.color.system_accent1_700),
                        context.getColor(android.R.color.system_neutral1_900)});
        shape.setCornerRadius(dp(30));
        shape.setStroke(dp(1), 0x33ffffff);
        setBackground(shape);
        var locale = getResources().getConfiguration().getLocales().get(0);
        TextClock day = new TextClock(context);
        String date = DateFormat.getBestDateTimePattern(locale, "EEE MMM d");
        day.setFormat12Hour(date);
        day.setFormat24Hour(date);
        addLine(day, 32, 16);
        TextClock time = new TextClock(context);
        time.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        time.setLetterSpacing(-.04f);
        addLine(time, 58, 44);
        battery = new TextView(context);
        battery.setVisibility(GONE);
        addLine(battery, 32, 14);
    }

    private void addLine(TextView view, int height, int max) {
        view.setTextColor(0xffffffff);
        view.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        view.setMaxLines(1);
        view.setAutoSizeTextTypeUniformWithConfiguration(11, max, 1, TypedValue.COMPLEX_UNIT_SP);
        addView(view, new LayoutParams(-1, dp(height)));
    }

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (visible && !listening) {
            getContext().registerReceiver(receiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                    Context.RECEIVER_NOT_EXPORTED);
            listening = true;
        } else if (!visible) stop();
    }

    private void stop() {
        if (listening) getContext().unregisterReceiver(receiver);
        listening = false;
    }

    @Override protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }
}
