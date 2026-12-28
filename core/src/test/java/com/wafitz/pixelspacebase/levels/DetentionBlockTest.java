package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.QuickSlot;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.npcs.NPC;
import com.wafitz.pixelspacebase.items.Torch;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.modules.PowerModule;
import com.wafitz.pixelspacebase.items.armor.PrisonJumpsuit;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.armor.Uniform;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.missiles.Dart;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import static com.wafitz.pixelspacebase.levels.DetentionBlock.*;
import static org.junit.Assert.*;

public class DetentionBlockTest {
    @Test public void oneKeyOpensEachRoomIndependentlyAndBreachOpensAll() {
        int[] map = layout();
        boolean[] seen = reachable(map);
        assertFalse(seen[PAD]);
        assertFalse(seen[BOSS]);
        assertFalse(seen[PACK]);
        assertFalse(seen[GEAR]);
        assertEquals(Terrain.EXIT, map[PAD]);
        for (int door : DOORS) assertEquals(Terrain.LOCKED_DOOR, map[door]);
        map[CELL_DOOR] = Terrain.OPEN_DOOR;
        seen = reachable(map);
        assertTrue(seen[PAD]);
        assertFalse(seen[BOSS]);
        assertFalse(seen[PACK]);
        assertFalse(seen[GEAR]);
        for (int door : DOORS) {
            if (door == CELL_DOOR) continue;
            map[door] = Terrain.DOOR;
            seen = reachable(map);
            assertEquals(door == BOSS_DOOR, seen[BOSS]);
            assertEquals(door == GEAR + 3, seen[GEAR]);
            assertEquals(door == PACK - 3, seen[PACK]);
            map[door] = Terrain.LOCKED_DOOR;
        }
        for (int door : DOORS) map[door] = Terrain.EMBERS;
        seen = reachable(map);
        for (NPC occupant : occupants()) assertTrue(seen[occupant.pos]);
        for (int i = 0; i < map.length; i++) {
            if ((Terrain.flags[map[i]] & Terrain.PASSABLE) != 0) assertTrue("cell " + i, seen[i]);
        }
    }

    private boolean[] reachable(int[] map) {
        boolean[] seen = new boolean[map.length];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(CELL);
        while (!queue.isEmpty()) {
            int cell = queue.remove();
            if (seen[cell]) continue;
            seen[cell] = true;
            for (int offset : new int[]{-33,-32,-31,-1,1,31,32,33}) {
                int next = cell + offset;
                if ((Terrain.flags[map[next]] & Terrain.PASSABLE) != 0) queue.add(next);
            }
        }
        return seen;
    }

    @Test public void recoverBothOrdersAcrossSaveWithoutLosingOrDuplicatingItems() {
        Hero previous = SpacebaseRun.hero;
        QuickSlot oldSlots = SpacebaseRun.quickslot;
        try {
            for (boolean gearFirst : new boolean[]{true, false}) {
                Hero hero = SpacebaseRun.hero = new Hero();
                SpacebaseRun.quickslot = new QuickSlot();
                Dagger dagger = new Dagger();
                SpaceSuit armor = new SpaceSuit();
                Torch torch = new Torch();
                torch.malfunctioning = true;
                hero.belongings.weapon = dagger;
                hero.belongings.armor = armor;
                hero.belongings.misc2 = torch;
                Container bag = new Container();
                Dart darts = new Dart();
                darts.quantity(12);
                bag.items.add(darts);
                hero.belongings.backpack.items.add(bag);
                SpacebaseRun.quickslot.setSlot(0, darts);
                SpacebaseRun.quickslot.setSlot(1, dagger);
                PrisonLockers lockers = new PrisonLockers();
                lockers.confiscate(hero);
                assertTrue(hero.belongings.armor instanceof PrisonJumpsuit);
                assertEquals(1, hero.tier());
                assertEquals(7, HeroSprite.armorRow(hero));
                assertEquals(ItemSpriteSheet.ARMOR_PRISON_JUMPSUIT, hero.belongings.armor.image());
                assertNull(hero.belongings.armor.glowing());
                assertEquals(new Uniform().DRMax(), hero.belongings.armor.DRMax());
                assertNull(hero.belongings.weapon);
                assertNull(hero.belongings.misc2);
                assertTrue(hero.belongings.backpack.items.isEmpty());
                assertNull(SpacebaseRun.quickslot.getItem(0));
                assertNull(SpacebaseRun.quickslot.getItem(1));
                lockers.recover(hero, gearFirst);
                assertEquals(!gearFirst, lockers.hasGear());
                assertEquals(gearFirst, lockers.hasPack());
                Bundle save = new LockerBundle();
                lockers.storeInBundle(save);
                lockers = new PrisonLockers();
                lockers.restoreFromBundle(save);
                lockers.recover(hero, !gearFirst);
                assertFalse(lockers.hasGear());
                assertFalse(lockers.hasPack());
                assertSame(armor, hero.belongings.armor);
                assertSame(dagger, hero.belongings.weapon);
                assertSame(torch, hero.belongings.misc2);
                assertTrue(torch.malfunctioning);
                assertEquals(1, hero.belongings.backpack.items.size());
                assertTrue(hero.belongings.backpack.contains(darts));
                assertEquals(12, darts.quantity());
                assertSame(darts, SpacebaseRun.quickslot.getItem(0));
                assertSame(dagger, SpacebaseRun.quickslot.getItem(1));
            }
        } finally {
            SpacebaseRun.hero = previous;
            SpacebaseRun.quickslot = oldSlots;
        }
    }

