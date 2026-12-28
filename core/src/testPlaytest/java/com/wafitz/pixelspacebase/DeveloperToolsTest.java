package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Item;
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
