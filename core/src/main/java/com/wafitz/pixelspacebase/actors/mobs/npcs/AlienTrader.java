package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Challenges;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.weapon.melee.MeleeWeapon;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.RaiderBlade;
import com.wafitz.pixelspacebase.items.weapon.melee.HoloAxe;
import com.wafitz.pixelspacebase.items.Torch;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.items.food.SynthesizedFood;
import com.wafitz.pixelspacebase.items.plasmids.GravLiftPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.HealingPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.PolymerPlasmid;
import com.wafitz.pixelspacebase.items.weapon.missiles.CurareDart;
import com.wafitz.pixelspacebase.items.weapon.missiles.Dart;
import com.wafitz.pixelspacebase.items.weapon.missiles.IncendiaryDart;
import com.wafitz.pixelspacebase.items.weapon.missiles.MissileWeapon;
import com.wafitz.pixelspacebase.items.weapon.missiles.Shuriken;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import java.util.ArrayList;
import java.util.Locale;
import java.io.IOException;

/** Friendly trader with finite stock saved on the planet, paid for with station parts. */
public class AlienTrader extends AlienResident {
    private enum Shelf {
        SUPPLIES, EQUIPMENT, AMMUNITION, BENCH;

        static Shelf forItem(Item item) {
            if (item instanceof Armor || item instanceof MeleeWeapon) return BENCH;
            if (item instanceof MissileWeapon) return AMMUNITION;
            if (item instanceof Torch || item instanceof PolymerPlasmid || item instanceof GravLiftPlasmid) {
                return EQUIPMENT;
            }
            return SUPPLIES;
        }
    }

    private ArrayList<Item> stock = new ArrayList<>();
    private boolean initialized;
    public void seedStock() {
        if (initialized) return;
        initialized = true;
        stock.add(new HealingPlasmid());
        stock.add(new TorchBattery());
        stock.add(new SynthesizedFood());
        stock.add(new Torch());
        stock.add(new PolymerPlasmid());
        stock.add(new GravLiftPlasmid());
        stock.add(new Dart(5));
        stock.add(new IncendiaryDart(5));
        stock.add(new Shuriken(5));
        stock.add(new CurareDart(5));
    }

    public void stockBench(ArrayList<Item> gear) {
        stock.addAll(benchGear(gear));
    }

    static ArrayList<Item> benchGear(ArrayList<Item> gear) {
        for (int i = gear.size() - 1; i >= 0; i--) {
            Item item = gear.get(i);
            if (Level.blocksItem(item) || item.cost() <= 0) gear.remove(i);
        }
        if (gear.size() < 3 && !SpacebaseRun.isChallenged(Challenges.NO_ARMOR))
            gear.add(new HunterSpaceSuit().upgrade(2).identify());
        if (gear.size() < 3) gear.add(new BrightSaber().upgrade(2).identify());
        if (gear.size() < 3) gear.add(new RaiderBlade().upgrade(3).identify());
        if (gear.size() < 3) gear.add(new HoloAxe().upgrade(2).identify());
        return gear;
    }

    public void openBench() {
        openBench(this, stock, Messages.get(this, "bench"));
    }

    static void openBench(NPC seller, ArrayList<Item> stock, String title) {
        if (offers(stock, Shelf.BENCH).isEmpty())
            GameScene.show(new WndMessage(Messages.get(AlienTrader.class, "empty_bench")));
        else browse(seller, stock, Shelf.BENCH, title);
    }

