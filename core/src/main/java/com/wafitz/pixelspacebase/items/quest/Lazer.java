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
package com.wafitz.pixelspacebase.items.quest;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.Turret;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Lazer extends Item {

    {
        image = ItemSpriteSheet.UNSTABLE_HOLO_PROJECTOR;

        malfunctioning = true;
        malfunctioningKnown = true;

        unique = true;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        return new ArrayList<>(); //yup, no dropping this one
    }

    @Override
    public int resaleValue() {
        return 5;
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
    public boolean doPickUp(Hero hero) {
        if (super.doPickUp(hero)) {
            GLog.n(Messages.get(this, "chill"));
            Buff.affect(hero, DustGhostSpawner.class);
            return true;
        }
        return false;
    }

    @Override
    protected void onDetach() {
        DustGhostSpawner spawner = SpacebaseRun.hero.buff(DustGhostSpawner.class);
        if (spawner != null) {
            spawner.dispel();
        }
    }

    private static class DustGhostSpawner extends Buff {

        int spawnPower = 0;

        @Override
        public boolean act() {
            spawnPower++;
            int turrets = 1; //we include the wraith we're trying to spawn
            for (Mob mob : SpacebaseRun.level.mobs) {
                if (mob instanceof Turret) {
                    turrets++;
                }
            }

            int powerNeeded = Math.min(25, turrets * turrets);

            if (powerNeeded <= spawnPower) {
                spawnPower -= powerNeeded;
                int pos;
                do {
                    pos = Random.Int(SpacebaseRun.level.length());
                }
                while (!SpacebaseRun.visible[pos] || !Level.passable[pos] || Actor.findChar(pos) != null);
                Turret.spawnAt(pos);
                Sample.INSTANCE.play(Assets.SND_CURSED);
            }

            spend(TICK);
            return true;
        }

        public void dispel() {
            detach();
            for (Mob mob : SpacebaseRun.level.mobs.toArray(new Mob[0])) {
                if (mob instanceof Turret) {
                    mob.die(null);
                }
            }
        }

        private static String SPAWNPOWER = "spawnpower";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(SPAWNPOWER, spawnPower);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            spawnPower = bundle.getInt(SPAWNPOWER);
        }
    }

}
