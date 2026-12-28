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
package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.scenes.InterlevelScene;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.UUID;

// Keep the serialized class name so existing clones become time reversal devices.
public class Clone extends Item {

    private static final String AC_REWIND = "REWIND";
    private String deviceId = UUID.randomUUID().toString();

    {
        image = ItemSpriteSheet.TIME_REVERSAL_DEVICE;
        defaultAction = AC_REWIND;
        bones = true;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public boolean collect(Container container) {
        // During save restoration the hero is not installed yet. Keep legacy extras until landing.
        Hero hero = SpacebaseRun.hero;
        if (hero != null && container.owner == hero) {
            Clone owned = hero.belongings.getItem(Clone.class);
            if (owned != null && owned != this) {
                GLog.w(Messages.get(this, "owned"));
                return false;
            }
        }
        return super.collect(container);
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_REWIND);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        if (!AC_REWIND.equals(action)) {
            super.execute(hero, action);
        } else if (hero.isAlive() && hero.belongings.backpack.contains(this)) {
            GameScene.show(new WndOptions(name(), Messages.get(this, "confirm"),
                    Messages.get(this, "ac_rewind"), Messages.get(this, "cancel")) {
                @Override
                protected void onSelect(int index) {
                    if (index == 0) InterlevelScene.rewind(Clone.this);
                }
            });
        }
    }

    // A device fabricated during this visit is already gone after restoring the snapshot.
    public void consumeAtStart(Hero hero, Level level) {
        for (Item item : hero.belongings) {
            if (sameDevice(item)) {
                item.detachAll(hero.belongings.backpack);
                return;
            }
        }
        for (Heap heap : level.heaps.values()) {
            if (heap.items.removeIf(this::sameDevice)) {
                if (heap.isEmpty() && heap.type != Heap.Type.WORKSHOP_STORAGE) level.heaps.remove(heap.pos);
                return;
            }
        }
    }

    private boolean sameDevice(Item item) {
        return item instanceof Clone && deviceId.equals(((Clone) item).deviceId);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("deviceId", deviceId);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (bundle.contains("deviceId")) deviceId = bundle.getString("deviceId");
    }

    @Override
    public int cost() {
        return 50 * quantity;
    }
}
