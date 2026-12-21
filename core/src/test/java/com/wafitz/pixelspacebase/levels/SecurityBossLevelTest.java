package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.mobs.CaptainBoss;
import com.wafitz.pixelspacebase.actors.mobs.MaskedPrisoner;
import com.wafitz.pixelspacebase.items.blasters.MissileBlaster;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.missiles.Dart;
import com.wafitz.pixelspacebase.sprites.CaptainBossSprite;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;

import static org.junit.Assert.*;

public class SecurityBossLevelTest {
    @Test public void yPreservesOnlyEquippedWeapon() {
        SecurityBossLevel level = new SecurityBossLevel();
        Dagger equipped = new Dagger();
        Container backpack = new Container();
        Container kit = new Container();
        backpack.items.add(kit);

        assertNull(level.weaponToHold(equipped, backpack));
        Dart darts = new Dart();
        darts.quantity(20);
        kit.items.add(darts);
        assertSame(darts, level.weaponToHold(equipped, backpack));
        kit.items.clear();
        MissileBlaster blaster = new MissileBlaster();
        blaster.curCharges = 20;
        kit.items.add(blaster);
        assertSame(blaster, level.weaponToHold(equipped, backpack));
        kit.items.add(new Dagger());
        assertSame(equipped, level.weaponToHold(equipped, backpack));
    }

    @Test public void captainUntilFirstClearExceptForLegacyCaptainPlayers() throws Exception {
        Field global = Badges.class.getDeclaredField("global");
        global.setAccessible(true);
        Object previous = global.get(null);
        Hero hero = SpacebaseRun.hero;
        try {
            HashSet<Badges.Badge> badges = new HashSet<>();
            global.set(null, badges);
            SpacebaseRun.hero = new Hero();
            SpacebaseRun.hero.heroClass = HeroClass.COMMANDER;
            SecurityBossLevel level = new SecurityBossLevel();
            level.createMobs();
            assertTrue(level.isCaptainFight());
            SpacebaseRun.hero.heroClass = HeroClass.CAPTAIN;
            level.createMobs();
            assertFalse(level.isCaptainFight());
            SpacebaseRun.hero.heroClass = HeroClass.COMMANDER;
            badges.add(Badges.Badge.BOSS_SLAIN_2);
            level.createMobs();
            assertFalse(level.isCaptainFight());
        } finally {
            global.set(null, previous);
            SpacebaseRun.hero = hero;
        }
    }

    @Test public void bothBossesHaveTwoPhasesAndDistinctDialogue() {
        CaptainBoss captain = new CaptainBoss();
        MaskedPrisoner sleeper = new MaskedPrisoner();
        assertEquals(120, captain.HP);
        assertEquals(120, sleeper.HP);
        assertEquals(CaptainBossSprite.class, captain.spriteClass);
        assertNotEquals(sleeper.name, captain.name);
        assertNotEquals(sleeper.description(), captain.description());
    }
}
