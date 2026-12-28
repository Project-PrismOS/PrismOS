// Host-side asset generator. Run from vendor/prism with a desktop JDK.
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.*;
import java.util.Locale;
import java.util.zip.*;
import javax.imageio.ImageIO;

class Boot {
    static final int SIZE = 540;
    static final int FRAMES = 150;

    static void put(ZipOutputStream zip, String name, byte[] data) throws Exception {
        CRC32 crc = new CRC32();
        crc.update(data);
        ZipEntry entry = new ZipEntry(name);
        entry.setMethod(ZipEntry.STORED);
        entry.setSize(data.length);
        entry.setCompressedSize(data.length);
        entry.setCrc(crc.getValue());
        entry.setTimeLocal(java.time.LocalDateTime.of(2000, 1, 1, 0, 0));
        zip.putNextEntry(entry);
        zip.write(data);
        zip.closeEntry();
    }

    public static void main(String[] args) throws Exception {
        BufferedImage logo = ImageIO.read(Path.of("studio/res/drawable-nodpi/prism_original.jpg").toFile());
        if (logo.getWidth() != 1200 || logo.getHeight() != 630)
            throw new IllegalArgumentException("Expected the approved 1200 x 630 reference");
        // One source pixel per output pixel. Omit only the margins of the share card.
        float[] ink = new float[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++)
            for (int x = 0; x < SIZE; x++) {
                int grey = logo.getRGB(x + 330, y + 45) & 255;
                ink[y * SIZE + x] = Math.max(0, Math.min(1, (247 - grey) / 239f));
            }
        Path dest = Path.of("artwork/bootanimation.zip");
        Path tmp = Files.createTempFile(dest.getParent(), "sweep", ".tmp");
        try {
            try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(tmp))) {
                put(zip, "desc.txt", "540 540 60\np 0 0 part0 #000000\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
                BufferedImage frame = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_BYTE_GRAY);
                byte[] pixels = ((java.awt.image.DataBufferByte) frame.getRaster().getDataBuffer()).getData();
                for (int n = 0; n < FRAMES; n++) {
                    double center = -160 + (SIZE + 320) * n / (double)(FRAMES - 1);
                    for (int x = 0; x < SIZE; x++) {
                        double d = (x - center) / 47;
                        double white = (n == 0 || n == FRAMES - 1) ? 203 : 203 + 52 * Math.exp(-0.5 * d * d);
                        for (int i = x; i < pixels.length; i += SIZE)
                            pixels[i] = (byte)Math.round(ink[i] * white);
                    }
                    ByteArrayOutputStream png = new ByteArrayOutputStream();
                    ImageIO.write(frame, "png", png);
                    put(zip, String.format(Locale.ROOT, "part0/%03d.png", n), png.toByteArray());
                }
            }
            Files.move(tmp, dest, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
