package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Light;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.WorkshopCatalog;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterItemScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterTrapScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.BiologicalDetector;
import com.wafitz.pixelspacebase.levels.DarkMazeLevel;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.watabou.utils.PathFinder;
import com.watabou.utils.SparseArray;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SpacebaseRunVisibilityTest {

    @Test
    public void destinationLevelVisibilityIsResetToItsSizeBeforeRespawnSelection() {
        TestLevel destination = new TestLevel(50, 40);
        int onlyPassableCell = 1872;

        SpacebaseRun.visible = new boolean[1134];
        Arrays.fill(SpacebaseRun.visible, true);
        Level.passable = new boolean[destination.length()];
        Level.passable[onlyPassableCell] = true;

        SpacebaseRun.resetVisibilityForLevel(destination);

        assertEquals(destination.length(), SpacebaseRun.visible.length);
        assertFalse(SpacebaseRun.visible[onlyPassableCell]);
        assertEquals(onlyPassableCell, destination.randomRespawnCell());
    }

    @Test
    public void builtInTorchLightsDarkDecksAndRescueMaze() {
        SpacebaseRun.hero = new Hero();
        SpacebaseRun.hero.heroClass = HeroClass.DM3000;
        SpacebaseRun.level = new TestLevel(10, 10);
        SpacebaseRun.level.viewDistance = 2;
        assertEquals(Light.DISTANCE, SpacebaseRun.heroViewDistance());

        DarkMazeLevel maze = new TestMaze();
        SpacebaseRun.level = maze;
        SpacebaseRun.hero.pos = maze.entrance;
        boolean[] sight = new boolean[maze.length()];

        maze.updateFieldOfView(SpacebaseRun.hero, sight);
        assertTrue(sight[maze.entrance + Light.DISTANCE]);
        assertFalse(sight[maze.entrance + Light.DISTANCE + 1]);
        assertNull(SpacebaseRun.hero.buff(Light.class));

        SpacebaseRun.hero.heroClass = HeroClass.COMMANDER;
        maze.updateFieldOfView(SpacebaseRun.hero, sight);
        assertFalse(sight[maze.entrance + 1]);
        assertTrue(maze.navigationVisible(maze.entrance + Light.DISTANCE));
        int scanned = maze.entrance + Light.DISTANCE + 2;
        assertFalse(maze.navigationVisible(scanned));
        maze.mapped[scanned] = true;
        maze.updateFieldOfView(SpacebaseRun.hero, sight);
        assertTrue(maze.navigationVisible(scanned));
        assertFalse(sight[scanned]);
        assertEquals(scanned, maze.navigationTarget(maze.entrance, scanned));
    }

    @Test
    public void biologicalDetectorAppearsOnceOnTheFirstHunterSuitDeck() {
        int previousDepth = SpacebaseRun.depth;
        int previousSuitDeck = Statistics.firstHunterSuitDeck;
        boolean previouslyFound = Statistics.biologicalDetectorFound;
        Level previousLevel = SpacebaseRun.level;
        try {
            SpacebaseRun.level = null;
            Statistics.firstHunterSuitDeck = 0;
            Statistics.biologicalDetectorFound = false;
            TestLevel deck = new TestLevel(12, 12);
            deck.openRoom();
            SpacebaseRun.resetVisibilityForLevel(deck);
            SpacebaseRun.depth = WorkshopCatalog.HUNTER_SUIT_DECK;
            Heap workshop = new Heap();
            workshop.type = Heap.Type.WORKSHOP_UPGRADE;
            workshop.pos = deck.entrance;
            deck.heaps.put(workshop.pos, workshop);
            SpacebaseRun.recordHunterSuitPlacement(deck);
            SpacebaseRun.placeBiologicalDetector(deck);
            assertEquals(0, Statistics.firstHunterSuitDeck);
            assertEquals(1, deck.heaps.values().size());

            SpacebaseRun.depth++;
            deck.drop(new HunterSpaceSuit(), deck.exit).type = Heap.Type.LOCKED_CHEST;
            SpacebaseRun.recordHunterSuitPlacement(deck);
            assertEquals(SpacebaseRun.depth, Statistics.firstHunterSuitDeck);
            SpacebaseRun.placeBiologicalDetector(deck);
            SpacebaseRun.placeBiologicalDetector(deck);
            assertEquals(3, deck.heaps.values().size());
            assertTrue(deck.heaps.values().stream().anyMatch(heap ->
                    heap.type == Heap.Type.HEAP && heap.peek() instanceof BiologicalDetector));

            SpacebaseRun.depth++;
            TestLevel nextDeck = new TestLevel(12, 12);
            nextDeck.openRoom();
            SpacebaseRun.placeBiologicalDetector(nextDeck);
            assertTrue(nextDeck.heaps.values().isEmpty());
        } finally {
            SpacebaseRun.depth = previousDepth;
            SpacebaseRun.level = previousLevel;
            Statistics.firstHunterSuitDeck = previousSuitDeck;
            Statistics.biologicalDetectorFound = previouslyFound;
        }
    }

    @Test
    public void hunterSuitWorksWithoutScannersAndEachPluginEnablesItsOwnScan() {
        Hero previousHero = SpacebaseRun.hero;
        Level previousLevel = SpacebaseRun.level;
        try {
            Hero hero = SpacebaseRun.hero = new Hero() {
                @Override public void add(Buff buff) { buffs().add(buff); }
                @Override public void remove(Buff buff) { buffs().remove(buff); }
            };
            SpacebaseRun.level = new TestLevel(10, 10);
            SpacebaseRun.level.floorBreakerOn = false;
            HunterSpaceSuit suit = new HunterSpaceSuit();
            BiologicalDetector detector = new BiologicalDetector();

            hero.belongings.misc2 = detector;
            assertFalse(BiologicalDetector.active());
            hero.belongings.misc2 = null;

            assertTrue(suit.doEquip(hero));
            DarkMazeLevel maze = new DarkMazeLevel();
            assertFalse(maze.hunterMappingActive());
            assertFalse(BiologicalDetector.active());

            assertTrue(detector.doEquip(hero));
            assertTrue(BiologicalDetector.active());
            assertTrue(maze.hunterMappingActive());
            detector.malfunctioning = true;
            assertFalse(BiologicalDetector.active());
            detector.malfunctioning = false;
            assertTrue(detector.doUnequip(hero, true));
            assertFalse(BiologicalDetector.active());

            hero.belongings.misc1 = new HunterItemScanner();
            assertTrue(HunterItemScanner.active());
            assertFalse(HunterTrapScanner.active());
            assertFalse(BiologicalDetector.active());
            hero.belongings.misc2 = new HunterTrapScanner();
            assertTrue(HunterTrapScanner.active());
            SpacebaseRun.level.floorBreakerOn = true;
            assertFalse(HunterItemScanner.active());
            assertFalse(HunterTrapScanner.active());
        } finally {
            SpacebaseRun.hero = previousHero;
            SpacebaseRun.level = previousLevel;
        }
    }

    @Test
    public void hullListenerPlacementStopsAtTwoAndDoesNotRepeatADeck() {
        Hero previousHero = SpacebaseRun.hero;
        int previousDepth = SpacebaseRun.depth;
        long previousSeed = SpacebaseRun.seed;
        try {
            SpacebaseRun.hero = new Hero();
            SpacebaseRun.seed = 31112L;
            int appearances = 0;
            for (SpacebaseRun.depth = 1; SpacebaseRun.depth <= 26; SpacebaseRun.depth++) {
                TestLevel deck = new TestLevel(12, 12);
                deck.openRoom();
                appearances = SpacebaseRun.placeHullListener(deck, appearances);
                int mobs = deck.mobs.size();
                assertEquals(appearances, SpacebaseRun.placeHullListener(deck, appearances));
                assertEquals(mobs, deck.mobs.size());
            }
            assertEquals((1 << 2) | (1 << 4), appearances);
        } finally {
            SpacebaseRun.hero = previousHero;
            SpacebaseRun.depth = previousDepth;
            SpacebaseRun.seed = previousSeed;
        }
    }

    private static class TestMaze extends DarkMazeLevel {
        TestMaze() {
            setupSize();
            entrance = width + 1;
            visited = new boolean[length];
            mapped = new boolean[length];
            Level.losBlocking = new boolean[length];
            viewDistance = 0;
        }
    }

    private static class TestLevel extends Level {

        private TestLevel(int levelWidth, int levelHeight) {
            width = levelWidth;
            height = levelHeight;
            length = levelWidth * levelHeight;
            map = new int[length];
            mobs = new HashSet<>();
            vacuum = new boolean[length];
            pressurized = new boolean[length];
        }

        void openRoom() {
            entrance = width + 1;
            exit = length - width - 2;
            passable = new boolean[length];
            heaps = new SparseArray<Heap>() {
                private final LinkedHashMap<Integer, Heap> cells = new LinkedHashMap<>();

                @Override public Heap get(int cell) { return cells.get(cell); }
                @Override public void put(int cell, Heap heap) { cells.put(cell, heap); }
                @Override public List<Heap> values() { return new ArrayList<>(cells.values()); }
            };
            PathFinder.setMapSize(width, height);
            for (int cell = 0; cell < length; cell++) {
                if (insideMap(cell)) {
                    map[cell] = Terrain.EMPTY;
                    passable[cell] = true;
                }
            }
        }

        @Override
        protected boolean build() {
            return true;
        }

        @Override
        protected void decorate() {
        }

        @Override
        protected void createMobs() {
        }

        @Override
        protected void createItems() {
        }
    }
}
