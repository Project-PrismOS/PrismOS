package org.prismos.studio;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Credits screen — intentionally omits PrismOS logo per branding guidelines. */
public final class CreditsActivity extends Page {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        heading(R.string.credits, this::finish);

        LinearLayout hero = column();
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(0, dp(18), 0, dp(16));

        TextView os = label(getText(R.string.os), 26, ink);
        os.setGravity(Gravity.CENTER_HORIZONTAL);
        os.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        hero.addView(os);

        TextView founder = label("Yash · Founder", 14, accent);
        founder.setGravity(Gravity.CENTER_HORIZONTAL);
        founder.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        founder.setPadding(0, dp(6), 0, 0);
        hero.addView(founder);
        body.addView(hero);

        LinearLayout names = group();
        TextView thanks = label(getString(R.string.thanks), 16, ink);
        thanks.setAccessibilityHeading(true);
        thanks.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        thanks.setPadding(0, dp(2), 0, dp(8));
        names.addView(thanks);

        int dividerColor = (secondary & 0x00FFFFFF) | 0x22000000;
        String[][] entries = {
            {"LineageOS",      "Base platform & device support"},
            {"AOSP",           "Android Open Source Project"},
            {"PenguinOS",      "Control Centre & UI inspiration"},
            {"Happy Singh",    "Contributions & testing"},
            {"Vishesh Mishra", "Contributions & support"},
            {"Yash",           "Founder"},
        };
        for (int i = 0; i < entries.length; i++) {
            if (i > 0) {
                View rule = new View(this);
                rule.setBackgroundColor(dividerColor);
                names.addView(rule, new LinearLayout.LayoutParams(-1, Math.max(1, dp(1))));
            }
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(14), 0, dp(14));
            TextView name = label(entries[i][0], 15, ink);
            if (i == entries.length - 1) name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView role = label(entries[i][1], 12, i == entries.length - 1 ? accent : secondary);
            row.addView(role, new LinearLayout.LayoutParams(-2, -2));
            names.addView(row);
        }

        String github = getString(R.string.github_url).trim();
        String telegram = getString(R.string.telegram_url).trim();
        boolean hasGithub = !github.isEmpty();
        boolean hasTelegram = !telegram.isEmpty();
        if (hasGithub || hasTelegram) {
            var config = getResources().getConfiguration();
            boolean stack = config.fontScale >= 1.3f || config.screenWidthDp < 360;
            LinearLayout links = new LinearLayout(this);
            links.setOrientation(stack ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams row = new LinearLayout.LayoutParams(-1, -2);
            row.topMargin = dp(12);
            body.addView(links, row);

            if (hasGithub) addLink(links, R.string.github, github, stack, false);
            if (hasTelegram) addLink(links, R.string.telegram, telegram, stack, hasGithub);
        }
    }

    private void addLink(LinearLayout parent, int title, String url, boolean stack, boolean gap) {
        TextView button = label(getText(title), 15, accent);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(50));
        button.setPadding(dp(16), dp(10), dp(16), dp(10));

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(surface);
        shape.setCornerRadius(dp(20));
        int rippleColor = (accent & 0x00FFFFFF) | 0x24000000;
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), shape, null));
        button.setOnClickListener(v -> openUrl(url));

        LinearLayout.LayoutParams lp = stack
                ? new LinearLayout.LayoutParams(-1, -2)
                : new LinearLayout.LayoutParams(0, -2, 1f);
        if (gap) {
            if (stack) lp.topMargin = dp(10);
            else lp.setMarginStart(dp(12));
        }
        parent.addView(button, lp);
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.app_missing, Toast.LENGTH_SHORT).show();
        }
    }
}
