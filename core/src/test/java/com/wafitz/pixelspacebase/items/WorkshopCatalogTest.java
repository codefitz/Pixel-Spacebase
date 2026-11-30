package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.items.plasmids.FireGrenade;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightHammer;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import org.junit.Test;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class WorkshopCatalogTest {
    @Test
    public void recipesAreCategorizedAndProgressByDeckWithoutIdentifyingStock() {
        Plasmid.initColors();
        Upgrade.initLabels();
        Module.initGems();
        Generator.reset();


        List<WorkshopCatalog.Recipe> recipes = WorkshopCatalog.recipes();
        Set<Class<?>> classes = new HashSet<>();
        EnumSet<WorkshopCatalog.Section> sections = EnumSet.noneOf(WorkshopCatalog.Section.class);
        for (WorkshopCatalog.Recipe recipe : recipes) {
            assertTrue(classes.add(recipe.item.getClass()));
            assertTrue(recipe.price > 0);
            assertNotEquals(recipe.item.getClass().getSimpleName(), "Item", recipe.item.trueName());
            sections.add(recipe.section);
        }

        assertEquals(EnumSet.allOf(WorkshopCatalog.Section.class), sections);
        assertFalse(classes.contains(DM3000Launcher.class));
        WorkshopCatalog.Recipe grenade = recipe(recipes, FireGrenade.class);
        assertEquals(WorkshopCatalog.Section.ORDNANCE, grenade.section);
        assertTrue(((Plasmid) grenade.item).isSealed());
        assertEquals(1, recipe(recipes, Torch.class).deck);
        assertEquals(11, recipe(recipes, Powercell.class).deck);
        assertEquals(3000, recipe(recipes, Powercell.class).price);
        assertEquals(21, recipe(recipes, BrightHammer.class).deck);
        assertTrue(recipe(recipes, BrightHammer.class).price > recipe(recipes, Torch.class).price);
    }

    private WorkshopCatalog.Recipe recipe(List<WorkshopCatalog.Recipe> recipes, Class<?> type) {
        return recipes.stream().filter(recipe -> recipe.item.getClass() == type).findFirst().get();
    }
}
