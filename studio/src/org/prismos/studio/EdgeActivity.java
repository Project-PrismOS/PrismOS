package org.prismos.studio;

import android.app.AlertDialog;
import android.app.StatusBarManager;
import android.content.*;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.database.Cursor;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.os.Process;
import android.provider.OpenableColumns;
import android.view.*;
import android.widget.*;
import java.text.Collator;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.prismos.controls.Shelf;
import org.prismos.controls.EdgeSwipe;
import android.provider.Settings;

public final class EdgeActivity extends Page {
    private static final String APPS = "apps", FILES = "files", LEFT = "left";
    private static final int PICK = 1, READ = Intent.FLAG_GRANT_READ_URI_PERMISSION;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private LauncherApps launcher;
    private int generation;

    static Intent intent(Context c) {
        return new Intent(c, EdgeActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("edgego", MODE_PRIVATE);
        launcher = getSystemService(LauncherApps.class);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        setFinishOnTouchOutside(true);
        position();
    }

    private void position() {
        Window w = getWindow();
        int width = getWindowManager().getCurrentWindowMetrics().getBounds().width();
        w.setLayout(Math.min(dp(340), width - Math.min(dp(40), width / 8)), -1);
        w.setGravity(prefs.getBoolean(LEFT, false) ? Gravity.LEFT : Gravity.RIGHT);
    }

    @Override protected void onResume() {
        super.onResume();
        render();
    }

    @Override protected void onDestroy() {
        generation++;
        worker.shutdownNow();
        super.onDestroy();
    }

    private List<String> read(String section) {
        return Shelf.read(prefs.getString(section, ""));
    }

    private void save(String section, List<String> items) {
        prefs.edit().putString(section, String.join("\n", items)).apply();
    }

    private void notifyUser(int text) {
        Toast.makeText(this, getString(text, Shelf.LIMIT), Toast.LENGTH_SHORT).show();
    }

    private LinearLayout section(int title) {
        LinearLayout box = group();
        TextView heading = label(getText(title), 18, ink);
        heading.setAccessibilityHeading(true);
        box.addView(heading);
        return box;
    }

    private void render() {
        int token = ++generation;
        body.removeAllViews();
        body.addView(action(R.string.close_edge, this::finish));
        LinearLayout parked = section(R.string.minimized);
        parked.setVisibility(View.GONE);
        worker.execute(() -> loadTasks(parked, token));
        LinearLayout apps = section(R.string.favorites);
        apps.addView(action(R.string.pick_apps, this::chooseApps));
        List<String> saved = read(APPS);
        worker.execute(() -> {
            List<AppEntry> entries = new ArrayList<>();
            for (String key : saved) {
                ComponentName id = ComponentName.unflattenFromString(key);
                if (id == null) continue;
                for (AppEntry app : available(id.getPackageName())) {
                    if (app.id.equals(id)) entries.add(app);
                }
            }
            runOnUiThread(() -> {
                if (token != generation) return;
                for (AppEntry app : entries) {
                    TextView row = action(R.string.edgego, () -> launch(app.id));
                    row.setText(app.label);
                    apps.addView(row, apps.getChildCount() - 1);
                }
            });
        });
        LinearLayout files = section(R.string.file_dock);
        files.addView(label(getText(R.string.file_hint), 14, secondary));
        Map<Uri, String> names = new LinkedHashMap<>();
        TextView share = action(R.string.share_files, () -> selectFiles(names));
        share.setVisibility(View.GONE);
        for (String key : read(FILES)) addFileRow(files, Uri.parse(key), token, names, share);
        files.addView(share);
        files.addView(action(R.string.pick_files, this::pickFiles));
        LinearLayout options = group();
        Switch side = new Switch(this);
        side.setText(R.string.edge_side);
        side.setMinHeight(dp(52));
        side.setChecked(prefs.getBoolean(LEFT, false));
        Switch gesture = new Switch(this);
        gesture.setText(R.string.edge_swipe);
        gesture.setMinHeight(dp(52));
        gesture.setChecked(Settings.Secure.getInt(getContentResolver(), EdgeSwipe.SETTING, EdgeSwipe.DEFAULT) != 0);
        gesture.setOnClickListener(v -> {
            if (!saveGesture(gesture.isChecked(), side.isChecked())) gesture.toggle();
        });
        side.setOnClickListener(v -> {
            boolean on = side.isChecked();
            if (gesture.isChecked() && !saveGesture(true, on)) {
                side.toggle();
                return;
            }
            prefs.edit().putBoolean(LEFT, on).apply();
            getWindow().setGravity(on ? Gravity.LEFT : Gravity.RIGHT);
        });
        options.addView(side);
        options.addView(gesture);
        options.addView(label(getText(R.string.edge_swipe_hint), 14, secondary));
        options.addView(action(R.string.edge_tile, this::requestTile));
    }

    private record AppEntry(ComponentName id, String label) {}

    private List<AppEntry> available(String pkg) {
        List<AppEntry> result = new ArrayList<>();
        try {
            for (LauncherActivityInfo info : launcher.getActivityList(pkg, Process.myUserHandle())) {
                result.add(new AppEntry(info.getComponentName(), info.getLabel().toString()));
            }
        } catch (SecurityException | IllegalStateException unavailable) {
            // A package may disappear while the panel is open.
        }
        return result;
    }

    private Bundle taskCall(String method, String key) {
        try {
            var home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
                    .resolveActivity(getPackageManager());
            if (home == null) return Bundle.EMPTY;
            String authority = home.getPackageName() + ".prism.minimized";
            var provider = getPackageManager().resolveContentProvider(authority, 0);
            if (provider == null || !home.getPackageName().equals(provider.packageName)
                    || (provider.applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0) return Bundle.EMPTY;
            Bundle reply = getContentResolver().call(authority, method, key, null);
            return reply == null ? Bundle.EMPTY : reply;
        } catch (IllegalArgumentException | SecurityException | IllegalStateException unavailable) {
            return Bundle.EMPTY;
        }
    }

    private void loadTasks(LinearLayout panel, int token) {
        List<String> keys = taskCall("list", null).getStringArrayList("tasks");
        if (keys == null) return;
        for (String key : keys) {
            int split = key.indexOf(':');
            if (split < 1) continue;
            var entries = available(key.substring(split + 1));
            if (entries.isEmpty()) continue;
            String name = entries.get(0).label;
            runOnUiThread(() -> {
                if (token != generation) return;
                panel.setVisibility(View.VISIBLE);
                TextView row = action(R.string.minimized, () -> changeTask("restore", key));
                row.setText(name);
                row.setOnLongClickListener(v -> {
                    new AlertDialog.Builder(this).setTitle(name)
                            .setPositiveButton(R.string.dock_remove, (d, i) -> changeTask("remove", key))
                            .setNegativeButton(android.R.string.cancel, null).show();
                    return true;
                });
                panel.addView(row);
            });
        }
    }

    private void changeTask(String action, String key) {
        int token = ++generation;
        worker.execute(() -> {
            boolean done = taskCall(action, key).getBoolean("done");
            runOnUiThread(() -> {
                if (token != generation || isFinishing()) return;
                if (done && action.equals("restore")) finish();
                else {
                    if (!done) notifyUser(R.string.app_missing);
                    render();
                }
            });
        });
    }

    private void chooseApps() {
        int token = generation;
        worker.execute(() -> {
            List<AppEntry> apps = available(null);
            Collator collator = Collator.getInstance();
            apps.sort((a, b) -> collator.compare(a.label, b.label));
            runOnUiThread(() -> {
                if (token != generation || isFinishing() || isDestroyed()) return;
                List<String> selected = read(APPS);
                Set<String> installed = new HashSet<>();
                String[] labels = new String[apps.size()];
                boolean[] checked = new boolean[apps.size()];
                for (int i = 0; i < apps.size(); i++) {
                    AppEntry app = apps.get(i);
                    String key = app.id.flattenToString();
                    installed.add(key);
                    labels[i] = app.label;
                    checked[i] = selected.contains(key);
                }
                selected.retainAll(installed);
                new AlertDialog.Builder(this).setTitle(R.string.pick_apps)
                        .setMultiChoiceItems(labels, checked, (dialog, i, on) -> {
                            String key = apps.get(i).id.flattenToString();
                            if (!on) selected.remove(key);
                            else if (!Shelf.add(selected, key)) {
                                ((AlertDialog) dialog).getListView().setItemChecked(i, false);
                                notifyUser(R.string.dock_limit);
                            }
                        }).setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                            save(APPS, selected);
                            render();
                        }).show();
            });
        });
    }

