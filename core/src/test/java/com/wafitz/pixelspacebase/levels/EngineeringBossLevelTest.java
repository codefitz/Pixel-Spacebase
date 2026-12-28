package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.mobs.DM300;
import com.wafitz.pixelspacebase.actors.mobs.DM800;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.levels.features.Sign;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.DM800Sprite;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import org.junit.Test;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.Assert.*;

public class EngineeringBossLevelTest {

    @Test
    public void dm300UntilFirstClearThenDM800AndForDM3000Players() throws Exception {
        Field global = Badges.class.getDeclaredField("global");
        global.setAccessible(true);
        Object previous = global.get(null);
        Hero hero = SpacebaseRun.hero;
        try {
            HashSet<Badges.Badge> badges = new HashSet<>();
            global.set(null, badges);
            SpacebaseRun.hero = new Hero();
            EngineeringBossLevel level = new EngineeringBossLevel();

            SpacebaseRun.hero.heroClass = HeroClass.COMMANDER;
            assertFalse(level.isDM800Fight());
            assertTrue(level.createBoss() instanceof DM300);

            SpacebaseRun.hero.heroClass = HeroClass.DM3000;
            assertTrue(level.isDM800Fight());
            assertTrue(level.createBoss() instanceof DM800);

            badges.add(Badges.Badge.BOSS_SLAIN_3);
            for (HeroClass heroClass : HeroClass.values()) {
                SpacebaseRun.hero.heroClass = heroClass;
                assertTrue(level.isDM800Fight());
                Mob boss = level.createBoss();
                assertTrue(boss instanceof DM800);
            }
        } finally {
            global.set(null, previous);
            SpacebaseRun.hero = hero;
        }
    }

    @Test
    public void dm800HasBossMachinePropertiesDistinctMessagesAndSpriteAsset() throws Exception {
        DM300 dm300 = new DM300();
        DM800 dm800 = new DM800();

        assertEquals(220, dm800.HP);
        assertEquals(DM800Sprite.class, dm800.spriteClass);
        assertTrue(dm800.properties().contains(Char.Property.BOSS));
        assertTrue(dm800.properties().contains(Char.Property.MACHINE));
        assertNotEquals(dm300.name, dm800.name);
        assertNotEquals(dm300.description(), dm800.description());

        for (String key : new String[]{
                "name", "desc", "notice", "overdrive", "defeated",
                "target_locked", "lock_on", "laser_kill", "rankings_desc"
        }) {
            assertNotEquals(key, "!!!NO TEXT FOUND!!!", Messages.get(DM800.class, key));
        }
        assertNotEquals("!!!NO TEXT FOUND!!!", Messages.get(Sign.class, "tip_15_dm800"));

        try (DataInputStream png = new DataInputStream(new FileInputStream("src/main/assets/dm800.png"))) {
            assertEquals(0x89504E470D0A1A0AL, png.readLong());
            assertEquals(13, png.readInt());
            assertEquals(0x49484452, png.readInt());
            assertEquals(320, png.readInt());
            assertEquals(264, png.readInt());
            assertEquals(8, png.readUnsignedByte());
            assertEquals(6, png.readUnsignedByte());
        }
    }

    @Test
    public void dm800TracksLaserStateAndOverdriveAcrossBundles() {
        DM800 dm800 = new DM800();
        assertFalse(dm800.isOverdrive());

        dm800.HP = dm800.HT / 2;
        assertTrue(dm800.isOverdrive());

        dm800.beamCharged = true;
        MapBundle bundle = new MapBundle();
        dm800.storeInBundle(bundle);

        DM800 restored = new DM800();
        restored.restoreFromBundle(bundle);
        assertTrue(restored.beamCharged);
        assertTrue(restored.isOverdrive());
        assertEquals(dm800.HP, restored.HP);
    }

