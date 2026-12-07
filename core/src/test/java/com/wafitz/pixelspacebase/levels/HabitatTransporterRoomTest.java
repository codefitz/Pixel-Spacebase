package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.levels.vents.FrostVent;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.watabou.utils.SparseArray;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class HabitatTransporterRoomTest {

    @Test
    public void clearsBothPlatformsAndKeepsBaysWithinThePanelLimit() {
        HabitationRingLevel level = new HabitationRingLevel();
        level.width = 16;
        level.height = 16;
        level.length = level.width * level.height;
        level.map = new int[level.length];
        Arrays.fill(level.map, Terrain.EMPTY);
        level.heaps = emptyObjects();
        level.mines = emptyObjects();
        level.mobs = new HashSet<>();
        level.vents = new SparseArray<Vent>() {
            private final HashMap<Integer, Vent> traps = new HashMap<>();

            @Override public void put(int cell, Vent trap) { traps.put(cell, trap); }
            @Override public Vent get(int cell) { return traps.get(cell); }
            @Override public void remove(int cell) { traps.remove(cell); }
        };
        level.roomEntrance = new Room();
        level.roomEntrance.set(1, 1, 6, 5);
        level.roomExit = new Room();
        level.roomExit.set(8, 1, 13, 5);

        for (int first : new int[]{cell(level, 2, 2), cell(level, 9, 2)}) {
            level.map[first] = Terrain.LIGHTEDVENT;
            level.map[first + 1] = Terrain.OFFVENT;
            level.map[first + 2] = Terrain.HIDDEN_VENT;
            level.vents.put(first + 2, new FrostVent().set(first + 2));
            level.map[first + 3] = Terrain.INACTIVE_VENT;
        }
        level.entrance = cell(level, 3, 3);
        level.exit = cell(level, 12, 4);
        level.map[level.entrance] = Terrain.ENTRANCE;
        level.map[level.exit] = Terrain.EXIT;
        int fixture = level.entrance + 1;
        level.map[fixture] = Terrain.SIGN;
        int platformTrap = level.exit - level.width();
        level.map[platformTrap] = Terrain.VENT;
        level.vents.put(platformTrap, new FrostVent().set(platformTrap));
        int outside = cell(level, 3, 7);
        level.map[outside] = Terrain.OFFVENT;

        assertTrue(level.prepareTransporterRooms());
        for (int first : new int[]{cell(level, 2, 2), cell(level, 9, 2)}) {
            assertEquals(Terrain.LIGHTEDVENT, level.map[first]);
            assertEquals(Terrain.OFFVENT, level.map[first + 1]);
            assertEquals(Terrain.EMPTY, level.map[first + 3]);
            assertNull(level.vents.get(first + 2));
        }
        assertEquals(Terrain.SIGN, level.map[cell(level, 4, 2)]);
        assertEquals(Terrain.EMPTY, level.map[fixture]);
        assertEquals(Terrain.EMPTY, level.map[platformTrap]);
        assertNull(level.vents.get(platformTrap));
        assertEquals(Terrain.ENTRANCE, level.map[level.entrance]);
        assertEquals(Terrain.EXIT, level.map[level.exit]);
        assertEquals(Terrain.OFFVENT, level.map[outside]);
        assertPlatform(level, level.entrance);
        assertPlatform(level, level.exit - level.width() - 1);
        assertFalse(level.prepareTransporterRooms());
    }

    private static void assertPlatform(HabitationRingLevel level, int origin) {
        int[] cells = {origin, origin + 1, origin + level.width(), origin + level.width() + 1};
        for (int quadrant = 0; quadrant < cells.length; quadrant++) {
            assertEquals(73 + quadrant, HabitationRingLevel.transporterRoomVisual(level, cells[quadrant], Terrain.EMPTY));
        }
    }

    private static <T> SparseArray<T> emptyObjects() {
        return new SparseArray<T>() {
            @Override public T get(int cell) { return null; }
        };
    }

    private static int cell(HabitationRingLevel level, int x, int y) {
        return y * level.width() + x;
    }
}
