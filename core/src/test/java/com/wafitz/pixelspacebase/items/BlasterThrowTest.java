package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.mobs.ContainmentMass;
import com.wafitz.pixelspacebase.items.blasters.FreezeThrower;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.MaintenanceLevel;
import org.junit.Test;

import static org.junit.Assert.*;

public class BlasterThrowTest {
    @Test public void thrownBlasterLandsIntactEvenOnAnEnemy() {
        Level previous = SpacebaseRun.level;
        Hero user = Item.curUser;
        ContainmentMass.Larva enemy = new ContainmentMass.Larva();
        enemy.pos = 14;
        int hp = enemy.HP;
        class Landing extends MaintenanceLevel {
            Item dropped;
            @Override public Heap drop(Item item, int cell) {
                assertEquals(enemy.pos, cell);
                dropped = item;
                return new Heap();
            }
        }
        Landing level = new Landing();
        Actor.chars().add(enemy);
        try {
            SpacebaseRun.level = level;
            Item.curUser = new Hero();
            Item.curUser.heroClass = HeroClass.SHAPESHIFTER;
            Item blaster = new FreezeThrower();
            blaster.onThrow(enemy.pos);
            assertSame(blaster, level.dropped);
            assertEquals(hp, enemy.HP);
        } finally {
            Actor.chars().remove(enemy);
            Item.curUser = user;
            SpacebaseRun.level = previous;
        }
    }
}
