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
import com.wafitz.pixelspacebase.Bones;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.mobs.ContainmentMass;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.particles.FlameParticle;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.keys.MasterKeycard;
import com.wafitz.pixelspacebase.levels.painters.Painter;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DeepContainmentCoreLevel extends Level {

    @Override
    protected boolean needsDoorlessRoom() {
        return false;
    }

    {
        color1 = 0x801500;
        color2 = 0xa68521;

        viewDistance = 3;
    }

    private static final int WIDTH = 32;
    private static final int HEIGHT = 32;

    private static final int ROOM_LEFT = WIDTH / 2 - 1;
    private static final int ROOM_RIGHT = WIDTH / 2 + 1;
    private static final int ROOM_TOP = HEIGHT / 2 - 1;
    private static final int ROOM_BOTTOM = HEIGHT / 2 + 1;

    private int stairs = -1;
    private boolean enteredArena = false;
    private boolean keyDropped = false;

    // The east tile of the starting room stays intact when the arena seals.
    private int shortcutDoorCell() {
        return (stairs >= 0 ? stairs : entrance) + 1;
    }

    public int openShortcutDoor() {
        int cell = shortcutDoorCell();
        map[cell] = Terrain.ENTRANCE;
        buildFlagMaps();
        return cell;
    }

    public boolean isShortcutDoor(int cell) {
        return cell == shortcutDoorCell() && map[cell] == Terrain.ENTRANCE;
    }

    public int campaignEntrance() {
        int door = shortcutDoorCell();
        return entrance < 0 && isShortcutDoor(door) ? door : entrance;
    }

    public boolean shortcutMeltsOnRetreat() {
        if (!enteredArena) return true;
        for (Mob mob : mobs) {
            if (mob.isAlive() && (mob instanceof ContainmentMass.BurningFist
                    || mob instanceof ContainmentMass.RottingFist)) return true;
        }
        return false;
    }

    @Override
    public String tilesTex() {
        return Assets.TILES_CONTAINMENT_DECK;
    }

    @Override
    public String waterTex() {
        return Assets.WATER_CONTAINMENT_DECK;
    }

    private static final String STAIRS = "stairs";
    private static final String ENTERED = "entered";
    private static final String DROPPED = "droppped";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(STAIRS, stairs);
        bundle.put(ENTERED, enteredArena);
        bundle.put(DROPPED, keyDropped);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        stairs = bundle.getInt(STAIRS);
        enteredArena = bundle.getBoolean(ENTERED);
        keyDropped = bundle.getBoolean(DROPPED);
    }

    @Override
    protected boolean build() {

        for (int i = 0; i < 5; i++) {

            int top = Random.IntRange(2, ROOM_TOP - 1);
            int bottom = Random.IntRange(ROOM_BOTTOM + 1, 22);
            Painter.fill(this, 2 + i * 4, top, 4, bottom - top + 1, Terrain.EMPTY);

            if (i == 2) {
                exit = (i * 4 + 3) + (top - 1) * width();
            }

            for (int j = 0; j < 4; j++) {
                if (Random.Int(2) == 0) {
                    int y = Random.IntRange(top + 1, bottom - 1);
                    map[i * 4 + j + y * width()] = Terrain.WALL_DECO;
                }
            }
        }

        map[exit] = Terrain.LOCKED_EXIT;

        Painter.fill(this, ROOM_LEFT - 1, ROOM_TOP - 1,
                ROOM_RIGHT - ROOM_LEFT + 3, ROOM_BOTTOM - ROOM_TOP + 3, Terrain.WALL);
        Painter.fill(this, ROOM_LEFT, ROOM_TOP,
                ROOM_RIGHT - ROOM_LEFT + 1, ROOM_BOTTOM - ROOM_TOP + 1, Terrain.EMPTY);

        entrance = Random.Int(ROOM_LEFT + 1, ROOM_RIGHT - 1) +
                Random.Int(ROOM_TOP + 1, ROOM_BOTTOM - 1) * width();
        map[entrance] = Terrain.ENTRANCE;

        boolean[] patch = Patch.generate(this, 0.45f, 6);
        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.EMPTY && patch[i]) {
                map[i] = Terrain.WATER;
            }
        }

        return true;
    }

    @Override
    protected void decorate() {

        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.EMPTY && Random.Int(10) == 0) {
                map[i] = Terrain.EMPTY_DECO;
            }
        }

        addFloorHoles();
    }

    private void addFloorHoles() {
        for (int lane = 0; lane < 5; lane++) {
            ArrayList<Integer> candidates = new ArrayList<>();
            int left = 2 + lane * 4;
            for (int y = 2; y < 23; y++) {
                for (int x = left; x < left + 4; x++) {
                    int cell = x + y * width();
                    if (map[cell] != Terrain.EMPTY && map[cell] != Terrain.EMPTY_DECO) continue;
                    if (insideBossArenaOrApproach(x, y) || nearCriticalTile(cell)) continue;
                    candidates.add(cell);
                }
            }

            // One hole per corridor keeps the gaps distributed instead of clustered.
            CommandFloorHoles.scatter(this, candidates, 1);
        }
    }

    private boolean insideBossArenaOrApproach(int x, int y) {
        return x >= ROOM_LEFT - 2 && x <= ROOM_RIGHT + 2
                && y >= ROOM_TOP - 2 && y <= ROOM_BOTTOM + 2;
    }

    private boolean nearCriticalTile(int cell) {
        int x = cell % width();
        int y = cell / width();
        return manhattanDistance(x, y, entrance) <= 2
                || manhattanDistance(x, y, exit) <= 2;
    }

    private int manhattanDistance(int x, int y, int cell) {
        if (cell < 0 || cell >= length()) return Integer.MAX_VALUE;
        return Math.abs(x - cell % width()) + Math.abs(y - cell / width());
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
            int pos = -1;
            for (int attempt = 0; attempt < 100; attempt++) {
                pos = Random.IntRange(ROOM_LEFT, ROOM_RIGHT) + Random.IntRange(ROOM_TOP + 1, ROOM_BOTTOM) * width();
                if (pos != entrance && map[pos] != Terrain.SIGN && !isPlasmaCell(pos)) break;
                pos = -1;
            }
            if (pos >= 0) drop(item, pos).type = Heap.Type.REMAINS;
        }
    }

    @Override
    public int randomRespawnCell() {
        if (entrance == -1) return entrance;
        for (int attempts = 0; attempts < 32; attempts++) {
            int cell = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
            if (passable[cell] && !isPlasmaCell(cell)) return cell;
        }
        return -1;
    }

    @Override public int rescueBossLandingCell() {
        for (int offset : new int[]{-1, 1, -width(), width()}) {
            int cell = entrance + offset;
            if (insideMap(cell) && passable[cell] && !isPlasmaCell(cell)) return cell;
        }
        return super.rescueBossLandingCell();
    }

    @Override
    public void press(int cell, Char hero) {

        super.press(cell, hero);

        if (!enteredArena && hero == SpacebaseRun.hero && cell != entrance) {

            enteredArena = true;
            seal();

            for (int i = ROOM_LEFT - 1; i <= ROOM_RIGHT + 1; i++) {
                doMagic((ROOM_TOP - 1) * width() + i);
                doMagic((ROOM_BOTTOM + 1) * width() + i);
            }
            for (int i = ROOM_TOP; i < ROOM_BOTTOM + 1; i++) {
                doMagic(i * width() + ROOM_LEFT - 1);
                doMagic(i * width() + ROOM_RIGHT + 1);
            }
            doMagic(entrance);
            GameScene.updateMap();

            SpacebaseRun.observe();

            ContainmentMass boss = new ContainmentMass();
            do {
                boss.pos = Random.Int(length());
            } while (
                    !passable[boss.pos] ||
                            isPlasmaCell(boss.pos) ||
                            SpacebaseRun.visible[boss.pos]);
            GameScene.add(boss);
            boss.spawnAngels();

            stairs = entrance;
            entrance = -1;
        }
    }

    private void doMagic(int cell) {
        set(cell, Terrain.EMPTY_SP);
        CellEmitter.get(cell).start(FlameParticle.FACTORY, 0.1f, 3);
    }

    @Override
    public Heap drop(Item item, int cell) {

        if (!keyDropped && item instanceof MasterKeycard) {
            keyDropped = true;
            unseal();

            entrance = stairs;
            set(entrance, Terrain.ENTRANCE);
            GameScene.updateMap(entrance);
        }

        return super.drop(item, cell);
    }

    public boolean isEscapePodHatch(int cell, int tile) {
        return cell == exit && (tile == Terrain.LOCKED_EXIT || tile == Terrain.UNLOCKED_EXIT
                || tile == Terrain.EXIT);
    }

    @Override
    public String tileName(int tile) {
        switch (tile) {
            case Terrain.LOCKED_EXIT:
            case Terrain.UNLOCKED_EXIT:
            case Terrain.EXIT:
                return Messages.get(this, "escape_hatch_name");
            case Terrain.WATER:
                return Messages.get(DeepContainmentDeckLevel.class, "plasma_name");
            case Terrain.LIGHTEDVENT:
                return Messages.get(DeepContainmentDeckLevel.class, "lightedvent_name");
            case Terrain.OFFVENT:
                return Messages.get(DeepContainmentDeckLevel.class, "off_vent_name");
            case Terrain.STATUE:
            case Terrain.STATUE_SP:
                return Messages.get(DeepContainmentDeckLevel.class, "statue_name");
            default:
                return super.tileName(tile);
        }
    }

    @Override
    public String tileDesc(int tile) {
        switch (tile) {
            case Terrain.LOCKED_EXIT:
                return Messages.get(this, "escape_hatch_locked");
            case Terrain.UNLOCKED_EXIT:
            case Terrain.EXIT:
                return Messages.get(this, "escape_hatch_open");
            case Terrain.WATER:
                return Messages.get(DeepContainmentDeckLevel.class, "plasma_desc");
            case Terrain.STATUE:
            case Terrain.STATUE_SP:
                return Messages.get(DeepContainmentDeckLevel.class, "statue_desc");
            case Terrain.BOOKSHELF:
                return Messages.get(DeepContainmentDeckLevel.class, "bookshelf_desc");
            default:
                return super.tileDesc(tile);
        }
    }

    @Override
    public Group addVisuals() {
        super.addVisuals();
        DeepContainmentDeckLevel.addContainmentVisuals(this, visuals);
        return visuals;
    }
}
