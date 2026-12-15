package com.wafitz.pixelspacebase.actors.buffs;

import com.wafitz.pixelspacebase.actors.mobs.Mob;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FrostTest {
    @Test
    public void thermalShockRequiresAFrozenEnemy() {
        class Target extends Mob {
            Buff effect = new Chill();

            @Override
            public <T extends Buff> T buff(Class<T> type) {
                return type.isInstance(effect) ? type.cast(effect) : null;
            }
        }
        Target enemy = new Target();
        assertEquals(8, Frost.thermalShock(enemy, 8));
        enemy.effect = new Frost();
        assertEquals(24, Frost.thermalShock(enemy, 8));
        enemy.ally = true;
        assertEquals(8, Frost.thermalShock(enemy, 8));
    }
}
