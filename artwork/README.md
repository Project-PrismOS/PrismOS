# PrismOS boot preview

![PrismOS logo with light moving from left to right](PrismOS-boot.webp)

[Open animation](PrismOS-boot.webp?raw=true) · [Download bootanimation.zip](bootanimation.zip?raw=true)

The preview repeats the 2.5-second loop from the Android archive. The animation is 540 × 540 pixels and appears centered on a black background during boot. The size in a browser depends on the display.

This ZIP contains animation frames and the Android playback descriptor. **Do not flash it in recovery.** To test the file without changing your phone, import it in a boot animation previewer. The main source branch regenerates it with `java -Djava.awt.headless=true artwork/Boot.java` from the root of the PrismOS repository.
