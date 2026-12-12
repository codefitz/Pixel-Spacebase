package com.wafitz.pixelspacebase.levels;

import org.junit.Test;

import static org.junit.Assert.*;

public class LastLevelTest {
    @Test
    public void damagedBridgeHasNoSafeBypassOrHiddenRoom() {
        LastLevel level = new LastLevel();
        level.setupSize();
        level.map = new int[level.length()];
        level.vacuum = new boolean[level.length()];
        assertTrue(level.build());
        level.decorate();

        assertFalse(level.needsDoorlessRoom());
        assertFalse(level.isVacuum(level.entrance));
        assertFalse(level.isVacuum(level.exit));
        for (int cell = 9 * level.width(); cell < 16 * level.width(); cell++) {
            assertNotEquals(Terrain.WATER, level.map[cell]);
        }
        for (int side : new int[]{-1, 1}) {
            boolean wall = false, breach = false;
            for (int y = 16; y < level.height() - 3; y++) {
                int center = y * level.width() + level.width() / 2;
                assertTrue((Terrain.flags[level.map[center]] & Terrain.PASSABLE) != 0);
                assertTrue(level.isVacuum(center));
                assertTrue(level.isVacuum(center + side));
                int hull = level.map[center + 2 * side];
                wall |= hull == Terrain.WALL;
                breach |= hull == Terrain.CHASM;
            }
            assertTrue(wall && breach);
        }
    }
}
