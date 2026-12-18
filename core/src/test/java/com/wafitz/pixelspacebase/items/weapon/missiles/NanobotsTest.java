package com.wafitz.pixelspacebase.items.weapon.missiles;

import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import org.junit.Test;

import static org.junit.Assert.*;

public class NanobotsTest {
    private static class TestMob extends Mob {
        @Override public void add(Buff buff) { buffs().add(buff); }
        @Override public void remove(Buff buff) { buffs().remove(buff); }
        @Override public void damage(int damage, Object source) { HP -= damage; }
    }

    @Test
    public void ordinaryEnemyKeepsSwarmBeyondThreeActions() {
        Mob enemy = new TestMob();
        enemy.HP = 50;
        Nanobots.infest(enemy);
        Nanobots.Swarm swarm = enemy.buff(Nanobots.Swarm.class);
        for (int i = 0; i < 5; i++) swarm.interruptsTurn();
        assertSame(swarm, enemy.buff(Nanobots.Swarm.class));
    }

    @Test
    public void singleSwarmPerDropOrCraft() {
        assertEquals(1, new Nanobots().quantity());
        assertEquals(1, new Nanobots().random().quantity());
    }

    @Test
    public void bossSurvivesAndClearsSwarmAfterThreeActions() {
        Mob boss = new TestMob();
        boss.properties().add(Char.Property.BOSS);
        boss.HP = 1;
        Nanobots.infest(boss);
        Nanobots.Swarm swarm = boss.buff(Nanobots.Swarm.class);
        swarm.interruptsTurn();
        Nanobots.infest(boss);
        swarm.interruptsTurn();
        assertSame(swarm, boss.buff(Nanobots.Swarm.class));
        swarm.interruptsTurn();
        assertNull(boss.buff(Nanobots.Swarm.class));
        assertEquals(1, boss.HP);
    }
}
