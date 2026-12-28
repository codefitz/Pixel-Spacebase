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
                @Override public Heap get(int cell) { return null; }
            };
            room.build();
            room.buildFlagMaps();
            assertEquals(10, room.exit % room.width());
            assertEquals(1, room.exit / room.width());
            for (int turn = 0; turn <= 10; turn++) {
                if (turn > 0) room.recordTurn();
                room.advanceWalls();
                room.advanceWalls();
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