    private void launch(ComponentName id) {
        try {
            launcher.startMainActivity(id, Process.myUserHandle(), null, null);
            finish();
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            notifyUser(R.string.app_missing);
        }
    }

    private void pickFiles() {
        Intent picker = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("*/*")
                .addCategory(Intent.CATEGORY_OPENABLE)
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                .addFlags(READ | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(picker, PICK);
        } catch (ActivityNotFoundException unavailable) {
            notifyUser(R.string.app_missing);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK || result != RESULT_OK || data == null) return;
        List<String> files = read(FILES);
        ClipData clip = data.getClipData();
        for (int i = 0; i < (clip == null ? 1 : clip.getItemCount()); i++) {
            Uri uri = clip == null ? data.getData() : clip.getItemAt(i).getUri();
            if (uri == null || !"content".equals(uri.getScheme())) continue;
            String key = uri.toString();
            if (files.contains(key)) continue;
            if (!Shelf.add(files, key)) {
                notifyUser(R.string.dock_limit);
                break;
            }
            try {
                getContentResolver().takePersistableUriPermission(uri, READ);
            } catch (SecurityException | IllegalArgumentException denied) {
                files.remove(key);
                notifyUser(R.string.grant_failed);
            }
        }
        save(FILES, files);
    }

    private void addFileRow(LinearLayout box, Uri uri, int token,
            Map<Uri, String> names, TextView share) {
        TextView row = action(R.string.file_missing, () -> fileMenu(uri, null, null));
        row.setMaxLines(2);
        box.addView(row);
        worker.execute(() -> {
            String[] columns = {OpenableColumns.DISPLAY_NAME};
            try (Cursor c = getContentResolver().query(uri, columns, null, null, null)) {
                if (c == null || !c.moveToFirst()) return;
                String name = c.getString(0);
                if (name == null || name.isBlank()) return;
                String type = Objects.requireNonNullElse(getContentResolver().getType(uri), "*/*");
                runOnUiThread(() -> {
                    if (token != generation) return;
                    names.put(uri, name);
                    if (names.size() > 1) share.setVisibility(View.VISIBLE);
                    row.setText(name);
                    row.setOnClickListener(v -> fileMenu(uri, name, type));
                    row.setOnLongClickListener(v -> v.startDragAndDrop(
                            clip(uri, name, type), new View.DragShadowBuilder(v), null,
                            View.DRAG_FLAG_GLOBAL | View.DRAG_FLAG_GLOBAL_URI_READ));
                });
            } catch (RuntimeException providerUnavailable) {
                // Even an offline or revoked document must remain removable.
            }
        });
    }

