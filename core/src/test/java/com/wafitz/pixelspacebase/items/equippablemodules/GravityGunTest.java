package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.sprites.MobSprite;

import org.junit.Test;

import static org.junit.Assert.*;

public class GravityGunTest {
    @Test
    public void impactHurtsAndOpenSpaceKillsEvenFlyingEnemies() {
        Level previous = SpacebaseRun.level;
        boolean[] pit = Level.pit, discoverable = Level.discoverable;
        try {
            SpacebaseRun.level = new Level() {
                { width = height = 6; }
                @Override protected boolean build() { return true; }
                @Override protected void decorate() {}
                @Override protected void createMobs() {}
                @Override protected void createItems() {}
                @Override public void press(int cell, Char ch) { assertEquals(cell, ch.pos); }
            };
            Level.pit = new boolean[36];
            Level.pit[11] = true;
            Level.discoverable = new boolean[36];
            Level.discoverable[10] = true;
            Mob enemy = new Mob() {
                @Override public void damage(int amount, Object source) { HP -= amount; }
                @Override public void die(Object cause) { HP = 0; }
            };
            enemy.sprite = new MobSprite() {
                @Override public void fall() {}
            };
            enemy.HP = 10;
            enemy.pos = 7;
            enemy.flying = true;
            GravityGun gun = new GravityGun();
            Hero hero = new Hero();
            gun.land(hero, enemy, 10);
            assertEquals(10, enemy.pos);
            assertEquals(7, enemy.HP);
            gun.land(hero, enemy, 11);
            assertFalse(enemy.isAlive());
            assertEquals(10, enemy.pos);
        } finally {
            SpacebaseRun.level = previous;
            Level.pit = pit;
            Level.discoverable = discoverable;
        }
    }

    @Test
    public void onlyMovableEnemiesCanBeHeld() {
        Mob enemy = new Mob() {};
        enemy.HP = 5;
        assertTrue(GravityGun.canLift(enemy));
        enemy.ally = true;
        assertFalse(GravityGun.canLift(enemy));
        enemy.ally = false;
        enemy.properties().add(Char.Property.IMMOVABLE);
        assertFalse(GravityGun.canLift(enemy));
    }

    @Test
    public void grabRemovesOnlyAcceptedItemAndChargesOnce() {
        GravityGun gun = new GravityGun();
        Hero hero = new Hero();
        Heap heap = new Heap();
        Item accepted = new Item() {
            @Override public boolean doPickUp(Hero recipient) {
                return recipient.belongings.backpack.items.add(this);
            }
        };
        Item rejected = new Item() {
            @Override public boolean doPickUp(Hero recipient) { return false; }
        };
        heap.items.add(accepted);
        heap.items.add(rejected);
        int initial = gun.charge;
        gun.grab(hero, heap);
        assertTrue(hero.belongings.backpack.items.contains(accepted));
        assertSame(rejected, heap.peek());
        gun.grab(hero, heap);
        assertSame(rejected, heap.peek());
        assertEquals(initial - 1, gun.charge);
    }

    @Test
    public void floorAndOpenSpaceAreValidButWallsAndCharactersAreNot() {
        boolean[] pit = Level.pit, discoverable = Level.discoverable;
        boolean[] visible = SpacebaseRun.visible, passable = Level.passable, solid = Level.solid;
        Hero hero = new Hero();
        hero.pos = 4;
        Actor.chars().add(hero);
        try {
            Level.pit = new boolean[]{false, true, false, false, false};
            Level.discoverable = new boolean[]{true, true, false, true, true};
            SpacebaseRun.visible = new boolean[]{true, false, false, true, true};
            Level.passable = new boolean[]{true, false, false, false, true};
            Level.solid = new boolean[]{false, false, true, true, false};
            assertTrue(GravityGun.canLand(0));
            assertFalse(GravityGun.isVoid(0));
            assertTrue(GravityGun.canLand(1));
            assertTrue(GravityGun.isVoid(1));
            assertTrue(GravityGun.canLand(2));
            assertTrue(GravityGun.isVoid(2));
            assertFalse(GravityGun.canLand(3));
            assertFalse(GravityGun.canLand(4));
        } finally {
            Actor.chars().remove(hero);
            Level.pit = pit;
            Level.discoverable = discoverable;
            SpacebaseRun.visible = visible;
            Level.passable = passable;
            Level.solid = solid;
        }
    }
}
