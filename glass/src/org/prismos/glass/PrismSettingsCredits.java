package org.prismos.glass;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Clean bottom credits card for Settings (ColorOS 17 grouped style).
 * Intentionally omits the PrismOS logo per branding guidelines.
 */
public final class PrismSettingsCredits extends LinearLayout {
    public PrismSettingsCredits(Context c, AttributeSet attrs) {
        super(c, attrs);
        Configuration cfg = c.getResources().getConfiguration();
        boolean dark = (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;

        int cardBg = dark ? 0xFF1C1C1E : 0xFFFFFFFF;
        int stroke = dark ? 0xFF2C2C2E : 0xFFE9EBF0;
        int divider = dark ? 0xFF2C2C2E : 0xFFECEEF2;
        int ink = dark ? 0xFFF5F5F7 : 0xFF111827;
        int sec = dark ? 0xFF8E8E93 : 0xFF6B7280;
        int accent = dark ? 0xFF5B9BFF : 0xFF2F7CF6;

        setOrientation(VERTICAL);
        setPadding(dp(16), dp(12), dp(16), dp(24));

        // Plain OS name header (NO logo)
        TextView osTitle = text(c, "PrismOS", 20, ink, true);
        osTitle.setGravity(Gravity.CENTER_HORIZONTAL);
        osTitle.setLetterSpacing(-0.01f);
        addView(osTitle, new LayoutParams(-1, -2));

        TextView osSub = text(c, "Credits & Acknowledgements", 12, sec, false);
        osSub.setGravity(Gravity.CENTER_HORIZONTAL);
        osSub.setPadding(0, dp(2), 0, dp(12));
        addView(osSub, new LayoutParams(-1, -2));

        // ColorOS 17 grouped rounded card
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardBg);
        bg.setCornerRadius(dp(22));
        bg.setStroke(Math.max(1, dp(1)), stroke);
        card.setBackground(bg);

        String[][] rows = {
            {"LineageOS",      "Base platform & device support"},
            {"AOSP",           "Android Open Source Project"},
            {"PenguinOS",      "Control Centre & UI inspiration"},
            {"Happy Singh",    "Contributions & testing"},
            {"Vishesh Mishra", "Contributions & support"},
            {"Yash",           "Founder"},
        };

        for (int i = 0; i < rows.length; i++) {
            if (i > 0) {
                View rule = new View(c);
                rule.setBackgroundColor(divider);
                LayoutParams rlp = new LayoutParams(-1, Math.max(1, dp(1)));
                rlp.setMarginStart(dp(18));
                rlp.setMarginEnd(dp(18));
                card.addView(rule, rlp);
            }
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(18), dp(13), dp(18), dp(13));

            TextView name = text(c, rows[i][0], 15, ink, i == rows.length - 1);
            row.addView(name, new LayoutParams(0, -2, 1f));

            TextView role = text(c, rows[i][1], 12, i == rows.length - 1 ? accent : sec,
                    i == rows.length - 1);
            role.setGravity(Gravity.END);
            row.addView(role, new LayoutParams(-2, -2));

            card.addView(row, new LayoutParams(-1, -2));
        }

        addView(card, new LayoutParams(-1, -2));
    }

    private TextView text(Context c, String value, int sp, int color, boolean medium) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (medium) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
}
