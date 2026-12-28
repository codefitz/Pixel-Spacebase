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
import com.wafitz.pixelspacebase.items.equippablemodules.HunterItemScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterTrapScanner;
import com.wafitz.pixelspacebase.items.food.SynthesizedFood;
import com.wafitz.pixelspacebase.items.plasmids.FireGrenade;
import com.wafitz.pixelspacebase.items.plasmids.GravLiftPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.HealingPlasmid;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.upgrades.EchoLocationUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.GrenadeUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.KnockoutUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.PanicUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.PsionicBlastUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightHammer;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.missiles.Nanobots;
import com.wafitz.pixelspacebase.mines.AdrenalBoost;
import com.wafitz.pixelspacebase.mines.AlienEgg;
import com.wafitz.pixelspacebase.mines.KoltoPod;
import com.wafitz.pixelspacebase.mines.WeakForcefield;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class WorkshopCatalogTest {
    private int previousDepth;

    @Test public void stimulantsAndBlackGooUseTheirOwnSections() {
        assertEquals(WorkshopCatalog.Section.PLASMIDS, WorkshopCatalog.section(new AdrenalBoost.Device()));
        assertEquals(WorkshopCatalog.Section.PLASMIDS, WorkshopCatalog.section(new KoltoPod.Device()));
        assertEquals(WorkshopCatalog.Section.PLASMIDS, WorkshopCatalog.section(new WeakForcefield.Device()));
        assertEquals(WorkshopCatalog.Section.EVERYTHING_ELSE, WorkshopCatalog.section(new AlienEgg.Device()));
    }

    @Before public void startAtFirstDeck() {
        previousDepth = Statistics.deepestFloor;
        Statistics.deepestFloor = 1;
    }

    @After public void restoreDepth() {
        Statistics.deepestFloor = previousDepth;
    }

    @Test
    public void recipesAreCategorizedAndProgressByDeckWithoutIdentifyingStock() {
        Plasmid.initColors();
        Upgrade.initLabels();
        Module.initGems();
        Generator.reset();


        List<WorkshopCatalog.Recipe> recipes = WorkshopCatalog.recipes();
        assertEquals(800, recipe(recipes, Nanobots.class).price);
        WorkshopCatalog.Recipe rifle = recipe(recipes, PhaseRifle.class);
        assertEquals(WorkshopCatalog.Section.BLASTERS, rifle.section);
        assertEquals(6, rifle.deck);
        assertEquals(640, rifle.price);
        assertEquals(896, WorkshopCatalog.fabricationPrice(rifle.item, 8, rifle.deck, 26));
        Set<Class<?>> classes = new HashSet<>();
        EnumSet<WorkshopCatalog.Section> sections = EnumSet.noneOf(WorkshopCatalog.Section.class);
        for (WorkshopCatalog.Recipe recipe : recipes) {
            assertTrue(classes.add(recipe.item.getClass()));
            assertTrue(recipe.price > 0);
            assertNotEquals(recipe.item.getClass().getSimpleName(), "Item", recipe.item.trueName());
            sections.add(recipe.section);
            if (recipe.item instanceof GrenadeUpgrade) {
                assertEquals(WorkshopCatalog.Section.ORDNANCE, recipe.section);
            } else if (recipe.item instanceof Upgrade) {
                assertEquals(WorkshopCatalog.Section.UPGRADES, recipe.section);
            }
            if (recipe.item instanceof Module || recipe.item instanceof BiologicalDetector)
                assertEquals(WorkshopCatalog.Section.MODULES, recipe.section);
            if (recipe.item instanceof Plasmid && !((Plasmid) recipe.item).isGrenade())
                assertEquals(WorkshopCatalog.Section.PLASMIDS, recipe.section);
        }

        assertEquals(EnumSet.complementOf(EnumSet.of(WorkshopCatalog.Section.WORKBENCH,
                WorkshopCatalog.Section.BACKPACK, WorkshopCatalog.Section.MODS)), sections);
        assertFalse(classes.contains(DM3000Launcher.class));
        WorkshopCatalog.Recipe grenade = recipe(recipes, FireGrenade.class);
        assertEquals(WorkshopCatalog.Section.ORDNANCE, grenade.section);
        assertTrue(((Plasmid) grenade.item).isSealed());
        assertEquals(1, recipe(recipes, Torch.class).deck);
        assertEquals(90, recipe(recipes, Torch.class).price);
        assertEquals(1, recipe(recipes, TorchBattery.class).deck);
        assertEquals(1, recipe(recipes, SynthesizedFood.class).deck);
        assertEquals(WorkshopCatalog.Section.FOOD, recipe(recipes, SynthesizedFood.class).section);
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

    @Test
    public void shopPreviewsShowGrenadesWithoutRevealingCaches() {
        Upgrade.initLabels();
        assertGrenadePreview(new EchoLocationUpgrade(), ItemSpriteSheet.ECHO_GRENADE);
        assertGrenadePreview(new PanicUpgrade(), ItemSpriteSheet.PANIC_GRENADE);
        assertGrenadePreview(new KnockoutUpgrade(), ItemSpriteSheet.KNOCKOUT_GRENADE);
        assertGrenadePreview(new PsionicBlastUpgrade(), ItemSpriteSheet.PSIONIC_GRENADE);
    }

    private void assertGrenadePreview(GrenadeUpgrade grenade, int image) {
        assertEquals(image, grenade.unsealedImage());
        assertNotNull(grenade.unsealedGlow());
        assertEquals(ItemSpriteSheet.SEALED_STORAGE, grenade.image());
        assertNull(grenade.glowing());
    }

    @Test
    public void pricesRiseOnlyWhenEnteringANewSectorAfterUnlock() {
        for (Item scanner : new Item[]{new BiologicalDetector(), new HunterItemScanner(), new HunterTrapScanner()}) {
            assertEquals(880, WorkshopCatalog.fabricationPrice(scanner, 15, 11, 10));
            assertEquals(880, WorkshopCatalog.fabricationPrice(scanner, 15, 11, 15));
            assertEquals(968, WorkshopCatalog.fabricationPrice(scanner, 15, 11, 16));
            assertEquals(1056, WorkshopCatalog.fabricationPrice(scanner, 15, 11, 21));
            assertEquals(440, scanner.resaleValue());
        }
        assertEquals(90, WorkshopCatalog.fabricationPrice(new Torch(), 3, 1, 5));
        assertEquals(99, WorkshopCatalog.fabricationPrice(new Torch(), 3, 1, 6));
        assertEquals(880, WorkshopCatalog.fabricationPrice(new Nanobots(), 5, 1, 6));
    }

    private WorkshopCatalog.Recipe recipe(List<WorkshopCatalog.Recipe> recipes, Class<?> type) {
        return recipes.stream().filter(recipe -> recipe.item.getClass() == type).findFirst().get();
    }

    @Test
    public void biologicalDetectorUnlocksWithHunterSuitWithoutPickup() {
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
            for (int deck : new int[]{0, 16}) {
                Statistics.firstHunterSuitDeck = deck;
                assertEquals(WorkshopCatalog.HUNTER_SUIT_DECK,
                        recipe(WorkshopCatalog.recipes(), BiologicalDetector.class).deck);
            }

            Statistics.firstHunterSuitDeck = 7;
            WorkshopCatalog.Recipe detectorRecipe = recipe(WorkshopCatalog.recipes(), BiologicalDetector.class);
            Hero hero = new Hero();
            BiologicalDetector detector = new BiologicalDetector();
            assertTrue(detector.collect(hero.belongings.backpack));
            assertEquals(7, detectorRecipe.deck);
            assertEquals(880, detectorRecipe.price);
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
