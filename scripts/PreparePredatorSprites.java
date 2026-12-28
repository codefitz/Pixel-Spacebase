import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

/** Fits a background-removed 4x3 generated sheet to the game's 18x17 frame grid. */
public class PreparePredatorSprites {
    public static void main(String[] args) throws Exception {
        BufferedImage source = ImageIO.read(Path.of("art/predator.png").toFile());
        BufferedImage sheet = new BufferedImage(288, 204, BufferedImage.TYPE_INT_ARGB);
        // Omit the alert marks from the looping idle animation.
        Graphics2D graphics = source.createGraphics();
        graphics.setBackground(new java.awt.Color(0, true));
        graphics.clearRect(982, 38, 55, 75);
        graphics.dispose();

        // Source centres and baselines keep feet planted across poses.
        int[] centres = {171, 548, 923, 1304, 202, 555, 921, 1300, 184, 548, 932};
        int[] bases = {318, 318, 318, 318, 669, 669, 669, 669, 1005, 1001, 995};
        Graphics2D out = sheet.createGraphics();
        for (int frame = 0; frame < centres.length; frame++) {
            int width = frame == 10 ? 370 : 340;
            BufferedImage pose = source.getSubimage(centres[frame] - width / 2, bases[frame] - 310, width, 310);
            out.drawImage(pose.getScaledInstance(frame == 10 ? 70 : 68, 62, Image.SCALE_AREA_AVERAGING),
                    frame % 4 * 72 + (frame == 10 ? 1 : 2), frame / 4 * 68 + 4, null);
        }
        out.dispose();
        for (int frame = 0; frame < 11; frame++) {
            int opaque = 0, transparent = 0;
            int left = frame % 4 * 72, top = frame / 4 * 68;
            for (int y = top; y < top + 68; y++) {
                for (int x = left; x < left + 72; x++) {
                    int pixel = sheet.getRGB(x, y);
                    if ((pixel >>> 24) < 100) {
                        sheet.setRGB(x, y, 0);
                        transparent++;
                    } else {
                        sheet.setRGB(x, y, pixel | 0xFF000000);
                        opaque++;
                    }
                }
            }
            if (opaque == 0 || transparent == 0) {
                throw new IllegalStateException("Invalid predator animation frame " + frame);
            }
        }
        ImageIO.write(sheet, "png", Path.of("core/src/main/assets/predator.png").toFile());
    }
}
