package com.wafitz.pixelspacebase.sprites;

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
        int cell = 12;
        level.map[cell] = Terrain.EMPTY;
        assertFalse(HeroSprite.exposed(level, cell));
        level.setVacuum(cell);
        assertTrue(HeroSprite.exposed(level, cell));
        level.setPressurized(cell);
        assertFalse(HeroSprite.exposed(level, cell));
        level.map[cell] = Terrain.CHASM;
        assertTrue(HeroSprite.exposed(level, cell));
        level.map[cell] = Terrain.OPEN_DOOR;
        level.setVacuum(cell + 1);
        assertTrue(HeroSprite.exposed(level, cell));
        level.map[cell] = Terrain.DOOR;
        assertFalse(HeroSprite.exposed(level, cell));
    }
}
