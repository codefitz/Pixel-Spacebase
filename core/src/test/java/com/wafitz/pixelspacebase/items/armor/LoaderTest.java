package com.wafitz.pixelspacebase.items.armor;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.blasters.FreezeThrower;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import org.junit.Test;

import static org.junit.Assert.*;

public class LoaderTest {
    @Test public void loaderStowsHeldBlasterAndAllowsSwitchingBack() {
        Hero hero = new Hero() {
            @Override public void spendAndNext(float time) {}
        };
        hero.heroClass = HeroClass.SHAPESHIFTER;
        hero.belongings.weapon = new Dagger();
        FreezeThrower blaster = new FreezeThrower();
        hero.belongings.backpack.items.add(blaster);
        blaster.toggleHold(hero);
        assertNull(hero.meleeWeapon());

        assertTrue(new Loader().doEquip(hero));
        assertTrue(hero.meleeWeapon() instanceof LoaderArm);
        blaster.toggleHold(hero);
        assertTrue(blaster.isHeld());
        blaster.toggleHold(hero);
        assertTrue(hero.meleeWeapon() instanceof LoaderArm);
    }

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
        assertEquals(4, ((LoaderArm) hero.belongings.weapon).tier);
        assertFalse(hero.belongings.backpack.items.contains(arm));
        assertTrue(loader.doUnequip(hero, true));
        assertSame(arm, hero.belongings.weapon);
    }
}
