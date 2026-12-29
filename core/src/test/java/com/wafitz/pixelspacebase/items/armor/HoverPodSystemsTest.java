package com.wafitz.pixelspacebase.items.armor;

import com.wafitz.pixelspacebase.QuickSlot;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.blobs.HealingTank;
import com.wafitz.pixelspacebase.actors.blobs.RepairBay;
import com.wafitz.pixelspacebase.actors.blobs.WellWater;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Hunger;
import com.wafitz.pixelspacebase.actors.buffs.Poison;
import com.wafitz.pixelspacebase.actors.mobs.DM300;
import com.wafitz.pixelspacebase.actors.mobs.HullListener;
import com.wafitz.pixelspacebase.actors.mobs.ToughXeno;
import com.wafitz.pixelspacebase.actors.mobs.RupturedCrewSuit;
import com.wafitz.pixelspacebase.items.Bomb;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.armor.enhancements.Speed;
import com.wafitz.pixelspacebase.items.blasters.EMP;
import com.wafitz.pixelspacebase.items.blasters.HoverPodBlaster;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.MaintenanceLevel;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class HoverPodSystemsTest {

    @Test
    public void enhancementHeadingIncludesPodName() {
        Hero previous = SpacebaseRun.hero;
        try {
            SpacebaseRun.hero = new Hero();
            HoverPod pod = new HoverPod();
            pod.enhance(new Speed());
            String info = pod.info();
            assertTrue(info, info.contains("_enhanced speed hoverpod:_"));
            assertFalse(info.contains("%s"));
        } finally {
            SpacebaseRun.hero = previous;
        }
    }

    @Test
    public void podDisablesMeleeUntilRemoved() {
        Hero hero = new Hero();
        hero.belongings.weapon = new Dagger();
        hero.belongings.armor = new HoverPod();
        ToughXeno target = new ToughXeno();
        target.pos = hero.pos + 1;
        assertFalse(hero.canAttack(target));
        assertNull(hero.meleeWeapon());
        assertFalse(new Dagger().actions(hero).contains("EQUIP"));
        hero.belongings.armor = null;
        assertSame(hero.belongings.weapon, hero.meleeWeapon());
    }

    @Test
    public void attacksAndExplosionsCostIntegrityEvenWhenDamageExceedsHeroHealth() {
        Hero hero = new Hero();
        hero.HP = 10;
        HoverPod pod = new HoverPod();
        hero.belongings.armor = pod;
        int remaining = pod.integrity();
        for (Object source : new Object[]{new HullListener(), new RupturedCrewSuit(), new Bomb()}) {
            hero.damage(50, source);
            assertEquals(10, hero.HP);
            assertEquals(--remaining, pod.integrity());
        }
        hero.damage(50, new ToughXeno());
        assertEquals(remaining - 2, pod.integrity());
        hero.damage(50, new DM300());
        assertEquals(remaining - 5, pod.integrity());
        assertEquals(10, hero.HP);
        assertFalse(HoverPod.blocksImpact(new Hunger()));
        assertFalse(HoverPod.blocksImpact(new Poison()));
    }

    @Test
    public void kitAddsEachClassSpecialWithoutReplacingSuitSystems() {
        Hero hero = new Hero();
        hero.HP = 10;
        for (HeroClass type : HeroClass.values()) {
            hero.heroClass = type;
            for (Armor suit : new Armor[]{new Uniform(), new SpaceSuit(), new HunterSpaceSuit(),
                    damagedPod(), new Loader()}) {
                hero.belongings.armor = suit;
                suit.upgrade();
                int protection = suit.DRMax();
                int strength = suit.STRReq();
                HoverPodBlaster laser = HoverPod.equippedBlaster(hero);
                if (laser != null) laser.upgrade();
                suit.applyKit(type);

                assertSame(suit, hero.belongings.armor);
                assertEquals(6, hero.tier());
                assertEquals(protection, suit.DRMax());
                assertEquals(strength, suit.STRReq());
                assertTrue(suit.actions(hero).contains("SPECIAL"));
                assertEquals(suit instanceof SpaceSuit || suit instanceof HunterSpaceSuit, suit.providesLifeSupport());
                assertEquals(suit instanceof HunterSpaceSuit, suit.hasHunterTracking());
                assertEquals(suit instanceof HunterSpaceSuit, suit.actions(hero).contains("JETPACK_ON"));
                if (laser != null) {
                    assertTrue(hero.canPressFromAbove());
                    assertTrue(suit.actions(hero).contains("TORCH_ON"));
                    assertTrue(suit.actions(hero).contains("REPAIR_PARTS"));
                    assertEquals(11, HoverPod.equipped(hero).integrity());
                    assertSame(laser, HoverPod.equippedBlaster(hero));
                    assertEquals(1, laser.level());
                }
                hero.belongings.armor = null;
                assertFalse(suit.actions(hero).contains("SPECIAL"));
            }
        }
    }

    @Test
    public void savedKitRestoresTheClassSpecialAlongsideAnActiveTorchAndDamagedPod() {
        HashMap<String, Object> data = new HashMap<>();
        Bundle save = new Bundle() {
            @Override public void put(String key, int value) { data.put(key, value); }
            @Override public void put(String key, boolean value) { data.put(key, value); }
            @Override public void put(String key, Enum<?> value) { data.put(key, value); }
            @Override public void put(String key, Bundlable value) { data.put(key, value); }
            @Override public boolean contains(String key) { return data.containsKey(key); }
            @Override public int getInt(String key) { return contains(key) ? (int) data.get(key) : 0; }
            @Override public boolean getBoolean(String key) { return Boolean.TRUE.equals(data.get(key)); }
            @Override public Bundlable get(String key) { return (Bundlable) data.get(key); }
            @Override public <E extends Enum<E>> E getEnum(String key, Class<E> type) {
                return type.cast(data.get(key));
            }
        };
        HoverPod pod = damagedPod();
        pod.storeInBundle(save);
        save.put("torchOn", true);
        pod.restoreFromBundle(save);
        pod.applyKit(HeroClass.COMMANDER);
        data.clear();
        pod.storeInBundle(save);
        Hero hero = new Hero();
        hero.HP = 10;
        HoverPod restored = new HoverPod();
        restored.restoreFromBundle(save);
        hero.belongings.armor = restored;
        assertEquals(new SpaceWizard().image(), restored.image());
        assertTrue(restored.actions(hero).contains("SPECIAL"));
        assertTrue(restored.actions(hero).contains("TORCH_OFF"));
        assertTrue(restored.actions(hero).contains("REPAIR_PARTS"));
        assertEquals(10, restored.integrity());
    }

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
            laser.curCharges = 0;
            assertTrue(laser.actions(hero).contains("SHOOT"));
            assertNull(laser.status());
            assertEquals(1, laser.min(0));
            assertEquals(4, laser.max(0));
            assertEquals(7, laser.max(1));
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
