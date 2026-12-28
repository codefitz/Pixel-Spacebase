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
        // The saved pads are too close to fixtures/walls for the full disk.
        int[] frames = new int[level.length()];
        TransporterRooms.paint(level, level.entrance, frames);
        TransporterRooms.paint(level, level.exit, frames);
        assertEquals(45, frames[level.entrance]);
        assertEquals(45, frames[level.exit]);
        assertFalse(level.prepareTransporterRooms());
    }

    @Test
    public void sectorsShareTheDiskAndKeepObstructionsVisible() {
        RegularLevel[] decks = {new SecurityBlockLevel(), new EngineeringLevel(),
                new HabitationRingLevel(), new DeepContainmentDeckLevel(), new LastWorkshopLevel()};
        int[] rows = {0, 16, 32, 48, 32};
        for (int i = 0; i < decks.length; i++) {
            RegularLevel level = decks[i];
            level.map = new int[level.length()];
            Arrays.fill(level.map, Terrain.EMPTY);
            level.roomEntrance = new Room();
            level.roomEntrance.set(1, 1, 7, 7);
            level.roomExit = new Room();
            level.roomExit.set(8, 1, 14, 7);
            int w = level.width();
            level.entrance = 4 + 4 * w;
            level.exit = 11 + 4 * w;
            level.map[level.entrance] = Terrain.ENTRANCE;
            level.map[level.exit] = Terrain.EXIT;
            int[] frames = new int[level.length()];
            Arrays.fill(frames, -1);
            level.map[w + 2] = Terrain.DOOR;
            level.map[w + 3] = Terrain.WALL;
            level.map[w + 6] = Terrain.OPEN_DOOR;
            TransporterRooms.paint(level, level.entrance, frames);
            assertEquals(-1, frames[w + 2]);
            assertEquals(rows[i] + 3, frames[w + 3]);
            assertEquals(-1, frames[w + 6]);
            for (int pad : new int[]{level.entrance, level.exit}) {
                TransporterRooms.paint(level, pad, frames);
                for (int y = -1; y <= 1; y++) {
                    for (int x = -1; x <= 1; x++) {
                        assertEquals(rows[i] + 8 + 3 * y + x, frames[pad + y * w + x]);
                    }
                }
                for (int terrain : new int[]{Terrain.DOOR, Terrain.WATER, Terrain.VENT, Terrain.SIGN, Terrain.BREAKER}) {
                    level.map[pad + 1] = terrain;
                    Arrays.fill(frames, -1);
                    TransporterRooms.paint(level, pad, frames);
                    assertEquals(-1, frames[pad + 1]);
                    assertEquals(rows[i] + 13, frames[pad]);
                }
            }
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
