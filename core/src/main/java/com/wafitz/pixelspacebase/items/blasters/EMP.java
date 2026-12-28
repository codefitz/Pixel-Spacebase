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
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.effects.EnergyBeam;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.ColorMath;
import com.watabou.utils.Random;

import java.util.HashSet;
import java.util.ArrayList;

public class EMP extends Blaster {

    private static final String AC_REPAIR_POD = "REPAIR_POD";

    // Compatibility note: player-facing text presents this as the Repair Blaster.
    // Keep the internal EMP class name for saves, generator tables, and message keys.

    {
        image = ItemSpriteSheet.EMP;

        collisionProperties = Ballistica.STOP_TERRAIN;
    }

    //the actual affected cells
    private HashSet<Integer> affectedCells;

    private static final int BASE_UNLOCK_CHANCE = 45;
    private static final int UNLOCK_CHANCE_PER_LEVEL = 10;

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        HoverPod pod = HoverPod.equipped(hero);
        if (pod != null && pod.integrity() < pod.maxIntegrity()) actions.add(AC_REPAIR_POD);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (AC_REPAIR_POD.equals(action)) repairPod(hero);
    }

    @Override
    protected boolean onSelfTarget(Hero hero) {
        return repairPod(hero);
    }

    private boolean repairPod(Hero hero) {
        HoverPod pod = HoverPod.equipped(hero);
        if (pod == null) return false;
        if (pod.integrity() >= pod.maxIntegrity()) {
            GLog.i(Messages.get(this, "pod_full"));
            return true;
        }
        if (curCharges < (malfunctioning ? 1 : chargesPerCast())) {
            GLog.w(Messages.get(Blaster.class, "fizzles"));
            return true;
        }

        if (pod.repair()) {
            if (hero.sprite != null) {
                hero.sprite.operate(hero.pos);
                hero.sprite.emitter().burst(Speck.factory(Speck.STEAM), 3);
                Sample.INSTANCE.play(Assets.SND_ZAP);
            }
            GLog.p(Messages.get(this, "pod_repaired"));
            blasterUsed();
        }
        return true;
    }

    @Override
    protected void onZap(Ballistica bolt) {

        boolean repaired = false;

        for (int i : affectedCells) {
            repaired |= repairTerrain(i);
            repaired |= repairHeap(SpacebaseRun.level.heaps.get(i));
            repaired |= repairMachine(Actor.findChar(i));
        }

        if (!repaired) {
            GLog.i("The repair beam finds nothing mechanical to fix.");
        }
    }

    @Override
    protected void confirmZap(Ballistica shot, final Callback fire) {
        for (int cell : beamCells(shot)) {
            int terrain = SpacebaseRun.level.map[cell];
            if (terrain == Terrain.DOOR || terrain == Terrain.OPEN_DOOR
                    || terrain == Terrain.LOCKED_DOOR) {
                GameScene.show(new WndOptions(Messages.get(this, "door_warning_title"),
                        Messages.get(this, "door_warning"),
                        Messages.get(this, "door_warning_cancel"),
                        Messages.get(this, "door_warning_fire")) {
                    @Override
                    protected void onSelect(int index) {
                        if (index == 1) fire.call();
                    }
                });
                return;
            }
        }
        fire.call();
    }

    private boolean repairTerrain(int cell) {
        switch (SpacebaseRun.level.map[cell]) {
            case Terrain.VENT:
            case Terrain.HIDDEN_VENT:
                Level.set(cell, Terrain.LIGHTEDVENT);
                GameScene.updateMap(cell);
                return true;
            case Terrain.OFFVENT:
                Level.set(cell, Terrain.LIGHTEDVENT);
                GameScene.updateMap(cell);
                return true;
            case Terrain.LOCKED_DOOR:
                return repairLock(cell);
            case Terrain.DOOR:
            case Terrain.OPEN_DOOR:
                return lockDoor(cell);
            default:
                return false;
        }
    }

    private boolean isRepairableTerrain(int cell) {
        if (!SpacebaseRun.level.insideMap(cell)) {
            return false;
        }
        switch (SpacebaseRun.level.map[cell]) {
            case Terrain.VENT:
            case Terrain.HIDDEN_VENT:
            case Terrain.OFFVENT:
            case Terrain.LOCKED_DOOR:
            case Terrain.DOOR:
            case Terrain.OPEN_DOOR:
                return true;
            default:
                return false;
        }
    }

    private boolean repairHeap(Heap heap) {
        if (heap == null || (heap.type != Heap.Type.LOCKED_CHEST && heap.type != Heap.Type.CRYSTAL_CHEST)) {
            return false;
        }

        if (unlockRoll()) {
            heap.type = Heap.Type.CHEST;
            GLog.p(Messages.get(this, "lock_opened"));
        } else {
            heap.type = Heap.Type.JAMMED_CHEST;
            GLog.w(Messages.get(this, "chest_unlock_failed"));
        }
        if (heap.sprite != null) {
            heap.sprite.view(heap.image(), heap.glowing());
        }
        return true;
    }

    private boolean repairLock(int cell) {
        if (unlockRoll()) {
            Level.set(cell, Terrain.DOOR);
            GLog.p(Messages.get(this, "lock_opened"));
        } else {
            Level.set(cell, Terrain.BARRICADE);
            GLog.w(Messages.get(this, "lock_jammed"));
        }
        GameScene.updateMap(cell);
        return true;
    }

    private boolean lockDoor(int cell) {
        if (unlockRoll()) {
            Level.set(cell, Terrain.LOCKED_DOOR);
            GLog.p(Messages.get(this, "door_locked"));
        } else {
            Level.set(cell, Terrain.BARRICADE);
            GLog.w(Messages.get(this, "lock_jammed"));
        }
        GameScene.updateMap(cell);
        return true;
    }

    private boolean unlockRoll() {
        return Random.Int(100) < unlockChance();
    }

    private int unlockChance() {
        return Math.min(95, BASE_UNLOCK_CHANCE + Math.max(0, level()) * UNLOCK_CHANCE_PER_LEVEL);
    }

    private boolean repairMachine(Char ch) {
        if (ch == null || !ch.properties().contains(Char.Property.MACHINE)) {
            return false;
        }

        if (isHostileMachine(ch)) {
            int damage = Math.max(1, 12 + chargesPerCast() * 6 + level() * 4);
            ch.damage(damage, this);
            if (ch.sprite != null) {
                ch.sprite.emitter().burst(Speck.factory(Speck.STEAM), 3);
            }
            return true;
        }

        return false;
    }

    private boolean isHostileMachine(Char ch) {
        return ch instanceof Mob
                && ((Mob) ch).hostile
                && ch.properties().contains(Char.Property.MACHINE);
    }

    @Override
    public void onHit(DM3000Launcher launcher, Char attacker, Char defender, int damage) {
        if (isHostileMachine(defender)) {
            defender.damage(Math.max(1, damage / 2 + Math.max(0, launcher.level()) * 2), this);
        }

    }

    protected void fx(Ballistica bolt, Callback callback) {
        affectedCells = beamCells(bolt);

        int dist = zapDistance(bolt);
        EnergyBeam.whiteLight(curUser.sprite.parent, bolt.sourcePos, bolt.path.get(dist), callback);

        Sample.INSTANCE.play(Assets.SND_ZAP);
    }

    @Override
    protected int zapDistance(Ballistica bolt) {
        return Math.min(bolt.dist, maxBeamDistance());
    }

    private int maxBeamDistance() {
        return Math.round(1.2f + chargesPerCast() * .8f);
    }

    private HashSet<Integer> beamCells(Ballistica bolt) {
        HashSet<Integer> cells = new HashSet<>();

        int maxDist = maxBeamDistance();
        int dist = Math.min(bolt.dist, maxDist);

        for (int c : bolt.subPath(1, dist)) {
            cells.add(c);
        }
        if (bolt.dist < maxDist && bolt.dist + 1 < bolt.path.size()) {
            int blockedCell = bolt.path.get(bolt.dist + 1);
            if (isRepairableTerrain(blockedCell)) {
                cells.add(blockedCell);
            }
        }

        return cells;
    }

    @Override
    protected int initialCharges() {
        return 3;
    }

    @Override
    public void launcherFx(DM3000Launcher.launcherParticle particle) {
        particle.color(ColorMath.random(0x004400, 0x88CC44));
        particle.am = 1f;
        particle.setLifespan(1f);
        particle.setSize(1f, 1.5f);
        particle.shuffleXY(0.5f);
        float dst = Random.Float(11f);
        particle.x -= dst;
        particle.y += dst;
    }

}
