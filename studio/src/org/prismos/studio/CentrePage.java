package org.prismos.studio;

import android.graphics.*;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import org.prismos.controls.Centre;

final class CentrePage {
    private final StudioActivity host;
    private final PanelPreview preview;
    private final Runnable reload;

    CentrePage(StudioActivity host, Runnable reload) {
        this.host = host;
        this.reload = reload;
        preview = new PanelPreview(host);
        LinearLayout sample = host.group();
        sample.addView(preview, new LinearLayout.LayoutParams(-1, host.dp(170)));
        sample.addView(host.label(host.getText(R.string.centre_note), 14, host.secondary));
        choices(Centre.LAYOUT, R.string.panel_order, R.array.panel_orders);
        host.choices(Centre.GRID, R.string.qs_grid, R.array.qs_grids, reload, preview::invalidate)
                .addView(host.label(host.getText(R.string.grid_note), 14, host.secondary));
        choices(Centre.SHAPE, R.string.tile_shape, R.array.tile_shapes);
        choices(Centre.VOLUME, R.string.volume_motion, R.array.volume_presets);
        choices("prism_screenshot_mute", R.string.capture_sound, R.array.sound_modes);
        choices(Centre.PLAYER, R.string.media_layout, R.array.media_layouts);
        choices(Centre.ISLAND, R.string.island, R.array.island_modes);
        host.group().addView(host.label(host.getText(R.string.island_note), 14, host.secondary));
        choices(Centre.CLOCK, R.string.clock_extra, R.array.clock_modes);
        host.group().addView(host.label(host.getText(R.string.clock_hint), 14, host.secondary));
        host.body.addView(host.action(R.string.reset, () -> {
            for (String key : new String[]{"prism_screenshot_mute", Centre.GRID, Centre.LAYOUT, Centre.SHAPE, Centre.VOLUME, Centre.CLOCK, Centre.PLAYER, Centre.ISLAND})
                if (!host.write(key, 0)) break;
            reload.run();
        }));
    }

    private void choices(String key, int title, int array) {
        host.choices(key, title, array, reload, preview::invalidate);
    }

    private static final class PanelPreview extends View {
        private final Page page;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        PanelPreview(Page page) {
            super(page);
            this.page = page;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        private void block(Canvas c, float x, float y, float w, float h, float r, int color) {
            paint.setColor(color);
            c.drawRoundRect(x, y, x+w, y+h, r, r, paint);
        }

        @Override protected void onDraw(Canvas c) {
            int style = Settings.Secure.getInt(page.getContentResolver(), Centre.LAYOUT, 0);
            int curve = Centre.cornerDp(Settings.Secure.getInt(page.getContentResolver(), Centre.SHAPE, 0));
            float scale = Math.min(getWidth() / 276f, getHeight() / 180f);
            c.translate((getWidth() - 276f * scale) / 2, (getHeight() - 180f * scale) / 2);
            c.scale(scale, scale);
            float y = 4;
            for (int slot : Centre.order(style)) {
                switch (slot) {
                    case Centre.LIGHT:
                        block(c, 0, y, 276, 22, 11, page.paper);
                        block(c, 0, y, 160, 22, 11, page.accent);
                        block(c, 142, y+4, 3, 14, 2, page.surface);
                        y += 30;
                        break;
                    case Centre.TILES:
                        var config = getResources().getConfiguration();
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
