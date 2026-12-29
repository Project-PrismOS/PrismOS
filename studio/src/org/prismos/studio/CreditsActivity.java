package org.prismos.studio;

import org.prismos.glass.PrismMark;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public final class CreditsActivity extends Page {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        heading(R.string.credits, this::finish);
        PrismMark logo = new PrismMark(this, null);
        logo.setContentDescription(getText(R.string.os));
        LinearLayout.LayoutParams bounds = new LinearLayout.LayoutParams(dp(156), dp(156));
        bounds.gravity = Gravity.CENTER_HORIZONTAL;
        bounds.topMargin = bounds.bottomMargin = dp(28);
        body.addView(logo, bounds);
        LinearLayout names = group();
        names.addView(label(getString(R.string.thanks), 18, ink));
        for (String project : getResources().getStringArray(R.array.projects)) {
            TextView t = label(project, 16, secondary);
            t.setPadding(0, dp(14), 0, 0);
            names.addView(t);
        }
    }
}
