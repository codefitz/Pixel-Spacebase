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
package com.wafitz.pixelspacebase.items.containers;

import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.windows.WndContainer;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Iterator;

public class Container extends Item implements Iterable<Item> {

    private static final String AC_OPEN = "OPEN";

    {
        image = 11;

        defaultAction = AC_OPEN;

        unique = true;
    }

    public Char owner;

    public ArrayList<Item> items = new ArrayList<>();

    public int size = 1;

    @Override
    public void execute(Hero hero, String action) {

        super.execute(hero, action);

        if (action.equals(AC_OPEN)) {

            GameScene.show(new WndContainer(this, null, WndContainer.Mode.ALL, null));

        }
    }

    @Override
    public boolean collect(Container container) {

        for (Item item : container.items.toArray(new Item[0])) {
            if (grab(item)) {
                item.detachAll(container);
                if (!item.collect(this))
                    item.collect(container);
            }
        }

        if (super.collect(container)) {

            owner = container.owner;

            Badges.validateAllContainersMade(this);

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onDetach() {
        this.owner = null;
        for (Item item : items)
            SpacebaseRun.quickslot.clearItem(item);
        updateQuickslot();
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    public void clear() {
        items.clear();
    }

    private static final String ITEMS = "inventory";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(ITEMS, items);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        for (Bundlable item : bundle.getCollection(ITEMS)) {
            if (item != null) ((Item) item).collect(this);
        }
    }

    public boolean contains(Item item) {
        for (Item i : items) {
            if (i == item) {
                return true;
            } else if (i instanceof Container && ((Container) i).contains(item)) {
                return true;
            }
        }
        return false;
    }

    public boolean grab(Item item) {
        return false;
    }

    /** Move newly revealed items without detaching it or losing its quickslot. */
    public void sortIntoKit(Class<? extends Container> type) {
        Container kit = null;
        ArrayList<Item> carried = new ArrayList<>();
        for (Item item : this) {
            carried.add(item);
            if (kit == null && type.isInstance(item)) kit = (Container) item;
        }
        if (kit == null) return;
        for (Item item : carried) {
            if (!kit.grab(item) || kit.contains(item)) continue;
            Item merge = null;
            if (item.stackable) {
                for (Item stored : kit.items) {
                    if (item.isSimilar(stored)) { merge = stored; break; }
                }
            }
            if (merge == null && kit.items.size() >= kit.size) continue;
            Container source = containerHolding(item);
            if (source == null) continue;
            int slot = SpacebaseRun.quickslot.getSlot(item);
            source.items.remove(item);
            if (item.collect(kit)) {
                if (slot >= 0 && merge != null) SpacebaseRun.quickslot.setSlot(slot, merge);
            } else {
                source.items.add(item);
            }
        }
    }

    private Container containerHolding(Item item) {
        if (items.contains(item)) return this;
        for (Item stored : items) {
            if (stored instanceof Container) {
                Container source = ((Container) stored).containerHolding(item);
                if (source != null) return source;
            }
        }
        return null;
    }

    @Override
    public Iterator<Item> iterator() {
        return new ItemIterator();
    }

    private class ItemIterator implements Iterator<Item> {

        private int index = 0;
        private Iterator<Item> nested = null;

        @Override
        public boolean hasNext() {
            if (nested != null) {
                return nested.hasNext() || index < items.size();
            } else {
                return index < items.size();
            }
        }

        @Override
        public Item next() {
            if (nested != null && nested.hasNext()) {

                return nested.next();

            } else {

                nested = null;

                Item item = items.get(index++);
                if (item instanceof Container) {
                    nested = ((Container) item).iterator();
                }

                return item;
            }
        }

        @Override
        public void remove() {
            if (nested != null) {
                nested.remove();
            } else {
                items.remove(index);
            }
        }
    }
}
