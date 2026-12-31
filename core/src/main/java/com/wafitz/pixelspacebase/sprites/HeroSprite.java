/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015  Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2016 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.wafitz.pixelspacebase.sprites;

import android.graphics.RectF;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.buffs.Burning;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.armor.Loader;
import com.wafitz.pixelspacebase.items.armor.PrisonJumpsuit;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;

public class HeroSprite extends CharSprite {

    private static final int FRAME_WIDTH = 12;
    private static final int FRAME_HEIGHT = 15;
    private static final int MIRROR_FRAME_WIDTH = 16;

    private static final int RUN_FRAMERATE = 20;
    private static final int HOVERPOD_FRAME_SIZE = 20;
    private static final float LOADER_FRAME_SCALE = 20f / 28f;
    // Hunter weapon forms need the full horizontal span for outstretched arms.
    private static final float HUNTER_FRAME_WIDTH_SCALE = 18f / (FRAME_HEIGHT - 2);
    private static final float HUNTER_FRAME_HEIGHT_SCALE = 16f / (FRAME_HEIGHT - 2);
    // Top-left of the weapon cell in displayed hero units. Each row follows
    // idle, six running frames, wind-up, strike, recoil, operate, fly and read.
    private static final PointF[] STANDARD_WEAPON = {
            new PointF(8, 5), new PointF(7, 5), new PointF(7, 6), new PointF(8, 5),
            new PointF(8, 4), new PointF(8, 5), new PointF(8, 5),
            new PointF(9, 4), new PointF(9, 3), new PointF(8, 4),
            new PointF(7, 5), new PointF(8, 5), new PointF(8, 5)
    };
    private static final PointF[] HUNTER_WEAPON = {
            new PointF(8, 5), new PointF(8, 5), new PointF(8, 6), new PointF(8, 6),
            new PointF(8, 5), new PointF(8, 6), new PointF(8, 5),
            new PointF(9, 5), new PointF(10, 4), new PointF(9, 5),
            new PointF(9, 5), new PointF(8, 5), new PointF(8, 6)
    };
    private static final PointF[] CLASS_WEAPON = {
            new PointF(8, 5), new PointF(9, 5), new PointF(9, 5), new PointF(8, 5),
            new PointF(8, 5), new PointF(8, 5), new PointF(8, 5),
            new PointF(11, 5), new PointF(12, 1.5f), new PointF(10, 4),
            new PointF(9, 4), new PointF(9, 5), new PointF(9, 4)
    };

    private static TextureFilm tiers;

    private Animation fly;
    private Animation read;
    private boolean itemForm;
    private boolean restoringHeroForm;
    private boolean hunterSuitForm;
    private boolean loaderSuitForm;
    private boolean classArmorForm;
    private String indoorSheet;
    private String mirroredSheetPath;
    private boolean helmetOn;
    private int weaponOverlaySlot = HeroWeaponArtwork.NONE;
    private WeaponOverlay weaponOverlay;

    public static boolean needsHelmet(Hero hero, Level level) {
        if (hero.heroClass == HeroClass.DM3000 || hero.belongings.armor == null
                || !hero.belongings.armor.providesLifeSupport()) return false;
        int cell = hero.pos;
        return level != null && level.insideMap(cell)
                && (level.map[cell] == Terrain.CHASM || level.isOpenToVacuum(cell));
    }

    private static final int HUNTER_ROW = 3;
    private static final int JUMPSUIT_ROW = 7;

    public static int armorRow(Hero hero) {
        return hero.belongings.armor instanceof PrisonJumpsuit && !hero.belongings.armor.isClassArmor()
                ? JUMPSUIT_ROW : hero.tier();
    }

    private boolean showHelmet() {
        return hunterSuitForm || needsHelmet((Hero) ch, SpacebaseRun.level);
    }

    public static boolean wearingHelmet(Hero hero) {
        return hero.sprite instanceof HeroSprite && ((HeroSprite) hero.sprite).helmetOn;
    }

    private static String suitSheet(String sheet, boolean helmet) {
        return helmet ? "vacuum/" + sheet : sheet;
    }

    private void equipSheet(String sheet) {
        indoorSheet = sheet;
        helmetOn = showHelmet();
        texture(suitSheet(sheet, helmetOn));
    }

