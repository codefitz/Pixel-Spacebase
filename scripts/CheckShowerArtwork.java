import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import javax.imageio.ImageIO;

// Run from the repository root with java scripts/CheckShowerArtwork.java
class CheckShowerArtwork {
    public static void main(String[] args) throws Exception {
        BufferedImage sheet = ImageIO.read(new File("core/src/main/assets/tiles3.png"));
        HashSet<Integer> frames = new HashSet<>();
        for (int frame : new int[]{67, 80, 81, 82, 83, 84, 85, 86}) {
            int[] spray = sheet.getRGB(frame % 16 * 64 + 16, frame / 16 * 64 + 22, 40, 32, null, 0, 40);
            if (!frames.add(Arrays.hashCode(spray))) throw new AssertionError("Repeated spray frame " + frame);
        }
        for (int frame = 48; frame <= 63; frame++) {
            if ((sheet.getRGB(frame % 16 * 64 + 32, 3 * 64 + 32) >>> 24) != 0) {
                throw new AssertionError("Covered water in frame " + frame);
            }
        }
    }
}
