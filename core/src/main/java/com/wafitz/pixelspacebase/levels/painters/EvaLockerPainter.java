package com.wafitz.pixelspacebase.levels.painters;

import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.ui.EvaLockerTile;
import com.watabou.utils.Random;

public class EvaLockerPainter extends Painter {

    public static void paint(Level level, Room room) {
        fill(level, room, Terrain.WALL);
        fill(level, room, 1, Terrain.EMPTY_SP);
        Room.Door door = room.entrance();
        door.set(Room.Door.Type.UNLOCKED);

        // Keep the suits on walkable cells against the wall for ordinary pickup.
        int start = room.left + 1 + (room.width() - 5) / 2;
        int y = door.y == room.top ? room.bottom - 1 : room.top + 1;
        int working = start + Random.Int(4);
        for (int x = start; x < start + 4; x++) {
            if (x == working) {
                level.drop(new SpaceSuit().identify(), x + y * level.width());
                EvaLockerTile.add(level, x, y, EvaLockerTile.MOUNT);
            } else {
                EvaLockerTile.add(level, x, y, EvaLockerTile.DAMAGED);
            }
        }
        EvaLockerTile.add(level, door.x == room.left ? room.right : room.left,
                room.top + room.height() / 2, EvaLockerTile.HATCH);
    }
}
