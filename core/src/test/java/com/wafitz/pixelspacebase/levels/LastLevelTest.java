package com.wafitz.pixelspacebase.levels;

import org.junit.Test;

import static org.junit.Assert.*;

public class LastLevelTest {
    private LastLevel buildBay() {
        LastLevel level = new LastLevel();
        level.setupSize();
        level.map = new int[level.length()];
        level.vacuum = new boolean[level.length()];
        level.customTiles = new java.util.HashSet<>();
        assertTrue(level.build());
        level.decorate();
        level.createItems();
        return level;
    }

    @Test
    public void podsHaveSolidHullsAndReachableHatchesAroundAWalkableReceiver() {
        LastLevel level = buildBay();
        int center = level.exit;
        int w = level.width();
        assertEquals(13, level.customTiles.size());
        assertEquals(center, level.operationTarget(center));
        assertTrue((Terrain.flags[level.map[center]] & Terrain.PASSABLE) != 0);
        assertEquals(-1, level.operationTarget(center + w));
        for (int side : new int[]{-1, 1}) {
            checkPod(level, center + side * 2 - 4 * w, -w);
            checkPod(level, center + side * 4 - 2 * w, side);
            checkPod(level, center + side * 4 + 2 * w, side);
        }
    }

    private void checkPod(LastLevel level, int hatch, int outward) {
        assertEquals(hatch, level.operationTarget(hatch));
        assertEquals(hatch, level.operationTarget(hatch + outward));
        assertTrue((Terrain.flags[level.map[hatch]] & Terrain.SOLID) != 0);
        assertTrue((Terrain.flags[level.map[hatch + outward]] & Terrain.SOLID) != 0);
        assertTrue((Terrain.flags[level.map[hatch - outward]] & Terrain.PASSABLE) != 0);
        assertFalse(level.isVacuum(hatch - outward));
    }

    @Test
    public void damagedBridgeHasNoSafeBypassOrHiddenRoom() {
        LastLevel level = buildBay();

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
