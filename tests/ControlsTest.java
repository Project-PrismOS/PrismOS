import java.util.Arrays;
import java.util.Locale;
import org.prismos.glass.ChargeReading;
import org.prismos.controls.Centre;
import org.prismos.controls.Motion;
import org.prismos.controls.Home;
import org.prismos.controls.EdgeSwipe;
import org.prismos.controls.Shelf;
import org.prismos.controls.Recents;

public final class ControlsTest {
    public static void main(String[] args) {
        assert ChargeReading.format(0, 324, 4120, 1800000, Locale.US).isEmpty();
        assert ChargeReading.format(1, -42, 0, 0, Locale.FRANCE).equals("-4,2 °C");
        assert ChargeReading.format(2, 324, 4120, 1800000, Locale.US).equals("4.12 V · 1.80 A");
        assert ChargeReading.format(3, 324, 4120, 1800000, Locale.US).equals("32.4 °C · ≈7.4 W");
        assert ChargeReading.format(3, 324, 4120, -900000, Locale.US).equals("32.4 °C");
        assert ChargeReading.format(3, Integer.MIN_VALUE, 0, Integer.MIN_VALUE, Locale.US).isEmpty();
        assert ChargeReading.format(2, 0, 4120, Integer.MIN_VALUE, Locale.US).equals("4.12 V");
        assert ChargeReading.format(4, 324, 4120, 1800000, Locale.US).isEmpty();
        assert Home.cleanLabel("  Maps  ").equals("Maps");
        assert Home.cleanLabel("नमस्ते").equals("नमस्ते");
        assert Home.cleanLabel("\n\t\u202e ").isEmpty();
        assert Home.cleanLabel("🪐".repeat(41)).equals("🪐".repeat(40));
        assert Centre.sliders(0, 500, 1f) == Centre.BRIGHTNESS_ONLY;
        assert Centre.sliders(1, 351, 1f) == Centre.ROWS;
        assert Centre.sliders(1, 352, 1f) == Centre.PAIRED;
        assert Centre.sliders(1, 410, 1.5f) == Centre.ROWS;
        assert Centre.sliders(2, 600, 1f) == Centre.ROWS;
        assert Centre.sliders(-1, 600, 1f) == Centre.BRIGHTNESS_ONLY;
        assert Centre.columns(4, 2, 411, 1f) == 6;
        assert Centre.columns(4, 2, 360, 1f) == 4;
        assert Centre.columns(4, 2, 411, 1.3f) == 4;
        assert Centre.columns(6, 1, 411, 1f) == 4;
        assert Centre.columns(8, 0, 440, 1f) == 8;
        assert Centre.columns(8, 99, 440, 1f) == 8;
        assert EdgeSwipe.matches(1, true, 500, 1000, 180, 12, 2);
        assert EdgeSwipe.matches(2, false, 500, 1000, -180, -12, 2);
        assert !EdgeSwipe.matches(0, true, 500, 1000, 180, 0, 2);
        assert !EdgeSwipe.matches(1, false, 500, 1000, -180, 0, 2);
        assert !EdgeSwipe.matches(1, true, 500, 1000, 175, 0, 2);
        assert !EdgeSwipe.matches(1, true, 300, 1000, 180, 0, 2);
        assert !EdgeSwipe.matches(1, true, 500, 1000, 180, 105, 2);
        for (int columns = 1; columns <= 10; columns++) {
            for (int size = 0; size < 250; size++) {
                int pages = Home.pageCount(size, columns);
                assert Home.page(-1, size, columns) == 0;
                assert Home.page(999, size, columns) == pages - 1;
                assert pages * columns * 4 >= size;
                assert size == 0 || (pages - 1) * columns * 4 < size;
            }
        }
        assert Centre.bytesPerSecond(-1, 20, 3000) == 0;
        assert Centre.bytesPerSecond(100, 1, 3000) == 0;
        assert Centre.bytesPerSecond(1, 9001, 3000) == 3000;
        assert Centre.bytesPerSecond(1, 9001, 0) == 0;
        assert Centre.bytesPerSecond(1, 9001, 16000) == 0;
        assert org.prismos.controls.Search.matches("volume clock network speed", "speed  network");
        assert !org.prismos.controls.Search.matches("glass on folders", "glass dock");
        assert org.prismos.controls.Search.matches("app drawer", "");
        var parked = Shelf.read("");
        for (int i = 0; i < 20; i++) Shelf.park(parked, i, "pkg");
        assert parked.size() == Shelf.LIMIT && parked.get(0).equals("19:pkg");
        Shelf.park(parked, 10, "other");
        Shelf.park(parked, -1, "pkg");
        Shelf.park(parked, 42, "pkg\nother");
        assert parked.get(0).equals("10:other") && !parked.contains("10:pkg");
        assert Shelf.read(String.join("\n", parked)).equals(parked);
        var files = Shelf.read("first\nsecond\nfirst\n\n");
        assert files.equals(Arrays.asList("first", "second"));
        assert !Shelf.add(files, "invalid\nuri");
        for (int i = 2; i < Shelf.LIMIT; i++) assert Shelf.add(files, "document-" + i);
        assert Shelf.add(files, "second") && !Shelf.add(files, "overflow");
        assert Shelf.read(String.join("\n", files) + "\nextra").equals(files);
        files.remove("first");
        assert Shelf.add(files, "replacement") && files.get(0).equals("second");
        assert Shelf.read("").isEmpty();
        assert !Home.allowDrop(true, false);
        assert Home.allowDrop(true, true) && Home.allowDrop(false, false);
        assert Home.folderStiffness(0, 380f) == 380f && Home.folderDamping(-1, .8f) == .8f;
        for (int motion = 1; motion <= 2; motion++) {
            assert Home.folderStiffness(motion, 0) > 0;
            float damping = Home.folderDamping(motion, 0);
            assert damping > 0 && damping < 1;
        }
        assert Home.span(2, 2, false) == 2 && Home.span(3, 3, false) == 1;
        assert Home.span(3, 3, true) == 3 && Home.span(3, 2, true) == 1;
        assert Home.span(-1, -1, true) == 1 && Home.span(4, 4, true) == 1;
        assert Home.fits(1, 2, 3, 4, 5) && !Home.fits(2, 2, 3, 4, 5);
        assert !Home.fits(-1, 0, 2, 5, 5) && !Home.fits(0, 4, 2, 5, 5);
        assert Home.floatPercent(0) == 0 && Home.floatPercent(-1) == 0;
        assert Home.floatPercent(1) == 50 && Home.floatPercent(2) == 68 && Home.floatPercent(3) == 84;
        for (int stock = 2; stock <= 9; stock++) {
            assert Home.columns(stock, -1) == stock && Home.columns(stock, 0) == stock;
            assert Home.columns(stock, Home.DRAWER_LIST) == 1;
            assert Home.columns(stock, 4) == stock;
            assert Home.columns(stock, 1) == Math.min(3, stock);
            assert Home.columns(stock, 2) == Math.min(4, stock);
            assert Home.folderLimit(stock, 0) == stock && Home.folderLimit(stock, 9) == stock;
            assert Home.folderLimit(stock, 1) == Math.min(2, stock);
            assert Home.folderLimit(stock, 2) == Math.min(3, stock);
        }
        assert !Home.keepKey(0, "org.example").equals(Home.keepKey(10, "org.example"));
        var layouts = new java.util.HashSet<String>();
        for (int style = 0; style < 6; style++) {
            int[] order = Centre.order(style);
            assert layouts.add(Arrays.toString(order));
            Arrays.sort(order);
            assert Arrays.equals(order, new int[]{Centre.LIGHT, Centre.TILES, Centre.MEDIA});
        }
        assert Centre.clampStyle(-1, 3) == 0;
        assert Centre.clampStyle(2, 3) == 2;
        assert Centre.clampStyle(4, 3) == 0;
        assert Centre.panelOrder(1, 0) == 4 && Centre.panelOrder(3, 0) == 1;
        assert Centre.panelOrder(4, 1) == Centre.CONTROL_CENTRE;
        assert Centre.panelOrder(2, 5) == 5 && Centre.panelOrder(0, 6) == 0;
        assert Centre.filledVolume(1) && Centre.filledVolume(4);
        assert !Centre.filledVolume(2) && !Centre.filledVolume(99);
        assert Centre.verticalControls(6, 346, 700, 1f);
        assert !Centre.verticalControls(6, 295, 700, 1f);
        assert !Centre.verticalControls(6, 346, 500, 1f);
        assert !Centre.verticalControls(6, 346, 700, 1.4f);
        assert !Centre.verticalControls(0, 346, 700, 1f);
        assert Arrays.equals(Centre.order(6), new int[]{Centre.LIGHT, Centre.MEDIA, Centre.TILES});
        assert Centre.mediaFirst(4) && !Centre.sliderBelow(4);
        assert Centre.mediaFirst(5) && Centre.sliderBelow(5);
        assert Recents.strength(-5) == .4f && Recents.strength(110) == 1f;
        for (int style = 0; style <= 3; style++) {
            assert Recents.shift(style, 0) == 0;
            assert Recents.drop(style, 0) == 0;
            assert Recents.shrink(style, 0) == 0;
            float prior = -Float.MAX_VALUE;
            for (int i = -400; i <= 400; i++) {
                float p = i / 100f;
                float position = p + Recents.shift(style, p);
                assert position > prior : "Cards changed order";
                prior = position;
                assert Recents.shrink(style, p) >= 0 && Recents.shrink(style, p) < .2f;
                assert Recents.drop(style, p) >= 0 && Recents.drop(style, p) < .1f;
            }
        }
        for (int style = 0; style <= 3; style++) {
            for (int size : new int[]{-1, 85, 95, 100, 300}) {
                assert Recents.scale(style, -1, size, 1, 0) == 1;
                float small = Recents.scale(style, -1, size, 1, 1);
                assert small >= .71f && small <= Recents.scale(style, -1, size, 1, .5f);
                if (style == Recents.STOCK) assert small == 1;
            }
        }
        assert Recents.scale(Recents.STACK, 0, 85, 1, 1) == .85f;
        assert Recents.shift(Recents.STACK, -1) > .5f;
        assert Recents.style(-1) == Recents.STOCK && Recents.style(99) == Recents.STOCK;
        assert Arrays.equals(Centre.order(99), Centre.order(0));
        assert Centre.cornerDp(-1) == 0;
        assert Centre.stiffness(0, 700f) == 700f && Centre.damping(0, .9f) == .9f;
        assert Motion.closeTime(-1) == 160 && Motion.closeTime(999) == 500;
        for (int curve = 1; curve <= 2; curve++) {
            float last = 0;
            assert Motion.ease(curve, 0) == 0 && Motion.ease(curve, 1) == 1;
            for (int i = 0; i <= 1000; ++i) {
                float y = Motion.ease(curve, i / 1000f);
                assert y >= last && y <= 1;
                last = y;
            }
        }
        System.out.println("EdgeGo, folder, drawer, Recents, motion and Control Centre policies passed");
    }
}
