package org.prismos.studio;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Resolve the installed handler before displaying an external destination. */
final class Dashboard {
    private final Page page;
    private final List<LinearLayout> cards = new ArrayList<>();
    private final LinearLayout grid;
    private final View hero;

    static void populate(StudioActivity p, View hero, Runnable glass, Runnable motion,
            Runnable centre, Runnable recents, Runnable drawer) {
        Dashboard d = new Dashboard(p, hero);
        d.card(R.string.centre, R.string.centre_detail, centre,
                R.string.qs_grid, R.string.capture_sound, R.string.panel_style, R.string.slider_style, R.string.panel_order, R.string.tile_shape, R.string.volume_motion, R.string.volume_style, R.string.media_layout, R.string.island, R.string.clock_extra, R.string.network_rate, R.string.clock_hint,
                R.string.notification_groups, R.string.group_info);
        d.card(R.string.recents, R.string.recents_detail, recents, R.string.card_style,
                R.string.stack, R.string.effect_strength, R.string.recents_note, R.string.keep_hint, R.string.float_size);
        d.card(R.string.drawer, R.string.drawer_summary, drawer, R.string.drawer_columns,
                R.string.pin_hint, R.string.folder_hint, R.string.stack_hint, R.string.lock_folders, R.string.folder_motion);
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
        d.link(R.string.wallpaper, R.string.wallpaper_info, Intent.ACTION_SET_WALLPAPER);
        var home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                .resolveActivity(p.getPackageManager());
        if (home != null) d.destination(R.string.home, R.string.home_info,
                new Intent(Intent.ACTION_APPLICATION_PREFERENCES).setPackage(home.getPackageName()));
        d.card(R.string.app_controls, R.string.app_controls_info,
                () -> p.startActivity(AppControls.intent(p)), R.string.app_data, R.string.app_links,
                R.string.app_details, R.string.app_battery);
        d.card(R.string.app_volume, R.string.app_volume_summary,
                () -> p.startActivity(new Intent(p, AppVolumeActivity.class)), R.string.volume_hint);
        d.destination(R.string.backup, R.string.backup_info, new Intent("com.android.settings.BACKUP_SETTINGS")
                .setPackage("com.android.settings"));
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
        d.card(R.string.credits, R.string.thanks,
                () -> p.startActivity(new Intent(p, CreditsActivity.class)));
        d.card(R.string.glass, R.string.customize, glass, R.string.intensity, R.string.blur,
                R.string.refraction, R.string.tint, R.string.edge, R.string.quality,
                R.string.glass_settings, R.string.glass_launcher, R.string.glass_folders, R.string.glass_panel, R.string.glass_shade, R.string.glass_volume);
        d.filter("");
    }

    private Dashboard(Page p, View hero) {
        this.hero = hero;
        page = p;
        grid = p.column();
        EditText search = new EditText(p);
        search.setId(R.id.studio_search);
        search.setHint(R.string.find);
        search.setSingleLine();
        search.setImeOptions(EditorInfo.IME_ACTION_DONE);
        search.setMinHeight(p.dp(50));
        search.setTextSize(15);
        search.setTextColor(p.ink);
        search.setHintTextColor(p.secondary);
        search.setPadding(p.dp(18), p.dp(10), p.dp(18), p.dp(10));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(p.surface);
        searchBg.setCornerRadius(p.dp(999));
        searchBg.setStroke(Math.max(1, p.dp(1)), p.border);
        search.setBackground(searchBg);
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(-1, -2);
        searchLp.topMargin = p.dp(4);
        searchLp.bottomMargin = p.dp(12);
        search.setLayoutParams(searchLp);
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

    private void link(int name, int detail, String action) {
        destination(name, detail, new Intent(action));
    }

    private void destination(int name, int detail, Intent intent) {
        if (intent.resolveActivity(page.getPackageManager()) == null) return;
        card(name, detail, () -> {
            try {
                page.startActivity(intent);
            } catch (ActivityNotFoundException | SecurityException unavailable) {
                Toast.makeText(page, R.string.app_missing, Toast.LENGTH_SHORT).show();
            }
        });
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
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(page.surface);
        shape.setCornerRadius(page.dp(24));
        shape.setStroke(Math.max(1, page.dp(1)), page.border);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf((page.accent & 0xffffff) | 0x24000000), shape, null));
        int padding = page.dp(18);
        card.setPadding(padding, padding, padding, padding);
        card.setOnClickListener(v -> destination.run());
        card.setFocusable(true);
        int icon = symbol(title);
        if (icon != 0) {
            ImageView mark = new ImageView(page);
            mark.setImageResource(icon);
            mark.setImageTintList(ColorStateList.valueOf(page.accent));
            mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            mark.setPadding(page.dp(7), page.dp(7), page.dp(7), page.dp(7));
            GradientDrawable iconBg = new GradientDrawable();
            iconBg.setColor((page.accent & 0x00FFFFFF) | 0x22000000);
            iconBg.setCornerRadius(page.dp(12));
            mark.setBackground(iconBg);
            var box = new LinearLayout.LayoutParams(page.dp(38), page.dp(38));
            box.bottomMargin = page.dp(12);
            card.addView(mark, box);
        }
        card.addView(page.label(page.getText(title), 18, page.ink));
        TextView note = page.label(page.getText(description), 14, page.secondary);
        note.setPadding(0, page.dp(6), 0, 0);
        card.addView(note);
        cards.add(card);
    }

    private void filter(String query) {
        var config = page.getResources().getConfiguration();
        int columns = config.screenWidthDp >= 320 && config.fontScale <= 1.25f ? 2 : 1;
        // The hero already opens Prism Glass. Supply a result card only while searching.
        hero.setVisibility(query.isEmpty() ? View.VISIBLE : View.GONE);
        grid.removeAllViews();
        LinearLayout row = null;
        int count = 0;
        for (LinearLayout card : cards) {
            if (query.isEmpty() && card == cards.get(cards.size() - 1)) continue;
            if (!org.prismos.controls.Search.matches((String) card.getTag(), query)) continue;
            if (count % columns == 0) {
                row = new LinearLayout(page);
                row.setPadding(0, page.dp(12), 0, 0);
                grid.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
            if (card.getParent() instanceof LinearLayout old) old.removeView(card);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
            if (count++ % columns != 0) params.setMarginStart(page.dp(12));
            row.addView(card, params);
        }
        if (count == 0) grid.addView(page.label(page.getText(R.string.empty), 16, page.secondary));
    }
}
