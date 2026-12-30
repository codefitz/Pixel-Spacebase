package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.watabou.utils.PathFinder;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Leonard;
import com.wafitz.pixelspacebase.items.blasters.EMP;
import com.wafitz.pixelspacebase.items.blasters.HoverPodBlaster;
import com.wafitz.pixelspacebase.items.blasters.LazerGun;
import com.wafitz.pixelspacebase.items.weapon.Weapon;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.DarkSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.EclipseSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.SpecialReforge;
import com.wafitz.pixelspacebase.items.weapon.melee.MeleeWeapon;
import com.wafitz.pixelspacebase.items.weapon.melee.HoloAxe;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonAxe;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightHammer;
import com.wafitz.pixelspacebase.items.weapon.melee.PhotonMaul;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonCleaver;
import com.wafitz.pixelspacebase.items.blasters.ShockBlaster;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import java.util.HashMap;
import org.junit.Test;
import org.junit.BeforeClass;
import org.junit.AfterClass;
import android.content.SharedPreferences;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import static org.junit.Assert.*;

public class WeaponReforgeTest {
    @Test public void twiceForgedBrightSaberKeepsFourteenStrengthUntilNextThreshold() {
        BrightSaber saber = new BrightSaber();
        BrightSaber donor = new BrightSaber();
        donor.level(3);
        Leonard.reinforce(saber, donor);
        Leonard.reinforce(saber, new Dagger());
        assertEquals(4, saber.level());
        assertEquals(14, saber.STRReq());
        int damage = saber.max();
        saber.upgrade();
        assertTrue(saber.max() > damage);
        assertEquals(14, saber.STRReq());
        saber.upgrade();
        assertEquals(13, saber.STRReq());
        saber.upgrade(8);
        assertEquals(14, saber.level());
        assertEquals(12, saber.STRReq());
        saber.upgrade();
        assertEquals(11, saber.STRReq());
    }

    @Test public void upgradesAfterForgingFollowNormalStrengthThresholds() {
        Dagger ordinary = new Dagger();
        Dagger forged = new Dagger();
        Leonard.reinforce(forged, new BrightSaber());
        int base = ordinary.STRReq();
        for (int reduction : new int[]{1, 1, 2, 2, 2, 3}) {
            ordinary.upgrade();
            forged.upgrade();
            assertEquals(base - reduction, ordinary.STRReq());
            assertEquals(base - reduction - 1, forged.STRReq());
        }
    }

    private static Field preferencesField;
    private static Object preferences;
    private static Object originalPreferences;

    @BeforeClass public static void providePreferencesWithoutAnAndroidActivity() throws Exception {
        Class<?> type = Class.forName("com.wafitz.pixelspacebase.Preferences");
        preferences = type.getEnumConstants()[0];
        preferencesField = type.getDeclaredField("prefs");
        preferencesField.setAccessible(true);
        originalPreferences = preferencesField.get(preferences);
        SharedPreferences fixture = (SharedPreferences) Proxy.newProxyInstance(
                SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
                (proxy, method, arguments) -> {
                    if ("getString".equals(method.getName())) {
                        return "language".equals(arguments[0]) ? "en" : arguments[1];
                    }
                    throw new AssertionError("Unexpected preference call: " + method.getName());
                });
        preferencesField.set(preferences, fixture);
    }

    @AfterClass public static void restorePreferences() throws Exception {
        if (preferencesField != null) preferencesField.set(preferences, originalPreferences);
    }

    private MeleeWeapon forge(MeleeWeapon first, MeleeWeapon second) {
        assertNull(Leonard.verify(first, second));
        return SpecialReforge.recipe(first, second).forge((MeleeWeapon) Leonard.reforgeSurvivor(first, second));
    }

    @Test public void holoAxeRecipesWorkInBothOrders() {
        HoloAxe holo = new HoloAxe();
        holo.identify();
        holo.level(3);
        holo.convert = Weapon.Convert.LIGHT;
        for (MeleeWeapon partner : new MeleeWeapon[]{new UltonAxe(), new BrightHammer()}) {
            partner.identify();
            for (MeleeWeapon result : new MeleeWeapon[]{forge(holo, partner), forge(partner, holo)}) {
                assertEquals(partner instanceof UltonAxe ? UltonCleaver.class : PhotonMaul.class, result.getClass());
                assertEquals(6, result.tier);
                assertEquals(4, result.level());
                assertEquals(Weapon.Convert.LIGHT, result.convert);
                assertTrue(result.isIdentified());
                assertNull(SpecialReforge.recipe(holo, result));
            }
        }
        assertEquals(new UltonAxe().STRReq(0), new UltonCleaver().STRReq(0));
        assertTrue(new PhotonMaul().STRReq(0) < new UltonCleaver().STRReq(0));
        assertNotEquals(new PhotonMaul().image, new UltonCleaver().image);
        assertNull(SpecialReforge.recipe(new UltonAxe(), new BrightHammer()));
    }

