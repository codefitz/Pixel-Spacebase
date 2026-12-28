/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015  Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2016 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.wafitz.pixelspacebase.actors.hero;

import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.items.EquipableItem;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.MedigelContainer;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.containers.OrdnanceKit;
import com.wafitz.pixelspacebase.items.keys.IronKey;
import com.wafitz.pixelspacebase.items.keys.Key;
import com.wafitz.pixelspacebase.items.upgrades.RepairUpgrade;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.mines.AlienEgg;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Iterator;

public class Belongings implements Iterable<Item> {

    public static final int BACKPACK_SIZE = 19;

    private Hero owner;

    public Container backpack;

    public KindOfWeapon weapon = null;
    public Armor armor = null;
    public EquipableItem misc1 = null;
    public EquipableItem misc2 = null;

    public int[] ironKeys = new int[26];
    public int[] specialKeys = new int[26]; //golden or boss keys

    Belongings(Hero owner) {
        this.owner = owner;

        backpack = new Container() {{
            name = Messages.get(Container.class, "name");
            image = ItemSpriteSheet.SEALED_STORAGE;
            size = BACKPACK_SIZE;
        }};
        backpack.owner = owner;
    }

    private static final String WEAPON = "weapon";
    private static final String ARMOR = "armor";
    private static final String MISC1 = "misc1";
    private static final String MISC2 = "misc2";

    private static final String IRON_KEYS = "ironKeys";
    private static final String SPECIAL_KEYS = "specialKeys";

    public void storeInBundle(Bundle bundle) {

        backpack.storeInBundle(bundle);

        bundle.put(WEAPON, weapon);
        bundle.put(ARMOR, armor);
        bundle.put(MISC1, misc1);
        bundle.put(MISC2, misc2);

        bundle.put(IRON_KEYS, ironKeys);
        bundle.put(SPECIAL_KEYS, specialKeys);
    }

    public void restoreFromBundle(Bundle bundle) {

        if (bundle.contains(IRON_KEYS)) ironKeys = bundle.getIntArray(IRON_KEYS);
        if (bundle.contains(SPECIAL_KEYS)) specialKeys = bundle.getIntArray(SPECIAL_KEYS);

        backpack.clear();
        backpack.restoreFromBundle(bundle);

        // Older saves stored black goo in ordnance. Preserve the stack even if the pack is full.
        for (Item item : backpack.items.toArray(new Item[0])) {
            if (item instanceof OrdnanceKit) {
                Container kit = (Container) item;
                for (Item stored : kit.items.toArray(new Item[0])) {
                    if (stored instanceof AlienEgg.Device) {
                        kit.items.remove(stored);
                        backpack.items.add(stored);
                    }
                }
            }
        }

        //removing keys, from pre-0.4.1 saves
        for (Item item : backpack.items.toArray(new Item[0])) {
            if (item instanceof Key) {
                item.detachAll(backpack);
                if (item instanceof IronKey)
                    ironKeys[((Key) item).depth] += item.quantity();
                else
                    specialKeys[((Key) item).depth] += item.quantity();
            }
        }

        if (bundle.get(WEAPON) instanceof Blaster) {
            //handles the case of an equipped blaster from pre-0.3.0
            Blaster item = (Blaster) bundle.get(WEAPON);
            //try to add the blaster to inventory
            if (!item.collect(backpack)) {
                //if it's too full, shove it in anyway
                backpack.items.add(item);
            }
        } else {
            weapon = (KindOfWeapon) bundle.get(WEAPON);
            if (weapon != null) {
                weapon.activate(owner);
            }
        }

        armor = (Armor) bundle.get(ARMOR);
        if (armor != null) {
            armor.activate(owner);
        }

        misc1 = restoreMisc((Item) bundle.get(MISC1));
        misc2 = restoreMisc((Item) bundle.get(MISC2));
    }

    private EquipableItem restoreMisc(Item item) {
        // Preserve previously equipped containers even when the backpack is full.
        if (item instanceof MedigelContainer) {
            backpack.items.add(item);
            return null;
        }
        EquipableItem equipment = (EquipableItem) item;
        if (equipment != null) equipment.activate(owner);
        return equipment;
    }

    @SuppressWarnings("unchecked")
    public <T extends Item> T getItem(Class<T> itemClass) {

        for (Item item : this) {
            if (itemClass.isInstance(item)) {
                return (T) item;
            }
        }

        return null;
    }

    public void identify() {
        java.util.ArrayList<Item> carried = new java.util.ArrayList<>();
        for (Item item : this) carried.add(item);
        // Identification can now move revealed grenades between containers.
        for (Item item : carried) {
            item.identify();
        }
    }

    public void observe() {
        if (weapon != null) {
            weapon.identify();
            Badges.validateItemLevelAquired(weapon);
        }
        if (armor != null) {
            armor.identify();
            Badges.validateItemLevelAquired(armor);
        }
        if (misc1 != null) {
            misc1.identify();
            Badges.validateItemLevelAquired(misc1);
        }
        if (misc2 != null) {
            misc2.identify();
            Badges.validateItemLevelAquired(misc2);
        }
        for (Item item : backpack) {
            item.malfunctioningKnown = true;
        }
    }

    public void fixEquipped() {
        RepairUpgrade.fix(owner, armor, weapon, misc1, misc2);
    }

    public Item randomUnequipped() {
        return Random.element(backpack.items);
    }

    void resurrect(int depth) {

        for (Item item : backpack.items.toArray(new Item[0])) {
            if (item instanceof Key) {
                if (((Key) item).depth == depth) {
                    item.detachAll(backpack);
                }
            } else if (item.unique) {
                item.detachAll(backpack);
                //you keep the bag itself, not its contents.
                if (item instanceof Container) {
                    ((Container) item).clear();
                }
                item.collect();
            } else if (!item.isEquipped(owner)) {
                item.detachAll(backpack);
            }
        }

        if (weapon != null) {
            weapon.malfunctioning = false;
            weapon.activate(owner);
        }

        if (armor != null) {
            armor.malfunctioning = false;
            armor.activate(owner);
        }

        if (misc1 != null) {
            misc1.malfunctioning = false;
            misc1.activate(owner);
        }
        if (misc2 != null) {
            misc2.malfunctioning = false;
            misc2.activate(owner);
        }
    }

    public int charge(float charge) {

        int count = 0;

        for (Blaster.Charger charger : owner.buffs(Blaster.Charger.class)) {
            charger.gainCharge(charge);
        }

        return count;
    }

    @Override
    public Iterator<Item> iterator() {
        return new ItemIterator();
    }

    private class ItemIterator implements Iterator<Item> {

        private int index = 0;

        private Iterator<Item> backpackIterator = backpack.iterator();

        private Item[] equipped = {weapon, armor, misc1, misc2};
        private int backpackIndex = equipped.length;

        @Override
        public boolean hasNext() {

            for (int i = index; i < backpackIndex; i++) {
                if (equipped[i] != null) {
                    return true;
                }
            }

            return backpackIterator.hasNext();
        }

        @Override
        public Item next() {

            while (index < backpackIndex) {
                Item item = equipped[index++];
                if (item != null) {
                    return item;
                }
            }

            return backpackIterator.next();
        }

        @Override
        public void remove() {
            switch (index) {
                case 0:
                    equipped[0] = weapon = null;
                    break;
                case 1:
                    equipped[1] = armor = null;
                    break;
                case 2:
                    equipped[2] = misc1 = null;
                    break;
                case 3:
                    equipped[3] = misc2 = null;
                    break;
                default:
                    backpackIterator.remove();
            }
        }
    }
}
