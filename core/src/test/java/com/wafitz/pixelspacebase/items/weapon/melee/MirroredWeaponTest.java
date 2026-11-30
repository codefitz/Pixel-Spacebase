package com.wafitz.pixelspacebase.items.weapon.melee;

import com.wafitz.pixelspacebase.actors.hero.Hero;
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

    private Bundle savedWeapon(boolean mirrored) {
        return new Bundle() {
            @Override public boolean contains(String key) { return mirrored && "mirrored".equals(key); }
            @Override public boolean getBoolean(String key) { return contains(key); }
            @Override public int getInt(String key) { return "quantity".equals(key) ? 1 : 0; }
            @Override public Bundlable get(String key) { return null; }
            @Override public <E extends Enum<E>> E getEnum(String key, Class<E> type) {
                return Enum.valueOf(type, "NONE");
            }
        };
    }
}
