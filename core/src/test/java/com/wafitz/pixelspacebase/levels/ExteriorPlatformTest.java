package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.levels.painters.ExteriorPlatformPainter;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import static org.junit.Assert.*;

public class ExteriorPlatformTest {
    @Test public void platformsUseIndependentSeedBitsOnlyOnEligibleDecks() {
        long originalSeed = SpacebaseRun.seed;
        try {
            SpacebaseRun.seed = 1L << 2;
            assertTrue(Level.shouldAssignExteriorPlatform(2));
            assertFalse(Level.shouldAssignExteriorPlatform(3));
            SpacebaseRun.seed = (1L << 27) - 1;
            for (int depth : new int[]{1, 5, 10, 15, 20, 21, 25, 26}) {
                assertFalse(Level.shouldAssignExteriorPlatform(depth));
            }
        } finally {
            SpacebaseRun.seed = originalSeed;
        }
    }

    @Test public void platformFallsAlwaysLandInSealedRoom() {
        TestLevel level = new TestLevel();
        for (int attempt = 0; attempt < 100; attempt++) {
            assertEquals(85, level.fallLandingCell(true));
        }
    }

    @Test public void ordinaryFallsUseSealedRoomChanceOrSafeFloorOnly() {
        TestLevel level = new TestLevel();
        for (int attempt = 0; attempt < 100; attempt++) {
            int cell = level.fallLandingCell(false);
            assertTrue(cell == 85 || cell == 17);
        }
    }

    @Test public void reservesUnusedRoomWithoutReplacingRewardsOrMainRoute() {
        Room main = room(1, 1, 7, 7, Room.Type.STANDARD);
        Room unused = room(7, 1, 13, 7, Room.Type.NULL);
        main.addNeigbour(unused);
        Room reward = room(1, 7, 7, 13, Room.Type.VAULT);
        assertTrue(RegularLevel.assignExteriorPlatform(Arrays.asList(main, unused, reward)));
        assertEquals(Room.Type.STANDARD, main.type);
        assertEquals(Room.Type.VAULT, reward.type);
        assertEquals(Room.Type.EXTERIOR_PLATFORM, unused.type);
        assertTrue(main.connected.containsKey(unused));
        assertEquals(1, unused.connected.size());
    }

    @Test public void rejectsLayoutsWithoutAnUnusedRoom() {
        assertFalse(RegularLevel.assignExteriorPlatform(Arrays.asList(
                room(1, 1, 7, 7, Room.Type.STANDARD))));
    }

    @Test public void onlyOpenDoorsExposeTheHeroToAdjacentVacuum() {
        TestLevel level = new TestLevel();
        int door = 85;
        level.map[door] = Terrain.OPEN_DOOR;
        assertFalse(level.isOpenToVacuum(door));
        level.setVacuum(door + level.width());
        assertTrue(level.isOpenToVacuum(door + level.width()));
        assertTrue(level.isOpenToVacuum(door));
        assertFalse(level.isVacuum(door));
        level.map[door] = Terrain.DOOR;
        assertFalse(level.isOpenToVacuum(door));
    }

    @Test public void everyDoorOrientationHasAnOpenVacuumBridge() {
        for (int side = 0; side < 4; side++) {
            TestLevel level = new TestLevel();
            Room room = room(2, 2, 8, 8, Room.Type.EXTERIOR_PLATFORM);
            Room.Door door = side == 0 ? new Room.Door(5, 2)
                    : side == 1 ? new Room.Door(8, 5)
                    : side == 2 ? new Room.Door(5, 8) : new Room.Door(2, 5);
            room.connected.put(new Room(), door);
            ExteriorPlatformPainter.paint(level, room);
            int dx = side == 1 ? -1 : side == 3 ? 1 : 0;
            int dy = side == 0 ? 1 : side == 2 ? -1 : 0;
            assertEquals(Room.Door.Type.UNLOCKED, door.type);
            int length = (dx != 0 ? room.width() : room.height()) - 2;
            for (int step = 1; step <= length; step++) {
                for (int sideOffset = -1; sideOffset <= 1; sideOffset++) {
                    int x = door.x + dx * step + dy * sideOffset;
                    int y = door.y + dy * step + dx * sideOffset;
                    int cell = x + y * level.width();
                    assertEquals(Terrain.EMPTY_SP, level.map[cell]);
                    assertTrue(level.isVacuum(cell));
                }
            }
            for (int y = room.top + 1; y < room.bottom; y++) {
                for (int x = room.left + 1; x < room.right; x++) {
                    assertNotEquals(Terrain.WALL, level.map[x + y * level.width()]);
                }
            }
            assertEquals(Terrain.CHASM, level.map[door.x + door.y * level.width()
                    + (length + 1) * (dx + dy * level.width())]);
        }
    }

