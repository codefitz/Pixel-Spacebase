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

import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.watabou.utils.Bundle;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class Nanobots extends MissileWeapon {

    {
        image = ItemSpriteSheet.NANOBOTS;

    }

    @Override
    public int min(int lvl) {
        return 4;
    }

    @Override
    public int max(int lvl) {
        return 20;
    }

    @Override
    public int STRReq(int lvl) {
        return 17;
    }

    @Override
    public int cost() {
        return 150 * quantity;
    }

    static void infest(Char enemy) {
        if (enemy instanceof Mob && ((Mob) enemy).hostile && !((Mob) enemy).ally && enemy.isAlive()) {
            Buff.affect(enemy, Swarm.class);
            if (enemy.sprite != null) enemy.sprite.flashBlue();
        }
    }

    public static class Swarm extends Buff {
        private int turnsLeft = 3;

        public boolean interruptsTurn() {
            boolean boss = target.properties().contains(Char.Property.BOSS);
            int effect = Random.Int(3);
            if (target.sprite != null) target.sprite.flashBlue();
            if (effect != 0) {
                int damage = Random.IntRange(2, 5);
                if (boss) damage = Math.min(damage, target.HP - 1);
                if (damage > 0) target.damage(damage, this);
                if (!target.isAlive()) return true;
            }
            if (boss && --turnsLeft == 0) detach();
            return effect != 1;
        }

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put("turnsLeft", turnsLeft);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            turnsLeft = bundle.getInt("turnsLeft");
        }
    }
}
