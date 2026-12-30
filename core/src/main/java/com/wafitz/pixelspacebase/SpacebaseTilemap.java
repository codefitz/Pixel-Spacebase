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
package com.wafitz.pixelspacebase;

import android.util.SparseIntArray;

import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.wafitz.pixelspacebase.levels.DeepContainmentCoreLevel;
import com.wafitz.pixelspacebase.levels.HolodeckBossLevel;
import com.wafitz.pixelspacebase.levels.HabitationRingLevel;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.ui.TeleporterPads;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.List;

public class SpacebaseTilemap extends Tilemap {

    public static final int SIZE = 16;
    private static final int LOCKED_ESCAPE_HATCH_FRAME = 28;
    private static final int OPEN_ESCAPE_HATCH_FRAME = 29;

    private static SpacebaseTilemap instance;

    //Used to map level tiles to their default visual values
    public static SparseIntArray defaultVisuals = new SparseIntArray(32);

    static {
        defaultVisuals.put(Terrain.CHASM, 0);
        defaultVisuals.put(Terrain.EMPTY, 1);
        defaultVisuals.put(Terrain.LIGHTEDVENT, 2);
        defaultVisuals.put(Terrain.EMPTY_WELL, 3);
        defaultVisuals.put(Terrain.WALL, 4);
        defaultVisuals.put(Terrain.DOOR, 5);
        defaultVisuals.put(Terrain.OPEN_DOOR, 6);
        defaultVisuals.put(Terrain.ENTRANCE, 8);
        defaultVisuals.put(Terrain.EXIT, 7);
        defaultVisuals.put(Terrain.EMBERS, 9);
        defaultVisuals.put(Terrain.LOCKED_DOOR, 10);
        defaultVisuals.put(Terrain.SEALED_DOOR, 10);
        defaultVisuals.put(Terrain.PEDESTAL, 11);
        defaultVisuals.put(Terrain.WALL_DECO, 12);
        defaultVisuals.put(Terrain.BARRICADE, 13);
        defaultVisuals.put(Terrain.EMPTY_SP, 14);
        defaultVisuals.put(Terrain.OFFVENT, 15);

        defaultVisuals.put(Terrain.SECRET_DOOR, defaultVisuals.get(Terrain.WALL));
        defaultVisuals.put(Terrain.HIDDEN_VENT, defaultVisuals.get(Terrain.EMPTY));
        defaultVisuals.put(Terrain.VENT, defaultVisuals.get(Terrain.EMPTY));
        defaultVisuals.put(Terrain.INACTIVE_VENT, 9);
        defaultVisuals.put(Terrain.SPENT_MINE, defaultVisuals.get(Terrain.EMBERS));
        defaultVisuals.put(Terrain.TRAMPLED_OFFVENT, defaultVisuals.get(Terrain.EMBERS));

        defaultVisuals.put(Terrain.EMPTY_DECO, 16);
        defaultVisuals.put(Terrain.LOCKED_EXIT, 17);
        defaultVisuals.put(Terrain.UNLOCKED_EXIT, 18);
        defaultVisuals.put(Terrain.SIGN, 19);
        defaultVisuals.put(Terrain.WELL, 20);
        defaultVisuals.put(Terrain.STATUE, 21);
        defaultVisuals.put(Terrain.STATUE_SP, 22);
        defaultVisuals.put(Terrain.BOOKSHELF, 23);
        defaultVisuals.put(Terrain.CRAFTING, 24);
        defaultVisuals.put(Terrain.BREAKER, 25);
        defaultVisuals.put(Terrain.HEALING_TANK, 27);
        defaultVisuals.put(Terrain.REPAIR_BAY, 27);

        defaultVisuals.put(Terrain.WATER, 63);
        // A dark, worn floor tile used for newly stabilised plasma.
        defaultVisuals.put(Terrain.STABILIZED_PLASMA, 16);
    }

    //These alt visuals will mines 50% of the time
    public static SparseIntArray commonAltVisuals = new SparseIntArray(32);

    static {
        commonAltVisuals.put(1, 38);
        commonAltVisuals.put(2, 39);
        commonAltVisuals.put(4, 40);
        commonAltVisuals.put(9, 41);
        commonAltVisuals.put(12, 42);
        commonAltVisuals.put(14, 43);
        commonAltVisuals.put(15, 44);
        commonAltVisuals.put(16, 45);
        commonAltVisuals.put(23, 46);
    }

    //These alt visuals mines 10% of the time (and also override common alts when they show up)
    public static SparseIntArray rareAltVisuals = new SparseIntArray(32);

    static {
        rareAltVisuals.put(1, 47);
    }

