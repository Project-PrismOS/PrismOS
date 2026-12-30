package org.prismos.studio;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Infinity Suite inspired Bento dashboard for Prism Studio. */
final class Dashboard {
    private final Page page;
    private final List<LinearLayout> cards = new ArrayList<>();
    private final LinearLayout grid;
    private final View hero;

    static void populate(StudioActivity p, View hero, Runnable glass, Runnable motion,
            Runnable centre, Runnable recents, Runnable drawer) {
        Dashboard d = new Dashboard(p, hero);
        d.buildBentoHero(p, centre);
        d.card(R.string.glass, R.string.customize, glass, R.string.intensity, R.string.blur,
                R.string.refraction, R.string.tint, R.string.edge, R.string.quality,
                R.string.glass_settings, R.string.glass_launcher, R.string.glass_panel);
        d.card(R.string.centre, R.string.centre_detail, centre,
                R.string.qs_grid, R.string.capture_sound, R.string.panel_style, R.string.slider_style,
                R.string.panel_order, R.string.tile_shape, R.string.volume_motion, R.string.volume_style,
                R.string.media_layout, R.string.island, R.string.clock_extra, R.string.clock_chip,
                R.string.qs_tile_anim, R.string.qs_hide_label, R.string.network_rate,
                R.string.notification_groups, R.string.group_info);
        d.card(R.string.recents, R.string.recents_detail, recents, R.string.card_style,
                R.string.stack, R.string.effect_strength, R.string.recents_note, R.string.keep_hint,
                R.string.float_size, R.string.recents_screenshot, R.string.recents_clear_all,
                R.string.recents_meminfo);
        d.card(R.string.drawer, R.string.drawer_summary, drawer, R.string.drawer_columns,
                R.string.pin_hint, R.string.folder_hint, R.string.stack_hint, R.string.lock_folders,
                R.string.folder_motion);
        d.card(R.string.edgego, R.string.edge_detail,
                () -> p.startActivity(EdgeActivity.intent(p)), R.string.file_dock, R.string.favorites);
        d.card(R.string.motion, R.string.motion_desc, motion,
                R.string.open_duration, R.string.damping, R.string.spring,
                R.string.close_duration, R.string.easing, R.string.presets);
        d.card(R.string.lock_screen, R.string.lock_info, p::showLock,
                R.string.lock_clock, R.string.lock_note, R.string.charging,
                R.string.charge_details, R.string.edge_light, R.string.screen_reveal,
                R.string.now_bar, R.string.now_bar_info,
                R.string.weight, R.string.width, R.string.roundness, R.string.slanted, R.string.aod_clock);
        var home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .resolveActivity(p.getPackageManager());
        if (home != null) d.destination(R.string.home, R.string.home_info,
                new Intent(Intent.ACTION_APPLICATION_PREFERENCES).setPackage(home.getPackageName()));
        d.card(R.string.app_controls, R.string.app_controls_info,
                () -> p.startActivity(AppControls.intent(p)), R.string.app_data, R.string.app_links,
                R.string.app_details, R.string.app_battery);
        d.card(R.string.app_volume, R.string.app_volume_summary,
                () -> p.startActivity(new Intent(p, AppVolumeActivity.class)), R.string.volume_hint);
        String parts = "org.lineageos.lineageparts";
        d.destination(R.string.system_bar, R.string.system_bar_info,
                new Intent(parts + ".STATUS_BAR_SETTINGS").setPackage(parts));
        d.destination(R.string.system_buttons, R.string.system_buttons_info,
                new Intent(parts + ".BUTTON_SETTINGS").setPackage(parts));
        Intent power = new Intent(parts + ".parts.power_menu")
                .setClassName(parts, parts + ".PartsActivity");
        if (power.resolveActivityInfo(p.getPackageManager(), 0) == null) {
            power = new Intent("android.settings.ACTION_POWER_MENU_SETTINGS")
                    .setPackage("com.android.settings");
        }
        d.destination(R.string.power_actions, R.string.power_summary, power);
        d.link(R.string.notify, R.string.notify_info, Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS);
        d.link(R.string.display, R.string.display_info, Settings.ACTION_DISPLAY_SETTINGS);
        d.destination(R.string.backup, R.string.backup_info,
                new Intent("com.android.settings.BACKUP_SETTINGS").setPackage("com.android.settings"));
        d.card(R.string.credits, R.string.thanks,
                () -> p.startActivity(new Intent(p, CreditsActivity.class)));
        d.layout();
    }

