package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.items.equippablemodules.PortableMaker;
import com.wafitz.pixelspacebase.levels.LastLevel.Rescue;
import com.watabou.utils.Bundle;
import org.junit.After;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class RescueTest {
    // Android's JSON implementation is stubbed in local unit tests.
    private final Bundle save = new Bundle() {
        final HashMap<String, Object> values = new HashMap<>();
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

    @Test public void rosterSurvivesReloadWithoutConflictingSeats() {
        Rescue.reservedPod = 3;
        int[] roster = {6, -1, 3, 6, 2};
        System.arraycopy(roster, 0, Rescue.passengers, 0, roster.length);
        Rescue.storeInBundle(save);
        Rescue.reset();
        Rescue.restoreFromBundle(save);
        assertEquals(3, Rescue.reservedPod);
        assertArrayEquals(new int[]{6, -1, 0, 0, 2}, Rescue.passengers);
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
        assertArrayEquals(new int[5], Rescue.passengers);
    }
}
