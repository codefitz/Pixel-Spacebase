package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.messages.Messages;
import com.watabou.utils.PathFinder;
import com.watabou.utils.SparseArray;

import org.junit.Test;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class HullListenerTest {
    @Test
    public void listenerMessagesResolve() {
        for (String key : new String[]{"name", "desc", "listens", "winds_up", "killed_hero"}) {
            assertNotEquals(key, "!!!NO TEXT FOUND!!!", Messages.get(HullListener.class, key));
        }
    }

    @Test
    public void pursuitMovesSpriteFromPreviousTileToCurrentTile() {
        Level previousLevel = SpacebaseRun.level;
        Hero previousHero = SpacebaseRun.hero;
        try {
            SpacebaseRun.level = new OpenLevel() {
                @Override public void updateFieldOfView(Char c, boolean[] fieldOfView) {}
            };
            SpacebaseRun.hero = new Hero();
            SpacebaseRun.hero.pos = 18;
            class Listener extends HullListener {
                int spriteFrom, spriteTo;

                @Override protected boolean getCloser(int target) {
                    pos++;
                    return true;
                }

                @Override protected boolean moveSprite(int from, int to) {
                    spriteFrom = from;
                    spriteTo = to;
                    return true;
                }
            }
            Listener listener = new Listener();
            listener.pos = 13;
            listener.target = SpacebaseRun.hero.pos;
            listener.act();
            assertEquals(13, listener.spriteFrom);
            assertEquals(14, listener.spriteTo);
        } finally {
            SpacebaseRun.level = previousLevel;
            SpacebaseRun.hero = previousHero;
        }
    }

    @Test
    public void spriteSheetFitsSevenFramesAtFourTimesScale() throws IOException {
        try (DataInputStream png = new DataInputStream(new FileInputStream("src/main/assets/" + Assets.HULL_LISTENER))) {
            assertEquals(0x89504E470D0A1A0AL, png.readLong());
            assertEquals(13, png.readInt());
            assertEquals(0x49484452, png.readInt());
            assertEquals(7 * 16 * 4, png.readInt());
            assertEquals(16 * 4, png.readInt());
        }
    }

    @Test
    public void placementRequiresReachableOpenFloorAndScalesAtSpawn() {
        OpenLevel level = new OpenLevel();
        Hero hero = new Hero();
        long shallowSeed = encounterSeed(1);
        assertNull(HullListener.place(level, hero, 1, shallowSeed));

        level.openRoom();
        HullListener shallow = HullListener.place(level, hero, 1, shallowSeed);
        assertNotNull(shallow);
        assertEquals(shallow.HT, shallow.HP);
        assertTrue(level.distance(shallow.pos, level.entrance) > 5);

        hero.lvl = 12;
        hero.STR += 5;
        HullListener deep = HullListener.place(level, hero, 26, encounterSeed(26));
        assertNotNull(deep);
        assertTrue(deep.HT > shallow.HT);
        assertTrue(deep.defenseSkill > shallow.defenseSkill);
        assertEquals(10, HullListener.strikeDamage(20));
        assertEquals(11, HullListener.strikeDamage(21));
    }

    private static long encounterSeed(int depth) {
        Random seeds = new Random(12);
        while (true) {
            long seed = seeds.nextLong();
            if (new Random(seed ^ (0x9e3779b97f4a7c15L * depth)).nextInt(8) == 0) return seed;
        }
    }

    private static class OpenLevel extends Level {
        OpenLevel() {
            width = height = 12;
            length = width * height;
            entrance = 13;
            exit = 130;
            map = new int[length];
            passable = new boolean[length];
            mobs = new HashSet<>();
            heaps = new SparseArray<Heap>() {
                @Override public Heap get(int cell) { return null; }
            };
            PathFinder.setMapSize(width, height);
        }

        void openRoom() {
            for (int cell = 0; cell < length; cell++) {
                if (insideMap(cell)) {
                    map[cell] = Terrain.EMPTY;
                    passable[cell] = true;
                }
            }
        }

        @Override protected boolean build() { return true; }
        @Override protected void decorate() {}
        @Override protected void createMobs() {}
        @Override protected void createItems() {}
    }
}
