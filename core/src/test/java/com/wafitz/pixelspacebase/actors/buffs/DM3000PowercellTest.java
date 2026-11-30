package com.wafitz.pixelspacebase.actors.buffs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Powercell;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.MaintenanceLevel;
import org.junit.Test;

import static org.junit.Assert.*;

public class DM3000PowercellTest {
    @Test
    public void powerUseResumesWhenTheCellIsUnequipped() {
        Level previousLevel = SpacebaseRun.level;
        try {
            SpacebaseRun.level = new MaintenanceLevel();
            Hero hero = new Hero();
            hero.heroClass = HeroClass.DM3000;
            Hunger hunger = new Hunger();
            hunger.target = hero;
            Powercell cell = new Powercell();

            hunger.act();
            assertEquals(10, hunger.hunger());
            hero.belongings.misc1 = cell;
            hunger.act();
            hunger.reduceHunger(-40);
            assertEquals(0, hunger.hunger());

            hero.belongings.misc1 = null;
            hunger.act();
            assertEquals(10, hunger.hunger());

            hero.heroClass = HeroClass.COMMANDER;
            assertFalse(cell.doEquip(hero));
        } finally {
            SpacebaseRun.level = previousLevel;
        }
    }
}
