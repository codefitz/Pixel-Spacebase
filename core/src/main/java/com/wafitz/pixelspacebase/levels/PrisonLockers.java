package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Belongings;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.EquipableItem;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.armor.PrisonJumpsuit;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.modules.PowerModule;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.ui.QuickSlotButton;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import static com.wafitz.pixelspacebase.levels.DetentionBlock.*;

// Draw the items separately from ordinary loot so fire and explosions cannot destroy them.
public class PrisonLockers implements Bundlable {
    private KindOfWeapon weapon;
    private Armor armor;
    private EquipableItem first, second;
    private final ArrayList<Item> pack = new ArrayList<>();
    private final HashMap<Item, Integer> slots = new HashMap<>();
    private final HashMap<Item, Integer> cells = new HashMap<>();
    private final HashMap<Item, ItemSprite> icons = new HashMap<>();

    private void spread(int[] saved) {
        if (weapon != null) cells.put(weapon, GEAR - 32 - 2);
        if (armor != null) cells.put(armor, GEAR + 32 + 1);
        if (first != null) cells.put(first, GEAR + 32 - 2);
        if (second != null) cells.put(second, GEAR - 32 + 1);
        for (int i = 0; i < pack.size(); i++) {
            // A stride coprime to 30 visits every tile in the 6x5 room before stacking.
            int tile = (14 + i * 13) % 30;
            cells.put(pack.get(i), saved == null ? PACK + (tile % 6 - 2) + (tile / 6 - 2) * 32 : saved[i]);
        }
    }

    void showItems(Group visuals) {
        icons.clear();
        HashSet<Integer> occupied = new HashSet<>();
        for (Item item : contents()) {
            Integer cell = cells.get(item);
            if (cell == null) continue;
            ItemSprite icon = new ItemSprite(item) {
                @Override public void update() {
                    super.update();
                    visible = SpacebaseRun.level.visited[cell] || SpacebaseRun.visible[cell];
                }
            };
            icon.place(cell);
            if (!occupied.add(cell)) {
                icon.x += 2;
                icon.y -= 2;
            }
            icons.put(item, icon);
            visuals.add(icon);
        }
    }

    void confiscate(Hero hero) {
        Belongings b = hero.belongings;
        weapon = b.weapon;
        armor = b.armor;
        first = b.misc1;
        second = b.misc2;
        pack.addAll(b.backpack.items);
        for (Item item : contents()) slots.put(item, SpacebaseRun.quickslot.getSlot(item));
        spread(null);

        if (weapon != null) weapon.unequipForConfiscation(hero);
        if (armor != null) armor.forceUnequip(hero);
        if (first != null) first.confiscateModule(hero);
        if (second != null) second.confiscateModule(hero);
        for (Item item : pack) item.detachAll(b.backpack);
        b.armor = new PrisonJumpsuit();
        b.armor.identify();
        refresh(hero);
    }

    private void restoreModule(Hero hero, EquipableItem module) {
        module.activate(hero);
        if (module instanceof PowerModule) {
            hero.HT += module.level() * 5;
            hero.HP = Math.min(hero.HP, hero.HT);
        }
    }

    private ArrayList<Item> contents() {
        ArrayList<Item> items = new ArrayList<>();
        items.add(weapon);
        items.add(armor);
        items.add(first);
        items.add(second);
        for (Item item : pack) {
            items.add(item);
            if (item instanceof Container) for (Item child : (Container) item) items.add(child);
        }
        return items;
    }

    boolean hasGear() {
        return weapon != null || armor != null || first != null || second != null;
    }

    boolean hasPack() { return !pack.isEmpty(); }

    void recover(Hero hero, boolean gear) {
        for (Item item : contents()) {
            Integer cell = cells.get(item);
            if (cell != null && gear != pack.contains(item)) recoverAt(hero, cell);
        }
    }

    boolean recoverAt(Hero hero, int cell) {
        if (!cells.containsValue(cell)) return false;
        Belongings b = hero.belongings;
        ArrayList<Item> items = contents();
        for (Item item : items) {
            if (!Integer.valueOf(cell).equals(cells.get(item))) continue;
            cells.remove(item);
            ItemSprite icon = icons.remove(item);
            if (icon != null) icon.killAndErase();
            if (item == armor) {
                if (b.armor instanceof PrisonJumpsuit) b.armor.forceUnequip(hero);
                if (b.armor == null) (b.armor = armor).activate(hero);
                else collect(hero, armor);
                armor = null;
            } else if (item == weapon) {
                if (b.weapon == null) (b.weapon = weapon).activate(hero);
                else collect(hero, weapon);
                weapon = null;
            } else if (item == first) {
                if (b.misc1 == null) restoreModule(hero, b.misc1 = first);
                else collect(hero, first);
                first = null;
            } else if (item == second) {
                if (b.misc2 == null) restoreModule(hero, b.misc2 = second);
                else collect(hero, second);
                second = null;
            } else {
                pack.remove(item);
                collect(hero, item);
            }
        }
        for (Item item : items) {
            if (item == null || !(item.isEquipped(hero) || b.backpack.contains(item))) continue;
            Integer slot = slots.remove(item);
            if (slot != null && slot >= 0 && SpacebaseRun.quickslot.getItem(slot) == null)
                SpacebaseRun.quickslot.setSlot(slot, item);
        }
        refresh(hero);
        return true;
    }

    private void collect(Hero hero, Item item) {
        if (!item.collect(hero.belongings.backpack)) SpacebaseRun.level.drop(item, hero.pos);
    }

    private void refresh(Hero hero) {
        if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
        QuickSlotButton.refresh();
    }

    @Override public void storeInBundle(Bundle b) {
        b.put("weapon", weapon);
        b.put("armor", armor);
        b.put("first", first);
        b.put("second", second);
        b.put("pack", pack);
        ArrayList<Item> items = contents();
        int[] saved = new int[items.size()];
        for (int i = 0; i < saved.length; i++) saved[i] = items.get(i) == null ? -1 : slots.get(items.get(i));
        b.put("slots", saved);
        int[] positions = new int[pack.size()];
        for (int i = 0; i < positions.length; i++) positions[i] = cells.get(pack.get(i));
        b.put("positions", positions);
    }

    @Override public void restoreFromBundle(Bundle b) {
        weapon = (KindOfWeapon) b.get("weapon");
        armor = (Armor) b.get("armor");
        first = (EquipableItem) b.get("first");
        second = (EquipableItem) b.get("second");
        for (Bundlable item : b.getCollection("pack")) pack.add((Item) item);
        int[] saved = b.getIntArray("slots");
        ArrayList<Item> items = contents();
        for (int i = 0; i < items.size(); i++) slots.put(items.get(i), saved[i]);
        spread(b.contains("positions") ? b.getIntArray("positions") : null);
    }
}
