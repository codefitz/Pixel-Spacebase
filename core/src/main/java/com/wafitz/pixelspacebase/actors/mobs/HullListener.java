package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.buffs.Terror;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.HullListenerSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.Random;

public class HullListener extends Mob implements Hero.Doom {
    private static final int HEARING_RANGE = 8;
    private static final String MARKED_CELL = "markedCell";
    private static final String HERO_ACTED = "heroActed";
    private static final String RECOVERING = "recovering";
    private static final String EVASION = "evasion";
    private static final String RECOVERY_TIME = "recoveryTime";

    private volatile int markedCell = -1;
    private boolean heroActed;
    private boolean recovering;
    private int recoveryTime = 1;

    public HullListener() {
        spriteClass = HullListenerSprite.class;
        state = PASSIVE;
    }

    public static HullListener place(Level level, Hero hero, int depth, long seed) {
        Random random = new Random(seed ^ (0x9e3779b97f4a7c15L * depth));
        if (random.nextInt(8) != 0) return null;

        PathFinder.buildDistanceMap(level.entrance, Level.passable, level.length());
        int chosen = -1;
        int candidates = 0;
        for (int cell = 0; cell < level.length(); cell++) {
            if (!openFloor(level, cell) || PathFinder.distance[cell] == Integer.MAX_VALUE
                    || level.distance(cell, level.entrance) <= 5
                    || level.distance(cell, level.exit) <= 2) continue;

            int openNeighbours = 0;
            for (int offset : PathFinder.NEIGHBOURS8) {
                if (openFloor(level, cell + offset)) openNeighbours++;
            }
            if (openNeighbours >= 5 && random.nextInt(++candidates) == 0) chosen = cell;
        }
        if (chosen == -1) return null;

        HullListener listener = new HullListener();
        listener.pos = chosen;
        listener.HT = listener.HP = 8 + 2 * hero.lvl + Math.max(0, hero.STR() - 10) + depth;
        listener.defenseSkill = 2 + depth / 2 + hero.lvl / 2;
        listener.recoveryTime = depth <= 10 ? 2 : 1;
        listener.EXP = 2 + depth / 4;
        level.mobs.add(listener);
        return listener;
    }

    private static boolean openFloor(Level level, int cell) {
        if (!level.insideMap(cell) || level.isVacuum(cell) || level.isDoorlessRoomCell(cell)
                || level.findMob(cell) != null || level.heaps.get(cell) != null) return false;
        int terrain = level.map[cell];
        return terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_DECO || terrain == Terrain.EMPTY_SP;
    }

    public static void hearHero(Hero hero) {
        Level level = SpacebaseRun.level;
        if (hero != SpacebaseRun.hero || level == null) return;
        for (Mob mob : level.mobs) {
            if (mob instanceof HullListener && level.distance(mob.pos, hero.pos) <= HEARING_RANGE) {
                ((HullListener) mob).hear(hero.pos);
            }
        }
    }

    public static void heroSpentTime(Hero hero) {
        if (hero != SpacebaseRun.hero || SpacebaseRun.level == null) return;
        for (Mob mob : SpacebaseRun.level.mobs) {
            if (mob instanceof HullListener && ((HullListener) mob).markedCell >= 0) {
                ((HullListener) mob).heroActed = true;
            }
        }
    }

    private void hear(int cell) {
        if (target == -1) {
            sprite.turnTo(pos, cell);
            Sample.INSTANCE.play(Assets.SND_CLICK);
            GLog.w(Messages.get(this, "listens"));
        }
        target = cell;
    }

    @Override
    protected boolean act() {
        if (paralysed > 0 || buff(Terror.class) != null) {
            markedCell = -1;
            return super.act();
        }

        Hero hero = SpacebaseRun.hero;
        Level level = SpacebaseRun.level;
        spend(TICK);

        if (markedCell != -1) {
            if (heroActed) {
                int cell = markedCell;
                markedCell = -1;
                recovering = true;
                enemySeen = false;
                if (sprite.visible && sprite instanceof HullListenerSprite) ((HullListenerSprite) sprite).strike(cell);
                if (hero.pos == cell || SpacebaseRun.visible[cell]) Sample.INSTANCE.play(Assets.SND_TRAP);
                if (hero.pos == cell) hero.damage(strikeDamage(hero.HT), this);
            }
            return true;
        }

        if (recovering) {
            recovering = false;
            spend(recoveryTime - TICK);
            return true;
        }

        // Mob pathfinding uses the actor's field of view to steer around occupants.
        level.updateFieldOfView(this, Level.fieldOfView);
        if (level.adjacent(pos, hero.pos)) hear(hero.pos);
        enemySeen = target != -1;

        if (target == -1) return true;

        if (level.adjacent(pos, target)) {
            heroActed = false;
            markedCell = target;
            target = -1;
            sprite.turnTo(pos, markedCell);
            if (hero.pos == markedCell) {
                hero.interrupt();
                hero.resting = false;
                Sample.INSTANCE.play(Assets.SND_CLICK);
                GLog.w(Messages.get(this, "winds_up"));
            }
        } else {
            int oldPos = pos;
            if (getCloser(target)) return moveSprite(oldPos, pos);
            target = -1;
        }
        return true;
    }

    @Override
    public void onDeath() {
        SpacebaseRun.fail(getClass());
        GLog.n(Messages.get(this, "killed_hero"));
    }

    static int strikeDamage(int maxHealth) {
        return maxHealth / 2 + maxHealth % 2;
    }

    public int markedCell() {
        return markedCell;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(MARKED_CELL, markedCell);
        bundle.put(HERO_ACTED, heroActed);
        bundle.put(RECOVERING, recovering);
        bundle.put(EVASION, defenseSkill);
        bundle.put(RECOVERY_TIME, recoveryTime);
        bundle.put("listenerExp", EXP);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        markedCell = bundle.getInt(MARKED_CELL);
        heroActed = bundle.getBoolean(HERO_ACTED);
        recovering = bundle.getBoolean(RECOVERING);
        defenseSkill = bundle.getInt(EVASION);
        recoveryTime = bundle.getInt(RECOVERY_TIME);
        EXP = bundle.getInt("listenerExp");
    }
}
