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
package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.Bones;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.effects.particles.ElmoParticle;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.YSprite;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.wafitz.pixelspacebase.windows.WndWorkshop;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;

import java.util.ArrayList;

public class YTrader extends MakerBot {

    {
        spriteClass = YSprite.class;
    }

    private boolean seenBefore = false;
    private static final String[] TIPS = {
            "plasma", "siren", "predator", "grub", "anomaly", "angels", "child"
    };
    private int nextTip;
    private ArrayList<Item> stock;

    public boolean stockWorkshop() {
        // An empty saved list means the player bought everything.
        if (stock != null) return false;
        stock = AlienTrader.benchGear(Bones.colonyStock());
        return true;
    }

    @Override
    public boolean interact() {
        if (YRescuer.offerReturn(this)) return false;
        sprite.turnTo(pos, SpacebaseRun.hero.pos);
        GameScene.show(new WndOptions(name, Messages.get(this, TIPS[nextTip]),
                Messages.get(this, "trade"), Messages.get(WndWorkshop.class, "recycle"), Messages.get(this, "thanks")) {
            @Override
            protected void onSelect(int index) {
                if (index == 0) AlienTrader.openBench(YTrader.this, stock, name);
                if (index == 1) MakerBot.render();
            }
        });
        nextTip = (nextTip + 1) % TIPS.length;
        return false;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("nextTip", nextTip);
        if (stock != null) bundle.put("yStock", stock);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (bundle.contains("yStock")) {
            stock = new ArrayList<>();
            for (Bundlable item : bundle.getCollection("yStock")) {
                if (item instanceof Item) stock.add((Item) item);
            }
        }
        nextTip = bundle.getInt("nextTip") % TIPS.length;
    }

    @Override
    protected boolean act() {

        if (!seenBefore && SpacebaseRun.visible[pos]) {
            yell(Messages.get(this, "greetings", SpacebaseRun.hero.givenName()));
            seenBefore = true;
        }

        return super.act();
    }

    @Override
    public void flee() {
        for (Heap heap : SpacebaseRun.level.heaps.values()) {
            if (heap.type == Heap.Type.TO_MAKE) {
                CellEmitter.get(heap.pos).burst(ElmoParticle.FACTORY, 4);
                heap.destroy();
            }
        }

        destroy();

        sprite.emitter().burst(Speck.factory(Speck.WOOL), 15);
        sprite.killAndErase();
    }
}
