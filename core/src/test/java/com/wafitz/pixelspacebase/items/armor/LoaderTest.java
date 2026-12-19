package com.wafitz.pixelspacebase.items.armor;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import org.junit.Test;

import static org.junit.Assert.*;

public class LoaderTest {
    @Test public void loaderTemporarilyReplacesMirroredArm() {
        checkArm(new Dagger() {
            @Override public boolean isMirrored() { return true; }
        });
    }

    @Test public void loaderRestoresStartingDagger() {
        checkArm(new Dagger());
    }

    private void checkArm(Dagger arm) {
        Hero hero = new Hero() {
            @Override public void spendAndNext(float time) {}
        };
        hero.heroClass = HeroClass.SHAPESHIFTER;
        hero.belongings.weapon = arm;
        Loader loader = new Loader();
        assertTrue(loader.doEquip(hero));
        assertTrue(hero.belongings.weapon instanceof LoaderArm);
        assertFalse(hero.belongings.backpack.items.contains(arm));
        assertTrue(loader.doUnequip(hero, true));
        assertSame(arm, hero.belongings.weapon);
    }
}
