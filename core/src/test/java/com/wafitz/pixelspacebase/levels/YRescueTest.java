package com.wafitz.pixelspacebase.levels;

import com.watabou.utils.PathFinder;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.StrandedRoomRescue;
import com.wafitz.pixelspacebase.actors.buffs.YRescueJourney;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.wafitz.pixelspacebase.actors.mobs.npcs.YInterlude;
import com.wafitz.pixelspacebase.actors.mobs.npcs.YTrader;
import com.wafitz.pixelspacebase.actors.mobs.npcs.YRescuer;
import com.wafitz.pixelspacebase.scenes.InterlevelScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.wafitz.pixelspacebase.items.Heap;
import org.junit.Test;
import java.util.ArrayList;
import java.util.HashMap;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class YRescueTest {
    @Test public void destinationsIncludeUnexploredCommandButNeverBossesOrEnding() {
        int before = Statistics.deepestFloor;
        try {
            Statistics.deepestFloor = 2;
            ArrayList<Integer> destinations = YRescuer.rescueDestinations(1);
            assertTrue(destinations.contains(24));
            assertTrue(destinations.contains(6));
            assertFalse(destinations.contains(1));
            assertFalse(destinations.contains(26));
            for (int depth : destinations) {
                assertFalse(SpacebaseRun.bossLevel(depth));
                assertTrue(SpacebaseRun.canVisitDepth(depth));
            }
        } finally { Statistics.deepestFloor = before; }
    }

    @Test public void rescueKeepsTheResidentYAndRemovesLegacyDuplicates() {
        Hero hero = SpacebaseRun.hero;
        Level level = SpacebaseRun.level;
        int depth = SpacebaseRun.depth;
        try {
            SpacebaseRun.depth = 18;
            YRescueJourney journey = new YRescueJourney();
            journey.recordFall(3);
            journey.rescueDepth = 18;
            journey.phase = YRescueJourney.Phase.VISITING;
            SpacebaseRun.hero = new Hero() {
                @Override public <T extends Buff> T buff(Class<T> type) {
                    return type == YRescueJourney.class ? type.cast(journey) : super.buff(type);
                }
            };
            for (Mob resident : new Mob[]{new Y(), new YTrader()}) {
                SpacebaseRun.level = new TestLevel();
                SpacebaseRun.level.mobs.add(resident);
                SpacebaseRun.level.mobs.add(new YRescuer());
                YRescuer.placeOn(SpacebaseRun.level);
                YRescuer.placeOn(SpacebaseRun.level);
                assertEquals(1, SpacebaseRun.level.mobs.size());
                assertTrue(SpacebaseRun.level.mobs.contains(resident));
            }
        } finally {
            SpacebaseRun.hero = hero;
            SpacebaseRun.level = level;
            SpacebaseRun.depth = depth;
        }
    }

    @Test public void stationSearchCountsOnlyDestinationTurnsAndSurvivesReload() {
        int depth = SpacebaseRun.depth;
        try {
            YRescueJourney journey = new YRescueJourney();
            journey.recordFall(3);
            journey.rescueDepth = 24;
            journey.phase = YRescueJourney.Phase.VISITING;
            SpacebaseRun.depth = 23;
            journey.recordHeroTurn();
            SpacebaseRun.depth = 24;
            for (int i = 0; i < 199; i++) journey.recordHeroTurn();
            IntBundle saved = new IntBundle();
            journey.storeInBundle(saved);
            journey = new YRescueJourney();
            journey.restoreFromBundle(saved);
            assertFalse(journey.searchExpired());
            journey.recordHeroTurn();
            assertTrue(journey.searchExpired());
            journey.destination = YRescueJourney.Destination.BOSS;
            assertFalse(journey.searchExpired());
            journey.destination = YRescueJourney.Destination.STATION;
            assertTrue(journey.searchingForY());
            journey.markYFound();
            assertFalse(journey.searchingForY());
            journey.storeInBundle(saved);
            journey = new YRescueJourney();
            journey.restoreFromBundle(saved);
            assertFalse(journey.searchExpired());
            assertFalse(journey.searchingForY());
        } finally { SpacebaseRun.depth = depth; }
    }

    @Test public void ticketPersistsAndAnotherFallPreservesAnActiveOrigin() {
        YRescueJourney original = new YRescueJourney();
        original.recordFall(12);
        original.rescueDepth = 24;
        original.phase = YRescueJourney.Phase.VISITING;
        IntBundle saved = new IntBundle();
        original.storeInBundle(saved);
        YRescueJourney restored = new YRescueJourney();
        restored.restoreFromBundle(saved);
        assertEquals(12, restored.sourceDepth);
        assertEquals(24, restored.rescueDepth);
        restored.recordFall(23);
        assertEquals(12, restored.sourceDepth);
        assertEquals(24, restored.rescueDepth);
    }

    @Test public void mazeVisitSurvivesReloadAndRecognisesOldPunishments() {
        IntBundle original = new IntBundle();
        Statistics.storeInBundle(original);
        try {
            Statistics.yVisitedMaze = true;
            IntBundle saved = new IntBundle();
            Statistics.storeInBundle(saved);
            Statistics.restoreFromBundle(new IntBundle());
            assertFalse(Statistics.yVisitedMaze);
            Statistics.restoreFromBundle(saved);
            assertTrue(Statistics.yVisitedMaze);
            IntBundle legacy = new IntBundle();
            legacy.put("yPunishedZap", true);
            Statistics.restoreFromBundle(legacy);
            assertTrue(Statistics.yVisitedMaze);
        } finally {
            Statistics.restoreFromBundle(original);
        }
    }

    @Test public void onlyTheFifthZapEndsYAppearancesAcrossSaves() {
        IntBundle original = new IntBundle();
        Statistics.storeInBundle(original);
        try {
            Statistics.reset();
            Statistics.yVisitedMaze = true;
            Statistics.yRescueDepartures = 8;
            for (Mob y : new Mob[]{new Y(), new YRescuer(), new YInterlude(), new YTrader()}) {
                assertTrue(Y.isY(y));
                Statistics.recordYZap();
                assertFalse(Statistics.yGone());
            }
            assertFalse(Y.isY(new TestMob()));
            IntBundle saved = new IntBundle();
            Statistics.storeInBundle(saved);
            Statistics.reset();
            Statistics.restoreFromBundle(saved);
            assertFalse(Statistics.yGone());
            Statistics.recordYZap();
            assertTrue(Statistics.yGone());
            Statistics.storeInBundle(saved);
            Statistics.reset();
            assertFalse(Statistics.yGone());
            Statistics.restoreFromBundle(saved);
            assertTrue(Statistics.yGone());
            IntBundle legacy = new IntBundle();
            legacy.put("yPunishedZap", true);
            Statistics.restoreFromBundle(legacy);
            for (int i = 0; i < 3; i++) Statistics.recordYZap();
            assertFalse(Statistics.yGone());
            Statistics.recordYZap();
            assertTrue(Statistics.yGone());
        } finally {
            Statistics.restoreFromBundle(original);
        }
    }

    @Test public void mazeRepeatsStartOneChaseAndSettleOnlyTheFirstOutcome() {
        boolean visited = Statistics.yVisitedMaze;
        Level previous = SpacebaseRun.level;
        com.wafitz.pixelspacebase.actors.hero.Hero hero = SpacebaseRun.hero;
        boolean[] passable = Level.passable;
        try {
            Statistics.yVisitedMaze = false;
            DarkMazeLevel maze = new DarkMazeLevel();
            SpacebaseRun.level = maze;
            maze.setupSize();
            maze.mobs = new java.util.HashSet<>();
            maze.map = new int[maze.length()];
            PathFinder.setMapSize(maze.width(), maze.height());
            maze.build();
            Level.passable = new boolean[maze.length()];
            for (int i = 0; i < maze.length(); i++) Level.passable[i] = maze.map[i] != Terrain.WALL;
            assertEquals(maze.entrance, maze.startVisit());
            assertTrue(maze.mobs.isEmpty());
            maze.checkExit(maze.exit);
            assertEquals(37, maze.resultingParts(37));

            int landing = maze.startVisit();
            assertFalse(maze.exitReached);
            DarkMazeLevel.Pursuer alien = (DarkMazeLevel.Pursuer) maze.mobs.iterator().next();
            PathFinder.buildDistanceMap(maze.exit, Level.passable, maze.length());
            int[] distance = PathFinder.distance;
            for (int i = 0; i < maze.length(); i++) {
                if (Level.passable[i]) assertTrue(distance[i] <= distance[alien.pos]);
            }
            assertEquals(distance[alien.pos] - 8, distance[landing]);
            maze.checkExit(maze.exit);
            alien.interact();
            assertEquals(74, maze.resultingParts(37));

            maze.startVisit();
            assertEquals(1, maze.mobs.size());
            alien = (DarkMazeLevel.Pursuer) maze.mobs.iterator().next();
            SpacebaseRun.hero = new com.wafitz.pixelspacebase.actors.hero.Hero();
            SpacebaseRun.hero.pos = PathFinder.getStep(alien.pos, maze.exit, Level.passable);
            assertFalse(alien.act());
            maze.checkExit(maze.exit);
            assertTrue(maze.exitReached);
            assertEquals(0, maze.resultingParts(37));
        } finally {
            SpacebaseRun.hero = hero;
            Statistics.yVisitedMaze = visited;
            SpacebaseRun.level = previous;
            Level.passable = passable;
            if (previous != null) PathFinder.setMapSize(previous.width(), previous.height());
        }
    }

    @Test public void chamberDecisionRoundTripsWithoutChangingUndecidedSaves() {
        IntBundle saved = new IntBundle();
        StrandedRoomRescue rescue = new StrandedRoomRescue();
        rescue.restoreFromBundle(saved);
        IntBundle undecided = new IntBundle();
        rescue.storeInBundle(undecided);
        assertFalse(undecided.contains("refused"));

        for (boolean refused : new boolean[]{false, true}) {
            saved.put("refused", refused);
            rescue.restoreFromBundle(saved);
            IntBundle restored = new IntBundle();
            rescue.storeInBundle(restored);
            assertTrue(restored.contains("refused"));
            assertEquals(refused, restored.getBoolean("refused"));
        }
    }

    @Test public void sealedRoomFallsPersistIndependentlyOfRescueDepartures() {
        IntBundle original = new IntBundle();
        Statistics.storeInBundle(original);
        try {
            Statistics.sealedRoomFalls = 3;
            Statistics.yRescueDepartures = 1;
            IntBundle saved = new IntBundle();
            Statistics.storeInBundle(saved);

            Statistics.reset();
            assertEquals(0, Statistics.sealedRoomFalls);
            Statistics.restoreFromBundle(saved);
            assertEquals(3, Statistics.sealedRoomFalls);
            assertEquals(1, Statistics.yRescueDepartures);
        } finally {
            Statistics.restoreFromBundle(original);
        }
    }

    @Test public void punishmentReturnKeepsExactOriginAndSuspendedSideJourney() {
        YRescueJourney previous = new YRescueJourney();
        previous.recordFall(12, 19);
        previous.destinationIdentity = "alien_2";
        previous.phase = YRescueJourney.Phase.VISITING;

        IntBundle saved = new IntBundle();
        saved.put("journeyVersion", 1);
        saved.put("sourceDepth", 12);
        saved.put("sourcePos", 73);
        saved.put("rescueDepth", 12);
        saved.put("phase", "RETURNING");
        saved.put("destination", "DARK_MAZE");
        saved.put("destinationIdentity", YRescueJourney.PUNISHMENT_MAZE);
        saved.put("suspendedRescue", previous);

        YRescueJourney journey = new YRescueJourney();
        journey.restoreFromBundle(saved);
        IntBundle checkpoint = new IntBundle();
        journey.storeInBundle(checkpoint);
        YRescueJourney restored = new YRescueJourney();
        restored.restoreFromBundle(checkpoint);

        int returnDepth = InterlevelScene.returnDepth;
        int returnPos = InterlevelScene.returnPos;
        boolean returnAtEntrance = InterlevelScene.returnAtEntrance;
        boolean rescueScatter = InterlevelScene.rescueScatter;
        try {
            assertTrue(restored.isPunishment());
            assertTrue(restored.pendingTravel());
            assertEquals("alien_2", restored.punishmentOriginIdentity());
            restored.configureTravel();
            assertEquals(12, InterlevelScene.returnDepth);
            assertEquals(73, InterlevelScene.returnPos);
            assertFalse(InterlevelScene.returnAtEntrance);
        } finally {
            InterlevelScene.returnDepth = returnDepth;
            InterlevelScene.returnPos = returnPos;
            InterlevelScene.returnAtEntrance = returnAtEntrance;
            InterlevelScene.rescueScatter = rescueScatter;
        }
    }

    @Test public void legacyTicketDoesNotInventDeckZero() {
        YRescueJourney ticket = new YRescueJourney();
        ticket.restoreFromBundle(new IntBundle());
        assertEquals(-1, ticket.sourceDepth);
        assertEquals(-1, ticket.rescueDepth);
    }

    @Test public void randomPlacementUsesConnectedFloorButAllowsNearbyEnemies() throws Exception {
        boolean[] before = Level.passable;
        try {
            TestLevel level = new TestLevel();
            Level.passable = new boolean[level.length()];
            for (int cell : new int[]{10, 11, 12, 19, 20, 21, 70}) Level.passable[cell] = true;
            // Position-only fixture: avoid Mob's localized-name initializer, which needs Android.
            Class<?> allocator = Class.forName("sun.misc.Unsafe");
            Field field = allocator.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            Mob enemy = (Mob) allocator.getMethod("allocateInstance", Class.class)
                    .invoke(field.get(null), TestMob.class);
            enemy.pos = 11;
            level.mobs.add(enemy);
            Heap chest = new Heap();
            chest.type = Heap.Type.CHEST;
            level.heaps.put(21, chest);
            assertFalse(level.isUnoccupied(11));
            assertFalse(level.isUnoccupied(21));
            boolean nearEnemy = false;
            for (int attempt = 0; attempt < 200; attempt++) {
                int cell = YRescuer.randomReachableCell(level, 10);
                assertTrue(cell == 12 || cell == 19 || cell == 20);
                if (cell == 12 || cell == 20) nearEnemy = true;
            }
            assertTrue(nearEnemy);
        } finally { Level.passable = before; }
    }

    private static class IntBundle extends Bundle {
        private final HashMap<String, Integer> values = new HashMap<>();
        private final HashMap<String, String> strings = new HashMap<>();
        private final HashMap<String, Boolean> flags = new HashMap<>();
        private final HashMap<String, int[]> arrays = new HashMap<>();
        @Override public void put(String key, String value) { strings.put(key, value); }
        @Override public String getString(String key) { return strings.get(key); }
        @Override public void put(String key, boolean value) { flags.put(key, value); }
        @Override public boolean getBoolean(String key) { return Boolean.TRUE.equals(flags.get(key)); }
        @Override public void put(String key, int value) { values.put(key, value); }
        @Override public int getInt(String key) { return values.containsKey(key) ? values.get(key) : 0; }
        private final HashMap<String, IntBundle> journeys = new HashMap<>();
        @Override public void put(String key, int[] value) { arrays.put(key, value.clone()); }
        @Override public int[] getIntArray(String key) { return arrays.containsKey(key) ? arrays.get(key).clone() : new int[0]; }
        @Override public void put(String key, Bundlable value) {
            IntBundle bundle = new IntBundle();
            value.storeInBundle(bundle);
            journeys.put(key, bundle);
        }
        @Override public Bundlable get(String key) {
            YRescueJourney journey = new YRescueJourney();
            journey.restoreFromBundle(journeys.get(key));
            return journey;
        }
        @Override public boolean contains(String key) {
            return values.containsKey(key) || strings.containsKey(key) || flags.containsKey(key)
                    || arrays.containsKey(key) || journeys.containsKey(key);
        }
        @Override public void put(String key, float value) { }
        @Override public float getFloat(String key) { return 0; }
    }

    private static class TestMob extends Mob { }

    private static class TestLevel extends Level {
        TestLevel() {
            width = height = 9;
            length = width * height;
            map = new int[length];
            mobs = new java.util.HashSet<>();
            heaps = new TestCells<>();
            entrance = 10;
        }
        @Override protected boolean build() { return true; }
        @Override protected void decorate() { }
        @Override protected void createMobs() { }
        @Override protected void createItems() { }
    }
}
