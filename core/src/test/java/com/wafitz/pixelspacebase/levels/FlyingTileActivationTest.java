package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.hero.Belongings;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroAction;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.levels.vents.ExplosiveVent;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.mines.Mine;
import com.watabou.utils.SparseArray;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class FlyingTileActivationTest {
    private static final int CELL = 4;
    private TestHero hero;
    private final Level level = new HabitationRingLevel();
    private Hero previousHero;
    private Level previousLevel;
    private boolean[] previousVisible;

    @Before public void setUp() throws Exception {
        previousHero = SpacebaseRun.hero;
        previousLevel = SpacebaseRun.level;
        previousVisible = SpacebaseRun.visible;
        hero = allocate(TestHero.class);
        hero.belongings = allocate(Belongings.class);
        SpacebaseRun.hero = hero;
        SpacebaseRun.level = level;
        SpacebaseRun.visible = new boolean[9];
        hero.pos = CELL;
        Actor.chars().add(hero);

        level.width = level.height = 3;
        level.length = 9;
        level.map = new int[level.length];
        level.map[CELL - 1] = Terrain.EMPTY;
        level.entrance = level.exit = -1;
        level.heaps = new SparseArray<Heap>() {
            @Override public Heap get(int cell) { return null; }
        };
        level.mines = new SparseArray<Mine>() {
            @Override public Mine get(int cell) { return null; }
        };
    }

    @Test public void flightCrossesHullGapsButNotWallsOrMapEdges() {
        for (Level deck : new Level[]{level, new LastLevel()}) {
            SpacebaseRun.level = deck;
            deck.width = deck.height = 3;
            deck.length = 9;
            deck.map = new int[9];
            deck.map[CELL] = Terrain.CHASM;
            hero.flying = false;
            assertFalse(hero.canFlyOver(CELL));
            hero.flying = true;
            assertTrue(hero.canFlyOver(CELL));
            assertFalse(hero.canFlyOver(CELL - 1));
            deck.map[CELL] = Terrain.WALL;
            assertFalse(hero.canFlyOver(CELL));
        }
    }

    @After public void tearDown() {
        Actor.chars().remove(hero);
        SpacebaseRun.hero = previousHero;
        SpacebaseRun.level = previousLevel;
        SpacebaseRun.visible = previousVisible;
    }

    @Test public void hoverpodNeedsAnotherTapToTriggerHiddenVent() throws Exception {
        hero.belongings.armor = allocate(HoverPod.class);
        checkFlyOver();
    }

    @Test public void flyingHunterNeedsAnotherTapToTriggerHiddenVent() throws Exception {
        hero.flying = true;
        checkFlyOver();
    }

    @Test public void explosiveVentOnlyTriggersOnGroundedArrival() throws Exception {
        Vent vent = placeVent(allocate(TestExplosiveVent.class));
        hero.belongings.armor = allocate(HoverPod.class);
        hero.pos = CELL - 1;
        hero.move(CELL);
        assertTrue(vent.active);

        hero.belongings.armor = null;
        hero.move(CELL - 1);
        hero.move(CELL);
        assertFalse(vent.active);
    }

    private Vent placeVent(Vent vent) {
        vent.set(CELL);
        vent.active = true;
        level.vents = new SparseArray<Vent>() {
            @Override public Vent get(int cell) { return cell == CELL ? vent : null; }
        };
        level.map[CELL] = Terrain.HIDDEN_VENT;
        level.buildFlagMaps();
        return vent;
    }

    private void checkFlyOver() throws Exception {
        Vent vent = placeVent(allocate(TestVent.class));
        hero.pos = CELL - 1;
        assertTrue(hero.handle(CELL, true));
        hero.move(CELL);
        assertFalse(((HeroAction.Move) hero.curAction).press);

        Field awareness = Hero.class.getDeclaredField("awareness");
        awareness.setAccessible(true);
        awareness.setFloat(hero, 1f);
        SpacebaseRun.visible[CELL] = true;
        assertFalse(hero.search(false));
        SpacebaseRun.visible[CELL] = false;
        assertEquals(Terrain.HIDDEN_VENT, level.map[CELL]);
        assertTrue(vent.active);
        assertTrue(tapCurrentTile());
        assertFalse(vent.active);
        assertEquals(1f, hero.timeSpent, 0f);
        assertEquals(CELL, hero.pos);
    }

    @Test public void flyingHeroCanPressInteractiveTerrainInPlace() throws Exception {
        hero.flying = true;
        level.map[CELL] = Terrain.DOOR;
        level.buildFlagMaps();

        assertTrue(tapCurrentTile());
        assertEquals(Terrain.OPEN_DOOR, level.map[CELL]);
        assertEquals(1f, hero.timeSpent, 0f);
        assertEquals(CELL, hero.pos);
        assertTrue(hero.flying);
    }

    private boolean tapCurrentTile() throws Exception {
        assertTrue(hero.handle(CELL, true));
        assertTrue(hero.curAction instanceof HeroAction.Move);
        Method actMove = Hero.class.getDeclaredMethod("actMove", HeroAction.Move.class);
        actMove.setAccessible(true);
        return (boolean) actMove.invoke(hero, hero.curAction);
    }

    private static <T> T allocate(Class<T> type) throws Exception {
        Class<?> unsafe = Class.forName("sun.misc.Unsafe");
        Field field = unsafe.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return type.cast(unsafe.getMethod("allocateInstance", Class.class).invoke(field.get(null), type));
    }

    private static class TestVent extends Vent {
        @Override protected void disarm() { active = false; }
        @Override public void activate() {}
    }

    private static class TestExplosiveVent extends ExplosiveVent {
        @Override protected void disarm() { active = false; }
        @Override public void activate() {}
    }

    private static class TestHero extends Hero {
        float timeSpent;

        @Override public void spend(float time) {
            timeSpent += time;
        }

        @Override public <T extends Buff> T buff(Class<T> type) {
            return null;
        }
    }
}
