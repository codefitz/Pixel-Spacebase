package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.MaintenanceLevel;
import org.junit.Test;

import java.util.HashSet;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UniformDisguiseTest {

    @Test
    public void unprovokedHostileMachinesIgnoreUniformedHero() {
        assertTrue(Mob.shouldIgnoreUniformedHero(true, true, false, true));
    }

    @Test
    public void provokedMachinesRememberTheHero() {
        assertFalse(Mob.shouldIgnoreUniformedHero(true, true, true, true));
    }

    @Test
    public void disguiseDoesNotAffectOrganicOrAlliedMobs() {
        assertFalse(Mob.shouldIgnoreUniformedHero(true, false, false, true));
        assertFalse(Mob.shouldIgnoreUniformedHero(false, true, false, true));
    }

    @Test
    public void removingUniformRestoresOrdinaryTargeting() {
        assertFalse(Mob.shouldIgnoreUniformedHero(true, true, false, false));
    }

    @Test
    public void eachEnemyIgnoresOnlyItsMatchingSuitUntilProvoked() {
        Level previousLevel = SpacebaseRun.level;
        Hero previousHero = SpacebaseRun.hero;
        try {
            SpacebaseRun.level = new MaintenanceLevel();
            SpacebaseRun.level.mobs = new HashSet<>();
            Hero hero = SpacebaseRun.hero = new Hero();
            RupturedCrewSuit suit = new RupturedCrewSuit();
            OuterColonyPsion hunter = new OuterColonyPsion();
            hunter.aggro(hero);
            suit.aggro(hero);
            hero.belongings.armor = new SpaceSuit();
            assertNull(suit.chooseEnemy());
            assertSame(hero, hunter.chooseEnemy());
            hero.belongings.armor = null;
            assertSame(hero, suit.chooseEnemy());
            hero.belongings.armor = new HunterSpaceSuit();
            assertNull(hunter.chooseEnemy());
            hunter.provokeByHero();
            assertSame(hero, hunter.chooseEnemy());
            assertSame(hero, suit.chooseEnemy());
            hero.belongings.armor = new SpaceSuit();
            assertNull(suit.chooseEnemy());
            suit.provokeByHero();
            assertSame(hero, suit.chooseEnemy());
        } finally {
            SpacebaseRun.hero = previousHero;
            SpacebaseRun.level = previousLevel;
        }
    }
}
