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
package com.wafitz.pixelspacebase.items.weapon.melee;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.armor.Loader;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import com.wafitz.pixelspacebase.items.weapon.Weapon;
import com.wafitz.pixelspacebase.messages.Messages;

public class MeleeWeapon extends Weapon {

    private static final String AC_STUDY = "STUDY";
    private static final String MIRRORED = "mirrored";

    private static final ItemSprite.Glowing SHAPE_TINT = new ItemSprite.Glowing(0x36E65C, 0f);

    public int tier;
    private boolean mirrored;
    private int minAdjustment, maxAdjustment, strengthCap, forgeAdjustment;

    @Override
    public boolean isMirrored() {
        return mirrored;
    }

    private boolean usesWeaponStudy(Hero hero) {
        return hero.heroClass == HeroClass.SHAPESHIFTER
                && !(this instanceof LoaderArm) && !(this instanceof DM3000Launcher);
    }

    public boolean isWeaponShape(Hero hero) {
        return mirrored || (hero != null && usesWeaponStudy(hero) && isEquipped(hero));
    }

    @Override
    public String name() {
        return isWeaponShape(SpacebaseRun.hero) ? Messages.get(MeleeWeapon.class, "shape_name", super.name()) : super.name();
    }

    @Override
    public String desc() {
        String desc = super.desc();
        return isWeaponShape(SpacebaseRun.hero) ? desc + "\n\n" + Messages.get(MeleeWeapon.class, "shape_desc") : desc;
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return isWeaponShape(SpacebaseRun.hero) ? SHAPE_TINT : super.glowing();
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        if (mirrored) return new ArrayList<>();

        ArrayList<String> actions = super.actions(hero);
        if (usesWeaponStudy(hero)) {
            actions.remove(AC_EQUIP);
            actions.remove(AC_SHIFT);
            if (!(hero.belongings.armor instanceof Loader)) actions.add(AC_STUDY);
        }
        return actions;
    }

    @Override
    public boolean doEquip(Hero hero) {
        return !usesWeaponStudy(hero) && super.doEquip(hero);
    }

    @Override
    public void execute(Hero hero, String action) {
        if (mirrored || (usesWeaponStudy(hero) && AC_SHIFT.equals(action))) return;
        if (AC_STUDY.equals(action)) {
            if (canStudy(hero)) {
                GameScene.show(new WndOptions(name(), Messages.get(MeleeWeapon.class, "study_prompt"),
                        Messages.get(MeleeWeapon.class, "ac_study"), Messages.get(MeleeWeapon.class, "study_cancel")) {
                    @Override
                    protected void onSelect(int index) {
                        if (index == 0) study(hero);
                    }
                });
            }
        } else {
            super.execute(hero, action);
        }
    }

    private boolean canStudy(Hero hero) {
        return usesWeaponStudy(hero) && !mirrored && !(hero.belongings.armor instanceof Loader)
                && (isEquipped(hero) || hero.belongings.backpack.contains(this));
    }

    void study(Hero hero) {
        if (!canStudy(hero)) return;

        KindOfWeapon previous = hero.belongings.weapon;
        boolean replacingShape = previous instanceof MeleeWeapon && previous != this
                && ((MeleeWeapon) previous).isWeaponShape(hero);
        if (previous != null && previous != this && !previous.isMirrored()
                && !previous.doUnequip(hero, true, false)) return;

        detachAll(hero.belongings.backpack);
        if (replacingShape) inheritShape((MeleeWeapon) previous);
        // Apply the forge bonus after inheritance so it also scales damage.
        level(level() + 1);
        mirrored = true;
        levelKnown = true;
        bones = false;
        hero.belongings.weapon = this;
        malfunctioningKnown = true;
        activate(hero);
        if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
        updateQuickslot();
        GLog.i(Messages.get(MeleeWeapon.class, "study_done", super.name()));
        hero.spendAndNext(TIME_TO_EQUIP);
    }

    private void inheritShape(MeleeWeapon previous) {
        if (previous.hasGoodEnhance() && (!hasGoodEnhance() || hasEnhance(previous.enhancement.getClass()))) {
            enhancement = previous.enhancement;
        }
        if (!previous.malfunctioning) {
            malfunctioning = false;
            if (hasMalfunctionEnhance()) enhancement = null;
        }

        Convert tuning = convert == Convert.NONE ? previous.convert : convert;
        int low = Math.max(tuning.matchDamage(convert, min()), tuning.matchDamage(previous.convert, previous.min()));
        int high = Math.max(tuning.matchDamage(convert, max()), tuning.matchDamage(previous.convert, previous.max()));
        convert = tuning;

        inheritDamage(previous, low, high);
        strengthCap = previous.STRReq();
    }

    void applyForgeStrength(int previousStrength) {
        strengthCap = 0;
        forgeAdjustment = Math.max(1, previousStrength - 1) - super.STRReq();
    }

    public void reforge(MeleeWeapon donor) {
        int previousStrength = STRReq();
        reforgeDamage(donor);
        applyForgeStrength(previousStrength);
    }

