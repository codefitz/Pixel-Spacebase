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
package com.wafitz.pixelspacebase.levels.features;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.RegularLevel;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.watabou.noosa.audio.Sample;

public class Door {

    public static void enter(int pos) {
        Level.set(pos, Terrain.OPEN_DOOR);
        GameScene.updateMap(pos);

        if (SpacebaseRun.visible[pos]) {
            SpacebaseRun.observe();
            Sample.INSTANCE.play(Assets.SND_OPEN);
        }
    }

    public static void leave(int pos, int heroDestination) {
        Level level = SpacebaseRun.level;
        boolean seal = false;
        if (pos == level.breachedLockerDoor && heroDestination >= 0) {
            Room destination = ((RegularLevel) level).room(heroDestination);
            seal = destination == null || destination.type != Room.Type.EVA_LOCKER;
            if (seal) level.breachedLockerDoor = -1;
        }
        if (seal || level.heaps.get(pos) == null) {
            Level.set(pos, seal ? Terrain.SEALED_DOOR : Terrain.DOOR);
            GameScene.updateMap(pos);
            if (SpacebaseRun.visible[pos])
                SpacebaseRun.observe();
        }
    }
}
