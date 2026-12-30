package org.prismos.glass;

import android.app.ActivityManager;
import android.content.*;
import android.content.res.Configuration;
import android.database.ContentObserver;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.*;
import android.provider.Settings;
import android.view.View;
import java.lang.reflect.Method;

/**
 * System-wide Liquid Glass surface backed by SurfaceFlinger cross-window blur
 * (BackgroundBlurDrawable via ViewRootImpl) paired with an AGSL optical bevel
 * shader: 131-degree primary specular rim, 120% opposite bounce light, subtle
 * RGB chromatic edge dispersion, and inner caustic depth matching Liquid Glass.
 */
@android.annotation.TargetApi(33)
public final class GlassBackground extends Drawable implements View.OnAttachStateChangeListener {
    // AGSL optical liquid glass rim + bevel + chromatic dispersion overlay.
    private static final String OPTICAL_GLASS_AGSL =
        "uniform float2 uSize;" +
        "uniform float uRadius;" +
        "uniform float uBevel;" +
        "uniform float uLight;" +
        "uniform float uDark;" +
        "float sdRoundBox(float2 p, float2 b, float r) {" +
        "  float2 q = abs(p) - b + r;" +
        "  return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;" +
        "}" +
        "half4 main(float2 fragCoord) {" +
        "  float2 halfSize = uSize * 0.5;" +
        "  float2 p = fragCoord - halfSize;" +
        "  float r = min(uRadius, min(halfSize.x, halfSize.y));" +
        "  float d = sdRoundBox(p, halfSize, r);" +
        "  if (d > 1.0) return half4(0.0);" +
        "  float inside = -d;" +
        // Outward normal along the rounded border
        "  float eps = 1.5;" +
        "  float nx = sdRoundBox(p + float2(eps, 0.0), halfSize, r) - sdRoundBox(p - float2(eps, 0.0), halfSize, r);" +
        "  float ny = sdRoundBox(p + float2(0.0, eps), halfSize, r) - sdRoundBox(p - float2(0.0, eps), halfSize, r);" +
        "  float2 n = normalize(float2(nx, ny) + float2(0.0001));" +
        // 131 deg key light (top-left) + opposite 120% rim bounce (bottom-right)
        "  float2 lDir = normalize(float2(-0.656, -0.755));" +
        "  float primary = pow(max(dot(n, lDir), 0.0001), 1.8);" +
        "  float bounce = pow(max(dot(n, -lDir), 0.0001), 2.2) * 1.20;" +
        // Bevel band and crisp specular outer edge
        "  float bevelMask = smoothstep(uBevel, 0.0, inside);" +
        "  float rimLine = smoothstep(2.4, 0.0, inside);" +
        "  float innerCaustic = smoothstep(uBevel * 2.2, uBevel * 0.25, inside) * (1.0 - rimLine);" +
        // Subtle RGB chromatic dispersion across the curved glass bevel
        "  float disp = bevelMask * uLight * 0.42;" +
        "  float dispShift = dot(n, lDir);" +
        "  float cR = smoothstep(uBevel * 0.85, 0.0, inside) * max(dispShift, 0.0) * disp;" +
        "  float cG = bevelMask * 0.14 * uLight;" +
        "  float cB = smoothstep(uBevel * 0.85, 0.0, inside) * max(-dispShift, 0.0) * disp * 1.15;" +
        // Combine specular highlight, liquid sheen and caustic glow
        "  float topSheen = (1.0 - smoothstep(0.0, uSize.y * 0.45, fragCoord.y)) * (uDark > 0.5 ? 0.14 : 0.28);" +
        "  float spec = (rimLine * (0.28 + 0.72 * (primary + bounce)) + bevelMask * 0.18 * (primary + bounce * 0.85) + innerCaustic * 0.09) * uLight;" +
        "  float alpha = clamp(spec * (uDark > 0.5 ? 0.72 : 0.86) + topSheen * uLight + max(cR, cB) * 0.55, 0.0, 0.92);" +
        "  float3 rgb = float3(1.0) * (spec + topSheen * 0.9) + float3(cR * 1.1, cG, cB * 1.25);" +
        // Slight warm-amber glass undertone in dark mode matching reference palette
        "  rgb = mix(rgb, rgb * float3(1.03, 0.99, 0.94), uDark * 0.35);" +
        "  return half4(half3(clamp(rgb, 0.0, 1.0)) * alpha, alpha);" +
        "}";

