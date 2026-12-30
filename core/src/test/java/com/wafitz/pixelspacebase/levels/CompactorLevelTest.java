package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.PhaseRifle;
import com.wafitz.pixelspacebase.items.blasters.MissileBlaster;
import com.wafitz.pixelspacebase.items.Heap;
import com.watabou.utils.SparseArray;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CompactorLevelTest {
    @Test public void onlyAttacksOpenThePlate() {
        Level previous = SpacebaseRun.level;
        Hero hero = SpacebaseRun.hero;
        try {
            CompactorLevel room = new CompactorLevel();
            SpacebaseRun.level = room;
            SpacebaseRun.hero = new Hero();
            CompactorLevel.Plate plate = new CompactorLevel.Plate();
            plate.damage(1, plate);
            assertEquals(false, room.open);
            plate.damage(1, SpacebaseRun.hero);
            assertEquals(true, room.open);
            room.open = false;
            plate.damage(1, new MissileBlaster());
            assertEquals(true, room.open);
            room.open = false;
            plate.die(new PhaseRifle());
            assertEquals(true, room.open);
        } finally {
            SpacebaseRun.level = previous;
            SpacebaseRun.hero = hero;
        }
    }

    @Test public void wallsAdvanceOncePerActionAndMeetOnTurnTen() {
        Level previous = SpacebaseRun.level;
        CompactorLevel room = new CompactorLevel();
        try {
            SpacebaseRun.level = room;
            room.map = new int[room.length()];
            room.heaps = new SparseArray<Heap>() {
                final Heap[] cells = new Heap[room.length()];
                @Override public Heap get(int cell) { return cells[cell]; }
                @Override public void put(int cell, Heap heap) { cells[cell] = heap; }
                @Override public void remove(int cell) { cells[cell] = null; }
            };
            room.build();
            room.buildFlagMaps();
            class TestHero extends Hero {
                int deaths;
                @Override public void permanentDeath(Class<?> cause, String message) {
                    assertEquals(CompactorLevel.class, cause);
                    deaths++;
                }
            }
            TestHero hero = new TestHero();
            hero.pos = room.entrance - 9;
            for (int side : new int[]{-9, 9}) {
                Heap heap = new Heap();
                heap.pos = room.entrance + side;
                heap.drop(new CompactorLevel.Junk());
                room.heaps.put(heap.pos, heap);
            }
            assertEquals(10, room.exit % room.width());
            assertEquals(1, room.exit / room.width());
            for (int turn = 0; turn <= 10; turn++) {
                if (turn > 0) room.recordTurn();
                assertEquals(turn == 10, room.resolveTurn(hero));
                assertEquals(false, room.resolveTurn(hero));
                assertEquals(turn == 10 ? 1 : 0, hero.deaths);
                if (turn < 10) {
                    assertEquals(room.entrance - 9 + turn, hero.pos);
                    assertEquals(hero.pos, room.heaps.get(hero.pos).pos);
                    assertEquals(room.entrance + 9 - turn, room.heaps.get(room.entrance + 9 - turn).pos);
                    assertEquals(turn == 9 ? 2 : 1, room.heaps.get(hero.pos).items.getFirst().quantity());
                } else {
                    assertEquals(null, room.heaps.get(room.entrance));
                }
                assertEquals(10 - turn, room.remaining());
                for (int cell = 0; cell < room.length(); cell++) {
                    int row = cell / room.width();
                    boolean free = row > 0 && row < room.height() - 1
                            && Math.abs(cell % room.width() - 10) < 10 - turn;
                    assertEquals(free, Level.passable[cell]);
                    assertEquals(!free, Level.solid[cell]);
                }
            }
        } finally {
            SpacebaseRun.level = previous;
            if (previous != null && previous.map != null) previous.buildFlagMaps();
        }
    }
}
