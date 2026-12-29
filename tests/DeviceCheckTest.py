"""Offline fixtures for the post-boot checker."""
import contextlib
import io
import runpy

check = runpy.run_path("tools/device-check")["check"]
studio = "org.prismos.studio"
resolve = "cmd package resolve-activity --brief --user 10"
data = {
    "getprop ro.build.version.sdk": "37",
    "getprop sys.boot_completed": "1",
    "getenforce": "Enforcing",
    "am get-current-user": "10",
    "settings --user 10 get secure user_setup_complete": "1",
    f"pm path --user 10 {studio}": "package:/system_ext/app/PrismStudio/PrismStudio.apk",
    f"dumpsys package {studio}": "android.permission.WRITE_SECURE_SETTINGS: granted=true\n"
        "android.permission.MANAGE_GAME_MODE: granted=true\nprivate-data",
    f"{resolve} -a android.intent.action.MAIN -c android.intent.category.HOME": "test.launcher/.Home",
    "dumpsys package com.android.systemui": "android.permission.ACCESS_FPS_COUNTER: granted=true",
    "pidof com.android.systemui": "458",
    "pidof system_server": "900",
}
for activity in ["StudioActivity", "CreditsActivity"]:
    data[f"{resolve} -n {studio}/.{activity}"] = f"{studio}/.{activity}"


def run(change=None, during=None):
    replies = data | (change or {})
    log = io.StringIO()
    with contextlib.redirect_stdout(log):
        result = check(replies.__getitem__, lambda _: replies.update(during or {}), 30)
    assert "private-data" not in log.getvalue()
    return result


assert run()
assert not run({"dumpsys package com.android.systemui": "android.permission.ACCESS_FPS_COUNTER: granted=false"})
assert not run({"getenforce": "Permissive"})
assert not run({"getprop sys.boot_completed": "0"})
assert not run({f"dumpsys package {studio}": ""})
assert not run({"am get-current-user": "error"})
assert not run(during={"pidof com.android.systemui": "460"})
assert not run(during={"am get-current-user": "11"})
print("Post-boot checker fixtures passed")
