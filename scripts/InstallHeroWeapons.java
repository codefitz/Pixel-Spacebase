import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Generates core/src/main/assets/hero_weapons.png (8x4 grid of 32x32px / 8x8 logical weapon
 * overlays at 4x scale), matching the original colours of every equippable weapon in items.png.
 * Run from the repository root with: java scripts/InstallHeroWeapons.java
 */
public class InstallHeroWeapons {
    private static final int SCALE = 4;
    private static final int CELL = 8;
    private static final int COLS = 8;
    private static final int ROWS = 4;

    private record WeaponSpec(int slot, String name, String[] pattern, Map<Character, Color> palette) {}

    private static Map<Character, Color> pal(Object... pairs) {
        Map<Character, Color> map = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((Character) pairs[i], new Color((Integer) pairs[i + 1]));
        }
        return map;
    }

    private static final String[] SWORD = {
        "........",
        ".....##.",
        "....#++#",
        "...#++#.",
        "..#++#..",
        ".ggg....",
        "........",
        "........"
    };

    private static final String[] SABER = {
        "........",
        ".....##.",
        "....#++#",
        "...#++#.",
        "..g##...",
        ".gg.....",
        "........",
        "........"
    };

    private static final String[] PHASE_CUTTER = {
        "........",
        "....###.",
        "...#+++#",
        "...#++.#",
        "..g##...",
        ".gg.....",
        "........",
        "........"
    };

    private static final String[] DAGGER = {
        "........",
        "........",
        ".....#..",
        "....#+#.",
        "..g#+...",
        ".gg.....",
        "........",
        "........"
    };

    private static final String[] SAI = {
        "........",
        ".....#..",
        "...#+#..",
        "..#+#+#.",
        "..g++...",
        ".gg.....",
        "........",
        "........"
    };

    private static final String[] HAMMER = {
        "........",
        "...####.",
        "...#++#.",
        "...#++#.",
        ".gggg.#.",
        "..g.....",
        "........",
        "........"
    };

    private static final String[] MAUL = {
        "........",
        "...####.",
        "..#++a#.",
        "..#a++#.",
        ".gg##...",
        ".g......",
        "........",
        "........"
    };

    private static final String[] ORB_STAFF = {
        "........",
        "....###.",
        "...#+++#",
        "...#+++#",
        "..g.###.",
        ".gg.....",
        "........",
        "........"
    };

    private static final String[] BATON = {
        "........",
        ".....ss.",
        "....#a#.",
        "...#o+#.",
        "..g#o#..",
        ".gg.....",
        "........",
        "........"
    };

    private static final String[] AXE = {
        "........",
        "....#...",
        "...####.",
        "..#+++#.",
        ".gggg#..",
        "...g....",
        "........",
        "........"
    };

    private static final String[] PICKAXE = {
        "........",
        "...###..",
        "..#+++#.",
        "....g.#.",
        "..gg....",
        ".g......",
        "........",
        "........"
    };

    private static final String[] CLEAVER = {
        "........",
        "...###..",
        "..#++a#.",
        "..#s++#.",
        ".gg###..",
        ".g......",
        "........",
        "........"
    };

    private static final String[] SHIELD = {
        "........",
        "..###...",
        ".#+++#..",
        ".#+s+#..",
        ".#+++#..",
        "..###...",
        "...#....",
        "........"
    };

    private static final String[] TOWER_SHIELD = {
        "........",
        "..####..",
        ".#+s++#.",
        ".#+s++#.",
        ".#+s++#.",
        "..####..",
        "........",
        "........"
    };

    private static final String[] WRENCH = {
        "........",
        "...#..#.",
        "...#+##.",
        "...#++#.",
        ".ggggg..",
        "..g.....",
        "........",
        "........"
    };

    private static final String[] SPEAR = {
        "........",
        "......#.",
        "....#++#",
        "..gg##..",
        ".ggg....",
        "........",
        "........",
        "........"
    };

    private static final String[] FLAIL = {
        "........",
        "....##..",
        "...#++#.",
        "...####.",
        ".gg.a...",
        "..a.....",
        "........",
        "........"
    };

    private static final String[] WHIP = {
        "........",
        "....###.",
        "...#..+#",
        "..+#..#.",
        ".gg..##.",
        "........",
        "........",
        "........"
    };

    private static final String[] FIST = {
        "........",
        "........",
        "..rrrr..",
        ".s#++#..",
        "..s##s..",
        "...sss..",
        "........",
        "........"
    };

    private static final String[] DUAL_BLADE = {
        "........",
        ".....##.",
        "...###+#",
        "..g#+#..",
        ".gg###+#",
        ".....##.",
        "........",
        "........"
    };

    private static final String[] LAUNCHER = {
        "........",
        "........",
        "..dddd..",
        ".d##++m.",
        ".d###+d.",
        "..dddd..",
        "........",
        "........"
    };

    private static final String[] DISC = {
        "........",
        "........",
        "...###..",
        "..#+++#.",
        "..#+++#.",
        "...###..",
        "........",
        "........"
    };

    private static final String[] TORCH = {
        "........",
        ".....++.",
        "....#++#",
        "...g##..",
        "..gg....",
        ".g......",
        "........",
        "........"
    };

    private static final WeaponSpec[] WEAPONS = {
        new WeaponSpec(0,  "Spanner",         WRENCH,       pal('#', 0x999999, '+', 0xF3F3F3, 'g', 0xCCCCCC)),
        new WeaponSpec(1,  "Knuckles",        FIST,         pal('r', 0xFF4833, 's', 0x7F7F7F, '#', 0x9C9C9C, '+', 0xE0E0E0)),
        new WeaponSpec(2,  "Dagger",          DAGGER,       pal('#', 0xFFE566, '+', 0xE6E6E6, 'g', 0x571510)),
        new WeaponSpec(3,  "DM3000Launcher",  LAUNCHER,     pal('d', 0x2B2D35, '#', 0xE0A000, '+', 0xF5D030, 'm', 0xFF7020)),
        new WeaponSpec(4,  "Wrench",          WRENCH,       pal('#', 0xE24D4D, '+', 0xFF9090, 'g', 0xCCCCCC)),
        new WeaponSpec(5,  "MCPickAxe",       PICKAXE,      pal('#', 0x127896, '+', 0x21FCF5, 'g', 0x693232)),
        new WeaponSpec(6,  "Spear",           SPEAR,        pal('#', 0x2E59FD, '+', 0x00D2FF, 'g', 0xE1E1E1)),
        new WeaponSpec(7,  "RepulsorBaton",   BATON,        pal('g', 0x28272E, '#', 0x454750, 'o', 0xF05000, '+', 0xF0B000, 'a', 0xFF8C1A, 's', 0xB8BCC4)),
        new WeaponSpec(8,  "Dirk",            DAGGER,       pal('#', 0x3FBEBE, '+', 0xD4F6F6, 'g', 0x0D3642)),
        new WeaponSpec(9,  "LazerSword",      SWORD,        pal('#', 0x11AFDE, '+', 0xC8F0FC, 'g', 0x109DC7)),
        new WeaponSpec(10, "PhaseCutter",     PHASE_CUTTER, pal('#', 0x00BFDE, '+', 0xA8FAFF, 'g', 0x241B30)),
        new WeaponSpec(11, "HoloScimitar",    SWORD,        pal('#', 0xB6A4DC, '+', 0xF4F0FF, 'g', 0x222222)),
        new WeaponSpec(12, "UltonShield",     SHIELD,       pal('#', 0xB8B8B8, '+', 0xFFFFFF, 's', 0xD8D8D8)),
        new WeaponSpec(13, "Sai",             SAI,          pal('#', 0xD72222, '+', 0x4200BC, 'g', 0xB8B8B8)),
        new WeaponSpec(14, "LazerWhip",       WHIP,         pal('#', 0x16FE00, '+', 0xA8FF99, 'g', 0x222222)),
        new WeaponSpec(15, "RaiderBlade",     SWORD,        pal('#', 0x4CA436, '+', 0x8CE070, 'g', 0x4D421A)),
        new WeaponSpec(16, "HoloAxe",         AXE,          pal('#', 0x127896, '+', 0x21FCF5, 'g', 0xBCBCBC)),
        new WeaponSpec(17, "Flail",           FLAIL,        pal('#', 0x401388, '+', 0x9B64F0, 'g', 0xF7CD00, 'a', 0xD92222)),
        new WeaponSpec(18, "BrightSaber",     SABER,        pal('#', 0x2E59FD, '+', 0xFDFDFE, 'g', 0x222222)),
        new WeaponSpec(19, "DarkSaber",       SABER,        pal('#', 0xF43D3D, '+', 0xFDFDFE, 'g', 0x222222)),
        new WeaponSpec(20, "EclipseSaber",    SABER,        pal('#', 0x9966FF, '+', 0xF5EEFF, 'g', 0x222222)),
        new WeaponSpec(21, "DualBlade",       DUAL_BLADE,   pal('#', 0x78C4DA, '+', 0xFFFFFF, 'g', 0xA34833)),
        new WeaponSpec(22, "BrightHammer",    HAMMER,       pal('#', 0x00F823, '+', 0xD8FFDC, 'g', 0x222222)),
        new WeaponSpec(23, "OrbMelder",       ORB_STAFF,    pal('#', 0x9672D9, '+', 0xF2E6FF, 'g', 0xCB8CC2)),
        new WeaponSpec(24, "UltonAxe",        AXE,          pal('#', 0xB0B0B0, '+', 0xFFFFFF, 'g', 0x808080)),
        new WeaponSpec(25, "ImperialShield",  TOWER_SHIELD, pal('#', 0x183B48, '+', 0xE8F4F8, 's', 0x2F748D)),
        new WeaponSpec(26, "UltonCleaver",    CLEAVER,      pal('#', 0x00E3EF, '+', 0xE8FFFF, 's', 0x537498, 'g', 0x242038, 'a', 0xFFAD33)),
        new WeaponSpec(27, "PhotonMaul",      MAUL,         pal('#', 0xF267FF, '+', 0xFFE8FF, 'a', 0xFFAD33, 'g', 0x242038)),
        new WeaponSpec(28, "HunterDisc",      DISC,         pal('#', 0x424E65, '+', 0xABC5D9)),
        new WeaponSpec(29, "Torch",           TORCH,        pal('#', 0x596D80, '+', 0xF1F1F1, 'g', 0x2E3033))
    };

    public static void main(String[] args) throws Exception {
        Path assets = Path.of("core/src/main/assets");
        BufferedImage sheet = new BufferedImage(COLS * CELL * SCALE, ROWS * CELL * SCALE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        for (WeaponSpec spec : WEAPONS) {
            int ox = (spec.slot % COLS) * CELL * SCALE;
            int oy = (spec.slot / COLS) * CELL * SCALE;
            drawSpec(g, ox, oy, spec);
        }
        g.dispose();
        Path out = assets.resolve("hero_weapons.png");
        ImageIO.write(sheet, "png", out.toFile());
        System.out.println("Wrote " + out + " (" + sheet.getWidth() + "x" + sheet.getHeight() + ", " + WEAPONS.length + " weapons)");

        if (args.length > 0) {
            renderPreview(assets, sheet, Path.of(args[0]));
        }
    }

    private static void drawSpec(Graphics2D g, int ox, int oy, WeaponSpec spec) {
        for (int row = 0; row < CELL; row++) {
            String line = spec.pattern[row];
            for (int col = 0; col < CELL; col++) {
                char c = line.charAt(col);
                if (c == '.') continue;
                Color color = spec.palette.get(c);
                if (color == null) {
                    throw new IllegalStateException("Missing color '" + c + "' for " + spec.name);
                }
                g.setColor(color);
                g.fillRect(ox + col * SCALE, oy + row * SCALE, SCALE, SCALE);
            }
        }
    }

    private static void renderPreview(Path assets, BufferedImage weapons, Path outPath) throws Exception {
        BufferedImage commander = ImageIO.read(assets.resolve("commander.png").toFile());
        BufferedImage captain = ImageIO.read(assets.resolve("captain.png").toFile());
        BufferedImage dm3000 = ImageIO.read(assets.resolve("dm3000.png").toFile());
        BufferedImage vacCommander = ImageIO.read(assets.resolve("vacuum/commander.png").toFile());
        BufferedImage clsCommander = ImageIO.read(assets.resolve("class_armor_commander.png").toFile());
        BufferedImage clsCaptain = ImageIO.read(assets.resolve("class_armor_captain.png").toFile());

        BufferedImage preview = new BufferedImage(1040, 760, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = preview.createGraphics();
        g.setColor(new Color(22, 27, 38));
        g.fillRect(0, 0, preview.getWidth(), preview.getHeight());
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

        // Top section: all 30 weapon icons magnified 2x
        g.setColor(new Color(220, 230, 245));
        g.drawString("All 30 hero_weapons.png overlays (2x display of 4x sprites):", 16, 20);
        for (WeaponSpec spec : WEAPONS) {
            int col = spec.slot % 10;
            int row = spec.slot / 10;
            int px = 16 + col * 100;
            int py = 32 + row * 82;
            g.setColor(new Color(38, 46, 62));
            g.fillRect(px, py, 64, 64);
            int sx = (spec.slot % COLS) * CELL * SCALE;
            int sy = (spec.slot / COLS) * CELL * SCALE;
            g.drawImage(weapons, px, py, px + 64, py + 64, sx, sy, sx + 32, sy + 32, null);
            g.setColor(new Color(195, 210, 230));
            g.drawString(spec.name, px, py + 76);
        }

        // Bottom section: composite heroes with weapons across poses & armors
        g.setColor(new Color(220, 230, 245));
        g.drawString("Composite hero previews (idle, windup 13, strike 14, flipped left, vacuum, class armor):", 16, 305);

        Object[][] samples = {
            {"Cmdr + Spanner",       commander,    1, 0,  0, false, false},
            {"Cmdr + BrightSaber",   commander,    1, 18, 0, false, false},
            {"Cmdr + DarkSaber",     commander,    2, 19, 13, false, false},
            {"Cmdr + EclipseSaber",  commander,    2, 20, 14, false, false},
            {"Cmdr + UltonCleaver",  commander,    7, 26, 0, false, false},
            {"Cmdr + PhotonMaul",    vacCommander, 1, 27, 0, false, false},
            {"Cmdr Cls + Shield",    clsCommander, 0, 25, 0, true,  false},
            {"Cmdr Cls + Saber",     clsCommander, 0, 18, 14, true, false},
            {"Capt + Knuckles",      captain,      1, 1,  0, false, false},
            {"Capt + HunterDisc",    captain,      1, 28, 0, false, false},
            {"Capt + LazerWhip",     captain,      2, 14, 14, false, false},
            {"Capt + Flail (left)",  captain,      1, 17, 0, false, true},
            {"Capt + DualBlade",     captain,      3, 21, 0, false, false},
            {"Capt Cls + HoloAxe",   clsCaptain,   0, 16, 0, true,  false},
            {"DM3000 + Launcher",    dm3000,       1, 3,  0, false, false},
            {"DM3000 + Launcher(0)", dm3000,       0, 3,  14, false, false},
        };

        for (int i = 0; i < samples.length; i++) {
            String label = (String) samples[i][0];
            BufferedImage heroImg = (BufferedImage) samples[i][1];
            int tier = (Integer) samples[i][2];
            int slot = (Integer) samples[i][3];
            int pose = (Integer) samples[i][4];
            boolean cls = (Boolean) samples[i][5];
            boolean flip = (Boolean) samples[i][6];

            int col = i % 8;
            int row = i / 8;
            int px = 16 + col * 126;
            int py = 325 + row * 195;

            g.setColor(new Color(38, 46, 62));
            g.fillRect(px, py, 112, 160);

            int fw = cls ? 16 : 12;
            int fh = cls ? 16 : 15;
            int scale = 2; // 2x of 4x = 8px per logical unit
            int heroW = fw * SCALE * scale;
            int heroH = fh * SCALE * scale;
            int hx = px + (112 - heroW) / 2;
            int hy = py + 150 - heroH;

            int hsx = pose * fw * SCALE;
            int hsy = tier * fh * SCALE;
            if (!flip) {
                g.drawImage(heroImg, hx, hy, hx + heroW, hy + heroH, hsx, hsy, hsx + fw * SCALE, hsy + fh * SCALE, null);
            } else {
                g.drawImage(heroImg, hx + heroW, hy, hx, hy + heroH, hsx, hsy, hsx + fw * SCALE, hsy + fh * SCALE, null);
            }

            int dx = (pose == 14 || pose == 15) ? 1 : 0;
            int dy = pose == 13 ? -2 : ((pose == 3 || pose == 6) ? 1 : 0);
            int relX = (cls ? 8 : 6) + dx;
            int relY = (cls ? 5 : 6) + dy;
            int wx = flip ? (hx + (fw - relX - CELL) * SCALE * scale) : (hx + relX * SCALE * scale);
            int wy = hy + relY * SCALE * scale;
            int wsx = (slot % COLS) * CELL * SCALE;
            int wsy = (slot / COLS) * CELL * SCALE;
            int ww = CELL * SCALE * scale;
            if (!flip) {
                g.drawImage(weapons, wx, wy, wx + ww, wy + ww, wsx, wsy, wsx + 32, wsy + 32, null);
            } else {
                g.drawImage(weapons, wx + ww, wy, wx, wy + ww, wsx, wsy, wsx + 32, wsy + 32, null);
            }

            g.setColor(new Color(195, 210, 230));
            g.drawString(label, px, py + 175);
        }

        g.dispose();
        ImageIO.write(preview, "png", outPath.toFile());
        System.out.println("Wrote preview " + outPath);
    }
}
