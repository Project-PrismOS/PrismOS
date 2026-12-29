package org.prismos.studio;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import org.prismos.controls.Home;

final class DrawerPage extends View {
    private final StudioActivity host;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int columns;

    DrawerPage(StudioActivity host, Runnable reload) {
        super(host);
        this.host = host;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout sample = host.group();
        sample.addView(this, new LinearLayout.LayoutParams(-1, host.dp(144)));
        sample.addView(host.label(host.getText(R.string.drawer_hint), 14, host.secondary));
        read();
        host.choices(Home.DRAWER, R.string.drawer_columns, R.array.drawer_sizes, reload, this::read);
        LinearLayout guard = host.group();
        android.widget.Switch lock = new android.widget.Switch(host);
        lock.setText(R.string.lock_folders);
        lock.setTextSize(16);
        lock.setMinHeight(host.dp(52));
        lock.setChecked(Settings.Secure.getInt(host.getContentResolver(), Home.LOCK_FOLDERS, 1) != 0);
        lock.setOnClickListener(v -> {
            if (!host.write(Home.LOCK_FOLDERS, lock.isChecked() ? 1 : 0)) lock.toggle();
        });
        guard.addView(lock);
        guard.addView(host.label(host.getText(R.string.lock_hint), 14, host.secondary));
        host.choices(Home.FOLDER_MOTION, R.string.folder_motion, R.array.folder_curves, reload, () -> {});
        LinearLayout tips = host.group();
        tips.addView(host.label(host.getText(R.string.pin_hint), 15, host.ink));
        var folder = host.label(host.getText(R.string.folder_hint), 15, host.ink);
        folder.setPadding(0, host.dp(12), 0, 0);
        tips.addView(folder);
        var stack = host.label(host.getText(R.string.stack_hint), 15, host.ink);
        stack.setPadding(0, host.dp(12), 0, 0);
        tips.addView(stack);
    }

    private void read() {
        int choice = Settings.Secure.getInt(host.getContentResolver(), Home.DRAWER, 0);
        // The device profile belongs to Launcher3. Only illustrate explicit limits here.
        columns = choice > 0 && choice <= Home.DRAWER_LIST ? Home.columns(5, choice) : 0;
        setVisibility(columns == 0 ? GONE : VISIBLE);
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        if (columns == 0) return;
        float step = Math.min(getWidth() / (float) columns, getHeight() / 3f);
        if (columns == 1) {
            if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) {
                c.translate(getWidth(), 0);
                c.scale(-1, 1);
            }
            for (int i = 0; i < 3; i++) {
                float y = (i + .5f) * step;
                paint.setColor(i == 0 ? host.accent : host.paper);
                c.drawCircle(step * .5f, y, step * .32f, paint);
                paint.setColor(host.secondary);
                c.drawRoundRect(step, y - step * .06f, getWidth() * (.67f - .08f * i),
                        y + step * .06f, 5, 5, paint);
            }
            return;
        }
        c.translate((getWidth() - step * (columns - 1)) / 2, step * .42f);
        for (int i = 0; i < columns * 3; i++) {
            float x = (i % columns) * step, y = (i / columns) * step;
            paint.setColor(i < 2 ? host.accent : host.paper);
            c.drawCircle(x, y, step * .28f, paint);
            paint.setColor(host.secondary);
            c.drawRoundRect(x - step * .21f, y + step * .35f,
                    x + step * .21f, y + step * .40f, 3, 3, paint);
        }
    }
}
