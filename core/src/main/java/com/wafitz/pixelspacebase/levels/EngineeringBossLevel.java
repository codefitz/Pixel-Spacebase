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
package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.Bones;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.mobs.DM300;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.DM800;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.keys.MasterKeycard;
import com.wafitz.pixelspacebase.levels.painters.Painter;
import com.wafitz.pixelspacebase.levels.vents.ToxicVent;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class EngineeringBossLevel extends Level {

    {
        color1 = 0x534f3e;
        color2 = 0xb9d661;

        viewDistance = 6;
    }

    private static final int WIDTH = 32;
    private static final int HEIGHT = 32;

    private static final int ROOM_LEFT = WIDTH / 2 - 2;
    private static final int ROOM_RIGHT = WIDTH / 2 + 2;
    private static final int ROOM_TOP = HEIGHT / 2 - 2;
    private static final int ROOM_BOTTOM = HEIGHT / 2 + 2;

    private int arenaDoor;
    private boolean enteredArena = false;
    private boolean keyDropped = false;

    @Override
    public String tilesTex() {
        return Assets.TILES_ENGINEERING;
    }

    @Override
    public String waterTex() {
        return Assets.WATER_ENGINEERING;
    }

    private static final String DOOR = "door";
    private static final String ENTERED = "entered";
    private static final String DROPPED = "droppped";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(DOOR, arenaDoor);
        bundle.put(ENTERED, enteredArena);
        bundle.put(DROPPED, keyDropped);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        arenaDoor = bundle.getInt(DOOR);
        enteredArena = bundle.getBoolean(ENTERED);
        keyDropped = bundle.getBoolean(DROPPED);
    }

    @Override
    protected boolean build() {

        int topMost = Integer.MAX_VALUE;

        for (int i = 0; i < 8; i++) {
            int left, right, top, bottom;
            if (Random.Int(2) == 0) {
                left = Random.Int(1, ROOM_LEFT - 3);
                right = ROOM_RIGHT + 3;
            } else {
                left = ROOM_LEFT - 3;
                right = Random.Int(ROOM_RIGHT + 3, width() - 1);
            }
            if (Random.Int(2) == 0) {
                top = Random.Int(2, ROOM_TOP - 3);
                bottom = ROOM_BOTTOM + 3;
            } else {
                top = ROOM_LEFT - 3;
                bottom = Random.Int(ROOM_TOP + 3, height() - 1);
            }

            Painter.fill(this, left, top, right - left + 1, bottom - top + 1, Terrain.EMPTY);

            if (top < topMost) {
                topMost = top;
                exit = Random.Int(left, right) + (top - 1) * width();
            }
        }

        map[exit] = Terrain.LOCKED_EXIT;

        Painter.fill(this, ROOM_LEFT - 1, ROOM_TOP - 1,
                ROOM_RIGHT - ROOM_LEFT + 3, ROOM_BOTTOM - ROOM_TOP + 3, Terrain.WALL);
        Painter.fill(this, ROOM_LEFT, ROOM_TOP + 1,
                ROOM_RIGHT - ROOM_LEFT + 1, ROOM_BOTTOM - ROOM_TOP, Terrain.EMPTY);

        Painter.fill(this, ROOM_LEFT, ROOM_TOP,
                ROOM_RIGHT - ROOM_LEFT + 1, 1, Terrain.EMPTY_DECO);

        arenaDoor = Random.Int(ROOM_LEFT, ROOM_RIGHT) + (ROOM_BOTTOM + 1) * width();
        map[arenaDoor] = Terrain.DOOR;

        entrance = Random.Int(ROOM_LEFT + 1, ROOM_RIGHT - 1) +
                Random.Int(ROOM_TOP + 1, ROOM_BOTTOM - 1) * width();
        map[entrance] = Terrain.ENTRANCE;

        boolean[] patch = Patch.generate(this, 0.45f, 6);
        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.EMPTY && patch[i]) {
                map[i] = Terrain.WATER;
            }
        }

        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.EMPTY && Random.Int(6) == 0) {
                map[i] = Terrain.INACTIVE_VENT;
                Vent t = new ToxicVent().reveal();
                t.active = false;
                setVent(t, i);
            }
        }

        return true;
    }

    @Override
    protected void decorate() {

        for (int i = width() + 1; i < length() - width(); i++) {
            if (map[i] == Terrain.EMPTY) {
                int n = 0;
                if (map[i + 1] == Terrain.WALL) {
                    n++;
                }
                if (map[i - 1] == Terrain.WALL) {
                    n++;
                }
                if (map[i + width()] == Terrain.WALL) {
                    n++;
                }
                if (map[i - width()] == Terrain.WALL) {
                    n++;
                }
                if (Random.Int(8) <= n) {
                    map[i] = Terrain.EMPTY_DECO;
                }
            }
        }

        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.WALL && Random.Int(8) == 0) {
                map[i] = Terrain.WALL_DECO;
            }
        }

        int sign;
        do {
            sign = Random.Int(ROOM_LEFT, ROOM_RIGHT) + Random.Int(ROOM_TOP, ROOM_BOTTOM) * width();
        } while (sign == entrance || map[sign] == Terrain.INACTIVE_VENT);
        map[sign] = Terrain.SIGN;
    }

    @Override
    protected void createMobs() {
    }

    public Actor respawner() {
        return null;
    }

    @Override
    protected void createItems() {
        Item item = Bones.get();
        if (item != null) {
            int pos;
            do {
                pos = Random.IntRange(ROOM_LEFT, ROOM_RIGHT) + Random.IntRange(ROOM_TOP + 1, ROOM_BOTTOM) * width();
            } while (pos == entrance || map[pos] == Terrain.SIGN);
            drop(item, pos).type = Heap.Type.REMAINS;
        }
    }

    @Override
    public int randomRespawnCell() {
        int cell = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
        while (!passable[cell]) {
            cell = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
        }
        return cell;
    }

    @Override public int rescueBossLandingCell() {
        for (int cell = 0; cell < length(); cell++) {
            if (passable[cell] && outsideEntraceRoom(cell) && !isDoorlessRoomCell(cell)) return cell;
        }
        return super.rescueBossLandingCell();
    }

    public boolean isDM800Fight() {
        return Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_3)
                || (SpacebaseRun.hero != null && SpacebaseRun.hero.heroClass == HeroClass.DM3000);
    }

    Mob createBoss() {
        return isDM800Fight() ? new DM800() : new DM300();
    }

    @Override
    public void press(int cell, Char hero) {

        super.press(cell, hero);

        if (!enteredArena && outsideEntraceRoom(cell) && hero == SpacebaseRun.hero) {

            enteredArena = true;
            seal();

            Mob boss = createBoss();
            boss.state = boss.WANDERING;
            do {
                boss.pos = Random.Int(length());
            } while (
                    !passable[boss.pos] ||
                            !outsideEntraceRoom(boss.pos) ||
                            SpacebaseRun.visible[boss.pos]);
            GameScene.add(boss);

            set(arenaDoor, Terrain.WALL);
            GameScene.updateMap(arenaDoor);
            SpacebaseRun.observe();

            CellEmitter.get(arenaDoor).start(Speck.factory(Speck.ROCK), 0.07f, 10);
            Camera.main.shake(3, 0.7f);
            Sample.INSTANCE.play(Assets.SND_ROCKS);
        }
    }

    @Override
    public Heap drop(Item item, int cell) {

        if (!keyDropped && item instanceof MasterKeycard) {

            keyDropped = true;
            unseal();

            CellEmitter.get(arenaDoor).start(Speck.factory(Speck.ROCK), 0.07f, 10);

            set(arenaDoor, Terrain.EMPTY_DECO);
            GameScene.updateMap(arenaDoor);
            SpacebaseRun.observe();
        }

        return super.drop(item, cell);
    }

    private boolean outsideEntraceRoom(int cell) {
        if (!insideMap(cell) || isDoorlessRoomCell(cell)) return false;
        int cx = cell % width();
        int cy = cell / width();
        return cx < ROOM_LEFT - 1 || cx > ROOM_RIGHT + 1 || cy < ROOM_TOP - 1 || cy > ROOM_BOTTOM + 1;
    }

    @Override
    public String tileName(int tile) {
        switch (tile) {
            case Terrain.LIGHTEDVENT:
                return Messages.get(EngineeringLevel.class, "lightedvent_name");
            case Terrain.OFFVENT:
                return Messages.get(EngineeringLevel.class, "off_vent_name");
            case Terrain.WATER:
                return Messages.get(EngineeringLevel.class, "water_name");
            default:
                return super.tileName(tile);
        }
    }

    @Override
    public String tileDesc(int tile) {
        switch (tile) {
            case Terrain.WATER:
                return Messages.get(EngineeringLevel.class, "water_desc");
            case Terrain.ENTRANCE:
                return Messages.get(EngineeringLevel.class, "entrance_desc");
            case Terrain.EXIT:
                return Messages.get(EngineeringLevel.class, "exit_desc");
            case Terrain.OFFVENT:
                return Messages.get(EngineeringLevel.class, "off_vent_desc");
            case Terrain.WALL_DECO:
                return Messages.get(EngineeringLevel.class, "wall_deco_desc");
            case Terrain.BOOKSHELF:
                return Messages.get(EngineeringLevel.class, "bookshelf_desc");
            default:
                return super.tileDesc(tile);
        }
    }

    @Override
    public Group addVisuals() {
        super.addVisuals();
        EngineeringLevel.addCavesVisuals(this, visuals);
        return visuals;
    }
}
