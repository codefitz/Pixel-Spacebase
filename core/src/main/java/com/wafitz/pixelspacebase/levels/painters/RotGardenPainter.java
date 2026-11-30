/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015  Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2016 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.wafitz.pixelspacebase.levels.painters;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.RotHeart;
import com.wafitz.pixelspacebase.actors.mobs.RotLasher;
import com.wafitz.pixelspacebase.items.keys.IronKey;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class RotGardenPainter extends Painter {

    public static void paint(Level level, Room room) {

        Room.Door entrance = room.entrance();
        entrance.set(Room.Door.Type.LOCKED);
        level.addItemToSpawn(new IronKey(SpacebaseRun.depth));

        fill(level, room, Terrain.WALL);
        // Special floor stays solid when the deck adds water and vents.
        fill(level, room, 1, Terrain.EMPTY_SP);

        int heartX = Random.IntRange(room.left + 1, room.right - 1);
        int heartY = Random.IntRange(room.top + 1, room.bottom - 1);

        if (entrance.x == room.left) {
            heartX = room.right - 1;
        } else if (entrance.x == room.right) {
            heartX = room.left + 1;
        } else if (entrance.y == room.top) {
            heartY = room.bottom - 1;
        } else if (entrance.y == room.bottom) {
            heartY = room.top + 1;
        }

        placeMine(level, heartX + heartY * level.width(), new RotHeart());

        int lashers = ((room.right - room.left - 1) * (room.bottom - room.top - 1)) / 8;

        ArrayList<Integer> candidates = new ArrayList<>();
        for (int y = room.top + 1; y < room.bottom; y++) {
            for (int x = room.left + 1; x < room.right; x++) {
                candidates.add(x + y * level.width());
            }
        }
        for (int i = 0; i < lashers; i++) {
            candidates.removeIf(pos -> !validMinePos(level, pos));
            if (candidates.isEmpty()) break;
            placeMine(level, Random.element(candidates), new RotLasher());
        }
    }

    private static boolean validMinePos(Level level, int pos) {
        if (level.map[pos] != Terrain.EMPTY_SP) {
            return false;
        }

        for (int i : PathFinder.NEIGHBOURS9) {
            if (level.findMob(pos + i) != null) {
                return false;
            }
        }

        return true;
    }

    private static void placeMine(Level level, int pos, Mob mine) {
        mine.pos = pos;
        level.mobs.add(mine);

        for (int side = -1; side <= 1; side += 2) {
            if (level.map[pos + side] == Terrain.EMPTY_SP) {
                set(level, pos + side, Terrain.OFFVENT);
            }
        }
    }
}
