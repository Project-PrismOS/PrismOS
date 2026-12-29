package org.prismos.studio;

import android.app.AlertDialog;
import android.content.pm.LauncherApps;
import android.os.Bundle;
import android.os.Process;
import android.provider.Settings;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/** Store only non-default gains for personal launchable packages. */
public final class AppVolumeActivity extends Page {
    private static final String KEY = "prism_app_levels";
    private boolean controls;
    private final Map<String, Integer> levels = new TreeMap<>();
    private final Map<String, String> apps = new HashMap<>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        controls = getIntent().getBooleanExtra("show_app_controls", false);
        heading(controls ? R.string.app_controls : R.string.app_volume, this::finish);
        String value = Settings.Secure.getString(getContentResolver(), KEY);
        if (value != null) for (String pair : value.split(";")) {
            int pos = pair.indexOf('=');
            if (pos < 1) continue;
            try {
                int gain = Integer.parseInt(pair.substring(pos + 1));
                if (gain >= 0 && gain < 100) levels.put(pair.substring(0, pos), gain);
            } catch (NumberFormatException ignored) {}
        }
        worker.execute(() -> {
            Map<String, String> labels = new HashMap<>();
            try {
                for (var info : getSystemService(LauncherApps.class)
                        .getActivityList(null, Process.myUserHandle())) {
                    String pkg = info.getApplicationInfo().packageName;
                    CharSequence label = info.getLabel();
                    labels.putIfAbsent(pkg, label == null ? pkg : label.toString());
                }
            } catch (SecurityException unavailable) {
                labels.clear();
            }
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) return;
                apps.putAll(labels);
                render();
            });
        });
    }

    private void render() {
        heading(controls ? R.string.app_controls : R.string.app_volume, this::finish);
        var header = group();
        header.addView(label(getText(controls ? R.string.app_controls_help : R.string.volume_hint),
                14, secondary));
        if (apps.isEmpty()) header.addView(label(getText(R.string.no_personal_apps), 14, secondary));
        else header.addView(action(R.string.choose_audio_app, () ->
                AppControls.choose(this, apps, this::select)));
        if (controls) return;
        for (String pkg : levels.keySet()) {
            var box = group();
            var button = action(R.string.app_volume, () -> edit(pkg));
            button.setText(apps.getOrDefault(pkg, pkg) + " · " + levels.get(pkg) + "%");
            box.addView(button);
            box.addView(label(pkg, 13, secondary));
        }
        if (!levels.isEmpty()) body.addView(action(R.string.reset, () -> save(new TreeMap<>())));
    }

    private void select(String pkg) {
        if (controls) AppControls.open(this, apps.get(pkg), pkg, () -> edit(pkg));
        else edit(pkg);
    }

    private void edit(String pkg) {
        String[] options = new String[11];
        for (int i = 0; i < options.length; i++) options[i] = i * 10 + "%";
        new AlertDialog.Builder(this).setTitle(apps.getOrDefault(pkg, pkg))
                .setSingleChoiceItems(options, levels.getOrDefault(pkg, 100) / 10, (dialog, index) -> {
                    var updated = new TreeMap<>(levels);
                    if (index == 10) updated.remove(pkg);
                    else updated.put(pkg, index * 10);
                    dialog.dismiss();
                    save(updated);
                }).setNegativeButton(android.R.string.cancel, null).show();
    }

    private void save(Map<String, Integer> updated) {
        StringBuilder text = new StringBuilder();
        updated.forEach((pkg, gain) -> text.append(pkg).append('=').append(gain).append(';'));
        try {
            if (Settings.Secure.putString(getContentResolver(), KEY, text.toString())) {
                levels.clear();
                levels.putAll(updated);
                render();
                return;
            }
        } catch (IllegalArgumentException | SecurityException ignored) {}
        Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
