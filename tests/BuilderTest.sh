#!/usr/bin/env bash
# Offline worker fixture. No network, device files or real build system.
set -eu
work=$(mktemp -d)
trap 'find "$work" -depth -delete' EXIT
export HOME="$work" PATH="$work/bin:$PATH"
base="$HOME/prism-tornado"
src="$base/source"
mkdir -p "$work/bin" "$src/build" "$src/vendor/prism/tools"
for path in device/xiaomi/tornado device/xiaomi/tornado-kernel vendor/xiaomi/tornado \
    device/xiaomi/tornado-micam vendor/xiaomi/tornado-micam hardware/mediatek \
    device/mediatek/sepolicy_vndr vendor/mediatek/ims hardware/xiaomi; do
    mkdir -p "$src/$path"
done
touch "$base/.prism-builder" "$src/vendor/prism/tools/check"
cat > "$src/vendor/prism/tools/prepare" <<'PY'
from pathlib import Path
import sys
with Path("steps").open("a") as log:
    print("prepare", *sys.argv[1:], file=log)
PY
cat > "$work/bin/repo" <<'SH'
#!/usr/bin/env bash
echo "$1" >> steps
if [[ $1 == manifest ]]; then touch "$4"; fi
SH
cp "$work/bin/repo" "$work/bin/git-lfs"
chmod +x "$work/bin/"*
cat > "$src/build/envsetup.sh" <<'SH'
breakfast() { TARGET_PRODUCT=lineage_tornado; }
m() {
    echo "$*" >> steps
    mkdir -p "$OUT_DIR/target/product/tornado"
    [[ ! -f interrupt ]]
}
SH
worker() { bash tools/build-tornado --worker "$1" >/dev/null 2>&1; }
if worker --resume; then exit 1; fi
touch "$src/interrupt"
if worker --sync; then exit 1; fi
test -f "$base/prepared"
touch "$base/out/keep"
rm "$src/interrupt"
: > "$src/steps"
BUILD_JOBS=7 worker --resume
[[ $(cat "$src/steps") == 'bacon -j7' ]]
worker --sync
grep -qx 'prepare --undo' "$src/steps"
test -f "$base/out/keep"
rm "$base/owns-output"
if worker --sync; then exit 1; fi
test -f "$base/out/keep"
echo 'Incremental sync, interrupted build and resume checks passed'
