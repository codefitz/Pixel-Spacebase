package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.buffs.Light;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.levels.DarkMazeLevel;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.watabou.utils.PathFinder;
import com.watabou.utils.SparseArray;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;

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
            vacuum = new boolean[length];
            pressurized = new boolean[length];
        }

        void openRoom() {
            entrance = width + 1;
            exit = length - width - 2;
            passable = new boolean[length];
            mobs = new HashSet<>();
            heaps = new SparseArray<Heap>() {
                @Override public Heap get(int cell) { return null; }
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
