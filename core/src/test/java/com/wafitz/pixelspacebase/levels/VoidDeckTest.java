package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.plasmids.GravLiftPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.levels.painters.Painter;
import com.wafitz.pixelspacebase.levels.vents.TeleportationVent;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;

import static org.junit.Assert.*;

public class VoidDeckTest {
    @Test public void standaloneDoorsOpenToSpaceAndNeverJoinRooms() {
        for (int count = 1; count <= 2; count++) {
            RegularLevel deck = station(36, 24);
            deck.voidDoors = count;
            deck.addVoidDoors();
            int found = 0;
            for (int cell = 0; cell < deck.length(); cell++) {
                if (deck.map[cell] != Terrain.DOOR) continue;
                found++;
                assertTrue(Level.passable[cell]);
                assertNotNull(PathFinder.find(deck.entrance, cell, Level.passable));
                int openings = 0;
                for (int step : PathFinder.NEIGHBOURS4) {
                    if (!Level.pit[cell + step]) continue;
                    openings++;
                    assertTrue(deck.isVacuum(cell + step));
                    assertTrue(Level.pit[cell + 2 * step]);
                    assertFalse(Level.passable[cell + step]);
                    assertTrue(Level.avoid[cell + step]);
                }
                assertEquals(1, openings);
            }
            assertEquals(count, found);
        }
    }

    @Test public void compactDeckWithoutClearanceKeepsAnOrdinaryVoidDoor() {
        RegularLevel deck = station(24, 24);
        deck.voidDoors = 1;
        deck.addVoidDoors();
        assertTrue(deck.customTiles.isEmpty());
        assertTrue(deck.heaps.values().isEmpty());
        assertTrue(deck.mobs.isEmpty());
        int doors = 0;
        for (int tile : deck.map) if (tile == Terrain.DOOR) doors++;
        assertEquals(1, doors);
    }

    @Test public void compactDecksHaveOptionalAsteroidsWithReturnFlight() {
        int depth = SpacebaseRun.depth;
        Level previous = SpacebaseRun.level;
        boolean[] visible = SpacebaseRun.visible;
        try {
            SpacebaseRun.level = null;
            int[] depths = {4, 7, 13, 17, 23};
            Upgrade.initLabels();
            Plasmid.initColors();
            Random.seed(4793);
            int gear = 0;
            for (int i = 0; i < 40; i++) {
                SpacebaseRun.depth = depths[i % depths.length];
                RegularLevel deck = i % 2 == 0 ? station(30, 20) : station(20, 30);
                SpacebaseRun.visible = new boolean[deck.length()];
                deck.voidDoors = 1;
                deck.addVoidDoors();
                int step = i % 2 == 0 ? 1 : deck.width();
                int door = 0;
                while (door < deck.length() && deck.map[door] != Terrain.DOOR) door++;
                assertTrue(door < deck.length());
                int center = door + 4 * step;
                assertTrue(deck.mapped[door]);
                for (int n = 1; n <= 2; n++) {
                    assertTrue(Level.pit[door + n * step]);
                    assertTrue(deck.isVacuum(door + n * step));
                }
                assertTrue(deck.isUnoccupied(center - step));
                assertTrue(deck.heaps.get(center).peek() instanceof GravLiftPlasmid);
                if (deck.heaps.get(center + step) != null) gear++;
                assertTrue(deck.mobs.size() == 1 || deck.mobs.size() == 2);
                for (Mob guard : deck.mobs) {
                    assertSame(guard, deck.findMob(guard.pos));
                    assertTrue(deck.isVacuum(guard.pos));
                    assertNull(deck.heaps.get(guard.pos));
                }
                assertTrue(deck.customTiles.size() >= 5);
                deck.cleanWalls();
                for (CustomTileVisual tile : deck.customTiles) {
                    int cell = tile.tileX + deck.width() * tile.tileY;
                    assertTrue(Level.passable[cell] && deck.mapped[cell] && deck.isVacuum(cell));
                }
                assertNotNull(PathFinder.find(deck.entrance, deck.exit, Level.passable));
                assertNull(PathFinder.find(deck.entrance, center, Level.passable));
                boolean[] flying = Level.passable.clone();
                for (int cell = 0; cell < deck.length(); cell++) flying[cell] |= Level.avoid[cell];
                assertNotNull(PathFinder.find(deck.entrance, center, flying));
                assertNotNull(PathFinder.find(center, deck.entrance, flying));
            }
            assertTrue(gear > 0 && gear < 40);
        } finally {
            SpacebaseRun.depth = depth;
            SpacebaseRun.visible = visible;
            SpacebaseRun.level = previous;
            Random.seed();
        }
    }

    @Test public void skipsWingIfTheExitAlreadyRequiresFlight() {
        RegularLevel deck = station(36, 24);
        deck.mainEdge = 23;
        for (int step : PathFinder.NEIGHBOURS8) deck.map[deck.exit + step] = Terrain.CHASM;
        deck.buildFlagMaps();
        deck.cleanWalls();
        deck.addVoidDoors();
        assertEquals(1, deck.rooms.size());
        assertTrue(deck.heaps.values().isEmpty());
    }

