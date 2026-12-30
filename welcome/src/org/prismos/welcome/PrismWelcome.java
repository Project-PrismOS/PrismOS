package org.prismos.welcome;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextPaint;
import android.view.*;
import android.widget.*;

/**
 * Two-page ColorOS 17-inspired welcome experience for both Vanilla and GApps builds:
 * Page 1: Animated radial dot starburst constellation + "Hello" + white pill arrow.
 * Page 2: Soft pastel rainbow glow + left-aligned "PrismOS 17" + gradient "A whole new\nexperience".
 */
public final class PrismWelcome extends FrameLayout {
    private final Sky sky;
    private final TextView title, subtitle;
    private final Button advance;
    private final Runnable proceed;
    private final String start;
    private boolean intro;

    public PrismWelcome(Activity host, boolean restored, String start, String accessibility,
            Runnable access, String emergency, Runnable dial, Runnable proceed) {
        super(host);
        this.start = start;
        this.proceed = proceed;
        sky = new Sky(host);
        addView(sky, new LayoutParams(-1, -1));

        ScrollView scroll = new ScrollView(host);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        addView(scroll, new LayoutParams(-1, -1));
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(28), dp(24), dp(28), dp(16));
        scroll.addView(body, new ScrollView.LayoutParams(-1, -2));

        body.addView(new Space(host), new LinearLayout.LayoutParams(1, dp(36), 1.0f));

        title = new TextView(host);
        title.setTextColor(0xFF141518);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setLetterSpacing(-0.025f);
        title.setAccessibilityHeading(true);
        title.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        title.setMaxLines(2);
        body.addView(title, new LayoutParams(-1, -2));

