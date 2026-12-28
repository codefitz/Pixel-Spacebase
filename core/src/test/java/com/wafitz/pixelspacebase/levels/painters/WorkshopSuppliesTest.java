package com.wafitz.pixelspacebase.levels.painters;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.blobs.RepairBay;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.Torch;
import com.wafitz.pixelspacebase.levels.MaintenanceLevel;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.SparseArray;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import static org.junit.Assert.*;

public class WorkshopSuppliesTest {
    @Test
    public void onlyTheFirstAndDeepContainmentEntryWorkshopsGiveATorch() {
        int previousDepth = SpacebaseRun.depth;
        Hero previousHero = SpacebaseRun.hero;
        boolean[] previousVisible = SpacebaseRun.visible;
        try {
            SpacebaseRun.hero = new Hero();
            SpacebaseRun.visible = new boolean[100];
            Workshop.resetStorage();
            for (int deck = 1; deck <= 24; deck++) {
                SpacebaseRun.depth = deck;
                if (SpacebaseRun.bossLevel(deck)) continue;
                TestLevel level = new TestLevel();
                Room workshop = new Room();
                workshop.set(1, 1, 8, 8);
                workshop.connected.put(new Room(), new Room.Door(1, 3));
                Workshop.paint(level, workshop);
                HashSet<Integer> images = new HashSet<>();
                for (Heap fixture : level.heaps.values()) {
                    if (!fixture.isStation() && fixture.type != Heap.Type.MAKER_BENCH
                            && fixture.type != Heap.Type.WORKSHOP_UPGRADE) continue;
                    assertTrue(images.add(fixture.image()));
                    assertEquals(Terrain.EMPTY_SP, level.map[fixture.pos]);
                    assertNotEquals("!!!NO TEXT FOUND!!!", fixture.toString());
                    assertNotEquals("!!!NO TEXT FOUND!!!", fixture.info());
                }
                assertTrue(images.size() >= 3 && images.size() <= 6);
                int size = level.heaps.values().size();
                Workshop.restoreStations(level, workshop);
                assertEquals(size, level.heaps.values().size());
                assertNull(level.heaps.get(32));
                assertEquals("Deck " + deck, deck == 1 || deck == 22 ? 1 : 0, level.torches);
                assertEquals(deck % 5 == 3 ? 1 : 0,
                        Arrays.stream(level.map).filter(tile -> tile == Terrain.REPAIR_BAY).count());
                assertEquals(deck % 5 == 3, level.blobs.containsKey(RepairBay.class));
            }
        } finally {
            SpacebaseRun.depth = previousDepth;
            SpacebaseRun.hero = previousHero;
            SpacebaseRun.visible = previousVisible;
        }
    }

    @Test
    public void installationUnlocksNewAndPreviouslyVisitedWorkshops() {
        int previousDepth = SpacebaseRun.depth;
        Hero previousHero = SpacebaseRun.hero;
        boolean[] previousVisible = SpacebaseRun.visible;
        try {
            SpacebaseRun.depth = 2;
            SpacebaseRun.hero = new Hero();
            SpacebaseRun.visible = new boolean[100];
            PathFinder.setMapSize(10, 10);
            Workshop.resetStorage();
            assertTrue(Workshop.guardianDeck() >= 1 && Workshop.guardianDeck() <= 4);
            Room room = new Room();
            room.set(1, 1, 8, 8);
            room.connected.put(new Room(), new Room.Door(4, 1));
            TestLevel current = new TestLevel();
            TestLevel previous = new TestLevel();
            Workshop.paint(current, room);
            previous.map = current.map.clone();
            // Simulate a save from before stations existed.
            Heap supply = new Heap();
            previous.heaps.put(32, supply);
            Workshop.restoreStations(previous, room);
            Workshop.restoreStations(previous, room);
            assertSame(supply, previous.heaps.get(32));
            assertTrue(previous.heaps.values().size() >= 4 && previous.heaps.values().size() <= 7);
            assertNull(current.heaps.get(72));
            assertFalse(Workshop.installStorage(current, 0));
            assertTrue(Workshop.installStorage(current, 44));
            assertEquals(Heap.Type.WORKSHOP_STORAGE, current.heaps.get(72).type);
            assertFalse(Workshop.installStorage(current, 44));
            assertEquals(-1, Workshop.guardianDeck());

            Heap loose = new Heap();
            previous.heaps.put(72, loose);
            Workshop.deliverStorageTo(previous);
            assertSame(loose, previous.heaps.get(72));
            assertEquals(1, previous.heaps.values().stream()
                    .filter(heap -> heap.type == Heap.Type.WORKSHOP_STORAGE).count());
            TestLevel next = new TestLevel();
            Workshop.paint(next, room);
            assertEquals(Heap.Type.WORKSHOP_STORAGE, next.heaps.get(72).type);
        } finally {
            Workshop.resetStorage();
            SpacebaseRun.depth = previousDepth;
            SpacebaseRun.hero = previousHero;
            SpacebaseRun.visible = previousVisible;
        }
    }

    @Test
    public void newSavesPreserveTheLockAndLegacySavesKeepStorage() {
        Bundle save = new Bundle() {
            final HashMap<String, Boolean> flags = new HashMap<>();
            @Override public void put(String key, Collection<? extends Bundlable> items) { }
            @Override public void put(String key, boolean value) { flags.put(key, value); }
            @Override public boolean contains(String key) { return flags.containsKey(key); }
            @Override public boolean getBoolean(String key) { return flags.get(key); }
        };
        try {
            Workshop.restoreFromBundle(save);
            assertEquals(-1, Workshop.guardianDeck());
            Workshop.resetStorage();
            int deck = Workshop.guardianDeck();
            Workshop.storeInBundle(save);
            Workshop.restoreFromBundle(save);
            assertEquals(deck, Workshop.guardianDeck());
        } finally {
            Workshop.resetStorage();
        }
    }

    private static class TestLevel extends MaintenanceLevel {
        int torches;

        TestLevel() {
            width = height = 10;
            length = width * height;
            map = new int[length];
            blobs = new HashMap<>();
            mobs = new HashSet<>();
            heaps = new SparseArray<Heap>() {
                final HashMap<Integer, Heap> data = new HashMap<>();
                @Override public Heap get(int key) { return data.get(key); }
                @Override public void put(int key, Heap heap) { data.put(key, heap); }
                @Override public List<Heap> values() { return new ArrayList<>(data.values()); }
                @Override public int[] keyArray() { return data.keySet().stream().mapToInt(i -> i).toArray(); }
            };
        }

        @Override public Heap drop(Item item, int cell) {
            if (item instanceof Torch) torches++;
            return null;
        }
    }
}
