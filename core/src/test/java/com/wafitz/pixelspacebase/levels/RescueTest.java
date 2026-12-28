package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Survivor;
import com.wafitz.pixelspacebase.items.equippablemodules.PortableMaker;
import com.wafitz.pixelspacebase.levels.LastLevel.Rescue;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import java.util.Collection;
import java.util.Collections;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.sprites.MobSprite;
import com.watabou.utils.PathFinder;
import org.junit.After;
import org.junit.Test;
import com.wafitz.pixelspacebase.Badges.Badge;

import java.util.HashMap;
import java.util.HashSet;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Leonard;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Quartermaster;

import static org.junit.Assert.*;

public class RescueTest {
    // Android's JSON implementation is stubbed in local unit tests.
    private final Bundle save = new Bundle() {
        final HashMap<String, Object> values = new HashMap<>();
        public void put(String key, String value) { values.put(key, value); }
        public String getString(String key) { return (String) values.get(key); }
        public void put(String key, float value) { values.put(key, value); }
        public float getFloat(String key) { return (float) values.get(key); }
        public void put(String key, Collection<? extends Bundlable> value) { assertTrue(value.isEmpty()); }
        public Collection<Bundlable> getCollection(String key) { return Collections.emptyList(); }
        public boolean contains(String key) { return values.containsKey(key); }
        public void put(String key, boolean value) { values.put(key, value); }
        public void put(String key, int value) { values.put(key, value); }
        public void put(String key, int[] value) { values.put(key, value.clone()); }
        public boolean getBoolean(String key) { return Boolean.TRUE.equals(values.get(key)); }
        public int getInt(String key) { return (int) values.getOrDefault(key, 0); }
        public int[] getIntArray(String key) { return (int[]) values.get(key); }
    };

    @After public void reset() {
        Rescue.reset();
    }

    @Test public void pairedTunnelerWorksBeforeReservingAHatch() {
        PortableMaker maker = PortableMaker.fullyCharged();
        assertTrue(Rescue.pair(maker));
        for (int i = 0; i < 7; i++) {
            if (i % 3 == 0) maker = PortableMaker.fullyCharged();
            assertTrue(Rescue.transfer(i, maker) > 0);
            if (i % 3 == 2) assertFalse(maker.spendRescueCharge());
        }
        Rescue.storeInBundle(save);
        Rescue.restoreFromBundle(save);
        assertFalse(Rescue.active());
        assertTrue(Rescue.confirmLaunch(6, false));
        assertTrue(Rescue.launch().allRescued());
    }

    @Test public void onlyInterveningDecksCarryOffscreenRisk() {
        assertEquals(1, Rescue.survivalChance(25), 0.00001);
        assertEquals(0.9, Rescue.survivalChance(24), 0.00001);
        assertEquals(0.729, Rescue.survivalChance(22), 0.00001);
    }

    @Test public void woundedRunnerResumesAfterReload() {
        Quartermaster npc = new Quartermaster();
        npc.runToExit();
        npc.HP = 3;
        npc.storeInBundle(save);
        Quartermaster restored = new Quartermaster();
        restored.restoreFromBundle(save);
        assertTrue(restored.isRunning());
        assertTrue(restored.ally);
        assertFalse(restored.properties().contains(Char.Property.IMMOVABLE));
        assertEquals(3, restored.HP);
    }

    @Test public void questGiverCanBeHurtAndWalkToAnUnreservedPod() {
        class Runner extends Leonard {
            void tick() { act(); }
            @Override protected boolean moveSprite(int from, int to) { return true; }
        }
        Level previous = SpacebaseRun.level;
        Hero hero = SpacebaseRun.hero;
        int depth = SpacebaseRun.depth;
        boolean[] passable = Level.passable, visible = SpacebaseRun.visible;
        try {
            SpacebaseRun.hero = new Hero();
            SpacebaseRun.depth = 25;
            Level level = SpacebaseRun.level = new EngineeringLevel() {
                @Override public void mobPress(com.wafitz.pixelspacebase.actors.mobs.Mob mob) {}
            };
            level.width = level.height = 6;
            PathFinder.setMapSize(6, 6);
            level.map = new int[36];
            level.heaps = new TestCells<>();
            level.mobs = new HashSet<>();
            level.exit = 9;
            SpacebaseRun.visible = new boolean[36];
            Level.passable = new boolean[36];
            Level.passable[7] = Level.passable[8] = Level.passable[9] = true;
            Runner npc = new Runner();
            npc.sprite = new MobSprite() {
                @Override public void showStatus(int color, String text, Object... args) {}
                @Override public void killAndErase() {}
            };
            level.mobs.add(npc);
            npc.pos = 7;
            npc.runToExit();
            assertTrue(npc.ally);
            assertFalse(npc.properties().contains(Char.Property.IMMOVABLE));
            npc.damage(3, this);
            assertEquals(5, npc.HP);
            npc.tick();
            assertEquals(8, npc.pos);
            assertEquals(0, Rescue.saved());
            npc.tick();
            assertFalse(level.mobs.contains(npc));
            assertTrue(Rescue.leonardAboard());
            Rescue.storeInBundle(save);
            Rescue.restoreFromBundle(save);
            assertEquals(1, Rescue.saved());
        } finally {
            SpacebaseRun.level = previous;
            SpacebaseRun.depth = depth;
            SpacebaseRun.hero = hero;
            Level.passable = passable;
            SpacebaseRun.visible = visible;
            if (previous != null) PathFinder.setMapSize(previous.width(), previous.height());
        }
    }

