package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.containers.OrdnanceKit;
import com.wafitz.pixelspacebase.items.containers.PlasmidKit;
import com.wafitz.pixelspacebase.items.containers.UtilityKit;
import com.wafitz.pixelspacebase.items.equippablemodules.BiologicalDetector;
import com.wafitz.pixelspacebase.items.equippablemodules.EquippableModule;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterItemScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterTrapScanner;
import com.wafitz.pixelspacebase.items.food.SynthesizedFood;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.food.Food;
import com.wafitz.pixelspacebase.items.upgrades.GrenadeUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.weapon.Weapon;
import com.wafitz.pixelspacebase.items.weapon.missiles.MissileWeapon;
import com.wafitz.pixelspacebase.items.weapon.missiles.Nanobots;
import com.wafitz.pixelspacebase.mines.Mine;
import com.wafitz.pixelspacebase.PixelSpacebase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class WorkshopCatalog {
    public static final int HUNTER_SUIT_DECK = 11;

    public enum Section {
        WORKBENCH, PLASMIDS, FOOD, MODS,
        BACKPACK(WORKBENCH), ORDNANCE(WORKBENCH), BLASTERS(WORKBENCH),
        UPGRADES(MODS), MODULES(MODS),
        ARMOR(BACKPACK), BACKPACK_EXTENSIONS(BACKPACK), WEAPONS(BACKPACK), EVERYTHING_ELSE(BACKPACK);

        public final Section parent;

        Section() {
            this(null);
        }

        Section(Section parent) {
            this.parent = parent;
        }
    }

    public static final class Recipe {
        public final Item item;
        public final Section section;
        public final int deck;
        public final int price;

        Recipe(Item item, int deck, int markup) {
            this.item = item;
            this.section = section(item);
            this.deck = deck;
            this.price = fabricationPrice(item, markup, deck, Statistics.deepestFloor);
        }

        public boolean alreadyGenerated() {
            return item instanceof EquippableModule && Generator.hasGeneratedEquippableModule(item);
        }

        public boolean alreadyOwned(Hero hero) {
            return (item instanceof Container || item instanceof Powercell || item instanceof Clone || item instanceof EquippableModule)
                    && hero.belongings.getItem(item.getClass()) != null;
        }
    }

    public static int fabricationPrice(Item item, int markup, int unlockDeck, int deepestDeck) {
        int base = Math.max(1, item.cost()) * markup;
        if (item instanceof HunterScanner) base = HunterScanner.BASE_PRICE;
        if (item instanceof Nanobots) base = 800;

        // Add 10% of the original price per sector after unlocking.
        int sectors = Math.max(0, (deepestDeck - 1) / 5 - (unlockDeck - 1) / 5);
        return base + Math.round(base * sectors / 10f);
    }

    public static int detectorUnlockDeck() {
        int suitDeck = Statistics.firstHunterSuitDeck;
        return suitDeck > 0 ? Math.min(suitDeck, HUNTER_SUIT_DECK) : HUNTER_SUIT_DECK;
    }

    private WorkshopCatalog() {
    }

    public static List<Recipe> recipes() {
        List<Recipe> recipes = new ArrayList<>();
        Generator.Category[] gear = {
                Generator.Category.WEP_T1, Generator.Category.WEP_T2, Generator.Category.WEP_T3,
                Generator.Category.WEP_T4, Generator.Category.WEP_T5
        };
        for (int tier = 0; tier < gear.length; tier++) {
            add(recipes, gear[tier], 1 + tier * 5, 5 + tier * 3, false);
        }
        add(recipes, Generator.Category.ARMOR, 1, 5, true);
        add(recipes, Generator.Category.BLASTER, 6, 10, false);
        add(recipes, Generator.Category.MODULE, 6, 10, false);
        add(recipes, Generator.Category.EQUIPPABLE_MODULE, 16, 25, false);
        add(recipes, Generator.Category.DEVICE, 6, 10, false);
        add(recipes, Generator.Category.PLASMID, 1, 5, false);
        add(recipes, Generator.Category.UPGRADE, 1, 5, false);
        add(recipes, Generator.Category.FOOD, 1, 5, false);

        add(recipes, 1, 3, Torch.class);
        add(recipes, 1, 5, SynthesizedFood.class, TorchBattery.class,
                PortableRender.class, OrdnanceKit.class);
        add(recipes, 6, 8, PhaseRifle.class, UtilityKit.class, PlasmidKit.class, BlasterHolster.class, Bomb.class);
        add(recipes, 11, 15, Powercell.class, DroneController.class, WeaponTuner.class,
                HunterItemScanner.class, HunterTrapScanner.class);
        add(recipes, detectorUnlockDeck(), 15, BiologicalDetector.class);
        add(recipes, 16, 25, Clone.class, EnhancementChip.class);
        Collections.sort(recipes, (first, second) -> {
            if (first.deck != second.deck) return first.deck - second.deck;
            if (first.price != second.price) return first.price - second.price;
            return first.item.trueName().compareTo(second.item.trueName());
        });
        return recipes;
    }

    private static void add(List<Recipe> recipes, Generator.Category category,
                            int deck, int markup, boolean armour) {
        for (int i = 0; i < category.classes.length; i++) {
            float weight = category == Generator.Category.EQUIPPABLE_MODULE
                    ? Generator.INITIAL_ARTIFACT_PROBS[i] : category.probs[i];
            // Armour tiers use array position instead of drop weights.
            // Include legitimate upgrades and plasmids normally distributed as fixed rewards.
            if (armour) {
                Class<?> type = category.classes[i];
                int unlock = deck + i * 5;
                // Basic life support is needed as soon as exterior platforms can appear.
                if (type == SpaceSuit.class) unlock = deck;
                if (type == HunterSpaceSuit.class) unlock = HUNTER_SUIT_DECK;
                add(recipes, unlock, 5 + i * 3, type);
            } else if (weight > 0 || category == Generator.Category.PLASMID
                    || category == Generator.Category.UPGRADE) {
                boolean rare = weight < 5 && (category == Generator.Category.PLASMID
                        || category == Generator.Category.UPGRADE || category == Generator.Category.DEVICE);
                add(recipes, rare ? Math.max(deck, 16) : deck,
                        rare ? Math.max(markup, 20) : markup, category.classes[i]);
            }
        }
    }

    private static void add(List<Recipe> recipes, int deck, int markup, Class<?>... types) {
        for (Class<?> type : types) {
            try {
                Item item = type.asSubclass(Item.class).newInstance();
                if (item.cost() > 0) recipes.add(new Recipe(item, deck, markup));
            } catch (ReflectiveOperationException e) {
                PixelSpacebase.reportException(e);
            }
        }
    }

    static Section section(Item item) {
        if (item instanceof Blaster || item instanceof PhaseRifle) return Section.BLASTERS;
        if (item instanceof Plasmid) {
            return ((Plasmid) item).isGrenade() ? Section.ORDNANCE : Section.PLASMIDS;
        }
        if (item instanceof Mine.StimulantDevice) return Section.PLASMIDS;
        if (item instanceof Food) return Section.FOOD;
        if (item instanceof Module || item instanceof EquippableModule) return Section.MODULES;
        if (item.goesInOrdnanceKit() || item instanceof GrenadeUpgrade || item instanceof MissileWeapon
                || item instanceof Bomb) {
            return Section.ORDNANCE;
        }
        if (item instanceof Upgrade) return Section.UPGRADES;
        if (item instanceof Armor) return Section.ARMOR;
        if (item instanceof Container) return Section.BACKPACK_EXTENSIONS;
        if (item instanceof Weapon) return Section.WEAPONS;
        return Section.EVERYTHING_ELSE;
    }
}
