package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.actors.mobs.ContainmentMass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FinalBossSealedRoomTest {
    @Test
    public void bridgeHasDryRoutesToBossAndHatchAfterSealOpens() {
        DeepContainmentCoreLevel level = new DeepContainmentCoreLevel();
        level.width = level.height = 32;
        level.length = 32 * 32;
        level.map = new int[level.length];
        Arrays.fill(level.map, Terrain.WALL);
        assertTrue(level.build());
        level.decorate();
        assertEquals(16 + 16 * 32, level.entrance);
        assertEquals(Terrain.LOCKED_EXIT, level.map[level.exit]);
        for (int x = 0; x < 7; x++) {
            int cell = 13 + x + 5 * 32;
            assertEquals(64 + x, level.bridgeVisual(cell, level.map[cell]));
        }
        for (int y = -2; y <= 2; y++) {
            for (int x = -2; x <= 2; x++) {
                if (Math.max(Math.abs(x), Math.abs(y)) != 2) continue;
                int cell = level.entrance + x + y * 32;
                assertEquals(Terrain.WALL, level.map[cell]);
                level.map[cell] = Terrain.EMPTY;
            }
        }
        boolean[] seen = new boolean[level.length];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(level.entrance);
        while (!queue.isEmpty()) {
            int cell = queue.remove();
            for (int step : new int[]{-1, 1, -32, 32}) {
                int next = cell + step;
                if (!seen[next] && level.map[next] == Terrain.EMPTY) {
                    seen[next] = true;
                    queue.add(next);
                }
            }
        }
        assertTrue(seen[level.exit - 32]);
        for (int y = 8; y <= 10; y++) {
            for (int x = 15; x <= 17; x++) assertTrue(seen[x + 32 * y]);
        }
    }

    @Test
    public void finalBossSkipsSharedChamberGeneration() throws Exception {
        DeepContainmentCoreLevel level = new DeepContainmentCoreLevel();
        assertFalse(level.needsDoorlessRoom());
        // Both new-game generation and old-save migration use this method.
        // An unbuilt level has no map: the exclusion must happen before painting.
        Method generate = Level.class.getDeclaredMethod("createDoorlessRoom");
        generate.setAccessible(true);
        generate.invoke(level);
        assertEquals(-1, level.doorlessRoomLandingCell());
    }

    @Test
    public void shortcutDoorSurvivesArenaSealAndMeltsOnRetreatWhileAnAngelLives() throws Exception {
        DeepContainmentCoreLevel level = new DeepContainmentCoreLevel();
        level.width = level.height = 7;
        level.length = 49;
        level.map = new int[level.length];
        level.mobs = new HashSet<>();
        level.entrance = 24;
        level.map[level.entrance] = Terrain.ENTRANCE;
        assertFalse(level.isShortcutDoor(25));
        assertTrue(level.shortcutMeltsOnRetreat());

        int door = level.openShortcutDoor();
        assertEquals(25, door);
        assertTrue(Level.passable[door]);

        Field stairs = DeepContainmentCoreLevel.class.getDeclaredField("stairs");
        stairs.setAccessible(true);
        stairs.setInt(level, level.entrance);
        level.entrance = -1;
        Field entered = DeepContainmentCoreLevel.class.getDeclaredField("enteredArena");
        entered.setAccessible(true);
        entered.setBoolean(level, true);
        assertTrue(level.isShortcutDoor(door));
        assertEquals(door, level.campaignEntrance());

        ContainmentMass.BurningFist angel = new ContainmentMass.BurningFist();
        level.mobs.add(angel);
        assertTrue(level.shortcutMeltsOnRetreat());
        level.mobs.remove(angel);
        assertFalse(level.shortcutMeltsOnRetreat());
    }

    @Test
    public void normalDecksStillRequireChambers() {
        assertTrue(new MaintenanceLevel().needsDoorlessRoom());
        assertTrue(new HabitationRingLevel().needsDoorlessRoom());
        assertTrue(new DeepContainmentDeckLevel().needsDoorlessRoom());
    }
}
