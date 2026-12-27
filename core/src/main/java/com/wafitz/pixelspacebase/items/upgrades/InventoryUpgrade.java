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
package com.wafitz.pixelspacebase.items.upgrades;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.actors.buffs.Camoflage;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.windows.WndContainer;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;
import java.util.HashSet;

public abstract class InventoryUpgrade extends Upgrade {

    private String inventoryTitle = Messages.get(this, "inv_title");
    protected WndContainer.Mode mode = WndContainer.Mode.ALL;

    public static ArrayList<InventoryUpgrade> availableFor(Container backpack, Item target) {
        ArrayList<InventoryUpgrade> result = new ArrayList<>();
        HashSet<Class<?>> seen = new HashSet<>();
        for (Item item : backpack) {
            if (item instanceof InventoryUpgrade) {
                InventoryUpgrade upgrade = (InventoryUpgrade) item;
                if (upgrade.canApplyTo(target) && seen.add(upgrade.getClass())) result.add(upgrade);
            }
        }
        return result;
    }

    private boolean canApplyTo(Item target) {
        return quantity() > 0 && isKnown() && this != target && mode.accepts(target);
    }

    public void applyTo(Hero hero, Item target) {
        if (hero.belongings.backpack.contains(this) && canApplyTo(target) && beginRun(hero)) {
            itemSelector.onSelect(target);
        }
    }

    @Override
    protected void doRead() {
        if (!isKnown()) setKnown();
        GameScene.selectItem(itemSelector, mode, inventoryTitle);
    }

    protected abstract void onItemSelected(Item item);

    private static final WndContainer.Listener itemSelector = new WndContainer.Listener() {
        @Override
        public void onSelect(Item item) {
            if (item != null) {
                InventoryUpgrade upgrade = (InventoryUpgrade) curItem;
                upgrade.onItemSelected(item);
                upgrade.readAnimation();
                Sample.INSTANCE.play(Assets.SND_READ);
                Camoflage.dispel();
            } else if (!((Upgrade) curItem).ownedByCompiler) {
                curItem.collect(curUser.belongings.backpack);
            }
        }
    };
}
