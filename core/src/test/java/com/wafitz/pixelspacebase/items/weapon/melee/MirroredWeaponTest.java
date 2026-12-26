package com.wafitz.pixelspacebase.items.weapon.melee;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.weapon.Weapon.Convert;
import com.wafitz.pixelspacebase.items.weapon.enhancements.Blazing;
import com.wafitz.pixelspacebase.items.weapon.enhancements.Chilling;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import org.junit.Test;

import static org.junit.Assert.*;

public class MirroredWeaponTest {

    @Test public void restoredMirrorStaysInWeaponSlotAndLegacyWeaponCanStillBeStudied() {
        Hero hero = new Hero();
        BrightHammer hammer = new BrightHammer();
        hammer.restoreFromBundle(savedWeapon(true));
        hero.belongings.weapon = hammer;

        assertTrue(hammer.isMirrored());
        assertFalse(hammer.bones);
        assertTrue(hammer.actions(hero).isEmpty());
        assertFalse(hammer.doUnequip(hero, true));
        assertSame(hammer, hero.belongings.weapon);

        BrightSaber legacy = new BrightSaber();
        legacy.restoreFromBundle(savedWeapon(false));
        assertFalse(legacy.isMirrored());
        assertTrue(legacy.actions(hero).contains("STUDY"));
        assertTrue(legacy.actions(hero).contains("THROW"));
        assertFalse(legacy.doEquip(hero));
        assertSame(hammer, hero.belongings.weapon);
    }

    @Test public void onlyEquippedShapeshifterWeaponsAndRestoredMirrorsShowAsShapes() {
        Hero previous = SpacebaseRun.hero;
        try {
            Hero hero = SpacebaseRun.hero = new Hero();
            Dagger dagger = new Dagger();
            String desc = dagger.desc();
            hero.belongings.weapon = dagger;
            assertEquals("Dagger-shape", dagger.name());
            assertEquals(0x36E65C, dagger.glowing().color);
            assertTrue(dagger.desc().contains("The Shapeshifter has mimicked this weapon."));
            hero.heroClass = HeroClass.CAPTAIN;
            assertEquals("Dagger", dagger.name());
            assertNull(dagger.glowing());
            assertEquals(desc, dagger.desc());

            hero.heroClass = HeroClass.SHAPESHIFTER;
            hero.belongings.weapon = null;
            assertEquals("Dagger", dagger.name());
            dagger.restoreFromBundle(savedWeapon(true));
            assertEquals("Dagger-shape", dagger.name());
            assertEquals(0x36E65C, dagger.glowing().color);
        } finally {
            SpacebaseRun.hero = previous;
        }
    }

    @Test public void firstStudyUpgradesTheConsumedWeaponOnce() {
        Hero hero = new Hero();
        Dagger dagger = new Dagger();
        dagger.level(2);
        hero.belongings.backpack.items.add(dagger);
        dagger.study(hero);
        assertSame(dagger, hero.belongings.weapon);
        assertEquals(3, dagger.level());
        dagger.study(hero);
        assertEquals(3, dagger.level());
    }

    @Test public void studyingUpgradesInheritedDamageButChangesFormAndAcceptsNewEffects() {
        Hero hero = new Hero();
        Dagger dagger = new Dagger();
        dagger.restoreFromBundle(savedWeapon(true));
        dagger.level(9);
        dagger.enhance(new Blazing());
        hero.belongings.weapon = dagger;

        BrightHammer hammer = new BrightHammer();
        hero.belongings.backpack.items.add(hammer);
        hammer.study(hero);
        assertSame(hammer, hero.belongings.weapon);
        assertTrue(hammer.isMirrored());
        assertEquals(10, hammer.level());
        assertEquals(11, hammer.min());
        assertEquals(32, hammer.max()); // Inherited 26 plus one hammer upgrade.
        assertEquals(dagger.STRReq(), hammer.STRReq());
        assertSame(dagger.enhancement, hammer.enhancement);

        Knuckles fast = new Knuckles();
        fast.enhance(new Chilling());
        hero.belongings.backpack.items.add(fast);
        fast.study(hero);
        assertTrue(fast.DLY < hammer.DLY);
        assertEquals(33, fast.max());
        assertTrue(fast.hasEnhance(Chilling.class));
        fast.safeUpgrade();
        assertEquals(34, fast.max());

        UltonAxe axe = new UltonAxe();
        hero.belongings.backpack.items.add(axe);
        axe.study(hero);
        assertEquals(46, axe.max());
        assertEquals(13, axe.level());
        assertSame(fast.enhancement, axe.enhancement);
    }

    @Test public void changingTuningKeepsDisplayedDamageAndSavedAdjustments() {
        Hero hero = new Hero();
        Spear spear = new Spear();
        spear.restoreFromBundle(savedWeapon(true));
        spear.convert = Convert.HEAVY;
        hero.belongings.weapon = spear;
        Knuckles fast = new Knuckles();
        fast.convert = Convert.LIGHT;
        hero.belongings.backpack.items.add(fast);
        fast.study(hero);
        assertEquals(31, fast.convert.damageFactor(fast.max()));
        assertEquals(4, fast.convert.damageFactor(fast.min()));

        Bundle saved = savedWeapon(false);
        fast.storeInBundle(saved);
        Knuckles restored = new Knuckles();
        restored.restoreFromBundle(saved);
        assertTrue(restored.isMirrored());
        assertEquals(fast.convert, restored.convert);
        assertEquals(fast.min(), restored.min());
        assertEquals(fast.max(), restored.max());
    }

    private Bundle savedWeapon(boolean mirrored) {
        return new Bundle() {
            final java.util.Map<String, Object> values = new java.util.HashMap<>();
            { values.put("mirrored", mirrored); values.put("quantity", 1); }
            @Override public boolean contains(String key) { return values.containsKey(key); }
            @Override public void put(String key, boolean value) { values.put(key, value); }
            @Override public void put(String key, int value) { values.put(key, value); }
            @Override public void put(String key, Enum<?> value) { values.put(key, value); }
            @Override public boolean getBoolean(String key) { return Boolean.TRUE.equals(values.get(key)); }
            @Override public int getInt(String key) { return (Integer) values.getOrDefault(key, 0); }
            @Override public Bundlable get(String key) { return null; }
            @Override public <E extends Enum<E>> E getEnum(String key, Class<E> type) {
                return Enum.valueOf(type, values.getOrDefault(key, "NONE").toString());
            }
        };
    }
}