    private void selectFiles(Map<Uri, String> names) {
        // Freeze the selection order while slower document providers finish loading.
        List<Uri> uris = new ArrayList<>(names.keySet());
        String[] labels = names.values().toArray(new String[0]);
        boolean[] checked = new boolean[uris.size()];
        var picker = new AlertDialog.Builder(this).setTitle(R.string.share_files)
                .setMultiChoiceItems(labels, checked, (dialog, index, on) -> {
                    checked[index] = on;
                    int count = 0;
                    for (boolean selected : checked) if (selected) count++;
                    ((AlertDialog) dialog).getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(count > 0);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.dock_share, (dialog, button) -> {
                    ArrayList<Uri> selected = new ArrayList<>();
                    for (int i = 0; i < checked.length; i++) {
                        if (checked[i]) selected.add(uris.get(i));
                    }
                    if (selected.isEmpty()) return;
                    ClipData grant = ClipData.newRawUri(getText(R.string.file_dock), selected.get(0));
                    for (int i = 1; i < selected.size(); i++) grant.addItem(new ClipData.Item(selected.get(i)));
                    Intent send = selected.size() == 1
                            ? new Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, selected.get(0))
                            : new Intent(Intent.ACTION_SEND_MULTIPLE)
                                    .putParcelableArrayListExtra(Intent.EXTRA_STREAM, selected);
                    send.setType("*/*").setClipData(grant);
                    choose(send);
                }).show();
        picker.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
    }

