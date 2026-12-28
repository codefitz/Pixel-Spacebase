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
package com.wafitz.pixelspacebase.items.blasters;

import com.wafitz.pixelspacebase.messages.Messages;
import com.watabou.utils.Random;
import com.watabou.utils.Bundle;

//for blasters that directly damage a target
//blasters with AOE effects count here (e.g. fireblast), but blasters with indrect damage do not (e.g. venom, transfusion)
public abstract class DamageBlaster extends Blaster {

    private int minAdjustment, maxAdjustment;

    public void reforge(DamageBlaster donor) {
        int low = Math.max(min(), donor.min());
        int high = Math.max(max(), donor.max());
        if (low == min() && high == max()) {
            level(level() + 1);
        } else {
            level(Math.max(level(), donor.level()));
            minAdjustment = low - min(level());
            maxAdjustment = high - max(level());
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("forgeMin", minAdjustment);
        bundle.put("forgeMax", maxAdjustment);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        minAdjustment = bundle.getInt("forgeMin");
        maxAdjustment = bundle.getInt("forgeMax");
    }

    public int min() {
        return min(level()) + minAdjustment;
    }

    public abstract int min(int lvl);

    public int max() {
        return max(level()) + maxAdjustment;
    }

    public abstract int max(int lvl);

    public int damageRoll() {
        return Random.NormalIntRange(min(), max());
    }

    public int damageRoll(int lvl) {
        return Random.NormalIntRange(min(lvl) + minAdjustment, max(lvl) + maxAdjustment);
    }

    @Override
    public String statsDesc() {
        if (levelKnown)
            return Messages.get(this, "stats_desc", min(), max());
        else
            return Messages.get(this, "stats_desc", min(0), max(0));
    }
}
