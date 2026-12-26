package com.wafitz.pixelspacebase.items.blasters;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.hero.HeroAction;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.levels.HabitationRingLevel;
import com.wafitz.pixelspacebase.levels.Level;
import com.watabou.utils.SparseArray;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShapeshifterBlasterTest {
    @Test public void enemyTapShootsOnlyWhileShapeshifterHoldsBlaster() {
        class TestBlaster extends FreezeThrower {
            int target = -1;
            @Override public void shootAt(Hero hero, int cell) { target = cell; }
        }
        Hero hero = new Hero();
        TestBlaster blaster = new TestBlaster();
        hero.belongings.backpack.items.add(blaster);
        Mob enemy = new Mob() {};
        enemy.pos = 7;
        Level previous = SpacebaseRun.level;
        boolean[] view = Level.fieldOfView;
        try {
            SpacebaseRun.level = new HabitationRingLevel();
            SpacebaseRun.level.map = new int[9];
            SpacebaseRun.level.heaps = new SparseArray<Heap>() {
                @Override public Heap get(int cell) { return null; }
            };
            Level.fieldOfView = new boolean[9];
            Level.fieldOfView[enemy.pos] = true;
            Actor.chars().add(enemy);
            blaster.toggleHold(hero);
            assertFalse(hero.handle(enemy.pos, true));
            assertEquals(enemy.pos, blaster.target);
            assertNull(hero.curAction);

            blaster.target = -1;
            hero.heroClass = HeroClass.CAPTAIN;
            assertTrue(hero.handle(enemy.pos, true));
            assertTrue(hero.curAction instanceof HeroAction.Attack);
            hero.heroClass = HeroClass.SHAPESHIFTER;
            blaster.toggleHold(hero);
            assertTrue(hero.handle(enemy.pos, true));
            assertTrue(hero.curAction instanceof HeroAction.Attack);
            assertEquals(-1, blaster.target);
        } finally {
            Actor.chars().remove(enemy);
            Level.fieldOfView = view;
            SpacebaseRun.level = previous;
        }
    }

    @Test public void emptyHeldBlasterNeverDefaultsToThrow() {
        Hero hero = new Hero();
        class TestBlaster extends FreezeThrower {
            String action;
            @Override public void execute(Hero user, String action) {
                if ("HOLD".equals(action)) super.execute(user, action);
                else this.action = action;
            }
        }
        TestBlaster blaster = new TestBlaster();
        hero.belongings.backpack.items.add(blaster);
        blaster.executeQuickslot(hero);
        assertEquals("THROW", blaster.action);
        blaster.toggleHold(hero);
        blaster.identify();
        blaster.curCharges = 0;
        blaster.executeQuickslot(hero);
        assertEquals("SHOOT", blaster.action);
    }

    @Test public void holdingOneBlasterSuspendsMeleeUntilStowedOrLost() {
        Hero hero = new Hero();
        hero.belongings.weapon = new Dagger();
        BlasterHolster holster = new BlasterHolster();
        hero.belongings.backpack.items.add(holster);
        FreezeThrower first = new FreezeThrower();
        FreezeThrower second = new FreezeThrower();
        holster.items.add(first);
        holster.items.add(second);

        assertTrue(first.actions(hero).contains("HOLD"));
        assertFalse(first.canShoot(hero));
        first.execute(hero, "HOLD");
        assertTrue(first.actions(hero).contains("SHOOT"));
        assertTrue(first.actions(hero).contains("THROW"));
        assertTrue(first.actions(hero).contains("SHIFT"));
        assertNull(hero.meleeWeapon());
        assertFalse(second.canShoot(hero));

        second.toggleHold(hero);
        assertFalse(first.canShoot(hero));
        assertTrue(second.canShoot(hero));
        second.toggleHold(hero);
        assertSame(second, Blaster.selectedBlaster(hero));
        assertSame(hero.belongings.weapon, hero.meleeWeapon());
        assertFalse(second.canShoot(hero));

        second.toggleHold(hero);
        second.detachAll(hero.belongings.backpack);
        assertNull(Blaster.selectedBlaster(hero));
        assertFalse(second.isHeld());
        assertSame(hero.belongings.weapon, hero.meleeWeapon());

        hero.heroClass = HeroClass.CAPTAIN;
        assertTrue(first.canShoot(hero));
        assertFalse(first.actions(hero).contains("HOLD"));
    }
}
