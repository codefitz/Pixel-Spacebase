package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.armor.Uniform;
import com.wafitz.pixelspacebase.levels.features.Chasm;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.levels.painters.EvaLockerPainter;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.wafitz.pixelspacebase.ui.EvaLockerTile;
import com.watabou.utils.Random;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.Assert.*;

public class EvaLockerTest {
    @Test public void lockerAndPlatformUseSeparateDeadEnds() {
        Room main = (Room) new Room().set(6, 1, 11, 6);
        main.type = Room.Type.STANDARD;
        Room left = (Room) new Room().set(1, 1, 6, 6);
        Room right = (Room) new Room().set(11, 1, 16, 6);
        main.addNeigbour(left);
        main.addNeigbour(right);
        assertTrue(RegularLevel.assignExteriorPlatform(Arrays.asList(main, left, right)));
        assertFalse(RegularLevel.assignSideRoom(Arrays.asList(main, left), Room.Type.EVA_LOCKER));
        assertTrue(RegularLevel.assignSideRoom(Arrays.asList(main, left, right), Room.Type.EVA_LOCKER));
        assertEquals(Room.Type.EXTERIOR_PLATFORM, left.type);
        assertEquals(Room.Type.EVA_LOCKER, right.type);
        assertEquals(1, right.connected.size());
        assertTrue(right.connected.containsKey(main));
    }

    @Test public void oneWorkingSuitCanAppearInAnyOfFourBays() {
        HashSet<Integer> positions = new HashSet<>();
        Random.seed(42);
        try {
            for (int i = 0; i < 64; i++) {
                TestLevel level = new TestLevel();
                Room room = (Room) new Room().set(1, 1, 6, 6);
                Room.Door door = new Room.Door(3, i % 2 == 0 ? 1 : 6);
                room.connected.put(new Room(), door);
                room.type = Room.Type.EVA_LOCKER;
                level.rooms = new ArrayList<>(Arrays.asList(room));
                assertTrue(level.placeEvaHatch());
                EvaLockerPainter.paint(level, room);
                assertEquals(Room.Door.Type.UNLOCKED, door.type);
                assertEquals(5, level.customTiles.size());
                assertEquals(1, level.loot.items.size());
                assertTrue(level.loot.peek() instanceof SpaceSuit);
                assertTrue(level.loot.peek().isIdentified());
                assertFalse(level.loot.peek().malfunctioning);
                assertEquals(0, level.loot.peek().level());
                int row = door.y == 1 ? 5 : 2;
                assertEquals(row, level.loot.pos / level.width());
                positions.add(level.loot.pos % level.width());
                int mounts = 0;
                for (CustomTileVisual tile : level.customTiles) {
                    assertTrue(tile instanceof EvaLockerTile);
                    if (tile.tileY == row) {
                        assertEquals(Terrain.EMPTY_SP, level.map[tile.tileX + row * level.width()]);
                        mounts++;
                    }
                }
                assertEquals(4, mounts);
            }
            assertEquals(new HashSet<>(Arrays.asList(2, 3, 4, 5)), positions);
        } finally {
            Random.seed();
        }
    }

    @Test public void breachSweepsOnlyTheLockerOnce() {
        Level previousLevel = SpacebaseRun.level;
        boolean[] previousVisible = SpacebaseRun.visible;
        SpacebaseRun.visible = new boolean[64];
        Hero previousHero = SpacebaseRun.hero;
        try {
            for (Armor armor : new Armor[]{null, new Uniform(), new SpaceSuit()}) {
                TestLevel level = new TestLevel();
                SpacebaseRun.level = level;
                Room room = (Room) new Room().set(1, 1, 6, 6);
                room.type = Room.Type.EVA_LOCKER;
                level.rooms = new ArrayList<>(Arrays.asList(room));
                EvaLockerTile.add(level, 1, 3, EvaLockerTile.HATCH);
                int door = 6 + 4 * 8;
                Level.set(door, Terrain.DOOR);
                Hero hero = SpacebaseRun.hero = new Hero() {
                    @Override public void permanentDeath(Class<?> cause, String message) {
                        assertEquals(Chasm.OpenSpace.class, cause);
                        HP = 0;
                    }
                };
                hero.HP = 10;
                hero.pos = 5 + 5 * 8;
                hero.belongings.armor = armor;
                Mob inside = new Mob() { @Override public int exp() { return 0; } };
                inside.hostile = false;
                inside.pos = 4 + 4 * 8;
                Mob doorway = new Mob() { };
                doorway.pos = 6 + 4 * 8;
                level.mobs = new HashSet<>(Arrays.asList(inside, doorway));

                EvaLockerTile.breach(2 + 2 * 8, false);
                assertEquals(2, level.mobs.size());
                if (armor == null) EvaLockerTile.breach(2 + 2 * 8, true);
                else EvaLockerTile.breach(2 + 3 * 8, false);
                assertEquals(armor instanceof SpaceSuit, hero.isAlive());
                assertFalse(level.mobs.contains(inside));
                assertTrue(level.mobs.contains(doorway));
                doorway.pos--;
                EvaLockerTile.breach(2 + 3 * 8, true);
                assertTrue(level.mobs.contains(doorway));
                int hatch = 1 + 3 * 8;
                assertEquals(Terrain.CHASM, level.map[hatch]);
                assertTrue(level.isVacuum(hatch));
                level.destroy(door);
                assertEquals(Terrain.DOOR, level.map[door]);
                if (hero.isAlive()) {
                    hero.flying = true;
                    hero.pos = door;
                    Level.set(door, Terrain.OPEN_DOOR);
                    hero.move(door - 1);
                    assertEquals(Terrain.DOOR, level.map[door]);
                    hero.move(door);
                    assertEquals(Terrain.OPEN_DOOR, level.map[door]);
                    hero.move(door + 1);
                    assertEquals(Terrain.SEALED_DOOR, level.map[door]);
                    assertFalse(Level.passable[door]);
                    assertEquals(Terrain.CHASM, level.map[hatch]);
                }
            }
        } finally {
            SpacebaseRun.level = previousLevel;
            SpacebaseRun.visible = previousVisible;
            SpacebaseRun.hero = previousHero;
        }
    }

    private static class TestLevel extends MaintenanceLevel {
        final Heap loot = new Heap();

        TestLevel() {
            width = height = 8;
            length = 64;
            map = new int[length];
            vacuum = new boolean[length];
            heaps = new TestCells<>();
            buildFlagMaps();
            customTiles = new HashSet<>();
        }

        @Override public Heap drop(Item item, int cell) {
            loot.pos = cell;
            loot.drop(item);
            return loot;
        }
    }
}
