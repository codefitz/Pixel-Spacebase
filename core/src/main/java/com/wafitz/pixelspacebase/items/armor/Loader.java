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
package com.wafitz.pixelspacebase.items.armor;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.MeleeWeapon;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.wafitz.pixelspacebase.utils.GLog;

public class Loader extends Armor {

    {
        image = ItemSpriteSheet.LOADER;
    }

    private static final String MIRRORED_ARM = "mirrored_arm";
    private KindOfWeapon mirroredArm;

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(MIRRORED_ARM, mirroredArm);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        mirroredArm = (KindOfWeapon) bundle.get(MIRRORED_ARM);
    }

    public Loader() {
        super(5);
    }

    private static boolean isWeaponArm(Hero hero, KindOfWeapon weapon) {
        return weapon instanceof MeleeWeapon && ((MeleeWeapon) weapon).isWeaponShape(hero);
    }

    @Override
    public boolean doEquip(Hero hero) {
        if (hero.belongings.armor != null && hero.belongings.armor.malfunctioning) {
            return super.doEquip(hero);
        }

        KindOfWeapon weapon = hero.belongings.weapon;
        if (weapon != null && !isWeaponArm(hero, weapon) && !(weapon instanceof LoaderArm)
                && !weapon.doUnequip(hero, true, false)) {
            return false;
        }

        if (!super.doEquip(hero)) return false;

        weapon = hero.belongings.weapon;
        if (isWeaponArm(hero, weapon)) mirroredArm = weapon;

        LoaderArm arm = hero.belongings.weapon instanceof LoaderArm
                ? (LoaderArm) hero.belongings.weapon
                : hero.belongings.getItem(LoaderArm.class);
        if (arm == null) arm = new LoaderArm();
        else arm.detachAll(hero.belongings.backpack);

        Blaster.stowSelected(hero);
        hero.belongings.weapon = arm;
        arm.activate(hero);
        arm.updateQuickslot();
        arm.malfunctioningKnown = true;
        if (arm.malfunctioning) {
            KindOfWeapon.equipMalfunctioning(hero);
            GLog.n(Messages.get(KindOfWeapon.class, "malfunctioning"));
        }
        return true;
    }

    @Override
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        if (!super.doUnequip(hero, collect, single)) return false;

        removeArm(hero, collect);
        return true;
    }

    @Override
    public void forceUnequip(Hero hero) {
        super.forceUnequip(hero);
        // Security stores the arm first and keeps the mirrored weapon inside this suit.
        if (hero.belongings.weapon instanceof LoaderArm) removeArm(hero, true);
    }

    private void removeArm(Hero hero, boolean collect) {
        if (hero.belongings.weapon instanceof LoaderArm) {
            LoaderArm arm = (LoaderArm) hero.belongings.weapon;
            arm.unequipForConfiscation(hero);
            if (!collect || !arm.collect(hero.belongings.backpack)) {
                SpacebaseRun.level.drop(arm, hero.pos);
            }
        }
        if (mirroredArm != null) {
            hero.belongings.weapon = mirroredArm;
            mirroredArm = null;
            if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
        }
    }
}