    private Dashboard(Page p, View hero) {
        page = p;
        this.hero = hero;
        grid = new LinearLayout(p);
        grid.setOrientation(LinearLayout.VERTICAL);
        EditText search = new EditText(p);
        search.setId(R.id.studio_search);
        search.setHint(R.string.find);
        search.setHintTextColor(p.secondary);
        search.setTextColor(p.ink);
        search.setSingleLine(true);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setTextSize(15);
        search.setPadding(p.dp(20), p.dp(14), p.dp(20), p.dp(14));
        GradientDrawable background = new GradientDrawable();
        background.setColor(p.surface);
        background.setCornerRadius(p.dp(28));
        background.setStroke(Math.max(1, p.dp(1)), p.border);
        search.setBackground(background);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = p.dp(14);
        search.setLayoutParams(params);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) {
                filter(s.toString().trim().toLowerCase(Locale.getDefault()));
            }
        });
        p.body.addView(search, p.body.indexOfChild(hero));
        p.body.addView(grid);
    }

    /** Top Bento showcase: Monet swatches, Wallpapers/Theme Packs, and live Lockscreen card. */
    private void buildBentoHero(StudioActivity p, Runnable openCentre) {
        LinearLayout top = new LinearLayout(p);
        top.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(-1, -2);
        topLp.bottomMargin = p.dp(12);
        top.setLayoutParams(topLp);

        // Left column: Monet Color + Wallpapers / Theme Packs
        LinearLayout left = new LinearLayout(p);
        left.setOrientation(LinearLayout.VERTICAL);

        // Monet Color card
        LinearLayout monet = bentoBox(p, p.surface, 26);
        monet.setPadding(p.dp(14), p.dp(12), p.dp(14), p.dp(14));
        monet.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView mLbl = p.label(p.getText(R.string.monet_color), 13, p.ink);
        mLbl.setPadding(0, 0, 0, p.dp(10));
        monet.addView(mLbl);
        LinearLayout dots = new LinearLayout(p);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setGravity(Gravity.CENTER);
        int[] swatches = {
                p.getColor(android.R.color.system_accent1_100),
                p.getColor(android.R.color.system_accent1_200),
                p.getColor(android.R.color.system_accent1_400),
                p.getColor(android.R.color.system_accent1_700),
        };
        for (int i = 0; i < swatches.length; i++) {
            View dot = new View(p);
            GradientDrawable dg = new GradientDrawable();
            dg.setShape(GradientDrawable.OVAL);
            dg.setColor(swatches[i]);
            dg.setStroke(Math.max(1, p.dp(1)), 0x44FFFFFF);
            dot.setBackground(dg);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(p.dp(28), p.dp(28));
            if (i > 0) dlp.setMarginStart(p.dp(-6));
            dots.addView(dot, dlp);
        }
        monet.addView(dots);
        monet.setOnClickListener(v -> launchSafe(p, new Intent(Intent.ACTION_SET_WALLPAPER)));
        LinearLayout.LayoutParams monetLp = new LinearLayout.LayoutParams(-1, -2);
        monetLp.bottomMargin = p.dp(10);
        left.addView(monet, monetLp);

        // Wallpapers & Theme Packs card
        LinearLayout wp = bentoBox(p, p.surface, 26);
        wp.setPadding(p.dp(10), p.dp(10), p.dp(10), p.dp(10));
        TextView wpBtn = p.label(p.getText(R.string.wallpaper), 14, 0xFFF5EFE6);
        wpBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        wpBtn.setGravity(Gravity.CENTER);
        GradientDrawable wpPill = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{p.accent, 0xFF1D4ED8});
        wpPill.setCornerRadius(p.dp(18));
        wpPill.setStroke(Math.max(1, p.dp(1)), 0x33FFFFFF);
        wpBtn.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), wpPill, null));
        wpBtn.setPadding(0, p.dp(14), 0, p.dp(14));
        wpBtn.setOnClickListener(v -> launchSafe(p, new Intent(Intent.ACTION_SET_WALLPAPER)));
        LinearLayout.LayoutParams wpLp = new LinearLayout.LayoutParams(-1, -2);
        wpLp.bottomMargin = p.dp(8);
        wp.addView(wpBtn, wpLp);

        LinearLayout packRow = new LinearLayout(p);
        packRow.setOrientation(LinearLayout.HORIZONTAL);
        packRow.setGravity(Gravity.CENTER);
        TextView tpLbl = p.label(p.getText(R.string.theme_packs), 11, p.secondary);
        tpLbl.setGravity(Gravity.CENTER);
        tpLbl.setPadding(0, p.dp(2), 0, p.dp(6));
        wp.addView(tpLbl);

        TextView aBtn = p.label("Aa", 15, 0xFFFFFFFF);
        aBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        aBtn.setGravity(Gravity.CENTER);
        GradientDrawable aBg = new GradientDrawable();
        aBg.setColor(p.accent);
        aBg.setCornerRadius(p.dp(16));
        aBtn.setBackground(aBg);
        aBtn.setPadding(0, p.dp(8), 0, p.dp(8));
        aBtn.setOnClickListener(v -> launchSafe(p, new Intent(Settings.ACTION_DISPLAY_SETTINGS)));
        TextView qsBtn = p.label("QS", 13, p.ink);
        qsBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        qsBtn.setGravity(Gravity.CENTER);
        GradientDrawable qBg = new GradientDrawable();
        qBg.setColor(p.paper);
        qBg.setCornerRadius(p.dp(16));
        qBg.setStroke(Math.max(1, p.dp(1)), p.border);
        qsBtn.setBackground(qBg);
        qsBtn.setPadding(0, p.dp(8), 0, p.dp(8));
        qsBtn.setOnClickListener(v -> openCentre.run());
        LinearLayout.LayoutParams pillLp1 = new LinearLayout.LayoutParams(0, -2, 1f);
        pillLp1.setMarginEnd(p.dp(6));
        packRow.addView(aBtn, pillLp1);
        packRow.addView(qsBtn, new LinearLayout.LayoutParams(0, -2, 1f));
        wp.addView(packRow);

        left.addView(wp, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, -2, 1f);
        leftLp.setMarginEnd(p.dp(10));
        top.addView(left, leftLp);

        // Right tall card: Live Lockscreen Clock preview
        LinearLayout lock = bentoBox(p, p.surface, 28);
        GradientDrawable lockBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                p.dark
                        ? new int[]{0xFF1E222B, 0xFF141518}
                        : new int[]{0xFFFFFFFF, 0xFFEBF2FF});
        lockBg.setCornerRadius(p.dp(24));
        if (p.dark) lockBg.setStroke(Math.max(1, p.dp(1)), p.border);
        lock.setBackground(new RippleDrawable(ColorStateList.valueOf(0x222F7CF6), lockBg, null));
        lock.setGravity(Gravity.CENTER);
        lock.setPadding(p.dp(14), p.dp(16), p.dp(14), p.dp(16));
        TextView lockTag = p.label(p.getText(R.string.lock_screen), 12, p.accent);
        lockTag.setLetterSpacing(0.02f);
        lockTag.setGravity(Gravity.CENTER);
        lock.addView(lockTag);
        TextClock clk = new TextClock(p);
        clk.setFormat12Hour("hh\nmm");
        clk.setFormat24Hour("HH\nmm");
        clk.setTextColor(p.ink);
        clk.setTextSize(TypedValue.COMPLEX_UNIT_SP, 40);
        clk.setGravity(Gravity.CENTER);
        clk.setLineSpacing(0f, 0.85f);
        clk.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        clk.setPadding(0, p.dp(12), 0, p.dp(12));
        lock.addView(clk);
        TextView lockSub = p.label("Customize >", 11, p.secondary);
        lockSub.setGravity(Gravity.CENTER);
        lock.addView(lockSub);
        lock.setOnClickListener(v -> p.showLock());
        top.addView(lock, new LinearLayout.LayoutParams(0, -1, 1f));

        // Insert right after search bar (before grid)
        int idx = p.body.indexOfChild(hero);
        p.body.addView(top, idx >= 0 ? idx : p.body.getChildCount());
    }

    private LinearLayout bentoBox(Page p, int bgColor, int radiusDp) {
        LinearLayout box = new LinearLayout(p);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(bgColor);
        shape.setCornerRadius(p.dp(22));
        if (p.dark) shape.setStroke(Math.max(1, p.dp(1)), p.border);
        box.setBackground(new RippleDrawable(
                ColorStateList.valueOf((p.accent & 0x00FFFFFF) | 0x1A000000), shape, null));
        box.setClickable(true);
        box.setFocusable(true);
        return box;
    }

    private static void launchSafe(Page p, Intent intent) {
        try {
            p.startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException ignored) {
            Toast.makeText(p, R.string.app_missing, Toast.LENGTH_SHORT).show();
        }
    }

    private void link(int name, int detail, String action) {
        destination(name, detail, new Intent(action));
    }

    private void destination(int name, int detail, Intent intent) {
        if (intent.resolveActivity(page.getPackageManager()) == null) return;
        card(name, detail, () -> launchSafe(page, intent));
    }

    private static int iconColor(int title, int fallback) {
        if (title == R.string.glass) return 0xFF2F7CF6;
        if (title == R.string.centre) return 0xFF22C55E;
        if (title == R.string.recents) return 0xFF8B5CF6;
        if (title == R.string.drawer) return 0xFFF97316;
        if (title == R.string.edgego) return 0xFF14B8A6;
        if (title == R.string.motion) return 0xFFEAB308;
        if (title == R.string.lock_screen) return 0xFFEC4899;
        if (title == R.string.home) return 0xFF0EA5E9;
        if (title == R.string.app_controls) return 0xFF6366F1;
        if (title == R.string.app_volume) return 0xFF10B981;
        if (title == R.string.power_actions) return 0xFFEF4444;
        if (title == R.string.display) return 0xFFF59E0B;
        if (title == R.string.notify) return 0xFF3B82F6;
        if (title == R.string.credits) return 0xFF64748B;
        return fallback;
    }

    private static int symbol(int title) {
        if (title == R.string.centre) return R.drawable.studio_centre;
        if (title == R.string.drawer) return R.drawable.studio_drawer;
        if (title == R.string.edgego) return R.drawable.studio_edgego;
        if (title == R.string.recents) return R.drawable.studio_recents;
        if (title == R.string.motion) return R.drawable.studio_motion;
        if (title == R.string.lock_screen) return R.drawable.studio_lock_screen;
        if (title == R.string.wallpaper) return R.drawable.studio_wallpaper;
        if (title == R.string.home) return R.drawable.studio_home;
        if (title == R.string.app_controls) return R.drawable.studio_apps;
        if (title == R.string.app_volume) return R.drawable.studio_app_volume;
        if (title == R.string.system_bar) return R.drawable.studio_bar;
        if (title == R.string.system_buttons) return R.drawable.studio_keys;
        if (title == R.string.power_actions) return R.drawable.studio_power;
        if (title == R.string.backup) return R.drawable.studio_backup;
        if (title == R.string.notify) return R.drawable.studio_notify;
        if (title == R.string.display) return R.drawable.studio_display;
        if (title == R.string.credits) return R.drawable.studio_credits;
        if (title == R.string.glass) return R.drawable.studio_glass;
        return 0;
    }

    private void card(int title, int description, Runnable destination, int... terms) {
        StringBuilder lookup = new StringBuilder(page.getString(title)).append(' ')
                .append(page.getString(description));
        for (int term : terms) lookup.append(' ').append(page.getString(term));
        LinearLayout card = page.column();
        card.setTag(lookup.toString().toLowerCase(Locale.getDefault()));
        // Clean stroke-free ColorOS 17 cards in light mode, hairline in dark mode
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(page.surface);
        shape.setCornerRadius(page.dp(22));
        if (page.dark) shape.setStroke(Math.max(1, page.dp(1)), page.border);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf((page.accent & 0x00FFFFFF) | 0x1A000000), shape, null));
        card.setPadding(page.dp(16), page.dp(15), page.dp(16), page.dp(15));
        int iconId = symbol(title);
        if (iconId != 0) {
            int tint = iconColor(title, page.accent);
            FrameLayout badge = new FrameLayout(page);
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor((tint & 0x00FFFFFF) | 0x1F000000);
            badgeBg.setCornerRadius(page.dp(11));
            badge.setBackground(badgeBg);
            ImageView icon = new ImageView(page);
            icon.setImageResource(iconId);
            icon.setImageTintList(ColorStateList.valueOf(tint));
            badge.addView(icon, new FrameLayout.LayoutParams(page.dp(20), page.dp(20), Gravity.CENTER));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(page.dp(36), page.dp(36));
            lp.bottomMargin = page.dp(10);
            card.addView(badge, lp);
        }
        TextView heading = page.label(page.getText(title), 14, page.ink);
        heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        heading.setMaxLines(2);
        card.addView(heading);
        TextView detail = page.label(page.getText(description), 11, page.secondary);
        detail.setMaxLines(2);
        detail.setPadding(0, page.dp(3), 0, 0);
        card.addView(detail);
        card.setMinimumHeight(page.dp(102));
        card.setFocusable(true);
        card.setClickable(true);
        card.setOnClickListener(v -> destination.run());
        cards.add(card);
    }

    private void filter(String query) {
        if (hero != null) hero.setVisibility(query.isEmpty() ? View.VISIBLE : View.GONE);
        for (LinearLayout card : cards) {
            card.setVisibility(query.isEmpty() || ((String) card.getTag()).contains(query)
                    ? View.VISIBLE : View.GONE);
        }
        layout();
        if (grid.getChildCount() == 0) {
            TextView empty = page.label(page.getText(R.string.empty), 15, page.secondary);
            empty.setPadding(page.dp(16), page.dp(24), page.dp(16), page.dp(24));
            grid.addView(empty);
        }
    }

    private void layout() {
        grid.removeAllViews();
        int width = page.getResources().getConfiguration().screenWidthDp;
        int columns = width >= 320 && page.getResources().getConfiguration().fontScale <= 1.3f ? 2 : 1;
        LinearLayout row = null;
        int count = 0;
        for (LinearLayout card : cards) {
            if (card.getParent() instanceof LinearLayout parent) parent.removeView(card);
            if (card.getVisibility() == View.GONE) continue;
            if (columns == 1) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.bottomMargin = page.dp(10);
                grid.addView(card, lp);
                continue;
            }
            if (count % 2 == 0) {
                row = new LinearLayout(page);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                rlp.bottomMargin = page.dp(10);
                grid.addView(row, rlp);
            }
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -1, 1f);
            if (count % 2 == 0) clp.setMarginEnd(page.dp(10));
            row.addView(card, clp);
            count++;
        }
        if (columns == 2 && row != null && count % 2 == 1) {
            row.addView(new View(page), new LinearLayout.LayoutParams(0, 1, 1f));
        }
    }
}
