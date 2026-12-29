package com.wafitz.pixelspacebase.levels.painters;

import com.wafitz.pixelspacebase.levels.HabitationRingLevel;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.watabou.utils.Bundle;
import org.junit.Test;

import java.util.HashSet;

import static org.junit.Assert.*;

public class HolodeckWallsTest {
    @Test public void gridCoversOnlyTheInterior() {
        HabitationRingLevel level = new HabitationRingLevel();
        level.customTiles = new HashSet<>();
        Room room = new Room();
        room.set(3, 5, 9, 10);
        MassGravePainter.addHolodeckTiles(level, room);

        HashSet<String> cells = new HashSet<>();
        for (CustomTileVisual tile : level.customTiles) {
            assertTrue(tile.tileX > room.left && tile.tileX < room.right);
            assertTrue(tile.tileY > room.top && tile.tileY < room.bottom);
            cells.add(tile.tileX + "," + tile.tileY);
        }
        assertEquals(20, cells.size());
    }

    @Test public void savedGridLeavesWallsAndCornersVisibleUnderneath() {
        for (int x = 0; x <= 2; x++) {
            for (int y = 0; y <= 2; y++) {
                final int column = x, row = y;
                CustomTileVisual tile = new MassGravePainter.HolodeckRetainerTiles();
                tile.restoreFromBundle(new Bundle() {
                    @Override public int getInt(String key) {
                        return "ofsX".equals(key) ? column : "ofsY".equals(key) ? row : 0;
                    }
                });
                assertEquals(x == 1 && y == 1, tile.visible);
            }
        }
    }
}