    private ClipData clip(Uri uri, String name, String type) {
        return new ClipData(name, new String[]{type}, new ClipData.Item(uri));
    }

    private void fileMenu(Uri uri, String name, String type) {
        AlertDialog.Builder menu = new AlertDialog.Builder(this)
                .setTitle(name == null ? getText(R.string.file_missing) : name)
                .setNegativeButton(R.string.dock_remove, (d, which) -> {
                    List<String> files = read(FILES);
                    files.remove(uri.toString());
                    save(FILES, files);
                    try {
                        getContentResolver().releasePersistableUriPermission(uri, READ);
                    } catch (SecurityException | IllegalArgumentException revoked) {
                        // The provider has already revoked access.
                    }
                    render();
                });
        if (name != null) {
            menu.setPositiveButton(R.string.dock_open, (d, w) -> send(uri, name, type, false));
            menu.setNeutralButton(R.string.dock_share, (d, w) -> send(uri, name, type, true));
        }
        menu.show();
    }

    private void send(Uri uri, String name, String type, boolean share) {
        Intent intent = share
                ? new Intent(Intent.ACTION_SEND).setType(type).putExtra(Intent.EXTRA_STREAM, uri)
                : new Intent(Intent.ACTION_VIEW).setDataAndType(uri, type);
        intent.setClipData(clip(uri, name, type));
        choose(intent);
    }

    private void choose(Intent intent) {
        intent.addFlags(READ);
        try {
            startActivity(Intent.createChooser(intent, null));
        } catch (ActivityNotFoundException | SecurityException missing) {
            notifyUser(R.string.file_missing);
        }
    }

    private boolean saveGesture(boolean enabled, boolean left) {
        int value = enabled ? (left ? EdgeSwipe.LEFT : EdgeSwipe.RIGHT) : EdgeSwipe.OFF;
        try {
            if (Settings.Secure.putInt(getContentResolver(), EdgeSwipe.SETTING, value)) return true;
        } catch (SecurityException denied) {
            // Keep the switch consistent with the stored value.
        }
        notifyUser(R.string.save_failed);
        return false;
    }

    private void requestTile() {
        StatusBarManager bar = getSystemService(StatusBarManager.class);
        if (bar == null) { notifyUser(R.string.edge_tile_error); return; }
        try {
            bar.requestAddTileService(new ComponentName(this, EdgeTile.class), getText(R.string.edgego),
                    Icon.createWithResource(this, R.drawable.ic_edgego), getMainExecutor(), result -> {
                        if (result != StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED
                                && result != StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED
                                && result != StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED)
                            notifyUser(R.string.edge_tile_error);
                    });
        } catch (SecurityException | IllegalStateException unsupported) {
            notifyUser(R.string.edge_tile_error);
        }
    }
}
