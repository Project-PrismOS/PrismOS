package org.prismos.studio;

import android.app.AlertDialog;
import android.app.GameManager;
import android.app.GameModeConfiguration;
import android.app.GameModeInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.LauncherApps;
import android.os.Bundle;
import android.os.Process;
import android.view.Display;
import android.widget.LinearLayout;
import android.widget.Toast;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import org.prismos.controls.GameRates;

/** Only personal, launchable games. Android owns mode persistence and enforcement. */
public final class GameActivity extends Page {
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private GameManager games;
    private int generation;

    private record Entry(String pkg, String name, GameModeInfo info) {}

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        games = getSystemService(GameManager.class);
    }

    @Override protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        heading(R.string.games, this::finish);
        int request = ++generation;
        var note = group();
        note.addView(label(getText(R.string.game_hint), 15, secondary));
        var status = label(getText(R.string.loading_games), 16, ink);
        note.addView(status);
        worker.execute(() -> {
            List<Entry> result = new ArrayList<>();
            HashSet<String> seen = new HashSet<>();
            try {
                if (games == null) throw new UnsupportedOperationException();
                for (var launcher : getSystemService(LauncherApps.class)
                        .getActivityList(null, Process.myUserHandle())) {
                    ApplicationInfo app = launcher.getApplicationInfo();
                    if (!seen.add(app.packageName) || app.category != ApplicationInfo.CATEGORY_GAME) continue;
                    GameModeInfo info = games.getGameModeInfo(app.packageName);
                    if (info != null && info.getAvailableGameModes().length > 0) {
                        result.add(new Entry(app.packageName, launcher.getLabel().toString(), info));
                    }
                }
                Collator order = Collator.getInstance();
                result.sort((left, right) -> order.compare(left.name, right.name));
            } catch (SecurityException | UnsupportedOperationException | IllegalStateException e) {
                runOnUiThread(() -> status.setText(R.string.game_unavailable));
                return;
            }
            runOnUiThread(() -> {
                if (generation != request || isDestroyed() || isFinishing()) return;
                if (result.isEmpty()) status.setText(R.string.no_games);
                else note.removeView(status);
                for (Entry entry : result) showGame(entry);
            });
        });
    }

    private int title(int mode) {
        return switch (mode) {
            case GameManager.GAME_MODE_STANDARD -> R.string.game_standard;
            case GameManager.GAME_MODE_PERFORMANCE -> R.string.game_performance;
            case GameManager.GAME_MODE_BATTERY -> R.string.game_battery;
            case GameManager.GAME_MODE_CUSTOM -> R.string.game_custom;
            default -> 0;
        };
    }

    private void showGame(Entry entry) {
        LinearLayout panel = group();
        panel.addView(label(entry.name, 19, ink));
        panel.addView(label(entry.pkg, 13, secondary));
        int[] modes = Arrays.stream(entry.info.getAvailableGameModes())
                .filter(m -> title(m) != 0).distinct().toArray();
        int active = entry.info.getActiveGameMode();
        if (modes.length == 0) return;
        var button = action(title(active) == 0 ? R.string.game_choose : title(active), () -> {
            String[] names = Arrays.stream(modes).mapToObj(m -> getString(title(m))).toArray(String[]::new);
            new AlertDialog.Builder(this).setTitle(entry.name).setItems(names,
                    (d, i) -> apply(entry.pkg, modes[i], null)).show();
        });
        button.setEnabled(modes.length > 1);
        panel.addView(button);
        if (active != GameManager.GAME_MODE_CUSTOM) return;
        var config = entry.info.getGameModeConfiguration(active);
        if (entry.info.isDownscalingAllowed()) {
            int[] sizes = {100, 90, 80, 70, 60, 50};
            int current = config == null ? 0 : Math.round(100 * config.getScalingFactor());
            offer(panel, entry, R.string.game_scale, current <= 0 ? 100 : current, sizes, true);
        }
        if (entry.info.isFpsOverrideAllowed() && getDisplay() != null) {
            Display.Mode[] supported = getDisplay().getSupportedModes();
            float[] rates = new float[supported.length];
            for (int i = 0; i < rates.length; i++) rates[i] = supported[i].getRefreshRate();
            int[] limits = GameRates.limits(rates);
            if (limits.length > 1) offer(panel, entry, R.string.game_cap,
                    config == null ? 0 : config.getFpsOverride(), limits, false);
        }
    }

    private String format(int n, boolean size) {
        return n <= 0 ? getString(R.string.game_none) : n + (size ? "%" : " fps");
    }

    private void offer(LinearLayout panel, Entry entry, int label, int current, int[] options,
            boolean size) {
        var button = action(label, () -> {
            String[] choices = Arrays.stream(options).mapToObj(n -> format(n, size)).toArray(String[]::new);
            new AlertDialog.Builder(this).setTitle(label).setItems(choices, (d, i) -> {
                var old = entry.info.getGameModeConfiguration(GameManager.GAME_MODE_CUSTOM);
                var builder = old == null ? new GameModeConfiguration.Builder().setScalingFactor(1f)
                        : new GameModeConfiguration.Builder(old);
                if (size) builder.setScalingFactor(options[i] / 100f);
                else builder.setFpsOverride(options[i]);
                apply(entry.pkg, GameManager.GAME_MODE_CUSTOM, builder.build());
            }).show();
        });
        button.setText(getString(label) + " · " + format(current, size));
        panel.addView(button);
    }

    private void apply(String pkg, int mode, GameModeConfiguration change) {
        heading(R.string.games, this::finish);
        worker.execute(() -> {
            boolean ok = false;
            try {
                GameModeInfo before = games.getGameModeInfo(pkg);
                if (before != null && Arrays.stream(before.getAvailableGameModes()).anyMatch(m -> m == mode)) {
                    if (change == null) games.setGameMode(pkg, mode);
                    else if (before.getActiveGameMode() == mode) {
                        games.updateCustomGameModeConfiguration(pkg, change);
                    }
                    GameModeInfo after = games.getGameModeInfo(pkg);
                    ok = after != null && after.getActiveGameMode() == mode
                            && (change == null || change.equals(after.getGameModeConfiguration(mode)));
                }
            } catch (SecurityException | IllegalArgumentException | IllegalStateException
                    | UnsupportedOperationException unavailable) {
                // The game may have been removed, or the platform may disallow this mode.
            }
            boolean saved = ok;
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) return;
                if (!saved) Toast.makeText(this, R.string.game_unavailable, Toast.LENGTH_SHORT).show();
                load();
            });
        });
    }

    @Override protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
