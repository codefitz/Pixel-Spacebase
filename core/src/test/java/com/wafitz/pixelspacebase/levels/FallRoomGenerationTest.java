package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.blobs.HealingTank;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.items.food.SynthesizedFood;
import com.wafitz.pixelspacebase.levels.vents.ExplosiveVent;
import com.watabou.utils.Random;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.Assert.*;

public class FallRoomGenerationTest {
    @Test public void variedFallRoomsKeepASafeLandingAndSupplies() throws Exception {
        Method create = Level.class.getDeclaredMethod("createDoorlessRoom");
        Method rewards = Level.class.getDeclaredMethod("createDoorlessRoomReward");
        create.setAccessible(true);
        rewards.setAccessible(true);

        int originalDepth = SpacebaseRun.depth;
        long originalSeed = SpacebaseRun.seed;
        HashSet<String> shapes = new HashSet<>();
        boolean hole = false, healing = false, explosive = false, airlock = false, rare = false;
        try {
            SpacebaseRun.seed = (1L << 27) - 1;
            for (int depth : new int[]{4, 9, 14, 19, 24}) {
                SpacebaseRun.depth = depth;
                TestLevel beforeBoss = new TestLevel();
                create.invoke(beforeBoss);
                assertEquals(-1, beforeBoss.doorlessRoomLandingCell());
            }

            SpacebaseRun.depth = 3;
            SpacebaseRun.seed = 0;
            TestLevel skipped = new TestLevel();
            create.invoke(skipped);
            assertEquals(-1, skipped.doorlessRoomLandingCell());


            SpacebaseRun.seed = 1L << 4;
            Random.seed(526);
            for (int sample = 0; sample < 80; sample++) {
                TestLevel level = new TestLevel();
                create.invoke(level);
                rewards.invoke(level);
                level.buildFlagMaps();
                level.cleanWalls();
                int center = level.doorlessRoomLandingCell();
                assertEquals(Terrain.EMPTY, level.map[center]);
                assertTrue(Level.passable[center]);
                assertFalse(Level.pit[center]);
                int horizontal = center + 2;
                int vertical = center + level.width() * 2;
                shapes.add((level.isDoorlessRoomCell(horizontal) && !level.isDoorlessRoomBoundaryCell(horizontal)
                        ? "wide" : "normal") + "-"
                        + (level.isDoorlessRoomCell(vertical) && !level.isDoorlessRoomBoundaryCell(vertical)
                        ? "tall" : "normal"));

                int supplies = 0;
                for (Heap heap : level.heaps.values()) {
                    assertTrue(level.isDoorlessRoomCell(heap.pos));
                    assertEquals(Terrain.EMPTY, level.map[heap.pos]);
                    for (Item item : heap.items) {
                        if (item instanceof Parts || item instanceof TorchBattery || item instanceof SynthesizedFood) {
                            supplies++;
                        } else {
                            rare = true;
                        }
                    }
                }
                assertTrue(supplies == 1 || supplies == 2);
                for (int cell = 0; cell < level.length(); cell++) {
                    if (!level.isDoorlessRoomCell(cell)) continue;
                    if (level.map[cell] == Terrain.CHASM) {
                        assertTrue(Level.pit[cell]);
                        hole = true;
                    }
                    if (level.map[cell] == Terrain.HEALING_TANK) {
                        assertNotNull(level.blobs.get(HealingTank.class));
                        healing = true;
                    }
                    if (level.map[cell] == Terrain.VENT) {
                        assertTrue(level.vents.get(cell) instanceof ExplosiveVent);
                        assertTrue(level.vents.get(cell).visible);
                        explosive = true;
                    }
                    if (level.map[cell] == Terrain.DOOR && !airlock) {
                        assertAirlockCrossesAVacuumGap(level, cell);
                        airlock = true;
                    }
                }
            }
        } finally {
            SpacebaseRun.depth = originalDepth;
            SpacebaseRun.seed = originalSeed;
            Random.seed();
        }
        assertEquals(3, shapes.size());
        assertTrue(hole && healing && explosive && airlock && rare);
    }

    private static void assertAirlockCrossesAVacuumGap(TestLevel level, int door) {
        int center = level.doorlessRoomLandingCell();
        int dx = Integer.compare(door % level.width(), center % level.width());
        int dy = Integer.compare(door / level.width(), center / level.width());
        int step = dx + dy * level.width();
        int gap = door + step;
        int dock = gap + step;

        assertFalse(level.isDoorlessRoomCell(gap));
        assertEquals(Terrain.CHASM, level.map[gap]);
        assertTrue(level.isVacuum(gap));
        assertTrue(Level.avoid[gap]);
        assertFalse(Level.passable[gap]);
        assertEquals(Terrain.DOOR, level.map[dock]);
        assertTrue(Level.passable[dock + step]);
    }

    private static class TestLevel extends MaintenanceLevel {
        TestLevel() {
            width = 24;
            height = 18;
            length = width * height;
            map = new int[length];
            Arrays.fill(map, Terrain.WALL);
            visited = new boolean[length];
            mapped = new boolean[length];
            vacuum = new boolean[length];
            pressurized = new boolean[length];
            mobs = new HashSet<>();
            heaps = new TestCells<>();
            mines = new TestCells<>();
            vents = new TestCells<>();
            blobs = new HashMap<>();
            customTiles = new HashSet<>();
            rooms = new ArrayList<>();
            Room station = new Room();
            station.set(13, 4, 21, 12);
            station.type = Room.Type.STANDARD;
            rooms.add(station);
            for (int y = 5; y < 12; y++) {
                Arrays.fill(map, y * width + 14, y * width + 21, Terrain.EMPTY);
            }
        }
    }
}
