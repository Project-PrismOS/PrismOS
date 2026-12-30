package org.prismos.glass;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.provider.Settings;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Mistify-inspired featured banner for the Settings homepage:
 * Left: Warm Liquid Glass "Customise / Prism Studio" banner card with PrismMark badge.
 * Right: Slim vertical device pill showing Android version & opening About Phone.
 */
public final class PrismSettingsBanner extends LinearLayout {
    public PrismSettingsBanner(Context c, AttributeSet attrs) {
        super(c, attrs);
        Configuration cfg = c.getResources().getConfiguration();
        boolean dark = (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;

        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(dp(16), dp(8), dp(16), dp(10));

        int accent = dark ? 0xFFD4BC8B : 0xFF7D633A;
        int ink = dark ? 0xFF1A140C : 0xFF231A0E;
        int subInk = dark ? 0xCC2A2014 : 0xCC4A3921;

        // Main featured card (opens Prism Studio)
        LinearLayout hero = new LinearLayout(c);
        hero.setOrientation(HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(20), dp(18), dp(16), dp(18));
        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                dark
                        ? new int[]{0xFFD9C398, 0xFFBFA270, 0xFF9F8254}
                        : new int[]{0xFFF2E3C4, 0xFFE3C898, 0xFFD2B17A});
        heroBg.setCornerRadius(dp(26));
        heroBg.setStroke(Math.max(1, dp(1)), dark ? 0x55FFFFFF : 0x33FFFFFF);
        hero.setBackground(new RippleDrawable(
                ColorStateList.valueOf(0x33000000), heroBg, null));
        hero.setClickable(true);
        hero.setFocusable(true);
        hero.setOnClickListener(v -> {
            try {
                Intent i = new Intent(Intent.ACTION_MAIN)
                        .setClassName("org.prismos.studio", "org.prismos.studio.StudioActivity")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(i);
            } catch (ActivityNotFoundException | SecurityException ignored) {}
        });

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(VERTICAL);

        TextView kicker = text(c, "Customise", 12, subInk, true);
        kicker.setLetterSpacing(0.03f);
        texts.addView(kicker);

        TextView title = text(c, "Prism Studio", 22, ink, true);
        title.setPadding(0, dp(2), 0, dp(4));
        texts.addView(title);

        TextView desc = text(c, "Liquid Glass, Control Centre,\nMotion & more", 12, subInk, false);
        desc.setLineSpacing(0f, 1.15f);
        texts.addView(desc);

        hero.addView(texts, new LayoutParams(0, -2, 1f));

        // Right circular badge containing PrismMark
        LinearLayout badge = new LinearLayout(c);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(dark ? 0x33FFFFFF : 0x55FFFFFF);
        badgeBg.setStroke(Math.max(1, dp(1)), 0x44FFFFFF);
        badge.setBackground(badgeBg);
        PrismMark mark = new PrismMark(c, null);
        mark.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        badge.addView(mark, new LayoutParams(dp(44), dp(44)));
        LayoutParams badgeLp = new LayoutParams(dp(64), dp(64));
        badgeLp.setMarginStart(dp(10));
        hero.addView(badge, badgeLp);

        addView(hero, new LayoutParams(0, dp(122), 1f));

        // Gap
        View gap = new View(c);
        addView(gap, new LayoutParams(dp(10), 1));

        // Slim vertical side pill (opens About Phone)
        LinearLayout side = new LinearLayout(c);
        side.setOrientation(VERTICAL);
        side.setGravity(Gravity.CENTER);
        GradientDrawable sideBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark
                        ? new int[]{0xFF3A3126, 0xFF28221A}
                        : new int[]{0xFFE8DAC0, 0xFFD9C6A5});
        sideBg.setCornerRadius(dp(26));
        sideBg.setStroke(Math.max(1, dp(1)), dark ? 0x33D4BC8B : 0x337D633A);
        side.setBackground(new RippleDrawable(
                ColorStateList.valueOf((accent & 0x00FFFFFF) | 0x33000000), sideBg, null));
        side.setClickable(true);
        side.setFocusable(true);
        side.setContentDescription("About phone");
        side.setOnClickListener(v -> {
            try {
                c.startActivity(new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (ActivityNotFoundException | SecurityException ignored) {}
        });

        String ver = Build.VERSION.RELEASE == null ? "17" : Build.VERSION.RELEASE;
        TextView verPill = text(c, ver, 18, dark ? 0xFFF3E4C4 : 0xFF2D2212, true);
        verPill.setGravity(Gravity.CENTER);
        side.addView(verPill);

        TextView devLbl = text(c, "OS", 10, dark ? 0xFFD4BC8B : 0xFF6B532F, true);
        devLbl.setLetterSpacing(0.14f);
        devLbl.setPadding(0, dp(4), 0, 0);
        side.addView(devLbl);

        addView(side, new LayoutParams(dp(64), dp(122)));
    }

    private TextView text(Context c, String value, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
}
