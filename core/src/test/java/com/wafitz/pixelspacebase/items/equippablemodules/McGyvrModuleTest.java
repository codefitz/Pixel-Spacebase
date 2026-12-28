package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class McGyvrModuleTest {

    @Test
    public void craftingDiscountGrowsAndPausesWhenUnequipped() {
        Hero hero = new Hero();
        McGyvrModule tool = new McGyvrModule();
        assertEquals(101, McGyvrModule.craftingPrice(hero, 101));

        hero.belongings.misc1 = tool;
        EquippableModule.ModuleBuff discount = tool.passiveBuff();
        assertEquals(91, McGyvrModule.craftingPrice(hero, 101));
        for (int turn = 0; turn < 24; turn++) {
            discount.act();
        }
        assertEquals(90, McGyvrModule.craftingPrice(hero, 100));
        discount.act();
        assertEquals(89, McGyvrModule.craftingPrice(hero, 100));

        hero.belongings.misc1 = null;
        assertEquals(100, McGyvrModule.craftingPrice(hero, 100));

        hero.belongings.misc2 = tool;
        assertEquals(89, McGyvrModule.craftingPrice(hero, 100));
        discount = tool.passiveBuff();
        for (int turn = 0; turn < 1000; turn++) {
            discount.act();
        }
        assertEquals(51, McGyvrModule.craftingPrice(hero, 101));
        assertEquals(1, McGyvrModule.craftingPrice(hero, 1));
    }
}
