package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.MaintenanceLevel;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.actors.mobs.ContainmentMass;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.items.blasters.BlasterWeapon;
import com.wafitz.pixelspacebase.items.blasters.FreezeThrower;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import org.junit.Test;

import static org.junit.Assert.*;

public class PhaseRifleTest {
    @Test public void rifleSharesTheHolsteredBlasterSlot() {
        Hero hero = new Hero();
        hero.belongings.weapon = new Dagger();
        BlasterHolster holster = new BlasterHolster();
        hero.belongings.backpack.items.add(holster);
        PhaseRifle rifle = new PhaseRifle();
        assertTrue(rifle.collect(hero.belongings.backpack));
        assertTrue(holster.items.contains(rifle));
        assertFalse(rifle.actions(hero).contains("LOAD"));
        FreezeThrower other = new FreezeThrower();
        holster.items.add(other);
        other.toggleHold(hero);
        rifle.toggleHold(hero);
        assertFalse(other.isHeld());
        assertSame(rifle, BlasterWeapon.selectedBlaster(hero));
        assertNull(hero.meleeWeapon());
        assertTrue(rifle.actions(hero).contains("LOAD"));
        rifle.toggleHold(hero);
        assertSame(hero.belongings.weapon, hero.meleeWeapon());
        other.toggleHold(hero);
        assertSame(other, BlasterWeapon.selectedBlaster(hero));
    }

    @Test public void acquiringHolsterKeepsRifleHeld() {
        Hero hero = new Hero();
        PhaseRifle rifle = new PhaseRifle();
        hero.belongings.backpack.items.add(rifle);
        rifle.toggleHold(hero);
        BlasterHolster holster = new BlasterHolster();
        assertTrue(holster.collect(hero.belongings.backpack));
        assertFalse(hero.belongings.backpack.items.contains(rifle));
        assertTrue(holster.items.contains(rifle));
        assertTrue(rifle.isHeld());
        holster.onDetach();
        assertFalse(rifle.isHeld());
    }

    @Test public void eachShotNeedsOneTurnToLoadAndOneBatteryEvenWithoutATarget() {
        class Shooter extends Hero {
            float turns;
            @Override public void spend(float time) { turns += time; }
        }
        Shooter hero = new Shooter();
        PhaseRifle rifle = new PhaseRifle();
        hero.pos = 11;
        Level previous = SpacebaseRun.level;
        Mob enemy = new ContainmentMass.Larva();
        enemy.pos = 16;
        Actor.chars().add(enemy);
        try {
            SpacebaseRun.level = new MaintenanceLevel() {{
                width = 10;
                length = 30;
                map = new int[length];
                map[13] = Terrain.WALL;
            }};
            hero.belongings.backpack.items.add(new TorchBattery());
            assertEquals(-1, rifle.fire(hero, 15));
            assertTrue(rifle.load(hero));
            assertEquals(1f, hero.turns, 0f);
            assertTrue(rifle.usesTargeting);
            assertNull(hero.belongings.getItem(TorchBattery.class));
            assertEquals(-1, rifle.fire(hero, null));
            assertEquals(-1, rifle.fire(hero, hero.pos));
            assertEquals(15, rifle.fire(hero, 15));
            assertFalse(rifle.usesTargeting);
            assertNull(hero.belongings.getItem(TorchBattery.class));
            assertFalse(rifle.load(hero));
            assertEquals(1f, hero.turns, 0f);
            hero.belongings.backpack.items.add(new TorchBattery());
            assertEquals(-1, rifle.fire(hero, 18));
            assertTrue(rifle.load(hero));
            assertEquals(enemy.pos, rifle.fire(hero, 18));
            assertNull(hero.belongings.getItem(TorchBattery.class));
        } finally {
            Actor.chars().remove(enemy);
            SpacebaseRun.level = previous;
        }
    }

    @Test public void bossesTakeAFractionOfMaximumHealth() {
        PhaseRifle rifle = new PhaseRifle();
        Mob enemy = new Mob() {
            @Override public void die(Object cause) { HP = 0; }
            @Override public void damage(int dmg, Object src) { HP -= dmg; }
        };
        enemy.HP = enemy.HT = 103;
        rifle.strike(enemy);
        assertEquals(0, enemy.HP);
        enemy.properties().add(Mob.Property.BOSS);
        enemy.HP = 50;
        rifle.strike(enemy);
        assertEquals(25, enemy.HP);
        ContainmentMass boss = new ContainmentMass() {
            @Override public void damage(int dmg, Object src) { HP -= dmg; }
        };
        boss.HP = 100;
        rifle.strike(boss);
        assertEquals(70, boss.HP);
    }
}
