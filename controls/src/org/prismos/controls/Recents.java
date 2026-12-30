/*
 * Copyright (C) 2017 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.prismos.controls;

/**
 * Stacked layout ported from Project Infinity X Launcher3 (branch 17).
 * https://gitea.com/projectInfinity-x/packages_apps_Launcher3/commit/5a1e81993e4bb481a207b1431fd38670b5e71367
 * Adapted RecentsView.doScrollScale, applyIOSStyle and getStackDismissReflowTarget
 * for Lineage Quickstep and the Prism Studio preview. All distances are in pixels.
 */
public final class Recents {
    private Recents() {}
    public static final String STYLE = "prism_recents_style";
    public static final String STRENGTH = "prism_recents_strength";
    public static final String SIZE = "prism_recents_size";
    public static final String SCREENSHOT = "prism_recents_screenshot";
    public static final String CLEAR_ALL = "prism_recents_clear_all";
    public static final String MEMINFO = "prism_recents_meminfo";

    public static final int STOCK = 0, STACK = 1;
    private static final float STACK_STYLE_FULLSCREEN_PROGRESS = 0.35f;

    public static int style(int raw) {
        return raw == STACK ? STACK : STOCK;
    }

    public static float strength(int percent) {
        return Math.max(40, Math.min(100, percent)) / 100f;
    }

    public static float stackProgress(float fullscreenProgress) {
        return Math.max(0f, Math.min(1f, 1f - fullscreenProgress / STACK_STYLE_FULLSCREEN_PROGRESS));
    }

    private static float getStackStyleTranslation(float dist, float childSize, float overlapFactor) {
        float absDist = Math.abs(dist);
        float stapleDistance = childSize * 0.1f;
        if (dist >= 0 || absDist <= stapleDistance) {
            return 0f;
        }
        float excess = absDist - stapleDistance;
        float squish = Math.min(excess, (float) (Math.log10(1 + excess) * 45f));
        float pullBack = absDist - (stapleDistance + squish);
        return pullBack * overlapFactor;
    }

    public static float getStackDismissReflowTarget(float currentDist, float childSize,
            float reflowTarget, float overlapFactor) {
        if (childSize <= 0f || overlapFactor <= 0f) return reflowTarget;
        float currentStackOffset = getStackStyleTranslation(currentDist, childSize, overlapFactor);
        float targetStackOffset = getStackStyleTranslation(
                currentDist + reflowTarget, childSize, overlapFactor);
        return reflowTarget + targetStackOffset - currentStackOffset;
    }

    /** Reused for every card during a scroll. Each call replaces all four outputs. */
    public static final class Stack {
        public float translation, scale, z, tint;

        public void applyIOSStyle(float dist, float childSize, float scrollDelta, float scaleArea,
                float overlapFactor, int size) {
            translation = z = tint = 0f;
            scale = 1f;
            if (childSize <= 0f || scaleArea <= 0f || overlapFactor <= 0f) return;
            float baseScale = 1f - 0.15f * Math.min(1f, Math.abs(scrollDelta) / scaleArea);
            float sizeFactor = Math.max(85, Math.min(100, size)) / 100f;
            scale = 1f + (baseScale * sizeFactor - 1f) * overlapFactor;
            float stapleDistance = childSize * 0.1f;
            if (dist >= -stapleDistance) return;

            float excess = Math.abs(dist) - stapleDistance;
            translation = getStackStyleTranslation(dist, childSize, overlapFactor);
            z = -(excess / childSize) * 24f * overlapFactor;
            float depthProgress = Math.min(1f, excess / (childSize * 1.5f));
            tint = 0.3f * depthProgress * overlapFactor;
            float stackScaleFactor = 1f - (depthProgress * 0.15f);
            scale *= 1f - (1f - stackScaleFactor) * overlapFactor;
        }
    }
}
