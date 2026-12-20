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

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.hero.HeroSubClass;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class MedigelDroplet extends Item {

    {
        image = ItemSpriteSheet.DEWDROP;

        stackable = true;
    }

    @Override
    public boolean doPickUp(Hero hero) {

        MedigelContainer vial = null;
        for (Item item : hero.belongings) {
            if (item instanceof MedigelContainer) {
                vial = (MedigelContainer) item;
                if (!vial.isFull()) break;
            }
        }

        if (vial != null && !vial.isFull()) {
            vial.collectDew(this);
        } else if (hero.heroClass == HeroClass.DM3000) {
            GLog.i(Messages.get(this, vial == null ? "dm3000_container_needed" : "dm3000_container_full"));
            return false;
        } else {

            int value = 1 + (SpacebaseRun.depth - 1) / 5;
            if (hero.subClass == HeroSubClass.WARDEN) {
                value += 2;
            }

            int effect = hero.medicalHealing(value * quantity);
            if (effect > 0) {
                hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
                hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "value", effect));
            } else {
                if (hero.HP < hero.HT) {
                    GLog.w(Messages.get(this, "no_healing", hero.HP, hero.HT, quantity,
                            vial == null ? "-" : vial.status()));
                } else {
                    GLog.i(Messages.get(this, vial == null ? "container_needed" : "container_full"));
                }
                return false;
            }

        }

        Sample.INSTANCE.play(Assets.SND_MEDIGEL);
        hero.spendAndNext(TIME_TO_PICK_UP);

        return true;
    }

    @Override
    //max of one dew in a stack
    public Item quantity(int value) {
        quantity = Math.min(value, 1);
        return this;
    }

}
