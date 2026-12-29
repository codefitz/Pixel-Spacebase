package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.blasters.MissileBlaster;
import com.wafitz.pixelspacebase.items.food.AlienPod;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.modules.PowerModule;
import com.wafitz.pixelspacebase.items.plasmids.HealingPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.melee.Knuckles;
import com.wafitz.pixelspacebase.items.weapon.missiles.Dart;
import com.wafitz.pixelspacebase.items.weapon.missiles.HunterDisc;
import org.junit.Test;

import static org.junit.Assert.*;

public class StarterTest {
    @Test public void startingGear() {
        Hero previous = SpacebaseRun.hero;
        try {
            for (HeroClass type : HeroClass.values()) {
                Upgrade.initLabels();
                Plasmid.initColors();
                Module.initGems();
                SpacebaseRun.quickslot.reset();
                Hero hero = SpacebaseRun.hero = new Hero() {
                    // Skip Android actor scheduling for the launcher charger.
                    @Override public void add(Buff buff) {}
                };
                type.initHero(hero);
                assertNull(hero.belongings.misc1);
                switch (type) {
                    case COMMANDER:
                    case SHAPESHIFTER:
                        assertTrue(hero.belongings.weapon instanceof Dagger);
                        Dart darts = hero.belongings.getItem(Dart.class);
                        assertEquals(8, darts.quantity());
                        assertEquals(0, SpacebaseRun.quickslot.getSlot(darts));
                        if (type == HeroClass.COMMANDER)
                            assertEquals(1, hero.belongings.getItem(PowerModule.class).level());
                        else
                            assertNull(hero.belongings.getItem(AlienPod.class).plasmidAttrib);
                        break;
                    case DM3000:
                        assertEquals(MissileBlaster.class, ((DM3000Launcher) hero.belongings.weapon).blasterClass());
                        assertNotNull(hero.belongings.getItem(Dagger.class));
                        break;
                    case CAPTAIN:
                        assertTrue(hero.belongings.weapon instanceof Knuckles);
                        assertNotNull(hero.belongings.getItem(HunterDisc.class));
                        assertNotNull(hero.belongings.getItem(HealingPlasmid.class));
                        break;
                }
            }
        } finally {
            SpacebaseRun.hero = previous;
            SpacebaseRun.quickslot.reset();
        }
    }
}