    //These tiles can stitch with water
    public static List waterStitcheable = Arrays.asList(
            Terrain.EMPTY, Terrain.LIGHTEDVENT, Terrain.EMPTY_WELL,
            Terrain.ENTRANCE, Terrain.EXIT, Terrain.EMBERS,
            Terrain.BARRICADE, Terrain.OFFVENT, Terrain.HIDDEN_VENT,
            Terrain.VENT, Terrain.INACTIVE_VENT, Terrain.TRAMPLED_OFFVENT,
            Terrain.SPENT_MINE, Terrain.EMPTY_DECO,
            Terrain.STABILIZED_PLASMA,
            Terrain.SIGN, Terrain.WELL, Terrain.STATUE, Terrain.CRAFTING,
            Terrain.BREAKER, Terrain.HEALING_TANK, Terrain.REPAIR_BAY
    );

    //tiles that can stitch with chasms (from above), and which visual represents the stitching
    public static SparseIntArray chasmStitcheable = new SparseIntArray(32);

    static {
        //floor
        chasmStitcheable.put(Terrain.EMPTY, 32);
        chasmStitcheable.put(Terrain.LIGHTEDVENT, 32);
        chasmStitcheable.put(Terrain.EMPTY_WELL, 32);
        chasmStitcheable.put(Terrain.OFFVENT, 32);
        chasmStitcheable.put(Terrain.TRAMPLED_OFFVENT, 32);
        chasmStitcheable.put(Terrain.SPENT_MINE, 32);
        chasmStitcheable.put(Terrain.EMPTY_DECO, 32);
        chasmStitcheable.put(Terrain.STABILIZED_PLASMA, 32);
        chasmStitcheable.put(Terrain.SIGN, 32);
        chasmStitcheable.put(Terrain.EMPTY_WELL, 32);
        chasmStitcheable.put(Terrain.STATUE, 32);
        chasmStitcheable.put(Terrain.BREAKER, 32);
        chasmStitcheable.put(Terrain.HEALING_TANK, 32);
        chasmStitcheable.put(Terrain.REPAIR_BAY, 32);

        //special floor
        chasmStitcheable.put(Terrain.EMPTY_SP, 33);
        chasmStitcheable.put(Terrain.STATUE_SP, 33);

        //wall
        chasmStitcheable.put(Terrain.WALL, 34);
        chasmStitcheable.put(Terrain.DOOR, 34);
        chasmStitcheable.put(Terrain.OPEN_DOOR, 34);
        chasmStitcheable.put(Terrain.LOCKED_DOOR, 34);
        chasmStitcheable.put(Terrain.SEALED_DOOR, 34);
        chasmStitcheable.put(Terrain.WALL_DECO, 34);

        //water
        chasmStitcheable.put(Terrain.WATER, 35);
    }

    private int[] map;
    private float[] tileVariance;
    private String tilesTexturePath;

    public SpacebaseTilemap() {
        super(
                SpacebaseRun.level.tilesTex(),
                new TextureFilm(SpacebaseRun.level.tilesTex(), SIZE, SIZE));
        tilesTexturePath = SpacebaseRun.level.tilesTex();

        Random.seed(SpacebaseRun.seedCurDepth());
        tileVariance = new float[SpacebaseRun.level.map.length];
        for (int i = 0; i < tileVariance.length; i++)
            tileVariance[i] = Random.Float();
        Random.seed();

        map(SpacebaseRun.level.map, SpacebaseRun.level.width());

        instance = this;
    }

    public void useTileset(String path) {
        if (!path.equals(tilesTexturePath)) {
            texture = TextureCache.get(path);
            tileset = new TextureFilm(path, SIZE, SIZE);
            tilesTexturePath = path;
        }
    }

    @Override
    //we need to retain two arrays, map is the level tilemap which we can reference.
    // Data is our own internal image representation of the tiles, which may differ.
    public void map(int[] data, int cols) {
        map = data;
        super.map(new int[data.length], cols);
    }

    @Override
    public synchronized void updateMap() {
        super.updateMap();
        for (int i = 0; i < data.length; i++)
            data[i] = getTileVisual(i, map[i]);
    }

    @Override
    public synchronized void updateMapCell(int cell) {
        //update in a 3x3 grid to account for neighbours which might also be affected
        if (SpacebaseRun.level.insideMap(cell)) {
            super.updateMapCell(cell - mapWidth - 1);
            super.updateMapCell(cell + mapWidth + 1);
            for (int i : PathFinder.NEIGHBOURS9)
                data[cell + i] = getTileVisual(cell + i, map[cell + i]);

            //unless we're at the level's edge, then just do the one tile.
        } else {
            super.updateMapCell(cell);
            data[cell] = getTileVisual(cell, map[cell]);
        }
    }

