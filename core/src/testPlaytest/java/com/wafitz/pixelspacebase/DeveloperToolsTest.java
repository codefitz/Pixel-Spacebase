package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.Powercell;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.actors.hero.Belongings;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeveloperToolsTest {
    @Test public void godProtectsAgainstDamageAndDeath() {
        Hero hero = new Hero();
        assertFalse(DeveloperTools.god());
        DeveloperTools.toggle();
        try {
            hero.damage(hero.HT, this);
            assertEquals(hero.HT, hero.HP);
            hero.HP = 0;
            hero.die(this);
            hero.permanentDeath(getClass(), "");
            assertEquals(hero.HT, hero.HP);
        } finally {
            DeveloperTools.toggle();
        }
    }

    @Test public void selectorWorksBeforeRunInitialization() {
        for (Class<?>[] group : DeveloperTools.catalog().values())
            for (Class<?> type : group)
                assertNotNull(new DeveloperTools.Entry(type).controls());
    }

    @Test public void gridStacksSuppliesAndReservesSpaceForClassGear() {
        ArrayList<DeveloperTools.Entry> entries = new ArrayList<>();
        assertTrue(DeveloperTools.addOne(entries, new TorchBattery()));
        for (int i = 1; i < Belongings.BACKPACK_SIZE - 1; i++)
            assertTrue(DeveloperTools.addOne(entries, new Powercell()));
        assertFalse(DeveloperTools.addOne(entries, new Powercell()));
        assertTrue(DeveloperTools.addOne(entries, new TorchBattery()));
        assertEquals(2, entries.get(0).prepare().quantity());
        assertEquals(Belongings.BACKPACK_SIZE - 1, entries.size());
    }

    @Test public void catalogItemsCanBeCreated() {
        com.wafitz.pixelspacebase.items.upgrades.Upgrade.initLabels();
        com.wafitz.pixelspacebase.items.plasmids.Plasmid.initColors();
        com.wafitz.pixelspacebase.items.modules.Module.initGems();
        for (Class<?>[] group : DeveloperTools.catalog().values())
            for (Class<?> type : group) {
                DeveloperTools.Entry entry = new DeveloperTools.Entry(type);
                entry.upgrades = 2;
                entry.count = 3;
                Item item = entry.prepare();
                if (item.stackable) assertEquals(3, item.quantity());
                if (item.isUpgradable()) assertEquals(2, item.level());
                assertFalse(entry.label().isEmpty());
            }
    }
}
