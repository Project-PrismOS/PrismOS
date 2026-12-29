package org.prismos.studio;

import android.graphics.Typeface;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextClock;

/** An ordinary TextClock follows time and 12/24-hour changes while attached. */
final class ClockSample {
    private final TextClock clock;
    private int weight = 400, width = 100, round;
    private boolean slant;

    ClockSample(StudioActivity host) {
        clock = new TextClock(host);
        clock.setGravity(Gravity.CENTER);
        clock.setMaxLines(1);
        clock.setTextColor(host.accent);
        clock.setAutoSizeTextTypeUniformWithConfiguration(18, 76, 1, TypedValue.COMPLEX_UNIT_SP);
        LinearLayout box = host.group();
        box.addView(clock, new LinearLayout.LayoutParams(-1, host.dp(116)));
        box.addView(host.label(host.getText(R.string.clock_sample), 14, host.secondary));
        var resolver = host.getContentResolver();
        switch (Settings.Secure.getInt(resolver, "prism_lock_face", 0)) {
            case 1 -> { weight = 740; width = 64; round = 100; }
            case 2 -> { weight = 315; width = 110; }
            case 3 -> { weight = 620; width = 78; slant = true; }
            case 4 -> slant = Settings.Secure.getInt(resolver, "prism_lock_slant", 0) == 1;
        }
        update();
    }

    void weight(int value) { weight = value; update(); }
    void width(int value) { width = value; update(); }
    void round(int value) { round = value; update(); }
    void slant(boolean value) { slant = value; update(); }

    private void update() {
        clock.setTypeface(Typeface.create(Typeface.DEFAULT, weight, slant));
        clock.setTextScaleX(width / 100f);
        clock.setFontVariationSettings("'wght' " + weight + ", 'ROND' " + round);
    }
}