    @Test public void acceptsEitherSelectionOrderAndKeepsStrongerWeaponProperties() {
        BrightSaber bright = new BrightSaber();
        DarkSaber dark = new DarkSaber();
        bright.identify();
        dark.identify();
        dark.level(4);
        dark.convert = Weapon.Convert.LIGHT;
        assertNull(Leonard.verify(bright, dark));
        assertNull(Leonard.verify(dark, bright));
        for (MeleeWeapon result : new MeleeWeapon[]{
                forge(bright, dark), forge(dark, bright)}) {
            assertEquals(5, result.level());
            assertEquals(5, result.tier);
            assertEquals(dark.STRReq() - 1, result.STRReq());
            assertEquals(Weapon.Convert.LIGHT, result.convert);
            assertTrue(result.isIdentified());
            assertTrue(result.max(5) > bright.max(5));
            assertTrue(result.max(5) > dark.max(5));
        }
        assertEquals(4, dark.level());
        assertEquals(0, bright.level());
    }

    @Test public void cleaveOnlyHitsNearbyHostilesOnAKill() {
        Hero hero = new Hero();
        hero.belongings.weapon = new UltonCleaver();
        hero.pos = 50;
        hero.HP = 20;
        Mob victim = new Mob() {};
        Mob nearby = new Mob() {
            @Override public void damage(int amount, Object source) { HP -= amount; }
        };
        nearby.HP = 20;
        nearby.pos = 51;
        int[] previous = PathFinder.NEIGHBOURS8;
        try {
            PathFinder.NEIGHBOURS8 = new int[]{1};
            Actor.chars().add(nearby);
            victim.HP = 1;
            hero.afterWeaponHit(victim, 10);
            assertEquals(20, nearby.HP);
            victim.HP = 0;
            hero.afterWeaponHit(victim, 10);
            assertEquals(15, nearby.HP);
            nearby.ally = true;
            hero.afterWeaponHit(victim, 10);
            assertEquals(15, nearby.HP);
        } finally {
            Actor.chars().remove(nearby);
            PathFinder.NEIGHBOURS8 = previous;
        }
    }

    @Test public void recipeDoesNotTreatFusedWeaponAsAnotherDarkSaber() {
        assertNull(SpecialReforge.recipe(new EclipseSaber(), new BrightSaber()));
        assertNull(SpecialReforge.recipe(new BrightSaber(), new BrightSaber()));
    }

    @Test public void leftWeaponSurvivesEvenWhenRightIsEquipped() {
        Hero previous = SpacebaseRun.hero;
        try {
            SpacebaseRun.hero = new Hero();
            Dagger equipped = new Dagger();
            SpacebaseRun.hero.belongings.weapon = equipped;
            for (Item spare : new Item[]{new BrightSaber(), new Dagger()}) {
                spare.level(2);
                assertSame(spare, Leonard.reforgeSurvivor(spare, equipped));
                assertSame(equipped, Leonard.reforgeSurvivor(equipped, spare));
            }
        } finally {
            SpacebaseRun.hero = previous;
        }
    }

    @Test public void loaderArmSurvivesReinforcementInEitherSlot() {
        Hero previous = SpacebaseRun.hero;
        try {
            SpacebaseRun.hero = new Hero();
            LoaderArm arm = new LoaderArm();
            Dagger donor = new Dagger();
            arm.identify();
            donor.level(2);
            donor.identify();
            assertNull(Leonard.verify(arm, donor));
            assertNull(Leonard.verify(donor, arm));
            Leonard.reinforce(arm, donor);
            assertEquals(3, arm.level());
            for (MeleeWeapon equipped : new MeleeWeapon[]{arm, donor}) {
                SpacebaseRun.hero.belongings.weapon = equipped;
                assertSame(arm, Leonard.reforgeSurvivor(arm, donor));
                assertSame(arm, Leonard.reforgeSurvivor(donor, arm));
            }
            assertNotNull(Leonard.verify(arm, new LazerGun().identify()));
            assertNotNull(Leonard.verify(arm, new DM3000Launcher().identify()));
        } finally {
            SpacebaseRun.hero = previous;
        }
    }

