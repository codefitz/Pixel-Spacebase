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
 */
package com.wafitz.pixelspacebase.ui;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.items.EscapePodOverride;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.blasters.BlasterWeapon;
import com.wafitz.pixelspacebase.items.equippablemodules.BiologicalDetector;
import com.wafitz.pixelspacebase.items.equippablemodules.EquippableModule;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterItemScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterTrapScanner;
import com.wafitz.pixelspacebase.items.keys.Key;
import com.wafitz.pixelspacebase.items.quest.CeremonialCandle;
import com.wafitz.pixelspacebase.items.quest.DroneParts;
import com.wafitz.pixelspacebase.items.quest.Embers;
import com.wafitz.pixelspacebase.items.quest.HardLightEmitter;
import com.wafitz.pixelspacebase.items.quest.Lazer;
import com.wafitz.pixelspacebase.items.quest.ScrewDriver;
import com.wafitz.pixelspacebase.items.quest.SpareBaseParts;
import com.wafitz.pixelspacebase.items.quest.XenoSkull;
import com.wafitz.pixelspacebase.items.weapon.melee.MeleeWeapon;
import com.wafitz.pixelspacebase.levels.DarkMazeLevel;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

import java.util.HashMap;
import java.util.Map;

/** Shows scanner pings above fog without revealing map cells or changing trap state. */
public class HunterSensorMarkers extends Group {

    static final int BIO_SIGNAL = 0xFF4DFF79;
    static final int ITEM_SIGNAL = 0xFF408CFF;
    static final int UPGRADE_SIGNAL = 0xFFC075FF;
    static final int RARE_SIGNAL = 0xFFFFD740;
    static final int QUEST_SIGNAL = 0xFFFFFFFF;
    static final int MALFUNCTION_SIGNAL = 0xFFFF862B;
    static final int TRAP_SIGNAL = 0xFFFF5A4E;

    private Tilemap outline;
    private int[] tiles;
    private final Map<Integer, ItemSprite> itemMarkers = new HashMap<>();
    private final Map<Integer, TrapMarker> trapMarkers = new HashMap<>();

    @Override
    public void update() {
        super.update();

        setAllHidden(itemMarkers);
        setAllHidden(trapMarkers);

        Level level = SpacebaseRun.level;
        if (level == null || SpacebaseRun.visible == null) return;

        boolean itemScannerActive = !(level instanceof DarkMazeLevel) && HunterItemScanner.active();
        boolean trapScannerActive = HunterTrapScanner.active();

        if (outline != null) outline.visible = trapScannerActive;
        if (trapScannerActive) updateOutline(level);

        if (itemScannerActive) {
            boolean detectLife = BiologicalDetector.active();
            for (int cell : level.heaps.keyArray()) {
                Heap heap = level.heaps.get(cell);
                int signal = itemSignal(heap, isVisible(cell), detectLife);
                if (signal != 0) showItemMarker(heap, cell, signal);
            }
        }

        if (trapScannerActive) {
            for (int cell : level.vents.keyArray()) {
                Vent vent = level.vents.get(cell);
                if (vent != null && vent.active
                        && !(vent.visible && isVisible(cell))) {
                    showTrapMarker(vent, cell);
                }
            }
        }
    }

    static int outlineTile(int terrain) {
        switch (terrain) {
            case Terrain.WALL:
            case Terrain.WALL_DECO:
                return 1;
            case Terrain.DOOR:
            case Terrain.OPEN_DOOR:
            case Terrain.SEALED_DOOR:
            case Terrain.LOCKED_DOOR:
            case Terrain.SECRET_DOOR:
                return 2;
            default:
                return 0;
        }
    }

