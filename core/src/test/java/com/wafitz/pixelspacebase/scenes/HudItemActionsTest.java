package com.wafitz.pixelspacebase.scenes;

import com.wafitz.pixelspacebase.actors.buffs.Hunger;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.items.armor.ClassArmor;
import com.wafitz.pixelspacebase.items.armor.DM3000Armor;
import com.wafitz.pixelspacebase.items.armor.Eldridge;
import com.wafitz.pixelspacebase.items.armor.PowerSuit;
import com.wafitz.pixelspacebase.items.armor.SpaceWizard;
import com.wafitz.pixelspacebase.items.food.Food;
import org.junit.Test;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

public class HudItemActionsTest {

    @Test
    public void offersFoodOrBatteryOnlyWhenNeeded() {
        Hero hero = new Hero();
        hero.heroClass = HeroClass.COMMANDER;
        Food food = new Food();
        TorchBattery battery = new TorchBattery();
        hero.belongings.backpack.items.add(food);
        hero.belongings.backpack.items.add(battery);

        Hunger hunger = new Hunger();
        hunger.target = hero;
        hero.buffs().add(hunger);
        assertNull(GameScene.contextSupply(hero));

        hunger.reduceHunger(-Hunger.HUNGRY);
        assertSame(food, GameScene.contextSupply(hero));

        hero.heroClass = HeroClass.DM3000;
        assertSame(battery, GameScene.contextSupply(hero));

        hero.belongings.backpack.items.remove(battery);
        assertNull(GameScene.contextSupply(hero));
    }

    @Test
    public void eachClassSuitCanBeRecreatedByTheSaveLoaderAndOfferItsSpecial() throws Exception {
        Hero hero = new Hero();
        for (Class<?> type : new Class<?>[]{SpaceWizard.class, DM3000Armor.class, Eldridge.class, PowerSuit.class}) {
            ClassArmor suit = (ClassArmor) type.getConstructor().newInstance();
            assertNull(suit.specialAction(hero));
            hero.belongings.armor = suit;
            hero.HP = 3;
            assertNotNull(suit.specialAction(hero));
            hero.HP = 2;
            assertNull(suit.specialAction(hero));
        }
    }
}
