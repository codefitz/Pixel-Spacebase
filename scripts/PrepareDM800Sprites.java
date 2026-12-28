import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

/** Fits the background-removed 4x3 DM-800 sheet to 20x22 logical frames at 4x scale. */
public class PrepareDM800Sprites {
    private static final int COLS = 4;
    private static final int ROWS = 3;
    private static final int FRAME_W = 80;
    private static final int FRAME_H = 88;
    private static final int TARGET_SPAN = 264;
    private static final int SCALED_W = 76;
    private static final int SCALED_H = 82;

    public static void main(String[] args) throws Exception {
        BufferedImage source = ImageIO.read(Path.of("art/dm800.png").toFile());
        int cellW = source.getWidth() / COLS;
        int cellH = source.getHeight() / ROWS;

        BufferedImage sheet = new BufferedImage(COLS * FRAME_W, ROWS * FRAME_H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D out = sheet.createGraphics();

        // Anchor each pose around its torso/feet baseline so animations stay grounded.
        int[] centres = {141, 141, 147, 143, 144, 150, 144, 150, 150, 148, 143, 142};
        int[] bases = {278, 278, 276, 276, 276, 273, 277, 277, 276, 269, 269, 276};

        for (int frame = 0; frame < COLS * ROWS; frame++) {
            int col = frame % COLS;
            int row = frame / COLS;
            int cropW = 248;
            int cropH = TARGET_SPAN;
            int srcX = col * cellW + Math.max(0, Math.min(cellW - cropW, centres[frame] - cropW / 2));
            int srcY = row * cellH + Math.max(0, Math.min(cellH - cropH, bases[frame] - cropH));

            BufferedImage pose = source.getSubimage(srcX, srcY, cropW, cropH);
            out.drawImage(pose.getScaledInstance(SCALED_W, SCALED_H, Image.SCALE_AREA_AVERAGING),
                    col * FRAME_W + (FRAME_W - SCALED_W) / 2,
                    row * FRAME_H + (FRAME_H - SCALED_H - 2),
                    null);
        }
        out.dispose();

        for (int frame = 0; frame < COLS * ROWS; frame++) {
            int opaque = 0;
            int transparent = 0;
            int left = (frame % COLS) * FRAME_W;
            int top = (frame / COLS) * FRAME_H;
            for (int y = top; y < top + FRAME_H; y++) {
                for (int x = left; x < left + FRAME_W; x++) {
                    int pixel = sheet.getRGB(x, y);
                    if ((pixel >>> 24) < 110) {
                        sheet.setRGB(x, y, 0);
                        transparent++;
                    } else {
                        sheet.setRGB(x, y, pixel | 0xFF000000);
                        opaque++;
                    }
                }
            }
            if (opaque == 0 || transparent == 0) {
                throw new IllegalStateException("Invalid DM-800 animation frame " + frame);
            }
        }

        ImageIO.write(sheet, "png", Path.of("core/src/main/assets/dm800.png").toFile());
    }
}
