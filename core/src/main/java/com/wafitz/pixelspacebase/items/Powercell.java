package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Hunger;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;

import java.util.ArrayList;

public class Powercell extends KindofMisc {
    {
        image = ItemSpriteSheet.TIMEBATTERY;
        levelKnown = malfunctioningKnown = true;
        bones = false;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (hero.heroClass != HeroClass.DM3000) actions.remove(AC_EQUIP);
        return actions;
    }

    @Override
    public boolean doEquip(Hero hero) {
        return hero.heroClass == HeroClass.DM3000
                && !(hero.belongings.misc1 instanceof Powercell)
                && !(hero.belongings.misc2 instanceof Powercell)
                && super.doEquip(hero);
    }

    @Override
    public void activate(Char wearer) {
        Hunger hunger = wearer.buff(Hunger.class);
        if (hunger != null) hunger.reduceHunger(Hunger.STARVING);
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public int cost() {
        return 200;
    }
}
