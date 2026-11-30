import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Run from the repository root with java scripts/InstallShapeshifterForms.java. */
class InstallShapeshifterForms {
    private static final int SCALE = 4;
    private static final int WIDTH = 16;
    private static final int HEIGHT = 15;
    private static final int TIERS = 7;
    private static final int FRAMES = 21;
    private static final String[] FORMS = {
        "sword", "dagger", "hammer", "axe", "shield", "wrench",
        "spear", "flail", "whip", "fist", "dual_blade"
    };
    // Arm silhouettes extend right from the wrist. The attack frames swing them forward.
    private static final String[][] SILHOUETTES = {
        {"....##", "...#++", "..#++#", ".#++#.", "###..."},
        {"....", "..##", ".#+#", "###."},
        {"..####", "..#++#", "..#++#", "####.#", ".#...."},
        {"...#..", "..####", ".#+++#", "#####.", "..#..."},
        {".###.", "#+++#", "#+#+#", "#+++#", ".###.", "..#.."},
        {"..#..#", "..#+##", "..#++#", "#####.", ".#...."},
        {".....#", "...###", ".##+#.", "###..."},
        {"...##.", "..#++#", "..####", "##.#..", "..#..."},
        {"...###", "..#..#", ".#...#", "##....", "....##"},
        {".....", ".####", "##++#", ".##+#", "..###"},
        {"...###", "..#+#.", "####..", "..#+#.", "...###"}
    };

    public static void main(String[] args) throws Exception {
        Path assets = Path.of("core/src/main/assets");
        Path directory = Files.createDirectories(assets.resolve("shapeshifter_forms"));
        BufferedImage original = ImageIO.read(assets.resolve("shapeshifter.png").toFile());
        for (int form = 0; form < FORMS.length; form++) {
            BufferedImage sheet = new BufferedImage(FRAMES * WIDTH * SCALE,
                    TIERS * HEIGHT * SCALE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = sheet.createGraphics();
            for (int tier = 0; tier < TIERS; tier++) {
                for (int frame = 0; frame < FRAMES; frame++) {
                    int x = frame * WIDTH * SCALE;
                    int y = tier * HEIGHT * SCALE;
                    int sourceX = frame * 12 * SCALE;
                    graphics.drawImage(original, x + 2 * SCALE, y, x + 14 * SCALE, y + HEIGHT * SCALE,
                            sourceX, y, sourceX + 12 * SCALE, y + HEIGHT * SCALE, null);
                    if (frame < 8 || frame > 12) {
                        drawArm(graphics, x, y, frame, SILHOUETTES[form]);
                    }
                }
            }
            graphics.dispose();
            ImageIO.write(sheet, "png", directory.resolve(FORMS[form] + ".png").toFile());
        }
    }

    private static void drawArm(Graphics2D graphics, int x, int y, int frame, String[] silhouette) {
        int armX = frame == 14 || frame == 15 ? 10 : 9;
        int armY = frame == 13 ? 5 : 7;
        if (frame == 3 || frame == 6) armY++;
        for (int row = 0; row < silhouette.length; row++) {
            for (int column = 0; column < silhouette[row].length(); column++) {
                char pixel = silhouette[row].charAt(column);
                if (pixel == '.') continue;
                graphics.setColor(pixel == '+' ? new Color(164, 233, 186) : new Color(48, 102, 84));
                graphics.fillRect(x + (armX + column) * SCALE, y + (armY + row) * SCALE, SCALE, SCALE);
            }
        }
    }
}
