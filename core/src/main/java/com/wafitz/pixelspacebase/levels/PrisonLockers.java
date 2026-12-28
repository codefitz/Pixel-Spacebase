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
import com.wafitz.pixelspacebase.ui.QuickSlotButton;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

// Keep the evidence off the floor so fire, explosions and the arena swap can't destroy it.
public class PrisonLockers implements Bundlable {
    private KindOfWeapon weapon;
    private Armor armor;
    private EquipableItem first, second;
    private final ArrayList<Item> pack = new ArrayList<>();
    private int[] slots;

    void confiscate(Hero hero) {
        Belongings b = hero.belongings;
        weapon = b.weapon;
        armor = b.armor;
        first = b.misc1;
        second = b.misc2;
        pack.addAll(b.backpack.items);
        ArrayList<Item> contents = contents();
        slots = new int[contents.size()];
        for (int i = 0; i < slots.length; i++) slots[i] = SpacebaseRun.quickslot.getSlot(contents.get(i));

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
        Belongings b = hero.belongings;
        ArrayList<Item> items = contents();
        if (gear) {
            if (armor != null && b.armor instanceof PrisonJumpsuit) b.armor.forceUnequip(hero);
            if (armor != null && b.armor == null) (b.armor = armor).activate(hero);
            else collect(hero, armor);
            if (weapon != null && b.weapon == null) (b.weapon = weapon).activate(hero);
            else collect(hero, weapon);
            if (first != null && b.misc1 == null) restoreModule(hero, b.misc1 = first);
            else collect(hero, first);
            if (second != null && b.misc2 == null) restoreModule(hero, b.misc2 = second);
            else collect(hero, second);
            weapon = null;
            armor = null;
            first = second = null;
        } else {
            for (Item item : pack) collect(hero, item);
            pack.clear();
        }
        for (int i = gear ? 0 : 4; i < (gear ? 4 : items.size()) && i < slots.length; i++) {
            int slot = slots[i];
            Item item = items.get(i);
            if (slot >= 0 && item != null && SpacebaseRun.quickslot.getItem(slot) == null
                    && (item.isEquipped(hero) || b.backpack.contains(item))) {
                SpacebaseRun.quickslot.setSlot(slot, item);
            }
        }
        refresh(hero);
    }

    private void collect(Hero hero, Item item) {
        if (item != null && !item.collect(hero.belongings.backpack)) SpacebaseRun.level.drop(item, hero.pos);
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
        b.put("slots", slots);
    }

    @Override public void restoreFromBundle(Bundle b) {
        weapon = (KindOfWeapon) b.get("weapon");
        armor = (Armor) b.get("armor");
        first = (EquipableItem) b.get("first");
        second = (EquipableItem) b.get("second");
        for (Bundlable item : b.getCollection("pack")) pack.add((Item) item);
        slots = b.getIntArray("slots");
    }
}
