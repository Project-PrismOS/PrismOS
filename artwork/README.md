# PrismOS Motion

[Watch the preview](https://github.com/Project-PrismOS/PrismOS/blob/boot-preview/artwork/PrismOS-boot.webp?raw=true) · [Download bootanimation.zip](https://github.com/Project-PrismOS/PrismOS/blob/boot-preview/artwork/bootanimation.zip?raw=true)

Android plays the logo entrance once, then repeats the light sweep every four seconds until startup finishes. The WebP replays the entire 6.7 seconds. The artwork is centered on black in a 640 × 800 canvas at 60 fps.

**Do not flash this ZIP in recovery.** Open it with a boot animation previewer to test playback.

## Rebuild

Run these commands from the repository root with JDK 17 and Python 3.

```sh
java -Djava.awt.headless=true artwork/Boot.java
python3 tools/check
```

The renderer reads the five PNG layers from `artwork/motion` and writes `artwork/bootanimation.zip`. The Android source preparation script runs it automatically unless you pass `--skip-art`.
