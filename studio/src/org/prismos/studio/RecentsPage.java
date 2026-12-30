package org.prismos.studio;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.graphics.Paint;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import org.prismos.controls.Recents;
import org.prismos.controls.Home;

final class RecentsPage extends View {
    private final StudioActivity host;
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Recents.Stack stack = new Recents.Stack();
    private int style;
    private float strength;
    private int size;
    private float pageOffset, downX, downY, start;
    private boolean sliding;
    private ValueAnimator snap;
    private int slop;
    private LinearLayout adjustment;

    RecentsPage(StudioActivity host, Runnable reload) {
        super(host);
        this.host = host;
        slop = ViewConfiguration.get(host).getScaledTouchSlop();
        setContentDescription(host.getText(R.string.recents_preview));
        setFocusable(true);
        setOnClickListener(v -> settle(pageOffset >= .5f ? -1 : Math.round(pageOffset) + 1));
        LinearLayout sample = host.group();
        sample.addView(this, new LinearLayout.LayoutParams(-1, host.dp(192)));
        sample.addView(host.label(host.getText(R.string.recents_swipe), 14, host.secondary));
        sample.addView(host.label(host.getText(R.string.recents_note), 14, host.secondary));
        sample.addView(host.label(host.getText(R.string.keep_hint), 14, host.secondary));
        host.choices(Recents.STYLE, R.string.card_style, R.array.recents_styles, reload, this::readStyle);
        adjustment = host.group();
        host.slider(adjustment, R.string.effect_strength, Recents.STRENGTH,
                100, 40, 100, R.string.percent, percent -> {
                    strength = Recents.strength(percent);
                    invalidate();
                });
        host.slider(adjustment, R.string.recents_scale, Recents.SIZE, 100, 85, 100,
                R.string.percent, percent -> {
                    size = percent;
                    invalidate();
                });
        readStyle();
        host.choices(Recents.SCREENSHOT, R.string.recents_screenshot, R.array.recents_screenshot_modes, reload, () -> {});
        host.choices(Recents.CLEAR_ALL, R.string.recents_clear_all, R.array.recents_clear_all_modes, reload, () -> {});
        host.choices(Recents.MEMINFO, R.string.recents_meminfo, R.array.recents_meminfo_modes, reload, () -> {});
        var sizes = host.choices(Home.FLOAT, R.string.float_size, R.array.float_sizes, reload, () -> {});
        sizes.addView(host.label(host.getText(R.string.float_hint), 14, host.secondary));
        host.body.addView(host.action(R.string.reset, () -> {
            if (host.write(Recents.STYLE, Recents.STOCK) && host.write(Recents.STRENGTH, 100)
                    && host.write(Recents.SIZE, 100) && host.write(Home.FLOAT, 0)) reload.run();
        }));
    }

    private void readStyle() {
        strength = Recents.strength(Settings.Secure.getInt(host.getContentResolver(), Recents.STRENGTH, 100));
        size = Settings.Secure.getInt(host.getContentResolver(), Recents.SIZE, 100);
        style = Recents.style(Settings.Secure.getInt(host.getContentResolver(), Recents.STYLE, Recents.STACK));
        adjustment.setVisibility(style == Recents.STOCK ? GONE : VISIBLE);
        invalidate();
    }

    private float factor() {
        return Math.min(getWidth() / 256f, getHeight() / 192f);
    }

    private int direction() { return getLayoutDirection() == LAYOUT_DIRECTION_RTL ? -1 : 1; }

    private void settle(int index) {
        if (snap != null) snap.cancel();
        if (!ValueAnimator.areAnimatorsEnabled()) {
            pageOffset = index;
            invalidate();
            return;
        }
        snap = ValueAnimator.ofFloat(pageOffset, index);
        snap.setDuration(220);
        snap.setInterpolator(new android.view.animation.DecelerateInterpolator());
        snap.addUpdateListener(frame -> {
            pageOffset = (float) frame.getAnimatedValue();
            invalidate();
        });
        snap.start();
    }

    @Override protected void onDetachedFromWindow() {
        if (snap != null) snap.cancel();
        super.onDetachedFromWindow();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        float dx = event.getX() - downX, dy = event.getY() - downY;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
                if (snap != null) snap.cancel();
                downX = event.getX();
                downY = event.getY();
                start = pageOffset;
                sliding = false;
            }
            case MotionEvent.ACTION_MOVE -> {
                if (!sliding && Math.abs(dx) > Math.max(slop, Math.abs(dy))) {
                    sliding = true;
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                if (sliding) {
                    float offset = start - direction() * dx / Math.max(1f, 130 * factor());
                    pageOffset = Math.max(-1f, Math.min(1f, offset));
                    invalidate();
                }
            }
            case MotionEvent.ACTION_UP -> {
                if (!sliding && Math.hypot(dx, dy) <= slop) performClick();
                else settle(Math.round(pageOffset));
            }
            case MotionEvent.ACTION_CANCEL -> settle(Math.round(pageOffset));
        }
        return true;
    }

    @Override protected void onDraw(Canvas c) {
        float factor = factor();
        c.translate(getWidth() / 2f, getHeight() / 2f);
        c.scale(factor, factor);
        int front = Math.round(pageOffset);
        // Scale the preview to phone pixels before applying the logarithmic compression.
        float pixels = Math.max(1f, host.getWindow().getDecorView().getWidth() / 160f);
        float overlap = style == Recents.STACK ? strength : 0f;
        for (int layer = -3; layer <= 3; layer++) {
            int index = layer < front ? layer : layer == 3 ? front : 3 - (layer - front);
            float page = index - pageOffset;
            c.save();
            float dist = page * 130 * pixels;
            stack.applyIOSStyle(dist, 120 * pixels, dist, 130 * pixels, overlap, size);
            c.translate(direction() * (dist + stack.translation) / pixels, 0f);
            c.scale(stack.scale, stack.scale);
            ink.setColor(host.surface);
            c.drawRoundRect(-60, -82, 60, 82, 18, 18, ink);
            ink.setColor(index == front ? host.accent : host.paper);
            c.drawRoundRect(-58, -80, 58, 80, 16, 16, ink);
            ink.setColor(index == front ? host.surface : host.secondary);
            c.drawCircle(-35, -56, 9, ink);
            c.drawRoundRect(-17, -59, 28, -53, 3, 3, ink);
            switch (Math.floorMod(index, 3)) {
                case 0 -> c.drawRoundRect(-44, -34, 44, 13, 6, 6, ink);
                case 1 -> {
                    for (int y = -34; y <= 6; y += 19) {
                        c.drawCircle(-38, y + 5, 5, ink);
                        c.drawRoundRect(-25, y + 2, 40, y + 8, 3, 3, ink);
                    }
                }
                case 2 -> {
                    for (int x = -44; x < 44; x += 31) {
                        c.drawRoundRect(x, -34, x + 26, 13, 5, 5, ink);
                    }
                }
            }
            c.drawRoundRect(-44, 25, 21, 30, 2, 2, ink);
            if (stack.tint > 0f) {
                ink.setColor(android.graphics.Color.BLACK);
                ink.setAlpha(Math.round(255 * stack.tint));
                c.drawRoundRect(-60, -82, 60, 82, 18, 18, ink);
            }
            c.restore();
        }
    }
}
