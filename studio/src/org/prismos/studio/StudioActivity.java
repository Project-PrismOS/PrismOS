package org.prismos.studio;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import android.window.OnBackInvokedDispatcher;
import org.prismos.glass.Glass;

public final class StudioActivity extends Page {
    private static final String[] MOTION = {"prism_motion_enabled", "prism_motion_open_ms",
            "prism_motion_stiffness", "prism_motion_damping"};
    private static final int[] STOCK = {0, 500, 100, 100};
    private int screen;
    private Sample preview;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::up);
        show(saved == null ? 0 : saved.getInt("screen"));
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("screen", screen);
    }

    private void up() {
        if (screen == 0) finish();
        else show(0);
    }

    private void show(int page) {
        screen = page;
        preview = null;
        heading(page == 0 ? R.string.app_name : page == 1 ? R.string.glass : R.string.motion, this::up);
        if (page != 2) {
            LinearLayout hero = group();
            if (page == 0) hero.addView(label(getText(R.string.glass), 20, ink));
            preview = new Sample(this);
            LinearLayout.LayoutParams box = new LinearLayout.LayoutParams(-1, dp(172));
            box.topMargin = dp(10);
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(surface);
            mask.setCornerRadius(dp(18));
            preview.setBackground(mask);
            preview.setClipToOutline(true);
            hero.addView(preview, box);
            if (page == 0) hero.addView(action(R.string.customize, () -> show(1)));
        }
        if (page == 0) {
            LinearLayout motion = group();
            motion.addView(action(R.string.motion, () -> show(2)));
            motion.addView(label(getText(R.string.motion_desc), 15, secondary));
            return;
        }
        boolean glass = page == 1;
        String[] keys = glass ? Glass.KEYS : MOTION;
        int[] defaults = glass ? Glass.DEFAULTS : STOCK;
        LinearLayout controls = group();
        Switch master = new Switch(this);
        master.setText(glass ? R.string.enabled_glass : R.string.enabled_motion);
        master.setTextSize(17);
        master.setMinHeight(dp(52));
        master.setChecked(Settings.Secure.getInt(getContentResolver(), keys[0], 0) == 1);
        controls.addView(master);
        controls.addView(label(getText(glass ? R.string.glass_scope : R.string.motion_scope), 15, secondary));
        LinearLayout sliders = group();
        if (glass) {
            int[] names = {R.string.intensity, R.string.blur, R.string.refraction, R.string.tint, R.string.edge};
            for (int i = 1; i < keys.length; i++)
                slider(sliders, names[i-1], keys[i], defaults[i], 0, 100, R.string.percent);
        } else {
            slider(sliders, R.string.open_duration, keys[1], defaults[1], 300, 750, R.string.milliseconds);
            slider(sliders, R.string.spring, keys[2], defaults[2], 60, 180, R.string.percent);
            slider(sliders, R.string.damping, keys[3], defaults[3], 70, 130, R.string.percent);
        }
        Runnable update = () -> {
            sliders.setAlpha(master.isChecked() ? 1f : .55f);
            for (int i = 0; i < sliders.getChildCount(); i++)
                sliders.getChildAt(i).setEnabled(master.isChecked());
        };
        update.run();
        master.setOnClickListener(v -> {
            if (!write(keys[0], master.isChecked() ? 1 : 0)) master.toggle();
            update.run();
        });
        body.addView(action(R.string.reset, () -> {
            for (int i = 0; i < keys.length; i++)
                if (!write(keys[i], defaults[i])) break;
            show(page);
        }));
    }

    private void slider(LinearLayout parent, int name, String key, int fallback,
            int min, int max, int units) {
        TextView title = label("", 16, ink);
        SeekBar bar = new SeekBar(this);
        bar.setMin(min);
        bar.setMax(max);
        bar.setProgress(Settings.Secure.getInt(getContentResolver(), key, fallback));
        bar.setContentDescription(getText(name));
        bar.setMinimumHeight(dp(52));
        parent.addView(title);
        parent.addView(bar, new LinearLayout.LayoutParams(-1, dp(52)));
        Runnable render = () -> {
            String value = getString(units, bar.getProgress());
            title.setText(getString(name) + "  ·  " + value);
            bar.setStateDescription(value);
        };
        render.run();
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            private boolean dragging;
            public void onStartTrackingTouch(SeekBar b) { dragging = true; }
            public void onStopTrackingTouch(SeekBar b) { dragging = false; save(); }
            public void onProgressChanged(SeekBar b, int value, boolean user) {
                render.run();
                if (user && dragging && preview != null) preview.preview(key, value);
                if (user && !dragging) save();
            }
            private void save() {
                if (preview != null) preview.preview(null, 0);
                if (!write(key, bar.getProgress()))
                    bar.setProgress(Settings.Secure.getInt(getContentResolver(), key, fallback));
            }
        });
    }

    private boolean write(String key, int value) {
        try {
            if (Settings.Secure.putInt(getContentResolver(), key, value)) return true;
        } catch (SecurityException denied) {
            android.util.Log.w("PrismStudio", "Settings are read-only", denied);
        }
        Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
        return false;
    }
}
