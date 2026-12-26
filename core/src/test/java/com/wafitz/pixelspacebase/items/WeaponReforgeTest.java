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
import org.junit.Test;
import org.junit.BeforeClass;
import org.junit.AfterClass;
import android.content.SharedPreferences;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import static org.junit.Assert.*;

public class WeaponReforgeTest {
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

    @Test public void equippedWeaponKeepsItsIdentityAndGetsTheHigherLevelPlusOne() {
        Hero previous = SpacebaseRun.hero;
        try {
            SpacebaseRun.hero = new Hero();
            Dagger equipped = new Dagger();
            SpacebaseRun.hero.belongings.weapon = equipped;
            for (Item spare : new Item[]{new BrightSaber(), new Dagger()}) {
                spare.level(2);
                assertSame(equipped, Leonard.reforgeSurvivor(spare, equipped));
                assertSame(equipped, Leonard.reforgeSurvivor(equipped, spare));
                assertEquals(3, Leonard.reforgeLevel(equipped, spare));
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
            assertEquals(3, Leonard.reforgeLevel(arm, donor));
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

    @Test public void differentMeleeWeaponsUseLevelThenTier() {
        Item dagger = new Dagger().identify();
        Item saber = new BrightSaber().identify();
        assertNull(Leonard.verify(dagger, saber));
        assertSame(saber, Leonard.reforgeSurvivor(dagger, saber));
        assertSame(saber, Leonard.reforgeSurvivor(saber, dagger));

        dagger.level(2);
        assertSame(dagger, Leonard.reforgeSurvivor(saber, dagger));
        assertSame(dagger, Leonard.reforgeSurvivor(dagger, saber));
    }

    @Test public void cuttingLaserCannotBeForgedInEitherSlot() {
        Item mounted = new HoverPodBlaster().identify();
        Item blaster = new LazerGun().identify();
        assertNotNull(Leonard.verify(mounted, blaster));
        assertNotNull(Leonard.verify(blaster, mounted));
    }

    @Test public void differentBlastersUseLevelThenSelectionOrder() {
        Item laser = new LazerGun().identify();
        Item repairBlaster = new EMP().identify();
        assertNull(Leonard.verify(laser, repairBlaster));
        assertSame(laser, Leonard.reforgeSurvivor(laser, repairBlaster));
        assertSame(repairBlaster, Leonard.reforgeSurvivor(repairBlaster, laser));

        repairBlaster.level(1);
        assertSame(repairBlaster, Leonard.reforgeSurvivor(laser, repairBlaster));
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