    @Test public void floorItemsStayPutAfterPartialPickupAndStackOnlyAfterThirtyTiles() {
        Hero previous = SpacebaseRun.hero;
        QuickSlot oldSlots = SpacebaseRun.quickslot;
        try {
            Hero hero = SpacebaseRun.hero = new Hero();
            SpacebaseRun.quickslot = new QuickSlot();
            hero.belongings.weapon = new Dagger();
            hero.belongings.armor = new SpaceSuit();
            for (int i = 0; i < 31; i++) hero.belongings.backpack.items.add(new Dagger());
            PrisonLockers lockers = new PrisonLockers();
            lockers.confiscate(hero);
            assertEquals(Terrain.EMPTY, layout()[GEAR]);
            assertEquals(Terrain.EMPTY, layout()[PACK]);
            assertTrue(lockers.recoverAt(hero, GEAR - 34));
            assertNotNull(hero.belongings.weapon);
            assertTrue(hero.belongings.armor instanceof PrisonJumpsuit);
            assertTrue(lockers.recoverAt(hero, PACK));
            assertEquals(2, hero.belongings.backpack.items.size());
            Bundle save = new LockerBundle();
            lockers.storeInBundle(save);
            lockers = new PrisonLockers();
            lockers.restoreFromBundle(save);
            assertFalse(lockers.recoverAt(hero, PACK));
            assertTrue(lockers.recoverAt(hero, GEAR + 33));
            assertTrue(hero.belongings.armor instanceof SpaceSuit);
            java.util.HashSet<Integer> positions = new java.util.HashSet<>();
            for (int cell : save.getIntArray("positions")) {
                assertTrue(cell % 32 >= 22 && cell % 32 <= 27);
                assertTrue(cell / 32 >= 16 && cell / 32 <= 20);
                assertTrue(positions.add(cell));
            }
            assertEquals(29, positions.size());
        } finally {
            SpacebaseRun.hero = previous;
            SpacebaseRun.quickslot = oldSlots;
        }
    }

    @Test public void arrestSuspendsPowerBonusWithoutChargingTurns() {
        Hero previous = SpacebaseRun.hero;
        QuickSlot oldSlots = SpacebaseRun.quickslot;
        try {
            Module.initGems();
            // Skip the Android-backed actor scheduler in this local equipment test.
            Hero hero = SpacebaseRun.hero = new Hero() {
                @Override public void add(Buff buff) { }
                @Override public void remove(Buff buff) { }
            };
            SpacebaseRun.quickslot = new QuickSlot();
            PowerModule power = new PowerModule();
            power.level(2);
            hero.belongings.misc1 = power;
            power.activate(hero);
            hero.HT += 10;
            int boosted = hero.HT;
            float before = hero.cooldown();
            PrisonLockers lockers = new PrisonLockers();
            lockers.confiscate(hero);
            assertEquals(before, hero.cooldown(), 0f);
            assertEquals(boosted - 10, hero.HT);
            assertNull(hero.belongings.misc1);
            lockers.recover(hero, true);
            assertSame(power, hero.belongings.misc1);
            assertEquals(boosted, hero.HT);
            assertEquals(before, hero.cooldown(), 0f);
        } finally {
            SpacebaseRun.hero = previous;
            SpacebaseRun.quickslot = oldSlots;
        }
    }

    // Android JSON isn't available in local unit tests.
    private static class LockerBundle extends Bundle {
        private final HashMap<String, Bundlable> values = new HashMap<>();
        private ArrayList<Bundlable> pack;
        private final HashMap<String, int[]> arrays = new HashMap<>();
        @Override public boolean contains(String key) { return arrays.containsKey(key); }
        @Override public void put(String key, Bundlable value) { values.put(key, value); }
        @Override public Bundlable get(String key) { return values.get(key); }
        @Override public void put(String key, Collection<? extends Bundlable> items) {
            pack = new ArrayList<>(items);
        }
        @Override public Collection<Bundlable> getCollection(String key) { return pack; }
        @Override public void put(String key, int[] value) { arrays.put(key, value.clone()); }
        @Override public int[] getIntArray(String key) { return arrays.get(key); }
    }
}
