package com.wafitz.pixelspacebase;

import android.content.SharedPreferences;
import android.text.InputType;

import com.wafitz.pixelspacebase.actors.hero.Belongings;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.ArmorKit;
import com.wafitz.pixelspacebase.items.Bomb;
import com.wafitz.pixelspacebase.items.Clone;
import com.wafitz.pixelspacebase.items.DroneController;
import com.wafitz.pixelspacebase.items.EnhancementChip;
import com.wafitz.pixelspacebase.items.EscapePodOverride;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.MedigelContainer;
import com.wafitz.pixelspacebase.items.MedigelDroplet;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.PetCarrier;
import com.wafitz.pixelspacebase.items.PhaseRifle;
import com.wafitz.pixelspacebase.items.PortableRender;
import com.wafitz.pixelspacebase.items.Powercell;
import com.wafitz.pixelspacebase.items.QuantumChest;
import com.wafitz.pixelspacebase.items.Torch;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.items.TrainingManual;
import com.wafitz.pixelspacebase.items.WeakForcefield;
import com.wafitz.pixelspacebase.items.WeaponTuner;
import com.wafitz.pixelspacebase.items.armor.DM3000Armor;
import com.wafitz.pixelspacebase.items.armor.Eldridge;
import com.wafitz.pixelspacebase.items.armor.PowerSuit;
import com.wafitz.pixelspacebase.items.armor.PrisonJumpsuit;
import com.wafitz.pixelspacebase.items.armor.SpaceWizard;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.blasters.HoverPodBlaster;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.items.containers.OrdnanceKit;
import com.wafitz.pixelspacebase.items.containers.PlasmidKit;
import com.wafitz.pixelspacebase.items.containers.UtilityKit;
import com.wafitz.pixelspacebase.items.equippablemodules.BiologicalDetector;
import com.wafitz.pixelspacebase.items.equippablemodules.EquippableModule;
import com.wafitz.pixelspacebase.items.equippablemodules.HoloPad;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterItemScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterTrapScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.PlaytestCharge;
import com.wafitz.pixelspacebase.items.equippablemodules.TimeFolder;
import com.wafitz.pixelspacebase.items.food.AlienPod;
import com.wafitz.pixelspacebase.items.food.ChargrilledMeat;
import com.wafitz.pixelspacebase.items.food.FrozenCarpaccio;
import com.wafitz.pixelspacebase.items.food.SynthesizedFood;
import com.wafitz.pixelspacebase.items.keys.GoldenKey;
import com.wafitz.pixelspacebase.items.keys.IronKey;
import com.wafitz.pixelspacebase.items.keys.Key;
import com.wafitz.pixelspacebase.items.keys.MasterKeycard;
import com.wafitz.pixelspacebase.items.keys.SecurityKey;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.quest.CeremonialCandle;
import com.wafitz.pixelspacebase.items.quest.DroneParts;
import com.wafitz.pixelspacebase.items.quest.Embers;
import com.wafitz.pixelspacebase.items.quest.HardLightEmitter;
import com.wafitz.pixelspacebase.items.quest.Lazer;
import com.wafitz.pixelspacebase.items.quest.ScrewDriver;
import com.wafitz.pixelspacebase.items.quest.SpareBaseParts;
import com.wafitz.pixelspacebase.items.quest.XenoSkull;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.weapon.melee.EclipseSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.PhotonMaul;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonCleaver;
import com.wafitz.pixelspacebase.levels.CompactorLevel;
import com.wafitz.pixelspacebase.scenes.PixelScene;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.ui.RedButton;
import com.wafitz.pixelspacebase.ui.ScriptPane;
import com.wafitz.pixelspacebase.ui.Window;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.wafitz.pixelspacebase.windows.WndTextInput;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class DeveloperTools {
    public static final boolean ENABLED = true;
    private static volatile boolean invulnerable;

    public static boolean god() { return invulnerable; }
    public static void toggle() { invulnerable = !invulnerable; }
    public static String toggleLabel() { return "God Mode " + (god() ? "ON" : "OFF"); }

    private static SharedPreferences prefs() {
        return Game.instance.getSharedPreferences("playtest", 0);
    }

    private static int slot() { return prefs().getInt("active", 0); }

    // Keep saved names restricted to the game's item registry.
    static Map<String, Class<?>[]> catalog() {
        Generator.Category[] tiers = Generator.wepTiers;
        Map<String, Class<?>[]> groups = new LinkedHashMap<>();
        groups.put("Supplies", new Class<?>[]{TorchBattery.class, Powercell.class, PhaseRifle.class});
        groups.put("Hunter scanners", new Class<?>[]{HunterItemScanner.class, HunterTrapScanner.class,
                BiologicalDetector.class});
        for (int i = 0; i < tiers.length; i++)
            groups.put("Weapons " + (i + 1), tiers[i].classes);
        for (Generator.Category category : Generator.Category.values()) {
            if (Arrays.asList(tiers).contains(category)) continue;
            if (category.classes.length == 0) continue;
            groups.put(category.name().replace('_', ' ')
                    .toLowerCase(Locale.US), category.classes);
        }
        groups.put("Workshop", new Class<?>[]{Torch.class, SynthesizedFood.class, PortableRender.class,
                OrdnanceKit.class, UtilityKit.class, PlasmidKit.class, BlasterHolster.class, Bomb.class,
                DroneController.class, WeaponTuner.class, Clone.class, EnhancementChip.class});
        groups.put("Special weapons", new Class<?>[]{EclipseSaber.class, UltonCleaver.class, PhotonMaul.class,
                LoaderArm.class, HoverPodBlaster.class});
        groups.put("Special armor", new Class<?>[]{PrisonJumpsuit.class, PowerSuit.class, SpaceWizard.class,
                DM3000Armor.class, Eldridge.class});
        groups.put("Other supplies", new Class<?>[]{ArmorKit.class, MedigelContainer.class,
                MedigelDroplet.class, PetCarrier.class, QuantumChest.class, TrainingManual.class,
                WeakForcefield.class, AlienPod.class, ChargrilledMeat.class, FrozenCarpaccio.class,
                TimeFolder.TimeBattery.class, HoloPad.HoloBattery.class});
        groups.put("Quest items", new Class<?>[]{CeremonialCandle.class, DroneParts.class, Embers.class,
                HardLightEmitter.class, Lazer.class, ScrewDriver.class, SpareBaseParts.class, XenoSkull.class,
                EscapePodOverride.class, CompactorLevel.Junk.class});
        groups.put("Keys", new Class<?>[]{IronKey.class, GoldenKey.class, SecurityKey.class,
                MasterKeycard.class});
        return groups;
    }

    static class Entry {
        final Class<?> type;
        int count = 1;
        int upgrades;

        Entry(Class<?> type) { this.type = type; }

        // Randomized item appearances are only initialized when a run starts.
        List<String> controls() {
            List<String> labels = new ArrayList<>();
            if (Plasmid.class.isAssignableFrom(type) || Upgrade.class.isAssignableFrom(type)) {
                labels.add("Quantity");
            } else if (Module.class.isAssignableFrom(type)) {
                labels.add("Upgrade level");
            } else {
                Item item = create();
                if (canStack(item)) labels.add("Quantity");
                if (item.isUpgradable()) labels.add("Upgrade level");
            }
            return labels;
        }

        private Item create() {
            try {
                return (Item) type.newInstance();
            } catch (InstantiationException | IllegalAccessException e) {
                throw new IllegalStateException(type.getName(), e);
            }
        }

        Item prepare() {
            Item item = create();
            if (item.stackable) item.quantity(count);
            if (item.isUpgradable() && upgrades > 0) item.upgrade(upgrades);
            if (item instanceof Blaster) ((Blaster) item).curCharges = ((Blaster) item).maxCharges;
            if (item instanceof EquippableModule) PlaytestCharge.fill((EquippableModule) item);
            return item.identify();
        }

        boolean setQuantity(String value) {
            if (!value.matches("[0-9]{1,6}")) return false;
            int amount = Integer.parseInt(value);
            if (amount == 0) return false;
            count = amount;
            return true;
        }

        String label() {
            String name = type.getSimpleName().equals("Device")
                    ? type.getEnclosingClass().getSimpleName() : type.getSimpleName();
            return name + (count > 1 ? " x" + count : "") + (upgrades > 0 ? " +" + upgrades : "");
        }
    }

    private static List<Entry> load() {
        List<Entry> entries = new ArrayList<>();
        if (slot() == 0) return entries;
        Map<String, Class<?>> types = new LinkedHashMap<>();
        for (Class<?>[] group : catalog().values())
            for (Class<?> type : group) types.put(type.getName(), type);
        for (String row : prefs().getString("slot" + slot(), "").split(";")) {
            String[] fields = row.split(",");
            if (fields.length != 3 || !types.containsKey(fields[0])) continue;
            Entry entry = new Entry(types.get(fields[0]));
            entry.count = Integer.parseInt(fields[1]);
            entry.upgrades = Integer.parseInt(fields[2]);
            entries.add(entry);
        }
        return entries;
    }

    private static void save(List<Entry> entries) {
        StringBuilder data = new StringBuilder();
        for (Entry entry : entries)
            data.append(entry.type.getName()).append(',').append(entry.count)
                    .append(',').append(entry.upgrades).append(';');
        prefs().edit().putString("slot" + slot(), data.toString()).apply();
    }

    public static void equip(Hero hero) {
        if (Game.instance == null) return;
        for (Entry entry : load()) {
            Item item = entry.prepare();
            if (item instanceof Parts) {
                SpacebaseRun.parts += item.quantity();
                continue;
            }
            if (item instanceof Key) {
                // A new run starts on deck 1. Keys live in deck counters.
                int[] keys = item instanceof IronKey ? hero.belongings.ironKeys : hero.belongings.specialKeys;
                keys[1] += item.quantity();
                continue;
            }
            if (!item.collect(hero.belongings.backpack)) break;
            if (item instanceof EquippableModule)
                Generator.removeEquippableModule((EquippableModule) item);
        }
    }

    private interface Choice { void select(int i); }

    private static void menu(String title, String hint, String[] labels, Choice choice, Runnable back) {
        Game.scene().add(new WndOptions(title, hint, labels) {
            @Override protected void onSelect(int index) { choice.select(index); }
            @Override public void onBackPressed() {
                hide();
                if (back != null) back.run();
            }
        });
    }

    private static void browse(String title, List<String> names, int start, Choice choice) {
        int end = Math.min(start + 4, names.size());
        List<String> page = new ArrayList<>(names.subList(start, end));
        if (names.size() > 4) page.add(end == names.size() ? "First page" : "Next page");
        page.add("Done");
        menu(title, (start + 1) + "-" + end + " of " + names.size(), page.toArray(new String[0]), i -> {
            if (i == page.size() - 1) show();
            else if (start + i == end) browse(title, names, end % names.size(), choice);
            else choice.select(start + i);
        }, DeveloperTools::show);
    }

    public static void show() {
        List<Entry> entries = load();
        List<String> options = new ArrayList<>(Arrays.asList(toggleLabel(),
                slot() == 0 ? "Loadout OFF" : "Preset " + slot()));
        if (slot() != 0) {
            options.add("Item grid");
            if (!entries.isEmpty()) options.add("Edit / remove (" + entries.size() + ")");
        }
        options.add("Done");
        menu("Developer Tools", "Presets auto-save. Extras apply to new runs only.",
                options.toArray(new String[0]), i -> {
            if (i == options.size() - 1) return;
            if (i == 0) {
                toggle();
                show();
            } else if (i == 1) {
                menu("Starting items", "Choose a preset to use and edit.",
                        new String[]{"Off", "Preset 1", "Preset 2", "Preset 3"}, n -> {
                    prefs().edit().putInt("active", n).apply();
                    show();
                }, DeveloperTools::show);
            } else if (i == 2) {
                Game.scene().add(new LoadoutGrid(entries));
            } else {
                List<String> labels = new ArrayList<>();
                for (Entry entry : entries) labels.add(entry.label());
                browse("Edit item", labels, 0, n -> edit(entries, entries.get(n)));
            }
        }, null);
    }

    private static boolean canStack(Item item) {
        // Droplets cap their quantity at one, even though they advertise stacking.
        return item.stackable && !(item instanceof MedigelDroplet);
    }

    private static Entry stack(List<Entry> entries, Item item) {
        if (canStack(item)) {
            for (Entry entry : entries)
                if (entry.type == item.getClass()) return entry;
        }
        return null;
    }

    static boolean addOne(List<Entry> entries, Item item) {
        Entry existing = stack(entries, item);
        if (existing != null) {
            existing.count++;
            return true;
        }
        if (entries.size() >= Belongings.BACKPACK_SIZE - 1) return false;
        entries.add(new Entry(item.getClass()));
        return true;
    }

    private static void quantity(Entry entry, Runnable done) {
        Game.scene().add(new WndTextInput("Quantity (1-999999)", "", false, "Set", "Cancel") {
            @Override protected int inputType() { return InputType.TYPE_CLASS_NUMBER; }

            @Override protected void onSelect(boolean positive) {
                if (positive && !entry.setQuantity(getText())) quantity(entry, done);
                else done.run();
            }

            @Override public void onBackPressed() {
                hide();
                done.run();
            }
        });
    }

    private static class LoadoutGrid extends Window {
        private static final int CELL = 40;
        private static final int BIN = 14;
        private final List<Tile> tiles = new ArrayList<>();
        private final RenderedText hint = PixelScene.renderText(6);

        static {
            // The start screen can open before the first run assigns item sprites.
            if (SpacebaseRun.hero == null) {
                Upgrade.initLabels();
                Plasmid.initColors();
                Module.initGems();
            }
        }

        LoadoutGrid(List<Entry> entries) {
            int columns = Math.min(6, (PixelScene.uiCamera.width - 22) / CELL);
            resize(columns * CELL + 2, Math.min(224, PixelScene.uiCamera.height - 20));
            RedButton done = new RedButton("Done") {
                @Override protected void onClick() { LoadoutGrid.this.onBackPressed(); }
            };
            done.setRect(width - 32, 0, 32, 18);
            add(done);
            hint.x = 1;
            hint.y = 5;
            setHint("Tap to add. Tap count to set quantity.");
            add(hint);

            ScriptPane grid = new ScriptPane(new Component()) {
                @Override public void onClick(float x, float y) {
                    if (x < 0 || y < 0 || x >= columns * CELL) return;
                    int index = (int) y / CELL * columns + (int) x / CELL;
                    if (index >= tiles.size()) return;
                    Tile tile = tiles.get(index);
                    boolean header = tile.selection.visible && y % CELL < BIN;
                    Entry entry = header ? stack(entries, tile.item) : null;
                    if (header && x % CELL >= CELL - BIN) {
                        entries.removeIf(e -> e.type == tile.item.getClass());
                    } else if (entry != null) {
                        quantity(entry, () -> {
                            save(entries);
                            tile.refresh(entries);
                        });
                        return;
                    } else if (!addOne(entries, tile.item)) {
                        setHint("Preset full. Clear an item first.");
                        return;
                    }
                    save(entries);
                    tile.refresh(entries);
                    setHint(tile.item.trueName() + (canStack(tile.item) ? " - tap count to edit" : ""));
                }
            };
            for (Class<?>[] group : catalog().values()) {
                for (Class<?> type : group) {
                    int x = tiles.size() % columns * CELL;
                    int y = tiles.size() / columns * CELL;
                    Tile tile = new Tile(new Entry(type).create(), x, y);
                    tile.refresh(entries);
                    tiles.add(tile);
                    grid.content().add(tile);
                }
            }
            grid.content().setSize(width, (tiles.size() + columns - 1) / columns * CELL);
            add(grid);
            grid.setRect(0, 20, width, height - 20);
        }

        private void setHint(String text) {
            hint.text(text);
            hint.scale.set(1f / PixelScene.defaultZoom);
            if (hint.width() > width - 36) hint.scale.scale((width - 36) / hint.width());
        }

        @Override public void onBackPressed() {
            hide();
            DeveloperTools.show();
        }

        private static class Tile extends Group {
            final Item item;
            final Group selection = new Group();
            final BitmapText count = new BitmapText(PixelScene.pixelFont);

            Tile(Item item, int x, int y) {
                this.item = item;
                ColorBlock bg = new ColorBlock(CELL - 1, CELL - 1, 0x9953564D);
                bg.x = x;
                bg.y = y;
                add(bg);
                ItemSprite icon = ItemSprite.forShop(item);
                icon.x = x + 11;
                icon.y = y + 8;
                add(icon);

                String text = item.trueName();
                RenderedText name = PixelScene.renderText(text, 6);
                int mid = text.length() / 2;
                int split = text.lastIndexOf(' ', mid);
                int next = text.indexOf(' ', mid);
                if (next >= 0 && (split < 0 || next - mid < mid - split)) split = next;
                if (name.width() > CELL && split > 0) {
                    name.text(text.substring(0, split));
                    caption(name, x, y + 27);
                    caption(PixelScene.renderText(text.substring(split + 1), 6), x, y + 34);
                } else {
                    caption(name, x, y + 31);
                }

                add(selection);
                count.x = x + 2;
                count.y = y + 2;
                count.hardlight(TITLE_COLOR);
                selection.add(count);
                // Pixel bin with a lid, handle and two slats.
                int left = x + CELL - 12;
                int coral = 0xFFFF897A;
                binPart(left + 3, y + 2, 3, 1, coral);
                binPart(left, y + 3, 9, 1, coral);
                binPart(left + 1, y + 5, 7, 7, coral);
                binPart(left + 3, y + 6, 1, 5, 0xFF532C27);
                binPart(left + 5, y + 6, 1, 5, 0xFF532C27);
            }

            private void caption(RenderedText name, int x, int centerY) {
                if (name.width() > CELL - 3) name.scale.scale((CELL - 3) / name.width());
                name.x = x + (CELL - 1 - name.width()) / 2;
                name.y = centerY - name.height() / 2;
                add(name);
            }

            private void binPart(int x, int y, int w, int h, int color) {
                ColorBlock part = new ColorBlock(w, h, color);
                part.x = x;
                part.y = y;
                selection.add(part);
            }

            void refresh(List<Entry> entries) {
                int total = 0;
                for (Entry entry : entries)
                    if (entry.type == item.getClass()) total += entry.count;
                selection.visible = total > 0;
                count.text(String.valueOf(total));
                count.measure();
                count.scale.set(1f);
                if (count.width() > CELL - BIN - 2) count.scale.set((CELL - BIN - 2) / count.width());
            }
        }
    }

    private static void edit(List<Entry> entries, Entry entry) {
        boolean existing = entries.contains(entry);
        List<String> labels = entry.controls();
        if (labels.contains("Quantity")) labels.add(1, "Custom quantity");
        labels.add("Save");
        if (existing) labels.add("Remove");
        labels.add("Cancel");
        menu(entry.label(), "Added to normal class gear.", labels.toArray(new String[0]), i -> {
            String action = labels.get(i);
            if (action.equals("Custom quantity")) {
                quantity(entry, () -> edit(entries, entry));
                return;
            }
            if (action.equals("Quantity") || action.equals("Upgrade level")) {
                boolean quantity = action.equals("Quantity");
                String[] values = quantity ? new String[]{"1","2","3","5","10","20"}
                        : new String[]{"0","1","2","3","5","10"};
                menu(action, entry.label(), values, n -> {
                    if (quantity) entry.count = Integer.parseInt(values[n]);
                    else entry.upgrades = Integer.parseInt(values[n]);
                    edit(entries, entry);
                }, () -> edit(entries, entry));
                return;
            }
            if (action.equals("Remove")) entries.remove(entry);
            if (action.equals("Save") && !existing) entries.add(entry);
            if (!action.equals("Cancel")) save(entries);
            show();
        }, DeveloperTools::show);
    }
}
