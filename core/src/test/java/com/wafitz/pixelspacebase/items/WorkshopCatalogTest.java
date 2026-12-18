package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.items.containers.OrdnanceKit;
import com.wafitz.pixelspacebase.items.containers.PlasmidKit;
import com.wafitz.pixelspacebase.items.containers.UtilityKit;
import com.wafitz.pixelspacebase.items.equippablemodules.BiologicalDetector;
import com.wafitz.pixelspacebase.items.food.SynthesizedFood;
import com.wafitz.pixelspacebase.items.plasmids.FireGrenade;
import com.wafitz.pixelspacebase.items.plasmids.GravLiftPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.HealingPlasmid;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightHammer;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.missiles.Nanobots;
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
        assertEquals(800, recipe(recipes, Nanobots.class).price);
        Set<Class<?>> classes = new HashSet<>();
        EnumSet<WorkshopCatalog.Section> sections = EnumSet.noneOf(WorkshopCatalog.Section.class);
        for (WorkshopCatalog.Recipe recipe : recipes) {
            assertTrue(classes.add(recipe.item.getClass()));
            assertTrue(recipe.price > 0);
            assertNotEquals(recipe.item.getClass().getSimpleName(), "Item", recipe.item.trueName());
            sections.add(recipe.section);
        }

        assertEquals(EnumSet.complementOf(EnumSet.of(WorkshopCatalog.Section.BACKPACK)), sections);
        assertFalse(classes.contains(DM3000Launcher.class));
        WorkshopCatalog.Recipe grenade = recipe(recipes, FireGrenade.class);
        assertEquals(WorkshopCatalog.Section.ORDNANCE, grenade.section);
        assertTrue(((Plasmid) grenade.item).isSealed());
        assertEquals(1, recipe(recipes, Torch.class).deck);
        assertEquals(90, recipe(recipes, Torch.class).price);
        assertEquals(1, recipe(recipes, TorchBattery.class).deck);
        assertEquals(1, recipe(recipes, SynthesizedFood.class).deck);
        assertEquals(WorkshopCatalog.Section.EVERYTHING_ELSE, recipe(recipes, SynthesizedFood.class).section);
        assertEquals(1, recipe(recipes, HealingPlasmid.class).deck);
        assertEquals(1, recipe(recipes, GravLiftPlasmid.class).deck);
        WorkshopCatalog.Recipe spaceSuit = recipe(recipes, SpaceSuit.class);
        assertEquals(WorkshopCatalog.Section.ARMOR, spaceSuit.section);
        assertEquals(1, spaceSuit.deck);
        assertEquals(320, spaceSuit.price);
        assertTrue(((SpaceSuit) spaceSuit.item).providesLifeSupport());
        assertEquals(11, recipe(recipes, HunterSpaceSuit.class).deck);
        assertEquals(11, recipe(recipes, Powercell.class).deck);
        assertEquals(3000, recipe(recipes, Powercell.class).price);
        for (Class<?> extension : new Class<?>[]{OrdnanceKit.class, UtilityKit.class,
                PlasmidKit.class, BlasterHolster.class}) {
            assertEquals(WorkshopCatalog.Section.BACKPACK_EXTENSIONS, recipe(recipes, extension).section);
        }
        assertEquals(21, recipe(recipes, BrightHammer.class).deck);
        assertEquals(WorkshopCatalog.Section.WEAPONS, recipe(recipes, BrightHammer.class).section);
        assertTrue(recipe(recipes, BrightHammer.class).price > recipe(recipes, Torch.class).price);
    }

    private WorkshopCatalog.Recipe recipe(List<WorkshopCatalog.Recipe> recipes, Class<?> type) {
        return recipes.stream().filter(recipe -> recipe.item.getClass() == type).findFirst().get();
    }

    @Test
    public void biologicalDetectorPickupUnlocksTheReplacementRecipe() {
        Plasmid.initColors();
        Upgrade.initLabels();
        Module.initGems();
        Generator.reset();

        Hero previousHero = SpacebaseRun.hero;
        int previousSuitDeck = Statistics.firstHunterSuitDeck;
        boolean previouslyFound = Statistics.biologicalDetectorFound;
        try {
            SpacebaseRun.hero = null;
            Statistics.biologicalDetectorFound = false;
            Statistics.firstHunterSuitDeck = 7;
            assertFalse(WorkshopCatalog.recipes().stream().anyMatch(r -> r.item instanceof BiologicalDetector));

            Hero hero = new Hero();
            BiologicalDetector detector = new BiologicalDetector();
            assertTrue(detector.collect(hero.belongings.backpack));
            WorkshopCatalog.Recipe detectorRecipe = recipe(WorkshopCatalog.recipes(), BiologicalDetector.class);
            assertEquals(7, detectorRecipe.deck);
            assertEquals(3000, detectorRecipe.price);
            assertTrue(detectorRecipe.alreadyOwned(hero));
            detector.detachAll(hero.belongings.backpack);
            assertFalse(detectorRecipe.alreadyOwned(hero));
            assertFalse(detectorRecipe.alreadyGenerated());
        } finally {
            Statistics.firstHunterSuitDeck = previousSuitDeck;
            Statistics.biologicalDetectorFound = previouslyFound;
            SpacebaseRun.hero = previousHero;
        }
    }
}
