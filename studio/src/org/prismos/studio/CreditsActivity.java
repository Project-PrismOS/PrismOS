package org.prismos.studio;

import android.graphics.*;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public final class CreditsActivity extends Page {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        heading(R.string.credits, this::finish);
        ImageView logo = new ImageView(this);
        Bitmap source = BitmapFactory.decodeResource(getResources(), R.drawable.prism_original);
        logo.setImageBitmap(Bitmap.createBitmap(source, 330, 45, 540, 540));
        logo.setContentDescription(getText(R.string.os));
        // Keep the source silhouette and use luminance as coverage on both themes.
        float r = Color.red(ink), g = Color.green(ink), b = Color.blue(ink);
        logo.setColorFilter(new ColorMatrixColorFilter(new float[] {
            0,0,0,0,r, 0,0,0,0,g, 0,0,0,0,b, -1,0,0,0,255
        }));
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