        subtitle = new TextView(host) {
            @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
                if (w <= 0) return;
                TextPaint paint = getPaint();
                paint.setShader(new LinearGradient(0, 0, w * 0.85f, h * 0.3f,
                        new int[]{0xFF69B7FF, 0xFFAE8CF5, 0xFFF299BA},
                        null, Shader.TileMode.CLAMP));
            }
        };
        subtitle.setText("A whole new\nexperience");
        subtitle.setTextSize(34);
        subtitle.setLineSpacing(0f, 1.08f);
        subtitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        subtitle.setLetterSpacing(-0.02f);
        subtitle.setTextColor(0xFF69B7FF);
        LayoutParams subLp = new LayoutParams(-1, -2);
        subLp.topMargin = dp(6);
        body.addView(subtitle, subLp);

        body.addView(new Space(host), new LinearLayout.LayoutParams(1, dp(72), 1.35f));

        advance = button("→", this::next);
        advance.setTextSize(28);
        advance.setTextColor(0xFF18191C);
        advance.setTextDirection(TEXT_DIRECTION_LTR);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(0xF8FFFFFF);
        pill.setCornerRadius(dp(40));
        advance.setBackground(new RippleDrawable(ColorStateList.valueOf(0x1E000000), pill, null));
        advance.setElevation(dp(4));
        body.addView(advance, new LinearLayout.LayoutParams(dp(118), dp(58)));

        body.addView(new Space(host), new LinearLayout.LayoutParams(1, dp(22)));
        body.addView(button(accessibility, access));
        if (dial != null) body.addView(button(emergency, dial));
        show(restored, false);
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private Button button(String text, Runnable action) {
        Button b = new Button(getContext(), null, android.R.attr.borderlessButtonStyle);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTextColor(0xFF5F6368);
        b.setMinHeight(dp(44));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void next() {
        if (intro) proceed.run();
        else show(true, true);
    }

    public boolean isIntro() { return intro; }
    public void back() { if (intro) show(false, true); }

    private void show(boolean second, boolean animate) {
        intro = second;
        if (second) {
            title.setText("PrismOS 17");
            title.setTextColor(0xFF636569);
            title.setTextSize(34);
            title.setGravity(Gravity.START);
            subtitle.setGravity(Gravity.START);
            subtitle.setVisibility(VISIBLE);
        } else {
            title.setText("Hello");
            title.setTextColor(0xFF111215);
            title.setTextSize(42);
            title.setGravity(Gravity.CENTER);
            subtitle.setVisibility(GONE);
        }
        advance.setContentDescription(second ? start : getContext().getString(android.R.string.ok));
        advance.setText(arrowPointsLeft() ? "←" : "→");
        sky.intro = second;
        sky.invalidate();
        for (View v : new View[]{title, subtitle}) {
            v.animate().cancel();
            boolean play = animate && ValueAnimator.areAnimatorsEnabled();
            v.setTranslationY(play ? dp(20) : 0);
            v.setAlpha(play ? 0 : 1);
            if (play) {
                v.animate().translationY(0).alpha(1).setDuration(480)
                        .setStartDelay(v == subtitle ? 110 : 0)
                        .setInterpolator(new android.view.animation.PathInterpolator(.2f, 0, .1f, 1))
                        .start();
            }
        }
    }

    private boolean arrowPointsLeft() {
        return getResources().getConfiguration().getLayoutDirection() == LAYOUT_DIRECTION_RTL;
    }

    /** Pastel mist glow + animated radial starburst constellation matching ColorOS 17. */
    private static final class Sky extends View {
        // Angle (deg), normalized radius, dot radius dp, has radial line to center
        private static final float[][] RAYS = {
            {-136f, 0.36f, 1.8f, 1f},
            {-165f, 0.37f, 4.2f, 1f},
            { 160f, 0.31f, 2.6f, 1f},
            { 138f, 0.38f, 5.2f, 1f},
            {  92f, 0.33f, 3.0f, 1f},
            {  36f, 0.44f, 6.2f, 1f},
            {  14f, 0.27f, 2.1f, 1f},
            { -18f, 0.38f, 5.4f, 1f},
            { -54f, 0.34f, 4.5f, 1f},
            { -64f, 0.41f, 2.8f, 1f},
            // Free-floating accent dots
            {-152f, 0.27f, 2.3f, 0f},
            { 106f, 0.14f, 3.4f, 0f},
            {  84f, 0.23f, 1.6f, 0f},
            {  38f, 0.32f, 1.2f, 0f},
            { -36f, 0.24f, 1.4f, 0f},
        };
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ValueAnimator clock = ValueAnimator.ofFloat(0f, (float) (2 * Math.PI));
        private Shader baseBg, haloWarm, haloCool;
        private float phase;
        private boolean intro;

        Sky(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            clock.setDuration(14000);
            clock.setRepeatCount(ValueAnimator.INFINITE);
            clock.setInterpolator(null);
            clock.addUpdateListener(a -> {
                phase = (float) a.getAnimatedValue();
                invalidate();
            });
        }

        @Override public void onVisibilityAggregated(boolean visible) {
            super.onVisibilityAggregated(visible);
            if (!visible || !ValueAnimator.areAnimatorsEnabled()) clock.cancel();
            else if (!clock.isStarted()) clock.start();
        }

        @Override protected void onDetachedFromWindow() {
            clock.cancel();
            super.onDetachedFromWindow();
        }

        @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
            if (w <= 0 || h <= 0) return;
            baseBg = new LinearGradient(0, 0, 0, h,
                    new int[]{0xFFEFF4FA, 0xFFF7F7F9, 0xFFFFFFFF},
                    new float[]{0f, 0.42f, 1f}, Shader.TileMode.CLAMP);
            haloWarm = new RadialGradient(w * 0.56f, h * 0.20f, w * 0.72f,
                    new int[]{0x44FFD4B8, 0x22E8D5FF, 0x00FFFFFF},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP);
            haloCool = new RadialGradient(w * 0.36f, h * 0.14f, w * 0.65f,
                    new int[]{0x44BFE5FF, 0x00FFFFFF},
                    null, Shader.TileMode.CLAMP);
        }

        @Override protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            paint.setAlpha(255);
            paint.setShader(baseBg);
            c.drawPaint(paint);
            paint.setShader(haloWarm);
            c.drawPaint(paint);
            paint.setShader(haloCool);
            c.drawPaint(paint);
            paint.setShader(null);

            if (intro) return; // Page 2 keeps clean pastel rainbow mist

            float dp = getResources().getDisplayMetrics().density;
            float cx = w * 0.5f;
            float cy = h * 0.33f;
            float scale = Math.min(w, h);
            paint.setColor(0xFF0A0A0C);
            paint.setStrokeWidth(Math.max(1f, 0.85f * dp));

            // Center anchor dot
            paint.setAlpha(235);
            c.drawCircle(cx, cy, 2.3f * dp, paint);

            for (int i = 0; i < RAYS.length; i++) {
                float[] ray = RAYS[i];
                double rad = Math.toRadians(ray[0]) + 0.08 * Math.sin(phase + i * 0.7);
                float dist = scale * ray[1] * (1f + 0.045f * (float) Math.cos(phase + i * 0.9));
                float dx = (float) Math.cos(rad);
                float dy = (float) Math.sin(rad);
                float px = cx + dx * dist;
                float py = cy + dy * dist;
                float dotR = ray[2] * dp;
                if (ray[3] > 0.5f) {
                    paint.setAlpha(185);
                    float gap = Math.max(dotR + 3f * dp, 7f * dp);
                    if (dist > gap + 6f * dp) {
                        c.drawLine(cx + dx * 5f * dp, cy + dy * 5f * dp,
                                px - dx * gap, py - dy * gap, paint);
                    }
                }
                paint.setAlpha(245);
                c.drawCircle(px, py, dotR, paint);
            }
        }
    }
}