    private static int price(Item item) {
        if (Shelf.forItem(item) == Shelf.BENCH) return 3 * item.cost();
        if (item instanceof HealingPlasmid) return 140;
        if (item instanceof TorchBattery) return 80;
        if (item instanceof SynthesizedFood) return 90;
        if (item instanceof Torch) return 100;
        if (item instanceof PolymerPlasmid) return 110;
        if (item instanceof GravLiftPlasmid) return 180;
        if (item instanceof Dart) return 75;
        if (item instanceof IncendiaryDart) return 100;
        if (item instanceof Shuriken) return 125;
        return 150;
    }
    @Override public boolean interact() {
        sprite.turnTo(pos, SpacebaseRun.hero.pos);
        seedStock();
        ArrayList<Shelf> shelves = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        for (Shelf shelf : Shelf.values()) {
            if (shelf != Shelf.BENCH && !offers(stock, shelf).isEmpty()) {
                shelves.add(shelf);
                labels.add(Messages.get(this, shelf.name().toLowerCase(Locale.ROOT)));
            }
        }
        if (shelves.isEmpty()) {
            GameScene.show(new WndMessage(Messages.get(this, "sold_out")));
            return false;
        }
        labels.add(Messages.get(this, "leave"));
        GameScene.show(new WndOptions(name, Messages.get(this, "greeting", SpacebaseRun.parts),
                labels.toArray(new String[0])) {
            @Override protected void onSelect(int index) {
                if (index < shelves.size()) browse(AlienTrader.this, stock, shelves.get(index), name);
            }
        });
        return false;
    }

    private static ArrayList<Item> offers(ArrayList<Item> stock, Shelf shelf) {
        ArrayList<Item> offered = new ArrayList<>();
        for (Item item : stock) {
            if (Shelf.forItem(item) == shelf && !Level.blocksItem(item)) offered.add(item);
        }
        return offered;
    }

    private static void browse(NPC seller, ArrayList<Item> stock, Shelf shelf, String title) {
        ArrayList<Item> offered = offers(stock, shelf);
        boolean bench = shelf == Shelf.BENCH;
        String[] options = new String[offered.size() + 1];
        ItemSprite[] icons = new ItemSprite[offered.size()];
        for (int i = 0; i < offered.size(); i++) {
            Item item = offered.get(i);
            icons[i] = ItemSprite.forShop(item);
            if (bench) {
                options[i] = Messages.get(AlienTrader.class, "bench_offer", item.trueName(), item.level(), price(item));
                continue;
            }
            options[i] = item.quantity() > 1
                    ? Messages.get(AlienTrader.class, "offer_stack", item.trueName(), item.quantity(), price(item))
                    : Messages.get(AlienTrader.class, "offer", item.trueName(), price(item));
        }
        options[offered.size()] = Messages.get(AlienTrader.class, bench ? "leave" : "back");
        GameScene.show(new WndOptions(title,
                Messages.get(AlienTrader.class, bench ? "salvage" : "greeting", SpacebaseRun.parts), icons, options) {
            @Override protected void onSelect(int index) {
                if (index < offered.size()) confirm(stock, offered.get(index));
                else if (!bench) seller.interact();
            }
        });
    }

    private static void confirm(ArrayList<Item> stock, Item item) {
        boolean bench = Shelf.forItem(item) == Shelf.BENCH;
        GameScene.show(new WndOptions(bench ? item.toString() : item.trueName(), (bench ? item.info() : item.desc()) + "\n\n" + Messages.get(AlienTrader.class, "price", price(item)),
                Messages.get(AlienTrader.class, "buy"), Messages.get(AlienTrader.class, "leave")) {
            @Override protected void onSelect(int index) { if (index == 0) buy(stock, item); }
        });
    }
    private static void buy(ArrayList<Item> stock, Item item) {
        if (!stock.contains(item) || Level.blocksItem(item)) return;
        int price = price(item);
        if (SpacebaseRun.parts < price) {
            GameScene.show(new WndMessage(Messages.get(AlienTrader.class, "no_parts")));
            return;
        }
        // Leave both currency and stock unchanged if the item cannot fit.
        if (!item.collect(SpacebaseRun.hero.belongings.backpack)) {
            GameScene.show(new WndMessage(Messages.get(AlienTrader.class, "no_space")));
            return;
        }
        SpacebaseRun.parts -= price;
        stock.remove(item);
        item.identify();
        GameScene.pickUp(item);
        try { SpacebaseRun.saveAll(); } catch (IOException error) { PixelSpacebase.reportException(error); }
        SpacebaseRun.hero.spendAndNext(1f);
    }
    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle); bundle.put("alienStock", stock); bundle.put("alienStockInitialized", initialized);
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle); stock = new ArrayList<>();
        if (bundle.contains("alienStock")) for (Bundlable item : bundle.getCollection("alienStock")) {
            if (item instanceof Item) stock.add((Item) item);
        }
        initialized = bundle.getBoolean("alienStockInitialized");
    }
}
