package org.prismos.studio;

import android.graphics.drawable.GradientDrawable;
import android.view.View;
import org.prismos.glass.GlassPolicy;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import android.window.OnBackInvokedDispatcher;
import org.prismos.glass.Glass;

public final class StudioActivity extends Page {
    private static final String[] MOTION = {"prism_motion_enabled", "prism_motion_open_ms",
            "prism_motion_stiffness", "prism_motion_damping", "prism_motion_close_ms",
            "prism_motion_easing"};
    private static final int[] STOCK = {0, 500, 100, 100, 250, 0};
    private static final int[] SMOOTH = {1, 540, 90, 115, 320, 1};
    private static final int[] SPRING = {1, 410, 145, 82, 210, 2};
    private int screen;
    private Sample preview;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::up);
        show(saved == null ? destination(getIntent()) : saved.getInt("screen"));
    }

    @Override protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        show(destination(intent));
    }

    private static int destination(android.content.Intent intent) {
        if (intent == null || intent.getAction() == null) return 0;
        return switch (intent.getAction()) {
            case "org.prismos.studio.SHOW_HOME" -> 0;
            case "org.prismos.studio.SHOW_GLASS" -> 1;
            case "org.prismos.studio.SHOW_MOTION" -> 2;
            case "org.prismos.studio.SHOW_CENTRE" -> 3;
            case "org.prismos.studio.SHOW_RECENTS" -> 4;
            case "org.prismos.studio.SHOW_DRAWER" -> 5;
            case "org.prismos.studio.SHOW_LOCK" -> 6;
            case "org.prismos.studio.SHOW_AUDIO" -> 7;
            case "org.prismos.studio.SHOW_EDGE" -> 8;
            case "org.prismos.studio.SHOW_APPS" -> 9;
            default -> 0;
        };
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("screen", screen);
    }

    private void up() {
        if (screen == 0) finish();
        else show(0);
    }

    private org.prismos.glass.EdgeLight edgePreview;

    private void previewEdge() {
        if (edgePreview != null) edgePreview.stop();
        int style = Settings.Secure.getInt(getContentResolver(), "prism_edge_light", 0);
        edgePreview = org.prismos.glass.EdgeLight.start(getWindow().getDecorView(), style);
    }

    void showLock() { show(6); }

    private void show(int page) {
        if (page == 7 || page == 8 || page == 9) {
            show(0);
            startActivity(page == 9 ? AppControls.intent(this) : page == 8 ? EdgeActivity.intent(this)
                    : new android.content.Intent(this, AppVolumeActivity.class));
            return;
        }
        screen = page;
        preview = null;
        if (page == 6) {
            heading(R.string.lock_screen, this::up);
            ClockSample clock = new ClockSample(this);
            choices("prism_lock_face", R.string.lock_clock, R.array.lock_styles,
                    this::showLock, this::showLock);
            if (Settings.Secure.getInt(getContentResolver(), "prism_lock_face", 0) == 4) {
                LinearLayout edit = group();
                slider(edit, R.string.weight, "prism_lock_weight", 600, 200, 800, R.string.axis, clock::weight);
                slider(edit, R.string.width, "prism_lock_width", 100, 30, 120, R.string.axis, clock::width);
                slider(edit, R.string.roundness, "prism_lock_round", 100, 0, 100, R.string.percent, clock::round);
                Switch slant = new Switch(this);
                slant.setText(R.string.slanted);
                slant.setMinHeight(dp(52));
                slant.setChecked(Settings.Secure.getInt(getContentResolver(), "prism_lock_slant", 0) == 1);
                slant.setOnClickListener(v -> {
                    if (!write("prism_lock_slant", slant.isChecked() ? 1 : 0)) slant.toggle();
                    clock.slant(slant.isChecked());
                });
                edit.addView(slant);
                edit.addView(action(R.string.reset, () -> {
                    if (write("prism_lock_weight", 600) && write("prism_lock_width", 100)
                            && write("prism_lock_round", 100)) write("prism_lock_slant", 0);
                    showLock();
                }));
            }
            int aod = getResources().getIdentifier("config_dozeAlwaysOnDisplayAvailable", "bool", "android");
            if (aod != 0 && getResources().getBoolean(aod)) {
                choices("prism_aod_face", R.string.aod_clock, R.array.aod_styles, this::showLock, () -> {});
            }
            choices("prism_now_bar", R.string.now_bar, R.array.now_bar_modes,
                    this::showLock, () -> {}).addView(label(getText(R.string.now_bar_info), 14, secondary));
            choices("prism_screen_reveal", R.string.screen_reveal, R.array.screen_effects,
                    this::showLock, () -> {}).addView(label(getText(R.string.reveal_note), 14, secondary));
            choices("prism_charge_ripple", R.string.charging, R.array.charge_styles, this::showLock, () -> {});
            group().addView(label(getText(R.string.charge_note), 14, secondary));
            choices("prism_charge_details", R.string.charge_details, R.array.charge_readings,
                    this::showLock, () -> {}).addView(label(getText(R.string.charge_help), 14, secondary));
            LinearLayout lights = choices("prism_edge_light", R.string.edge_light,
                    R.array.edge_colors, this::showLock, this::previewEdge);
            lights.addView(label(getText(R.string.edge_help), 14, secondary));
            LinearLayout note = group();
            note.addView(label(getText(R.string.lock_note), 15, secondary));
            android.content.Intent settings = new android.content.Intent("android.settings.LOCK_SCREEN_SETTINGS")
                    .setPackage("com.android.settings");
            if (settings.resolveActivity(getPackageManager()) != null) {
                note.addView(action(R.string.lock_options, () -> {
                    try {
                        startActivity(settings);
                    } catch (android.content.ActivityNotFoundException | SecurityException e) {
                        Toast.makeText(this, R.string.app_missing, Toast.LENGTH_SHORT).show();
                    }
                }));
            }
            return;
        }
        if (page == 5) {
            heading(R.string.drawer, this::up);
            new DrawerPage(this, () -> show(5));
            return;
        }
        if (page == 4) {
            heading(R.string.recents, this::up);
            new RecentsPage(this, () -> show(4));
            return;
        }
        if (page == 3) {
            heading(R.string.centre, this::up);
            new CentrePage(this, () -> show(3));
            return;
        }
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
            Dashboard.populate(this, (View) preview.getParent(), () -> show(1), () -> show(2),
                    () -> show(3), () -> show(4), () -> show(5));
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
        if (!glass) {
            LinearLayout presets = group();
            presets.addView(label(getText(R.string.presets), 18, ink));
            presets.addView(action(R.string.stock, () -> applyMotion(STOCK)));
            presets.addView(action(R.string.smooth, () -> applyMotion(SMOOTH)));
            presets.addView(action(R.string.spring_preset, () -> applyMotion(SPRING)));
            MotionPreview demo = new MotionPreview(this, MOTION, STOCK);
            presets.addView(demo, new LinearLayout.LayoutParams(-1, dp(144)));
            presets.addView(action(R.string.try_motion, demo::play));
            presets.addView(action(R.string.try_fallback, demo::fallback));
        }
        LinearLayout sliders = group();
        if (glass) {
            int[] names = {R.string.intensity, R.string.blur, R.string.refraction, R.string.tint, R.string.edge};
            for (int i = 1; i < keys.length; i++)
                slider(sliders, names[i-1], keys[i], defaults[i], 0, 100, R.string.percent);
        } else {
            slider(sliders, R.string.open_duration, keys[1], defaults[1], 300, 750, R.string.milliseconds);
            slider(sliders, R.string.close_duration, keys[4], defaults[4], 160, 500, R.string.milliseconds);
            slider(sliders, R.string.spring, keys[2], defaults[2], 60, 180, R.string.percent);
            slider(sliders, R.string.damping, keys[3], defaults[3], 70, 130, R.string.percent);
        }
        LinearLayout options = glass ? glassOptions()
                : choices(keys[5], R.string.easing, R.array.easings, () -> show(2), () -> {});
        Runnable update = () -> {
            if (options != null) options.setVisibility(master.isChecked() ? View.VISIBLE : View.GONE);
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
            if (glass) for (String option : Glass.OPTIONS) if (!write(option, 1)) break;
            show(page);
        }));
    }

    private void applyMotion(int[] values) {
        // Leave customization off if a write fails partway through a preset.
        if (!write(MOTION[0], 0)) return;
        boolean saved = true;
        for (int i = 1; i < values.length; i++) {
            if (!write(MOTION[i], values[i])) {
                saved = false;
                break;
            }
        }
        if (saved && values[0] == 1) write(MOTION[0], 1);
        show(2);
    }

    private LinearLayout glassOptions() {
        LinearLayout panel = group();
        panel.addView(label(getText(R.string.quality), 18, ink));
        RadioGroup group = new RadioGroup(this);
        int quality = Settings.Secure.getInt(getContentResolver(), GlassPolicy.QUALITY, 1);
        String[] names = getResources().getStringArray(R.array.levels);
        if (quality < 0 || quality >= names.length) quality = 1;
        for (int i = 0; i < names.length; i++) {
            RadioButton option = new RadioButton(this);
            option.setId(View.generateViewId());
            option.setText(names[i]);
            option.setMinHeight(dp(48));
            group.addView(option);
            if (quality == i) group.check(option.getId());
        }
        group.setOnCheckedChangeListener((g, id) -> {
            int position = g.indexOfChild(g.findViewById(id));
            if (position >= 0 && !write(GlassPolicy.QUALITY, position)) show(1);
        });
        panel.addView(group);
        TextView header = label(getText(R.string.surfaces), 18, ink);
        header.setPadding(0, dp(16), 0, 0);
        panel.addView(header);
        client(panel, GlassPolicy.SETTINGS_ENABLED, R.string.glass_settings);
        client(panel, GlassPolicy.DOCK_ENABLED, R.string.glass_launcher);
        client(panel, GlassPolicy.PANEL_ENABLED, R.string.glass_panel);
        client(panel, GlassPolicy.SHADE_ENABLED, R.string.glass_shade);
        client(panel, GlassPolicy.VOLUME_ENABLED, R.string.glass_volume);
        client(panel, GlassPolicy.FOLDERS_ENABLED, R.string.glass_folders);
        return panel;
    }

    private void client(LinearLayout parent, String key, int name) {
        Switch option = new Switch(this);
        option.setMinHeight(dp(52));
        option.setText(name);
        option.setTextSize(16);
        option.setChecked(Settings.Secure.getInt(getContentResolver(), key, 1) == 1);
        option.setOnClickListener(v -> {
            if (!write(key, option.isChecked() ? 1 : 0)) option.toggle();
        });
        parent.addView(option);
    }

    private void slider(LinearLayout parent, int name, String key, int fallback,
            int min, int max, int units) {
        slider(parent, name, key, fallback, min, max, units, ignored -> {});
    }

    void slider(LinearLayout parent, int name, String key, int fallback, int min, int max,
            int units, java.util.function.IntConsumer onValue) {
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
            onValue.accept(bar.getProgress());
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

    LinearLayout choices(String key, int title, int array, Runnable reload, Runnable preview) {
        LinearLayout section = group();
        TextView header = label(getText(title), 18, ink);
        header.setAccessibilityHeading(true);
        section.addView(header);
        RadioGroup group = new RadioGroup(this);
        String[] entries = getResources().getStringArray(array);
        int selected = Settings.Secure.getInt(getContentResolver(), key,
                array == R.array.recents_styles ? org.prismos.controls.Recents.STACK : 0);
        if (selected < 0 || selected >= entries.length) selected = 0;
        for (int i = 0; i < entries.length; i++) {
            RadioButton item = new RadioButton(this);
            item.setId(View.generateViewId());
            item.setText(entries[i]);
            item.setMinHeight(dp(48));
            group.addView(item);
            if (i == selected) group.check(item.getId());
        }
        section.addView(group);
        group.setOnCheckedChangeListener((g, id) -> {
            int value = g.indexOfChild(g.findViewById(id));
            if (value < 0) return;
            if (!write(key, value)) reload.run();
            else preview.run();
        });
        return section;
    }

    boolean write(String key, int value) {
        try {
            if (Settings.Secure.putInt(getContentResolver(), key, value)) return true;
        } catch (SecurityException denied) {
            android.util.Log.w("PrismStudio", "Settings are read-only", denied);
        }
        Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
        return false;
    }
}
