package com.wafitz.pixelspacebase;

import android.content.SharedPreferences;

import com.wafitz.pixelspacebase.actors.hero.Belongings;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.Powercell;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.equippablemodules.EquippableModule;
import com.wafitz.pixelspacebase.items.equippablemodules.PlaytestCharge;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.noosa.Game;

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
        groups.put("Supplies", new Class<?>[]{TorchBattery.class, Powercell.class});
        for (int i = 0; i < tiers.length; i++)
            groups.put("Weapons " + (i + 1), tiers[i].classes);
        for (Generator.Category category : Generator.Category.values()) {
            if (Arrays.asList(tiers).contains(category)) continue;
            if (category.classes.length == 0) continue;
            groups.put(category.name().replace('_', ' ')
                    .toLowerCase(Locale.US), category.classes);
        }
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
                if (item.stackable) labels.add("Quantity");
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
            options.add("Add item");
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
                if (entries.size() >= Belongings.BACKPACK_SIZE - 1) {
                    menu("Preset full", "One slot is reserved for class gear.",
                            new String[]{"OK"}, n -> show(), DeveloperTools::show);
                    return;
                }
                Map<String, Class<?>[]> groups = catalog();
                List<String> names = new ArrayList<>(groups.keySet());
                browse("Add item", names, 0, n -> {
                    String group = names.get(n);
                    Class<?>[] types = groups.get(group);
                    List<String> labels = new ArrayList<>();
                    for (Class<?> type : types) labels.add(new Entry(type).label());
                    browse(group, labels, 0, k -> edit(entries, new Entry(types[k])));
                });
            } else {
                List<String> labels = new ArrayList<>();
                for (Entry entry : entries) labels.add(entry.label());
                browse("Edit item", labels, 0, n -> edit(entries, entries.get(n)));
            }
        }, null);
    }

    private static void edit(List<Entry> entries, Entry entry) {
        boolean existing = entries.contains(entry);
        List<String> labels = entry.controls();
        labels.add("Save");
        if (existing) labels.add("Remove");
        labels.add("Cancel");
        menu(entry.label(), "Added to normal class gear.", labels.toArray(new String[0]), i -> {
            String action = labels.get(i);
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
