package org.prismos.glass;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.*;
import android.util.AttributeSet;
import android.widget.ImageView;

/** Use the approved source silhouette, including its wordmark, at both theme polarities. */
public final class PrismMark extends ImageView {
    public PrismMark(Context c, AttributeSet attrs) {
        super(c, attrs);
        Bitmap source = BitmapFactory.decodeResource(getResources(), R.drawable.prism_original);
        setImageBitmap(Bitmap.createBitmap(source, 330, 45, 540, 540));
        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        float ink = dark ? 251 : 18;
        setColorFilter(new ColorMatrixColorFilter(new float[] {
            0,0,0,0,ink, 0,0,0,0,ink, 0,0,0,0,ink, -1,0,0,0,255
        }));
        setScaleType(ScaleType.FIT_CENTER);
    }
}
