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
package com.wafitz.pixelspacebase.actors.buffs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Jawar;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.plasmids.TitanPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.MyoFiberPlasmid;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.food.FrozenCarpaccio;
import com.wafitz.pixelspacebase.items.food.MysteryMeat;
import com.wafitz.pixelspacebase.items.modules.ElementsModule.Resistance;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.ui.BuffIndicator;
import com.wafitz.pixelspacebase.utils.GLog;

public class Frost extends FlavourBuff {

    private static final float DURATION = 5f;

    {
        type = buffType.NEGATIVE;
    }

    @Override
    public boolean attachTo(Char target) {
        if (super.attachTo(target)) {

            target.paralysed++;
            Buff.detach(target, Burning.class);
            Buff.detach(target, Chill.class);

            if (target instanceof Hero) {

                Hero hero = (Hero) target;
                Item item = hero.belongings.randomUnequipped();
                if (item instanceof Plasmid
                        && !(item instanceof MyoFiberPlasmid || item instanceof TitanPlasmid)) {

                    item = item.detach(hero.belongings.backpack);
                    GLog.w(Messages.get(this, "freezes", item.toString()));
                    ((Plasmid) item).shatter(hero.pos);

                } else if (item instanceof MysteryMeat) {

                    item = item.detach(hero.belongings.backpack);
                    FrozenCarpaccio carpaccio = new FrozenCarpaccio();
                    if (!carpaccio.collect(hero.belongings.backpack)) {
                        SpacebaseRun.level.drop(carpaccio, target.pos).sprite.drop();
                    }
                    GLog.w(Messages.get(this, "freezes", item.toString()));

                }
            } else if (target instanceof Jawar) {

                Item item = ((Jawar) target).item;

                if (item instanceof Plasmid && !(item instanceof MyoFiberPlasmid || item instanceof TitanPlasmid)) {
                    ((Plasmid) ((Jawar) target).item).shatter(target.pos);
                    ((Jawar) target).item = null;
                }

            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public void detach() {
        super.detach();
        if (target.paralysed > 0)
            target.paralysed--;
        if (Level.water[target.pos])
            Buff.prolong(target, Chill.class, 4f);
    }

    @Override
    public int icon() {
        return BuffIndicator.FROST;
    }

    @Override
    public void fx(boolean on) {
        if (on) target.sprite.add(CharSprite.State.FROZEN);
        else target.sprite.remove(CharSprite.State.FROZEN);
    }

    @Override
    public String toString() {
        return Messages.get(this, "name");
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", dispTurns());
    }

    public void lastUntilHeroTurn(float delay) {
        postpone(delay);
        // Thaw after the hero but before a tied mob, so it loses no extra action.
        actPriority = 1;
    }

    public static int thermalShock(Char target, int damage) {
        if (damage > 0 && target instanceof Mob && ((Mob) target).hostile
                && !((Mob) target).ally && target.buff(Frost.class) != null) {
            if (target.sprite != null)
                target.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Frost.class, "shock"));
            return damage * 3;
        }
        return damage;
    }

    public static float duration(Char ch) {
        Resistance r = ch.buff(Resistance.class);
        return r != null ? r.durationFactor() * DURATION : DURATION;
    }
}
