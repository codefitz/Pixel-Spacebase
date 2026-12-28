package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.Torch;
import com.wafitz.pixelspacebase.items.armor.DM3000Armor;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.armor.Loader;
import com.wafitz.pixelspacebase.items.armor.PowerSuit;
import com.wafitz.pixelspacebase.items.armor.PrisonJumpsuit;
import com.wafitz.pixelspacebase.items.armor.SpaceWizard;
import com.wafitz.pixelspacebase.items.armor.Uniform;
import com.wafitz.pixelspacebase.items.quest.ScrewDriver;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightHammer;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.melee.DarkSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.Dirk;
import com.wafitz.pixelspacebase.items.weapon.melee.DualBlade;
import com.wafitz.pixelspacebase.items.weapon.melee.EclipseSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.Flail;
import com.wafitz.pixelspacebase.items.weapon.melee.HoloAxe;
import com.wafitz.pixelspacebase.items.weapon.melee.HoloScimitar;
import com.wafitz.pixelspacebase.items.weapon.melee.ImperialShield;
import com.wafitz.pixelspacebase.items.weapon.melee.Knuckles;
import com.wafitz.pixelspacebase.items.weapon.melee.LazerSword;
import com.wafitz.pixelspacebase.items.weapon.melee.LazerWhip;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.MCPickAxe;
import com.wafitz.pixelspacebase.items.weapon.melee.OrbMelder;
import com.wafitz.pixelspacebase.items.weapon.melee.PhaseCutter;
import com.wafitz.pixelspacebase.items.weapon.melee.PhotonMaul;
import com.wafitz.pixelspacebase.items.weapon.melee.RaiderBlade;
import com.wafitz.pixelspacebase.items.weapon.melee.RepulsorBaton;
import com.wafitz.pixelspacebase.items.weapon.melee.Sai;
import com.wafitz.pixelspacebase.items.weapon.melee.Spanner;
import com.wafitz.pixelspacebase.items.weapon.melee.Spear;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonAxe;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonCleaver;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonShield;
import com.wafitz.pixelspacebase.items.weapon.melee.Wrench;
import com.wafitz.pixelspacebase.items.weapon.missiles.HunterDisc;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.zip.InflaterInputStream;

import static org.junit.Assert.*;

public class HeroWeaponArtworkTest {

    @Test
    public void weaponSheetHasExpectedDimensionsAndEverySlotPopulated() throws Exception {
        RgbaImage sheet = decodePng("src/main/assets/hero_weapons.png");
        assertEquals(HeroWeaponArtwork.COLUMNS * HeroWeaponArtwork.PIXEL_CELL_SIZE, sheet.width);
        assertEquals(HeroWeaponArtwork.ROWS * HeroWeaponArtwork.PIXEL_CELL_SIZE, sheet.height);

        for (int slot = 0; slot < HeroWeaponArtwork.WEAPON_COUNT; slot++) {
            assertTrue("Weapon slot " + slot + " is empty", countOpaquePixels(sheet, slot) > 0);
        }

        // Verify weapons retain their original colours rather than shapeshifter green.
        assertTrue(hasColor(sheet, HeroWeaponArtwork.BRIGHT_SABER, 0x2E59FD));
        assertTrue(hasColor(sheet, HeroWeaponArtwork.DARK_SABER, 0xF43D3D));
        assertTrue(hasColor(sheet, HeroWeaponArtwork.ECLIPSE_SABER, 0x9966FF));
        assertTrue(hasColor(sheet, HeroWeaponArtwork.WRENCH, 0xE24D4D));
        assertTrue(hasColor(sheet, HeroWeaponArtwork.DM3000_LAUNCHER, 0xE0A000));
    }

    @Test
    public void everyEquippableWeaponMapsToValidOverlaySlot() {
        KindOfWeapon[] weapons = {
            new Spanner(), new Knuckles(), new Dagger(), new DM3000Launcher(),
            new Wrench(), new ScrewDriver(), new MCPickAxe(), new Spear(),
            new RepulsorBaton(), new Dirk(), new LazerSword(), new PhaseCutter(),
            new HoloScimitar(), new UltonShield(), new Sai(), new LazerWhip(),
            new RaiderBlade(), new HoloAxe(), new Flail(), new BrightSaber(),
            new DarkSaber(), new EclipseSaber(), new DualBlade(), new BrightHammer(),
            new OrbMelder(), new UltonAxe(), new ImperialShield(), new UltonCleaver(),
            new PhotonMaul(), new HunterDisc(), new Torch()
        };

        for (KindOfWeapon weapon : weapons) {
            int slot = HeroWeaponArtwork.slot(weapon);
            assertTrue("Missing overlay slot for " + weapon.getClass().getSimpleName(),
                    slot >= 0 && slot < HeroWeaponArtwork.WEAPON_COUNT);
        }

        assertEquals(HeroWeaponArtwork.NONE, HeroWeaponArtwork.slot(new LoaderArm()));
        assertNotEquals(HeroWeaponArtwork.slot(new BrightSaber()), HeroWeaponArtwork.slot(new DarkSaber()));
        assertNotEquals(HeroWeaponArtwork.slot(new BrightSaber()), HeroWeaponArtwork.slot(new EclipseSaber()));
        assertEquals(HeroWeaponArtwork.WRENCH, HeroWeaponArtwork.slot(new ScrewDriver()));
    }

