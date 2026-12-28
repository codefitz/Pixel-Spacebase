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
package com.wafitz.pixelspacebase.ui;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;

public class LootIndicator extends Tag {

    private ItemSlot slot;

    private final Item station = new Item();
    private Item lastItem = null;
    private int lastQuantity = 0;

    public LootIndicator() {
        super(0x1F75CC);

        setSize(24, 24);

        visible = false;
    }

    @Override
    protected void createChildren() {
        super.createChildren();

        slot = new ItemSlot() {
            protected void onClick() {
                if (SpacebaseRun.hero.handle(SpacebaseRun.hero.pos)) {
                    SpacebaseRun.hero.next();
                }

            }
        };
        slot.showParams(true, false, false);
        add(slot);
    }

    @Override
    protected void layout() {
        super.layout();

        slot.setRect(x + 2, y + 3, width - 2, height - 6);
    }

    @Override
    public void update() {

        if (SpacebaseRun.hero.ready) {
            Heap heap = SpacebaseRun.level.heaps.get(SpacebaseRun.hero.pos);
            if (heap != null) {

                if (heap.isStation() && station.image != heap.image()) {
                    station.image = heap.image();
                    lastItem = null;
                }
                Item item = heap.isStation() ? station :
                        heap.type == Heap.Type.CHEST || heap.type == Heap.Type.WORKSHOP_STORAGE || heap.type == Heap.Type.CONFUSEDSHAPESHIFTER ? ItemSlot.CHEST :
                                heap.type == Heap.Type.LOCKED_CHEST || heap.type == Heap.Type.JAMMED_CHEST ? ItemSlot.LOCKED_CHEST :
                                        heap.type == Heap.Type.CRYSTAL_CHEST ? ItemSlot.CRYSTAL_CHEST :
                                                heap.type == Heap.Type.WORKSHOP_UPGRADE ? ItemSlot.UPGRADE_BENCH :
                                                        heap.type == Heap.Type.MAKER_BENCH ? ItemSlot.BREAKDOWN_BENCH :
                                                                heap.type == Heap.Type.CMD_TERMINAL ? ItemSlot.CMD_TERMINAL :
                                                                        heap.type == Heap.Type.EMPTY_SPACESUIT ? ItemSlot.EMPTY_SPACESUIT :
                                                                                heap.type == Heap.Type.REMAINS ? ItemSlot.REMAINS :
                                                                                        heap.peek();
                if (item != lastItem || item.quantity() != lastQuantity) {
                    lastItem = item;
                    lastQuantity = item.quantity();

                    slot.item(item);
                    flash();
                }
                visible = true;

            } else {

                lastItem = null;
                visible = false;

            }
        }

        slot.enable(visible && SpacebaseRun.hero.ready);

        super.update();
    }
}
