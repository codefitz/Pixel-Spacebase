package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.MaintenanceLevel;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.actors.mobs.ContainmentMass;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import org.junit.Test;

import static org.junit.Assert.*;

public class PhaseRifleTest {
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