    @Test
    public void overlayAppliesToAllNonShapeshifterHeroesAndPreservesShapeshifterGreenForms() {
        Hero commander = hero(HeroClass.COMMANDER);
        commander.belongings.weapon = new DarkSaber();
        assertEquals(HeroWeaponArtwork.DARK_SABER, HeroWeaponArtwork.overlaySlot(commander, false, false));

        commander.belongings.armor = new Uniform();
        assertEquals(HeroWeaponArtwork.DARK_SABER, HeroWeaponArtwork.overlaySlot(commander, false, false));

        commander.belongings.armor = new HunterSpaceSuit();
        assertEquals(HeroWeaponArtwork.DARK_SABER, HeroWeaponArtwork.overlaySlot(commander, false, false));

        commander.belongings.armor = new PrisonJumpsuit();
        assertEquals(HeroWeaponArtwork.DARK_SABER, HeroWeaponArtwork.overlaySlot(commander, false, false));

        commander.belongings.armor = new PowerSuit();
        assertEquals(HeroWeaponArtwork.DARK_SABER, HeroWeaponArtwork.overlaySlot(commander, false, false));

        // Rescue artwork, item form, HoverPod, Loader, and unarmed hide the overlay.
        assertEquals(HeroWeaponArtwork.NONE, HeroWeaponArtwork.overlaySlot(commander, true, false));
        assertEquals(HeroWeaponArtwork.NONE, HeroWeaponArtwork.overlaySlot(commander, false, true));

        commander.belongings.armor = new HoverPod();
        assertEquals(HeroWeaponArtwork.NONE, HeroWeaponArtwork.overlaySlot(commander, false, false));

        commander.belongings.armor = new Loader();
        commander.belongings.weapon = new LoaderArm();
        assertEquals(HeroWeaponArtwork.NONE, HeroWeaponArtwork.overlaySlot(commander, false, false));

        Hero captain = hero(HeroClass.CAPTAIN);
        captain.belongings.weapon = new HunterDisc();
        captain.belongings.armor = new SpaceWizard();
        assertEquals(HeroWeaponArtwork.HUNTERDISC, HeroWeaponArtwork.overlaySlot(captain, false, false));

        Hero dm3000 = hero(HeroClass.DM3000);
        dm3000.belongings.weapon = new DM3000Launcher();
        assertEquals(HeroWeaponArtwork.DM3000_LAUNCHER, HeroWeaponArtwork.overlaySlot(dm3000, false, false));
        dm3000.belongings.armor = new DM3000Armor();
        assertEquals(HeroWeaponArtwork.NONE, HeroWeaponArtwork.overlaySlot(dm3000, false, false));

        Hero shapeshifter = hero(HeroClass.SHAPESHIFTER);
        shapeshifter.belongings.weapon = new Dagger();
        assertTrue(HeroWeaponArtwork.usesShapeshifterGreenForm(shapeshifter, shapeshifter.belongings.weapon));
        assertEquals(HeroWeaponArtwork.NONE, HeroWeaponArtwork.overlaySlot(shapeshifter, false, false));

        assertEquals("shapeshifter_forms/hammer.png", HeroSprite.mirrorSheet(ItemSpriteSheet.PHOTON_MAUL));
        assertEquals("shapeshifter_forms/axe.png", HeroSprite.mirrorSheet(ItemSpriteSheet.ULTON_CLEAVER));
    }

    private static Hero hero(HeroClass heroClass) {
        Hero hero = new Hero();
        hero.heroClass = heroClass;
        return hero;
    }

