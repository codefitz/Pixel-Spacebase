package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.messages.Messages;

import org.junit.Test;

import java.lang.reflect.Modifier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ContainmentMassTest {

    @Test
    public void savedEncounterClassesStayPublicAndHaveDisplayNames() throws Exception {
        assertSavedMob(ContainmentMass.class, "breach child");
        assertSavedMob(ContainmentMass.BurningFist.class, "cinder angel");
        assertSavedMob(ContainmentMass.RottingFist.class, "verdigris angel");
        assertSavedMob(ContainmentMass.SummonedAngel.class, "verdigris angel");
        assertSavedMob(ContainmentMass.BreachMote.class, "breach mote");
        assertSavedMob(Class.forName(ContainmentMass.class.getName() + "$Larva"), "parasite larva");
    }

    @Test
    public void summonedAngelReacquiresTheHeroEvenWhenInvisible() {
        Hero previous = SpacebaseRun.hero;
        try {
            Hero hero = SpacebaseRun.hero = new Hero();
            hero.HP = 10;
            hero.invisible = 1;
            ContainmentMass.SummonedAngel angel = new ContainmentMass.SummonedAngel();
            for (int cell : new int[]{17, 72}) {
                hero.pos = cell;
                angel.state = angel.WANDERING;
                assertEquals(hero, angel.chooseEnemy());
                assertTrue(angel.seesEnemy(hero));
                assertEquals(angel.HUNTING, angel.state);
            }
        } finally {
            SpacebaseRun.hero = previous;
        }
    }

    private static void assertSavedMob(Class<?> type, String expectedName) throws NoSuchMethodException {
        assertTrue(Modifier.isPublic(type.getModifiers()));
        assertTrue(Modifier.isPublic(type.getConstructor().getModifiers()));
        assertEquals(expectedName, Messages.get(type, "name"));
    }
}
