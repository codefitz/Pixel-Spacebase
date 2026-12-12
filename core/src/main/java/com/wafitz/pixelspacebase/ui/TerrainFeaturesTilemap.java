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
package com.wafitz.pixelspacebase.ui;

import android.graphics.Bitmap;


import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.mines.Mine;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.tweeners.ScaleTweener;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

//TODO add in a proper set of vfx for mines growing/withering, lightedvent burning, discovering vents
public class TerrainFeaturesTilemap extends Tilemap {

    public static final int SIZE = 16;

    private static TerrainFeaturesTilemap instance;

    private int[] map;
    private float[] tileVariance;

    private SparseArray<Mine> mines;
    private SparseArray<Vent> vents;

    // A few intact floors share the hint so only a search confirms a vent.
    static boolean hasFloorCrack(int tile, float variance) {
        return tile == Terrain.HIDDEN_VENT || (tile == Terrain.EMPTY && variance < 0.03f);
    }

    public void addFloorCracks(Group terrain) {
        String sheet = SpacebaseRun.level.tilesTex();
        if (!Assets.TILES_ENGINEERING.equals(sheet) && !Assets.TILES_CONTAINMENT_DECK.equals(sheet)) return;

        String key = "floor-crack";
        if (!TextureCache.contains(key)) {
            Bitmap crack = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
            int shadow = 0xA000090E;
            int edge = 0x506FA0A8;
            int[] x = {11, 10, 9, 9, 8, 7, 6, 6, 5};
            for (int i = 0; i < x.length; i++) {
                crack.setPixel(x[i], 3 + i, shadow);
                if (i % 3 != 0) crack.setPixel(x[i] + 1, 3 + i, edge);
            }
            crack.setPixel(7, 7, shadow);
            crack.setPixel(6, 6, shadow);
            crack.setPixel(5, 6, shadow);
            TextureCache.add(key, new SmartTexture(crack));
        }
        for (int i = 0; i < map.length; i++) {
            if (!hasFloorCrack(map[i], tileVariance[i])) continue;
            final int cell = i;
            Image crack = new Image(key) {
                @Override
                public void update() {
                    super.update();
                    visible = hasFloorCrack(map[cell], tileVariance[cell]);
                }
            };
            crack.point(SpacebaseTilemap.tileToWorld(cell));
            terrain.add(crack);
        }
    }

    public TerrainFeaturesTilemap(SparseArray<Mine> mines, SparseArray<Vent> vents) {
        super(tilesTexture(), new TextureFilm(tilesTexture(), SIZE, SIZE));

        this.mines = mines;
        this.vents = vents;

        Random.seed(SpacebaseRun.seedCurDepth());
        tileVariance = new float[SpacebaseRun.level.map.length];
        for (int i = 0; i < tileVariance.length; i++)
            tileVariance[i] = Random.Float();
        Random.seed();

        map(SpacebaseRun.level.map, SpacebaseRun.level.width());

        instance = this;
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
        if (com.wafitz.pixelspacebase.sprites.PixelDungeonSkins.active()) {
            Vent vent = vents.get(pos);
            if (vent != null && vent.visible && vent.active || mines.get(pos) != null) return 17;
            return tile == Terrain.SPENT_MINE ? 23 : -1;
        }
        if (vents.get(pos) != null) {
            Vent vent = vents.get(pos);
            if (!vent.visible || !vent.active) {
                return -1;
            } else {
                return trapVisual(vent);
            }
        }

        if (mines.get(pos) != null) {
            return mines.get(pos).image + 7 * 16;
        }

        if (tile == Terrain.SPENT_MINE) {
            return 126 + (tileVariance[pos] > 0.5f ? 1 : 0);
        } else if (tile == Terrain.OFFVENT || tile == Terrain.TRAMPLED_OFFVENT ||
                tile == Terrain.INACTIVE_VENT) {
            // These states have complete artwork in the terrain atlas.
            return -1;
        } else if (tile == Terrain.LIGHTEDVENT) {
            return -1;
        } else if (tile == Terrain.EMBERS) {
            return 13 + (tileVariance[pos] > 0.5f ? 1 : 0);
        }

        return -1;
    }

    public static Image tile(int pos, int tile) {
        Image img = new Image(instance.texture);
        img.frame(instance.tileset.get(instance.getTileVisual(pos, tile)));
        return img;
    }

    public static String tilesTexture() {
        return com.wafitz.pixelspacebase.sprites.PixelDungeonSkins.active()
                ? Assets.PD_TILES : Assets.TERRAIN_FEATURES;
    }

    /** The scanner uses the same trap artwork without revealing or disarming it. */
    public static int trapVisual(Vent vent) {
        return com.wafitz.pixelspacebase.sprites.PixelDungeonSkins.active()
                ? 17 : vent.color + vent.shape * 16;
    }

    public void growMine(final int pos) {
        final Image mine = tile(pos, map[pos]);
        mine.origin.set(8, 12);
        mine.scale.set(0);
        mine.point(SpacebaseTilemap.tileToWorld(pos));

        parent.add(mine);

        parent.add(new ScaleTweener(mine, new PointF(1, 1), 0.2f) {
            protected void onComplete() {
                mine.killAndErase();
                killAndErase();
                updateMapCell(pos);
            }
        });
    }

    @Override
    public boolean overlapsPoint(float x, float y) {
        return true;
    }

    @Override
    public boolean overlapsScreenPoint(int x, int y) {
        return true;
    }

    @Override
    protected boolean needsRender(int pos) {
        return data[pos] != -1;
    }
}
