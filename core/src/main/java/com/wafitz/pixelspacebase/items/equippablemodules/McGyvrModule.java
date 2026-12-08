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
package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.EquipableItem;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;

public class McGyvrModule extends EquippableModule {

    private static final int TURNS_PER_PERCENT = 25;
    private static final int MAX_TURNS = 40 * TURNS_PER_PERCENT;

    {
        image = ItemSpriteSheet.MCGYVR_MODULE;
        levelCap = 10;
    }

    public static int craftingPrice(Hero hero, int basePrice) {
        EquipableItem equipped = hero.belongings.misc1;
        if (!(equipped instanceof McGyvrModule)) {
            equipped = hero.belongings.misc2;
        }
        if (equipped instanceof McGyvrModule) {
            return basePrice - basePrice * ((McGyvrModule) equipped).discountPercent() / 100;
        }
        return basePrice;
    }

    @Override
    protected ModuleBuff passiveBuff() {
        return new WorkshopDiscount();
    }

    @Override
    public String desc() {
        String desc = super.desc();

        if (SpacebaseRun.hero != null && isEquipped(SpacebaseRun.hero)) {
            desc += "\n\n" + Messages.get(this, "desc_worn", discountPercent());
        }

        return desc;
    }

    private int discountPercent() {
        // The module already saves exp. The old stealing mechanic used an unsaved field.
        return 10 + exp / TURNS_PER_PERCENT;
    }

    private class WorkshopDiscount extends ModuleBuff {
        @Override
        public boolean act() {
            exp = Math.min(MAX_TURNS, exp + 1);
            spend(TICK);
            return true;
        }
    }
}
