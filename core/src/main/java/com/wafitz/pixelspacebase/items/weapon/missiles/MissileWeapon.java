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
package com.wafitz.pixelspacebase.items.weapon.missiles;

import android.util.Log;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.PinCushion;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.modules.TargetingModule;
import com.wafitz.pixelspacebase.items.weapon.Weapon;
import com.wafitz.pixelspacebase.items.weapon.enhancements.Projecting;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;
import com.watabou.utils.Random;

import java.util.ArrayList;

abstract public class MissileWeapon extends Weapon {

    {
        stackable = true;
        levelKnown = true;

        defaultAction = AC_THROW;
        usesTargeting = true;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.remove(AC_EQUIP);
        return actions;
    }

    @Override
    public int throwPos(Hero user, int dst) {
        if (hasEnhance(Projecting.class)
                && !Level.solid[dst] && SpacebaseRun.level.distance(user.pos, dst) <= 4) {
            return dst;
        } else {
            return super.throwPos(user, dst);
        }
    }

    @Override
    protected void onThrow(int cell) {
        Char enemy = Actor.findChar(cell);
        if (enemy == null || enemy == curUser) {
            // HunterDisc overrides miss() to circle back, including throws that
            // land on an empty tile. Other missiles keep their normal miss rules.
            miss(cell);
        } else {
            if (!curUser.shoot(enemy, this)) {
                miss(cell);
            } else if (this instanceof Nanobots) {
                Nanobots.infest(enemy);
            } else if (!(this instanceof HunterDisc)) {

                int bonus = TargetingModule.getBonus(curUser, TargetingModule.Aim.class);

                if (curUser.heroClass == HeroClass.CAPTAIN && enemy.buff(PinCushion.class) == null)
                    bonus += 3;

                if (Random.Float() > Math.pow(0.7, bonus)) {
                    if (enemy.isAlive())
                        Buff.affect(enemy, PinCushion.class).stick(this);
                    else
                        SpacebaseRun.level.drop(this, enemy.pos).sprite.drop();
                }

            }
        }
    }

    protected void miss(int cell) {
        int bonus = TargetingModule.getBonus(curUser, TargetingModule.Aim.class);

        //degraded ring of sharpshooting will even make missed shots break.
        if (Random.Float() < Math.pow(0.6, -bonus))
            super.onThrow(cell);
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {

        Hero hero = (Hero) attacker;
        if (hero.rangedWeapon == null && stackable) {
            if (quantity == 1) {
                doUnequip(hero, false, false);
            } else {
                detach(null);
            }
        }

        return super.proc(attacker, defender, damage);

    }

    @Override
    public Item random() {
        return this;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public String info() {

        String info = desc();

        info += "\n\n" + Messages.get(MissileWeapon.class, "stats", convert.damageFactor(min()), convert.damageFactor(max()), STRReq(), name());

        if (STRReq() > SpacebaseRun.hero.STR()) {
            info += " " + Messages.get(Weapon.class, "too_heavy");
        } else if (SpacebaseRun.hero.heroClass == HeroClass.CAPTAIN && SpacebaseRun.hero.STR() > STRReq()) {
            Log.d("wafitz.v6: ", "Info = " + info + ", " + SpacebaseRun.hero.STR() + ", " + STRReq() + ", " + name());
            info += " " + Messages.get(Weapon.class, "excess_str", SpacebaseRun.hero.STR() - STRReq(), name());
        }

        if (enhancement != null && (malfunctioningKnown || !enhancement.malfunction())) {
            info += "\n\n" + Messages.get(Weapon.class, "enhanced", enhancement.name());
            info += " " + Messages.get(enhancement, "desc");
        }

        if (malfunctioning && isEquipped(SpacebaseRun.hero)) {
            info += "\n\n" + Messages.get(Weapon.class, "malfunctioning_worn");
        } else if (malfunctioningKnown && malfunctioning) {
            info += "\n\n" + Messages.get(Weapon.class, "malfunctioning");
        }

        info += "\n\n" + Messages.get(MissileWeapon.class, "distance");

        return info;
    }
}
