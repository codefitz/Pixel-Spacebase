package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.watabou.utils.PathFinder;
import static org.junit.Assert.assertNull;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.Plasma;
import com.wafitz.pixelspacebase.actors.mobs.ContainmentMass;
import com.wafitz.pixelspacebase.actors.blobs.Fire;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Burning;
import com.wafitz.pixelspacebase.actors.buffs.Frost;
import com.wafitz.pixelspacebase.items.blasters.FreezeThrower;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PlasmaFloorTest {

    @Test
    public void onlyFlyingHeroCanCrossPlasmaEnRoute() {
        Level previousLevel = SpacebaseRun.level;
        Hero previousHero = SpacebaseRun.hero;
        boolean[] previousAvoid = Level.avoid;
        try {
            Level level = SpacebaseRun.level = new TestPlasmaLevel(6, 5);
            Hero hero = SpacebaseRun.hero = new Hero();
            PathFinder.setMapSize(level.width(), level.height());
            boolean[] pass = new boolean[level.length()];
            boolean[] visible = new boolean[level.length()];
            pass[13] = pass[14] = pass[15] = pass[8] = true;
            level.map[14] = Terrain.WATER;
            assertEquals(8, (int) SpacebaseRun.findPath(hero, 13, 15, pass, visible).getFirst());
            pass[8] = false;
            Level.avoid = new boolean[level.length()];
            hero.flying = true;
            assertEquals(14, (int) SpacebaseRun.findPath(hero, 13, 15, pass, visible).getFirst());
            hero.flying = false;
            assertNull(SpacebaseRun.findPath(hero, 13, 15, pass, visible));
            assertEquals(14, (int) SpacebaseRun.findPath(hero, 13, 14, pass, visible).getFirst());
            level.map[15] = Terrain.WATER;
            assertNull(SpacebaseRun.findPath(hero, 13, 15, pass, visible));
            pass[8] = true;
            assertEquals(8, (int) SpacebaseRun.findPath(hero, 13, 15, pass, visible).getFirst());
            pass[8] = false;
            level.map[15] = Terrain.EMPTY;
            level.map[14] = Terrain.STABILIZED_PLASMA;
            assertEquals(14, (int) SpacebaseRun.findPath(hero, 13, 15, pass, visible).getFirst());
        } finally {
            Level.avoid = previousAvoid;
            SpacebaseRun.hero = previousHero;
            SpacebaseRun.level = previousLevel;
            if (previousLevel != null) PathFinder.setMapSize(previousLevel.width(), previousLevel.height());
        }
    }

    @Test
    public void plasmaSparesBossesAndHostileEnemiesFromDeckTwenty() {
        Level previousLevel = SpacebaseRun.level;
        int previousDepth = SpacebaseRun.depth;
        ContainmentMass.Larva enemy = new ContainmentMass.Larva() {
            @Override public void damage(int damage, Object source) { HP -= damage; }
        };
        enemy.pos = 14;
        enemy.HP = 100;
        Actor.chars().add(enemy);
        try {
            Level level = SpacebaseRun.level = new TestPlasmaLevel(6, 5);
            level.heaps = new TestCells<>();
            level.map[enemy.pos] = Terrain.WATER;
            Plasma plasma = new Plasma();
            plasma.device(level, enemy.pos, 1);

            SpacebaseRun.depth = 19;
            plasma.act();
            assertEquals(75, enemy.HP);
            SpacebaseRun.depth = 20;
            plasma.act();
            assertEquals(75, enemy.HP);
            enemy.hostile = false;
            plasma.act();
            assertEquals(50, enemy.HP);
            enemy.properties().add(Char.Property.BOSS);
            plasma.act();
            assertEquals(50, enemy.HP);
        } finally {
            Actor.chars().remove(enemy);
            SpacebaseRun.depth = previousDepth;
            SpacebaseRun.level = previousLevel;
        }
    }

    @Test
    public void stabilisedPlasmaBecomesPassableWeakPlatingThatExplosionsRupture() {
        Level previousLevel = SpacebaseRun.level;
        boolean[] previousPassable = Level.passable;
        boolean[] previousLosBlocking = Level.losBlocking;
        boolean[] previousFlamable = Level.flamable;
        boolean[] previousSecret = Level.secret;
        boolean[] previousSolid = Level.solid;
        boolean[] previousAvoid = Level.avoid;
        boolean[] previousWater = Level.water;
        boolean[] previousPit = Level.pit;

        try {
            TestPlasmaLevel level = new TestPlasmaLevel(6, 5);
            level.heaps = new TestCells<>();
            int cell = 2 + 2 * level.width();
            level.map[cell] = level.map[cell + 1] = level.map[cell + 2] = Terrain.WATER;
            SpacebaseRun.level = level;
            Level.passable = new boolean[level.length()];
            Level.losBlocking = new boolean[level.length()];
            Level.flamable = new boolean[level.length()];
            Level.secret = new boolean[level.length()];
            Level.solid = new boolean[level.length()];
            Level.avoid = new boolean[level.length()];
            Level.water = new boolean[level.length()];
            Level.pit = new boolean[level.length()];

            new TestFreezeThrower().onZap(new Ballistica(cell - 1, cell + 1, Ballistica.STOP_TARGET));
            assertEquals(Terrain.STABILIZED_PLASMA, level.map[cell + 1]);
            assertTrue(level.isPlasmaCell(cell + 2));
            assertEquals(Terrain.STABILIZED_PLASMA, level.map[cell]);
            assertTrue(Level.passable[cell]);
            assertFalse(Level.water[cell]);
            assertFalse(level.isPlasmaCell(cell));

            int self = cell + 2;
            Ballistica shot = new Ballistica(self, self, Ballistica.MAGIC_BOLT);
            assertEquals(self, shot.collisionPos.intValue());
            new TestFreezeThrower().onZap(shot);
            assertEquals(Terrain.STABILIZED_PLASMA, level.map[self]);

            assertTrue(level.rupturePlasmaFloor(cell));
            assertEquals(Terrain.CHASM, level.map[cell]);
            assertFalse(Level.passable[cell]);
        } finally {
            SpacebaseRun.level = previousLevel;
            Level.passable = previousPassable;
            Level.losBlocking = previousLosBlocking;
            Level.flamable = previousFlamable;
            Level.secret = previousSecret;
            Level.solid = previousSolid;
            Level.avoid = previousAvoid;
            Level.water = previousWater;
            Level.pit = previousPit;
        }
    }

    @Test
    public void freezeLastsThroughNextActionPlusOnePerUpgrade() {
        Level previousLevel = SpacebaseRun.level;
        try {
            SpacebaseRun.level = new TestPlasmaLevel(6, 5);
            SpacebaseRun.level.heaps = new TestCells<>();
            TestFreezeThrower blaster = new TestFreezeThrower() {
                @Override protected void processSoulMark(Char target, int charges) {}
            };
            for (int upgrade : new int[]{0, 1, 3}) {
                blaster.level(upgrade);
                Char enemy = new ContainmentMass() {
                    @Override public float cooldown() { return 0.5f; }
                    @Override public void add(Buff buff) { buffs().add(buff); }
                    @Override public void damage(int damage, Object source) { HP -= damage; }
                };
                enemy.pos = 14;
                enemy.HP = 100;
                Actor.chars().add(enemy);
                try {
                    blaster.onZap(new Ballistica(13, 14, Ballistica.STOP_TARGET));
                    assertEquals(1, enemy.paralysed);
                    assertEquals(upgrade == 0 ? 1f : 0.5f + upgrade, enemy.buff(Frost.class).cooldown(), 0f);
                    assertEquals(24, Frost.thermalShock(enemy, 8));
                } finally {
                    Actor.chars().remove(enemy);
                }
            }
        } finally {
            SpacebaseRun.level = previousLevel;
        }
    }

    @Test
    public void selfShotExtinguishesBurningAndFireUnderfoot() {
        Level previousLevel = SpacebaseRun.level;
        Hero hero = new Hero() {
            @Override public void add(Buff buff) { buffs().add(buff); }
        };
        hero.pos = 14;
        Actor.chars().add(hero);
        try {
            Level level = SpacebaseRun.level = new TestPlasmaLevel(6, 5);
            level.heaps = new TestCells<>();
            level.blobs = new java.util.HashMap<>();
            Fire fire = new Fire();
            level.blobs.put(Fire.class, fire);
            fire.cur = new int[level.length()];
            fire.cur[hero.pos] = fire.volume = 3;
            hero.add(new Frost());
            assertTrue(new Burning() {
                @Override public void fx(boolean on) {}
            }.attachTo(hero));

            new TestFreezeThrower().onZap(new Ballistica(hero.pos, hero.pos, Ballistica.MAGIC_BOLT));

            assertNull(hero.buff(Burning.class));
            assertEquals(0, fire.cur[hero.pos]);
        } finally {
            Actor.chars().remove(hero);
            SpacebaseRun.level = previousLevel;
        }
    }

    private static class TestFreezeThrower extends FreezeThrower {
        @Override
        public void onZap(Ballistica bolt) {
            super.onZap(bolt);
        }
    }

    private static class TestPlasmaLevel extends Level {

        private TestPlasmaLevel(int levelWidth, int levelHeight) {
            width = levelWidth;
            height = levelHeight;
            length = levelWidth * levelHeight;
            map = new int[length];
        }

        @Override
        public boolean isPlasmaCell(int cell) {
            return insideMap(cell) && map[cell] == Terrain.WATER;
        }

        @Override
        protected boolean build() {
            return true;
        }

        @Override
        protected void decorate() {
        }

        @Override
        protected void createMobs() {
        }

        @Override
        protected void createItems() {
        }
    }
}
