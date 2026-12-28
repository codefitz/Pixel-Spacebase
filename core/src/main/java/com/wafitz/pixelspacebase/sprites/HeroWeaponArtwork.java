package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.armor.Loader;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.melee.EclipseSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.MeleeWeapon;

/** Dedicated hero weapon overlays: 8x4 grid of 32px (8x8 logical) sprites at 4x scale. */
public final class HeroWeaponArtwork {
    public static final int CELL_SIZE = 8;
    public static final int PIXEL_CELL_SIZE = 32;
    public static final int COLUMNS = 8;
    public static final int ROWS = 4;
    public static final int WEAPON_COUNT = 30;
    public static final int NONE = -1;

    public static final int SPANNER = 0;
    public static final int KNUCKLEDUSTER = 1;
    public static final int DAGGER = 2;
    public static final int DM3000_LAUNCHER = 3;
    public static final int WRENCH = 4;
    public static final int PICK_AXE = 5;
    public static final int SPEAR = 6;
    public static final int REPULSOR_BATON = 7;
    public static final int DIRK = 8;
    public static final int LAZER_SWORD = 9;
    public static final int PHASE_CUTTER = 10;
    public static final int HOLO_SCIMITAR = 11;
    public static final int ULTON_SHIELD = 12;
    public static final int SAI = 13;
    public static final int LAZER_WHIP = 14;
    public static final int GNOLL_SWORD = 15;
    public static final int HOLO_AXE = 16;
    public static final int FLAIL = 17;
    public static final int BRIGHT_SABER = 18;
    public static final int DARK_SABER = 19;
    public static final int ECLIPSE_SABER = 20;
    public static final int DUALBLADE = 21;
    public static final int BRIGHT_HAMMER = 22;
    public static final int ORB_MELDER = 23;
    public static final int ULTONAXE = 24;
    public static final int GNOLLSHIELD = 25;
    public static final int ULTON_CLEAVER = 26;
    public static final int PHOTON_MAUL = 27;
    public static final int HUNTERDISC = 28;
    public static final int TORCH = 29;

    private HeroWeaponArtwork() { }

    public static boolean usesShapeshifterGreenForm(Hero hero, KindOfWeapon weapon) {
        if (hero == null || weapon == null) return false;
        if (weapon.isMirrored()) return true;
        return weapon instanceof MeleeWeapon && ((MeleeWeapon) weapon).isWeaponShape(hero);
    }

    public static int slot(KindOfWeapon weapon) {
        if (weapon == null || weapon instanceof LoaderArm) return NONE;
        if (weapon instanceof EclipseSaber) return ECLIPSE_SABER;
        return slotForImage(weapon.image());
    }

    public static int slotForImage(int weaponImage) {
        if (weaponImage == ItemSpriteSheet.SPANNER) return SPANNER;
        if (weaponImage == ItemSpriteSheet.KNUCKLEDUSTER) return KNUCKLEDUSTER;
        if (weaponImage == ItemSpriteSheet.DAGGER) return DAGGER;
        if (weaponImage == ItemSpriteSheet.DM3000_ROCKET_LAUNCHER) return DM3000_LAUNCHER;
        if (weaponImage == ItemSpriteSheet.WRENCH) return WRENCH;
        if (weaponImage == ItemSpriteSheet.PICK_AXE) return PICK_AXE;
        if (weaponImage == ItemSpriteSheet.SPEAR) return SPEAR;
        if (weaponImage == ItemSpriteSheet.REPULSOR_BATON) return REPULSOR_BATON;
        if (weaponImage == ItemSpriteSheet.DIRK) return DIRK;
        if (weaponImage == ItemSpriteSheet.LAZER_SWORD) return LAZER_SWORD;
        if (weaponImage == ItemSpriteSheet.PHASE_CUTTER) return PHASE_CUTTER;
        if (weaponImage == ItemSpriteSheet.HOLO_SCIMITAR) return HOLO_SCIMITAR;
        if (weaponImage == ItemSpriteSheet.ULTON_SHIELD) return ULTON_SHIELD;
        if (weaponImage == ItemSpriteSheet.SAI) return SAI;
        if (weaponImage == ItemSpriteSheet.LAZER_WHIP) return LAZER_WHIP;
        if (weaponImage == ItemSpriteSheet.GNOLL_SWORD) return GNOLL_SWORD;
        if (weaponImage == ItemSpriteSheet.HOLO_AXE) return HOLO_AXE;
        if (weaponImage == ItemSpriteSheet.FLAIL) return FLAIL;
        if (weaponImage == ItemSpriteSheet.BRIGHT_SABER) return BRIGHT_SABER;
        if (weaponImage == ItemSpriteSheet.DARK_SABER) return DARK_SABER;
        if (weaponImage == ItemSpriteSheet.DUALBLADE) return DUALBLADE;
        if (weaponImage == ItemSpriteSheet.BRIGHT_HAMMER) return BRIGHT_HAMMER;
        if (weaponImage == ItemSpriteSheet.ORB_MELDER) return ORB_MELDER;
        if (weaponImage == ItemSpriteSheet.ULTONAXE) return ULTONAXE;
        if (weaponImage == ItemSpriteSheet.GNOLLSHIELD) return GNOLLSHIELD;
        if (weaponImage == ItemSpriteSheet.ULTON_CLEAVER) return ULTON_CLEAVER;
        if (weaponImage == ItemSpriteSheet.PHOTON_MAUL) return PHOTON_MAUL;
        if (weaponImage == ItemSpriteSheet.HUNTERDISC) return HUNTERDISC;
        if (weaponImage == ItemSpriteSheet.TORCH) return TORCH;
        return NONE;
    }

    public static int overlaySlot(Hero hero, boolean rescueArtwork, boolean itemForm) {
        if (hero == null || rescueArtwork || itemForm) return NONE;
        if (hero.belongings.armor instanceof Loader || hero.belongings.armor instanceof HoverPod) return NONE;
        KindOfWeapon weapon = hero.meleeWeapon();
        if (weapon == null || weapon instanceof LoaderArm) return NONE;
        if (usesShapeshifterGreenForm(hero, weapon)) return NONE;
        boolean classArmor = hero.belongings.armor != null && hero.belongings.armor.isClassArmor();
        // DM3000's Reactor Chassis class armor already renders its integrated launcher arm.
        if (classArmor && hero.heroClass == HeroClass.DM3000 && weapon instanceof DM3000Launcher) {
            return NONE;
        }
        return slot(weapon);
    }
}
