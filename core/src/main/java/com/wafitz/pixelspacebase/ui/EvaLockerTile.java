package com.wafitz.pixelspacebase.ui;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;

public class EvaLockerTile extends CustomTileVisual {
    public static final int DAMAGED = 0, MOUNT = 1, HATCH = 2;
    private static final int LIT_MOUNT = 3;

    public static void add(Level level, int x, int y, int frame) {
        EvaLockerTile tile = new EvaLockerTile();
        tile.pos(x, y);
        tile.ofsX = frame;
        level.customTiles.add(tile);
    }

    public boolean isMountAt(int cell) {
        return ofsX == MOUNT && tileX + tileY * SpacebaseRun.level.width() == cell;
    }

    @Override
    public CustomTileVisual create() {
        tx = Assets.EVA_LOCKER;
        name = Messages.get(this, "name_" + ofsX);
        return super.create();
    }

    @Override
    public void update() {
        super.update();
        if (ofsX != MOUNT) return;
        Heap heap = SpacebaseRun.level.heaps.get(tileX + tileY * SpacebaseRun.level.width());
        int frame = heap != null && heap.peek() instanceof SpaceSuit ? LIT_MOUNT : MOUNT;
        if (frame != ofsX + txX) {
            txX = frame - ofsX;
            create();
        }
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc_" + ofsX);
    }
}
