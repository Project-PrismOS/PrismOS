package org.prismos.studio;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

abstract class Page extends Activity {
    LinearLayout body;
    ScrollView scroll;
    int surface, ink, secondary, paper, accent;
    boolean dark;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        surface = getColor(dark ? android.R.color.system_neutral1_800 : android.R.color.system_neutral1_0);
        paper = getColor(dark ? android.R.color.system_neutral1_900 : android.R.color.system_neutral1_50);
        ink = getColor(dark ? android.R.color.system_neutral1_50 : android.R.color.system_neutral1_900);
        secondary = getColor(dark ? android.R.color.system_neutral2_200 : android.R.color.system_neutral2_700);
        accent = getColor(dark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_700);
        scroll = new ScrollView(this);
        scroll.setBackgroundColor(paper);
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout());
            int margin = Math.max(0, (v.getWidth() - dp(720)) / 2);
            v.setPadding(safe.left + margin, safe.top, safe.right + margin, safe.bottom);
            return insets;
        });
        body = column();
        body.setPadding(dp(20), dp(4), dp(20), dp(32));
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
        if (size >= 18) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    LinearLayout group() {
        LinearLayout card = column();
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(surface);
        bg.setCornerRadius(dp(24));
        card.setBackground(bg);
        card.setPadding(dp(18), dp(14), dp(18), dp(14));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(12);
        body.addView(card, params);
        return card;
    }

    TextView action(int string, Runnable onTap) {
        TextView v = label(getText(string), 16, accent);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setMinHeight(dp(52));
        v.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        TypedValue ripple = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.selectableItemBackground, ripple, true);
        v.setBackgroundResource(ripple.resourceId);
        v.setOnClickListener(clicked -> onTap.run());
        return v;
    }

    void heading(int title, Runnable up) {
        body.removeAllViews();
        scroll.scrollTo(0, 0);
        setTitle(title);
        body.addView(action(R.string.back, up));
        TextView name = label(getTitle(), 32, ink);
        name.setAccessibilityHeading(true);
        name.setPadding(0, dp(8), 0, dp(8));
        body.addView(name);
    }
}
