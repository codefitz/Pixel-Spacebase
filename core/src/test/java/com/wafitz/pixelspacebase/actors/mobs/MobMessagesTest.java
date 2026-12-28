package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.messages.Messages;

import org.junit.Test;

import static org.junit.Assert.assertNotEquals;

public class MobMessagesTest {
    @Test
    public void renamedEnemiesResolveTheirMessages() {
        check(SignalSiren.class, "displaced");
        check(JedaKnight.class, "disarm", "def_verb");
        check(WarMachine.class, "def_verb");
        check(SignalLeech.class, "bolt_kill");
        check(OuterColonyPsion.class, "zap_kill");
        check(OuterColonyScout.class);
        check(RupturedCrewSuit.class, "explo_kill", "def_verb");
    }

    private void check(Class<? extends Mob> mob, String... keys) {
        assertNotEquals(mob.getName(), Messages.get(Mob.class, "name"), Messages.get(mob, "name"));
        assertNotEquals(mob.getName(), Messages.get(Mob.class, "desc"), Messages.get(mob, "desc"));
        for (String key : keys) {
            assertNotEquals(mob.getName() + "." + key, "!!!NO TEXT FOUND!!!", Messages.get(mob, key));
        }
    }
}