    private final View host;
    private final int client;
    private final Context settings;
    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF rectF = new RectF();
    private final Paint card = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ContentObserver observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
        @Override public void onChange(boolean self) { dirty(); }
    };
    private final BroadcastReceiver power = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent intent) { dirty(); }
    };

    private RuntimeShader opticalShader;
    private boolean shaderTried;
    private Drawable realBlur;
    private Object realBlurOwner;
    private boolean changed = true;
    private boolean active;
    private int groupStyle;
    private int cardColor;
    private float currentRadius;
    private float currentRimAlpha = 0.55f;
    private float currentBevelPx = 24f;
    private float currentRefractionPx = 0f;
    private float currentChroma = 0.40f;
    private float currentEdgePow = 2.25f;
    private float currentLightStrength = 0.85f;
    private int currentTintColor = 0x521B1712;
    private int currentBlurPx;
    private boolean isDark = true;
    private boolean attached;

    public GlassBackground(View view, int client) {
        this(view, view.getContext(), client);
    }

    private GlassBackground(View view, Context context, int client) {
        this.host = view;
        this.settings = context;
        this.client = client;
        rimPaint.setStyle(Paint.Style.STROKE);
    }

    public boolean hasGroupStyle() { return groupStyle != 0; }

    /** Backing cards stay inside the row width and the existing gap between notifications. */
    public void drawGroup(Canvas canvas, int count, float x, float bottom, float width,
            float height, float gap) {
        int layers = GlassPolicy.layers(groupStyle, count);
        float dp = settings.getResources().getDisplayMetrics().density;
        if (layers == 0 || width < 96 * dp || height < 36 * dp || gap < dp) return;
        float step = Math.min(4 * dp, gap / layers);
        float radius = 16 * dp;
        for (int i = layers; i > 0; i--) {
            float inset = i * 12 * dp;
            card.setColor(cardColor);
            card.setAlpha(i == 1 ? 155 : 88);
            canvas.drawRoundRect(x + inset, bottom - 2 * radius,
                    x + width - inset, bottom + i * step, radius, radius, card);
        }
    }

    public static void install(View view, int client) {
        if (Build.VERSION.SDK_INT < 33 || view.getBackground() != null) return;
        GlassBackground drawable = new GlassBackground(view, client);
        view.setBackground(drawable);
        view.addOnAttachStateChangeListener(drawable);
        if (view.isAttachedToWindow()) drawable.onViewAttachedToWindow(view);
    }

    /** Composite with Launcher's own shape and keep its animation drawable intact. */
    public static Drawable folderLayer(View host) {
        if (Build.VERSION.SDK_INT < 33) return new android.graphics.drawable.ColorDrawable(0);
        GlassBackground layer = new GlassBackground(host, GlassPolicy.FOLDERS);
        layer.setAlpha(240);
        host.addOnAttachStateChangeListener(layer);
        if (host.isAttachedToWindow()) layer.onViewAttachedToWindow(host);
        return layer;
    }

    /** One renderer per shade. SystemUI pairs this with releaseShade on detach or user switch. */
    public static GlassBackground shade(View host, Context user) {
        GlassBackground layer = new GlassBackground(host, user, GlassPolicy.SHADE);
        layer.setAlpha(225);
        layer.onViewAttachedToWindow(host);
        return layer;
    }

    /** The host is the plain background View, separate from the volume controls. */
    public static GlassBackground volume(View host, Context user) {
        GlassBackground layer = new GlassBackground(host, user, GlassPolicy.VOLUME);
        layer.setAlpha(245);
        layer.onViewAttachedToWindow(host);
        return layer;
    }

    public void releaseVolume() {
        onViewDetachedFromWindow(host);
    }

    public void releaseShade() {
        onViewDetachedFromWindow(host);
    }

    @Override public void onViewAttachedToWindow(View v) {
        if (attached) return;
        attached = true;
        Context c = settings;
        for (String key : Glass.KEYS) observe(c, key);
        for (String key : Glass.OPTIONS) observe(c, key);
        observe(c, "high_text_contrast_enabled");
        if (client == GlassPolicy.SHADE) observe(c, GlassPolicy.GROUP_STYLE);
        try {
            c.registerReceiver(power, new IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
                    Context.RECEIVER_NOT_EXPORTED);
        } catch (RuntimeException ignored) {}
        dirty();
    }

    private void observe(Context c, String name) {
        try {
            c.getContentResolver().registerContentObserver(
                    Settings.Secure.getUriFor(name), false, observer);
        } catch (RuntimeException ignored) {}
    }

    @Override public void onViewDetachedFromWindow(View v) {
        if (!attached) return;
        attached = false;
        try { settings.getContentResolver().unregisterContentObserver(observer); }
        catch (RuntimeException ignored) {}
        try { settings.unregisterReceiver(power); }
        catch (RuntimeException ignored) {}
        clearRealBlur();
        changed = true;
    }

    private RuntimeShader getOpticalShader() {
        if (!shaderTried) {
            shaderTried = true;
            try {
                opticalShader = new RuntimeShader(OPTICAL_GLASS_AGSL);
                shaderPaint.setShader(opticalShader);
            } catch (Throwable t) {
                android.util.Log.w("PrismGlass", "AGSL optical shader unavailable, using canvas rim", t);
                opticalShader = null;
            }
        }
        return opticalShader;
    }

    private void clearRealBlur() {
        if (realBlur != null) {
            try {
                Method m = realBlur.getClass().getMethod("setVisible", boolean.class, boolean.class);
                m.invoke(realBlur, false, false);
            } catch (Throwable ignored) {}
            realBlur = null;
            realBlurOwner = null;
        }
    }

    private void ensureRealBlur() {
        try {
            Method getRoot = View.class.getMethod("getViewRootImpl");
            Object root = getRoot.invoke(host);
            if (root == null) return;
            if (realBlur != null && realBlurOwner == root) return;
            clearRealBlur();
            Method create = root.getClass().getMethod("createBackgroundBlurDrawable");
            Object d = create.invoke(root);
            if (d instanceof Drawable drawable) {
                drawable.setCallback(getCallback());
                realBlur = drawable;
                realBlurOwner = root;
                try {
                    drawable.getClass().getMethod("setVisible", boolean.class, boolean.class)
                            .invoke(drawable, true, false);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {
            realBlur = null;
            realBlurOwner = null;
        }
    }

    private void applyRealBlurProps() {
        if (realBlur == null) return;
        try {
            Class<?> cls = realBlur.getClass();
            cls.getMethod("setBlurRadius", int.class).invoke(realBlur, currentBlurPx);
            cls.getMethod("setCornerRadius", float.class).invoke(realBlur, currentRadius);
            cls.getMethod("setColor", int.class).invoke(realBlur, currentTintColor);
            try {
                cls.getMethod("setLiquidGlass", float.class, float.class, float.class, float.class)
                        .invoke(realBlur, currentRefractionPx, currentBevelPx, currentChroma, currentEdgePow);
            } catch (Throwable ignored) {}
        } catch (Throwable ignored) {}
    }

    private void dirty() {
        changed = true;
        if (client == GlassPolicy.SHADE) host.invalidate();
        else invalidateSelf();
    }

    @Override protected void onBoundsChange(Rect bounds) {
        super.onBoundsChange(bounds);
        changed = true;
        if (realBlur != null) {
            realBlur.setBounds(bounds);
            applyRealBlurProps();
        }
    }

    private void update(int w, int h) {
        changed = false;
        active = false;
        Context c = settings;
        float dp = c.getResources().getDisplayMetrics().density;
        isDark = (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        currentRadius = Math.min(Math.min(w, h) / 2f, dp * 28f);
        if (client == GlassPolicy.VOLUME
                && host.getBackground() instanceof android.graphics.drawable.GradientDrawable shape) {
            float sr = shape.getCornerRadius();
            if (sr > 0f) currentRadius = Math.min(Math.min(w, h) / 2f, sr);
        }
        rectF.set(0f, 0f, w, h);
        clip.reset();
        clip.addRoundRect(rectF, currentRadius, currentRadius, Path.Direction.CW);

        try {
            if (client == GlassPolicy.SHADE) {
                groupStyle = 0;
                int style = Settings.Secure.getInt(c.getContentResolver(), GlassPolicy.GROUP_STYLE, 0);
                if ((style == 1 || style == 2) && !c.getSystemService(PowerManager.class).isPowerSaveMode()
                        && Settings.Secure.getInt(c.getContentResolver(), "high_text_contrast_enabled", 0) == 0) {
                    cardColor = c.getColor(style == 2
                            ? (isDark ? android.R.color.system_accent1_200 : android.R.color.system_accent1_600)
                            : (isDark ? android.R.color.system_neutral1_300 : android.R.color.system_neutral1_600));
                    groupStyle = style;
                }
            }

            int enabled = Glass.read(c, 0);
            int intensity = Glass.read(c, 1);
            int blurPref = Glass.read(c, 2);
            int bendPref = Glass.read(c, 3);
            int tintPref = Glass.read(c, 4);
            int edgePref = Glass.read(c, 5);
            boolean powerSave = c.getSystemService(PowerManager.class).isPowerSaveMode();
            boolean highContrast = Settings.Secure.getInt(c.getContentResolver(),
                    "high_text_contrast_enabled", 0) == 1;
            boolean clientAllowed = client == GlassPolicy.STUDIO
                    || Settings.Secure.getInt(c.getContentResolver(), Glass.OPTIONS[client], 1) == 1;
            float strength = GlassPolicy.strength(enabled, intensity, clientAllowed, powerSave, highContrast);
            if (strength <= 0f) {
                clearRealBlur();
                return;
            }

            boolean lowRam = c.getSystemService(ActivityManager.class).isLowRamDevice();
            int quality = Settings.Secure.getInt(c.getContentResolver(), GlassPolicy.QUALITY, 2);
            int cap = GlassPolicy.blurLimit(quality, lowRam);
            float maxPx = dp * Math.max(30f, cap * 1.15f);
            currentBlurPx = lowRam ? 0 : Math.round(maxPx * strength * (0.35f + 0.65f * (blurPref / 100f)));

            // Warm neutral-tinted translucent glass base (matches Liquid Glass palette)
            int baseColor = c.getColor(isDark
                    ? android.R.color.system_neutral1_900
                    : android.R.color.system_neutral1_50);
            int baseAlpha = Math.round((isDark ? 112 : 144) * (0.45f + 0.55f * (tintPref / 100f)) * strength);
            baseAlpha = Math.max(40, Math.min(205, baseAlpha));
            currentTintColor = Color.argb(baseAlpha, Color.red(baseColor),
                    Color.green(baseColor), Color.blue(baseColor));

            // Lunaris-AOSP native SurfaceFlinger adaptive lens parameters
            float bevelDp = Math.max(6f, Math.min(28f, 10f + 18f * (bendPref / 100f)));
            currentBevelPx = bevelDp * dp;
            currentRefractionPx = lowRam ? 0f : (currentBevelPx * (0.45f + 0.90f * (bendPref / 100f)) * strength * 0.65f);
            currentChroma = Math.max(0.12f, Math.min(0.85f, (0.20f + 0.60f * (edgePref / 100f)) * strength));
            currentEdgePow = 2.25f;
            currentLightStrength = Math.max(0.28f, Math.min(1.0f, (0.38f + 0.62f * (edgePref / 100f)) * strength));
            currentRimAlpha = Math.max(0.18f, Math.min(0.68f, currentLightStrength * (isDark ? 0.56f : 0.68f)));

            if (!lowRam && currentBlurPx > 0) {
                ensureRealBlur();
                if (realBlur != null) {
                    realBlur.setBounds(getBounds());
                    applyRealBlurProps();
                }
            } else {
                clearRealBlur();
            }

            active = true;
        } catch (RuntimeException unsupported) {
            android.util.Log.w("PrismGlass", "Using frosted fallback", unsupported);
            active = false;
        }
    }

    public boolean ready(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty() || !canvas.isHardwareAccelerated()) return false;
        if (changed || (realBlur == null && currentBlurPx > 0 && host.isAttachedToWindow())) {
            update(bounds.width(), bounds.height());
        }
        return active;
    }

    @Override public void draw(Canvas canvas) {
        if (!ready(canvas)) return;
        Rect bounds = getBounds();
        float w = bounds.width();
        float h = bounds.height();
        float dp = settings.getResources().getDisplayMetrics().density;

        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        canvas.clipPath(clip);

        // 1. Real SurfaceFlinger cross-window blur layer (blurs wallpaper/apps behind window)
        if (realBlur != null) {
            realBlur.setBounds(0, 0, bounds.width(), bounds.height());
            realBlur.draw(canvas);
        } else {
            tintPaint.setColor(currentTintColor);
            canvas.drawRect(0f, 0f, w, h, tintPaint);
        }

        // 2. Optical AGSL liquid glass bevel + 131-deg key light + 120% opposite bounce + chroma fringe
        RuntimeShader shader = getOpticalShader();
        if (shader != null) {
            shader.setFloatUniform("uSize", w, h);
            shader.setFloatUniform("uRadius", currentRadius);
            shader.setFloatUniform("uBevel", currentBevelPx);
            shader.setFloatUniform("uLight", currentLightStrength);
            shader.setFloatUniform("uDark", isDark ? 1f : 0f);
            canvas.drawRect(0f, 0f, w, h, shaderPaint);
        } else {
            // Canvas fallback with dual-bounce specular rim
            int sheenTop = Color.argb(Math.round((isDark ? 56 : 112) * currentLightStrength), 255, 255, 255);
            int sheenMid = Color.argb(Math.round((isDark ? 10 : 28) * currentLightStrength), 255, 255, 255);
            int sheenBot = Color.argb(isDark ? 28 : 14, 0, 0, 0);
            tintPaint.setShader(new LinearGradient(0f, 0f, 0f, h,
                    new int[]{sheenTop, sheenMid, sheenBot}, new float[]{0f, 0.42f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0f, 0f, w, h, tintPaint);
            tintPaint.setShader(null);

            float stroke = Math.max(1.5f, dp * 1.4f);
            float half = stroke * 0.5f;
            int rimBright = Color.argb(Math.round(255 * currentRimAlpha), 255, 255, 255);
            int rimBounce = Color.argb(Math.round(255 * Math.min(0.88f, currentRimAlpha * 1.18f)), 245, 240, 232);
            int rimDim = Color.argb(Math.round(255 * currentRimAlpha * 0.14f), 255, 255, 255);
            rimPaint.setStrokeWidth(stroke);
            rimPaint.setShader(new LinearGradient(0f, 0f, w, h,
                    new int[]{rimBright, rimDim, rimBounce}, new float[]{0f, 0.5f, 1f},
                    Shader.TileMode.CLAMP));
            canvas.drawRoundRect(half, half, w - half, h - half, currentRadius, currentRadius, rimPaint);
            rimPaint.setShader(null);
        }

        canvas.restoreToCount(save);
    }

    @Override public void setAlpha(int alpha) {
        tintPaint.setAlpha(alpha);
        rimPaint.setAlpha(alpha);
        shaderPaint.setAlpha(alpha);
        if (realBlur != null) realBlur.setAlpha(alpha);
        invalidateSelf();
    }

    @Override public void setColorFilter(ColorFilter cf) {
        tintPaint.setColorFilter(cf);
        rimPaint.setColorFilter(cf);
        shaderPaint.setColorFilter(cf);
        if (realBlur != null) realBlur.setColorFilter(cf);
        invalidateSelf();
    }

    @Override @SuppressWarnings("deprecation") public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