    private RegularLevel station() {
        RegularLevel level = new EngineeringLevel();
        level.width = level.height = 16;
        level.length = level.width * level.height;
        level.map = new int[level.length];
        level.vacuum = new boolean[level.length];
        level.pressurized = new boolean[level.length];

        Arrays.fill(level.map, Terrain.WALL);
        return level;
    }

    @Test public void sharedWallsSurviveWhileUnsharedEdgesOpenToSpace() {
        RegularLevel level = station();
        Room platform = room(2, 6, 8, 12, Room.Type.EXTERIOR_PLATFORM);
        Room side = room(2, 1, 8, 6, Room.Type.STANDARD);
        Room end = room(8, 6, 14, 12, Room.Type.STANDARD);
        level.rooms = new ArrayList<>(Arrays.asList(side, end, platform));
        platform.connected.put(new Room(), new Room.Door(2, 7));
        level.map[5 + 5 * level.width] = Terrain.EMPTY;
        level.map[9 + 7 * level.width] = Terrain.EMPTY;
        ExteriorPlatformPainter.paint(level, platform);
        level.cleanWalls();

        for (int i = 2; i <= 8; i++) {
            assertEquals(Terrain.WALL, level.map[i + 6 * level.width]);
            assertEquals(Terrain.WALL, level.map[8 + (i + 4) * level.width]);
        }
        assertEquals(Terrain.CHASM, level.map[5 + 12 * level.width]);
        assertTrue(level.isVacuum(5 + 7 * level.width));
        assertFalse(level.isVacuum(5 + 5 * level.width));
        assertFalse(level.isVacuum(9 + 7 * level.width));
    }

    @Test public void mergedRoomSharesPlatformVacuumUpToTheNextDoor() {
        RegularLevel level = station();
        Room platform = room(1, 1, 7, 7, Room.Type.EXTERIOR_PLATFORM);
        Room merged = room(7, 3, 14, 7, Room.Type.STANDARD);
        Room sealed = room(7, 7, 14, 13, Room.Type.STANDARD);
        level.rooms = new ArrayList<>(Arrays.asList(platform, merged, sealed));
        Room.Door platformDoor = new Room.Door(1, 5);
        platform.connected.put(new Room(), platformDoor);
        ExteriorPlatformPainter.paint(level, platform);

        int opening = 7 + 5 * level.width;
        int roomFloor = 8 + 5 * level.width;
        int roomGrating = 9 + 5 * level.width;
        int doorway = 9 + 7 * level.width;
        int sealedGrating = 9 + 8 * level.width;
        // Older saves can have a bridge extending through the shared wall.
        level.map[opening - 1] = level.map[opening] = Terrain.EMPTY_SP;
        level.map[roomFloor] = Terrain.EMPTY;
        level.map[roomGrating] = Terrain.EMPTY_SP;
        level.map[roomGrating + level.width] = Terrain.VENT;
        level.map[sealedGrating] = Terrain.EMPTY_SP;
        level.setPressurized(roomGrating);
        level.setPressurized(sealedGrating);

        for (int door : new int[]{Terrain.DOOR, Terrain.OPEN_DOOR}) {
            level.map[doorway] = door;
            level.cleanWalls();
            assertTrue(level.isVacuum(opening));
            assertTrue(level.isVacuum(roomFloor));
            assertTrue(level.isVacuum(roomGrating));
            assertTrue(level.isVacuum(roomGrating + level.width));
            assertFalse(level.isVacuum(doorway));
            assertFalse(level.isVacuum(sealedGrating));
        }
    }

    private static Room room(int left, int top, int right, int bottom, Room.Type type) {
        Room room = new Room();
        room.set(left, top, right, bottom);
        room.type = type;
        return room;
    }

    private static class TestLevel extends Level {
        TestLevel() {
            width = height = 16;
            length = width * height;
            map = new int[length];
            vacuum = new boolean[length];
            Arrays.fill(map, Terrain.WALL);
        }
        @Override protected boolean build() { return true; }
        @Override protected void decorate() { }
        @Override protected void createMobs() { }
        @Override protected void createItems() { }
        @Override public int doorlessRoomLandingCell() { return 85; }
        @Override public int randomRespawnCell() { return 17; }
    }
}
