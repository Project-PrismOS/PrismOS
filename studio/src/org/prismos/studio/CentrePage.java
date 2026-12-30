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
        Switch split = new Switch(host);
        split.setText("Separate Notifications & Control Centre");
        split.setMinHeight(host.dp(56));
        split.setTextColor(host.ink);
        split.setChecked(Settings.Secure.getInt(host.getContentResolver(), Centre.SPLIT_SHADE, 1) == 1);
        split.setOnClickListener(v -> {
            int val = split.isChecked() ? 1 : 0;
            boolean ok = host.write(Centre.SPLIT_SHADE, val);
            // Also sync Android 17 native Dual Shade setting
            try { Settings.Secure.putInt(host.getContentResolver(), "dual_shade", val); }
            catch (SecurityException ignored) {}
            if (!ok) split.toggle();
        });
        options.addView(split);
        hint(R.string.split_shade_note);
        choices(Centre.PANEL_STYLE, R.string.panel_style, R.array.panel_styles);
        choices(Centre.LAYOUT, R.string.panel_order, R.array.panel_orders);
        choices(Centre.GRID, R.string.qs_grid, R.array.qs_grids);
        hint(R.string.grid_note);
        choices(Centre.SLIDERS, R.string.qs_sliders, R.array.qs_slider_modes);
        choices(Centre.SLIDER_STYLE, R.string.slider_style, R.array.slider_styles);
        choices(Centre.SHAPE, R.string.tile_shape, R.array.tile_shapes);
        choices(Centre.CLOCK_CHIP, R.string.clock_chip, R.array.clock_chips);
        choices(Centre.QS_TILE_ANIM, R.string.qs_tile_anim, R.array.qs_tile_anims);
        choices(Centre.QS_HIDE_LABEL, R.string.qs_hide_label, R.array.qs_hide_labels);
        choices(Centre.VOLUME, R.string.volume_motion, R.array.volume_presets);
        choices(Centre.VOLUME_STYLE, R.string.volume_style, R.array.volume_styles);
        choices("prism_screenshot_mute", R.string.capture_sound, R.array.sound_modes);
        choices(Centre.PLAYER, R.string.media_layout, R.array.media_layouts);
        choices(Centre.ISLAND, R.string.island, R.array.island_modes);
        hint(R.string.island_note);
        choices(Centre.CLOCK, R.string.clock_extra, R.array.clock_modes);
        hint(R.string.clock_hint);
        choices(GlassPolicy.GROUP_STYLE, R.string.notification_groups, R.array.group_styles);
        hint(R.string.group_info);
        host.body.addView(host.action(R.string.reset, () -> {
            for (String key : new String[]{GlassPolicy.GROUP_STYLE, "prism_screenshot_mute", Centre.SLIDERS, Centre.GRID, Centre.SLIDER_STYLE, Centre.LAYOUT, Centre.SHAPE, Centre.CLOCK_CHIP, Centre.QS_TILE_ANIM, Centre.QS_HIDE_LABEL, Centre.VOLUME, Centre.VOLUME_STYLE, Centre.CLOCK, Centre.PLAYER, Centre.ISLAND})
                if (!host.write(key, 0)) break;
            host.write(Centre.PANEL_STYLE, 4);
            host.write(Centre.SPLIT_SHADE, 1);
            try { Settings.Secure.putInt(host.getContentResolver(), "dual_shade", 1); }
            catch (SecurityException ignored) {}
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
            int fallback = Centre.PANEL_STYLE.equals(key) ? 4 : 0;
            int index = Settings.Secure.getInt(host.getContentResolver(), key, fallback);
            if (Centre.PANEL_STYLE.equals(key)) return Centre.prismPanelStyle(index) - 1;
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
                    int stored = Centre.PANEL_STYLE.equals(key) ? (index + 1) : index;
                    if (host.write(key, stored)) update.run();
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

        private int sliderStyle;

        private void bar(Canvas c, float x, float y, float width, float progress) {
            float height = sliderStyle == 2 ? 14 : 22;
            y += (22 - height) / 2;
            block(c, x, y, width, height, height / 2, page.paper);
            float fill = width * progress;
            block(c, x, y, fill, height, height / 2, page.accent);
            if (sliderStyle == 0 || sliderStyle == 2) {
                block(c, x + fill - 9, y + 2, 3, height - 4, 2, page.surface);
            } else if (sliderStyle == 3) {
                paint.setColor(page.ink);
                paint.setTextSize(10);
                c.drawText(java.text.NumberFormat.getPercentInstance().format(progress),
                        x + width - 32, y + 15, paint);
            }
        }

        private void block(Canvas c, float x, float y, float w, float h, float r, int color) {
            paint.setColor(color);
            c.drawRoundRect(x, y, x+w, y+h, r, r, paint);
        }

        private void column(Canvas c, float x, float amount) {
            Path outline = new Path();
            outline.addRoundRect(x, 4, x + 42, 100, 21, 21, Path.Direction.CW);
            int save = c.save();
            c.clipPath(outline);
            c.drawColor(page.paper);
            paint.setColor(page.accent);
            c.drawRect(x, 100 - amount * 96, x + 42, 100, paint);
            paint.setColor(page.surface);
            c.drawCircle(x + 21, 80, 14, paint);
            paint.setColor(page.ink);
            if (x < 220) {
                c.drawCircle(x + 21, 80, 5, paint);
                for (int index = 0; index < 8; index++) {
                    c.drawLine(x + 28, 80, x + 31, 80, paint);
                    c.rotate(45, x + 21, 80);
                }
            } else {
                Path speaker = new Path();
                speaker.moveTo(x+13,77); speaker.lineTo(x+17,77); speaker.lineTo(x+22,73);
                speaker.lineTo(x+22,87); speaker.lineTo(x+17,83); speaker.lineTo(x+13,83);
                speaker.close();
                c.drawPath(speaker, paint);
                paint.setStyle(Paint.Style.STROKE);
                c.drawArc(x+18,74,x+28,86,-60,120,false,paint);
                paint.setStyle(Paint.Style.FILL);
            }
            c.restoreToCount(save);
        }

        @Override protected void onDraw(Canvas c) {
            int style = Settings.Secure.getInt(page.getContentResolver(), Centre.LAYOUT, 0);
            int panel = Settings.Secure.getInt(page.getContentResolver(), Centre.PANEL_STYLE, 4);
            style = Centre.panelOrder(panel, style);
            sliderStyle = Settings.Secure.getInt(page.getContentResolver(), Centre.SLIDER_STYLE, 0);
            int curve = Centre.cornerDp(Settings.Secure.getInt(page.getContentResolver(), Centre.SHAPE, 2));
            var config = getResources().getConfiguration();
            int sliders = Centre.sliders(Settings.Secure.getInt(page.getContentResolver(),
                    Centre.SLIDERS, 1), config.screenWidthDp - 32, config.fontScale);
            boolean vertical = Centre.verticalControls(style, config.screenWidthDp - 32,
                    config.screenHeightDp, config.fontScale);
            if (style == Centre.CONTROL_CENTRE) {
                curve = 50;
                sliders = Centre.sliders(Centre.PAIRED, config.screenWidthDp - 32, config.fontScale);
            }
            float heightDp = vertical ? 226 : sliders == Centre.ROWS ? 202 : 172;
            float scale = Math.min(getWidth() / 276f, getHeight() / heightDp);
            c.translate((getWidth() - 276f * scale) / 2, (getHeight() - heightDp * scale) / 2);
            c.scale(scale, scale);
            float y = 4;
            for (int slot : Centre.order(style)) {
                switch (slot) {
                    case Centre.LIGHT:
                        if (vertical) {
                            block(c, 0, 4, 166, 96, 22, page.paper);
                            paint.setColor(page.ink);
                            paint.setTextSize(29);
                            c.drawText(android.text.format.DateFormat.getTimeFormat(page)
                                    .format(new java.util.Date()), 14, 60, paint);
                            block(c, 14, 22, 66, 5, 2, page.secondary);
                            block(c, 14, 75, 44, 5, 2, page.accent);
                            column(c, 178, .64f);
                            column(c, 234, .36f);
                            y += 104;
                            break;
                        }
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
                                Centre.GRID, 1), config.screenWidthDp, config.fontScale) / 2;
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
                        if (style == Centre.CONTROL_CENTRE) player = 2;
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
