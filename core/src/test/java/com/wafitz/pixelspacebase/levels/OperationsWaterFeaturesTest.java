package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.Assert.*;

public class OperationsWaterFeaturesTest {

    @Test
    public void engineeringDecksPlaceWaterOnlyAsRoomFeaturesClearOfCorridorsAndDoorways() {
        int previousDepth = SpacebaseRun.depth;
        long previousSeed = SpacebaseRun.seed;
        Level previousLevel = SpacebaseRun.level;
        Hero previousHero = SpacebaseRun.hero;
        boolean[] previousVisible = SpacebaseRun.visible;
        int previousChallenges = SpacebaseRun.challenges;
        try {
            SpacebaseRun.hero = new Hero();
            SpacebaseRun.challenges = 0;
            Generator.reset();
            Upgrade.initLabels();
            Plasmid.initColors();

            boolean sawMiddle = false;
            boolean sawWall = false;
            int totalWaterFeatures = 0;

            for (int sample = 0; sample < 40; sample++) {
                SpacebaseRun.depth = 11 + (sample % 4);
                SpacebaseRun.seed = 1000L + sample * 37L;
                Room.shuffleTypes();
                EngineeringLevel level = new EngineeringLevel() {
                    @Override public Heap drop(Item item, int cell) {
                        Heap heap = heaps.get(cell);
                        if (heap == null) {
                            heap = new Heap();
                            heap.pos = cell;
                            heaps.put(cell, heap);
                        }
                        if (item != null) heap.drop(item);
                        return heap;
                    }
                };
                level.width = 32;
                level.height = 32;
                level.length = level.width * level.height;
                level.map = new int[level.length];
                level.visited = new boolean[level.length];
                level.mapped = new boolean[level.length];
                level.vacuum = new boolean[level.length];
                level.pressurized = new boolean[level.length];
                level.feeling = (sample % 5 == 0) ? Level.Feeling.WATER : Level.Feeling.NONE;
                SpacebaseRun.visible = new boolean[level.length];
                PathFinder.setMapSize(level.width(), level.height());

                Random.seed(SpacebaseRun.seed);
                do {
                    Arrays.fill(level.map, Terrain.WALL);
                    level.mobs = new HashSet<>();
                    level.heaps = new TestCells<>();
                    level.blobs = new HashMap<>();
                    level.mines = new TestCells<>();
                    level.vents = new RemovableCells<>();
                    level.customTiles = new HashSet<>();
                    level.rooms = null;
                    level.mainEdge = 0;
                    level.voidDoors = 0;
                } while (!level.build());
                level.decorate();
                level.buildFlagMaps();
                level.cleanWalls();
                level.addVoidDoors();

                for (int cell = 0; cell < level.length(); cell++) {
                    if (level.map[cell] != Terrain.WATER) continue;
                    Room room = level.room(cell);
                    assertNotNull("Water outside any room", room);
                    assertNotEquals(Room.Type.TUNNEL, room.type);
                    assertNotEquals(Room.Type.PASSAGE, room.type);
                    assertNotEquals(Room.Type.ENTRANCE, room.type);
                    assertNotEquals(Room.Type.EXIT, room.type);
                    assertFalse("Water on doorway cell", isDoorwayCell(room, cell, level.width()));
                }

                for (Room room : level.rooms) {
                    if (room.type != Room.Type.STANDARD) continue;
                    boolean hasBridgeFloor = false;
                    ArrayList<Point> waterCells = new ArrayList<>();
                    for (int y = room.top + 1; y < room.bottom; y++) {
                        for (int x = room.left + 1; x < room.right; x++) {
                            int tile = level.map[x + y * level.width()];
                            if (tile == Terrain.EMPTY_SP) hasBridgeFloor = true;
                            if (tile == Terrain.WATER) waterCells.add(new Point(x, y));
                        }
                    }
                    if (waterCells.isEmpty() || hasBridgeFloor) continue;
                    totalWaterFeatures++;

                    int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
                    int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
                    for (Point p : waterCells) {
                        minX = Math.min(minX, p.x);
                        maxX = Math.max(maxX, p.x);
                        minY = Math.min(minY, p.y);
                        maxY = Math.max(maxY, p.y);
                    }
                    int expectedArea = (maxX - minX + 1) * (maxY - minY + 1);
                    assertEquals("Water feature should be a solid rectangle", expectedArea, waterCells.size());
                    assertTrue("Water feature should be at least 2 tiles", waterCells.size() >= 2);

                    // Never touches any doorway or open perimeter cell (including void doors).
                    for (int x = room.left + 1; x < room.right; x++) {
                        assertOpeningClear(level, x, room.top, waterCells);
                        assertOpeningClear(level, x, room.bottom, waterCells);
                    }
                    for (int y = room.top + 1; y < room.bottom; y++) {
                        assertOpeningClear(level, room.left, y, waterCells);
                        assertOpeningClear(level, room.right, y, waterCells);
                    }
                    for (Room.Door door : room.connected.values()) {
                        if (door != null) {
                            for (Point w : waterCells) {
                                assertTrue("Water should not touch doorway",
                                        Math.abs(w.x - door.x) > 1 || Math.abs(w.y - door.y) > 1);
                            }
                        }
                    }

                    boolean touchesWall = (minX == room.left + 1) || (maxX == room.right - 1)
                            || (minY == room.top + 1) || (maxY == room.bottom - 1);
                    if (touchesWall) sawWall = true;
                    else sawMiddle = true;
                }
            }

            assertTrue("Expected water features across Operations decks", totalWaterFeatures >= 40);
            assertTrue("Expected middle-of-room water features", sawMiddle);
            assertTrue("Expected wall-aligned water features", sawWall);
        } finally {
            Random.seed();
            SpacebaseRun.depth = previousDepth;
            SpacebaseRun.seed = previousSeed;
            SpacebaseRun.level = previousLevel;
            SpacebaseRun.hero = previousHero;
            SpacebaseRun.visible = previousVisible;
            SpacebaseRun.challenges = previousChallenges;
            if (previousLevel != null) PathFinder.setMapSize(previousLevel.width(), previousLevel.height());
        }
    }

