package org.prismos.studio;

import org.prismos.glass.PrismMark;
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

public final class CreditsActivity extends Page {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        heading(R.string.credits, this::finish);

        LinearLayout hero = column();
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(0, dp(20), 0, dp(20));

        PrismMark logo = new PrismMark(this, null);
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        hero.addView(logo, new LinearLayout.LayoutParams(dp(136), dp(136)));

        TextView os = label(getText(R.string.os), 22, ink);
        os.setGravity(Gravity.CENTER_HORIZONTAL);
        os.setPadding(0, dp(12), 0, 0);
        hero.addView(os);

        String founder = getString(R.string.founder).trim();
        if (!founder.isEmpty()) {
            TextView name = label(founder, 16, ink);
            name.setGravity(Gravity.CENTER_HORIZONTAL);
            name.setPadding(0, dp(10), 0, 0);
            hero.addView(name);

            TextView role = label(getText(R.string.founder_role), 13, secondary);
            role.setGravity(Gravity.CENTER_HORIZONTAL);
            role.setPadding(0, dp(2), 0, 0);
            hero.addView(role);
        }
        body.addView(hero);

        LinearLayout names = group();
        TextView thanks = label(getString(R.string.thanks), 16, ink);
        thanks.setAccessibilityHeading(true);
        thanks.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        thanks.setPadding(0, dp(2), 0, dp(8));
        names.addView(thanks);

        int dividerColor = (secondary & 0x00FFFFFF) | 0x29000000;
        String[] projects = getResources().getStringArray(R.array.projects);
        for (int i = 0; i < projects.length; i++) {
            if (i > 0) {
                View rule = new View(this);
                rule.setBackgroundColor(dividerColor);
                names.addView(rule, new LinearLayout.LayoutParams(-1, Math.max(1, dp(1))));
            }
            TextView item = label(projects[i], 16, secondary);
            item.setPadding(0, dp(14), 0, dp(14));
            names.addView(item);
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