    private void reforgeDamage(MeleeWeapon donor) {
        if (this instanceof LoaderArm) {
            level(Math.max(level(), donor.level()) + 1);
            return;
        }
        int low = Math.max(min(), convert.matchDamage(donor.convert, donor.min()));
        int high = Math.max(max(), convert.matchDamage(donor.convert, donor.max()));
        if (low == min() && high == max()) {
            level(level() + 1);
        } else {
            inheritDamage(donor, low, high);
        }
    }

    private void inheritDamage(MeleeWeapon previous, int low, int high) {
        // Keep the upgrade level for effects, without rescaling past the better damage roll.
        level(Math.max(level(), previous.level()));
        minAdjustment = low - super.min();
        maxAdjustment = high - super.max();
    }

    @Override
    public int min() {
        return super.min() + minAdjustment;
    }

    @Override
    public int max() {
        return super.max() + maxAdjustment;
    }

    @Override
    public int STRReq() {
        if (strengthCap > 0) return Math.min(strengthCap, super.STRReq());
        return Math.max(1, super.STRReq() + forgeAdjustment);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(MIRRORED, mirrored);
        if (mirrored || forgeAdjustment != 0 || minAdjustment != 0 || maxAdjustment != 0) {
            bundle.put("shapeMin", minAdjustment);
            bundle.put("shapeMax", maxAdjustment);
            bundle.put("shapeStrength", strengthCap);
            bundle.put("forgeAdjustment", forgeAdjustment);
        }
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        mirrored = bundle.getBoolean(MIRRORED);
        if (mirrored) bones = false;
        if (mirrored || bundle.contains("shapeMin")) {
            minAdjustment = bundle.getInt("shapeMin");
            maxAdjustment = bundle.getInt("shapeMax");
            strengthCap = bundle.getInt("shapeStrength");
            forgeAdjustment = bundle.getInt("forgeAdjustment");
        }
    }

    @Override
    public int min(int lvl) {
        return tier +  //base
                lvl;    //level scaling
    }

    @Override
    public int max(int lvl) {
        return 5 * (tier + 1) +    //base
                lvl * (tier + 1);   //level scaling
    }

    @Override
    public Item upgrade() {
        return upgrade(false);
    }

    public Item safeUpgrade() {
        return upgrade(enhancement != null);
    }

    public int STRReq(int lvl) {
        lvl = Math.max(0, lvl);
        //strength req decreases at +1,+3,+6,+10,etc.
        return (8 + tier * 2) - (int) (Math.sqrt(8 * lvl + 1) - 1) / 2;
    }

    @Override
    public String info() {

        String info = desc();
        if (mirrored) info += "\n\n" + Messages.get(MeleeWeapon.class, "mirrored_desc");

        if (levelKnown) {
            info += "\n\n" + Messages.get(MeleeWeapon.class, "stats_known", tier, convert.damageFactor(min()), convert.damageFactor(max()), STRReq());
            if (STRReq() > SpacebaseRun.hero.STR()) {
                info += " " + Messages.get(Weapon.class, "too_heavy", name());
            } else if (SpacebaseRun.hero.STR() > STRReq()) {
                info += " " + Messages.get(Weapon.class, "excess_str", SpacebaseRun.hero.STR() - STRReq(), name());
            }
        } else {
            info += "\n\n" + Messages.get(MeleeWeapon.class, "stats_unknown", tier, min(0), max(0), STRReq(0));
            if (STRReq(0) > SpacebaseRun.hero.STR()) {
                info += " " + Messages.get(MeleeWeapon.class, "probably_too_heavy");
            }
        }

        String stats_desc = Messages.get(this, "stats_desc");
        if (!stats_desc.equals("")) info += "\n\n" + stats_desc;

        switch (convert) {
            case LIGHT:
                info += "\n\n" + Messages.get(Weapon.class, "lighter", name());
                break;
            case HEAVY:
                info += "\n\n" + Messages.get(Weapon.class, "heavier", name());
                break;
            case NONE:
        }

        if (enhancement != null && (malfunctioningKnown || !enhancement.malfunction())) {
            info += "\n\n" + Messages.get(Weapon.class, "enhanced", enhancement.name());
            info += " " + Messages.get(enhancement, "desc");
        }

        if (malfunctioning && isEquipped(SpacebaseRun.hero)) {
            info += "\n\n" + Messages.get(Weapon.class, "malfunctioning_worn", name());
        } else if (malfunctioningKnown && malfunctioning) {
            info += "\n\n" + Messages.get(Weapon.class, "malfunctioning", name());
        }

        return info;
    }

    @Override
    public int resaleValue() {
        return mirrored ? 0 : super.resaleValue();
    }

    @Override
    public int cost() {
        int price = 20 * tier;
        if (hasGoodEnhance()) {
            price *= 1.5;
        }
        if (malfunctioningKnown && (malfunctioning || hasMalfunctionEnhance())) {
            price /= 2;
        }
        if (levelKnown && level() > 0) {
            price *= (level() + 1);
        }
        if (price < 1) {
            price = 1;
        }
        return price;
    }

}
