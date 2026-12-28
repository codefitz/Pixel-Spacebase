package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.watabou.utils.Bundle;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimeReversalTest {
    @Test public void onlyOneDeviceCanBeCarriedAndRewindingSpendsTheSavedCopy() {
        Hero previous = SpacebaseRun.hero;
        try {
            Hero hero = SpacebaseRun.hero = new Hero();
            Clone device = new Clone();
            WorkshopCatalog.Recipe recipe = new WorkshopCatalog.Recipe(new Clone(), 16, 25);
            assertTrue(device.collect());
            assertTrue(device.actions(hero).contains("REWIND"));
            assertTrue(recipe.alreadyOwned(hero));
            assertFalse(recipe.item.collect());

            DeviceBundle saved = new DeviceBundle();
            device.storeInBundle(saved);
            Hero restored = SpacebaseRun.hero = new Hero();
            Clone copy = new Clone();
            copy.restoreFromBundle(saved);
            assertTrue(copy.collect());
            device.consumeAtStart(restored, null);
            assertFalse(recipe.alreadyOwned(restored));
            assertTrue(recipe.item.collect());
        } finally {
            SpacebaseRun.hero = previous;
        }
    }

    // Android's JSON classes are stubs in local JVM tests.
    private static class DeviceBundle extends Bundle {
        String id;
        @Override public void put(String key, String value) { if ("deviceId".equals(key)) id = value; }
        @Override public boolean contains(String key) { return "deviceId".equals(key) && id != null; }
        @Override public String getString(String key) { return id; }
        @Override public void put(String key, int value) {}
        @Override public void put(String key, boolean value) {}
        @Override public int getInt(String key) { return "quantity".equals(key) ? 1 : 0; }
        @Override public boolean getBoolean(String key) { return false; }
    }
}
