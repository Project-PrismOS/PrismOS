package org.prismos.glass;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.PowerManager;
import android.view.View;

/** Paints only the two sides of an existing window for one notification pulse. */
public final class EdgeLight extends Drawable implements View.OnAttachStateChangeListener {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ValueAnimator animation = ValueAnimator.ofFloat(0f, 1f);
    private final View host;
    private final float width;
    private float progress;

    public static EdgeLight start(View host, int style) {
        if (host == null || style < 1 || style > 3 || !host.isAttachedToWindow()
                || host.getWidth() == 0 || host.getHeight() == 0
                || !ValueAnimator.areAnimatorsEnabled()) return null;
        PowerManager power = host.getContext().getSystemService(PowerManager.class);
        if (power == null || power.isPowerSaveMode()) return null;
        int color = style == 1 ? host.getContext().getColor(android.R.color.system_accent1_200)
                : style == 2 ? 0xff58f0ca : 0xffbb9cff;
        EdgeLight light = new EdgeLight(host, color);
        host.addOnAttachStateChangeListener(light);
        host.getOverlay().add(light);
        light.animation.start();
        return light;
    }

    private EdgeLight(View host, int color) {
        this.host = host;
        width = 14f * host.getResources().getDisplayMetrics().density;
        setBounds(0, 0, host.getWidth(), host.getHeight());
        paint.setShader(new LinearGradient(0, 0, width, 0,
                new int[] {color, (color & 0xffffff) | 0x55000000, color & 0xffffff},
                new float[] {0, 0.22f, 1}, Shader.TileMode.CLAMP));
        animation.setDuration(1650);
        animation.setInterpolator(null);
        animation.addUpdateListener(a -> {
            progress = a.getAnimatedFraction();
            setAlpha((int) (215 * Math.sin(Math.PI * Math.pow(progress, 0.65))));
        });
        animation.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                host.removeOnAttachStateChangeListener(EdgeLight.this);
                host.getOverlay().remove(EdgeLight.this);
            }
        });
    }

    @Override public void draw(Canvas canvas) {
        float mid = getBounds().height() / 2f;
        float extent = mid * (0.12f + 0.88f * (1 - (1 - progress) * (1 - progress)));
        int save = canvas.save();
        canvas.drawRoundRect(0, mid - extent, width, mid + extent, width / 2, width / 2, paint);
        canvas.translate(getBounds().width(), 0);
        canvas.scale(-1, 1);
        canvas.drawRoundRect(0, mid - extent, width, mid + extent, width / 2, width / 2, paint);
        canvas.restoreToCount(save);
    }

    public void stop() { animation.cancel(); }
    @Override public void onViewDetachedFromWindow(View v) { stop(); }
    @Override public void onViewAttachedToWindow(View v) {}
    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
