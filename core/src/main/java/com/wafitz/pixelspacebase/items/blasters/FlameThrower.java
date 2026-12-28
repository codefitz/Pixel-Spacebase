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
package com.wafitz.pixelspacebase.items.blasters;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.Blob;
import com.wafitz.pixelspacebase.actors.blobs.Fire;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Burning;
import com.wafitz.pixelspacebase.actors.buffs.Frost;
import com.wafitz.pixelspacebase.actors.buffs.Cripple;
import com.wafitz.pixelspacebase.actors.buffs.Paralysis;
import com.wafitz.pixelspacebase.effects.EnergyBeam;
import com.wafitz.pixelspacebase.items.weapon.enhancements.Blazing;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.HashSet;

public class FlameThrower extends DamageBlaster {

    {
        image = ItemSpriteSheet.FIREBLASTER;

        collisionProperties = Ballistica.STOP_TERRAIN;
    }

    //1x/1.5x/2.25x damage
    public int min(int lvl) {
        return (int) Math.round((1 + lvl) * Math.pow(1.5f, chargesPerCast() - 1));
    }

    //1x/1.5x/2.25x damage
    public int max(int lvl) {
        return (int) Math.round((5 + 3 * lvl) * Math.pow(1.5f, chargesPerCast() - 1));
    }

    //the actual affected cells
    private HashSet<Integer> affectedCells;

    @Override
    protected void onZap(Ballistica bolt) {

        for (int cell : affectedCells) {

            if (Level.flamable[cell] || !SpacebaseRun.level.adjacent(bolt.sourcePos, cell))
                GameScene.add(Blob.device(cell, 1 + chargesPerCast(), Fire.class));
            Char ch = Actor.findChar(cell);
            if (ch != null) {

                ch.damage(Frost.thermalShock(ch, damageRoll()), this);
                Buff.affect(ch, Burning.class).reignite(ch);
                switch (chargesPerCast()) {
                    case 1:
                        break; //no effects
                    case 2:
                        Buff.affect(ch, Cripple.class, 4f);
                        break;
                    case 3:
                        Buff.affect(ch, Paralysis.class, 4f);
                        break;
                }
            }
        }
    }

    @Override
    public void onHit(DM3000Launcher launcher, Char attacker, Char defender, int damage) {
        //acts like blazing enhancement
        new Blazing().proc(launcher, attacker, defender, damage);
    }

    @Override
    protected void fx(Ballistica bolt, Callback callback) {
        affectedCells = new HashSet<>();

        int dist = zapDistance(bolt);

        for (int c : bolt.subPath(1, dist)) {
            affectedCells.add(c);
        }

        EnergyBeam.fire(curUser.sprite.parent, bolt.sourcePos, bolt.path.get(dist), callback);
        Sample.INSTANCE.play(Assets.SND_ZAP);
    }

    @Override
    protected int zapDistance(Ballistica bolt) {
        return Math.min(bolt.dist, (int) (4 * Math.pow(1.5, chargesPerCast() - 1)));
    }

    @Override
    protected int chargesPerCast() {
        //consumes 30% of current charges, rounded up, with a minimum of one.
        return Math.max(1, (int) Math.ceil(curCharges * 0.3f));
    }

    @Override
    public String statsDesc() {
        if (levelKnown)
            return Messages.get(this, "stats_desc", chargesPerCast(), min(), max());
        else
            return Messages.get(this, "stats_desc", chargesPerCast(), min(0), max(0));
    }

    @Override
    public void launcherFx(DM3000Launcher.launcherParticle particle) {
        particle.color(0xEE7722);
        particle.am = 0.5f;
        particle.setLifespan(0.6f);
        particle.acc.set(0, -40);
        particle.setSize(0f, 3f);
        particle.shuffleXY(1.5f);
    }

}
