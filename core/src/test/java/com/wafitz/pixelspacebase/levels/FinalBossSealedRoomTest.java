package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.actors.mobs.ContainmentMass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashSet;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FinalBossSealedRoomTest {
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
