package org.prismos.studio;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.util.SizeF;
import android.widget.RemoteViews;
import java.util.Map;

/** The host picks the layout when resized. TextClock follows the system time and format. */
public final class PrismClock extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        String pkg = context.getPackageName();
        RemoteViews views = new RemoteViews(Map.of(
                new SizeF(100, 40), new RemoteViews(pkg, R.layout.clock_compact),
                new SizeF(120, 96), new RemoteViews(pkg, R.layout.clock_date)));
        manager.updateAppWidget(ids, views);
    }
}
