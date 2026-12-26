package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.armor.Loader;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class JedaKnightTest {
    @Test public void repeatedHitsCannotDisarmLoaderArm() {
        Hero previous = SpacebaseRun.hero;
        try {
            Hero hero = SpacebaseRun.hero = new Hero();
            hero.belongings.armor = new Loader();
            LoaderArm arm = new LoaderArm();
            hero.belongings.weapon = arm;
            JedaKnight knight = new JedaKnight();

            // Eight hits cover the longest possible disarm countdown.
            for (int i = 0; i < 8; i++) {
                assertEquals(5, knight.attackProc(hero, 5));
                assertSame(arm, hero.belongings.weapon);
            }
        } finally {
            SpacebaseRun.hero = previous;
        }
    }
}
