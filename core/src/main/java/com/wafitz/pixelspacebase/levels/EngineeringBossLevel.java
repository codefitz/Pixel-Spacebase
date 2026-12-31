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
import com.watabou.utils.Rect;

import java.util.ArrayList;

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

        paintWaterFeatures();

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

    private static final int[][] WATER_FEATURE_SIZES = {
            {2, 2}, {3, 2}, {2, 3}, {3, 3}, {4, 2}, {2, 4}
    };

    private void paintWaterFeatures() {
        int target = Random.IntRange(3, 5);
        for (int i = 0; i < target; i++) {
            int[] size = WATER_FEATURE_SIZES[Random.Int(WATER_FEATURE_SIZES.length)];
            boolean wantWall = (i % 2 == 1);
            Rect feature = findWaterFeature(size[0], size[1], wantWall);
            if (feature == null) {
                feature = findWaterFeature(size[0], size[1], !wantWall);
            }
            if (feature != null) {
                Painter.fill(this, feature.left, feature.top, feature.width(), feature.height(), Terrain.WATER);
            }
        }
    }

    private Rect findWaterFeature(int rw, int rh, boolean againstWall) {
        ArrayList<Rect> matches = new ArrayList<>();
        for (int ry = 2; ry <= height() - 1 - rh; ry++) {
            for (int rx = 1; rx <= width() - 1 - rw; rx++) {
                if (canPlaceWaterFeature(rx, ry, rw, rh, againstWall)) {
                    matches.add(new Rect(rx, ry, rx + rw, ry + rh));
                }
            }
        }
        return matches.isEmpty() ? null : Random.element(matches);
    }

    private boolean canPlaceWaterFeature(int rx, int ry, int rw, int rh, boolean againstWall) {
        int doorX = arenaDoor % width();
        int doorY = arenaDoor / width();
        int exitX = exit % width();
        int exitY = exit / width();

        for (int y = ry; y < ry + rh; y++) {
            for (int x = rx; x < rx + rw; x++) {
                if (x >= ROOM_LEFT - 1 && x <= ROOM_RIGHT + 1 && y >= ROOM_TOP - 1 && y <= ROOM_BOTTOM + 1) {
                    return false;
                }
                if (Math.abs(x - doorX) <= 2 && Math.abs(y - doorY) <= 2) return false;
                if (Math.abs(x - exitX) <= 2 && Math.abs(y - exitY) <= 2) return false;
                if (map[x + y * width()] != Terrain.EMPTY) return false;
            }
        }

        for (int y = ry - 2; y <= ry + rh + 1; y++) {
            for (int x = rx - 2; x <= rx + rw + 1; x++) {
                if (x >= 0 && x < width() && y >= 0 && y < height() && map[x + y * width()] == Terrain.WATER) {
                    return false;
                }
            }
        }

        if (!againstWall) {
            return isEmptyRect(rx - 1, ry - 1, rw + 2, rh + 2);
        }

        return isWallBackedTop(rx, ry, rw, rh)
                || isWallBackedBottom(rx, ry, rw, rh)
                || isWallBackedLeft(rx, ry, rw, rh)
                || isWallBackedRight(rx, ry, rw, rh);
    }

    private boolean isWallBackedTop(int rx, int ry, int rw, int rh) {
        return isTileRect(rx, ry - 1, rw, 1, Terrain.WALL)
                && isEmptyRect(rx - 1, ry, 1, rh + 1)
                && isEmptyRect(rx + rw, ry, 1, rh + 1)
                && isEmptyRect(rx, ry + rh, rw, 2);
    }

    private boolean isWallBackedBottom(int rx, int ry, int rw, int rh) {
        return isTileRect(rx, ry + rh, rw, 1, Terrain.WALL)
                && isEmptyRect(rx - 1, ry - 1, 1, rh + 1)
                && isEmptyRect(rx + rw, ry - 1, 1, rh + 1)
                && isEmptyRect(rx, ry - 2, rw, 2);
    }

    private boolean isWallBackedLeft(int rx, int ry, int rw, int rh) {
        return isTileRect(rx - 1, ry, 1, rh, Terrain.WALL)
                && isEmptyRect(rx, ry - 1, rw + 1, 1)
                && isEmptyRect(rx, ry + rh, rw + 1, 1)
                && isEmptyRect(rx + rw, ry, 2, rh);
    }

    private boolean isWallBackedRight(int rx, int ry, int rw, int rh) {
        return isTileRect(rx + rw, ry, 1, rh, Terrain.WALL)
                && isEmptyRect(rx - 1, ry - 1, rw + 1, 1)
                && isEmptyRect(rx - 1, ry + rh, rw + 1, 1)
                && isEmptyRect(rx - 2, ry, 2, rh);
    }

    private boolean isEmptyRect(int x, int y, int w, int h) {
        return isTileRect(x, y, w, h, Terrain.EMPTY);
    }

    private boolean isTileRect(int x, int y, int w, int h, int tile) {
        if (x < 0 || y < 0 || x + w > width() || y + h > height()) return false;
        for (int row = y; row < y + h; row++) {
            for (int col = x; col < x + w; col++) {
                if (map[col + row * width()] != tile) return false;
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