    @Test public void depletedModulePoolStillDropsHighTierGear() {
        Generator.reset();
        float[] modules = Generator.Category.EQUIPPABLE_MODULE.probs;
        Generator.Category.EQUIPPABLE_MODULE.probs = new float[modules.length];
        try {
            for (int i = 0; i < 100; i++) {
                Item loot = Generator.survivorLoot();
                assertNotNull(loot);
                if (loot instanceof Armor) {
                    assertTrue(((Armor) loot).tier >= 3);
                } else {
                    boolean highTier = false;
                    for (int tier = 3; tier <= 5; tier++) {
                        highTier |= java.util.Arrays.asList(Generator.wepTiers[tier - 1].classes).contains(loot.getClass());
                    }
                    assertTrue(highTier);
                }
            }
        } finally {
            Generator.Category.EQUIPPABLE_MODULE.probs = modules;
            Generator.reset();
        }
    }

    @Test public void survivorLossOnlyAwardsLootOnceEvenAfterReload() {
        int depth = SpacebaseRun.depth;
        try {
            SpacebaseRun.depth = RegularLevel.survivorDepth(SpacebaseRun.seed, 0);
            Survivor survivor = new Survivor();
            assertTrue(Rescue.lost(survivor));
            assertFalse(Rescue.lost(survivor));
            Rescue.storeInBundle(save);
            Rescue.reset();
            Rescue.restoreFromBundle(save);
            assertEquals(-1, Rescue.passengers[0]);
            assertFalse(Rescue.lost(survivor));
        } finally {
            SpacebaseRun.depth = depth;
        }
    }

    @Test public void pairingNeedsATunnelerButNoChargeOrMission() {
        assertFalse(Rescue.pair(null));
        PortableMaker maker = new PortableMaker();
        maker.returnDepth = 7;
        assertTrue(Rescue.pair(maker));
        assertEquals(-1, maker.returnDepth);
        assertFalse(Rescue.pair(maker));
        Rescue.storeInBundle(save);
        Rescue.reset();
        assertFalse(Rescue.paired);
        Rescue.restoreFromBundle(save);
        assertTrue(Rescue.paired);
        assertEquals(0, Rescue.reservedPod);
    }

    @Test public void survivorAppearanceSurvivesReloadAndLaunch() {
        Rescue.passengers[2] = 2;
        Rescue.appearances[2] = 1;
        Rescue.storeInBundle(save);
        Rescue.reset();
        assertEquals(0, Rescue.appearances[2]);
        Rescue.restoreFromBundle(save);
        assertTrue(Rescue.confirmLaunch(1, false));
        Rescue.Launch launch = Rescue.launch();
        Rescue.reset();
        assertEquals(1, launch.appearance(2));
    }

    @Test public void rosterSurvivesReloadWithoutConflictingSeats() {
        Rescue.reservedPod = 3;
        int[] roster = {6, -1, 3, 6, 2};
        save.put("reservedPod", 3);
        save.put("podPassengers", roster);
        Rescue.reset();
        Rescue.restoreFromBundle(save);
        assertEquals(3, Rescue.reservedPod);
        assertArrayEquals(new int[]{6, -1, 0, 0, 2, 0, 0}, Rescue.passengers);
        assertArrayEquals(new int[5], Rescue.appearances);
        assertTrue(Rescue.occupied(6));
        assertFalse(Rescue.occupied(3));
    }

