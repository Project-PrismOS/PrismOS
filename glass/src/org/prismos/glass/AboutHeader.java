package org.prismos.glass;

import android.app.ActivityManager;
import android.app.usage.StorageStatsManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.*;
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
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Modern PrismOS About Phone hero card (warm frosted glass, version pills,
 * maintainer & project badges, device outline, and 2x3 live spec grid).
 */
public final class AboutHeader extends LinearLayout {
    private static final String ACTION_SYSTEM_UPDATE = Settings.ACTION_SYSTEM_UPDATE_SETTINGS;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "prism-about");
        t.setDaemon(true);
        return t;
    });

    // Warm gold/sand Monet-friendly palette matching default theme
    private static final int WARM_BG = 0xFF1A1712;
    private static final int WARM_CARD = 0xFF231F19;
    private static final int WARM_STROKE = 0x2EFFFFFF;
    private static final int WARM_GOLD = 0xFFD4BC8B;

    private final boolean dark;
    private final int cardBg;
    private final int subCardBg;
    private final int ink;
    private final int secondary;
    private final int accent;
    private final int track;
    private final LinearLayout specContainer;
    private int generation;

    public AboutHeader(Context c, AttributeSet attrs) {
        super(c, attrs);
        Configuration cfg = c.getResources().getConfiguration();
        dark = (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        cardBg = dark ? WARM_BG : c.getColor(android.R.color.system_neutral1_50);
        subCardBg = dark ? WARM_CARD : c.getColor(android.R.color.system_neutral1_0);
        ink = dark ? 0xFFF7F2E9 : c.getColor(android.R.color.system_neutral1_900);
        secondary = dark ? 0xFFC2B7A3 : c.getColor(android.R.color.system_neutral2_700);
        accent = dark ? WARM_GOLD : c.getColor(android.R.color.system_accent1_700);
        track = (accent & 0x00FFFFFF) | 0x2E000000;

        setOrientation(VERTICAL);
        setPadding(0, dp(4), 0, dp(10));

        // ================= HERO CARD (PrismOS Logo + Name + Pills + Maintainer/Project) =================
        LinearLayout hero = new LinearLayout(c);
        hero.setOrientation(VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(dp(18), dp(24), dp(18), dp(18));
        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                dark
                        ? new int[]{0xFF2B241A, 0xFF1F1B15, 0xFF473724}
                        : new int[]{0xFFF4EDE0, 0xFFEDE3D1, 0xFFDDCBA9});
        heroBg.setCornerRadius(dp(28));
        heroBg.setStroke(Math.max(1, dp(1)), dark ? WARM_STROKE : 0x22000000);
        hero.setBackground(heroBg);

        // PrismOS Mark Logo
        PrismMark mark = new PrismMark(c, null);
        mark.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LayoutParams markLp = new LayoutParams(dp(58), dp(58));
        markLp.bottomMargin = dp(10);
        hero.addView(mark, markLp);

        // Title: PrismOS
        String osName = readOptionalString(c, "prism_about_name");
        if (osName.isEmpty()) osName = "PrismOS";
        TextView title = text(c, osName, 27, ink, true);
        title.setGravity(Gravity.CENTER);
        title.setAccessibilityHeading(true);
        hero.addView(title);

        // Subtitle: LIQUID EDITION
        TextView edition = text(c, "LIQUID EDITION", 10, accent, true);
        edition.setGravity(Gravity.CENTER);
        edition.setLetterSpacing(0.28f);
        edition.setPadding(0, dp(4), 0, dp(14));
        hero.addView(edition);

        // 3 Pills Row: [17.0] [UNOFFICIAL] [v1.0]
        LinearLayout pills = new LinearLayout(c);
        pills.setOrientation(HORIZONTAL);
        pills.setGravity(Gravity.CENTER);
        String releaseVer = Build.VERSION.RELEASE == null ? "17" : Build.VERSION.RELEASE;
        if (!releaseVer.contains(".")) releaseVer = releaseVer + ".0";
        String buildType = getSysProp("ro.prism.releasetype",
                getSysProp("ro.lineage.releasetype", "UNOFFICIAL")).toUpperCase(Locale.ROOT);
        String prismVer = readOptionalString(c, "prism_os_version");
        if (prismVer.isEmpty()) prismVer = "v1.0";

        pills.addView(makePill(c, releaseVer, accent, dark ? 0xFF1A150E : 0xFFFFFFFF, true));
        pills.addView(spacer(c, dp(8)));
        pills.addView(makePill(c, buildType, dark ? 0xFF14120F : 0xFFE5DEC9, ink, true));
        pills.addView(spacer(c, dp(8)));
        pills.addView(makePill(c, prismVer, dark ? 0x663A3227 : 0x44C8B48E, ink, false));
        hero.addView(pills);

        // 2-Column Badges: [Yash / FOUNDER]  [<ro.prism.maintainer> / MAINTAINER]
        LinearLayout creditsRow = new LinearLayout(c);
        creditsRow.setOrientation(HORIZONTAL);
        LayoutParams crLp = new LayoutParams(-1, -2);
        crLp.topMargin = dp(18);
        String maintainer = getSysProp("ro.prism.maintainer", readOptionalString(c, "prism_maintainer"));
        if (maintainer.isEmpty()) maintainer = "Set ro.prism.maintainer";
        creditsRow.addView(makeBadgeCard(c, "Yash", "FOUNDER"),
                new LayoutParams(0, -2, 1f));
        creditsRow.addView(spacer(c, dp(10)));
        creditsRow.addView(makeBadgeCard(c, maintainer, "MAINTAINER"),
                new LayoutParams(0, -2, 1f));
        hero.addView(creditsRow, crLp);

        // Optional Update button
        Intent updateIntent = resolveUpdater(c);
        if (updateIntent != null) {
            TextView update = text(c, c.getString(R.string.prism_about_update), 13, accent, true);
            update.setGravity(Gravity.CENTER);
            update.setPadding(dp(16), dp(9), dp(16), dp(9));
            GradientDrawable uBg = new GradientDrawable();
            uBg.setColor((accent & 0x00FFFFFF) | 0x1F000000);
            uBg.setCornerRadius(dp(20));
            uBg.setStroke(Math.max(1, dp(1)), (accent & 0x00FFFFFF) | 0x44000000);
            update.setBackground(new RippleDrawable(
                    ColorStateList.valueOf((accent & 0x00FFFFFF) | 0x33000000), uBg, null));
            update.setOnClickListener(v -> {
                try { c.startActivity(updateIntent); }
                catch (ActivityNotFoundException | SecurityException ignored) { v.setVisibility(View.GONE); }
            });
            LayoutParams uLp = new LayoutParams(-2, -2);
            uLp.topMargin = dp(14);
            hero.addView(update, uLp);
        }
        addView(hero, new LayoutParams(-1, -2));

        // ================= DEVICE CARD (Redmi 15C 5G + Outline + 2x3 Specs Grid) =================
        LinearLayout devCard = new LinearLayout(c);
        devCard.setOrientation(VERTICAL);
        devCard.setPadding(dp(16), dp(18), dp(16), dp(16));
        GradientDrawable devBg = new GradientDrawable();
        devBg.setColor(cardBg);
        devBg.setCornerRadius(dp(28));
        devBg.setStroke(Math.max(1, dp(1)), dark ? 0x1CFFFFFF : 0x18000000);
        devCard.setBackground(devBg);

        LinearLayout devHeader = new LinearLayout(c);
        devHeader.setOrientation(HORIZONTAL);
        devHeader.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout devTexts = new LinearLayout(c);
        devTexts.setOrientation(VERTICAL);
        devTexts.addView(text(c, friendlyDeviceName(), 20, ink, true));
        TextView subView = text(c, Build.DEVICE + " · " + Build.MODEL, 13, secondary, false);
        subView.setPadding(0, dp(2), 0, 0);
        devTexts.addView(subView);
        devHeader.addView(devTexts, new LayoutParams(0, -2, 1f));

        devHeader.addView(new PhoneOutline(c, accent, secondary), new LayoutParams(dp(44), dp(58)));
        devCard.addView(devHeader);

        specContainer = new LinearLayout(c);
        specContainer.setOrientation(VERTICAL);
        LayoutParams scLp = new LayoutParams(-1, -2);
        scLp.topMargin = dp(14);
        devCard.addView(specContainer, scLp);

        LayoutParams devLp = new LayoutParams(-1, -2);
        devLp.topMargin = dp(12);
        addView(devCard, devLp);
    }

    private static String getSysProp(String key, String fallback) {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Method get = sp.getMethod("get", String.class, String.class);
            String v = (String) get.invoke(null, key, fallback);
            return (v == null || v.trim().isEmpty()) ? fallback : v.trim();
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private String friendlyDeviceName() {
        String dev = Build.DEVICE == null ? "" : Build.DEVICE.toLowerCase(Locale.ROOT);
        if (dev.equals("tornado")) return "Redmi 15C 5G";
        if (dev.equals("air")) return "Redmi 13C 5G";
        return Build.MODEL == null ? "PrismOS Device" : Build.MODEL;
    }

    private View makePill(Context c, String label, int bgColor, int fgColor, boolean bold) {
        TextView tv = text(c, label, 12, fgColor, bold);
        tv.setPadding(dp(14), dp(6), dp(14), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(dp(999));
        bg.setStroke(Math.max(1, dp(1)), dark ? 0x22FFFFFF : 0x16000000);
        tv.setBackground(bg);
        return tv;
    }

    private View makeBadgeCard(Context c, String topText, String bottomLabel) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(12), dp(12), dp(12), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(dark ? 0x80261F17 : 0x99FFFFFF);
        bg.setCornerRadius(dp(18));
        bg.setStroke(Math.max(1, dp(1)), dark ? 0x28FFFFFF : 0x1A000000);
        box.setBackground(bg);

        TextView t = text(c, topText, 14, ink, true);
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER);
        TextView b = text(c, bottomLabel, 10, accent, true);
        b.setLetterSpacing(0.12f);
        b.setGravity(Gravity.CENTER);
        b.setPadding(0, dp(3), 0, 0);
        box.addView(t);
        box.addView(b);
        return box;
    }

    private View spacer(Context c, int widthPx) {
        View v = new View(c);
        v.setLayoutParams(new LayoutParams(widthPx, 1));
        return v;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        loadSpecs();
    }

    @Override protected void onDetachedFromWindow() {
        generation++;
        super.onDetachedFromWindow();
    }

    private void loadSpecs() {
        int request = ++generation;
        Context viewCtx = getContext();
        Context app = viewCtx.getApplicationContext();
        Display display = getDisplay();
        IO.execute(() -> {
            long[] storage = readStorage(app);
            long[] mem = readMemPair(app);
            String soc = readSoc();
            String screen = readDisplay(display);
            String camera = readCameraInfo();
            String battery = readBattery(app);
            viewCtx.getMainExecutor().execute(() -> {
                if (request != generation || !isAttachedToWindow()) return;
                buildSpecGrid(viewCtx, mem, storage, soc, screen, camera, battery);
                specContainer.requestLayout();
                requestLayout();
            });
        });
    }

    private void buildSpecGrid(Context c, long[] mem, long[] storage,
            String soc, String screen, String camera, String battery) {
        specContainer.removeAllViews();

        LinearLayout r1 = row(c, false);
        String memTotal = mem != null ? Formatter.formatShortFileSize(c, mem[1]) : "—";
        String memUsed = mem != null ? Formatter.formatShortFileSize(c, mem[0]) + " used" : "";
        int memPct = (mem != null && mem[1] > 0) ? (int) Math.round(100.0 * mem[0] / mem[1]) : -1;
        r1.addView(makeSpecTile(c, "RAM", "Memory", memTotal, memUsed, memPct),
                new LayoutParams(0, -2, 1f));
        r1.addView(spacer(c, dp(10)));

        String stTotal = storage != null ? Formatter.formatShortFileSize(c, storage[1]) : "—";
        String stUsed = storage != null ? Formatter.formatShortFileSize(c, storage[0]) + " used" : "";
        int stPct = (storage != null && storage[1] > 0) ? (int) Math.round(100.0 * storage[0] / storage[1]) : -1;
        r1.addView(makeSpecTile(c, "DSK", "Storage", stTotal, stUsed, stPct),
                new LayoutParams(0, -2, 1f));
        specContainer.addView(r1);

        LinearLayout r2 = row(c, true);
        r2.addView(makeSpecTile(c, "CPU", "Processor", soc, "", -1),
                new LayoutParams(0, -2, 1f));
        r2.addView(spacer(c, dp(10)));
        String[] dispParts = screen.split("\\|", 2);
        r2.addView(makeSpecTile(c, "DSP", "Display", dispParts[0],
                dispParts.length > 1 ? dispParts[1] : "", -1),
                new LayoutParams(0, -2, 1f));
        specContainer.addView(r2);

        LinearLayout r3 = row(c, true);
        String[] camParts = camera.split("\\|", 2);
        r3.addView(makeSpecTile(c, "CAM", "Camera", camParts[0],
                camParts.length > 1 ? camParts[1] : "", -1),
                new LayoutParams(0, -2, 1f));
        r3.addView(spacer(c, dp(10)));
        String[] batParts = battery.split("\\|", 2);
        r3.addView(makeSpecTile(c, "BAT", "Battery", batParts[0],
                batParts.length > 1 ? batParts[1] : "", -1),
                new LayoutParams(0, -2, 1f));
        specContainer.addView(r3);
    }

    private LinearLayout row(Context c, boolean topGap) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(HORIZONTAL);
        LayoutParams lp = new LayoutParams(-1, -2);
        if (topGap) lp.topMargin = dp(10);
        l.setLayoutParams(lp);
        return l;
    }

    private View makeSpecTile(Context c, String glyph, String label, String value, String sub, int pct) {
        LinearLayout tile = new LinearLayout(c);
        tile.setOrientation(VERTICAL);
        tile.setPadding(dp(14), dp(14), dp(14), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(subCardBg);
        bg.setCornerRadius(dp(20));
        bg.setStroke(Math.max(1, dp(1)), dark ? 0x1EFFFFFF : 0x14000000);
        tile.setBackground(bg);

        LinearLayout top = new LinearLayout(c);
        top.setOrientation(HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView badge = text(c, glyph, 9, accent, true);
        badge.setGravity(Gravity.CENTER);
        badge.setMinWidth(dp(30));
        badge.setMinHeight(dp(26));
        badge.setPadding(dp(6), dp(4), dp(6), dp(4));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor((accent & 0x00FFFFFF) | 0x26000000);
        badgeBg.setCornerRadius(dp(9));
        badge.setBackground(badgeBg);
        top.addView(badge);

        top.addView(new View(c), new LayoutParams(0, 1, 1f));
        if (pct >= 0) top.addView(text(c, pct + "%", 12, accent, true));
        tile.addView(top);

        TextView lView = text(c, label, 11, secondary, false);
        lView.setPadding(0, dp(10), 0, dp(2));
        tile.addView(lView);

        TextView vView = text(c, value, 15, ink, true);
        vView.setMaxLines(2);
        tile.addView(vView);

        if (pct >= 0) {
            ProgressBar bar = new ProgressBar(c, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(100);
            bar.setProgress(Math.max(0, Math.min(100, pct)));
            bar.setProgressTintList(ColorStateList.valueOf(accent));
            bar.setProgressBackgroundTintList(ColorStateList.valueOf(track));
            LayoutParams bp = new LayoutParams(-1, dp(5));
            bp.topMargin = dp(8);
            tile.addView(bar, bp);
        }

        if (!sub.isEmpty()) {
            TextView sView = text(c, sub, 11, secondary, false);
            sView.setPadding(0, dp(4), 0, 0);
            tile.addView(sView);
        }
        return tile;
    }

    private static final class PhoneOutline extends View {
        private final Paint frame = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        PhoneOutline(Context c, int accent, int strokeColor) {
            super(c);
            frame.setStyle(Paint.Style.STROKE);
            frame.setColor(strokeColor);
            frame.setStrokeWidth(c.getResources().getDisplayMetrics().density * 1.6f);
            dot.setStyle(Paint.Style.FILL);
            dot.setColor(accent);
        }
        @Override protected void onDraw(Canvas canvas) {
            float d = getResources().getDisplayMetrics().density;
            float pad = 2f * d;
            RectF r = new RectF(pad, pad, getWidth() - pad, getHeight() - pad);
            canvas.drawRoundRect(r, 8f * d, 8f * d, frame);
            float cx = r.left + 9f * d;
            float cy = r.top + 9f * d;
            canvas.drawCircle(cx, cy, 2.3f * d, dot);
            canvas.drawCircle(cx + 6.5f * d, cy + 3.2f * d, 1.8f * d, dot);
            canvas.drawCircle(cx, cy + 6.5f * d, 2.3f * d, dot);
        }
    }

    private long[] readStorage(Context c) {
        try {
            StorageStatsManager stats = c.getSystemService(StorageStatsManager.class);
            if (stats != null) {
                long total = stats.getTotalBytes(StorageManager.UUID_DEFAULT);
                long free = stats.getFreeBytes(StorageManager.UUID_DEFAULT);
                if (total > 0 && free >= 0 && free <= total) return new long[]{total - free, total};
            }
        } catch (IOException | SecurityException | IllegalArgumentException ignored) {}
        try {
            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            long total = stat.getTotalBytes();
            long used = total - stat.getAvailableBytes();
            if (total > 0) return new long[]{used, total};
        } catch (RuntimeException ignored) {}
        return null;
    }

    private long[] readMemPair(Context c) {
        ActivityManager am = c.getSystemService(ActivityManager.class);
        if (am == null) return null;
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(info);
        if (info.totalMem <= 0) return null;
        return new long[]{Math.max(0, info.totalMem - info.availMem), info.totalMem};
    }

    private String readSoc() {
        String dev = Build.DEVICE == null ? "" : Build.DEVICE.toLowerCase(Locale.ROOT);
        if (dev.equals("tornado")) return "Dimensity 6300";
        if (dev.equals("air")) return "Dimensity 6100+";
        String soc = Build.SOC_MODEL;
        if (soc != null && !soc.isEmpty() && !Build.UNKNOWN.equals(soc)) return soc;
        return Build.HARDWARE != null ? Build.HARDWARE : "Octa-core";
    }

    private String readDisplay(Display display) {
        if (display == null) return "HD+ Display|120 Hz";
        Display.Mode mode = display.getMode();
        int w = mode.getPhysicalWidth();
        int h = mode.getPhysicalHeight();
        int hz = Math.round(mode.getRefreshRate());
        String dev = Build.DEVICE == null ? "" : Build.DEVICE.toLowerCase(Locale.ROOT);
        String title = dev.equals("tornado") ? "6.9\" LCD"
                : dev.equals("air") ? "6.74\" LCD"
                : (Math.min(w, h) + " × " + Math.max(w, h));
        return title + "|" + Math.min(w, h) + " × " + Math.max(w, h) + " · " + hz + " Hz";
    }

    private String readCameraInfo() {
        String dev = Build.DEVICE == null ? "" : Build.DEVICE.toLowerCase(Locale.ROOT);
        if (dev.equals("tornado")) return "50 MP AI|Front 8 MP";
        if (dev.equals("air")) return "50 + 2 MP|Front 5 MP";
        return "Multi-cam|HDR supported";
    }

    private String readBattery(Context c) {
        String dev = Build.DEVICE == null ? "" : Build.DEVICE.toLowerCase(Locale.ROOT);
        String cap = dev.equals("tornado") ? "6000 mAh"
                : dev.equals("air") ? "5000 mAh" : "—";
        Intent sticky = c.registerReceiver(null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (sticky != null) {
            int level = sticky.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = sticky.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int status = sticky.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            if (level >= 0 && scale > 0) {
                int pct = Math.round(level * 100f / scale);
                String st = (status == BatteryManager.BATTERY_STATUS_CHARGING) ? "Charging" : (pct + "%");
                if (cap.equals("—")) cap = pct + "%";
                return cap + "|" + st + (dev.equals("tornado") ? " · 33 W max" : "");
            }
        }
        return cap + "|";
    }

    private static Intent resolveUpdater(Context c) {
        Intent intent = new Intent(ACTION_SYSTEM_UPDATE).setPackage(c.getPackageName());
        PackageManager pm = c.getPackageManager();
        if (intent.resolveActivity(pm) != null) return intent;
        intent = new Intent(ACTION_SYSTEM_UPDATE);
        return intent.resolveActivity(pm) != null ? intent : null;
    }

    private static String readOptionalString(Context c, String name) {
        int id = c.getResources().getIdentifier(name, "string", c.getPackageName());
        if (id == 0) return "";
        return c.getString(id).trim();
    }

    private TextView text(Context c, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(c);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
}
