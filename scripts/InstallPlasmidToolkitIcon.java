import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;

/** Installs the Plasmid Toolkit icon into ItemSpriteSheet.TECH_TOOLKIT without modifying other atlas slots. */
public class InstallPlasmidToolkitIcon {
    // ARTIFACTS + 5: column 6, row 16 (one-based) -> slot 245.
    private static final int SLOT_COL = 5;
    private static final int SLOT_ROW = 15;

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            throw new IllegalArgumentException("Usage: java scripts/InstallPlasmidToolkitIcon.java <source.png>");
        }
        Path assets = Path.of("core/src/main/assets");
        Path atlasPath = assets.resolve("items.png");
        Path backup = Path.of("docs/sprite-backups/items-before-plasmid-toolkit-icon.png");
        if (!Files.exists(backup)) {
            Files.copy(atlasPath, backup);
        }

        BufferedImage source = ImageIO.read(Path.of(args[0]).toFile());
        BufferedImage keyed = clearWhiteBackground(source);
        BufferedImage icon = fit20x3(keyed);

        BufferedImage atlas = ImageIO.read(atlasPath.toFile());
        int ox = SLOT_COL * 64;
        int oy = SLOT_ROW * 64;
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                atlas.setRGB(ox + x, oy + y, icon.getRGB(x, y));
            }
        }

        BufferedImage original = ImageIO.read(backup.toFile());
        for (int y = 0; y < atlas.getHeight(); y++) {
            for (int x = 0; x < atlas.getWidth(); x++) {
                if (x >= ox && x < ox + 64 && y >= oy && y < oy + 64) continue;
                if (atlas.getRGB(x, y) != original.getRGB(x, y)) {
                    throw new IllegalStateException("Unrelated atlas pixel changed at " + x + "," + y);
                }
            }
        }

        ImageIO.write(atlas, "png", atlasPath.toFile());
    }

    private static BufferedImage clearWhiteBackground(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                out.setRGB(x, y, src.getRGB(x, y));
            }
        }
        boolean[][] visited = new boolean[h][w];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        for (int x = 0; x < w; x++) {
            queue.add(new int[]{x, 0});
            queue.add(new int[]{x, h - 1});
        }
        for (int y = 0; y < h; y++) {
            queue.add(new int[]{0, y});
            queue.add(new int[]{w - 1, y});
        }
        // Seed the two open arch cutouts between the outer reagent vials and central chamber.
        queue.add(new int[]{(int) (w * 0.31), (int) (h * 0.27)});
        queue.add(new int[]{(int) (w * 0.69), (int) (h * 0.27)});

        while (!queue.isEmpty()) {
            int[] pt = queue.poll();
            int x = pt[0], y = pt[1];
            if (x < 0 || y < 0 || x >= w || y >= h || visited[y][x]) continue;
            int rgb = src.getRGB(x, y);
            int a = (rgb >>> 24) & 255;
            int r = (rgb >>> 16) & 255, g = (rgb >>> 8) & 255, b = rgb & 255;
            if (a < 128 || (r > 235 && g > 235 && b > 235)) {
                visited[y][x] = true;
                out.setRGB(x, y, 0x00000000);
                queue.add(new int[]{x + 1, y});
                queue.add(new int[]{x - 1, y});
                queue.add(new int[]{x, y + 1});
                queue.add(new int[]{x, y - 1});
            }
        }
        return out;
    }

    private static BufferedImage fit20x3(BufferedImage src) {
        int left = src.getWidth(), top = src.getHeight(), right = -1, bottom = -1;
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                if ((src.getRGB(x, y) >>> 24) < 128) continue;
                left = Math.min(left, x);
                top = Math.min(top, y);
                right = Math.max(right, x);
                bottom = Math.max(bottom, y);
            }
        }
        if (right < left) throw new IllegalArgumentException("Empty source artwork");
        double size = Math.max(right - left + 1, bottom - top + 1);
        double startX = (left + right + 1 - size) / 2.0;
        double startY = (top + bottom + 1 - size) / 2.0;

        BufferedImage icon = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 20; y++) {
            for (int x = 0; x < 20; x++) {
                int sx = (int) (startX + (x + 0.5) * size / 20.0);
                int sy = (int) (startY + (y + 0.5) * size / 20.0);
                if (sx < left || sx > right || sy < top || sy > bottom) continue;
                int pixel = src.getRGB(sx, sy);
                if ((pixel >>> 24) < 128) {
                    // Preserve frosted glass meniscus inside the three vials on row 8.
                    if (y == 8 && (x == 2 || (x >= 8 && x <= 11) || x == 17)) {
                        pixel = (x == 8 || x == 9) ? 0xFFF2FCFF : 0xFFD9EFF4;
                    } else {
                        continue;
                    }
                }
                pixel |= 0xFF000000;
                for (int dy = 0; dy < 3; dy++) {
                    for (int dx = 0; dx < 3; dx++) {
                        icon.setRGB(2 + x * 3 + dx, 2 + y * 3 + dy, pixel);
                    }
                }
            }
        }
        return icon;
    }
}
