package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.items.Item;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import org.junit.Test;

import java.util.Collection;
import java.util.Collections;

import static org.junit.Assert.assertSame;

public class QuickSlotTest {
    @Test
    public void pickupUsesFirstVisibleGapAndKeepsReservedSlots() {
        QuickSlot slots = new QuickSlot();
        Item assigned = new Item();
        Item placeholder = new Item().quantity(0);
        slots.setSlot(0, assigned);
        slots.setSlot(1, placeholder);
        Item pickup = new Item();
        pickup.stackable = true;
        Item stack = new Item().quantity(3);
        slots.assignPickup(pickup, Collections.singletonList(stack), 2);
        assertSame(null, slots.getItem(2));
        slots.assignPickup(pickup, Collections.singletonList(stack), 4);
        slots.assignPickup(pickup, Collections.singletonList(stack), 4);
        assertSame(assigned, slots.getItem(0));
        assertSame(placeholder, slots.getItem(1));
        assertSame(stack, slots.getItem(2));
        assertSame(null, slots.getItem(3));
    }

    @Test
    public void restoresPlaceholdersFromFourFiveAndSixSlotSaves() {
        Item placeholder = new Item().quantity(0);
        for (int savedSize : new int[]{4, 5, 6}) {
            boolean[] placements = new boolean[savedSize];
            placements[savedSize - 1] = true;
            Bundle saved = new Bundle() {
                @Override
                public Collection<Bundlable> getCollection(String key) {
                    return Collections.singletonList(placeholder);
                }

                @Override
                public boolean[] getBooleanArray(String key) {
                    return placements;
                }
            };

            QuickSlot slots = new QuickSlot();
            slots.restorePlaceholders(saved);

            for (int i = 0; i < QuickSlot.SIZE; i++) {
                assertSame(i == savedSize - 1 ? placeholder : null, slots.getItem(i));
            }
        }
    }
}
