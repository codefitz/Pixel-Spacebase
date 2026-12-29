package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.blobs.ToxicGas;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.armor.Uniform;
import com.wafitz.pixelspacebase.levels.DeadEndLevel;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import org.junit.Test;

import static org.junit.Assert.*;

public class HeroHelmetTest {
    @Test public void helmetFollowsPressureAndOpenSpace() {
        Level level = new DeadEndLevel() {{
            width = height = 5;
            length = width * height;
            map = new int[length];
            vacuum = new boolean[length];
        }};
        Hero hero = new Hero();
        hero.heroClass = HeroClass.COMMANDER;
        hero.belongings.armor = new SpaceSuit();
        int cell = hero.pos = 12;
        level.map[cell] = Terrain.EMPTY;
        assertFalse(HeroSprite.needsHelmet(hero, level));
        Level previous = SpacebaseRun.level;
        try {
            SpacebaseRun.level = level;
            assertFalse(hero.immunities().contains(ToxicGas.class));
            level.setVacuum(cell);
            assertTrue(HeroSprite.needsHelmet(hero, level));
            assertTrue(hero.immunities().contains(ToxicGas.class));
            level.setPressurized(cell);
            assertFalse(hero.immunities().contains(ToxicGas.class));
        } finally {
            SpacebaseRun.level = previous;
        }
        assertFalse(HeroSprite.needsHelmet(hero, level));
        level.map[cell] = Terrain.CHASM;
        assertTrue(HeroSprite.needsHelmet(hero, level));
        hero.belongings.armor = new Uniform();
        assertFalse(HeroSprite.needsHelmet(hero, level));
        hero.belongings.armor = new SpaceSuit();
        hero.heroClass = HeroClass.DM3000;
        assertFalse(HeroSprite.needsHelmet(hero, level));
        hero.heroClass = HeroClass.COMMANDER;
        level.map[cell] = Terrain.OPEN_DOOR;
        level.setVacuum(cell + 1);
        assertTrue(HeroSprite.needsHelmet(hero, level));
        level.map[cell] = Terrain.DOOR;
        assertFalse(HeroSprite.needsHelmet(hero, level));
    }
}
