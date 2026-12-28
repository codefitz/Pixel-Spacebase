package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.levels.LastLevel.Rescue;
import com.wafitz.pixelspacebase.levels.Level;
import com.watabou.utils.Bundle;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PortableMakerTest {
    @Test public void starterTunnelerIsFullyChargedWithNoSavedMarker() {
        PortableMaker maker = PortableMaker.fullyCharged();
        assertTrue(maker.charge > 0);
        assertEquals(maker.chargeCap, maker.charge);
        assertEquals(-1, maker.returnDepth);
        assertEquals(0, new PortableMaker().charge);
    }

    @Test public void unsetClearsMarkerWithoutChargeOrEquipmentAndKeepsTunnelAvailable() throws Exception {
        TestMaker maker = allocate(TestMaker.class);
        TestHero hero = allocate(TestHero.class);
        maker.returnDepth = 7;
        assertTrue(maker.actions(hero).contains("ZAP"));
        assertTrue(maker.actions(hero).contains("RETURN"));
        assertTrue(maker.actions(hero).contains("UNSET"));

        maker.execute(hero, new String("UNSET"));

        assertEquals(-1, maker.returnDepth);
        assertEquals(0, maker.charge);
        assertNull(maker.glowing());
        assertFalse(maker.actions(hero).contains("RETURN"));
        assertFalse(maker.actions(hero).contains("UNSET"));
        assertTrue(maker.actions(hero).contains("ZAP"));
        assertTrue(maker.actions(hero).contains("SET"));
        // A stale RETURN action after clearing must not attempt travel.
        maker.execute(hero, new String("RETURN"));
    }

    @Test public void oldMarkerRestoresAndCanBeCleared() throws Exception {
        TestMaker maker = allocate(TestMaker.class);
        maker.restoreFromBundle(savedMarker(9));
        assertEquals(9, maker.returnDepth);
        assertNotNull(maker.glowing());
        maker.execute(allocate(TestHero.class), "UNSET");
        assertEquals(-1, maker.returnDepth);
    }

    @Test public void missingOrClearedMarkerDoesNotBecomeDeckZero() throws Exception {
        for (int depth : new int[]{0, -1}) {
            TestMaker maker = allocate(TestMaker.class);
            maker.restoreFromBundle(savedMarker(depth));
            assertEquals(-1, maker.returnDepth);
            assertNull(maker.glowing());
        }
    }

    @Test public void tunnelAcceptsTrapAndExteriorPitButRejectsWalls() {
        boolean[] solid = Level.solid;
        boolean[] passable = Level.passable;
        boolean[] avoid = Level.avoid;
        boolean[] pit = Level.pit;
        try {
            Level.solid = new boolean[]{false, true, false};
            Level.passable = new boolean[]{false, false, false};
            Level.avoid = new boolean[]{true, false, false};
            Level.pit = new boolean[]{false, false, true};

            assertTrue(PortableMaker.canLandAt(0, true, false)); // Trap
            assertFalse(PortableMaker.canLandAt(1, true, false)); // Wall
            assertTrue(PortableMaker.canLandAt(2, false, false)); // Space at the map edge
            assertFalse(PortableMaker.canLandAt(2, false, true)); // No flight past the map edge
        } finally {
            Level.solid = solid;
            Level.passable = passable;
            Level.avoid = avoid;
            Level.pit = pit;
        }
    }

    @Test public void pairedRunOverridesEvenARecoveredTunnelerWithAnOldMarker() throws Exception {
        TestMaker maker = allocate(TestMaker.class);
        TestHero hero = allocate(TestHero.class);
        maker.restoreFromBundle(savedMarker(9));
        try {
            Rescue.restoreFromBundle(new Bundle() {
                @Override public boolean getBoolean(String key) { return "receiverPaired".equals(key); }
                @Override public int getInt(String key) { return 0; }
                @Override public int[] getIntArray(String key) { return null; }
            });
            assertTrue(maker.actions(hero).contains("RETURN"));
            for (String action : new String[]{"ZAP", "SET", "UNSET"}) {
                assertFalse(maker.actions(hero).contains(action));
                maker.execute(hero, action);
            }
        } finally {
            Rescue.reset();
        }
        assertTrue(maker.actions(hero).contains("ZAP"));
        assertTrue(maker.actions(hero).contains("SET"));
    }

    private Bundle savedMarker(final int depth) {
        return new Bundle() {
            @Override public boolean contains(String key) { return "depth".equals(key) && depth != 0; }
            @Override public int getInt(String key) { return "depth".equals(key) ? depth : 0; }
            @Override public boolean getBoolean(String key) { return false; }
            @Override public float getFloat(String key) { return 0; }
        };
    }

    private static <T> T allocate(Class<T> type) throws Exception {
        Class<?> unsafe = Class.forName("sun.misc.Unsafe");
        Field field = unsafe.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return type.cast(unsafe.getMethod("allocateInstance", Class.class).invoke(field.get(null), type));
    }

    private static class TestMaker extends PortableMaker {
        @Override public boolean isEquipped(Hero hero) { return false; }
        @Override public void updateQuickslot() { }
    }

    private static class TestHero extends Hero {
        @Override public <T extends Buff> T buff(Class<T> type) { return null; }
    }
}
