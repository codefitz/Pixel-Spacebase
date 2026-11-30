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

import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.Challenges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Powercell;
import com.wafitz.pixelspacebase.items.equippablemodules.EquippableModule;
import com.wafitz.pixelspacebase.items.equippablemodules.SurvivalModule;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.ui.BuffIndicator;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.utils.Bundle;

public class Hunger extends Buff implements Hero.Doom {

    private static final float STEP = 10f;

    public static final float HUNGRY = 300f;
    public static final float STARVING = 400f;

    private float level;
    private float partialDamage;

    private static final String LEVEL = "level";
    private static final String PARTIALDAMAGE = "partialDamage";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(LEVEL, level);
        bundle.put(PARTIALDAMAGE, partialDamage);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        level = bundle.getFloat(LEVEL);
        partialDamage = bundle.getFloat(PARTIALDAMAGE);
    }

    @Override
    public boolean act() {

        if (SpacebaseRun.level.locked) {
            spend(STEP);
            return true;
        }

        if (target.isAlive()) {

            Hero hero = (Hero) target;

            if (poweredByCell()) {
                if (level != 0) reduceHunger(STARVING);
                partialDamage = 0;
                spend(STEP);
                return true;
            }

            if (isStarving()) {

                partialDamage += target.HT / 100f;

                if (partialDamage > 1) {
                    target.damage((int) partialDamage, this);
                    partialDamage -= (int) partialDamage;
                }

            } else {

                float newLevel = level + STEP;
                boolean statusUpdated = false;
                if (newLevel >= STARVING) {

                    GLog.n(statusMessage("onstarving"));
                    hero.resting = false;
                    hero.damage(1, this);
                    statusUpdated = true;

                    // wafitz.v1 - No more interruptions - I donn't need to be reminded every 10 steps
                    //hero.interrupt();

                } else if (newLevel >= HUNGRY && level < HUNGRY) {

                    GLog.w(statusMessage("onhungry"));
                    statusUpdated = true;

                }
                level = newLevel;

                if (statusUpdated) {
                    BuffIndicator.refreshHero();
                }

            }

            float step = ((Hero) target).heroClass == HeroClass.SHAPESHIFTER ? STEP * 1.2f : STEP;
            spend(target.buff(Camoflaged.class) == null ? step : step * 1.5f);

        } else {

            diactivate();

        }

        return true;
    }

    private boolean usesBattery() {
        return target instanceof Hero && ((Hero) target).heroClass == HeroClass.DM3000;
    }

    private boolean poweredByCell() {
        if (!usesBattery()) return false;
        Hero hero = (Hero) target;
        return hero.belongings.misc1 instanceof Powercell || hero.belongings.misc2 instanceof Powercell;
    }

    private String statusMessage(String key) {
        return Messages.get(this, usesBattery() ? "battery_" + key : key);
    }

    public void satisfy(float energy) {

        EquippableModule.ModuleBuff buff = target.buff(SurvivalModule.hornRecharge.class);
        if (buff != null && buff.isMalfunctioning()) {
            energy *= 0.67f;
            GLog.n(Messages.get(this, "malfunctioninghorn"));
        }

        if (!SpacebaseRun.isChallenged(Challenges.NO_FOOD))
            reduceHunger(energy);
    }

    //directly interacts with hunger, no checks.
    public void reduceHunger(float energy) {

        level = poweredByCell() ? 0 : level - energy;
        if (level < 0) {
            level = 0;
        } else if (level > STARVING) {
            level = STARVING;
        }

        BuffIndicator.refreshHero();
    }

    public boolean isStarving() {
        return level >= STARVING;
    }

    public int hunger() {
        return (int) Math.ceil(level);
    }

    @Override
    public int icon() {
        if (level < HUNGRY) {
            return BuffIndicator.NONE;
        } else if (level < STARVING) {
            return BuffIndicator.HUNGER;
        } else {
            return BuffIndicator.STARVATION;
        }
    }

    @Override
    public String toString() {
        if (level < STARVING) {
            return statusMessage("hungry");
        } else {
            return statusMessage("starving");
        }
    }

    @Override
    public String desc() {
        if (usesBattery()) return statusMessage("desc");
        String result;
        if (level < STARVING) {
            result = Messages.get(this, "desc_intro_hungry");
        } else {
            result = Messages.get(this, "desc_intro_starving");
        }

        result += Messages.get(this, "desc");

        return result;
    }

    @Override
    public void onDeath() {

        Badges.validateDeathFromHunger();

        SpacebaseRun.fail(getClass());
        GLog.n(statusMessage("ondeath"));
    }
}
