package org.prismos.glass;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

public final class NowBar {
    private NowBar() {}

    public static String label(Context context, int kind) {
        int id = switch (kind) {
            case NowBarPolicy.CALL -> R.string.prism_now_call;
            case NowBarPolicy.DIRECTIONS -> R.string.prism_now_directions;
            case NowBarPolicy.TIMER -> R.string.prism_now_timer;
            case NowBarPolicy.MEDIA -> R.string.prism_now_media;
            case NowBarPolicy.PROGRESS -> R.string.prism_now_progress;
            case NowBarPolicy.LIVE -> R.string.prism_now_live;
            default -> 0;
        };
        return id == 0 ? "" : context.getString(id);
    }

    public static GradientDrawable surface(Context context) {
        float dp = context.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{context.getColor(android.R.color.system_accent1_800),
                        context.getColor(android.R.color.system_neutral1_900)});
        pill.setCornerRadius(32 * dp);
        pill.setStroke(Math.max(1, Math.round(dp)), 0x38ffffff);
        return pill;
    }
}
