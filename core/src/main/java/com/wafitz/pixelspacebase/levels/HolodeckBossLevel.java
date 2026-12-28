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
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.mobs.Bestiary;
import com.wafitz.pixelspacebase.actors.mobs.HolodeckMonarch;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.keys.MasterKeycard;
import com.wafitz.pixelspacebase.levels.painters.Painter;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class HolodeckBossLevel extends Level {

    {
        color1 = 0x4b6636;
        color2 = 0xf2f2f2;
    }

    private static final int TOP = 2;
    private static final int HALL_WIDTH = 7;
    private static final int HALL_HEIGHT = 15;
    private static final int CHAMBER_HEIGHT = 3;

    private static final int WIDTH = 32;

    private static final int LEFT = (WIDTH - HALL_WIDTH) / 2;
    private static final int CENTER = LEFT + HALL_WIDTH / 2;

    private int arenaDoor;
    private boolean enteredArena = false;
    private boolean keyDropped = false;

    @Override
    public String tilesTex() {
        return Y.Quest.isHolodeckPoweredDown()
                ? Assets.HOLODECK_TILES_POWERED_DOWN
                : Assets.HOLODECK_TILES_ACTIVE;
    }

    @Override
    public String waterTex() {
        return Assets.WATER_HABITATION_RING;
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
        restoreArenaState();
    }

    void restoreArenaState() {
        // Older saves could spawn the Monarch in the sealed rescue chamber.
        for (Mob mob : mobs) {
            if (mob instanceof HolodeckMonarch && isDoorlessRoomCell(mob.pos)) {
                for (int cell = 0; cell < length(); cell++) {
                    if (passable[cell] && outsideEntraceRoom(cell) && findMob(cell) == null
                            && (SpacebaseRun.hero == null || cell != SpacebaseRun.hero.pos)) {
                        mob.pos = cell;
                        break;
                    }
                }
            }
        }
        if (keyDropped || rescueBossDefeated) {
            enteredArena = true;
            unseal();
            if (map[arenaDoor] == Terrain.LOCKED_DOOR) {
                map[arenaDoor] = Terrain.DOOR;
                buildFlagMaps();
            }
        }
    }

    @Override
    protected boolean build() {

        Painter.fill(this, LEFT, TOP, HALL_WIDTH, HALL_HEIGHT, Terrain.EMPTY);
        Painter.fill(this, CENTER, TOP, 1, HALL_HEIGHT, Terrain.EMPTY_SP);

        int y = TOP + 1;
        while (y < TOP + HALL_HEIGHT) {
            map[y * width() + CENTER - 2] = Terrain.STATUE_SP;
            map[y * width() + CENTER + 2] = Terrain.STATUE_SP;
            y += 2;
        }

        int left = pedestal(true);
        int right = pedestal(false);
        map[left] = map[right] = Terrain.PEDESTAL;
        for (int i = left + 1; i < right; i++) {
            map[i] = Terrain.EMPTY_SP;
        }

        exit = (TOP - 1) * width() + CENTER;
        map[exit] = Terrain.LOCKED_EXIT;

        arenaDoor = (TOP + HALL_HEIGHT) * width() + CENTER;
        map[arenaDoor] = Terrain.DOOR;

        Painter.fill(this, LEFT, TOP + HALL_HEIGHT + 1, HALL_WIDTH, CHAMBER_HEIGHT, Terrain.EMPTY);
        Painter.fill(this, LEFT, TOP + HALL_HEIGHT + 1, 1, CHAMBER_HEIGHT, Terrain.BOOKSHELF);
        Painter.fill(this, LEFT + HALL_WIDTH - 1, TOP + HALL_HEIGHT + 1, 1, CHAMBER_HEIGHT, Terrain.BOOKSHELF);

        entrance = arenaDoor + (1 + CHAMBER_HEIGHT / 2) * width();
        map[entrance] = Terrain.ENTRANCE;

        return true;
    }

    @Override
    protected void decorate() {

        for (int i = 0; i < length(); i++) {
            // Keep random smoke and debris off the bay and its perimeter.
            int row = i / width() - TOP - HALL_HEIGHT;
            if (row >= 0 && row <= CHAMBER_HEIGHT + 1
                    && Math.abs(i % width() - CENTER) <= HALL_WIDTH / 2 + 1) continue;
            if (map[i] == Terrain.EMPTY && Random.Int(10) == 0) {
                map[i] = Terrain.EMPTY_DECO;
            } else if (map[i] == Terrain.WALL && Random.Int(8) == 0) {
                map[i] = Terrain.WALL_DECO;
            }
        }

        int sign = arenaDoor + width() + 2;
        map[sign] = Terrain.SIGN;
    }

    public int pedestal(boolean left) {
        if (left) {
            return (TOP + HALL_HEIGHT / 2) * width() + CENTER - 2;
        } else {
            return (TOP + HALL_HEIGHT / 2) * width() + CENTER + 2;
        }
    }

    public boolean isEntranceRoom(int cell) {
        int x = cell % width();
        int y = cell / width();
        return x >= LEFT && x < LEFT + HALL_WIDTH
                && y > TOP + HALL_HEIGHT && y <= TOP + HALL_HEIGHT + CHAMBER_HEIGHT;
    }

    public boolean isArenaDoor(int cell) {
        return cell == arenaDoor;
    }

    /** Tile frames reserved in the powered-down atlas for the departure pad. */
    public int exitPadVisual(int cell, int terrain) {
        if (terrain != Terrain.EMPTY && terrain != Terrain.EMPTY_SP
                && terrain != Terrain.EMPTY_DECO && terrain != Terrain.EXIT
                && terrain != Terrain.LOCKED_EXIT
                && terrain != Terrain.UNLOCKED_EXIT) {
            return -1;
        }

        if (Math.abs(cell % width() - exit % width()) > 1
                || Math.abs(cell / width() - exit / width()) > 1) return -1;

        if (cell == exit) return 1;
        int dx = cell % width() - exit % width();
        int dy = cell / width() - exit / width();
        return 48 + (dy + 1) * 3 + dx + 1;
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
                pos =
                        Random.IntRange(LEFT + 1, LEFT + HALL_WIDTH - 2) +
                                Random.IntRange(TOP + HALL_HEIGHT + 1, TOP + HALL_HEIGHT + CHAMBER_HEIGHT) * width();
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

    @Override
    public void press(int cell, Char hero) {

        super.press(cell, hero);

        if (!enteredArena && !keyDropped && !rescueBossDefeated && outsideEntraceRoom(cell) && hero == SpacebaseRun.hero) {

            enteredArena = true;
            seal();

            Mob boss = Bestiary.mob(SpacebaseRun.depth);
            boss.state = boss.WANDERING;
            int count = 0;
            do {
                boss.pos = Random.Int(length());
            } while (
                    !passable[boss.pos] ||
                            !outsideEntraceRoom(boss.pos) ||
                            (SpacebaseRun.visible[boss.pos] && count++ < 20));
            GameScene.add(boss);

            if (SpacebaseRun.visible[boss.pos]) {
                boss.notice();
                boss.sprite.alpha(0);
                boss.sprite.parent.add(new AlphaTweener(boss.sprite, 1, 0.1f));
            }

            set(arenaDoor, Terrain.LOCKED_DOOR);
            GameScene.updateMap(arenaDoor);
            SpacebaseRun.observe();
        }
    }

    @Override
    public Heap drop(Item item, int cell) {

        if (!keyDropped && item instanceof MasterKeycard) {

            keyDropped = true;
            unseal();

            set(arenaDoor, Terrain.DOOR);
            GameScene.updateMap(arenaDoor);
            SpacebaseRun.observe();
        }

        return super.drop(item, cell);
    }

    private boolean outsideEntraceRoom(int cell) {
        return insideMap(cell) && !isDoorlessRoomCell(cell)
                && cell / width() < arenaDoor / width();
    }

    @Override
    public String tileName(int tile) {
        switch (tile) {
            case Terrain.WATER:
                return Messages.get(HabitationRingLevel.class, "water_name");
            case Terrain.OFFVENT:
                return Messages.get(HabitationRingLevel.class, "off_vent_name");
            default:
                return super.tileName(tile);
        }
    }

    @Override
    public String tileDesc(int tile) {
        switch (tile) {
            case Terrain.WATER:
                return Messages.get(HabitationRingLevel.class, "water_desc");
            case Terrain.ENTRANCE:
                return Messages.get(HabitationRingLevel.class, "entrance_desc");
            case Terrain.EXIT:
                return Messages.get(HabitationRingLevel.class, "exit_desc");
            case Terrain.WALL_DECO:
            case Terrain.EMPTY_DECO:
                return Messages.get(HabitationRingLevel.class, "deco_desc");
            case Terrain.EMPTY_SP:
                return Messages.get(HabitationRingLevel.class, "sp_desc");
            case Terrain.STATUE:
            case Terrain.STATUE_SP:
                return Messages.get(HabitationRingLevel.class, "statue_desc");
            case Terrain.BOOKSHELF:
                return Messages.get(HabitationRingLevel.class, "bookshelf_desc");
            default:
                return super.tileDesc(tile);
        }
    }

    @Override
    public Group addVisuals() {
        super.addVisuals();
        TextureFilm spacebaseTiles = new TextureFilm(
                Assets.HOLODECK_ARRIVAL, SpacebaseTilemap.SIZE, SpacebaseTilemap.SIZE);
        // The arrival chamber, its surrounding wall ring and the arena threshold
        // are physical Habitat hardware in both holodeck power states.
        for (int y = TOP + HALL_HEIGHT; y <= TOP + HALL_HEIGHT + CHAMBER_HEIGHT + 1; y++) {
            for (int x = LEFT - 1; x <= LEFT + HALL_WIDTH; x++) {
                int cell = x + y * width();
                visuals.add(new SpacebaseEntranceTile(cell, spacebaseTiles));
            }
        }
        HabitationRingLevel.addHabitationVisuals(this, visuals);
        return visuals;
    }

    private class SpacebaseEntranceTile extends Image {
        private final int cell;
        private final TextureFilm tileset;
        private int terrain = Integer.MIN_VALUE;
        private boolean hasVisual;

        SpacebaseEntranceTile(int cell, TextureFilm tileset) {
            super(Assets.HOLODECK_ARRIVAL);
            this.cell = cell;
            this.tileset = tileset;
            x = cell % HolodeckBossLevel.this.width() * SpacebaseTilemap.SIZE;
            y = cell / HolodeckBossLevel.this.width() * SpacebaseTilemap.SIZE;
            updateTerrain();
            visible = hasVisual && Level.discoverable[cell];
        }

        @Override
        public void update() {
            super.update();
            if (map[cell] != terrain) updateTerrain();
            visible = hasVisual && Level.discoverable[cell];
        }

        private void updateTerrain() {
            terrain = map[cell];
            int visual = arrivalVisual(cell);
            if (visual >= 0) frame(tileset.get(visual));
            hasVisual = visual >= 0;
        }
    }

    int arrivalVisual(int cell) {
        int dx = cell % width() - CENTER;
        int row = cell / width() - TOP - HALL_HEIGHT;
        switch (map[cell]) {
            case Terrain.WALL:
            case Terrain.WALL_DECO:
                if (row == 0) return 20 + dx;
                if (row == CHAMBER_HEIGHT + 1) return Math.abs(dx) <= HALL_WIDTH / 2
                        ? 28 : dx < 0 ? 27 : 29;
                return dx < 0 ? 25 : 26;
            case Terrain.BOOKSHELF: return 10;
            case Terrain.SIGN: return 11;
            case Terrain.DOOR: return 12;
            case Terrain.OPEN_DOOR: return 13;
            case Terrain.LOCKED_DOOR: return 14;
            case Terrain.ENTRANCE:
            case Terrain.EMPTY:
            case Terrain.EMPTY_DECO:
            case Terrain.EMPTY_SP:
                // Older saves have an offset pad or terminal. Keep the platform compact there.
                if (entrance != arenaDoor + 2 * width() || map[entrance - width() + 1] == Terrain.SIGN) {
                    return cell == entrance ? 15 : 0;
                }
                return Math.abs(dx) <= 1 ? 2 + (row - 1) * 3 + dx : 0;
            default:
                return -1;
        }
    }
}
