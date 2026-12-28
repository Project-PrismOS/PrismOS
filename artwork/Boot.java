// Render the five layers from PrismOS Motion. Run from vendor/prism with JDK 17+.
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.zip.*;
import javax.imageio.ImageIO;

class Boot {
    static final int W = 640, H = 800, FPS = 60;
    static final double SCALE = 1080 * .52 / 820;
    static final int[][] LAYERS = {
        // Source x, y and entrance offset in the HTML canvas coordinate system.
        {573,133,0,-190}, {560,283,-155,95}, {709,356,180,-105},
        {588,485,-70,160}, {358,745,0,12}
    };
    static final BufferedImage[] pieces = new BufferedImage[5];

    static double clamp(double x) { return Math.max(0, Math.min(1, x)); }
    static double smooth(double x) { x = clamp(x); return x*x*(3-2*x); }

    static BufferedImage assemble(double t) {
        BufferedImage image = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            for (int i=0; i<pieces.length; i++) {
                int[] a = LAYERS[i];
                double alpha = i == 4 ? smooth((t-1.65)/.65) : smooth((t-.12-i*.105)/.46);
                if (alpha == 0) continue;
                double progress = i == 4 ? (t-1.65)/.65 : (t-.18-i*.105)/1.48;
                double remaining = Math.pow(1-clamp(progress), 4);
                AffineTransform tx = AffineTransform.getTranslateInstance(W/2., H/2.);
                tx.scale(SCALE, SCALE);
                tx.translate(a[0]-768+a[2]*remaining, a[1]-515+a[3]*remaining);
                g.setComposite(AlphaComposite.SrcOver.derive((float)alpha));
                g.drawImage(pieces[i], tx, null);
            }
        } finally { g.dispose(); }
        return image;
    }

    static BufferedImage sweep(BufferedImage base, int frame) {
        if (frame == 0 || frame >= 99) return base;
        BufferedImage image = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        int[] src = ((DataBufferInt)base.getRaster().getDataBuffer()).getData();
        int[] dst = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();
        System.arraycopy(src, 0, dst, 0, src.length);
        double center = 340 + 900*smooth(frame/(1.65*FPS));
        for (int x=0; x<W; x++) {
            double coord = (x+.5-W/2.)/SCALE + 768;
            double a = .32 * Math.max(0, 1-Math.abs(coord-center)/90);
            if (a == 0) continue;
            // White artwork on black gives an exact coverage mask for the blue-grey tint.
            int r = (int)Math.round(255-125*a);
            int g = (int)Math.round(255-110*a);
            int b = (int)Math.round(255-95*a);
            for (int i=x; i<src.length; i+=W) {
                int mask = src[i] & 255;
                if (mask == 0) continue;
                dst[i] = ((mask*r+127)/255 << 16) | ((mask*g+127)/255 << 8) | (mask*b+127)/255;
            }
        }
        return image;
    }

    static void put(ZipOutputStream zip, String name, byte[] bytes) throws IOException {
        CRC32 crc = new CRC32();
        crc.update(bytes);
        ZipEntry entry = new ZipEntry(name);
        entry.setMethod(ZipEntry.STORED);
        entry.setSize(bytes.length);
        entry.setCrc(crc.getValue());
        entry.setTimeLocal(LocalDateTime.of(2000,1,1,0,0));
        zip.putNextEntry(entry);
        zip.write(bytes);
        zip.closeEntry();
    }

    static void render(ZipOutputStream zip) throws IOException {
        // 162 ticks for the entrance, then 240 ticks per sweep. Pauses avoid decoding duplicate frames.
        String desc = W+" "+H+" "+FPS+"\np 1 23 part0 #000000\np 0 140 part1 #000000\n";
        put(zip, "desc.txt", desc.getBytes(StandardCharsets.US_ASCII));
        BufferedImage base = assemble(2.3);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        for (int part=0; part<2; part++) {
            int count = part == 0 ? 139 : 100;
            for (int i=0; i<count; i++) {
                BufferedImage frame = part == 0 ? assemble(i/(double)FPS) : sweep(base, i);
                png.reset();
                ImageIO.write(frame, "png", png);
                put(zip, String.format(Locale.ROOT, "part%d/%03d.png", part, i), png.toByteArray());
            }
        }
    }

    public static void main(String[] args) throws Exception {
        ImageIO.setUseCache(false);
        for (int i=0; i<pieces.length; i++)
            pieces[i] = ImageIO.read(Path.of("artwork/motion/"+i+".png").toFile());
        Path output = Path.of("artwork/bootanimation.zip");
        Path tmp = Files.createTempFile(output.getParent(), "motion-", ".tmp");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(tmp))) { render(zip); }
            Files.move(tmp, output, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(tmp); }
    }
}
