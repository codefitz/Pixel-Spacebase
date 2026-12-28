package com.wafitz.pixelspacebase.actors.hero;

import com.wafitz.pixelspacebase.actors.buffs.YRescueJourney;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class DeveloperRevivalTest {
    @Test
    public void lethalDamageLetsTheRescueDetermineRecoveryHealth() {
        Hero hero = new Hero();
        hero.pos = 42;
        hero.sprite = new CharSprite() {
            @Override
            public void showStatus(int color, String text, Object... args) {}
        };
        hero.damage(3, this);
        assertEquals(hero.HT - 3, hero.HP);

        hero.buffs().add(new YRescueJourney() {
            @Override
            public boolean rescueLethalDefeat() {
                hero.HP = 1;
                return true;
            }
        });
        hero.damage(hero.HP, this);
        assertEquals(1, hero.HP);
    }
}
