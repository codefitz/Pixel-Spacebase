package com.wafitz.pixelspacebase.items.upgrades;

import com.wafitz.pixelspacebase.items.weapon.enhancements.Buggy;
import com.wafitz.pixelspacebase.items.weapon.melee.Spanner;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RepairUpgradeTest {
    @Test public void knownMalfunctionRepairPreservesLevelAndIdentification() {
        Spanner spanner = new Spanner();
        spanner.level(3);
        spanner.enhance(new Buggy());
        spanner.malfunctioning = true;
        assertFalse(RepairUpgrade.canFixKnownMalfunction(spanner));

        spanner.malfunctioningKnown = true;
        assertTrue(RepairUpgrade.canFixKnownMalfunction(spanner));
        assertTrue(RepairUpgrade.fixMalfunction(spanner));
        assertFalse(RepairUpgrade.canFixKnownMalfunction(spanner));
        assertFalse(spanner.malfunctioning);
        assertFalse(spanner.hasMalfunctionEnhance());
        assertFalse(spanner.isIdentified());
        assertEquals(3, spanner.level());
        assertFalse(RepairUpgrade.fixMalfunction(spanner));
    }
}