    @Test public void detachedRoomsNeedFlightButBothTransportersStayWalkable() {
        int depth = SpacebaseRun.depth;
        boolean[] visible = SpacebaseRun.visible;
        Level previous = SpacebaseRun.level;
        try {
            int[] depths = {4, 7, 13, 17, 23};
            SpacebaseRun.level = null;
            Upgrade.initLabels();
            Plasmid.initColors();
            Random.seed(4793);
            for (int i = 0; i < 80; i++) {
                SpacebaseRun.depth = depths[i % depths.length];
                int span = 36 + i % 16;
                RegularLevel deck = i % 2 == 0 ? station(span, 24) : station(24, span);
                SpacebaseRun.visible = new boolean[deck.length()];
                deck.mainEdge = span * 2 / 3 - 1;
                deck.addVoidDoors();
                assertNotNull(PathFinder.find(deck.entrance, deck.exit, Level.passable));
                assertTrue(deck.rooms.size() >= 4);
                assertTrue(deck.mobs.size() >= 2);
                HashSet<Room> guarded = new HashSet<>();
                for (Mob mob : deck.mobs) {
                    assertEquals(Terrain.EMPTY, deck.map[mob.pos]);
                    assertNull(deck.heaps.get(mob.pos));
                    assertSame(mob, deck.findMob(mob.pos));
                    guarded.add(deck.room(mob.pos));
                }
                Heap cache = null;
                for (Heap heap : deck.heaps.values()) {
                    assertTrue(guarded.remove(deck.room(heap.pos)));
                    assertTrue(heap.items.stream().anyMatch(item -> item instanceof Parts));
                    if (heap.type == Heap.Type.CHEST) {
                        assertNull(cache);
                        cache = heap;
                    }
                }
                assertTrue(guarded.isEmpty());
                assertNotNull(cache);
                assertEquals(3, cache.items.size());
                assertTrue(cache.items.stream().anyMatch(item -> item instanceof GravLiftPlasmid));
                assertEquals(Room.Type.DETACHED, deck.room(cache.pos).type);
                assertNull(PathFinder.find(deck.entrance, cache.pos, Level.passable));
                assertTrue(deck.vents.values().get(0) instanceof TeleportationVent);
                assertTrue(deck.vents.values().get(0).visible);
                int vent = deck.vents.values().get(0).pos;
                Room entry = deck.room(vent);
                for (Room room : deck.rooms) {
                    if (room.type == Room.Type.DETACHED && room != entry && room.connected.size() == 1) {
                        assertTrue(deck.heaps.values().stream().anyMatch(heap -> deck.room(heap.pos) == room));
                    }
                }
                assertFalse(deck.mobs.stream().anyMatch(mob -> deck.room(mob.pos) == entry));
                boolean[] flying = Level.passable.clone();
                for (int cell = 0; cell < deck.length(); cell++) flying[cell] |= Level.avoid[cell];
                assertNotNull(PathFinder.find(deck.entrance, cache.pos, flying));
                assertNotNull(PathFinder.find(cache.pos, deck.entrance, flying));
                PathFinder.buildDistanceMap(cache.pos, Level.passable, deck.length());
                int outward = deck.width() > deck.height() ? 1 : deck.width();
                int docks = 0;
                for (int cell = 0; cell < deck.length(); cell++) {
                    if ((outward == 1 ? cell % deck.width() : cell / deck.width()) <= deck.mainEdge) continue;
                    if (deck.map[cell] == Terrain.DOOR && Level.pit[cell - outward]) {
                        docks++;
                        assertTrue(deck.isVacuum(cell - outward));
                        assertTrue(deck.isVacuum(cell - 2 * outward));
                        assertEquals(Terrain.DOOR, deck.map[cell - 3 * outward]);
                    }
                    if (Level.passable[cell]) {
                        assertTrue(PathFinder.distance[cell] < Integer.MAX_VALUE);
                        assertFalse(deck.isVacuum(cell));
                    }
                }
                assertEquals(1, docks);
                assertNotNull(PathFinder.find(cache.pos, vent, Level.passable));
            }
        } finally {
            SpacebaseRun.depth = depth;
            SpacebaseRun.visible = visible;
            SpacebaseRun.level = previous;
            Random.seed();
        }
    }

    private static RegularLevel station(int width, int height) {
        RegularLevel deck = new MaintenanceLevel();
        deck.width = width;
        deck.height = height;
        deck.length = width * height;
        deck.map = new int[deck.length];
        deck.mapped = new boolean[deck.length];
        deck.vacuum = new boolean[deck.length];
        deck.pressurized = new boolean[deck.length];
        deck.rooms = new ArrayList<>();
        deck.mobs = new HashSet<>();
        deck.customTiles = new HashSet<>();
        deck.heaps = new TestCells<>();
        deck.vents = new TestCells<>();
        Room room = new Room();
        room.set(3, 3, width > height ? width * 2 / 3 - 1 : width - 4,
                height > width ? height * 2 / 3 - 1 : height - 4);
        room.type = Room.Type.STANDARD;
        deck.rooms.add(room);
        Painter.fill(deck, room, Terrain.WALL);
        Painter.fill(deck, room, 1, Terrain.EMPTY);
        deck.entrance = 5 + 5 * width;
        deck.exit = 10 + 10 * width;
        deck.map[deck.entrance] = Terrain.ENTRANCE;
        deck.map[deck.exit] = Terrain.EXIT;
        PathFinder.setMapSize(width, height);
        deck.buildFlagMaps();
        deck.cleanWalls();
        return deck;
    }
}
