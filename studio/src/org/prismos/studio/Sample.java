package org.prismos.studio;

import android.content.*;
import android.database.ContentObserver;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import org.prismos.glass.Glass;

/** Render the same backdrop twice, bending only the portion beneath the lens. */
final class Sample extends View {
    private final Page host;
    private final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RenderNode panel = new RenderNode("Prism material");
    private final Path outline = new Path();
    private Glass glass;
    private boolean hasEffect;
    private int previewKey = -1, previewValue;
    private final Runnable drawPreview = this::refresh;

    void preview(String key, int value) {
        previewKey = java.util.Arrays.asList(Glass.KEYS).indexOf(key);
        previewValue = value;
        removeCallbacks(drawPreview);
        postOnAnimation(drawPreview);
    }
    private final ContentObserver settings = new ContentObserver(new Handler(Looper.getMainLooper())) {
        @Override public void onChange(boolean self) { refresh(); }
    };
    private final BroadcastReceiver power = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { refresh(); }
    };

    Sample(Page host) {
        super(host);
        this.host = host;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        for (String key : Glass.KEYS) {
            host.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(key), false, settings);
        }
        for (String key : new String[]{org.prismos.glass.GlassPolicy.QUALITY, "high_text_contrast_enabled"}) {
            host.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(key), false, settings);
        }
        host.registerReceiver(power, new IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);
        refresh();
    }

    @Override protected void onDetachedFromWindow() {
        host.getContentResolver().unregisterContentObserver(settings);
        host.unregisterReceiver(power);
        removeCallbacks(drawPreview);
        panel.discardDisplayList();
        super.onDetachedFromWindow();
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) { refresh(); }

    private void refresh() {
        int w = getWidth(), h = getHeight(), r = host.dp(24);
        if (w == 0 || h == 0) return;
        int x = w / 6, y = h / 5;
        int pw = w - 2 * x, ph = h - 2 * y;
        panel.setPosition(x, y, x + pw, y + ph);
        outline.reset();
        outline.addRoundRect(x, y, x + pw, y + ph, r, r, Path.Direction.CW);
        hasEffect = false;
        try {
            if (Glass.read(host, 0) != 0) {
                if (glass == null) glass = new Glass();
                RenderEffect effect = glass.effect(host, pw, ph, r, host.dark, previewKey, previewValue);
                panel.setRenderEffect(effect);
                hasEffect = effect != null;
            }
        } catch (IllegalArgumentException | UnsupportedOperationException unsupported) {
            android.util.Log.w("PrismGlass", "Falling back to solid fill", unsupported);
        }
        if (hasEffect) {
            RecordingCanvas c = panel.beginRecording();
            try {
                c.translate(-x, -y);
                backdrop(c);
            } finally {
                panel.endRecording();
            }
        }
        invalidate();
    }

    private void backdrop(Canvas c) {
        float w = getWidth(), h = getHeight(), size = Math.min(w, h);
        c.drawColor(host.getColor(android.R.color.system_accent2_200));
        brush.setColor(host.getColor(android.R.color.system_accent1_600));
        c.drawCircle(w * .21f, h * .85f, size * .71f, brush);
        brush.setColor(host.getColor(android.R.color.system_accent3_400));
        c.drawCircle(w * .86f, h * .18f, size * .58f, brush);
        brush.setColor(host.getColor(android.R.color.system_accent1_100));
        c.drawCircle(w * .52f, h * .42f, size * .19f, brush);
    }

    @Override protected void onDraw(Canvas c) {
        int save = c.save();
        backdrop(c);
        if (hasEffect && c.isHardwareAccelerated()) {
            c.clipPath(outline);
            c.drawRenderNode(panel);
        } else {
            brush.setColor(host.surface);
            c.drawPath(outline, brush);
        }
        c.restoreToCount(save);
    }
}
