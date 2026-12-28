package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.levels.LastLevel.Rescue;
import com.wafitz.pixelspacebase.levels.Level;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

public abstract class CrewMember extends NPC {
    private boolean running;

    public boolean isRunning() {
        return running;
    }

    public void runToExit() {
        if (running) return;
        if (properties.remove(Property.IMMOVABLE)) {
            // Quest givers normally have a single, invulnerable hit point.
            HP = HT = 8;
        }
        running = ally = true;
    }

    @Override public boolean reset() {
        return running || super.reset();
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("runningToExit", running);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (bundle.getBoolean("runningToExit")) {
            properties.remove(Property.IMMOVABLE);
            running = ally = true;
        }
    }

    @Override protected boolean act() {
        throwItem();
        if (!running) {
            if (!(this instanceof Survivor)) return super.act();
            spend(TICK);
            return true;
        }

        spend(TICK);
        Level level = SpacebaseRun.level;
        if (pos != level.exit) {
            if (rooted || paralysed > 0 || !Level.passable[level.exit]) return true;
            boolean[] route = Level.passable.clone();
            for (Char ch : Actor.chars()) route[ch.pos] = false;
            int step = PathFinder.getStep(pos, level.exit, route);
            // Approach a blocked corridor, but never step onto its occupant.
            if (step < 0) step = PathFinder.getStep(pos, level.exit, Level.passable);
            if (step < 0 || Actor.findChar(step) != null) return true;
            int from = pos;
            move(step);
            if (!isAlive()) return true;
            if (pos != level.exit) return moveSprite(from, pos);
        }
        Rescue.reachedExit(this);
        return true;
    }

    @Override public void die(Object cause) {
        boolean lost = Rescue.lost(this);
        super.die(cause);
        if (lost && this instanceof Survivor) {
            SpacebaseRun.level.drop(Generator.survivorLoot(), pos).sprite.drop();
        }
    }
}
