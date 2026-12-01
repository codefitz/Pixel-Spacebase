package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.items.Item;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import org.junit.Test;

import java.util.Collection;
import java.util.Collections;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

public class QuickSlotTest {
    @Test
    public void restoresPlaceholdersFromFourAndFiveSlotSaves() {
        Item placeholder = new Item().quantity(0);
        for (int savedSize : new int[]{4, 5}) {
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

            assertSame(placeholder, slots.getItem(savedSize - 1));
            assertNull(slots.getItem(savedSize == 4 ? 4 : 3));
        }
    }
}
