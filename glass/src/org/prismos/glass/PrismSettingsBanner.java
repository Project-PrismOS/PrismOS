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
import android.os.UserManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Modern Material 3 Expressive Settings header:
 * Displays a dynamic greeting using the active Android user account name
 * (never a hardcoded maintainer name), paired with a Liquid Glass Prism Studio
 * banner card and an Android version pill linking to About Phone.
 */
public final class PrismSettingsBanner extends LinearLayout {
    public PrismSettingsBanner(Context c, AttributeSet attrs) {
        super(c, attrs);
        Configuration cfg = c.getResources().getConfiguration();
        boolean dark = (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        setOrientation(VERTICAL);
        setPadding(dp(16), dp(8), dp(16), dp(10));

        int accent = c.getColor(dark
                ? android.R.color.system_accent1_200
                : android.R.color.system_accent1_600);
        int onSurface = c.getColor(dark
                ? android.R.color.system_neutral1_50
                : android.R.color.system_neutral1_900);
        int subSurface = c.getColor(dark
                ? android.R.color.system_neutral2_300
                : android.R.color.system_neutral2_600);

        // Dynamic greeting from the device user profile name
        String userName = resolveUserName(c);
        TextView greeting = text(c, "Welcome " + userName + ",", 24, onSurface, true);
        greeting.setPadding(dp(4), 0, dp(4), dp(2));
        addView(greeting, new LayoutParams(-1, -2));

        TextView sub = text(c, "Explore your Prism experience", 13, subSurface, false);
        sub.setPadding(dp(4), 0, dp(4), dp(12));
        addView(sub, new LayoutParams(-1, -2));

        // Card row
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        int ink = dark ? 0xFF1A150E : 0xFF2B2012;
        int subInk = dark ? 0xCC2A2014 : 0xCC4A3921;

        LinearLayout hero = new LinearLayout(c);
        hero.setOrientation(HORIZONTAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(20), dp(16), dp(16), dp(16));
        GradientDrawable heroBg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                dark
                        ? new int[]{0xFFD9C398, 0xFFBFA270, 0xFF9F8254}
                        : new int[]{0xFFF2E3C4, 0xFFE3C898, 0xFFD2B17A});
        heroBg.setCornerRadius(dp(28));
        heroBg.setStroke(Math.max(1, dp(1)), dark ? 0x66FFFFFF : 0x44FFFFFF);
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

        TextView kicker = text(c, "Customise", 11, subInk, true);
        kicker.setLetterSpacing(0.06f);
        texts.addView(kicker);

        TextView title = text(c, "Prism Studio", 21, ink, true);
        title.setPadding(0, dp(2), 0, dp(3));
        texts.addView(title);

        TextView desc = text(c, "Liquid Glass, Control Centre,\nStatus bar & more", 12, subInk, false);
        desc.setLineSpacing(0f, 1.15f);
        texts.addView(desc);

        hero.addView(texts, new LayoutParams(0, -2, 1f));

        LinearLayout badge = new LinearLayout(c);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);
        badgeBg.setColor(dark ? 0x38FFFFFF : 0x60FFFFFF);
        badgeBg.setStroke(Math.max(1, dp(1)), 0x55FFFFFF);
        badge.setBackground(badgeBg);
        PrismMark mark = new PrismMark(c, null);
        mark.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        badge.addView(mark, new LayoutParams(dp(42), dp(42)));
        LayoutParams badgeLp = new LayoutParams(dp(60), dp(60));
        badgeLp.setMarginStart(dp(10));
        hero.addView(badge, badgeLp);

        row.addView(hero, new LayoutParams(0, dp(116), 1f));
        row.addView(new View(c), new LayoutParams(dp(10), 1));

        LinearLayout side = new LinearLayout(c);
        side.setOrientation(VERTICAL);
        side.setGravity(Gravity.CENTER);
        GradientDrawable sideBg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                dark
                        ? new int[]{0xFF3A3126, 0xFF262018}
                        : new int[]{0xFFE8DAC0, 0xFFD9C6A5});
        sideBg.setCornerRadius(dp(28));
        sideBg.setStroke(Math.max(1, dp(1)), dark ? 0x44D4BC8B : 0x337D633A);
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
        devLbl.setPadding(0, dp(3), 0, 0);
        side.addView(devLbl);

        row.addView(side, new LayoutParams(dp(64), dp(116)));
        addView(row, new LayoutParams(-1, -2));
    }

    private static String resolveUserName(Context c) {
        try {
            UserManager um = c.getSystemService(UserManager.class);
            if (um != null) {
                String name = um.getUserName();
                if (!TextUtils.isEmpty(name)) {
                    String trimmed = name.trim();
                    if (!trimmed.equalsIgnoreCase("Owner")) {
                        return trimmed;
                    }
                    return "there";
                }
            }
        } catch (RuntimeException ignored) {}
        return "there";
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
