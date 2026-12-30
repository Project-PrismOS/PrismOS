package org.prismos.glass;

import android.content.Context;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.PowerManager;
import android.provider.Settings;

/** Apply only to a caller-owned background layer, never to foreground text or another window. */
@android.annotation.TargetApi(33)
public final class Glass {
    public static final String ENABLE = "prism_glass_enabled";
    public static final String INTENSITY = "prism_glass_intensity";
    public static final String BLUR = "prism_glass_blur";
    public static final String BEND = "prism_glass_refraction";
    public static final String TINT = "prism_glass_tint";
    public static final String EDGE = "prism_glass_edge";
    public static final String[] KEYS = {ENABLE, INTENSITY, BLUR, BEND, TINT, EDGE};
    // Water-clear bent-lens Liquid Glass defaults (low blur, high refraction, clear tint, crisp rim)
    public static final int[] DEFAULTS = {1, 96, 12, 100, 6, 95};

    // Signed distance to a rounded rectangle drives the lens and rim lighting.
    private static final String LENS =
        "uniform shader backdrop; uniform float2 size; uniform float radius;" +
        "uniform float bend; uniform float tint; uniform float light; uniform float shade;" +
        "half4 main(float2 p) {" +
        "  float2 c = p - size * 0.5;" +
        "  float2 q = abs(c) - size * 0.5 + radius;" +
        "  float d = min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - radius;" +
        "  float rim = smoothstep(-radius, 0.0, d);" +
        "  float2 uv = p - c / max(length(c), 1.0) * bend * rim;" +
        "  half3 col = backdrop.eval(uv).rgb;" +
        "  col = mix(col, half3(shade), half(tint));" +
        "  col += half3(light * smoothstep(-2.5, 0.0, d));" +
        "  return half4(col, 1.0);" +
        "}";

    private final RuntimeShader shader = new RuntimeShader(LENS);

    public static final String[] OPTIONS = {GlassPolicy.QUALITY, GlassPolicy.SETTINGS_ENABLED,
            GlassPolicy.DOCK_ENABLED, GlassPolicy.FOLDERS_ENABLED, GlassPolicy.PANEL_ENABLED,
            GlassPolicy.SHADE_ENABLED, GlassPolicy.VOLUME_ENABLED};

    public static int read(Context c, int i) {
        int value = Settings.Secure.getInt(c.getContentResolver(), KEYS[i], DEFAULTS[i]);
        return Math.max(0, Math.min(i == 0 ? 1 : 100, value));
    }

    /** Null asks the caller to draw its accessible opaque material. */
    public RenderEffect effect(Context c, int w, int h, float radius, boolean dark) {
        return effect(c, w, h, radius, dark, -1, 0);
    }

    /** Studio can preview one slider locally without flooding SettingsProvider with writes. */
    public RenderEffect effect(Context c, int w, int h, float radius, boolean dark,
            int previewKey, int previewValue) {
        return effect(c, w, h, radius, dark, previewKey, previewValue, GlassPolicy.STUDIO);
    }

    RenderEffect effect(Context c, int w, int h, float radius, boolean dark,
            int previewKey, int previewValue, int client) {
        if (w <= 0 || h <= 0 || radius <= 0) return null;
        android.content.ContentResolver resolver = c.getContentResolver();
        boolean allowed = client == GlassPolicy.STUDIO ||
                Settings.Secure.getInt(resolver, OPTIONS[client], 1) == 1;
        int[] values = new int[KEYS.length];
        for (int i = 1; i < values.length; i++) {
            values[i] = i == previewKey ? Math.max(0, Math.min(100, previewValue)) : read(c, i);
        }
        float amount = GlassPolicy.strength(read(c, 0), values[1], allowed,
                c.getSystemService(PowerManager.class).isPowerSaveMode(),
                Settings.Secure.getInt(resolver, "high_text_contrast_enabled", 0) == 1);
        if (amount == 0) return null;
        float r = Math.min(Math.min(w, h) / 2f, radius);
        shader.setFloatUniform("size", (float) w, (float) h);
        shader.setFloatUniform("radius", r);
        shader.setFloatUniform("bend", r * amount * values[3] / 100f);
        shader.setFloatUniform("tint", amount * values[4] / 100f);
        shader.setFloatUniform("light", amount * values[5] / 100f);
        shader.setFloatUniform("shade", dark ? 0.05f : 1f);
        RenderEffect lens = RenderEffect.createRuntimeShaderEffect(shader, "backdrop");
        int cap = GlassPolicy.blurLimit(Settings.Secure.getInt(resolver, GlassPolicy.QUALITY, 1),
                c.getSystemService(android.app.ActivityManager.class).isLowRamDevice());
        float blur = Math.min(cap, r * amount * values[2] / 100f);
        if (blur < 0.5f) return lens;
        return RenderEffect.createChainEffect(lens,
                RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.CLAMP));
    }
}
