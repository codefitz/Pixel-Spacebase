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
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.wafitz.pixelspacebase.levels.Room.Type;
import com.wafitz.pixelspacebase.levels.painters.ChangingRoomPainter;
import com.wafitz.pixelspacebase.levels.vents.BlazingVent;
import com.wafitz.pixelspacebase.levels.vents.DisarmingVent;
import com.wafitz.pixelspacebase.levels.vents.ExplosiveVent;
import com.wafitz.pixelspacebase.levels.vents.FlockVent;
import com.wafitz.pixelspacebase.levels.vents.FrostVent;
import com.wafitz.pixelspacebase.levels.vents.GrippingVent;
import com.wafitz.pixelspacebase.levels.vents.GuardianVent;
import com.wafitz.pixelspacebase.levels.vents.LightningVent;
import com.wafitz.pixelspacebase.levels.vents.MalfunctioningVent;
import com.wafitz.pixelspacebase.levels.vents.OozeVent;
import com.wafitz.pixelspacebase.levels.vents.PitfallVent;
import com.wafitz.pixelspacebase.levels.vents.RockfallVent;
import com.wafitz.pixelspacebase.levels.vents.SpearVent;
import com.wafitz.pixelspacebase.levels.vents.SummoningVent;
import com.wafitz.pixelspacebase.levels.vents.TeleportationVent;
import com.wafitz.pixelspacebase.levels.vents.VenomVent;
import com.wafitz.pixelspacebase.levels.vents.WarpingVent;
import com.wafitz.pixelspacebase.levels.vents.WeakeningVent;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.ui.ChangingRoomTile;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.watabou.noosa.Group;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;

public class HabitationRingLevel extends RegularLevel {

    public static final int TRANSPORTER_FLOOR_VISUAL = 64;
    public static final int CHANGING_ROOM_FLOOR_VISUAL = 66;
    public static final int TRANSPORTER_WALL_VISUAL = 65;
    private static final int HABITAT_BAY_FLOOR = 70;
    private static final int HABITAT_BAY_WALL = 71;
    private static final int HABITAT_BAY_LIGHT_WALL = 72;
    private static final int HABITAT_BAY_PLATFORM = 73;

    /** Keep the bathroom floor independent of the deck floor and its random variants. */
    public int changingRoomFloorVisual(int pos, int terrain) {
        if (terrain != Terrain.EMPTY && terrain != Terrain.EMPTY_DECO
                && terrain != Terrain.EMPTY_SP) return -1;
        Room room = changingRoom();
        int x = pos % width();
        int y = pos / width();
        return room != null && x > room.left && x < room.right
                && y > room.top && y < room.bottom ? CHANGING_ROOM_FLOOR_VISUAL : -1;
    }

    /** Visual-only room treatment, derived from room bounds restored with existing saves. */
    public static int transporterRoomVisual(Level level, int pos, int terrain) {
        if (!(level instanceof RegularLevel)
                || !Assets.TILES_HABITATION_RING.equals(level.tilesTex())) return -1;
        RegularLevel regular = (RegularLevel) level;
        int x = pos % level.width();
        int y = pos / level.width();
        Room room = containsRoomCell(regular.roomEntrance, x, y) ? regular.roomEntrance
                : containsRoomCell(regular.roomExit, x, y) ? regular.roomExit : null;
        if (room == null) return -1;

        if (level instanceof HabitationRingLevel) {
            switch (terrain) {
                case Terrain.EMPTY:
                case Terrain.EMPTY_DECO:
                case Terrain.EMPTY_SP:
                case Terrain.HIDDEN_VENT:
                case Terrain.VENT:
                case Terrain.EMBERS:
                case Terrain.SPENT_MINE:
                    int pad = room == regular.roomEntrance ? level.entrance : level.exit;
                    HabitationRingLevel habitat = (HabitationRingLevel) level;
                    int quadrant = habitat.platformQuadrant(pos, habitat.platformOrigin(room, pad));
                    if (quadrant >= 0) return HABITAT_BAY_PLATFORM + quadrant;
                    return terrain == Terrain.EMBERS || terrain == Terrain.SPENT_MINE ? -1 : HABITAT_BAY_FLOOR;
                case Terrain.WALL:
                case Terrain.WALL_DECO:
                case Terrain.SECRET_DOOR:
                    return y == room.top && x > room.left && x < room.right
                            ? HABITAT_BAY_LIGHT_WALL : HABITAT_BAY_WALL;
                default:
                    return -1;
            }
        }

        switch (terrain) {
            case Terrain.EMPTY:
            case Terrain.EMPTY_DECO:
                return TRANSPORTER_FLOOR_VISUAL;
            case Terrain.WALL:
            case Terrain.WALL_DECO:
                return TRANSPORTER_WALL_VISUAL;
            default:
                // Keep pads, doors, water, hazards and usable fixtures recognisable.
                return -1;
        }
    }

    private static boolean containsRoomCell(Room room, int x, int y) {
        return room != null && x >= room.left && x <= room.right
                && y >= room.top && y <= room.bottom;
    }

