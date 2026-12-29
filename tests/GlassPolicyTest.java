import org.prismos.glass.GlassPolicy;
import org.prismos.glass.NowBarPolicy;

public class GlassPolicyTest {
    public static void main(String[] args) {
        int nav = NowBarPolicy.classify("navigation", false, true);
        assert nav == NowBarPolicy.DIRECTIONS;
        assert NowBarPolicy.classify(null, false, false) == 0;
        assert NowBarPolicy.classify(null, true, false) == NowBarPolicy.MEDIA;
        assert NowBarPolicy.classify("call", false, false) == NowBarPolicy.CALL;
        assert NowBarPolicy.visible(0, false, 0, 0, nav) == 0;
        assert NowBarPolicy.visible(1, false, 10, 10, nav) == nav;
        assert NowBarPolicy.visible(1, true, 0, 0, nav) == 0;
        assert NowBarPolicy.visible(2, true, 10, 0, nav) == 0;
        assert NowBarPolicy.visible(2, true, 0, 0, nav) == nav;
        assert NowBarPolicy.visible(3, false, 0, 0, nav) == 0;
        assert GlassPolicy.layers(0, 5) == 0;
        assert GlassPolicy.layers(1, 1) == 0;
        assert GlassPolicy.layers(1, 2) == 1;
        assert GlassPolicy.layers(2, 50) == 2;
        assert GlassPolicy.layers(-1, 3) == 0;
        for (int flags = 0; flags < 16; flags++) {
            boolean on = (flags & 1) != 0, client = (flags & 2) != 0;
            boolean saver = (flags & 4) != 0, contrast = (flags & 8) != 0;
            for (int value = -10; value <= 110; value++) {
                float amount = GlassPolicy.strength(on ? 1 : 0, value, client, saver, contrast);
                assert amount >= 0 && amount <= 1;
                if (flags != 3 || value <= 0) assert amount == 0;
                else assert amount == Math.min(100, value) / 100f;
            }
        }
        assert GlassPolicy.VOLUME != GlassPolicy.SHADE;
        assert !GlassPolicy.VOLUME_ENABLED.equals(GlassPolicy.PANEL_ENABLED);
        assert GlassPolicy.SHADE != GlassPolicy.PANEL;
        assert !GlassPolicy.SHADE_ENABLED.equals(GlassPolicy.PANEL_ENABLED);
        assert GlassPolicy.FOLDERS != GlassPolicy.DOCK;
        assert !GlassPolicy.FOLDERS_ENABLED.equals(GlassPolicy.DOCK_ENABLED);
        assert GlassPolicy.blurLimit(2, true) == 12;
        assert GlassPolicy.blurLimit(0, false) == 12;
        assert GlassPolicy.blurLimit(1, false) == 32;
        assert GlassPolicy.blurLimit(2, false) == 60;
    }
}
