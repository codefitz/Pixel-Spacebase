package com.wafitz.pixelspacebase.items.upgrades;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.containers.UtilityKit;
import com.wafitz.pixelspacebase.items.weapon.melee.Spanner;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class InventoryUpgradeTest {
    private Hero hero;
    private Container backpack;
    private Spanner target;

    @Before public void setup() {
        Upgrade.initLabels();
        hero = new Hero();
        backpack = hero.belongings.backpack;
        target = new Spanner();
        backpack.items.add(target);
    }

    @Test public void shortcutsFollowRemainingStacksAcrossKits() {
        UtilityKit kit = new UtilityKit();
        backpack.items.add(kit);
        RepairUpgrade repair = new RepairUpgrade();
        repair.setKnown();
        repair.quantity(2);
        kit.items.add(repair);
        UpgradePatch patch = new UpgradePatch();
        patch.setKnown();
        backpack.items.add(patch);

        assertEquals(Arrays.asList(repair, patch), InventoryUpgrade.availableFor(backpack, target));
        assertTrue(patch.beginRun(hero));
        assertEquals(Collections.singletonList(repair), InventoryUpgrade.availableFor(backpack, target));
        // Android's JSONObject stub cannot serialize the split stack in a JVM test.
        repair.quantity(1);
        assertEquals(Collections.singletonList(repair), InventoryUpgrade.availableFor(backpack, target));
        assertTrue(repair.beginRun(hero));
        assertTrue(InventoryUpgrade.availableFor(backpack, target).isEmpty());
    }

    @Test public void shortcutsRequireKnownModulesAndCompatibleTargets() {
        DiagnosticScanUpgrade scan = new DiagnosticScanUpgrade();
        EnhancementUpgrade enhance = new EnhancementUpgrade();
        backpack.items.add(scan);
        backpack.items.add(enhance);
        backpack.items.add(new RepairUpgrade());
        assertTrue(InventoryUpgrade.availableFor(backpack, target).isEmpty());

        scan.setKnown();
        enhance.setKnown();
        backpack.items.add(new EnhancementUpgrade());
        assertEquals(Arrays.asList(scan, enhance), InventoryUpgrade.availableFor(backpack, target));
        target.identify();
        assertEquals(Collections.singletonList(enhance), InventoryUpgrade.availableFor(backpack, target));
        assertTrue(InventoryUpgrade.availableFor(backpack, scan).isEmpty());
    }
}
