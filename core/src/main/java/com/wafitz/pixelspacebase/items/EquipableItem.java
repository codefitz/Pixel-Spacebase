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
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.effects.particles.ShadowParticle;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public abstract class EquipableItem extends Item {

    protected static final String AC_EQUIP = "EQUIP";
    private static final String AC_UNEQUIP = "UNEQUIP";

    {
        bones = true;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(isEquipped(hero) ? AC_UNEQUIP : AC_EQUIP);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {

        super.execute(hero, action);

        if (action.equals(AC_EQUIP)) {
            //In addition to equipping itself, item reassigns itself to the quickslot
            //This is a special case as the item is being removed from inventory, but is staying with the hero.
            int slot = SpacebaseRun.quickslot.getSlot(this);
            doEquip(hero);
            if (slot != -1) {
                SpacebaseRun.quickslot.setSlot(slot, this);
                updateQuickslot();
            }
        } else if (action.equals(AC_UNEQUIP)) {
            doUnequip(hero, true);
        }
    }

    @Override
    public void doDrop(Hero hero) {
        if (!isEquipped(hero) || doUnequip(hero, false, false)) {
            super.doDrop(hero);
        }
    }

    @Override
    public void cast(final Hero user, int dst) {

        if (isEquipped(user)) {
            if (quantity == 1 && !this.doUnequip(user, false, false)) {
                return;
            }
        }

        super.cast(user, dst);
    }

    public static void equipMalfunctioning(Hero hero) {
        hero.sprite.emitter().burst(ShadowParticle.MALFUNCTION, 6);
        Sample.INSTANCE.play(Assets.SND_CURSED);
    }

    protected float time2equip(Hero hero) {
        return 1;
    }

    public abstract boolean doEquip(Hero hero);

    private boolean confiscating;

    // Run the normal module cleanup without charging turns or changing malfunction status.
    public final void confiscateModule(Hero hero) {
        confiscating = true;
        try {
            doUnequip(hero, false, false);
        } finally {
            confiscating = false;
        }
    }

    protected final boolean beginUnequip(Hero hero, boolean single) {
        if (confiscating) return true;
        if (malfunctioning) {
            GLog.w(Messages.get(EquipableItem.class, "unequip_malfunctioning"));
            return false;
        }

        if (single) {
            hero.spendAndNext(time2equip(hero));
        } else {
            hero.spend(time2equip(hero));
        }

        return true;
    }

    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        if (!beginUnequip(hero, single)) return false;
        if (!collect || !collect(hero.belongings.backpack)) {
            onDetach();
            SpacebaseRun.quickslot.clearItem(this);
            updateQuickslot();
            if (collect) SpacebaseRun.level.drop(this, hero.pos);
        }

        return true;
    }

    final public boolean doUnequip(Hero hero, boolean collect) {
        return doUnequip(hero, collect, true);
    }

    public void activate(Char ch) {
    }
}