    @Override
    public void frame(RectF frame) {
        if (hunterSuitForm) {
            RectF fittedFrame = new RectF(frame);
            fittedFrame.inset(mirroredSheetPath == null ? 1f / texture.logicalWidth() : 0,
                    1f / texture.logicalHeight());
            super.frame(fittedFrame);
            width *= HUNTER_FRAME_WIDTH_SCALE;
            height *= HUNTER_FRAME_HEIGHT_SCALE;
            updateVertices();
        } else {
            super.frame(frame);
            if (loaderSuitForm) {
                width *= LOADER_FRAME_SCALE;
                height *= LOADER_FRAME_SCALE;
                updateVertices();
            }
        }
    }

    public HeroSprite() {
        super();

        link(SpacebaseRun.hero);

        texture(PixelDungeonSkins.heroSheet(SpacebaseRun.hero.heroClass));
        updateArmor();

        if (HunterSpaceSuit.jetpackEnabled(SpacebaseRun.hero))
            add(State.LEVITATING);

        if (ch.isAlive())
            idle();
        else
            die();
    }

    public void updateArmor() {
        itemForm = false;
        indoorSheet = null;
        mirroredSheetPath = null;
        helmetOn = false;
        classArmorForm = false;
        resetSuitScale();
        resetColor();
        Hero hero = (Hero) ch;
        boolean classArmor = hero.belongings.armor != null && hero.belongings.armor.isClassArmor();
        hunterSuitForm = !classArmor && !PixelDungeonSkins.active()
                && hero.belongings.armor instanceof HunterSpaceSuit;
        loaderSuitForm = !classArmor && !PixelDungeonSkins.active()
                && hero.belongings.armor instanceof Loader;
        if (!PixelDungeonSkins.active() && classArmor) {
            classArmorForm = true;
            updateClassArmor(hero.heroClass);
            syncWeaponOverlay();
            applySavedItemForm(hero);
            return;
        }
        if (loaderSuitForm) {
            updateLoader(hero.heroClass);
            syncWeaponOverlay();
            applySavedItemForm(hero);
            return;
        }
        if (!PixelDungeonSkins.active() && hero.belongings.armor instanceof HoverPod) {
            updateHoverPod(hero.heroClass);
            syncWeaponOverlay();
            applySavedItemForm(hero);
            return;
        }
        boolean rescueArtwork = PixelDungeonSkins.active();
        boolean mirrored = !rescueArtwork && HeroWeaponArtwork.usesShapeshifterGreenForm(hero, hero.meleeWeapon());
        if (rescueArtwork) {
            texture(PixelDungeonSkins.heroSheet(hero.heroClass));
        } else {
            mirroredSheetPath = mirrored ? mirrorSheet(hero.meleeWeapon().image()) : null;
            equipSheet(mirrored ? mirroredSheetPath : hero.heroClass.spritesheet());
        }

        TextureFilm tierAtlas = rescueArtwork || mirrored
                ? new TextureFilm(texture, texture.logicalWidth(), FRAME_HEIGHT) : tiers();
        int armorTier = rescueArtwork ? Math.max(0, Math.min(6, hero.tier())) : armorRow(hero);
        int frameWidth = mirrored ? MIRROR_FRAME_WIDTH : FRAME_WIDTH;
        TextureFilm film = new TextureFilm(tierAtlas, armorTier, frameWidth, FRAME_HEIGHT);

        configureSuitAnimations(film);
        syncWeaponOverlay();
        applySavedItemForm(hero);
        place(ch.pos);
    }