    private void updateOutline(Level level) {
        if (outline == null) {
            int size = SpacebaseTilemap.SIZE;
            String key = "hunter-outline";
            if (!TextureCache.contains(key)) {
                // Frame zero is blank. Keep door states and wall decorations indistinguishable.
                Bitmap sheet = Bitmap.createBitmap(4 * size, size, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(sheet);
                Paint paint = new Paint();
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1);
                paint.setColor(0xAA54DBC9);
                canvas.drawRect(size + 0.5f, 0.5f, 2 * size - 0.5f, size - 0.5f, paint);
                paint.setStrokeWidth(2);
                paint.setColor(0xFFFFCC66);
                canvas.drawRect(2 * size + 3, 3, 3 * size - 3, size - 3, paint);
                TextureCache.add(key, new SmartTexture(sheet));
            }
            tiles = new int[level.length()];
            outline = new Tilemap(key, new TextureFilm(key, size, size));
            outline.map(tiles, level.width());
            addToBack(outline);
        }
        for (int cell = 0; cell < tiles.length; cell++) {
            int tile = Level.discoverable[cell] && !isVisible(cell) ? outlineTile(level.map[cell]) : 0;
            if (tiles[cell] != tile) {
                tiles[cell] = tile;
                outline.updateMapCell(cell);
            }
        }
    }

    static int itemSignal(Heap heap, boolean visible, boolean detectLife) {
        if (heap == null || heap.isEmpty()) return 0;
        if (detectLife && heap.type == Heap.Type.CONFUSEDSHAPESHIFTER) return BIO_SIGNAL;
        if (visible) return 0;

        switch (heap.type) {
            case HEAP:
            case CHEST:
            case LOCKED_CHEST:
            case JAMMED_CHEST:
            case CRYSTAL_CHEST:
            case CONFUSEDSHAPESHIFTER:
            case EMPTY_SPACESUIT:
            case REMAINS:
                break;
            default:
                return 0;
        }

        // Use one signal for the whole pile, regardless of which item is on top.
        boolean quest = false, rare = false, upgraded = false;
        for (Item item : heap.items) {
            if (item.malfunctioning) return MALFUNCTION_SIGNAL;
            if (item instanceof Key || item instanceof EscapePodOverride
                    || item instanceof CeremonialCandle || item instanceof DroneParts
                    || item instanceof Embers || item instanceof HardLightEmitter
                    || item instanceof Lazer || item instanceof ScrewDriver
                    || item instanceof SpareBaseParts || item instanceof XenoSkull) quest = true;
            if (item.unique || item instanceof EquippableModule
                    || (item instanceof MeleeWeapon && ((MeleeWeapon) item).tier >= 5)
                    || (item instanceof Armor && ((Armor) item).tier >= 5)) rare = true;
            if (item.level() > 0 && (item instanceof KindOfWeapon || item instanceof BlasterWeapon
                    || item instanceof Armor)) upgraded = true;
        }
        if (quest) return QUEST_SIGNAL;
        if (rare) return RARE_SIGNAL;
        return upgraded ? UPGRADE_SIGNAL : ITEM_SIGNAL;
    }

    private boolean isVisible(int cell) {
        return cell >= 0 && cell < SpacebaseRun.visible.length && SpacebaseRun.visible[cell];
    }

    private void setAllHidden(Map<Integer, ? extends com.watabou.noosa.Visual> markers) {
        for (com.watabou.noosa.Visual marker : markers.values()) {
            marker.visible = false;
        }
    }

    private void showItemMarker(Heap heap, int cell, int signal) {
        ItemSprite marker = itemMarkers.get(cell);
        if (marker == null) {
            marker = new ItemSprite();
            itemMarkers.put(cell, marker);
            add(marker);
        }
        // Keep closed containers disguised and never draw the item inside.
        marker.view(heap.image(), null);
        marker.color(signal);
        marker.alpha(signal == BIO_SIGNAL ? 0.7f + 0.3f * (float) Math.sin(Game.timeTotal * 5) : 0.9f);
        marker.center(SpacebaseTilemap.tileCenterToWorld(cell));
        marker.visible = true;
    }

    private void showTrapMarker(Vent vent, int cell) {
        TrapMarker marker = trapMarkers.get(cell);
        if (marker == null) {
            marker = new TrapMarker();
            trapMarkers.put(cell, marker);
            add(marker);
        }
        marker.frame(marker.film.get(TerrainFeaturesTilemap.trapVisual(vent)));
        marker.color(TRAP_SIGNAL);
        marker.alpha(0.9f);
        marker.point(SpacebaseTilemap.tileToWorld(cell));
        marker.visible = true;
    }

    private static class TrapMarker extends Image {
        final TextureFilm film;

        TrapMarker() {
            super(TerrainFeaturesTilemap.tilesTexture());
            film = new TextureFilm(texture, TerrainFeaturesTilemap.SIZE, TerrainFeaturesTilemap.SIZE);
        }
    }
}
