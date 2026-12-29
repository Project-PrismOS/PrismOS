package org.prismos.glass;

import android.app.ActivityManager;
import android.app.usage.StorageStatsManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.os.storage.StorageManager;
import android.provider.Settings;
import android.text.format.Formatter;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Additional About phone header. Android owns the original device, build and security rows below. */
public final class AboutHeader extends LinearLayout {
    private static final String ACTION_SYSTEM_UPDATE = Settings.ACTION_SYSTEM_UPDATE_SETTINGS;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "prism-about");
        t.setDaemon(true);
        return t;
    });

    private final int cardBg;
    private final int ink;
    private final int secondary;
    private final int accent;
    private final int track;
    private final boolean compact;
    private final TextView storageSummary;
    private final ProgressBar storageBar;
    private final LinearLayout storageCard;
    private final LinearLayout specGrid;
    private final TextView versionView;
    private boolean animated;
    private int generation;

    public AboutHeader(Context c, AttributeSet attrs) {
        super(c, attrs);
        Configuration cfg = c.getResources().getConfiguration();
        boolean dark = (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        cardBg = c.getColor(dark ? android.R.color.system_neutral1_800 : android.R.color.system_neutral1_0);
        ink = c.getColor(dark ? android.R.color.system_neutral1_50 : android.R.color.system_neutral1_900);
        secondary = c.getColor(dark ? android.R.color.system_neutral2_200 : android.R.color.system_neutral2_700);
        accent = c.getColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_700);
        track = (secondary & 0x00FFFFFF) | 0x26000000;
        compact = cfg.screenWidthDp < 360 || cfg.fontScale >= 1.3f;

        setOrientation(VERTICAL);
        setPadding(0, dp(4), 0, dp(8));

        LinearLayout hero = new LinearLayout(c);
        hero.setOrientation(HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(18), dp(20), dp(18), dp(20));

        PrismMark mark = new PrismMark(c, null);
        mark.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LayoutParams markLp = new LayoutParams(dp(64), dp(64));
        markLp.setMarginEnd(dp(14));
        hero.addView(mark, markLp);

        LinearLayout titles = new LinearLayout(c);
        titles.setOrientation(VERTICAL);
        TextView name = text(c, c.getString(R.string.prism_about_name), 22, ink, true);
        name.setAccessibilityHeading(true);
        titles.addView(name);

        String version = readOptionalString(c, "prism_os_version");
        String subtitle = version.isEmpty() ? Build.MODEL : version + " · " + Build.MODEL;
        versionView = text(c, subtitle, 14, secondary, false);
        versionView.setPadding(0, dp(2), 0, 0);
        titles.addView(versionView);
        hero.addView(titles, new LayoutParams(0, -2, 1f));

        Intent updateIntent = resolveUpdater(c);
        if (updateIntent != null) {
            TextView update = text(c, c.getString(R.string.prism_about_update), 13, accent, true);
            update.setPadding(dp(12), dp(8), dp(12), dp(8));
            update.setMinHeight(dp(48));
            update.setGravity(Gravity.CENTER);
            GradientDrawable pill = new GradientDrawable();
            pill.setColor((accent & 0x00FFFFFF) | 0x1F000000);
            pill.setCornerRadius(dp(20));
            update.setBackground(new RippleDrawable(
                    ColorStateList.valueOf((accent & 0x00FFFFFF) | 0x2E000000), pill, null));
            update.setOnClickListener(v -> {
                try {
                    c.startActivity(updateIntent);
                } catch (ActivityNotFoundException | SecurityException ignored) {
                    v.setVisibility(View.GONE);
                }
            });
            LayoutParams upLp = new LayoutParams(-2, -2);
            if (compact || cfg.screenWidthDp < 440 || cfg.fontScale > 1.05f) {
                upLp.topMargin = dp(8);
                titles.addView(update, upLp);
            } else {
                upLp.setMarginStart(dp(10));
                hero.addView(update, upLp);
            }
        }

        GlassBackground.install(hero, GlassPolicy.SETTINGS);
        addView(hero, new LayoutParams(-1, -2));

        storageCard = card(c);
        LinearLayout storageRow = new LinearLayout(c);
        storageRow.setOrientation(compact ? VERTICAL : HORIZONTAL);
        storageRow.setGravity(Gravity.CENTER_VERTICAL);
        storageRow.addView(text(c, c.getString(R.string.prism_about_storage), 14, ink, true),
                compact ? new LayoutParams(-1, -2) : new LayoutParams(0, -2, 1f));
        storageSummary = text(c, "", 13, secondary, false);
        storageRow.addView(storageSummary);
        storageCard.addView(storageRow);

        storageBar = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
        storageBar.setMax(1000);
        storageBar.setProgressTintList(ColorStateList.valueOf(accent));
        storageBar.setProgressBackgroundTintList(ColorStateList.valueOf(track));
        LayoutParams barLp = new LayoutParams(-1, dp(6));
        barLp.topMargin = dp(10);
        storageCard.addView(storageBar, barLp);
        storageCard.setVisibility(View.GONE);
        LayoutParams storageLp = new LayoutParams(-1, -2);
        storageLp.topMargin = dp(12);
        addView(storageCard, storageLp);

        specGrid = new LinearLayout(c);
        specGrid.setOrientation(VERTICAL);
        specGrid.setVisibility(View.GONE);
        LayoutParams gridLp = new LayoutParams(-1, -2);
        gridLp.topMargin = dp(12);
        addView(specGrid, gridLp);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!animated && animationsEnabled(getContext())) {
            animated = true;
            versionView.setAlpha(0f);
            versionView.animate().alpha(1f).setDuration(220).start();
        }
        loadSpecs();
    }

    @Override protected void onDetachedFromWindow() {
        generation++;
        versionView.animate().cancel();
        versionView.setAlpha(1f);
        super.onDetachedFromWindow();
    }

    private void loadSpecs() {
        int request = ++generation;
        Context viewCtx = getContext();
        Context app = viewCtx.getApplicationContext();
        Display display = getDisplay();
        IO.execute(() -> {
            long[] storage = readStorage(app);
            String soc = readSoc();
            String ram = optional(() -> readRam(app));
            String battery = optional(() -> readBattery(app));
            String screen = optional(() -> readDisplay(viewCtx, display));
            viewCtx.getMainExecutor().execute(() -> {
                if (request != generation || !isAttachedToWindow()) return;
                storageCard.setVisibility(storage == null ? View.GONE : View.VISIBLE);
                if (storage != null) {
                    long total = storage[0];
                    long used = storage[1];
                    storageSummary.setText(viewCtx.getString(R.string.prism_about_usage,
                            Formatter.formatFileSize(viewCtx, used), Formatter.formatFileSize(viewCtx, total)));
                    storageBar.setProgress((int) Math.min(1000, Math.round(used * 1000.0 / total)));
                }
                bindSpecs(viewCtx, soc, ram, battery, screen);
            });
        });
    }

    private void bindSpecs(Context c, String soc, String ram, String battery, String display) {
        specGrid.removeAllViews();
        String[][] entries = {
            {c.getString(R.string.prism_about_soc), soc},
            {c.getString(R.string.prism_about_ram), ram},
            {c.getString(R.string.prism_about_battery), battery},
            {c.getString(R.string.prism_about_display), display},
        };
        java.util.List<String[]> visible = new java.util.ArrayList<>(4);
        for (String[] entry : entries) {
            if (entry[1] != null && !entry[1].isEmpty()) visible.add(entry);
        }
        if (visible.isEmpty()) {
            specGrid.setVisibility(View.GONE);
            return;
        }
        int step = compact ? 1 : 2;
        for (int i = 0; i < visible.size(); i += step) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(HORIZONTAL);
            if (i > 0) {
                LayoutParams rowLp = new LayoutParams(-1, -2);
                rowLp.topMargin = dp(12);
                specGrid.addView(row, rowLp);
            } else {
                specGrid.addView(row, new LayoutParams(-1, -2));
            }
            for (int j = 0; j < step && i + j < visible.size(); j++) {
                String[] item = visible.get(i + j);
                LinearLayout tile = card(c);
                tile.addView(text(c, item[0], 13, secondary, false));
                TextView value = text(c, item[1], 15, ink, true);
                value.setPadding(0, dp(4), 0, 0);
                tile.addView(value);
                LayoutParams lp = new LayoutParams(0, -1, 1f);
                if (j > 0) lp.setMarginStart(dp(12));
                row.addView(tile, lp);
            }
            if (!compact && i + 1 >= visible.size()) {
                View spacer = new View(c);
                LayoutParams lp = new LayoutParams(0, 0, 1f);
                lp.setMarginStart(dp(12));
                row.addView(spacer, lp);
            }
        }
        specGrid.setVisibility(View.VISIBLE);
    }

    private LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(VERTICAL);
        l.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardBg);
        bg.setCornerRadius(dp(20));
        l.setBackground(bg);
        return l;
    }

    private TextView text(Context c, CharSequence s, int sp, int color, boolean medium) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (medium) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    private static boolean animationsEnabled(Context c) {
        return Settings.Global.getFloat(c.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f;
    }

    private static String readOptionalString(Context c, String name) {
        int id = c.getResources().getIdentifier(name, "string", c.getPackageName());
        if (id == 0) return "";
        return c.getString(id).trim();
    }

    private static Intent resolveUpdater(Context c) {
        PackageManager pm = c.getPackageManager();
        Intent system = new Intent(ACTION_SYSTEM_UPDATE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        int flags = PackageManager.MATCH_DEFAULT_ONLY | PackageManager.MATCH_SYSTEM_ONLY;
        for (var match : pm.queryIntentActivities(system, flags)) {
            var info = match.activityInfo;
            if (info == null || !info.exported) continue;
            if (info.permission != null && c.checkSelfPermission(info.permission)
                    != PackageManager.PERMISSION_GRANTED) continue;
            return system.setClassName(info.packageName, info.name);
        }
        return null;
    }

    private static long[] readStorage(Context c) {
        try {
            StorageStatsManager stats = c.getSystemService(StorageStatsManager.class);
            if (stats != null) {
                long total = stats.getTotalBytes(StorageManager.UUID_DEFAULT);
                long free = stats.getFreeBytes(StorageManager.UUID_DEFAULT);
                if (total > 0 && free >= 0 && free <= total) return new long[] {total, total - free};
            }
        } catch (IOException | RuntimeException ignored) {}
        try {
            StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
            long total = fs.getTotalBytes();
            long free = fs.getAvailableBytes();
            if (total > 0 && free >= 0 && free <= total) return new long[] {total, total - free};
        } catch (RuntimeException ignored) {}
        return null;
    }

    private static String readSoc() {
        if (Build.VERSION.SDK_INT < 31) return "";
        String model = Build.SOC_MODEL;
        if (model == null) return "";
        model = model.trim();
        return model.isEmpty() || "unknown".equalsIgnoreCase(model) ? "" : model;
    }

    private static String readRam(Context c) {
        ActivityManager am = c.getSystemService(ActivityManager.class);
        if (am == null) return "";
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(info);
        if (info.totalMem <= 0) return "";
        return Formatter.formatFileSize(c, info.totalMem);
    }

    private static String readBattery(Context c) {
        BatteryManager bm = c.getSystemService(BatteryManager.class);
        if (bm == null) return "";
        int pct = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
        return pct >= 0 && pct <= 100 ? String.format(Locale.getDefault(), "%d%%", pct) : "";
    }

    private static String optional(java.util.function.Supplier<String> read) {
        try {
            return read.get();
        } catch (RuntimeException unavailable) {
            return "";
        }
    }

    private static String readDisplay(Context c, Display d) {
        if (d == null) return "";
        Display.Mode current = d.getMode();
        if (current == null) return "";
        int curHz = Math.round(current.getRefreshRate());
        int maxHz = curHz;
        for (Display.Mode m : d.getSupportedModes()) {
            if (m.getPhysicalWidth() == current.getPhysicalWidth()
                    && m.getPhysicalHeight() == current.getPhysicalHeight()) {
                maxHz = Math.max(maxHz, Math.round(m.getRefreshRate()));
            }
        }
        String res = current.getPhysicalWidth() + " × " + current.getPhysicalHeight();
        if (maxHz > curHz) {
            return c.getString(R.string.prism_about_max, res, curHz, maxHz);
        }
        return c.getString(R.string.prism_about_current, res, curHz);
    }
}
