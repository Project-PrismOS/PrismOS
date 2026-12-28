package org.prismos.studio;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.provider.Settings;
import android.view.View;
import android.view.animation.LinearInterpolator;
import org.prismos.controls.Motion;

final class MotionPreview extends View {
    private final Page host;
    private final String[] keys;
    private final int[] defaults;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator animator;
    private float progress;

    MotionPreview(Page host, String[] keys, int[] defaults) {
        super(host);
        this.host = host;
        this.keys = keys;
        this.defaults = defaults;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void play() { runDemo(false); }
    void fallback() { runDemo(true); }

    private void runDemo(boolean fallback) {
        if (animator != null) animator.cancel();
        int[] v = defaults.clone();
        if (Settings.Secure.getInt(host.getContentResolver(), keys[0], 0) == 1) {
            for (int i = 1; i < v.length; i++)
                v[i] = Settings.Secure.getInt(host.getContentResolver(), keys[i], defaults[i]);
        }
        int open = Math.max(300, Math.min(750, v[1]));
        int close = fallback ? Motion.closeTime(v[4]) : 950;
        int start = open + 200;
        int length = start + close;
        animator = ValueAnimator.ofFloat(0, length);
        animator.setDuration(length);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> {
            float ms = (float) a.getAnimatedValue();
            if (ms >= length) progress = 0;
            else if (ms <= start) progress = Motion.ease(v[5], ms / open);
            else if (fallback) progress = 1 - Motion.ease(1, (ms - start) / close);
            else {
                // Damped unit displacement for a representative icon return.
                double t = (ms - start) * .016 * Math.sqrt(Math.max(60, Math.min(180, v[2])) / 100.);
                double z = .74 * Math.max(70, Math.min(130, v[3])) / 100.;
                double w = Math.sqrt(1 - z*z);
                progress = (float) (Math.exp(-z*t) * (Math.cos(w*t) + z/w * Math.sin(w*t)));
            }
            invalidate();
        });
        animator.start();
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas c) {
        float unit = Math.min(getWidth() / 180f, getHeight() / 156f);
        c.translate(getWidth() * .5f, getHeight() * .5f);
        c.scale(unit, unit);
        paint.setColor(host.paper);
        c.drawRoundRect(-48, -74, 48, 74, 16, 16, paint);
        float p = Math.max(-.10f, Math.min(1, progress));
        c.translate(-25 * (1 - p), 49 * (1 - p));
        float w = 11 + p * 35, h = 11 + p * 61, r = 8 + p * 7;
        paint.setColor(host.accent);
        c.drawRoundRect(-w, -h, w, h, r, r, paint);
        paint.setColor(host.surface);
        c.drawCircle(0, -p * 26, 4 + p * 9, paint);
        if (p > 0) c.drawRoundRect(-28*p, 9*p, 28*p, 15*p, 3, 3, paint);
    }
}