    {
        color1 = 0x4b6636;
        color2 = 0xf2f2f2;
    }

    @Override
    public String tilesTex() {
        return Assets.TILES_HABITATION_RING;
    }

    @Override
    public String waterTex() {
        return Assets.WATER_HABITATION_RING;
    }

    @Override
    protected boolean build() {
        // Habitat decks are no longer flooded, including the flooded-deck announcement.
        if (feeling == Feeling.WATER) feeling = Feeling.NONE;
        return super.build();
    }

    @Override
    protected void paint() {
        super.paint();
        entrance = placeTransporterPad(roomEntrance, entrance);
        exit = placeTransporterPad(roomExit, exit);
    }

    private int placeTransporterPad(Room room, int pad) {
        int x = (room.left + room.right - 1) / 2;
        int y = (room.top + room.bottom - 1) / 2;
        int cell = x + y * width();
        if (map[cell] != Terrain.EMPTY) return pad;
        map[cell] = map[pad];
        map[pad] = Terrain.EMPTY;
        return cell;
    }

    // Grow the platform inward from the pad so it also fits around older saved pad positions.
    private int platformOrigin(Room room, int pad) {
        int x = pad % width();
        int y = pad / width();
        if (x > (room.left + room.right) / 2) x--;
        if (y > (room.top + room.bottom) / 2) y--;
        return x + y * width();
    }

    private int platformQuadrant(int cell, int origin) {
        int dx = cell % width() - origin % width();
        int dy = cell / width() - origin / width();
        return dx >= 0 && dx < 2 && dy >= 0 && dy < 2 ? dx + 2 * dy : -1;
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (prepareTransporterRooms()) buildFlagMaps();
    }

    boolean prepareTransporterRooms() {
        // Run both repairs even if the arrival room was already prepared.
        return prepareTransporterRoom(roomEntrance, entrance) | prepareTransporterRoom(roomExit, exit);
    }

    private boolean prepareTransporterRoom(Room room, int pad) {
        if (room == null) return false;
        int origin = platformOrigin(room, pad);
        int panels = 0;
        boolean changed = false;
        for (int y = room.top + 1; y < room.bottom; y++) {
            for (int x = room.left + 1; x < room.right; x++) {
                int cell = x + y * width();
                switch (map[cell]) {
                    case Terrain.LIGHTEDVENT:
                    case Terrain.OFFVENT:
                    case Terrain.TRAMPLED_OFFVENT:
                    case Terrain.HIDDEN_VENT:
                    case Terrain.VENT:
                    case Terrain.INACTIVE_VENT:
                        if (platformQuadrant(cell, origin) >= 0 || ++panels > 2) {
                            map[cell] = Terrain.EMPTY;
                            vents.remove(cell);
                            changed = true;
                        }
                        break;
                }
            }
        }
        for (int offset : new int[]{0, 1, width(), width() + 1}) {
            int cell = origin + offset;
            if (map[cell] == Terrain.SIGN || map[cell] == Terrain.BREAKER) {
                changed |= moveBayFixture(room, origin, cell);
            }
        }
        return changed;
    }

    private boolean moveBayFixture(Room room, int origin, int fixture) {
        for (int y = room.top + 1; y < room.bottom; y++) {
            for (int x = room.left + 1; x < room.right; x++) {
                int cell = x + y * width();
                int terrain = map[cell];
                if (platformQuadrant(cell, origin) < 0
                        && (terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_SP || terrain == Terrain.EMPTY_DECO)
                        && heaps.get(cell) == null && mines.get(cell) == null && findMob(cell) == null) {
                    map[cell] = map[fixture];
                    map[fixture] = Terrain.EMPTY;
                    return true;
                }
            }
        }
        return false;
    }

    protected boolean[] water() {
        // Shower basins are painted by ChangingRoomPainter, never across the deck.
        return new boolean[length()];
    }

    protected boolean[] lightedvent() {
        return Patch.generate(this, feeling == Feeling.LIGHTEDVENT ? 0.60f : 0.40f, 3);
    }

    @Override
    protected Class<?>[] ventClasses() {
        return new Class[]{BlazingVent.class, FrostVent.class, SpearVent.class, VenomVent.class,
                ExplosiveVent.class, GrippingVent.class, LightningVent.class, RockfallVent.class, OozeVent.class, WeakeningVent.class,
                MalfunctioningVent.class, FlockVent.class, GuardianVent.class, PitfallVent.class, SummoningVent.class, TeleportationVent.class,
                DisarmingVent.class, WarpingVent.class};
    }

    @Override
    protected float[] ventChances() {
        return new float[]{8, 8, 8, 8,
                4, 4, 4, 4, 4, 4,
                2, 2, 2, 2, 2, 2,
                1, 1};
    }