    static String mirrorSheet(int weaponImage) {
        if (weaponImage == ItemSpriteSheet.DAGGER
                || weaponImage == ItemSpriteSheet.DIRK
                || weaponImage == ItemSpriteSheet.SAI) return "shapeshifter_forms/dagger.png";
        if (weaponImage == ItemSpriteSheet.BRIGHT_HAMMER
                || weaponImage == ItemSpriteSheet.ORB_MELDER
                || weaponImage == ItemSpriteSheet.REPULSOR_BATON
                || weaponImage == ItemSpriteSheet.PHOTON_MAUL) return "shapeshifter_forms/hammer.png";
        if (weaponImage == ItemSpriteSheet.HOLO_AXE
                || weaponImage == ItemSpriteSheet.ULTONAXE
                || weaponImage == ItemSpriteSheet.PICK_AXE
                || weaponImage == ItemSpriteSheet.ULTON_CLEAVER) return "shapeshifter_forms/axe.png";
        if (weaponImage == ItemSpriteSheet.GNOLLSHIELD
                || weaponImage == ItemSpriteSheet.ULTON_SHIELD) return "shapeshifter_forms/shield.png";
        if (weaponImage == ItemSpriteSheet.SPANNER
                || weaponImage == ItemSpriteSheet.WRENCH) return "shapeshifter_forms/wrench.png";
        if (weaponImage == ItemSpriteSheet.SPEAR) return "shapeshifter_forms/spear.png";
        if (weaponImage == ItemSpriteSheet.FLAIL) return "shapeshifter_forms/flail.png";
        if (weaponImage == ItemSpriteSheet.LAZER_WHIP) return "shapeshifter_forms/whip.png";
        if (weaponImage == ItemSpriteSheet.KNUCKLEDUSTER) return "shapeshifter_forms/fist.png";
        if (weaponImage == ItemSpriteSheet.DUALBLADE) return "shapeshifter_forms/dual_blade.png";
        return "shapeshifter_forms/sword.png";
    }

    private void updateClassArmor(HeroClass heroClass) {
        equipSheet(ClassArmorArtwork.sheet(heroClass));
        configureSuitAnimations(new TextureFilm(texture,
                ClassArmorArtwork.FRAME_SIZE, ClassArmorArtwork.FRAME_SIZE));
        place(ch.pos);
    }

    private void updateHoverPod(HeroClass heroClass) {
        switch (heroClass) {
            case COMMANDER: texture(Assets.HOVERPOD_COMMANDER); break;
            case DM3000: texture(Assets.HOVERPOD_DM3000); break;
            case CAPTAIN: texture(Assets.HOVERPOD_CAPTAIN); break;
            default: texture(Assets.HOVERPOD_SHAPESHIFTER); break;
        }
        // Dedicated 80px frames retain a readable pilot and canopy beyond the 64px tile.
        configureSuitAnimations(new TextureFilm(texture, HOVERPOD_FRAME_SIZE, HOVERPOD_FRAME_SIZE));
        place(ch.pos);
    }

    private void configureSuitAnimations(TextureFilm film) {
        idle = new Animation(1, true);
        idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);

        run = new Animation(RUN_FRAMERATE, true);
        run.frames(film, 2, 3, 4, 5, 6, 7);

        die = new Animation(20, false);
        die.frames(film, 8, 9, 10, 11, 12, 11);

        attack = new Animation(15, false);
        attack.frames(film, 13, 14, 15, 0);

        zap = attack.clone();

        operate = new Animation(8, false);
        operate.frames(film, 16, 17, 16, 17);

        fly = new Animation(1, true);
        fly.frames(film, 18);