    @Test
    public void dm800CanShootLasersAtRangeAndChargeHeavyBeam() throws Exception {
        Level previousLevel = SpacebaseRun.level;
        boolean[] previousVisible = SpacebaseRun.visible;
        Char target = null;
        DM800 dm800 = null;
        try {
            Level arena = new Level() {
                @Override protected boolean build() {
                    Arrays.fill(map, Terrain.EMPTY);
                    for (int x = 0; x < width(); x++) {
                        map[x] = Terrain.WALL;
                        map[(height() - 1) * width() + x] = Terrain.WALL;
                    }
                    for (int y = 0; y < height(); y++) {
                        map[y * width()] = Terrain.WALL;
                        map[y * width() + width() - 1] = Terrain.WALL;
                    }
                    return true;
                }
                @Override protected void decorate() {}
                @Override protected void createMobs() {}
                @Override protected void createItems() {}
            };
            arena.create();
            SpacebaseRun.level = arena;
            SpacebaseRun.visible = new boolean[arena.length()];
            Arrays.fill(Level.fieldOfView, true);

            final int[] lastDamage = {0};
            target = new Char() {
                { HP = HT = 200; }
                @Override public int defenseSkill(Char enemy) { return 0; }
                @Override public void damage(int dmg, Object src) {
                    lastDamage[0] = dmg;
                    HP = Math.max(0, HP - dmg);
                }
            };
            target.pos = 5 + 5 * arena.width();

            dm800 = new DM800();
            dm800.pos = 1 + 5 * arena.width();
            Actor.chars().add(target);
            Actor.chars().add(dm800);

            Method canAttack = DM800.class.getDeclaredMethod("canAttack", Char.class);
            canAttack.setAccessible(true);
            Method doAttack = DM800.class.getDeclaredMethod("doAttack", Char.class);
            doAttack.setAccessible(true);

            // Quick ranged laser shot while heavy beam is on cooldown
            assertTrue((Boolean) canAttack.invoke(dm800, target));
            assertFalse(dm800.beamCharged);
            assertTrue((Boolean) doAttack.invoke(dm800, target));
            assertFalse(dm800.beamCharged);
            assertTrue("Expected quick laser damage", lastDamage[0] >= 14 && lastDamage[0] <= 21);

            // Heavy piercing laser charges on cooldown == 0, then fires next turn
            Field beamCooldown = DM800.class.getDeclaredField("beamCooldown");
            beamCooldown.setAccessible(true);
            beamCooldown.setInt(dm800, 0);

            lastDamage[0] = 0;
            assertTrue((Boolean) canAttack.invoke(dm800, target));
            assertTrue((Boolean) doAttack.invoke(dm800, target));
            assertTrue(dm800.beamCharged);
            assertEquals(0, lastDamage[0]);

            assertTrue((Boolean) canAttack.invoke(dm800, target));
            assertTrue((Boolean) doAttack.invoke(dm800, target));
            assertFalse(dm800.beamCharged);
            assertTrue("Expected heavy laser damage", lastDamage[0] >= 24 && lastDamage[0] <= 34);
            assertTrue(beamCooldown.getInt(dm800) >= 2);
        } finally {
            if (target != null) Actor.chars().remove(target);
            if (dm800 != null) Actor.chars().remove(dm800);
            SpacebaseRun.level = previousLevel;
            SpacebaseRun.visible = previousVisible;
        }
    }

    private static class MapBundle extends Bundle {
        private final Map<String, Object> values = new HashMap<>();

        @Override public boolean contains(String key) { return values.containsKey(key); }
        @Override public void put(String key, int value) { values.put(key, value); }
        @Override public void put(String key, float value) { values.put(key, value); }
        @Override public void put(String key, boolean value) { values.put(key, value); }
        @Override public void put(String key, String value) { values.put(key, value); }
        @Override public void put(String key, Collection<? extends Bundlable> collection) { values.put(key, collection); }
        @Override public int getInt(String key) { return values.containsKey(key) ? (Integer) values.get(key) : 0; }
        @Override public float getFloat(String key) { return values.containsKey(key) ? (Float) values.get(key) : 0f; }
        @Override public boolean getBoolean(String key) { return values.containsKey(key) && (Boolean) values.get(key); }
        @Override public String getString(String key) { return values.containsKey(key) ? (String) values.get(key) : ""; }
        @Override @SuppressWarnings("unchecked")
        public Collection<Bundlable> getCollection(String key) {
            return values.containsKey(key) ? (Collection<Bundlable>) values.get(key) : Collections.emptyList();
        }
    }
}
