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
import com.wafitz.pixelspacebase.actors.blobs.Fire;
import com.wafitz.pixelspacebase.actors.buffs.Acid;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Burning;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class MedigelContainer extends KindofMisc {

    private static final int MAX_VOLUME = 10;

    private static final String AC_DRINK = "DRINK";
    private static final String AC_EXTINGUISH = "EXTINGUISH";
    private static final String AC_CLEANSE = "CLEANSE";

    private static final float TIME_TO_DRINK = 1f;

    private static final String TXT_STATUS = "%d/%d";

    {
        image = ItemSpriteSheet.AIRTANK;

        defaultAction = AC_DRINK;

        unique = true;
    }

    private int volume = 0;

    private static final String VOLUME = "volume";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(VOLUME, volume);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        volume = bundle.getInt(VOLUME);
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        defaultAction = hero.heroClass == HeroClass.DM3000 ? AC_CLEANSE : AC_DRINK;
        ArrayList<String> actions = super.actions(hero);
        if (volume > 0) {
            if (hero.heroClass != HeroClass.DM3000) actions.add(AC_DRINK);
            actions.add(hero.heroClass == HeroClass.DM3000 ? AC_CLEANSE : AC_EXTINGUISH);
        }
        return actions;
    }

    @Override
    public boolean doEquip(Hero hero) {
        if ((hero.belongings.misc1 instanceof MedigelContainer && hero.belongings.misc1 != this)
                || (hero.belongings.misc2 instanceof MedigelContainer && hero.belongings.misc2 != this)) {
            GLog.w(Messages.get(this, "already_equipped"));
            return false;
        }

        return super.doEquip(hero);
    }

    @Override
    public void execute(Hero hero) {
        if (hero.heroClass == HeroClass.DM3000) execute(hero, AC_CLEANSE);
        else super.execute(hero);
    }

    @Override
    public void execute(final Hero hero, String action) {

        if (AC_DRINK.equals(action) && hero.heroClass == HeroClass.DM3000) {
            GLog.w(Messages.get(this, "cannot_heal_dm3000"));
            return;
        }
        super.execute(hero, action);

        if (action.equals(AC_EXTINGUISH) || action.equals(AC_CLEANSE)) {
            if (volume <= 0) {
                GLog.w(Messages.get(this, "empty"));
            } else if (!cleanse(hero)) {
                GLog.i(Messages.get(this, hero.heroClass == HeroClass.DM3000
                        ? "not_contaminated" : "not_burning"));
            } else {
                GLog.i(Messages.get(this, hero.heroClass == HeroClass.DM3000
                        ? "cleansed" : "extinguished"));
                hero.spend(TIME_TO_DRINK);
                hero.busy();
                Sample.INSTANCE.play(Assets.SND_MEDIGEL);
                hero.sprite.operate(hero.pos);
                updateQuickslot();
            }
            return;
        }

        if (action.equals(AC_DRINK)) {

            if (volume > 0) {

                int value = 1 + (SpacebaseRun.depth - 1) / 5;
                if (hero.heroClass == HeroClass.CAPTAIN) {
                    value++;
                }
                value *= volume;
                value = (int) Math.max(volume * volume * .01 * hero.HT, value);
                int effect = hero.medicalHealing(value);
                if (effect > 0) {
                    hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), volume > 5 ? 2 : 1);
                    hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "value", effect));
                }

                volume = 0;

                hero.spend(TIME_TO_DRINK);
                hero.busy();

                Sample.INSTANCE.play(Assets.SND_DRINK);
                hero.sprite.operate(hero.pos);

                updateQuickslot();


            } else {
                GLog.w(Messages.get(this, "empty"));
            }

        }
    }

    public String emergencyAction(Hero hero) {
        if (!hasMedigel()) return null;

        boolean dm3000 = hero.heroClass == HeroClass.DM3000;
        if (hero.buff(Burning.class) == null && (!dm3000 || hero.buff(Acid.class) == null)) {
            return null;
        }
        return dm3000 ? AC_CLEANSE : AC_EXTINGUISH;
    }

    /** Apply the non-healing effect; failed uses leave both gel and status effects untouched. */
    boolean cleanse(Hero hero) {
        String action = emergencyAction(hero);
        if (action == null) return false;

        volume--;
        Buff.detach(hero, Burning.class);
        if (AC_CLEANSE.equals(action)) Buff.detach(hero, Acid.class);
        Fire fire = (Fire) SpacebaseRun.level.blobs.get(Fire.class);
        if (fire != null) fire.clear(hero.pos);
        return true;
    }

    public void empty() {
        volume = 0;
        updateQuickslot();
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    public boolean isFull() {
        return volume >= MAX_VOLUME;
    }

    /**
     * Indicates whether a dropped canister can react with a battery.
     */
    public boolean hasMedigel() {
        return volume > 0;
    }

    void collectDew(MedigelDroplet dew) {

        GLog.i(Messages.get(this, "collected"));
        volume += dew.quantity;
        if (volume >= MAX_VOLUME) {
            volume = MAX_VOLUME;
            GLog.p(Messages.get(this, "full"));
        }

        updateQuickslot();
    }

    public void fill() {
        volume = MAX_VOLUME;
        updateQuickslot();
    }

    @Override
    public String status() {
        return Messages.format(TXT_STATUS, volume, MAX_VOLUME);
    }

    @Override
    public String desc() {
        return SpacebaseRun.hero != null && SpacebaseRun.hero.heroClass == HeroClass.DM3000
                ? Messages.get(this, "dm3000_desc") : super.desc();
    }

}
