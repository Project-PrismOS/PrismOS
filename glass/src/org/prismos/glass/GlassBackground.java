package org.prismos.glass;

import android.content.*;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.provider.Settings;
import android.view.View;

/** Wallpaper palette only. Never reads a screenshot, window buffer or wallpaper file. */
@android.annotation.TargetApi(33)
public final class GlassBackground extends Drawable implements View.OnAttachStateChangeListener {
    private final View host;
    private final int client;
    private final Context settings;
    private final RenderNode layer = new RenderNode("Prism Glass");
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final ContentObserver observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
        @Override public void onChange(boolean self) { dirty(); }
    };
    private final BroadcastReceiver power = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent intent) { dirty(); }
    };
    private boolean changed = true, active;
    private Glass glass;

    public static void install(View view, int client) {
        if (Build.VERSION.SDK_INT < 33 || view.getBackground() != null) return;
        GlassBackground drawable = new GlassBackground(view, client);
        view.setBackground(drawable);
        view.addOnAttachStateChangeListener(drawable);
        if (view.isAttachedToWindow()) drawable.onViewAttachedToWindow(view);
    }

    /** Composite with Launcher’s own shape and keep its animation drawable intact. */
    public static Drawable folderLayer(View host) {
        if (Build.VERSION.SDK_INT < 33) return new android.graphics.drawable.ColorDrawable(0);
        GlassBackground layer = new GlassBackground(host, GlassPolicy.FOLDERS);
        layer.setAlpha(176);
        host.addOnAttachStateChangeListener(layer);
        if (host.isAttachedToWindow()) layer.onViewAttachedToWindow(host);
        return layer;
    }

    private GlassBackground(View view, int client) {
        this(view, view.getContext(), client);
    }

    private GlassBackground(View view, Context context, int client) {
        host = view;
        settings = context;
        this.client = client;
    }

    /** One renderer per shade. SystemUI pairs this with releaseShade on detach or user switch. */
    public static GlassBackground shade(View host, Context user) {
        GlassBackground layer = new GlassBackground(host, user, GlassPolicy.SHADE);
        layer.setAlpha(124);
        layer.onViewAttachedToWindow(host);
        return layer;
    }

    public void releaseShade() {
        onViewDetachedFromWindow(host);
    }

    @Override public void onViewAttachedToWindow(View v) {
        Context c = settings;
        for (String key : Glass.KEYS) observe(c, key);
        for (String key : Glass.OPTIONS) observe(c, key);
        observe(c, "high_text_contrast_enabled");
        c.registerReceiver(power, new IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);
        dirty();
    }

    private void observe(Context c, String name) {
        c.getContentResolver().registerContentObserver(Settings.Secure.getUriFor(name), false, observer);
    }

    @Override public void onViewDetachedFromWindow(View v) {
        settings.getContentResolver().unregisterContentObserver(observer);
        settings.unregisterReceiver(power);
        layer.discardDisplayList();
        glass = null;
        changed = true;
    }

    private void dirty() {
        changed = true;
        if (client == GlassPolicy.SHADE) host.invalidate();
        else invalidateSelf();
    }
    @Override protected void onBoundsChange(Rect bounds) { changed = true; }

    private void update(int w, int h) {
        changed = false;
        active = false;
        Context c = settings;
        boolean dark = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        float radius = Math.min(Math.min(w, h) / 2f, c.getResources().getDisplayMetrics().density * 26);
        clip.reset();
        clip.addRoundRect(0, 0, w, h, radius, radius, Path.Direction.CW);
        try {
            if (Glass.read(c, 0) == 0 || (client == GlassPolicy.SHADE
                    && c.getSystemService(android.app.ActivityManager.class).isLowRamDevice())) {
                layer.discardDisplayList();
                return;
            }
            if (glass == null) glass = new Glass();
            RenderEffect effect = glass.effect(c, w, h, radius, dark, -1, 0, client);
            if (effect == null) {
                layer.discardDisplayList();
                return;
            }
            layer.setPosition(0, 0, w, h);
            layer.setRenderEffect(effect);
            RecordingCanvas canvas = layer.beginRecording();
            try {
                canvas.drawColor(c.getColor(dark ? android.R.color.system_neutral1_800 :
                        android.R.color.system_neutral1_50));
                paint.setColor(c.getColor(dark ? android.R.color.system_accent1_700 :
                        android.R.color.system_accent1_200));
                canvas.drawOval(-.18f*w, -.6f*h, .62f*w, 1.27f*h, paint);
                paint.setColor(c.getColor(dark ? android.R.color.system_accent3_800 :
                        android.R.color.system_accent3_100));
                canvas.drawOval(.48f*w, -.7f*h, 1.22f*w, .87f*h, paint);
            } finally { layer.endRecording(); }
            active = true;
        } catch (RuntimeException unsupported) {
            android.util.Log.w("PrismGlass", "Using the host background", unsupported);
        }
    }

    public boolean ready(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty() || !canvas.isHardwareAccelerated()) return false;
        if (changed) update(bounds.width(), bounds.height());
        return active;
    }

    @Override public void draw(Canvas canvas) {
        if (!ready(canvas)) return;
        Rect bounds = getBounds();
        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.clipPath(clip);
        canvas.drawRenderNode(layer);
        canvas.restoreToCount(save);
    }

    @Override public void setAlpha(int alpha) { layer.setAlpha(alpha / 255f); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter filter) {}
    @SuppressWarnings("deprecation")
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
