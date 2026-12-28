package com.wafitz.pixelspacebase.actors.hero;

import com.wafitz.pixelspacebase.sprites.CharSprite;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DeveloperRevivalTest {
    @Test
    public void debugHeroTakesDamageAndRevivesInPlace() {
        Hero hero = new Hero();
        hero.pos = 42;
        hero.sprite = new CharSprite() {
            @Override
            public void showStatus(int color, String text, Object... args) {}
        };
        hero.damage(3, this);
        assertEquals(hero.HT - 3, hero.HP);

        hero.damage(hero.HP, this);
        assertEquals(42, hero.pos);
        assertEquals(hero.HT, hero.HP);

        hero.HP = 0;
        hero.die(this);
        assertTrue(hero.isAlive());
        assertEquals(hero.HT, hero.HP);
    }
}
