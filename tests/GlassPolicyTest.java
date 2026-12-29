import org.prismos.glass.GlassPolicy;

public class GlassPolicyTest {
    public static void main(String[] args) {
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