    private static int countOpaquePixels(RgbaImage sheet, int slot) {
        int left = (slot % HeroWeaponArtwork.COLUMNS) * HeroWeaponArtwork.PIXEL_CELL_SIZE;
        int top = (slot / HeroWeaponArtwork.COLUMNS) * HeroWeaponArtwork.PIXEL_CELL_SIZE;
        int count = 0;
        for (int y = 0; y < HeroWeaponArtwork.PIXEL_CELL_SIZE; y++) {
            for (int x = 0; x < HeroWeaponArtwork.PIXEL_CELL_SIZE; x++) {
                if ((sheet.argb(left + x, top + y) >>> 24) >= 128) count++;
            }
        }
        return count;
    }

    private static boolean hasColor(RgbaImage sheet, int slot, int expectedRgb) {
        int left = (slot % HeroWeaponArtwork.COLUMNS) * HeroWeaponArtwork.PIXEL_CELL_SIZE;
        int top = (slot / HeroWeaponArtwork.COLUMNS) * HeroWeaponArtwork.PIXEL_CELL_SIZE;
        for (int y = 0; y < HeroWeaponArtwork.PIXEL_CELL_SIZE; y++) {
            for (int x = 0; x < HeroWeaponArtwork.PIXEL_CELL_SIZE; x++) {
                int argb = sheet.argb(left + x, top + y);
                if ((argb >>> 24) >= 128 && (argb & 0xFFFFFF) == expectedRgb) return true;
            }
        }
        return false;
    }

    private static final class RgbaImage {
        final int width;
        final int height;
        final byte[] rgba;

        RgbaImage(int width, int height, byte[] rgba) {
            this.width = width;
            this.height = height;
            this.rgba = rgba;
        }

        int argb(int x, int y) {
            int i = (y * width + x) * 4;
            int r = rgba[i] & 0xFF;
            int g = rgba[i + 1] & 0xFF;
            int b = rgba[i + 2] & 0xFF;
            int a = rgba[i + 3] & 0xFF;
            return (a << 24) | (r << 16) | (g << 8) | b;
        }
    }

    private static RgbaImage decodePng(String path) throws Exception {
        try (DataInputStream in = new DataInputStream(new FileInputStream(path))) {
            assertEquals(0x89504E470D0A1A0AL, in.readLong());
            int width = 0, height = 0;
            ByteArrayOutputStream idat = new ByteArrayOutputStream();
            while (true) {
                int len = in.readInt();
                int type = in.readInt();
                byte[] data = new byte[len];
                in.readFully(data);
                in.readInt(); // CRC
                if (type == 0x49484452) { // IHDR
                    DataInputStream ihdr = new DataInputStream(new ByteArrayInputStream(data));
                    width = ihdr.readInt();
                    height = ihdr.readInt();
                    assertEquals(8, ihdr.readUnsignedByte()); // bit depth
                    assertEquals(6, ihdr.readUnsignedByte()); // RGBA
                } else if (type == 0x49444154) { // IDAT
                    idat.write(data);
                } else if (type == 0x49454E44) { // IEND
                    break;
                }
            }
            int stride = width * 4;
            byte[] rgba = new byte[height * stride];
            byte[] raw = new byte[height * (stride + 1)];
            try (InflaterInputStream z = new InflaterInputStream(new ByteArrayInputStream(idat.toByteArray()))) {
                int off = 0;
                while (off < raw.length) {
                    int n = z.read(raw, off, raw.length - off);
                    assertTrue(n > 0);
                    off += n;
                }
            }
            for (int y = 0; y < height; y++) {
                int filter = raw[y * (stride + 1)] & 0xFF;
                int rowStart = y * stride;
                int srcStart = y * (stride + 1) + 1;
                for (int i = 0; i < stride; i++) {
                    int xVal = raw[srcStart + i] & 0xFF;
                    int a = i >= 4 ? (rgba[rowStart + i - 4] & 0xFF) : 0;
                    int b = y > 0 ? (rgba[rowStart - stride + i] & 0xFF) : 0;
                    int c = (i >= 4 && y > 0) ? (rgba[rowStart - stride + i - 4] & 0xFF) : 0;
                    int recon;
                    switch (filter) {
                        case 0: recon = xVal; break;
                        case 1: recon = xVal + a; break;
                        case 2: recon = xVal + b; break;
                        case 3: recon = xVal + ((a + b) >>> 1); break;
                        case 4: recon = xVal + paeth(a, b, c); break;
                        default: throw new AssertionError("Unsupported PNG filter " + filter);
                    }
                    rgba[rowStart + i] = (byte) recon;
                }
            }
            return new RgbaImage(width, height, rgba);
        }
    }

    private static int paeth(int a, int b, int c) {
        int p = a + b - c;
        int pa = Math.abs(p - a);
        int pb = Math.abs(p - b);
        int pc = Math.abs(p - c);
        if (pa <= pb && pa <= pc) return a;
        return pb <= pc ? b : c;
    }
}
