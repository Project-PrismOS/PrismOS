package org.prismos.studio;

import android.app.AlertDialog;
import android.graphics.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import org.prismos.controls.Centre;
import org.prismos.glass.GlassPolicy;

final class CentrePage {
    private final StudioActivity host;
    private final PanelPreview preview;
    private final LinearLayout options;

    CentrePage(StudioActivity host, Runnable reload) {
        this.host = host;

        preview = new PanelPreview(host);
        LinearLayout sample = host.group();
        sample.addView(preview, new LinearLayout.LayoutParams(-1, host.dp(170)));
        sample.addView(host.label(host.getText(R.string.centre_note), 14, host.secondary));
        options = host.group();
        choices(Centre.LAYOUT, R.string.panel_order, R.array.panel_orders);
        choices(Centre.GRID, R.string.qs_grid, R.array.qs_grids);
        hint(R.string.grid_note);
        choices(Centre.SLIDERS, R.string.qs_sliders, R.array.qs_slider_modes);
        choices(Centre.SHAPE, R.string.tile_shape, R.array.tile_shapes);
        choices(Centre.VOLUME, R.string.volume_motion, R.array.volume_presets);
        choices("prism_screenshot_mute", R.string.capture_sound, R.array.sound_modes);
        choices(Centre.PLAYER, R.string.media_layout, R.array.media_layouts);
        choices(Centre.ISLAND, R.string.island, R.array.island_modes);
        hint(R.string.island_note);
        choices(Centre.CLOCK, R.string.clock_extra, R.array.clock_modes);
        hint(R.string.clock_hint);
        choices(GlassPolicy.GROUP_STYLE, R.string.notification_groups, R.array.group_styles);
        hint(R.string.group_info);
        host.body.addView(host.action(R.string.reset, () -> {
            for (String key : new String[]{GlassPolicy.GROUP_STYLE, "prism_screenshot_mute", Centre.SLIDERS, Centre.GRID, Centre.LAYOUT, Centre.SHAPE, Centre.VOLUME, Centre.CLOCK, Centre.PLAYER, Centre.ISLAND})
                if (!host.write(key, 0)) break;
            reload.run();
        }));
    }

    private void hint(int resource) {
        TextView hint = host.label(host.getText(resource), 14, host.secondary);
        hint.setPadding(0, 0, 0, host.dp(12));
        options.addView(hint);
    }

    private void choices(String key, int title, int array) {
        String[] names = host.getResources().getStringArray(array);
        LinearLayout row = host.column();
        row.setPadding(0, host.dp(12), 0, host.dp(12));
        row.setMinimumHeight(host.dp(64));
        row.setFocusable(true);
        row.setBackgroundResource(android.R.drawable.list_selector_background);
        TextView label = host.label(host.getText(title), 17, host.ink);
        TextView value = host.label("", 15, host.accent);
        value.setPadding(0, host.dp(3), 0, 0);
        row.addView(label);
        row.addView(value);
        java.util.function.IntSupplier selection = () -> {
            int index = Settings.Secure.getInt(host.getContentResolver(), key, 0);
            return index >= 0 && index < names.length ? index : 0;
        };
        Runnable update = () -> {
            String name = names[selection.getAsInt()];
            value.setText(name);
            row.setContentDescription(host.getText(title) + ", " + name);
            preview.invalidate();
        };
        update.run();
        row.setOnClickListener(view -> new AlertDialog.Builder(host)
                .setTitle(title)
                .setSingleChoiceItems(names, selection.getAsInt(), (dialog, index) -> {
                    if (host.write(key, index)) update.run();
                    dialog.dismiss();
                }).setNegativeButton(android.R.string.cancel, null).show());
        options.addView(row);
    }

    private static final class PanelPreview extends View {
        private final Page page;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        PanelPreview(Page page) {
            super(page);
            this.page = page;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        private void bar(Canvas c, float x, float y, float width, float progress) {
            block(c, x, y, width, 22, 11, page.paper);
            float fill = width * progress;
            block(c, x, y, fill, 22, 11, page.accent);
            block(c, x + fill - 14, y + 5, 3, 12, 2, page.surface);
        }

        private void block(Canvas c, float x, float y, float w, float h, float r, int color) {
            paint.setColor(color);
            c.drawRoundRect(x, y, x+w, y+h, r, r, paint);
        }

        @Override protected void onDraw(Canvas c) {
            int style = Settings.Secure.getInt(page.getContentResolver(), Centre.LAYOUT, 0);
            int curve = Centre.cornerDp(Settings.Secure.getInt(page.getContentResolver(), Centre.SHAPE, 0));
            var config = getResources().getConfiguration();
            int sliders = Centre.sliders(Settings.Secure.getInt(page.getContentResolver(),
                    Centre.SLIDERS, 0), config.screenWidthDp - 32, config.fontScale);
            float heightDp = sliders == Centre.ROWS ? 202 : 172;
            float scale = Math.min(getWidth() / 276f, getHeight() / heightDp);
            c.translate((getWidth() - 276f * scale) / 2, (getHeight() - heightDp * scale) / 2);
            c.scale(scale, scale);
            float y = 4;
            for (int slot : Centre.order(style)) {
                switch (slot) {
                    case Centre.LIGHT:
                        if (sliders == Centre.PAIRED) {
                            bar(c, 0, y, 134, .62f);
                            bar(c, 142, y, 134, .38f);
                        } else {
                            bar(c, 0, y, 276, .62f);
                            if (sliders == Centre.ROWS) {
                                y += 30;
                                bar(c, 0, y, 276, .38f);
                            }
                        }
                        y += 30;
                        break;
                    case Centre.TILES:
                        int across = Centre.columns(4, Settings.Secure.getInt(page.getContentResolver(),
                                Centre.GRID, 0), config.screenWidthDp, config.fontScale) / 2;
                        float pitch = 284f / across;
                        for (int i = 0; i < across * 2; i++) {
                            float x = i % across * pitch, top = y + i / across * 36;
                            float r = curve == 0 ? (i == 0 ? 9 : 15) : Math.min(15, curve * .5f);
                            block(c, x, top, pitch - 8, 30, r, i == 0 ? page.accent : page.paper);
                            int ink = i == 0 ? page.surface : page.secondary;
                            block(c, x+10, top+9, 12, 12, 6, ink);
                            block(c, x+31, top+13, Math.min(pitch - 48, 42+i*5), 4, 2, ink);
                        }
                        y += 74;
                        break;
                    case Centre.MEDIA:
                        int player = Settings.Secure.getInt(page.getContentResolver(), Centre.PLAYER, 0);
                        if (player == 1 || player == 2) {
                            int height = player == 2 ? 30 : 40;
                            block(c, 0, y, 276, height, 15, page.paper);
                            block(c, 8, y+5, height-10, height-10, 8, page.accent);
                            block(c, height+8, y+height/2f-3, 90, 6, 3, page.ink);
                            for (int x : new int[]{240, 247})
                                block(c, x, y+height/2f-6, 3, 12, 1, page.accent);
                            y += height+8;
                            break;
                        }
                        block(c, 0, y, 276, 52, 16, page.paper);
                        block(c, 9, y+8, 36, 36, 9, page.accent);
                        block(c, 56, y+15, 84, 6, 3, page.ink);
                        block(c, 56, y+30, 55, 4, 2, page.secondary);
                        block(c, 231, y+12, 28, 28, 14, page.accent);
                        for (int x : new int[]{240, 247}) block(c, x, y+20, 3, 12, 1, page.surface);
                        y += 60;
                        break;
                }
            }
        }
    }
}
