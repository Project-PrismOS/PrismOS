"""Offline fixtures for the post-boot checker."""
import contextlib
import io
import runpy

check = runpy.run_path("tools/device-check")["check"]
studio = "org.prismos.studio"
resolve = "cmd package resolve-activity --brief --user 10"
data = {
    f"{resolve} -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p com.crdroid.gamespace":
        "com.crdroid.gamespace/.settings.SettingsActivity",
    "getprop ro.build.version.sdk": "37",
    "getprop sys.boot_completed": "1",
    "getenforce": "Enforcing",
    "am get-current-user": "10",
    "settings --user 10 get secure user_setup_complete": "1",
    f"pm path --user 10 {studio}": "package:/system_ext/app/PrismStudio/PrismStudio.apk",
    f"dumpsys package {studio}": "android.permission.WRITE_SECURE_SETTINGS: granted=true\n"
        "private-data",
    f"{resolve} -a android.intent.action.MAIN -c android.intent.category.HOME": "test.launcher/.Home",
    "pidof com.android.systemui": "458",
    "pidof system_server": "900",
}
for action in ("android.settings.LOCK_SCREEN_SETTINGS", "com.android.settings.BACKUP_SETTINGS"):
    data[f"{resolve} -a {action} -p com.android.settings"] = "com.android.settings/.Settings"
for action in ("VIEW_ADVANCED_POWER_USAGE_DETAIL", "IGNORE_BACKGROUND_DATA_RESTRICTIONS_SETTINGS",
               "APP_OPEN_BY_DEFAULT_SETTINGS", "APPLICATION_DETAILS_SETTINGS"):
    data[f"{resolve} -a android.settings.{action} -d package:{studio} -p com.android.settings"] = (
        "com.android.settings/.Settings"
    )
notifications = f"{resolve} -a android.settings.APP_NOTIFICATION_SETTINGS -p com.android.settings"
data[notifications] = "com.android.settings/.Settings"
parts = "org.lineageos.lineageparts"
for action in ("STATUS_BAR_SETTINGS", "BUTTON_SETTINGS"):
    data[f"{resolve} -a {parts}.{action} -p {parts}"] = parts + "/.PartsActivity"
for activity in ["StudioActivity", "CreditsActivity", "EdgeGesture", "AppVolumeActivity"]:
    data[f"{resolve} -n {studio}/.{activity}"] = f"{studio}/.{activity}"


def run(change=None, during=None):
    replies = data | (change or {})
    log = io.StringIO()
    with contextlib.redirect_stdout(log):
        result = check(replies.__getitem__, lambda _: replies.update(during or {}), 30)
    assert "private-data" not in log.getvalue()
    return result


assert run()
assert not run({notifications: "another.app/.Settings"})
assert not run({f"{resolve} -a {parts}.STATUS_BAR_SETTINGS -p {parts}": "No activity found"})
assert not run({f"{resolve} -n {studio}/.EdgeGesture": "No activity found"})
assert not run({f"{resolve} -a com.android.settings.BACKUP_SETTINGS -p com.android.settings": ""})
assert not run({"getenforce": "Permissive"})
assert not run({"getprop sys.boot_completed": "0"})
assert not run({f"dumpsys package {studio}": ""})
assert not run({"am get-current-user": "error"})
assert not run(during={"pidof com.android.systemui": "460"})
assert not run(during={"am get-current-user": "11"})
print("Post-boot checker fixtures passed")
