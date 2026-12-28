package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.Challenges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.mobs.npcs.YTrader;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.plasmids.TitanPlasmid;
import com.wafitz.pixelspacebase.items.weapon.melee.PhaseCutter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.SparseArray;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class YWorkshopTest {
    @Test public void displaysIgnoreInteractionsAndDamage() {
        YTrader.Display display = new YTrader.Display();
        assertNotNull(display.spriteClass);
        assertFalse(display.hostile);
        assertFalse(display.interact());
        display.damage(999, this);
        assertTrue(display.isAlive());
    }

    @Test public void workshopGivesThreePickupsAndThreeFiniteOffers() {
        int previous = SpacebaseRun.challenges;
        try {
            // Challenge runs have no previous crew file to draw from.
            SpacebaseRun.challenges = Challenges.NO_FOOD;
            Plasmid.initColors();
            LastWorkshopLevel deck = new LastWorkshopLevel();
            deck.width = deck.height = 12;
            deck.length = 144;
            deck.map = new int[deck.length()];
            PathFinder.setMapSize(12, 12);
            YTrader y = new YTrader();
            y.pos = 40;
            deck.mobs = new HashSet<>();
            deck.mobs.add(y);
            for (int cell = 40; cell <= 45; cell++) deck.map[cell] = Terrain.EMPTY_SP;
            Map<Integer, Heap> placed = new HashMap<>();
            deck.heaps = new SparseArray<Heap>() {
                @Override public void put(int key, Heap value) { placed.put(key, value); }
                @Override public Heap get(int key) { return placed.get(key); }
            };
            Heap occupied = new Heap();
            placed.put(41, occupied);
            deck.stockWorkshop();
            assertSame(occupied, placed.get(41));
            assertEquals(SpaceSuit.class, placed.get(42).peek().getClass());
            assertEquals(2, placed.get(42).peek().level());
            assertEquals(TitanPlasmid.class, placed.get(43).peek().getClass());
            assertEquals(PhaseCutter.class, placed.get(44).peek().getClass());
            assertEquals(2, placed.get(44).peek().level());

            StockBundle saved = new StockBundle();
            y.storeInBundle(saved);
            assertEquals(3, saved.stock.size());
            for (Bundlable entry : saved.stock) {
                Item item = (Item) entry;
                assertTrue(item.levelKnown && item.level() > 0 && item.cost() > 0);
            }
            saved.stock.clear();
            YTrader restored = new YTrader();
            restored.restoreFromBundle(saved);
            assertFalse(restored.stockWorkshop());
        } finally {
            SpacebaseRun.challenges = previous;
        }
    }

    private static class StockBundle extends Bundle {
        final List<Bundlable> stock = new ArrayList<>();
        @Override public void put(String key, Collection<? extends Bundlable> items) {
            if (key.equals("yStock")) stock.addAll(items);
        }
        @Override public boolean contains(String key) { return key.equals("yStock"); }
        @Override public Collection<Bundlable> getCollection(String key) {
            return contains(key) ? stock : Collections.emptyList();
        }
        @Override public void put(String key, float value) {}
        @Override public void put(String key, int value) {}
        @Override public void put(String key, boolean value) {}
        @Override public void put(String key, String value) {}
        @Override public float getFloat(String key) { return 0; }
        @Override public int getInt(String key) { return 0; }
        @Override public boolean getBoolean(String key) { return false; }
        @Override public String getString(String key) { return ""; }
    }
}