        read = new Animation(20, false);
        read.frames(film, 19, 20, 20, 20, 20, 20, 20, 20, 20, 19);
        idle();
    }

    private void applySavedItemForm(Hero hero) {
        if (restoringHeroForm) return;
        com.wafitz.pixelspacebase.actors.buffs.Shapeshifted shifted = hero.buff(
                com.wafitz.pixelspacebase.actors.buffs.Shapeshifted.class);
        if (shifted != null) shifted.fx(true);
    }

    private void resetSuitScale() {
        scale.set(1f);
        origin.set(0f, 0f);
    }

    private void updateLoader(HeroClass heroClass) {
        switch (heroClass) {
            case COMMANDER: texture(Assets.LOADER_COMMANDER); break;
            case DM3000: texture(Assets.LOADER_DM3000); break;
            case CAPTAIN: texture(Assets.LOADER_CAPTAIN); break;
            default: texture(Assets.LOADER_SHAPESHIFTER); break;
        }
        // Keep the wide claw gutter; frame() scales the chassis to roughly the Hoverpod's size.
        TextureFilm film = new TextureFilm(texture, 48, 28);
        idle = new Animation(4, true);
        idle.frames(film, 0, 1);
        run = new Animation(8, true);
        run.frames(film, 2, 3, 4, 5);
        attack = new Animation(10, false);
        attack.frames(film, 6, 7, 0);
        zap = attack.clone();
        operate = new Animation(8, false);
        operate.frames(film, 8, 9, 8, 9);
        die = new Animation(10, false);
        die.frames(film, 10, 11);
        fly = new Animation(1, true);
        fly.frames(film, 0);
        read = operate.clone();
        idle();
        place(ch.pos);
    }

    public void shapeshiftToItem(int itemImage) {
        itemForm = true;
        indoorSheet = null;
        mirroredSheetPath = null;
        helmetOn = false;
        hunterSuitForm = false;
        loaderSuitForm = false;
        classArmorForm = false;
        weaponOverlaySlot = HeroWeaponArtwork.NONE;
        resetSuitScale();

        texture(PixelDungeonSkins.itemSheet(itemImage));
        TextureFilm film = new TextureFilm(texture, ItemSprite.SIZE, ItemSprite.SIZE);

        idle = new Animation(1, true);
        idle.frames(film, PixelDungeonSkins.itemFrame(itemImage));

        run = idle.clone();
        die = idle.clone();
        attack = idle.clone();
        zap = idle.clone();
        operate = idle.clone();
        fly = idle.clone();
        read = idle.clone();

        idle();
        place(ch.pos);
    }

    public void restoreHeroForm() {
        if (itemForm) {
            texture(PixelDungeonSkins.heroSheet(SpacebaseRun.hero.heroClass));
            // Buff.detach removes the buff after fx(false); do not reapply it during this update.
            restoringHeroForm = true;
            try { updateArmor(); }
            finally { restoringHeroForm = false; }
            idle();
        }
    }

    @Override
    public void place(int p) {
        super.place(p);
        Camera.main.target = this;
    }

    @Override
    public void move(int from, int to) {
        super.move(from, to);
        if (ch.flying) {
            play(fly);
        }
        Camera.main.target = this;
    }

    @Override
    public void jump(int from, int to, Callback callback) {
        super.jump(from, to, callback);
        play(fly);
    }

    public void read() {
        animCallback = new Callback() {
            @Override
            public void call() {
                idle();
                ch.onOperateComplete();
            }
        };
        play(read);
    }

    @Override
    public void bloodBurstA(PointF from, int damage) {
        //Does nothing.

		/*
         * This is both for visual clarity, and also for content ratings regarding violence
		 * towards human characters. The heroes are the only human or human-like characters which
		 * participate in combat, so removing all blood associated with them is a simple way to
		 * reduce the violence rating of the game.
		 */
    }

    public void updateWeapon() {
        if (!(ch instanceof Hero)) return;
        Hero hero = (Hero) ch;
        boolean wantsMirrored = !itemForm && !classArmorForm && !loaderSuitForm
                && !PixelDungeonSkins.active()
                && !(hero.belongings.armor instanceof HoverPod)
                && HeroWeaponArtwork.usesShapeshifterGreenForm(hero, hero.meleeWeapon());
        String desiredMirrorSheet = wantsMirrored ? mirrorSheet(hero.meleeWeapon().image()) : null;
        if ((desiredMirrorSheet == null) != (mirroredSheetPath == null)
                || (desiredMirrorSheet != null && !desiredMirrorSheet.equals(mirroredSheetPath))) {
            updateArmor();
            return;
        }
        syncWeaponOverlay();
    }

    private void syncWeaponOverlay() {
        if (!(ch instanceof Hero)) {
            weaponOverlaySlot = HeroWeaponArtwork.NONE;
            return;
        }
        Hero hero = (Hero) ch;
        int slot = HeroWeaponArtwork.overlaySlot(hero, PixelDungeonSkins.active(), itemForm);
        if (slot == weaponOverlaySlot && (slot == HeroWeaponArtwork.NONE || weaponOverlay != null)) {
            return;
        }
        weaponOverlaySlot = slot;
        if (slot != HeroWeaponArtwork.NONE) {
            if (weaponOverlay == null) {
                weaponOverlay = new WeaponOverlay();
            }
            weaponOverlay.showSlot(slot);
        }
    }

    @Override
    public void update() {
        updateWeapon();
        if (indoorSheet != null && helmetOn != showHelmet()) {
            helmetOn = !helmetOn;
            // Identical frame grids let us keep the current animation and its callback.
            texture = TextureCache.get(suitSheet(indoorSheet, helmetOn));
        }
        boolean plasma = ch.isAlive() && !ch.flying && SpacebaseRun.level != null
                && SpacebaseRun.level.isPlasmaCell(ch.pos);
        if (plasma && burning == null) add(State.BURNING);
        else if (!plasma && burning != null && ch.buff(Burning.class) == null) remove(State.BURNING);

        sleeping = ch.isAlive() && ((Hero) ch).resting;

        super.update();
    }

    @Override
    public void draw() {
        super.draw();
        drawWeaponOverlay();
    }

    private void drawWeaponOverlay() {
        if (weaponOverlay == null || weaponOverlaySlot == HeroWeaponArtwork.NONE) return;
        if (!visible || curAnim == die || (ch != null && !ch.isAlive())) return;

        int pose = 0;
        if (curAnim == run) pose = 1 + curFrame;
        // Attack and zap end on the idle frame.
        else if ((curAnim == attack || curAnim == zap) && curFrame < 3) pose = 7 + curFrame;
        else if (curAnim == operate) pose = 10;
        else if (curAnim == fly) pose = 11;
        else if (curAnim == read) pose = 12;

        PointF[] origins = hunterSuitForm ? HUNTER_WEAPON : classArmorForm ? CLASS_WEAPON : STANDARD_WEAPON;
        float localX = origins[pose].x;
        float localY = origins[pose].y;
        if (weaponOverlaySlot == HeroWeaponArtwork.HUNTERDISC) {
            localX -= 1f;
            localY += 1f;
        }

        if (flipHorizontal) {
            localX = width - localX - weaponOverlay.width;
        }

        weaponOverlay.camera = camera();
        weaponOverlay.setFlipHorizontal(flipHorizontal);
        weaponOverlay.scale.set(scale.x, scale.y);
        weaponOverlay.x = x + localX * scale.x;
        weaponOverlay.y = y + localY * scale.y;
        weaponOverlay.rm = rm;
        weaponOverlay.gm = gm;
        weaponOverlay.bm = bm;
        weaponOverlay.am = am;
        weaponOverlay.ra = ra;
        weaponOverlay.ga = ga;
        weaponOverlay.ba = ba;
        weaponOverlay.aa = aa;
        weaponOverlay.draw();
    }

    @Override
    public void destroy() {
        if (weaponOverlay != null) {
            weaponOverlay.destroy();
            weaponOverlay = null;
        }
        super.destroy();
    }

    private static final class WeaponOverlay extends Image {
        WeaponOverlay() {
            super(Assets.HERO_WEAPONS);
        }

        void showSlot(int slot) {
            int left = (slot % HeroWeaponArtwork.COLUMNS) * HeroWeaponArtwork.CELL_SIZE;
            int top = (slot / HeroWeaponArtwork.COLUMNS) * HeroWeaponArtwork.CELL_SIZE;
            frame(left, top, HeroWeaponArtwork.CELL_SIZE, HeroWeaponArtwork.CELL_SIZE);
        }

        void setFlipHorizontal(boolean flip) {
            if (flipHorizontal != flip) {
                flipHorizontal = flip;
                updateFrame();
            }
        }
    }

    public boolean sprint(boolean on) {
        run.delay = on ? 0.667f / RUN_FRAMERATE : 1f / RUN_FRAMERATE;
        return on;
    }

    static TextureFilm tiers() {
        if (tiers == null) {
            SmartTexture texture = TextureCache.get(Assets.SHAPESHIFTER);
            tiers = new TextureFilm(texture, texture.logicalWidth(), FRAME_HEIGHT);
        }

        return tiers;
    }

    public static Image avatar(HeroClass cl, int armorTier) {
        return avatar(cl, armorTier, false);
    }

    public static Image avatar(HeroClass cl, int armorTier, boolean helmet) {

        boolean visit = PixelDungeonSkins.active();
        if (!visit && armorTier == 6) {
            return new Image(suitSheet(ClassArmorArtwork.sheet(cl), helmet), 0, 0,
                    ClassArmorArtwork.FRAME_SIZE, ClassArmorArtwork.FRAME_SIZE);
        }

        if (visit) armorTier = armorTier == JUMPSUIT_ROW ? 1 : Math.max(0, Math.min(6, armorTier));
        String sheet = visit ? PixelDungeonSkins.heroSheet(cl) : suitSheet(cl.spritesheet(), helmet || armorTier == HUNTER_ROW);
        return new Image(sheet, 0, armorTier * FRAME_HEIGHT, FRAME_WIDTH, FRAME_HEIGHT);
    }
}