    @Override
    protected boolean assignRoomType() {
        if (!super.assignRoomType()) return false;

        for (Room r : rooms) {
            if (r.type == Type.TUNNEL) {
                r.type = Type.PASSAGE;
            } else if (r.type == Type.POOL) {
                // Avoid creating aquatic enemies in a pool that will become dry floor.
                r.type = Type.STANDARD;
            }
        }

        return assignChangingRoom(rooms);
    }

    static boolean assignChangingRoom(List<Room> rooms) {
        ArrayList<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (room.type == Type.CHANGING_ROOM) return true;
            if (room.type == Type.STANDARD && room.width() >= 4 && room.height() >= 4
                    && !room.connected.isEmpty()) {
                candidates.add(room);
            }
        }
        if (candidates.isEmpty()) return false;
        Random.element(candidates).type = Type.CHANGING_ROOM;
        return true;
    }

    public Room changingRoom() {
        if (rooms != null) {
            for (Room room : rooms) {
                if (room.type == Type.CHANGING_ROOM) return room;
            }
        }
        return null;
    }

    @Override
    protected void decorate() {

        // Other room painters (including bridge variants) can also lay water.
        ChangingRoomPainter.confineWater(this, changingRoom());

        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.EMPTY && Random.Int(10) == 0) {
                map[i] = Terrain.EMPTY_DECO;
            } else if (map[i] == Terrain.WALL && Random.Int(8) == 0) {
                map[i] = Terrain.WALL_DECO;
            }
        }

        placeSign();
        prepareTransporterRooms();
    }

    @Override
    protected void createItems() {
        super.createItems();

        Y.Quest.spawn(this);
    }

    @Override
    public String tileName(int tile) {
        switch (tile) {
            case Terrain.ENTRANCE:
                return Messages.get(HabitationRingLevel.class, "entrance_name");
            case Terrain.EXIT:
                return Messages.get(HabitationRingLevel.class, "exit_name");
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
        addHabitationVisuals(this, visuals);
        return visuals;
    }

    public static void addHabitationVisuals(Level level, Group group) {
        for (CustomTileVisual tile : level.customTiles) {
            if (tile instanceof ChangingRoomTile
                    && ((ChangingRoomTile) tile).kind() == ChangingRoomTile.VENT) {
                group.add(new ShowerSteam(tile.tileX + tile.tileY * level.width()));
            }
        }
        for (int i = 0; i < level.length(); i++) {
            if (level.map[i] == Terrain.WALL_DECO
                    && transporterRoomVisual(level, i, level.map[i]) < 0) {
                group.add(new Smoke(i));
            }
        }
    }

    private static class ShowerSteam extends Emitter {
        private final int cell;

        private static final Factory factory = new Factory() {
            @Override
            public void emit(Emitter emitter, int index, float x, float y) {
                SteamParticle particle = (SteamParticle) emitter.recycle(SteamParticle.class);
                particle.reset(x, y);
            }
        };

        ShowerSteam(int cell) {
            this.cell = cell;
            PointF point = SpacebaseTilemap.tileCenterToWorld(cell);
            pos(point.x - 2, point.y - 1, 4, 2);
            pour(factory, 0.18f);
        }

        @Override
        public void update() {
            visible = SpacebaseRun.visible[cell]
                    && SpacebaseRun.level.map[cell] == Terrain.INACTIVE_VENT;
            if (visible) super.update();
        }
    }

    public static class SteamParticle extends PixelParticle {
        public void reset(float x, float y) {
            revive();
            this.x = x;
            this.y = y;
            color(0xD9F1F3);
            speed.set(Random.Float(-2f, 2f), -Random.Float(5f, 9f));
            left = lifespan = 1.6f;
        }

        @Override
        public void update() {
            super.update();
            float remaining = left / lifespan;
            am = Math.min(1f - remaining, remaining) * 0.65f;
            size(2f + (1f - remaining) * 5f);
        }
    }

    private static class Smoke extends Emitter {

        private int pos;

        private static final Emitter.Factory factory = new Factory() {

            @Override
            public void emit(Emitter emitter, int index, float x, float y) {
                SmokeParticle p = (SmokeParticle) emitter.recycle(SmokeParticle.class);
                p.reset(x, y);
            }
        };

        public Smoke(int pos) {
            super();

            this.pos = pos;

            PointF p = SpacebaseTilemap.tileCenterToWorld(pos);
            pos(p.x - 4, p.y - 2, 4, 0);

            pour(factory, 0.2f);
        }

        @Override
        public void update() {
            if (visible = SpacebaseRun.visible[pos]) {
                super.update();
            }
        }
    }

    public static final class SmokeParticle extends PixelParticle {

        public SmokeParticle() {
            super();

            color(0x000000);
            speed.set(Random.Float(8), -Random.Float(8));
        }

        public void reset(float x, float y) {
            revive();

            this.x = x;
            this.y = y;

            left = lifespan = 2f;
        }

        @Override
        public void update() {
            super.update();
            float p = left / lifespan;
            am = p > 0.8f ? 1 - p : p * 0.25f;
            size(8 - p * 4);
        }
    }
}
