package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.MedigelDroplet;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.WorkshopCatalog;
import com.wafitz.pixelspacebase.items.PhaseRifle;
import com.wafitz.pixelspacebase.items.Powercell;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.actors.hero.Belongings;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class DeveloperToolsTest {
    @Test public void godAllowsDamageAndRefillsHealthOnDeath() {
        Hero hero = new Hero();
        hero.sprite = new CharSprite();
        hero.sprite.visible = false;
        assertFalse(DeveloperTools.god());
        DeveloperTools.toggle();
        try {
            hero.resting = true;
            hero.damage(1, this);
            assertEquals(hero.HT - 1, hero.HP);
            assertFalse(hero.resting);
            hero.damage(hero.HP, this);
            assertEquals(hero.HT, hero.HP);
            hero.HP = 0;
            hero.die(this);
            assertEquals(hero.HT, hero.HP);
            hero.HP = 0;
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
        assertTrue(java.util.Arrays.asList(DeveloperTools.catalog().get("Supplies")).contains(PhaseRifle.class));
        com.wafitz.pixelspacebase.items.upgrades.Upgrade.initLabels();
        com.wafitz.pixelspacebase.items.plasmids.Plasmid.initColors();
        com.wafitz.pixelspacebase.items.modules.Module.initGems();
        java.util.Set<Class<?>> listed = new java.util.HashSet<>();
        for (Class<?>[] group : DeveloperTools.catalog().values())
            for (Class<?> type : group) {
                assertTrue(type.getName(), listed.add(type));
                DeveloperTools.Entry entry = new DeveloperTools.Entry(type);
                entry.upgrades = 2;
                entry.count = 3;
                Item item = entry.prepare();
                if (item.stackable) assertEquals(entry.label(),
                        item instanceof MedigelDroplet ? 1 : 3, item.quantity());
                if (item.isUpgradable()) assertEquals(entry.label(), 2, item.level());
                assertFalse(entry.label().isEmpty());
            }
        for (WorkshopCatalog.Recipe recipe : WorkshopCatalog.recipes())
            assertTrue(recipe.item.trueName(), listed.contains(recipe.item.getClass()));
    }

    @Test public void manualQuantityReplacesCountAndRejectsInvalidInput() {
        DeveloperTools.Entry parts = new DeveloperTools.Entry(Parts.class);
        assertTrue(parts.setQuantity("500"));
        for (String invalid : new String[]{"", "0", "-1", "2.5", "9999999999"})
            assertFalse(parts.setQuantity(invalid));
        assertEquals(500, parts.prepare().quantity());
    }
}
