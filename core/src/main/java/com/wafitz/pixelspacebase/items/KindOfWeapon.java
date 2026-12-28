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
package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.armor.Loader;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.MeleeWeapon;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.utils.Random;

import java.util.ArrayList;

abstract public class KindOfWeapon extends EquipableItem {

    protected static final float TIME_TO_EQUIP = 1f;

    public boolean isMirrored() {
        return false;
    }

    @Override
    public boolean isEquipped(Hero hero) {
        return hero.belongings.weapon == this;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (HoverPod.equipped(hero) != null) {
            actions.remove(AC_EQUIP);
            actions.remove(AC_THROW);
        }
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        if (AC_THROW.equals(action) && HoverPod.equipped(hero) != null) {
            GLog.w(Messages.get(HoverPod.class, "weapons"));
            return;
        }
        super.execute(hero, action);
    }

    @Override
    public boolean doEquip(Hero hero) {
        if (HoverPod.equipped(hero) != null) {
            GLog.w(Messages.get(HoverPod.class, "weapons"));
            return false;
        }

        if (hero.belongings.armor instanceof Loader && !(this instanceof LoaderArm)) {
            GLog.w(Messages.get(Loader.class, "arm_locked"));
            return false;
        }

        if (hero.heroClass == HeroClass.DM3000
                && this instanceof MeleeWeapon
                && !(this instanceof DM3000Launcher)) {
            GLog.w(Messages.get(KindOfWeapon.class, "dm3000_cannot_equip"));
            return false;
        }

        if (isMirrored() || (hero.belongings.weapon != null && hero.belongings.weapon.isMirrored())) {
            return false;
        }

        detachAll(hero.belongings.backpack);

        if (hero.belongings.weapon == null || hero.belongings.weapon.doUnequip(hero, true)) {

            hero.belongings.weapon = this;
            activate(hero);
            if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateWeapon();

            updateQuickslot();

            malfunctioningKnown = true;
            if (malfunctioning) {
                equipMalfunctioning(hero);
                GLog.n(Messages.get(KindOfWeapon.class, "malfunctioning"));
            }

            hero.spendAndNext(TIME_TO_EQUIP);
            return true;

        } else {

            collect(hero.belongings.backpack);
            return false;
        }
    }

    @Override
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        if (!isMirrored() && super.doUnequip(hero, collect, single)) {

            hero.belongings.weapon = null;
            if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateWeapon();
            return true;

        } else {

            return false;

        }
    }

    public void unequipForConfiscation(Hero hero) {
        if (hero.belongings.weapon == this) {
            onDetach();
            SpacebaseRun.quickslot.clearItem(this);
            hero.belongings.weapon = null;
            if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateWeapon();
            updateQuickslot();
        }
    }

    public int min() {
        return min(level());
    }

    public int max() {
        return max(level());
    }

    abstract public int min(int lvl);

    abstract public int max(int lvl);

    public int damageRoll(Hero owner) {
        return Random.NormalIntRange(min(), max());
    }

    public float accuracyFactor(Hero hero) {
        return 1f;
    }

    public float speedFactor(Hero hero) {
        return 1f;
    }

    public int reachFactor(Hero hero) {
        return 1;
    }

    public int defenseFactor(Hero hero) {
        return 0;
    }

    public int proc(Char attacker, Char defender, int damage) {
        return damage;
    }

}
