package org.prismos.studio;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import org.prismos.controls.Search;
import java.text.Collator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/** Shares the current user's launchable packages with the volume picker. */
final class AppControls {
    private AppControls() {}

    static Intent intent(Page host) {
        return new Intent(host, AppVolumeActivity.class).putExtra("show_app_controls", true);
    }

    static void choose(Page host, Map<String, String> apps, Consumer<String> select) {
        LinearLayout body = host.column();
        EditText query = new EditText(host);
        query.setHint(R.string.app_search);
        query.setSingleLine(true);
        query.setImeOptions(EditorInfo.IME_ACTION_DONE);
        query.setMinHeight(host.dp(48));
        int inset = host.dp(20);
        query.setPaddingRelative(inset, 0, inset, 0);
        body.addView(query);
        ListView list = new ListView(host);
        body.addView(list, new LinearLayout.LayoutParams(-1, host.dp(340)));
        var empty = host.label(host.getText(R.string.app_no_match), 15, host.secondary);
        empty.setPadding(inset, inset, inset, inset);
        body.addView(empty);
        list.setEmptyView(empty);
        var adapter = new ArrayAdapter<String>(host, android.R.layout.simple_list_item_1);
        list.setAdapter(adapter);
        Locale locale = host.getResources().getConfiguration().getLocales().get(0);
        Collator sort = Collator.getInstance(locale);
        List<String> sorted = new ArrayList<>(apps.keySet());
        sorted.sort((a, b) -> {
            int result = sort.compare(apps.get(a), apps.get(b));
            return result != 0 ? result : a.compareTo(b);
        });
        List<String> visible = new ArrayList<>();
        Consumer<String> filter = text -> {
            String term = text.trim().toLowerCase(locale);
            visible.clear();
            adapter.setNotifyOnChange(false);
            adapter.clear();
            for (String pkg : sorted) {
                String label = apps.get(pkg) + "\n" + pkg;
                if (!Search.matches(label.toLowerCase(locale), term)) continue;
                visible.add(pkg);
                adapter.add(label);
            }
            adapter.notifyDataSetChanged();
            list.setSelection(0);
        };
        query.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) { filter.accept(s.toString()); }
        });
        filter.accept("");
        AlertDialog dialog = new AlertDialog.Builder(host).setTitle(R.string.choose_audio_app)
                .setView(body).setNegativeButton(android.R.string.cancel, null).create();
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= visible.size()) return;
            dialog.dismiss();
            select.accept(visible.get(position));
        });
        dialog.show();
    }

    static void open(Page host, String name, String pkg, Runnable volume) {
        Uri uri = Uri.fromParts("package", pkg, null);
        List<CharSequence> labels = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        class Menu {
            void add(int title, Intent intent) {
                intent.setPackage("com.android.settings");
                var info = intent.resolveActivityInfo(host.getPackageManager(), 0);
                if (info == null || !info.exported) return;
                labels.add(host.getText(title));
                actions.add(() -> {
                    try {
                        host.startActivity(intent);
                    } catch (ActivityNotFoundException | SecurityException ignored) {
                        Toast.makeText(host, R.string.app_missing, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
        Menu menu = new Menu();
        menu.add(R.string.app_battery, new Intent("android.settings.VIEW_ADVANCED_POWER_USAGE_DETAIL", uri));
        menu.add(R.string.app_data, new Intent(Settings.ACTION_IGNORE_BACKGROUND_DATA_RESTRICTIONS_SETTINGS, uri));
        menu.add(R.string.notify, new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, pkg));
        labels.add(host.getText(R.string.app_volume));
        actions.add(volume);
        menu.add(R.string.app_links, new Intent("android.settings.APP_OPEN_BY_DEFAULT_SETTINGS", uri));
        menu.add(R.string.app_details, new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri));
        new AlertDialog.Builder(host).setTitle(name)
                .setItems(labels.toArray(new CharSequence[0]), (dialog, index) -> actions.get(index).run())
                .setNegativeButton(android.R.string.cancel, null).show();
    }
}
