package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.mobs.npcs.AlienTrader;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.PhaseCutter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

import static org.junit.Assert.*;

public class ColonySalvageTest {
    @Test public void benchKeepsUpgradesAndFillsEmptySlots() {
        Item suit = new SpaceSuit().upgrade(6);
        Item broken = new PhaseCutter().upgrade(2);
        broken.malfunctioning = true;
        ArrayList<Item> gear = Bones.salvage(Arrays.asList(
                new LoaderArm().upgrade(), broken, new PhaseCutter(), suit));
        assertEquals(Arrays.asList(suit), gear);

        AlienTrader trader = new AlienTrader();
        trader.stockBench(gear);
        ArrayList<Item> saved = new ArrayList<>();
        trader.storeInBundle(new Bundle() {
            @Override public void put(String key, float value) {}
            @Override public void put(String key, int value) {}
            @Override public void put(String key, boolean value) {}
            @Override public void put(String key, String value) {}
            @Override public void put(String key, Collection<? extends Bundlable> items) {
                if (key.equals("alienStock")) for (Bundlable item : items) saved.add((Item) item);
            }
        });
        assertEquals(3, saved.size());
        assertEquals(6, saved.get(0).level());
        for (Item item : saved) assertTrue(item.level() > 0);
    }
}
