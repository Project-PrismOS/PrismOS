package org.prismos.glass;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.media.AudioManager;
import android.os.UserManager;
import android.view.View;
import android.view.MotionEvent;
import android.widget.SeekBar;

/** Local music stream only. Android retains route, safe-volume and volume-policy enforcement. */
public final class MediaVolumeSlider extends SeekBar {
    private static final int STREAM = AudioManager.STREAM_MUSIC;
    private final AudioManager audio;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path speaker = new Path();
    private final Runnable refresh = this::readLevel;
    private boolean listening;
    private boolean dragging;
    private boolean interactive;
    private boolean visible;
    private boolean vertical;
    private final Path outline = new Path();

    public void setVerticalTrack(boolean enabled) {
        if (vertical == enabled) return;
        vertical = enabled;
        invalidate();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (!vertical) return super.onTouchEvent(event);
        if (!isEnabled() || getHeight() <= 0) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dragging = true;
                getParent().requestDisallowInterceptTouchEvent(true);
                setPressed(true);
                break;
            case MotionEvent.ACTION_MOVE:
                if (!dragging) return false;
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (event.getActionMasked() == MotionEvent.ACTION_UP) performClick();
                setPressed(false);
                dragging = false;
                scheduleRead();
                return true;
            default:
                return true;
        }
        float fraction = Math.max(0f, Math.min(1f, 1f - event.getY() / getHeight()));
        setProgress(getMin() + Math.round(fraction * (getMax() - getMin())));
        return true;
    }


    public void setInteractive(boolean active) {
        if (interactive == active) return;
        interactive = active;
        updateListening();
    }

    private final BroadcastReceiver changes = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            // Ignore broadcast values. Volume, range and mute can change with the route.
            if (!dragging) scheduleRead();
        }
    };

    public MediaVolumeSlider(Context context) {
        super(context);
        audio = context.getSystemService(AudioManager.class);
        setEnabled(false);
        setProgressDrawable(null);
        setThumb(null);
        setBackground(null);
        setPadding(0, 0, 0, 0);
        setMinimumHeight(Math.round(48 * getResources().getDisplayMetrics().density));
        speaker.moveTo(-10, -4);
        speaker.lineTo(-6, -4);
        speaker.lineTo(0, -9);
        speaker.lineTo(0, 9);
        speaker.lineTo(-6, 4);
        speaker.lineTo(-10, 4);
        speaker.close();
        setOnSeekBarChangeListener(new OnSeekBarChangeListener() {
            @Override public void onStartTrackingTouch(SeekBar bar) { dragging = true; }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                dragging = false;
                scheduleRead();
            }
            @Override public void onProgressChanged(SeekBar bar, int level, boolean user) {
                invalidate();
                if ((!user && !(vertical && dragging)) || !isEnabled()) return;
                try {
                    audio.setStreamVolume(STREAM, level, 0);
                } catch (SecurityException | IllegalArgumentException restricted) {
                    dragging = false;
                }
                if (!dragging) scheduleRead();
            }
        });
    }

    private void scheduleRead() {
        removeCallbacks(refresh);
        postOnAnimation(refresh);
    }

    private void readLevel() {
        if (!listening || dragging || audio == null) return;
        try {
            UserManager users = getContext().getSystemService(UserManager.class);
            int low = audio.getStreamMinVolume(STREAM);
            int high = audio.getStreamMaxVolume(STREAM);
            setMax(high);
            setMin(low);
            setProgress(audio.getStreamVolume(STREAM));
            setEnabled(interactive && high > low && !audio.isVolumeFixed()
                    && !users.hasUserRestriction(UserManager.DISALLOW_ADJUST_VOLUME));
        } catch (SecurityException | IllegalArgumentException unavailable) {
            setEnabled(false);
        }
    }

    @Override public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        this.visible = visible;
        updateListening();
    }

    private void updateListening() {
        if (!visible || !interactive || audio == null) {
            stop();
        } else if (!listening) {
            IntentFilter filter = new IntentFilter("android.media.VOLUME_CHANGED_ACTION");
            filter.addAction("android.media.STREAM_DEVICES_CHANGED_ACTION");
            filter.addAction("android.media.STREAM_MUTE_CHANGED_ACTION");
            getContext().registerReceiver(changes, filter, Context.RECEIVER_NOT_EXPORTED);
            listening = true;
            readLevel();
        }
    }

    private void stop() {
        if (listening) getContext().unregisterReceiver(changes);
        setEnabled(false);
        listening = false;
        dragging = false;
        removeCallbacks(refresh);
    }

    @Override protected void onDetachedFromWindow() {
        visible = false;
        stop();
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        float radius = h / 2f;
        if ((!vertical && w < h) || w <= 0 || h <= 0) return;
        float fraction = (getProgress() - getMin()) / (float) Math.max(1, getMax() - getMin());
        boolean covered = fraction > 0.20f;
        int fill = 0xF5FFFFFF;
        int track = 0x28FFFFFF;
        int rim = 0x55FFFFFF;
        c.save();
        paint.setStyle(Paint.Style.FILL);
        if (vertical) {
            radius = w / 2f;
            outline.rewind();
            outline.addRoundRect(0, 0, w, h, radius, radius, Path.Direction.CW);
            c.clipPath(outline);
            paint.setColor(track);
            c.drawRect(0, 0, w, h, paint);
            paint.setColor(fill);
            c.drawRect(0, h * (1 - fraction), w, h, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, getResources().getDisplayMetrics().density));
            paint.setColor(rim);
            c.drawRoundRect(0.5f, 0.5f, w - 0.5f, h - 0.5f, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
            c.translate(radius, h - radius);
            paint.setColor(covered ? 0xFF2F6BFF : 0xEEFFFFFF);
        } else {
            if (getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) c.scale(-1, 1, w / 2f, radius);
            paint.setColor(track);
            c.drawRoundRect(0, 0, w, h, radius, radius, paint);
            float edge = h + (w - h) * fraction;
            paint.setColor(fill);
            c.drawRoundRect(0, 0, edge, h, radius, radius, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, getResources().getDisplayMetrics().density));
            paint.setColor(rim);
            c.drawRoundRect(0.5f, 0.5f, w - 0.5f, h - 0.5f, radius, radius, paint);
            paint.setStyle(Paint.Style.FILL);
            c.translate(radius, radius);
            paint.setColor(covered ? 0xFF2F6BFF : 0xEEFFFFFF);
        }
        float scale = (vertical ? w : h) / 48f;
        c.scale(scale, scale);
        c.drawPath(speaker, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(2);
        if (fraction > 0) {
            c.drawArc(-5, -6, 6, 6, -50, 100, false, paint);
            if (fraction > .5f) c.drawArc(-9, -10, 10, 10, -50, 100, false, paint);
        } else {
            c.drawLine(4, -3, 10, 3, paint);
            c.drawLine(4, 3, 10, -3, paint);
        }
        c.restore();
    }
}
