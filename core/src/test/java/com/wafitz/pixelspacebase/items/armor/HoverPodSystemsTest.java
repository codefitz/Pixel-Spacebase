package com.wafitz.pixelspacebase.items.armor;

import com.wafitz.pixelspacebase.QuickSlot;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.blobs.HealingTank;
import com.wafitz.pixelspacebase.actors.blobs.RepairBay;
import com.wafitz.pixelspacebase.actors.blobs.WellWater;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.blasters.EMP;
import com.wafitz.pixelspacebase.items.blasters.HoverPodBlaster;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.MaintenanceLevel;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class HoverPodSystemsTest {

    @Test
    public void eachPodUpgradeAddsOneIntegrityWithoutClearingExistingDamage() {
        HoverPod pod = damagedPod();
        pod.upgrade(2);
        assertEquals(2, pod.level());
        assertEquals(12, pod.integrity());
        assertEquals(17, pod.maxIntegrity());
    }

    @Test
    public void cuttingLaserFollowsItsPodAndKeepsUpgrades() {
        QuickSlot previousSlots = SpacebaseRun.quickslot;
        try {
            SpacebaseRun.quickslot = new QuickSlot();
            Hero hero = new Hero() {
                @Override public void spendAndNext(float time) { }
            };
            HoverPod pod = new HoverPod();
            hero.belongings.armor = pod;
            HoverPodBlaster laser = HoverPod.equippedBlaster(hero);
            assertEquals(1, laser.actions(hero).size());
            assertSame(hero.belongings.backpack, laser.displayContainer(hero));
            BlasterHolster holster = new BlasterHolster();
            hero.belongings.backpack.items.add(holster);
            assertSame(holster, laser.displayContainer(hero));
            assertTrue(holster.items.isEmpty());
            laser.executeQuickslot(hero);
            assertTrue(laser.isEquipped(hero));
            laser.upgrade();
            SpacebaseRun.quickslot.setSlot(0, laser);

            hero.belongings.armor = null;
            pod.onRemoved(hero);
            assertNull(HoverPod.equippedBlaster(hero));
            assertNull(SpacebaseRun.quickslot.getItem(0));
            assertTrue(laser.actions(hero).isEmpty());

            hero.belongings.armor = pod;
            assertSame(laser, HoverPod.equippedBlaster(hero));
            assertEquals(1, laser.level());
            assertFalse(hero.belongings.backpack.contains(laser));
        } finally {
            SpacebaseRun.quickslot = previousSlots;
        }
    }

    @Test
    public void partsChargeOnlyForMissingIntegrityAndRepairBlasterUsesOneCharge() {
        int previousParts = SpacebaseRun.parts;
        try {
            Hero hero = new Hero() {
                @Override public void spendAndNext(float time) { }
            };
            HoverPod pod = damagedPod();
            hero.belongings.armor = pod;
            assertEquals("REPAIR_PARTS", pod.partsRepairAction());
            SpacebaseRun.parts = 12;
            assertEquals(2, pod.repairWithParts(15));
            assertEquals(12, pod.integrity());
            assertEquals(2, SpacebaseRun.parts);
            assertEquals(0, pod.repairWithParts(15));

            EMP blaster = new EMP();
            int charges = blaster.curCharges;
            blaster.execute(hero, "REPAIR_POD");
            assertEquals(pod.maxIntegrity(), pod.integrity());
            assertNull(pod.partsRepairAction());
            assertEquals(charges - 1, blaster.curCharges);
            blaster.execute(hero, "REPAIR_POD");
            assertEquals(charges - 1, blaster.curCharges);
        } finally {
            SpacebaseRun.parts = previousParts;
        }
    }

    @Test
    public void repairBayRepairsDm3000AndWornPodUntilTheHeroLeaves() {
        Hero previousHero = SpacebaseRun.hero;
        Level previousLevel = SpacebaseRun.level;
        try {
            Hero hero = SpacebaseRun.hero = new Hero() {
                @Override public void add(Buff buff) { buffs().add(buff); }
                @Override public void remove(Buff buff) { buffs().remove(buff); }
            };
            hero.heroClass = HeroClass.DM3000;
            hero.HP = hero.HT - 2;
            hero.pos = 12;
            HoverPod pod = damagedPod();
            hero.belongings.armor = pod;
            SpacebaseRun.level = new MaintenanceLevel() {{
                width = height = 5;
                length = width * height;
                map = new int[length];
                blobs = new HashMap<>();
            }};
            RepairBay.place(SpacebaseRun.level, hero.pos);

            WellWater.affectCell(hero.pos);
            HealingTank.TankHealing cycle = hero.buff(HealingTank.TankHealing.class);
            assertNotNull(cycle);
            cycle.act();
            cycle.act();
            assertEquals(hero.HT - 1, hero.HP);
            assertEquals(11, pod.integrity());
            hero.pos++;
            cycle.act();
            assertNull(hero.buff(HealingTank.TankHealing.class));
        } finally {
            SpacebaseRun.hero = previousHero;
            SpacebaseRun.level = previousLevel;
        }
    }

    private HoverPod damagedPod() {
        HoverPod pod = new HoverPod();
        pod.restoreFromBundle(new Bundle() {
            @Override public boolean contains(String key) { return "integrity".equals(key); }
            @Override public int getInt(String key) { return "integrity".equals(key) ? 10 : 0; }
            @Override public boolean getBoolean(String key) { return false; }
            @Override public Bundlable get(String key) { return null; }
        });
        return pod;
    }
}
