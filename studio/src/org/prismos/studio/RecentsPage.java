package org.prismos.studio;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import org.prismos.controls.Recents;
import org.prismos.controls.Home;

final class RecentsPage extends View {
    private final StudioActivity host;
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int style;
    private float strength;
    private LinearLayout adjustment;

    RecentsPage(StudioActivity host, Runnable reload) {
        super(host);
        this.host = host;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout sample = host.group();
        sample.addView(this, new LinearLayout.LayoutParams(-1, host.dp(192)));
        sample.addView(host.label(host.getText(R.string.recents_note), 14, host.secondary));
        sample.addView(host.label(host.getText(R.string.keep_hint), 14, host.secondary));
        host.choices(Recents.STYLE, R.string.card_style, R.array.recents_styles, reload, this::readStyle);
        adjustment = host.group();
        host.slider(adjustment, R.string.effect_strength, Recents.STRENGTH,
                100, 40, 100, R.string.percent, percent -> {
                    strength = Recents.strength(percent);
                    invalidate();
                });
        readStyle();
        var sizes = host.choices(Home.FLOAT, R.string.float_size, R.array.float_sizes, reload, () -> {});
        sizes.addView(host.label(host.getText(R.string.float_hint), 14, host.secondary));
        host.body.addView(host.action(R.string.reset, () -> {
            if (host.write(Recents.STYLE, Recents.STOCK) && host.write(Recents.STRENGTH, 100)
                    && host.write(Home.FLOAT, 0)) reload.run();
        }));
    }

    private void readStyle() {
        strength = Recents.strength(Settings.Secure.getInt(host.getContentResolver(), Recents.STRENGTH, 100));
        style = Recents.style(Settings.Secure.getInt(host.getContentResolver(), Recents.STYLE, 0));
        adjustment.setVisibility(style == Recents.STOCK ? GONE : VISIBLE);
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float factor = Math.min(getWidth() / 256f, getHeight() / 192f);
        c.translate(getWidth() / 2f, getHeight() / 2f);
        c.scale(factor, factor);
        int direction = getLayoutDirection() == LAYOUT_DIRECTION_RTL ? 1 : -1;
        for (int page = -2; page <= 1; page++) {
            c.save();
            float scale = 1 - strength * Recents.shrink(style, page);
            c.translate(direction * (page + strength * Recents.shift(style, page)) * 130,
                    160 * strength * Recents.drop(style, page));
            c.scale(scale, scale);
            ink.setColor(host.surface);
            c.drawRoundRect(-60, -82, 60, 82, 18, 18, ink);
            ink.setColor(page == 0 ? host.accent : host.paper);
            c.drawRoundRect(-58, -80, 58, 80, 16, 16, ink);
            ink.setColor(page == 0 ? host.surface : host.secondary);
            c.drawCircle(-35, -56, 9, ink);
            c.drawRoundRect(-17, -59, 28, -53, 3, 3, ink);
            c.drawRoundRect(-44, -34, 44, 13, 6, 6, ink);
            c.drawRoundRect(-44, 25, 21, 30, 2, 2, ink);
            c.restore();
        }
    }
}
