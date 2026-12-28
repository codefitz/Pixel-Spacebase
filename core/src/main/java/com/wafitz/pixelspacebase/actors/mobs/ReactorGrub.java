package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.LarvaSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class ReactorGrub extends Mob {

    {
        spriteClass = LarvaSprite.class;
        HP = HT = 24;
        defenseSkill = 8;
        EXP = 0;
        FLEEING = new VentFlight();
    }

    @Override
    public int attackSkill(Char target) {
        return 12;
    }

    @Override
    public int damageRoll() {
        return Random.IntRange(2, 5);
    }

    @Override
    public void damage(int damage, Object source) {
        int previousHP = HP;
        super.damage(damage, source);
        if (isAlive() && HP < previousHP) {
            state = FLEEING;
        }
    }

    static int nearestVent(int from, int[] map, boolean[] walkable) {
        PathFinder.buildDistanceMap(from, walkable, map.length);
        int vent = -1;
        int distance = Integer.MAX_VALUE;
        for (int cell = 0; cell < map.length; cell++) {
            if (map[cell] == Terrain.INACTIVE_VENT && PathFinder.distance[cell] < distance) {
                vent = cell;
                distance = PathFinder.distance[cell];
            }
        }
        return vent;
    }

    private class VentFlight extends Mob.Fleeing {
        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            enemySeen = enemyInFOV;
            spend(TICK);
            if (rooted) return true;

            Level level = SpacebaseRun.level;
            boolean[] walkable = Level.passable.clone();
            for (int cell = 0; cell < walkable.length; cell++) {
                if (level.isPlasmaCell(cell)) walkable[cell] = false;
            }
            for (Char occupant : Actor.chars()) {
                if (occupant != ReactorGrub.this) walkable[occupant.pos] = false;
            }

            int vent = nearestVent(pos, level.map, walkable);
            if (vent == -1) return true;
            int step = vent == pos ? pos : PathFinder.getStep(pos, vent, walkable);
            if (step == vent) {
                if (SpacebaseRun.visible[pos] || SpacebaseRun.visible[vent]) {
                    GLog.i(Messages.get(ReactorGrub.this, "escapes"));
                }
                // Escaping does not count as a kill.
                hostile = false;
                destroy();
                sprite.killAndErase();
            } else if (step != -1) {
                int oldPos = pos;
                move(step);
                return moveSprite(oldPos, pos);
            }
            return true;
        }
    }
}
