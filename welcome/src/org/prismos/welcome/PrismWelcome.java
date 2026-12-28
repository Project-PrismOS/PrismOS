package org.prismos.welcome;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.text.TextPaint;
import android.view.*;
import android.widget.*;
import java.util.Random;

/** Two pages in the existing wizard activity. The host owns all provisioning decisions. */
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
        body.setPadding(dp(18), dp(16), dp(18), dp(12));
        scroll.addView(body, new ScrollView.LayoutParams(-1, -2));
        body.addView(new Space(host), new LinearLayout.LayoutParams(1, dp(40), 1f));
        title = new TextView(host);
        title.setTextColor(0xff141620);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setLetterSpacing(-.045f);
        title.setAccessibilityHeading(true);
        title.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        title.setMaxLines(2);
        body.addView(title, new LinearLayout.LayoutParams(-1, -2));
        subtitle = new TextView(host) {
            @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
                if (w <= 0) return;
                TextPaint paint = getPaint();
                paint.setShader(new LinearGradient(0, 0, w, 0,
                        new int[]{0xff1757a7, 0xff6936ab, 0xffa22659}, null, Shader.TileMode.CLAMP));
            }
        };
        subtitle.setText("A whole new experience");
        subtitle.setTextSize(22);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        subtitle.setTextColor(Color.BLACK);
        body.addView(subtitle, new LinearLayout.LayoutParams(-1, -2));
        body.addView(new Space(host), new LinearLayout.LayoutParams(1, dp(68), 1.3f));
        advance = button("→", this::next);
        advance.setTextSize(30);
        advance.setTextDirection(TEXT_DIRECTION_LTR);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(Color.WHITE);
        pill.setCornerRadius(dp(40));
        advance.setBackground(new RippleDrawable(ColorStateList.valueOf(0x23000000), pill, null));
        advance.setElevation(dp(3));
        body.addView(advance, new LinearLayout.LayoutParams(dp(120), dp(60)));
        body.addView(new Space(host), new LinearLayout.LayoutParams(1, dp(20)));
        body.addView(button(accessibility, access));
        if (dial != null) body.addView(button(emergency, dial));
        show(restored, false);
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private Button button(String text, Runnable action) {
        Button b = new Button(getContext(), null, android.R.attr.borderlessButtonStyle);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(0xff25243c);
        b.setMinHeight(dp(48));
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
        title.setText(second ? "Prism OS" : "Hello");
        title.setTextSize(second ? 54 : 70);
        subtitle.setVisibility(second ? VISIBLE : INVISIBLE);
        advance.setContentDescription(second ? start : getContext().getString(android.R.string.ok));
        advance.setText(arrowPointsLeft() ? "←" : "→");
        sky.intro = second;
        sky.invalidate();
        for (View v : new View[]{title, subtitle}) {
            v.animate().cancel();
            boolean play = animate && ValueAnimator.areAnimatorsEnabled();
            v.setTranslationY(play ? dp(22) : 0);
            v.setAlpha(play ? 0 : 1);
            if (play) v.animate().translationY(0).alpha(1).setDuration(520)
                    .setStartDelay(v == subtitle ? 120 : 0)
                    .setInterpolator(new android.view.animation.PathInterpolator(.2f, 0, .1f, 1)).start();
        }
    }

    private boolean arrowPointsLeft() {
        return getResources().getConfiguration().getLayoutDirection() == LAYOUT_DIRECTION_RTL;
    }

    private static final class Sky extends View {
        private static final int N = 56;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] angle = new float[N], distance = new float[N], x = new float[N], y = new float[N];
        private final ValueAnimator clock = ValueAnimator.ofFloat(0, (float) (2 * Math.PI));
        private Shader dawn, mist;
        private float phase;
        private boolean intro;

        Sky(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            Random random = new Random(17);
            for (int i = 0; i < N; i++) {
                angle[i] = random.nextFloat() * 6.283185f;
                distance[i] = .27f + .43f * random.nextFloat();
            }
            clock.setDuration(24000);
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
            dawn = new LinearGradient(0, 0, w, h, new int[]{0xffc5e8ff, 0xffeeeaff, 0xffffd8cd},
                    null, Shader.TileMode.CLAMP);
            mist = new RadialGradient(0, 0, .68f * Math.max(w, h),
                    0xd4c3f8ec, 0x00ffffff, Shader.TileMode.CLAMP);
        }

        @Override protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            paint.setShader(dawn);
            paint.setAlpha(255);
            c.drawPaint(paint);
            c.save();
            c.translate(w * (.3f + .28f * (float) Math.cos(phase)), h * .54f);
            paint.setShader(mist);
            c.drawPaint(paint);
            c.restore();
            paint.setShader(null);
            paint.setColor(Color.BLACK);
            float dp = getResources().getDisplayMetrics().density;
            float reach = Math.min(96 * dp, .22f * Math.min(w, h));
            paint.setStrokeWidth(.65f * dp);
            for (int i = 0; i < N; i++) {
                double a = angle[i] + phase * (i % 3 == 0 ? -1 : 1);
                float radius = distance[i] + .042f * (float) Math.cos(i + phase * 2);
                x[i] = w * (.5f + radius * (float) Math.cos(a));
                y[i] = h * (.42f + radius * .83f * (float) Math.sin(a));
                for (int j = 0; j < i; j++) {
                    float dx = x[i] - x[j], dy = y[i] - y[j];
                    float d = (dx*dx + dy*dy) / (reach * reach);
                    if (d >= 1) continue;
                    paint.setAlpha((int) ((intro ? 55 : 90) * (1 - d)));
                    c.drawLine(x[i], y[i], x[j], y[j], paint);
                }
                paint.setAlpha(intro ? 130 : 196);
                c.drawCircle(x[i], y[i], dp * (1.1f + (i % 5) * .32f), paint);
            }
        }
    }
}