    @Test public void olderSaveClearsPreviousRun() {
        Rescue.paired = true;
        Rescue.reservedPod = 2;
        Rescue.passengers[0] = 1;
        Rescue.restoreFromBundle(save);
        assertFalse(Rescue.paired);
        assertEquals(0, Rescue.reservedPod);
        assertArrayEquals(new int[7], Rescue.passengers);
    }

    @Test public void sevenEvacueesShareFivePodsAcrossReloads() {
        PortableMaker maker = PortableMaker.fullyCharged();
        Rescue.reservedPod = 2;
        assertEquals(0, Rescue.transfer(0, maker));
        Rescue.pair(maker);
        assertEquals(1, Rescue.transfer(0, maker));
        Rescue.storeInBundle(save);
        Rescue.reset();
        Rescue.restoreFromBundle(save);
        assertEquals(0, Rescue.transfer(0, maker));
        assertEquals(3, Rescue.transfer(1, maker));
        assertEquals(4, Rescue.transfer(2, maker));
        assertEquals(0, Rescue.transfer(3, maker));
        maker = PortableMaker.fullyCharged();
        assertEquals(5, Rescue.transfer(3, maker));
        assertEquals(6, Rescue.transfer(4, maker));
        assertEquals(1, Rescue.transfer(Rescue.QUARTERMASTER, maker));
        assertEquals(3, Rescue.transfer(Rescue.LEONARD, PortableMaker.fullyCharged()));
        Rescue.storeInBundle(save);
        Rescue.reset();
        Rescue.restoreFromBundle(save);
        assertArrayEquals(new int[]{1,3,4,5,6,1,3}, Rescue.passengers);
        assertEquals(7, Rescue.saved());
        assertFalse(Rescue.occupied(2));
    }

    @Test public void lossesBeforeMissionSurviveReload() {
        Rescue.passengers[2] = -1;
        Rescue.storeInBundle(save);
        Rescue.reset();
        Rescue.restoreFromBundle(save);
        Rescue.reservedPod = 4;
        PortableMaker maker = PortableMaker.fullyCharged();
        Rescue.pair(maker);
        assertEquals(0, Rescue.transfer(2, maker));
        assertEquals(-1, Rescue.passengers[2]);
    }

    @Test public void interruptedDeckSaveCannotRestoreTransferredCrew() {
        RegularLevel level = new EngineeringLevel();
        level.mobs = new HashSet<>();
        Leonard leonard = new Leonard();
        Quartermaster quartermaster = new Quartermaster();
        level.mobs.add(leonard);
        level.mobs.add(quartermaster);
        Rescue.reservedPod = 3;
        Rescue.passengers[Rescue.LEONARD] = 1;
        Rescue.storeInBundle(save);
        Rescue.reset();
        Rescue.restoreFromBundle(save);
        Rescue.reconcile(level, -1);
        assertFalse(level.mobs.contains(leonard));
        assertTrue(level.mobs.contains(quartermaster));
    }

    @Test public void departureUsesConfirmedHatchEvenWhenAnotherWasReserved() {
        for (int hatch = 1; hatch <= 6; hatch++) {
            Rescue.reservedPod = 1;
            assertTrue(Rescue.confirmLaunch(hatch, false));
            assertEquals(hatch, Rescue.launch().hatch);
            Rescue.reset();
        }
    }

    @Test public void launchFreezesManifestAndSelectsOneEnding() {
        for (int saved = 0; saved <= 7; saved++) {
            for (boolean cat : new boolean[]{false, true}) {
                Rescue.reset();
                for (int i = 0; i < saved; i++) Rescue.passengers[i] = 2 + i % 5;
                if (saved < 7) Rescue.passengers[saved] = -1;
                if (saved > 0) assertFalse(Rescue.confirmLaunch(2, cat));
                assertNull(Rescue.launch());
                assertTrue(Rescue.confirmLaunch(1, cat));
                Rescue.Launch launch = Rescue.launch();
                assertFalse(Rescue.confirmLaunch(1, !cat));
                assertSame(launch, Rescue.launch());
                java.util.Arrays.fill(Rescue.passengers, 0);
                assertEquals(1, launch.hatch);
                assertEquals(saved, launch.rescued);
                assertEquals(Math.min(saved, 5), launch.companionPods);
                assertEquals(saved == 7, launch.allRescued());
                assertEquals(cat, launch.cat);
                Badge expected = cat ? Badge.NINE_LIVES : Badge.FIRST_FOOTPRINTS;
                if (saved == 7) expected = cat ? Badge.NO_ONE_LEFT_BEHIND : Badge.ALL_HANDS;
                assertEquals(expected, launch.badge);
            }
        }
    }
}
