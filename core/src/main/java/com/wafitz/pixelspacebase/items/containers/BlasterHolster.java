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

import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.PhaseRifle;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.blasters.BlasterWeapon;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;

public class BlasterHolster extends Container {

    {
        image = ItemSpriteSheet.BLASTER_HOLSTER;

        size = 12;
    }

    public static float HOLSTER_SCALE_FACTOR = 0.85f;

    @Override
    public boolean grab(Item item) {
        return item instanceof BlasterWeapon;
    }

    @Override
    public boolean collect(Container container) {
        // Moving a carried rifle into a new holster must preserve its selection and quickslot.
        for (Item item : container.items.toArray(new Item[0])) {
            if (item instanceof PhaseRifle && items.size() < size && item.collect(this)) {
                container.items.remove(item);
            }
        }
        if (super.collect(container)) {
            if (owner != null) {
                for (Item item : items) {
                    if (item instanceof Blaster) ((Blaster) item).charge(owner, HOLSTER_SCALE_FACTOR);
                }
            }
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        for (Item item : items) {
            ((BlasterWeapon) item).onDetach();
        }
    }

    @Override
    public int cost() {
        return 50;
    }

}