    @Test
    public void engineeringBossArenaPlacesCleanWaterFeaturesOutsideEntranceAndDoorways() {
        boolean sawMiddle = false;
        boolean sawWall = false;
        int totalBasins = 0;

        try {
            for (int sample = 0; sample < 25; sample++) {
                Random.seed(2000L + sample * 53L);
                EngineeringBossLevel level = new EngineeringBossLevel();
                level.width = 32;
                level.height = 32;
                level.length = level.width * level.height;
                level.map = new int[level.length];
                Arrays.fill(level.map, Terrain.WALL);
                level.mobs = new HashSet<>();
                level.heaps = new TestCells<>();
                level.blobs = new HashMap<>();
                level.mines = new TestCells<>();
                level.vents = new TestCells<>();
                level.customTiles = new HashSet<>();
                PathFinder.setMapSize(level.width(), level.height());

                assertTrue(level.build());
                level.decorate();

                int door = -1;
                for (int cell = 0; cell < level.length(); cell++) {
                    if (level.map[cell] == Terrain.DOOR) {
                        door = cell;
                        break;
                    }
                }
                assertTrue(door >= 0);
                int doorX = door % level.width();
                int doorY = door / level.width();
                int exitX = level.exit % level.width();
                int exitY = level.exit / level.width();

                boolean[] seen = new boolean[level.length()];
                for (int cell = 0; cell < level.length(); cell++) {
                    if (level.map[cell] != Terrain.WATER || seen[cell]) continue;

                    ArrayList<Point> component = collectComponent(level, cell, seen);
                    totalBasins++;

                    int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
                    int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
                    for (Point p : component) {
                        // Never inside the central entrance chamber (13..19, 13..19).
                        assertFalse(p.x >= 13 && p.x <= 19 && p.y >= 13 && p.y <= 19);
                        assertTrue(Math.abs(p.x - doorX) > 2 || Math.abs(p.y - doorY) > 2);
                        assertTrue(Math.abs(p.x - exitX) > 2 || Math.abs(p.y - exitY) > 2);
                        minX = Math.min(minX, p.x);
                        maxX = Math.max(maxX, p.x);
                        minY = Math.min(minY, p.y);
                        maxY = Math.max(maxY, p.y);
                    }
                    assertEquals("Boss arena water feature should be rectangular",
                            (maxX - minX + 1) * (maxY - minY + 1), component.size());
                    assertTrue(component.size() >= 4);

                    boolean touchesWall = touchesSolidWall(level, minX, minY, maxX, maxY);
                    if (touchesWall) sawWall = true;
                    else sawMiddle = true;
                }
            }

            assertTrue("Expected water features in Operations boss arena", totalBasins >= 50);
            assertTrue("Expected open-space water features in boss arena", sawMiddle);
            assertTrue("Expected wall-aligned water features in boss arena", sawWall);
        } finally {
            Random.seed();
        }
    }

    private static void assertOpeningClear(Level level, int x, int y, ArrayList<Point> waterCells) {
        int tile = level.map[x + y * level.width()];
        if (tile == Terrain.WALL || tile == Terrain.WALL_DECO) return;
        for (Point w : waterCells) {
            assertTrue("Water should not touch room opening at (" + x + "," + y + ")",
                    Math.abs(w.x - x) > 1 || Math.abs(w.y - y) > 1);
        }
    }

    private static boolean isDoorwayCell(Room room, int cell, int width) {
        int x = cell % width;
        int y = cell / width;
        for (Room.Door door : room.connected.values()) {
            if (door != null && door.x == x && door.y == y) return true;
        }
        return x == room.left || x == room.right || y == room.top || y == room.bottom;
    }

    private static ArrayList<Point> collectComponent(Level level, int start, boolean[] seen) {
        ArrayList<Point> points = new ArrayList<>();
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        seen[start] = true;
        while (!queue.isEmpty()) {
            int cur = queue.removeFirst();
            int x = cur % level.width();
            int y = cur / level.width();
            points.add(new Point(x, y));
            for (int offset : PathFinder.NEIGHBOURS8) {
                int next = cur + offset;
                if (next >= 0 && next < level.length() && !seen[next] && level.map[next] == Terrain.WATER) {
                    seen[next] = true;
                    queue.add(next);
                }
            }
        }
        return points;
    }

    private static boolean touchesSolidWall(Level level, int minX, int minY, int maxX, int maxY) {
        for (int x = minX; x <= maxX; x++) {
            if (isWall(level.map[x + (minY - 1) * level.width()])
                    || isWall(level.map[x + (maxY + 1) * level.width()])) {
                return true;
            }
        }
        for (int y = minY; y <= maxY; y++) {
            if (isWall(level.map[(minX - 1) + y * level.width()])
                    || isWall(level.map[(maxX + 1) + y * level.width()])) {
                return true;
            }
        }
        return false;
    }

    private static boolean isWall(int tile) {
        return tile == Terrain.WALL || tile == Terrain.WALL_DECO;
    }

    private static class RemovableCells<T> extends TestCells<T> {
        @Override public void remove(int cell) { put(cell, null); }
    }
}
