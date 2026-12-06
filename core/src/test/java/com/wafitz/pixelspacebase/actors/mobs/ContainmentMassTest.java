package com.wafitz.pixelspacebase.actors.mobs;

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
        assertSavedMob(ContainmentMass.BreachMote.class, "breach mote");
        assertSavedMob(Class.forName(ContainmentMass.class.getName() + "$Larva"), "parasite larva");
    }

    private static void assertSavedMob(Class<?> type, String expectedName) throws NoSuchMethodException {
        assertTrue(Modifier.isPublic(type.getModifiers()));
        assertTrue(Modifier.isPublic(type.getConstructor().getModifiers()));
        assertEquals(expectedName, Messages.get(type, "name"));
    }
}
