package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.Challenges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.watabou.utils.PathFinder;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ChasmAnnexTest {
    @Test public void onlyAnEarlierSuitQualifiesDeckTwelve() {
        int previousChallenges = SpacebaseRun.challenges;
        try {
            SpacebaseRun.challenges = 0;
            assertFalse(RegularLevel.shouldAddChasmAnnex(12, 0));
            assertFalse(RegularLevel.shouldAddChasmAnnex(12, 12));
            assertFalse(RegularLevel.shouldAddChasmAnnex(12, 13));
            assertFalse(RegularLevel.shouldAddChasmAnnex(13, 11));
            assertTrue(RegularLevel.shouldAddChasmAnnex(12, 11));
            SpacebaseRun.challenges = Challenges.NO_ARMOR;
            assertFalse(RegularLevel.shouldAddChasmAnnex(12, 11));
        } finally {
            SpacebaseRun.challenges = previousChallenges;
        }
    }

    @Test public void flightCanCrossAndTheFarBankHasAWalkingReturn() {
        Level previousLevel = SpacebaseRun.level;
        try {
            EngineeringLevel level = new EngineeringLevel();
            level.width = 16;
            level.height = 12;
            level.length = level.width * level.height;
            level.map = new int[level.length];
            Arrays.fill(level.map, Terrain.WALL);
            level.visited = new boolean[level.length];
            level.mapped = new boolean[level.length];
            level.vacuum = new boolean[level.length];
            level.pressurized = new boolean[level.length];
            Room main = room(1, 2, 7, 10, Room.Type.STANDARD);
            Room annex = room(7, 2, 14, 10, Room.Type.NULL);
            main.addNeigbour(annex);
            level.rooms = new ArrayList<>(Arrays.asList(main, annex));
            for (int y = 3; y < 10; y++) {
                for (int x = 2; x < 7; x++) level.map[cell(x, y)] = Terrain.EMPTY;
            }
            level.entrance = cell(2, 3);
            level.exit = cell(2, 9);
            level.addChasmAnnex();
            level.buildFlagMaps();
            level.cleanWalls();
            PathFinder.setMapSize(level.width(), level.height());

            assertEquals(Room.Type.CHASM_ANNEX, annex.type);
            int near = cell(8, 6);
            int far = cell(11, 6);
            assertNotNull(PathFinder.find(level.entrance, level.exit, Level.passable));
            assertNull(PathFinder.find(near, far, Level.passable));
            boolean[] flying = Level.passable.clone();
            for (int i = 0; i < flying.length; i++) flying[i] |= Level.avoid[i];
            assertNotNull(PathFinder.find(near, far, flying));
            assertNotNull(PathFinder.find(far, near, flying));

            assertFalse(level.onFarBank(near));
            assertFalse(level.onFarBank(cell(10, 5)));
            assertTrue(level.onFarBank(far));
            SpacebaseRun.level = level;
            assertTrue(level.extendChasmBridge());
            assertFalse(level.extendChasmBridge());
            assertNotNull(PathFinder.find(far, near, Level.passable));
        } finally {
            SpacebaseRun.level = previousLevel;
        }
    }

    private static Room room(int left, int top, int right, int bottom, Room.Type type) {
        Room room = new Room();
        room.set(left, top, right, bottom);
        room.type = type;
        return room;
    }

    private static int cell(int x, int y) {
        return x + 16 * y;
    }
}