    private int getTileVisual(int pos, int tile) {
        if (SpacebaseRun.level instanceof DeepContainmentCoreLevel) {
            DeepContainmentCoreLevel core = (DeepContainmentCoreLevel) SpacebaseRun.level;
            if (core.isEscapePodHatch(pos, tile)) {
                return tile == Terrain.LOCKED_EXIT ? LOCKED_ESCAPE_HATCH_FRAME : OPEN_ESCAPE_HATCH_FRAME;
            }
            int frame = core.bridgeVisual(pos, tile);
            if (frame >= 0) return frame;
        }
        // Keep this deck's floor visible around the pads' transparent outer corners.
        if (TeleporterPads.isPad(SpacebaseRun.level, tile)) tile = Terrain.EMPTY;
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.PixelDungeonLevel) {
            return ((com.wafitz.pixelspacebase.levels.PixelDungeonLevel) SpacebaseRun.level).tileVisual(pos, tile);
        }
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.AlienPlanetLevel) {
            return ((com.wafitz.pixelspacebase.levels.AlienPlanetLevel) SpacebaseRun.level).tileVisual(pos, tile);
        }
        if (SpacebaseRun.level instanceof HabitationRingLevel) {
            int bathroomVisual = ((HabitationRingLevel) SpacebaseRun.level).changingRoomFloorVisual(pos, tile);
            if (bathroomVisual >= 0) return bathroomVisual;
        }
        if (SpacebaseRun.level instanceof HolodeckBossLevel
                && Y.Quest.isHolodeckPoweredDown()) {
            HolodeckBossLevel holodeck = (HolodeckBossLevel) SpacebaseRun.level;
            if (holodeck.isEntranceRoom(pos) || holodeck.isArenaDoor(pos)) {
                // The arrival chamber and its terminal remain physical habitat rooms.
                return 64 + defaultVisuals.get(tile);
            }
            int padVisual = holodeck.exitPadVisual(pos, tile);
            if (padVisual >= 0) return padVisual;
        }
        int visual = defaultVisuals.get(tile);

        if (tile == Terrain.INACTIVE_VENT) {
            return visual;
        }

        if (tile == Terrain.BREAKER) {
            return SpacebaseRun.level.floorBreakerOn ? 26 : 25;
        }

        if (tile == Terrain.WATER) {
            for (int i = 0; i < PathFinder.CIRCLE4.length; i++) {
                if (waterStitcheable.contains(map[pos + PathFinder.CIRCLE4[i]])) {
                    //equivalent to: cell -= 2^i
                    visual -= (1 << i);
                }
            }
            return visual;

        } else if (tile == Terrain.CHASM && pos >= mapWidth) {
            return chasmStitcheable.get(map[pos - mapWidth], visual);

        } else if (tile == Terrain.STABILIZED_PLASMA) {
            // Keep its scorched texture consistent rather than applying random floor variants.
            return visual;

        } else if (tileVariance[pos] > 0.9f
                && rareAltVisuals.indexOfKey(visual) >= 0) {
            return rareAltVisuals.get(visual);

        } else if (tileVariance[pos] > 0.5f
                && commonAltVisuals.indexOfKey(visual) >= 0) {
            return commonAltVisuals.get(visual);
        }

        return visual;
    }

    public int screenToTile(int x, int y) {
        Point p = camera().screenToCamera(x, y).
                offset(this.point().negate()).
                invScale(SIZE).
                floor();
        return p.x >= 0
                && p.x < SpacebaseRun.level.width()
                && p.y >= 0
                && p.y < SpacebaseRun.level.height() ?
                p.x + p.y * SpacebaseRun.level.width()
                : -1;
    }

    @Override
    public boolean overlapsPoint(float x, float y) {
        return true;
    }

    public void discover(int pos, int oldValue) {

        final Image tile = tile(pos, oldValue);
        tile.point(tileToWorld(pos));

        parent.add(tile);

        parent.add(new AlphaTweener(tile, 0, 0.6f) {
            protected void onComplete() {
                tile.killAndErase();
                killAndErase();
            }
        });
    }

    public static PointF tileToWorld(int pos) {
        return new PointF(pos % SpacebaseRun.level.width(), pos / SpacebaseRun.level.width()).scale(SIZE);
    }

    public static PointF tileCenterToWorld(int pos) {
        return new PointF(
                (pos % SpacebaseRun.level.width() + 0.5f) * SIZE,
                (pos / SpacebaseRun.level.width() + 0.5f) * SIZE);
    }

    public static Image tile(int pos, int tile) {
        if (TeleporterPads.showsPad(SpacebaseRun.level, pos, tile))
            return TeleporterPads.icon(SpacebaseRun.level, tile);
        Image img = new Image(instance.texture);
        img.frame(instance.tileset.get(instance.getTileVisual(pos, tile)));
        return img;
    }

    @Override
    public boolean overlapsScreenPoint(int x, int y) {
        return true;
    }

    @Override
    protected boolean needsRender(int pos) {
        if (map[pos] == Terrain.CHASM && SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.RegularLevel
                && ((com.wafitz.pixelspacebase.levels.RegularLevel) SpacebaseRun.level).isExteriorPlatformJump(pos)) {
            return false;
        }
        // Chasm cells are open space on every station deck, including Engineering.
        // Never draw the atlas's opaque chasm tile over the space backdrop.
        return map[pos] != Terrain.CHASM && Level.discoverable[pos];
    }
}
