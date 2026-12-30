package org.prismos.glass;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * ColorOS 17 Settings homepage header: crisp large bold "Settings" title.
 * Prism Studio lives as a real grouped row in the 4th Settings category.
 */
public final class PrismSettingsBanner extends LinearLayout {
    public PrismSettingsBanner(Context c, AttributeSet attrs) {
        super(c, attrs);
        Configuration cfg = c.getResources().getConfiguration();
        boolean dark = (cfg.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int onSurface = dark ? 0xFFF5F5F7 : 0xFF111827;

        setOrientation(VERTICAL);
        setPadding(dp(20), dp(14), dp(20), dp(6));

        TextView title = new TextView(c);
        title.setText("Settings");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 34);
        title.setTextColor(onSurface);
        title.setLetterSpacing(-0.025f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        addView(title, new LayoutParams(-1, -2));
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
}
