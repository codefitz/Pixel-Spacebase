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
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class DeepContainmentCoreLevel extends Level {

    @Override
    protected boolean needsDoorlessRoom() {
        return false;
    }

    {
        color1 = 0x801500;
        color2 = 0xa68521;
    }

    private static final int WIDTH = 32;
    private static final int HEIGHT = 32;

    private static final int ROOM_LEFT = WIDTH / 2 - 1;
    private static final int ROOM_RIGHT = WIDTH / 2 + 1;
    private static final int ROOM_TOP = HEIGHT / 2 - 1;
    private static final int ROOM_BOTTOM = HEIGHT / 2 + 1;

    // Zero on saves generated before the bridge layout.
    private int bridgeBoss;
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
        bundle.put("bridgeBoss", bridgeBoss);
        bundle.put(STAIRS, stairs);
        bundle.put(ENTERED, enteredArena);
        bundle.put(DROPPED, keyDropped);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        bridgeBoss = bundle.getInt("bridgeBoss");
        stairs = bundle.getInt(STAIRS);
        enteredArena = bundle.getBoolean(ENTERED);
        keyDropped = bundle.getBoolean(DROPPED);
    }

    // Centred on the existing landing chamber so the seal and shortcut keep their cells.
    private static final int LEFT = 6, TOP = 5;
    private static final String[] BRIDGE = {
            "#######WWWWWWW#######",
            "####....CCCCC....####",
            "###..P..CCCCC..P..###",
            "##.................##",
            "#..FF.....B.....FF..#",
            "#..FF...........FF..#",
            "#.....~~.HHH.~~.....#",
            "#....~~..HHH..~~....#",
            "#...~~...HHH...~~...#",
            "#..~~...#####...~~..#",
            "#..~....#...#....~..#",
            "#..~..O.#.<.#.O..~..#",
            "#..~....#...#....~..#",
            "#..~~...#####...~~..#",
            "#...~~.........~~...#",
            "#.O..~~~~...~~~~..O.#",
            "##.................##",
            "###..P.........P..###",
            "##########>##########"
    };

    @Override
    protected boolean build() {
        for (int y = 0; y < BRIDGE.length; y++) {
            for (int x = 0; x < BRIDGE[y].length(); x++) {
                int cell = LEFT + x + (TOP + y) * width();
                switch (BRIDGE[y].charAt(x)) {
                    case '#': map[cell] = Terrain.WALL; break;
                    case 'W': map[cell] = Terrain.WALL_DECO; break;
                    case 'C': case 'P': case 'F': map[cell] = Terrain.STATUE_SP; break;
                    case 'H': map[cell] = Terrain.STATUE; break;
                    case '~': map[cell] = Terrain.WATER; break;
                    case 'O': map[cell] = Terrain.CHASM; break;
                    case '<': entrance = cell; map[cell] = Terrain.ENTRANCE; break;
                    case '>': exit = cell; map[cell] = Terrain.LOCKED_EXIT; break;
                    case 'B': bridgeBoss = cell; map[cell] = Terrain.EMPTY; break;
                    default: map[cell] = Terrain.EMPTY;
                }
            }
        }
        return true;
    }

    @Override
    protected void decorate() {
    }

    public int bridgeVisual(int cell, int tile) {
        if (bridgeBoss == 0) return -1;
        int x = cell % width() - LEFT;
        int y = cell / width() - TOP;
        if (y < 0 || y >= BRIDGE.length || x < 0 || x >= BRIDGE[y].length()) return -1;
        if (tile == Terrain.WALL_DECO && BRIDGE[y].charAt(x) == 'W') return 64 + x - 7;
        if (tile == Terrain.STATUE && BRIDGE[y].charAt(x) == 'H') return 73 + (y - 6) * 16 + x - 9;
        if (tile == Terrain.STATUE_SP) {
            switch (BRIDGE[y].charAt(x)) {
                case 'P': return 71;
                case 'F': return 76 + (y - 4) * 16 + (x < 10 ? x - 3 : x - 16);
                case 'C': return 80 + (y - 1) * 16 + x - 8;
            }
        }
        return -1;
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
            if (bridgeBoss != 0) {
                boss.pos = bridgeBoss;
            } else {
                do {
                    boss.pos = Random.Int(length());
                } while (
                        !passable[boss.pos] ||
                                isPlasmaCell(boss.pos) ||
                                SpacebaseRun.visible[boss.pos]);
            }
            GameScene.add(boss);
            boss.spawnAngels();

            stairs = entrance;
            entrance = -1;
        }
    }

    private void doMagic(int cell) {
        set(cell, bridgeBoss == 0 ? Terrain.EMPTY_SP : Terrain.EMPTY);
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
            case Terrain.STATUE_SP:
                if (bridgeBoss != 0) return Messages.get(this, "fixture_name");
            case Terrain.STATUE:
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
            case Terrain.STATUE_SP:
                if (bridgeBoss != 0) return Messages.get(this, "fixture_desc");
            case Terrain.STATUE:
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