    @Test public void leftWeaponInheritsBetterDamageOrGetsOneUpgrade() {
        Dagger dagger = new Dagger();
        BrightSaber saber = new BrightSaber();
        assertSame(dagger, Leonard.reforgeSurvivor(dagger, saber));
        int strength = dagger.STRReq();
        Leonard.reinforce(dagger, saber);
        assertEquals(strength - 1, dagger.STRReq());
        assertEquals(saber.min(), dagger.min());
        assertEquals(saber.max(), dagger.max());

        Bundle save = new Bundle() {
            final HashMap<String, Object> values = new HashMap<>();
            @Override public boolean contains(String key) { return values.containsKey(key); }
            @Override public void put(String key, int value) { values.put(key, value); }
            @Override public void put(String key, boolean value) { values.put(key, value); }
            @Override public void put(String key, Enum<?> value) { values.put(key, value); }
            @Override public void put(String key, Bundlable value) { values.put(key, value); }
            @Override public int getInt(String key) { return (int) values.getOrDefault(key, 0); }
            @Override public boolean getBoolean(String key) { return Boolean.TRUE.equals(values.get(key)); }
            @Override public Bundlable get(String key) { return (Bundlable) values.get(key); }
            @Override public <E extends Enum<E>> E getEnum(String key, Class<E> type) {
                return type.cast(values.get(key));
            }
        };
        dagger.storeInBundle(save);
        Dagger restored = new Dagger();
        restored.restoreFromBundle(save);
        assertEquals(strength - 1, restored.STRReq());
        assertEquals(saber.min(), restored.min());
        assertEquals(saber.max(), restored.max());
        Leonard.reinforce(restored, saber);
        assertEquals(1, restored.level());
        assertTrue(restored.max() > saber.max());
        Leonard.reinforce(restored, new Dagger());
        assertEquals(2, restored.level());
        assertEquals(strength - 3, restored.STRReq());

        saber.level(15);
        Leonard.reinforce(restored, saber);
        assertEquals(strength - 4, restored.STRReq());
    }

    @Test public void cuttingLaserCannotBeForgedInEitherSlot() {
        Item mounted = new HoverPodBlaster().identify();
        Item blaster = new LazerGun().identify();
        assertNotNull(Leonard.verify(mounted, blaster));
        assertNotNull(Leonard.verify(blaster, mounted));
    }

    @Test public void leftBlasterSurvivesAndInheritsBetterStats() {
        Item laser = new LazerGun().identify();
        Item repairBlaster = new EMP().identify();
        assertNull(Leonard.verify(laser, repairBlaster));
        assertSame(laser, Leonard.reforgeSurvivor(laser, repairBlaster));
        assertSame(repairBlaster, Leonard.reforgeSurvivor(repairBlaster, laser));

        repairBlaster.level(1);
        assertSame(laser, Leonard.reforgeSurvivor(laser, repairBlaster));
        Leonard.reinforce(laser, repairBlaster);
        assertEquals(1, laser.level());
        LazerGun gun = new LazerGun();
        ShockBlaster shock = new ShockBlaster();
        Leonard.reinforce(gun, shock);
        assertEquals(shock.min(), gun.min());
        assertEquals(shock.max(), gun.max());
    }

    @Test public void differentWeaponsStillRequireCompatibleTypesAndWorkingIdentifiedInputs() {
        Item dagger = new Dagger().identify();
        Item saber = new BrightSaber();
        assertNotNull(Leonard.verify(dagger, new LazerGun().identify()));
        assertNotNull(Leonard.verify(dagger, new DM3000Launcher().identify()));
        assertNotNull(Leonard.verify(dagger, dagger));
        assertNotNull(Leonard.verify(dagger, saber));

        saber.identify();
        saber.malfunctioning = true;
        assertNotNull(Leonard.verify(dagger, saber));
        saber.malfunctioning = false;
        saber.level(-1);
        assertNotNull(Leonard.verify(dagger, saber));
    }
}
