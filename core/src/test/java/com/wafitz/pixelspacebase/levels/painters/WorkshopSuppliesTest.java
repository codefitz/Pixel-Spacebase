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
import com.watabou.utils.SparseArray;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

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
                workshop.connected.put(new Room(), new Room.Door(4, 1));
                Workshop.paint(level, workshop);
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

    private static class TestLevel extends MaintenanceLevel {
        int torches;

        TestLevel() {
            width = height = 10;
            length = width * height;
            map = new int[length];
            blobs = new HashMap<>();
            heaps = new SparseArray<Heap>() {
                @Override public Heap get(int key) { return null; }
                @Override public void put(int key, Heap heap) { }
            };
        }

        @Override public Heap drop(Item item, int cell) {
            if (item instanceof Torch) torches++;
            return null;
        }
    }
}
