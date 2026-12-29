package org.prismos.glass;

import android.content.Context;
import android.os.Build;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.*;

/** Additional header. Android owns the original device, build and security preferences below. */
public final class AboutHeader extends LinearLayout {
    public AboutHeader(Context c, AttributeSet attrs) {
        super(c, attrs);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        int unit = Math.round(8 * getResources().getDisplayMetrics().density);
        setPadding(unit * 2, unit * 3, unit * 2, unit * 3);
        PrismMark mark = new PrismMark(c, null);
        mark.setContentDescription("PrismOS");
        addView(mark, new LayoutParams(unit * 16, unit * 16));
        TextView model = new TextView(c);
        model.setGravity(Gravity.CENTER);
        model.setTextSize(16);
        model.setText(Build.MODEL);
        model.setPadding(0, unit, 0, 0);
        addView(model);
        GlassBackground.install(this, GlassPolicy.SETTINGS);
    }
}
