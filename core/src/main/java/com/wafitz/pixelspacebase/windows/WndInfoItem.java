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
package com.wafitz.pixelspacebase.windows;

import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.wafitz.pixelspacebase.ui.EvaLockerTile;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.PixelScene;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.ui.ItemSlot;
import com.wafitz.pixelspacebase.ui.RenderedTextMultiline;
import com.wafitz.pixelspacebase.ui.Window;

public class WndInfoItem extends Window {

    private static final float GAP = 2;

    private static final int WIDTH_P = 120;
    private static final int WIDTH_L = 144;

    public WndInfoItem(Heap heap) {

        super();

        if (heap.type == Heap.Type.HEAP || heap.type == Heap.Type.TO_MAKE) {

            Item item = heap.peek();

            int color = TITLE_COLOR;
            if (item.levelKnown && item.level() > 0) {
                color = ItemSlot.UPGRADED;
            } else if (item.levelKnown && item.level() < 0) {
                color = ItemSlot.DEGRADED;
            }
            String info = item.info();
            if (item instanceof SpaceSuit) {
                for (CustomTileVisual tile : SpacebaseRun.level.customTiles) {
                    if (tile instanceof EvaLockerTile && ((EvaLockerTile) tile).isMountAt(heap.pos)) {
                        info = Messages.get(tile, "working") + "\n\n" + info;
                        break;
                    }
                }
            }
            fillFields(item.image(), item.glowing(), color, item.toString(), info);

        } else {

            fillFields(heap.image(), heap.glowing(), TITLE_COLOR, heap.toString(), heap.info());

        }
    }

    WndInfoItem(Item item) {

        super();

        int color = TITLE_COLOR;
        if (item.levelKnown && item.level() > 0) {
            color = ItemSlot.UPGRADED;
        } else if (item.levelKnown && item.level() < 0) {
            color = ItemSlot.DEGRADED;
        }

        fillFields(item.image(), item.glowing(), color, item.toString(), item.info());
    }

    private void fillFields(int image, ItemSprite.Glowing glowing, int titleColor, String title, String info) {

        int width = PixelSpacebase.landscape() ? WIDTH_L : WIDTH_P;

        IconTitle titlebar = new IconTitle();
        titlebar.icon(new ItemSprite(image, glowing));
        titlebar.label(Messages.titleCase(title), titleColor);
        titlebar.setRect(0, 0, width, 0);
        add(titlebar);

        RenderedTextMultiline txtInfo = PixelScene.renderMultiline(info, 6);
        txtInfo.maxWidth(width);
        txtInfo.setPos(titlebar.left(), titlebar.bottom() + GAP);
        add(txtInfo);

        resize(width, (int) (txtInfo.top() + txtInfo.height()));
    }
}
