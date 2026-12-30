package org.prismos.studio;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

abstract class Page extends Activity {
    LinearLayout body;
    ScrollView scroll;
    int surface, ink, secondary, paper, accent, border;
    boolean dark;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        // ColorOS 17 flagship neutral palette (stroke-free airy surfaces)
        paper = dark ? 0xFF000000 : 0xFFF4F5F7;
        surface = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
        ink = dark ? 0xFFF5F5F7 : 0xFF18191C;
        secondary = dark ? 0xFF8E8E93 : 0xFF868B94;
        accent = dark ? 0xFF5B9BFF : 0xFF2F7CF6;
        border = dark ? 0xFF2A2A2D : 0x00000000;

        scroll = new ScrollView(this);
        scroll.setBackgroundColor(paper);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout());
            int margin = Math.max(0, (v.getWidth() - dp(720)) / 2);
            v.setPadding(safe.left + margin, safe.top, safe.right + margin, safe.bottom);
            return insets;
        });
        body = column();
        body.setPadding(dp(18), dp(8), dp(18), dp(36));
        scroll.addView(body);
        setContentView(scroll);
    }

    int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    TextView label(CharSequence s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        t.setTextColor(color);
        t.setTypeface(Typeface.create(size >= 18 ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        return t;
    }

    LinearLayout group() {
        LinearLayout card = column();
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(surface);
        bg.setCornerRadius(dp(22));
        if (dark) bg.setStroke(Math.max(1, dp(1)), border);
        card.setBackground(bg);
        card.setPadding(dp(18), dp(14), dp(18), dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(12);
        body.addView(card, params);
        return card;
    }

    TextView action(int string, Runnable onTap) {
        TextView v = label(getText(string), 14, accent);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setMinHeight(dp(44));
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        v.setPadding(dp(14), dp(8), dp(14), dp(8));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor((accent & 0x00FFFFFF) | 0x1A000000);
        pill.setCornerRadius(dp(999));
        pill.setStroke(Math.max(1, dp(1)), (accent & 0x00FFFFFF) | 0x33000000);
        v.setBackground(new RippleDrawable(
                ColorStateList.valueOf((accent & 0x00FFFFFF) | 0x2E000000), pill, null));
        v.setOnClickListener(clicked -> onTap.run());
        return v;
    }

    void heading(int title, Runnable up) {
        body.removeAllViews();
        scroll.scrollTo(0, 0);
        setTitle(title);
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView back = label("←", 20, ink);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription(getText(R.string.back));
        GradientDrawable bBg = new GradientDrawable();
        bBg.setShape(GradientDrawable.OVAL);
        bBg.setColor(surface);
        bBg.setStroke(Math.max(1, dp(1)), border);
        back.setBackground(new RippleDrawable(
                ColorStateList.valueOf((accent & 0x00FFFFFF) | 0x2E000000), bBg, null));
        back.setOnClickListener(clicked -> up.run());
        top.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));
        body.addView(top);
        TextView name = label(getTitle(), 32, ink);
        name.setAccessibilityHeading(true);
        name.setPadding(dp(2), dp(12), 0, dp(8));
        body.addView(name);
    }
}
