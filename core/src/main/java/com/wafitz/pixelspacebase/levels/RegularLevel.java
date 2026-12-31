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

import com.wafitz.pixelspacebase.Bones;
import com.wafitz.pixelspacebase.Challenges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.mobs.Bestiary;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.HolodeckLegionary;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Survivor;
import com.wafitz.pixelspacebase.items.plasmids.GravLiftPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.MedigelDroplet;
import com.wafitz.pixelspacebase.items.QuantumChest;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.modules.TechModule;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.levels.Room.Type;
import com.wafitz.pixelspacebase.levels.painters.Painter;
import com.wafitz.pixelspacebase.levels.painters.Workshop;
import com.wafitz.pixelspacebase.levels.vents.ChillingVent;
import com.wafitz.pixelspacebase.levels.vents.ExplosiveVent;
import com.wafitz.pixelspacebase.levels.vents.FireVent;
import com.wafitz.pixelspacebase.levels.vents.TeleportationVent;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.levels.vents.WornVent;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.ui.AsteroidTile;
import com.wafitz.pixelspacebase.ui.EvaLockerTile;
import com.wafitz.pixelspacebase.ui.TeleporterPads;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Graph;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

public abstract class RegularLevel extends Level {

    ArrayList<Room> rooms;

    Room roomEntrance;
    Room roomExit;

    private ArrayList<Room.Type> specials;

    public int secretDoors;

    private static final int CHASM_ANNEX_DECK = 12;
    private Room chasmAnnex;
    private int bridgeStart;
    private int bridgeStep;

    // Generation only. The terrain and room types persist in the usual level bundle.
    private static final int MIN_WING_SPAN = 36;
    int mainEdge; // Last column (wide decks) or row (tall decks) of the main section.
    int voidDoors;

    @Override
    protected boolean build() {

        // Roll once per deck, even if the main room graph needs several attempts.
        if (rooms == null && SpacebaseRun.depth >= 3) {
            int span = Math.max(width(), height());
            if (span >= MIN_WING_SPAN && Math.min(width(), height()) >= 18
                    && feeling != Feeling.CHASM && Random.Int(3) == 0) {
                mainEdge = span * 2 / 3 - 1;
            }
            if (Random.Int(3) == 0) voidDoors = Random.IntRange(1, 2);
        }
        if (!initRooms()) {
            return false;
        }

        int distance;
        int retry = 0;
        int minDistance = (int) Math.sqrt(rooms.size());
        do {
            do {
                roomEntrance = Random.element(rooms);
            } while (roomEntrance.width() < 4 || roomEntrance.height() < 4);

            do {
                roomExit = Random.element(rooms);
            } while (roomExit == roomEntrance || roomExit.width() < 4 || roomExit.height() < 4);

            Graph.buildDistanceMap(rooms, roomExit);
            distance = roomEntrance.distance();

            if (retry++ > 10) {
                return false;
            }

        } while (distance < minDistance);

        roomEntrance.type = Type.ENTRANCE;
        roomExit.type = Type.EXIT;

        ArrayList<Room> connected = new ArrayList<>();
        connected.add(roomEntrance);

        Graph.buildDistanceMap(rooms, roomExit);
        List<Room> path = Graph.buildPath(rooms, roomEntrance, roomExit);

        Room room = roomEntrance;
        for (Room next : path) {
            room.connect(next);
            room = next;
            connected.add(room);
        }

        Graph.setPrice(path, roomEntrance.distance);

        Graph.buildDistanceMap(rooms, roomExit);
        path = Graph.buildPath(rooms, roomEntrance, roomExit);

        room = roomEntrance;
        for (Room next : path) {
            room.connect(next);
            room = next;
            connected.add(room);
        }

        int nConnected = (int) (rooms.size() * Random.Float(0.5f, 0.7f));
        while (connected.size() < nConnected) {

            Room cr = Random.element(connected);
            Room or = Random.element(cr.neigbours);
            if (!connected.contains(or)) {

                cr.connect(or);
                connected.add(or);
            }
        }

        if (SpacebaseRun.workshopOnLevel()) {
            Room workshop = workshopRoom();
            if (workshop == null) {
                return false;
            } else {
                workshop.type = Room.Type.WORKSHOP;
            }
        }

        specials = new ArrayList<>(Room.SPECIALS);
        if (SpacebaseRun.isChallenged(Challenges.NO_ARMOR)) {
            //no sense in giving an armor reward room on a run with no armor.
            specials.remove(Room.Type.CRYPT);
        }
        if (SpacebaseRun.isChallenged(Challenges.NO_HERBALISM)) {
            //sorry warden, no lucky sungrass or blandfruit devices for you!
            specials.remove(Room.Type.GARDEN);
        }
        if (!assignRoomType())
            return false;
        if (shouldAssignExteriorPlatform(SpacebaseRun.depth)
                && !assignExteriorPlatform(rooms)) return false;

        if (SpacebaseRun.depth == 2 && !SpacebaseRun.isChallenged(Challenges.NO_ARMOR)
                && (!assignSideRoom(rooms, Type.EVA_LOCKER) || !placeEvaHatch())) return false;

        paint();
        if (shouldAddChasmAnnex(SpacebaseRun.depth, Statistics.firstHunterSuitDeck)) {
            addChasmAnnex();
        }
        paintWater();
        paintLightedVents();

        placeFloorBreaker();

        placeVents();

        return true;
    }

    // Run once after decoration and hull cleanup, never when restoring an existing map.
    void addVoidDoors() {
        if (mainEdge == 0 && voidDoors == 0) return;

        boolean[] walkable = new boolean[length()];
        for (int i = 0; i < length(); i++) {
            // Searchable doors and the Security Block's entrance key need no flight.
            walkable[i] = insideMap(i) && !isPlasmaCell(i) && !isVacuum(i)
                    && (passable[i] || map[i] == Terrain.SECRET_DOOR
                    || this instanceof SecurityBlockLevel && map[i] == Terrain.LOCKED_DOOR);
        }
        PathFinder.buildDistanceMap(entrance, walkable, length());
        ArrayList<Integer> doors = new ArrayList<>();
        ArrayList<Integer> docks = new ArrayList<>();
        int outward = width() >= height() ? 1 : width();
        boolean smallDeck = Math.max(width(), height()) < MIN_WING_SPAN;
        int asteroidDoor = -1, asteroidStep = 0, candidates = 0;
        boolean canSplit = mainEdge > 0 && PathFinder.distance[exit] != Integer.MAX_VALUE;
        for (int wall = 0; wall < length(); wall++) {
            if (!insideMap(wall) || isDoorlessRoomBoundaryCell(wall)
                    || (map[wall] != Terrain.WALL && map[wall] != Terrain.WALL_DECO)) continue;
            for (int step : PathFinder.NEIGHBOURS4) {
                if (!canOpenToSpace(wall, step)) continue;
                if (canSplit && step == outward) {
                    int opposite = oppositeDoor(wall, step);
                    int cell = wall + step;
                    while (cell < opposite && exteriorSpace[cell]) cell += step;
                    if (cell == opposite && opposite - wall <= 7 * step) docks.add(wall);
                } else {
                    doors.add(wall);
                    // Give each suitable opening an equal chance to face the asteroid.
                    if (smallDeck && fitsAsteroid(wall, step) && Random.Int(++candidates) == 0) {
                        asteroidDoor = wall;
                        asteroidStep = step;
                    }
                }
                break;
            }
        }

        boolean addedWing = !docks.isEmpty() && addDetachedWing(docks, outward);
        if (!addedWing && (voidDoors == 0 || doors.isEmpty())) return;
        // Use one of the existing void doors for an optional excursion on compact decks.
        if (asteroidDoor != -1) addAsteroid(asteroidDoor, asteroidStep);
        for (int count = 0; count < voidDoors && !doors.isEmpty(); count++) {
            int door = count == 0 && asteroidDoor != -1 ? asteroidDoor : Random.element(doors);
            doors.remove(Integer.valueOf(door));
            map[door] = Terrain.DOOR;
            for (int step : PathFinder.NEIGHBOURS4) {
                if (exteriorSpace[door + step]) setVacuum(door + step);
            }
            for (int step : PathFinder.NEIGHBOURS8) doors.remove(Integer.valueOf(door + step));
        }
        buildFlagMaps();
        if (addedWing || asteroidDoor != -1) cleanWalls();
    }

    private boolean fitsAsteroid(int door, int step) {
        // Two flight cells, a 3x3 outcrop and a clear ring, including diagonals.
        int center = door + 4 * step;
        if (!insideMap(door + 3 * step) || !insideMap(center)
                || !insideMap(door + 5 * step)) return false;
        int x = center % width(), y = center / width();
        if (x < 2 || x >= width() - 2 || y < 2 || y >= height() - 2) return false;
        for (int row = y - 2; row <= y + 2; row++) {
            for (int col = x - 2; col <= x + 2; col++) {
                int cell = row * width() + col;
                if (!exteriorSpace[cell] || map[cell] != Terrain.CHASM) return false;
            }
        }
        return true;
    }

    private void addAsteroid(int door, int step) {
        int center = door + 4 * step;
        int side = Math.abs(step) == 1 ? width() : 1;
        mapped[door] = true;
        setVacuum(door + 2 * step);
        for (int offset : PathFinder.NEIGHBOURS9) {
            boolean corner = Math.abs(offset) == width() - 1 || Math.abs(offset) == width() + 1;
            if (corner && Random.Int(3) != 0) continue;
            int cell = center + offset;
            map[cell] = Terrain.EMPTY;
            mapped[cell] = true;
            setVacuum(cell);
            customTiles.add(new AsteroidTile(cell, width(), Random.Int(4) == 0));
        }

        // Leave the near tip open for landing, even with two guards.
        int guards = Random.IntRange(1, 2);
        for (int i = 0; i < guards; i++) {
            Mob guard = Bestiary.mob(SpacebaseRun.depth);
            guard.pos = center + (i == 0 ? side : -side);
            mobs.add(guard);
        }
        placeRoomLoot(new GravLiftPlasmid(), center);
        if (Random.Int(2) == 0) {
            Item gear = bonusEquipment();
            if (gear != null) placeRoomLoot(gear, center + step);
        }
    }

    private boolean canOpenToSpace(int wall, int step) {
        int floor = wall - step;
        if (PathFinder.distance[floor] == Integer.MAX_VALUE
                || !insideMap(wall + step) || !insideMap(wall + 2 * step)
                || !exteriorSpace[wall + step] || !exteriorSpace[wall + 2 * step]) return false;
        if (this instanceof EngineeringLevel) {
            for (int offset : PathFinder.NEIGHBOURS8) {
                int cell = wall + offset;
                if (insideMap(cell) && map[cell] == Terrain.WATER) return false;
            }
        }
        Room room = room(floor);
        return room != null && (room.type == Type.STANDARD || room.type == Type.TUNNEL
                || room.type == Type.PASSAGE || room.type == Type.ENTRANCE || room.type == Type.EXIT);
    }

    private int oppositeDoor(int dock, int outward) {
        // Leave at least two empty cells between the two hulls.
        int start = mainEdge + 3;
        return outward == 1 ? dock / width() * width() + start : start * width() + dock % width();
    }

    private boolean addDetachedWing(ArrayList<Integer> docks, int outward) {
        int start = mainEdge + 3;
        Rect bounds = new Rect(outward == 1 ? start : 0, outward == 1 ? 0 : start,
                width() - 1, height() - 1);
        int first = rooms.size();
        split(bounds);
        List<Room> wing = rooms.subList(first, rooms.size());
        Room entry = null;
        int dock = 0, door = 0;
        while (entry == null && !docks.isEmpty()) {
            dock = docks.remove(Random.index(docks));
            door = oppositeDoor(dock, outward);
            for (Room room : wing) {
                if (room.inside(cellToPoint(door + outward))) {
                    entry = room;
                    break;
                }
            }
        }
        if (entry == null) {
            wing.clear();
            return false;
        }

        // Grow a separate tree. No edge in the normal room graph crosses the void.
        linkNeighbours(wing);
        ArrayList<Room> connected = new ArrayList<>();
        connected.add(entry);
        for (int i = 0; i < connected.size(); i++) {
            Room room = connected.get(i);
            for (Room next : room.neigbours) {
                if (!connected.contains(next)) {
                    room.connect(next);
                    connected.add(next);
                }
            }
        }

        if (connected.size() != wing.size() || wing.size() < 3) {
            wing.clear();
            return false;
        }
        Painter.fill(this, bounds, Terrain.WALL);
        ArrayList<Room> chambers = new ArrayList<>();
        for (Room room : connected) {
            placeDoors(room);
            if (room != entry && room.connected.size() > 1) {
                Type.TUNNEL.paint(this, room);
            } else {
                Painter.fill(this, room, 1, Terrain.EMPTY);
                if (room != entry) chambers.add(room);
            }
            for (Room.Door internal : room.connected.values()) Painter.set(this, internal, Terrain.DOOR);
            room.type = Type.DETACHED;
        }
        map[dock] = map[door] = Terrain.DOOR;
        mapped[dock] = mapped[door] = true;
        for (int cell = dock + outward; cell < door; cell += outward) setVacuum(cell);

        stockDetachedWing(entry, door + outward, chambers);
        return true;
    }

    private void stockDetachedWing(Room entry, int landing, ArrayList<Room> chambers) {
        // A visible, one-use way home if temporary flight expires during exploration.
        int vent;
        do {
            vent = pointToCell(entry.random());
        } while (vent == landing);
        map[vent] = Terrain.VENT;
        TeleportationVent escape = new TeleportationVent();
        escape.visible = true;
        vents.put(vent, escape.set(vent));

        // Chambers are in breadth-first order, so the last is a longest trip from the dock.
        Room cache = chambers.get(chambers.size() - 1);
        for (Room room : chambers) {
            int cell = pointToCell(room.random());
            Heap loot = placeRoomLoot(new Parts().random(), cell);
            if (room == cache) {
                loot.type = Heap.Type.CHEST;
                Item gear = bonusEquipment();
                if (gear != null) loot.drop(gear);
                loot.drop(new GravLiftPlasmid());
            }

            int guards = chambers.size() == 1 ? 2 : 1;
            for (int i = 0; i < guards; i++) {
                Mob mob = Bestiary.mob(SpacebaseRun.depth);
                do {
                    mob.pos = pointToCell(room.random());
                } while (!isUnoccupied(mob.pos));
                mobs.add(mob);
            }
        }
    }

    static boolean shouldAddChasmAnnex(int depth, int suitDeck) {
        return depth == CHASM_ANNEX_DECK && suitDeck > 0 && suitDeck < depth
                && !SpacebaseRun.isChallenged(Challenges.NO_ARMOR);
    }

    void addChasmAnnex() {
        for (Room room : rooms) {
            if (room.type != Type.NULL || !room.connected.isEmpty() || !unusedAnnexFootprint(room)) continue;
            for (Room neighbor : room.neigbours) {
                if (neighbor.type != Type.STANDARD) continue;
                Rect border = room.intersect(neighbor);
                boolean vertical = border.width() == 0;
                int span = vertical ? room.width() : room.height();
                if (span < 6 || Math.max(border.width(), border.height()) < 4) continue;

                int x = (border.left + border.right) / 2;
                int y = (border.top + border.bottom) / 2;
                int dx = vertical ? (x == room.left ? 1 : -1) : 0;
                int dy = vertical ? 0 : (y == room.top ? 1 : -1);
                int step = dx + dy * width();
                int threshold = x + y * width();
                if (map[threshold - step] != Terrain.EMPTY) continue;

                room.type = Type.CHASM_ANNEX;
                chasmAnnex = room;
                bridgeStart = threshold + 2 * step;
                bridgeStep = step;
                Painter.fill(this, room, Terrain.WALL);
                map[threshold] = Terrain.EMPTY_SP;
                Painter.fill(this, room, 1, Terrain.EMPTY_SP);
                for (int distance = 2; distance <= 3; distance++) {
                    if (vertical) {
                        Painter.fill(this, x + distance * dx, room.top + 1, 1,
                                room.height() - 1, Terrain.CHASM);
                    } else {
                        Painter.fill(this, room.left + 1, y + distance * dy,
                                room.width() - 1, 1, Terrain.CHASM);
                    }
                }
                return;
            }
        }
    }

    private boolean unusedAnnexFootprint(Room room) {
        for (int y = room.top; y <= room.bottom; y++) {
            for (int x = room.left; x <= room.right; x++) {
                int terrain = map[x + y * width()];
                if (terrain != Terrain.WALL && terrain != Terrain.CHASM) return false;
            }
        }
        return true;
    }

    boolean reservedForVoidCrossing(int cell) {
        if (mainEdge > 0 && (width() >= height() ? cell % width() : cell / width()) > mainEdge) return true;
        if (chasmAnnex == null) return false;
        int x = cell % width();
        int y = cell / width();
        return x >= chasmAnnex.left && x <= chasmAnnex.right
                && y >= chasmAnnex.top && y <= chasmAnnex.bottom;
    }

    boolean onFarBank(int cell) {
        if (chasmAnnex == null || !chasmAnnex.inside(cellToPoint(cell))) return false;
        int farEdge = bridgeStart + bridgeStep;
        if (Math.abs(bridgeStep) == 1) {
            return (cell % width() - farEdge % width()) * bridgeStep > 0;
        }
        return (cell / width() - farEdge / width()) * bridgeStep > 0;
    }

    @Override
    public void press(int cell, Char ch, boolean deliberate) {
        super.press(cell, ch, deliberate);
        if (ch == null || ch != SpacebaseRun.hero || ch.flying || !onFarBank(cell)) return;
        if (extendChasmBridge()) GLog.i(Messages.get(RegularLevel.class, "chasm_bridge"));
    }

    // A hero whose flight ends on the far bank still has a way back.
    boolean extendChasmBridge() {
        if (map[bridgeStart] != Terrain.CHASM) return false;
        Level.set(bridgeStart, Terrain.EMPTY_SP);
        Level.set(bridgeStart + bridgeStep, Terrain.EMPTY_SP);
        discoverable[bridgeStart] = discoverable[bridgeStart + bridgeStep] = true;
        GameScene.updateMap(bridgeStart);
        GameScene.updateMap(bridgeStart + bridgeStep);
        return true;
    }

    static boolean assignExteriorPlatform(List<Room> rooms) {
        return assignSideRoom(rooms, Type.EXTERIOR_PLATFORM);
    }

    boolean placeEvaHatch() {
        boolean[] exterior = findExteriorSpace(width(), height(), stationRoomFootprint(true));
        for (Room room : rooms) {
            if (room.type != Type.EVA_LOCKER) continue;
            int y = room.top + room.height() / 2;
            if (room.left == 0 || exterior[y * width() + room.left - 1]) {
                EvaLockerTile.add(this, room.left, y, EvaLockerTile.HATCH);
                return true;
            }
            if (room.right == width() - 1 || exterior[y * width() + room.right + 1]) {
                EvaLockerTile.add(this, room.right, y, EvaLockerTile.HATCH);
                return true;
            }
        }
        return false;
    }

    static boolean assignSideRoom(List<Room> rooms, Type type) {
        for (Room room : rooms) {
            if (room.type != Type.NULL || !room.connected.isEmpty()
                    || room.width() < 5 || room.height() < 5) continue;
            for (Room neighbor : room.neigbours) {
                if (neighbor.type != Type.STANDARD && neighbor.type != Type.ENTRANCE
                        && neighbor.type != Type.EXIT) continue;
                Rect border = room.intersect(neighbor);
                if (Math.max(border.width(), border.height()) < 3) continue;
                room.connect(neighbor);
                room.type = type;
                return true;
            }
        }
        return false;
    }

    public boolean isExteriorPlatformJump(int cell) {
        Room room = room(cell);
        return room != null && room.type == Type.EXTERIOR_PLATFORM && map[cell] == Terrain.CHASM;
    }

    protected Room workshopRoom() {
        ArrayList<Room> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (room.type == Type.NULL && !room.connected.isEmpty() && Workshop.canHostFixedLayout(room)) {
                candidates.add(room);
            }
        }
        return candidates.isEmpty() ? null : Random.element(candidates);
    }

    boolean inTransporterRoom(int cell) {
        if (!TeleporterPads.enabled(this)) return false;
        int x = cell % width(), y = cell / width();
        return containsCell(roomEntrance, x, y) || containsCell(roomExit, x, y);
    }

    private static boolean containsCell(Room room, int x, int y) {
        return room != null && x >= room.left && x <= room.right && y >= room.top && y <= room.bottom;
    }

    void placeSign() {
        // Prefer a position beside the disk. Small rooms can use the compact pad.
        if (TeleporterPads.enabled(this)) {
            int x = entrance % width() <= (roomEntrance.left + roomEntrance.right) / 2
                    ? roomEntrance.right - 1 : roomEntrance.left + 1;
            int y = entrance / width() <= (roomEntrance.top + roomEntrance.bottom) / 2
                    ? roomEntrance.bottom - 1 : roomEntrance.top + 1;
            int corner = x + y * width();
            if (corner != entrance && (map[corner] == Terrain.EMPTY || map[corner] == Terrain.EMPTY_DECO)
                    && vents.get(corner) == null && findMob(corner) == null) {
                map[corner] = Terrain.SIGN;
                return;
            }
        }
        while (true) {
            int pos = pointToCell(roomEntrance.random());
            if (pos != entrance && vents.get(pos) == null && findMob(pos) == null) {
                map[pos] = Terrain.SIGN;
                break;
            }
        }
    }

    void placeFloorBreaker() {
        if (roomEntrance == null) {
            return;
        }

        for (int tries = 0; tries < 80; tries++) {
            Room room = Random.element(rooms);
            if (room == null || room.type == Type.NULL || room.type == Type.PASSAGE || room.type == Type.TUNNEL) {
                continue;
            }

            int pos = pointToCell(room.random());
            if (pos != entrance
                    && pos != exit
                    && !inTransporterRoom(pos)
                    && map[pos] == Terrain.EMPTY
                    && vents.get(pos) == null
                    && mines.get(pos) == null
                    && heaps.get(pos) == null
                    && findMob(pos) == null) {
                map[pos] = Terrain.BREAKER;
                return;
            }
        }

        int pos = pointToCell(roomEntrance.random());
        if (map[pos] == Terrain.EMPTY && pos != entrance) {
            map[pos] = Terrain.BREAKER;
        }
    }

    boolean initRooms() {

        rooms = new ArrayList<>();
        Rect main = new Rect(0, 0, width() - 1, height() - 1);
        if (mainEdge > 0) {
            if (width() >= height()) main.right = mainEdge;
            else main.bottom = mainEdge;
        }
        split(main);

        if (rooms.size() < 8) {
            return false;
        }

        linkNeighbours(rooms);
        return true;
    }

    private static void linkNeighbours(List<Room> rooms) {
        for (int i = 0; i < rooms.size(); i++) {
            for (int j = i + 1; j < rooms.size(); j++) {
                rooms.get(i).addNeigbour(rooms.get(j));
            }
        }
    }

    protected boolean assignRoomType() {

        int specialRooms = 0;

        for (Room r : rooms) {
            if (r.type == Type.NULL &&
                    r.connected.size() == 1) {

                if (specials.size() > 0 &&
                        r.width() > 3 && r.height() > 3 &&
                        Random.Int(specialRooms * specialRooms + 2) == 0) {

                    if (SpacebaseRun.depth % 5 == 2 && specials.contains(Type.LABORATORY)) {

                        r.type = Type.LABORATORY;

                    } else if (SpacebaseRun.depth >= SpacebaseRun.transmutation && specials.contains(Type.MAGIC_WELL)) {

                        r.type = Type.MAGIC_WELL;

                    } else {

                        int n = specials.size();
                        r.type = specials.get(Math.min(Random.Int(n), Random.Int(n)));
                    }

                    Room.useType(r.type);
                    specials.remove(r.type);
                    specialRooms++;

                } else if (Random.Int(2) == 0) {

                    ArrayList<Room> neigbours = new ArrayList<>();
                    for (Room n : r.neigbours) {
                        if (!r.connected.containsKey(n) &&
                                !Room.SPECIALS.contains(n.type) &&
                                n.type != Type.PIT) {

                            neigbours.add(n);
                        }
                    }
                    if (neigbours.size() > 1) {
                        r.connect(Random.element(neigbours));
                    }
                }
            }
        }


        int count = 0;
        for (Room r : rooms) {
            if (r.type == Type.NULL) {
                int connections = r.connected.size();
                if (connections == 0) {

                } else if (Random.Int(connections * connections) == 0) {
                    r.type = Type.STANDARD;
                    count++;
                } else {
                    r.type = Type.TUNNEL;
                }
            }
        }

        while (count < 6) {
            Room r = randomRoom(Type.TUNNEL, 20);
            if (r != null) {
                r.type = Type.STANDARD;
                count++;
            } else {
                return false;
            }
        }

        return true;
    }

    void paintWater() {
        boolean[] lake = water();
        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.EMPTY && lake[i] && !inTransporterRoom(i)) {
                map[i] = Terrain.WATER;
            }
        }
    }

    void paintLightedVents() {
        boolean[] lightedvent = lightedvent();

        if (feeling == Feeling.LIGHTEDVENT) {

            for (Room room : rooms) {
                if (room.type != Type.NULL && room.type != Type.PASSAGE && room.type != Type.TUNNEL) {
                    lightedvent[(room.left + 1) + (room.top + 1) * width()] = true;
                    lightedvent[(room.right - 1) + (room.top + 1) * width()] = true;
                    lightedvent[(room.left + 1) + (room.bottom - 1) * width()] = true;
                    lightedvent[(room.right - 1) + (room.bottom - 1) * width()] = true;
                }
            }
        }

        for (int i = width() + 1; i < length() - width() - 1; i++) {
            if (map[i] == Terrain.EMPTY && lightedvent[i] && !inTransporterRoom(i)) {
                int count = 1;
                for (int n : PathFinder.NEIGHBOURS8) {
                    if (lightedvent[i + n]) {
                        count++;
                    }
                }
                map[i] = (Random.Float() < count / 12f) ? Terrain.OFFVENT : Terrain.LIGHTEDVENT;
            }
        }
    }

    protected abstract boolean[] water();

    protected abstract boolean[] lightedvent();

    private void placeVents() {

        int nVents = nVents();
        float[] ventChances = ventChances();
        Class<?>[] ventClasses = ventClasses();

        ArrayList<Integer> validCells = new ArrayList<>();

        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.EMPTY && !inTransporterRoom(i)) {

                if (SpacebaseRun.depth == 1) {
                    //extra check to prevent annoying inactive vents in hallways on floor 1
                    Room r = room(i);
                    if (r != null && r.type != Type.TUNNEL) {
                        validCells.add(i);
                    }
                } else
                    validCells.add(i);
            }
        }

        //no more than one trap every 5 valid tiles.
        nVents = Math.min(nVents, validCells.size() / 5);

        for (int i = 0; i < nVents; i++) {

            Integer ventPos = Random.element(validCells);
            validCells.remove(ventPos); //removes the integer object, not at the index

            try {
                Vent vent = ((Vent) ventClasses[Random.chances(ventChances)].newInstance()).hide();
                setVent(vent, ventPos);
                //some vents will not be hidden
                map[ventPos] = vent.visible ? Terrain.VENT : Terrain.HIDDEN_VENT;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private int nVents() {
        return Random.NormalIntRange(1, 4 + (SpacebaseRun.depth / 2));
    }

    protected Class<?>[] ventClasses() {
        return new Class<?>[]{WornVent.class};
    }

    protected float[] ventChances() {
        return new float[]{1};
    }

    int minRoomSize = 7;
    private int maxRoomSize = 9;

    private void split(Rect rect) {

        int w = rect.width();
        int h = rect.height();

        if (w > maxRoomSize && h < minRoomSize) {

            int vw = Random.Int(rect.left + 3, rect.right - 3);
            split(new Rect(rect.left, rect.top, vw, rect.bottom));
            split(new Rect(vw, rect.top, rect.right, rect.bottom));

        } else if (h > maxRoomSize && w < minRoomSize) {

            int vh = Random.Int(rect.top + 3, rect.bottom - 3);
            split(new Rect(rect.left, rect.top, rect.right, vh));
            split(new Rect(rect.left, vh, rect.right, rect.bottom));

        } else if ((Random.Float() <= (minRoomSize * minRoomSize / rect.square()) && w <= maxRoomSize && h <= maxRoomSize) || w < minRoomSize || h < minRoomSize) {

            rooms.add((Room) new Room().set(rect));

        } else {

            if (Random.Float() < (float) (w - 2) / (w + h - 4)) {
                int vw = Random.Int(rect.left + 3, rect.right - 3);
                split(new Rect(rect.left, rect.top, vw, rect.bottom));
                split(new Rect(vw, rect.top, rect.right, rect.bottom));
            } else {
                int vh = Random.Int(rect.top + 3, rect.bottom - 3);
                split(new Rect(rect.left, rect.top, rect.right, vh));
                split(new Rect(rect.left, vh, rect.right, rect.bottom));
            }

        }
    }

    protected void paint() {

        for (Room r : rooms) {
            if (r.type != Type.NULL) {
                placeDoors(r);
                r.type.paint(this, r);
            }
        }

        for (Room r : rooms) {
            paintDoors(r);
        }
    }

    private void placeDoors(Room r) {
        for (Room n : r.connected.keySet()) {
            Room.Door door = r.connected.get(n);
            if (door == null) {

                Rect i = r.intersect(n);
                if (i.width() == 0) {
                    door = new Room.Door(
                            i.left,
                            Random.Int(i.top + 1, i.bottom));
                } else {
                    door = new Room.Door(
                            Random.Int(i.left + 1, i.right),
                            i.top);
                }

                r.connected.put(n, door);
                n.connected.put(r, door);
            }
        }
    }

    private void paintDoors(Room r) {
        for (Room n : r.connected.keySet()) {

            if (joinRooms(r, n)) {
                continue;
            }

            Room.Door d = r.connected.get(n);
            int door = d.x + d.y * width();

            switch (d.type) {
                case EMPTY:
                    map[door] = Terrain.EMPTY;
                    break;
                case TUNNEL:
                    map[door] = tunnelTile();
                    break;
                case REGULAR:
                    if (SpacebaseRun.depth <= 1) {
                        map[door] = Terrain.DOOR;
                    } else {
                        boolean secret = (SpacebaseRun.depth < 6 ? Random.Int(12 - SpacebaseRun.depth) : Random.Int(6)) == 0;
                        map[door] = secret ? Terrain.SECRET_DOOR : Terrain.DOOR;
                        if (secret) {
                            secretDoors++;
                        }
                    }
                    break;
                case UNLOCKED:
                    map[door] = Terrain.DOOR;
                    break;
                case HIDDEN:
                    map[door] = Terrain.SECRET_DOOR;
                    secretDoors++;
                    break;
                case BARRICADE:
                    map[door] = Random.Int(3) == 0 ? Terrain.BOOKSHELF : Terrain.BARRICADE;
                    break;
                case LOCKED:
                    map[door] = Terrain.LOCKED_DOOR;
                    break;
            }
        }
    }

    private boolean joinRooms(Room r, Room n) {

        if (r.type != Room.Type.STANDARD || n.type != Room.Type.STANDARD) {
            return false;
        }

        Rect w = r.intersect(n);
        if (w.left == w.right) {

            if (w.bottom - w.top < 3) {
                return false;
            }

            if (w.height() == Math.max(r.height(), n.height())) {
                return false;
            }

            if (r.width() + n.width() > maxRoomSize) {
                return false;
            }

            w.top += 1;
            w.bottom -= 0;

            w.right++;

            Painter.fill(this, w.left, w.top, 1, w.height(), Terrain.EMPTY);

        } else {

            if (w.right - w.left < 3) {
                return false;
            }

            if (w.width() == Math.max(r.width(), n.width())) {
                return false;
            }

            if (r.height() + n.height() > maxRoomSize) {
                return false;
            }

            w.left += 1;
            w.right -= 0;

            w.bottom++;

            Painter.fill(this, w.left, w.top, w.width(), 1, Terrain.EMPTY);
        }

        return true;
    }

    @Override
    public int nMobs() {
        if (SpacebaseRun.bossLevel()) {
            return 1;
        }

        switch (SpacebaseRun.depth) {
            case 1:
                //mobs are not randomly spawned on floor 1.
                return 0;
            default:
                return 2 + SpacebaseRun.depth % 5 + Random.Int(5);
        }
    }

    @Override
    protected void createMobs() {
        //on floor 1, 10 rats are created so the player can get level 2.
        int mobsToSpawn = SpacebaseRun.depth == 1 ? 10 : nMobs();

        ArrayList<Room> stdRooms = new ArrayList<>();
        for (Room room : rooms) {
            if (room.type == Type.STANDARD) stdRooms.add(room);
        }
        Iterator<Room> stdRoomIter = stdRooms.iterator();

        while (mobsToSpawn > 0) {
            if (!stdRoomIter.hasNext())
                stdRoomIter = stdRooms.iterator();
            Room roomToSpawn = stdRoomIter.next();

            Mob mob = Bestiary.mob(SpacebaseRun.depth);
            mob.pos = pointToCell(roomToSpawn.random());

            if (Level.passable[mob.pos] && isUnoccupied(mob.pos)) {
                mobsToSpawn--;
                mobs.add(mob);

                //TODO: perhaps externalize this logic into a method. Do I want to make mobs more likely to clump deeper down?
                if (mobsToSpawn > 0 && Random.Int(4) == 0) {
                    mob = Bestiary.mob(SpacebaseRun.depth);
                    mob.pos = pointToCell(roomToSpawn.random());

                    if (Level.passable[mob.pos] && isUnoccupied(mob.pos)) {
                        mobsToSpawn--;
                        mobs.add(mob);
                    }
                }
            }
        }

        createSurvivor();

        if (SpacebaseRun.depth >= 16 && SpacebaseRun.depth <= 19
                && !Y.Quest.isHolodeckPoweredDown()) {
            int projections = 1 + Random.Int(2);
            int attempts = 0;
            while (projections > 0 && attempts++ < 40) {
                Room room = randomRoom(Room.Type.STANDARD, 10);
                if (room == null) continue;

                int cell = pointToCell(room.random());
                if (Level.passable[cell] && isUnoccupied(cell)) {
                    HolodeckLegionary legionary = new HolodeckLegionary();
                    legionary.pos = cell;
                    legionary.state = legionary.WANDERING;
                    mobs.add(legionary);
                    projections--;
                }
            }
        }
    }

    private void createSurvivor() {
        if (!hasSurvivorForDepth()) {
            return;
        }

        for (Mob mob : mobs) if (mob instanceof Survivor) return;
        ArrayList<Integer> candidates = new ArrayList<>();
        for (Room room : rooms) {
            if (room.type != Type.STANDARD && room.type != Type.ENTRANCE && room.type != Type.EXIT) continue;
            for (int y = room.top + 1; y < room.bottom; y++) {
                for (int x = room.left + 1; x < room.right; x++) {
                    int cell = x + y * width();
                    if (canPlaceSurvivor(cell)) candidates.add(cell);
                }
            }
        }
        if (!candidates.isEmpty()) {
            Survivor survivor = new Survivor();
            survivor.pos = Random.element(candidates);
            mobs.add(survivor);
        }
    }

    static int survivorDepth(long seed, int chapter) {
        // Derive the floor from the run seed so revisiting/generation order cannot change it.
        long mixed = seed ^ (0x9E3779B97F4A7C15L * (chapter + 1));
        mixed ^= mixed >>> 33;
        mixed *= 0xFF51AFD7ED558CCDL;
        mixed ^= mixed >>> 33;
        int start = chapter == 4 ? 22 : chapter * 5 + 1;
        int floors = chapter == 4 ? 3 : 4;
        return start + (int) ((mixed & Long.MAX_VALUE) % floors);
    }

    private boolean hasSurvivorForDepth() {
        for (int chapter = 0; chapter < 5; chapter++) {
            if (SpacebaseRun.depth == survivorDepth(SpacebaseRun.seed, chapter)) return true;
        }
        return false;
    }

    void placeMissingCrew(Mob npc, int arrival) {
        boolean[] walkable = Level.passable.clone();
        for (int i = 0; i < length(); i++) {
            if (isVacuum(i) || isPlasmaCell(i)) walkable[i] = false;
        }
        PathFinder.buildDistanceMap(entrance, walkable, length());
        for (int cell = 0; cell < length(); cell++) {
            if (cell != arrival && PathFinder.distance[cell] < Integer.MAX_VALUE
                    && canPlaceSurvivor(cell)) {
                npc.pos = cell;
                mobs.add(npc);
                return;
            }
        }
    }

    private boolean canPlaceSurvivor(int cell) {
        return cell != entrance
                && cell != exit
                && Level.passable[cell]
                && (map[cell] == Terrain.EMPTY || map[cell] == Terrain.EMPTY_SP || map[cell] == Terrain.EMPTY_DECO)
                && vents.get(cell) == null
                && mines.get(cell) == null
                && heaps.get(cell) == null
                && !isVacuum(cell)
                && !isPlasmaCell(cell)
                && findMob(cell) == null
                && Actor.findChar(cell) == null;
    }

    @Override
    public int randomRespawnCell() {
        int count = 0;
        int cell;

        while (true) {

            if (++count > 30) {
                return -1;
            }

            Room room = randomRoom(Room.Type.STANDARD, 10);
            if (room == null) {
                continue;
            }

            cell = pointToCell(room.random());
            if (!SpacebaseRun.visible[cell] && Actor.findChar(cell) == null && Level.passable[cell] && isUnoccupied(cell)
                    && !isPlasmaCell(cell)) {
                return cell;
            }

        }
    }

    @Override
    public int randomDestination() {

        int cell;

        while (true) {

            Room room = Random.element(rooms);
            if (room == null || room.type == Type.CHASM_ANNEX) {
                continue;
            }

            cell = pointToCell(room.random());
            if (Level.passable[cell] && !isPlasmaCell(cell)) {
                return cell;
            }

        }
    }

    @Override
    protected void createItems() {
        if (chasmAnnex != null) {
            drop(new Parts(25), bridgeStart + 3 * bridgeStep);
        }

        int nItems = 3;
        int bonus = TechModule.getBonus(SpacebaseRun.hero, TechModule.Wealth.class);

        //just incase someone gets a ridiculous ring, cap this at 80%
        bonus = Math.min(bonus, 10);
        while (Random.Float() < (0.3f + bonus * 0.05f)) {
            nItems++;
        }

        for (int i = 0; i < nItems; i++) {
            Heap.Type type;
            switch (Random.Int(20)) {
                case 0:
                    type = Heap.Type.EMPTY_SPACESUIT;
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                    type = Heap.Type.CHEST;
                    break;
                case 5:
                    type = SpacebaseRun.depth > 1 ? Heap.Type.CONFUSEDSHAPESHIFTER : Heap.Type.CHEST;
                    break;
                default:
                    type = Heap.Type.HEAP;
            }
            drop(Generator.random(), randomDropCell()).type = type;
        }

        for (Item item : itemsToSpawn) {
            int cell;
            do {
                cell = randomDropCell();
                if (item instanceof Upgrade) {
                    while (vents.get(cell) instanceof FireVent) {
                        cell = randomDropCell();
                    }

                } else if (item instanceof Plasmid) {
                    while (vents.get(cell) instanceof ChillingVent) {
                        cell = randomDropCell();
                    }
                }
            } while (vents.get(cell) instanceof ExplosiveVent);
            drop(item, cell).type = Heap.Type.HEAP;
        }

        Item item = Bones.get();
        if (item != null) {
            drop(item, randomDropCell()).type = Heap.Type.REMAINS;
        }

        // Place loose medigel separately so it never consumes a regular loot roll.
        for (int i = 0; i < 2; i++) {
            drop(new MedigelDroplet(), randomDropCell());
        }

        if (this instanceof MaintenanceLevel && Workshop.guardianDeck() == SpacebaseRun.depth) {
            int cell = randomDropCell();
            for (int i = 0; i < length(); i++, cell = (cell + 1) % length()) {
                Room room = room(cell);
                if (room != null && room.type == Type.STANDARD && passable[cell]
                        && heaps.get(cell) == null && vents.get(cell) == null && findMob(cell) == null
                        && !isPlasmaCell(cell) && !isDoorlessRoomCell(cell)) {
                    drop(new QuantumChest(), cell).type = Heap.Type.CONFUSEDSHAPESHIFTER;
                    break;
                }
            }
        }
    }

    private Room randomRoom(Room.Type type, int tries) {
        for (int i = 0; i < tries; i++) {
            Room room = Random.element(rooms);
            if (room.type == type) {
                return room;
            }
        }
        return null;
    }

    public Room room(int pos) {
        for (Room room : rooms) {
            if (room.type != Type.NULL && room.inside(cellToPoint(pos))) {
                return room;
            }
        }

        return null;
    }

    private int randomDropCell() {
        for (int attempt = 0; attempt < 500; attempt++) {
            Room room = randomRoom(Room.Type.STANDARD, rooms.size());
            if (room != null) {
                int pos = pointToCell(room.random());
                if (passable[pos] && !isPlasmaCell(pos) && isUnoccupied(pos)) {
                    return pos;
                }
            }
        }

        // Keep generated loot safe even on compact Command maps with heavily flooded rooms.
        for (Room room : rooms) {
            if (room.type != Room.Type.STANDARD) continue;
            for (int y = room.top + 1; y < room.bottom; y++) {
                for (int x = room.left + 1; x < room.right; x++) {
                    int pos = x + y * width();
                    if (passable[pos] && !isPlasmaCell(pos) && isUnoccupied(pos)) return pos;
                }
            }
        }

        for (int cell = 0; cell < length(); cell++) {
            if (passable[cell] && !isDoorlessRoomCell(cell) && !isPlasmaCell(cell)
                    && isUnoccupied(cell)) return cell;
        }
        throw new IllegalStateException("No safe item spawn cell on level " + SpacebaseRun.depth);
    }

    @Override
    protected void lightCurrentRoom(int cell, boolean[] fieldOfView) {
        if (rooms == null) {
            return;
        }

        int x = cell % width();
        int y = cell / width();
        for (Room room : rooms) {
            if (x > room.left && y > room.top && x < room.right && y < room.bottom) {
                for (int row = room.top + 1; row < room.bottom; row++) {
                    int pos = room.left + 1 + row * width();
                    for (int col = room.left + 1; col < room.right; col++, pos++) {
                        if (discoverable[pos]) {
                            fieldOfView[pos] = true;
                        }
                    }
                }
                return;
            }
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("rooms", rooms);
        if (chasmAnnex != null) {
            bundle.put("chasmBridgeStart", bridgeStart);
            bundle.put("chasmBridgeStep", bridgeStep);
        }
    }

    @SuppressWarnings("unchecked")
    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);

        rooms = new ArrayList<>((Collection<Room>) ((Collection<?>) bundle.getCollection("rooms")));
        chasmAnnex = null;
        for (Room r : rooms) {
            if (r.type == Type.ENTRANCE) {
                roomEntrance = r;
            } else if (r.type == Type.EXIT || r.type == Type.BOSS_EXIT) {
                roomExit = r;
            } else if (r.type == Type.WORKSHOP) {
                Workshop.restoreStations(this, r);
            } else if (r.type == Type.CHASM_ANNEX) {
                chasmAnnex = r;
                bridgeStart = bundle.getInt("chasmBridgeStart");
                bridgeStep = bundle.getInt("chasmBridgeStep");
            }
        }
        // Room geometry is loaded after Level's initial wall cleanup.
        cleanWalls();
    }

    boolean[] stationRoomFootprint(boolean includePlatform) {
        boolean[] footprint = new boolean[length()];
        for (Room room : rooms) {
            if (room.type == Type.NULL || (!includePlatform && room.type == Type.EXTERIOR_PLATFORM)) continue;
            for (int y = Math.max(0, room.top); y <= Math.min(height() - 1, room.bottom); y++) {
                for (int x = Math.max(0, room.left); x <= Math.min(width() - 1, room.right); x++) {
                    footprint[x + y * width()] = true;
                }
            }
        }
        return footprint;
    }

    private void markExteriorVacuum(Room platform) {
        int width = width();
        boolean[] queued = new boolean[length()];
        int[] queue = new int[length()];
        int head = 0, tail = 0;
        for (int y = platform.top + 1; y < platform.bottom; y++) {
            for (int x = platform.left + 1; x < platform.right; x++) {
                int cell = x + y * width;
                if (map[cell] == Terrain.EMPTY_SP) {
                    queued[cell] = true;
                    queue[tail++] = cell;
                }
            }
        }

        // Open floor shares the platform's vacuum. Doorways remain pressure boundaries.
        int[] offsets = {-width, -1, 1, width};
        while (head < tail) {
            int cell = queue[head++];
            setVacuum(cell);
            for (int offset : offsets) {
                int next = cell + offset;
                if (!insideMap(next) || queued[next]) continue;
                int terrain = map[next];
                if (terrain == Terrain.OPEN_DOOR || (Terrain.flags[terrain] & (Terrain.SOLID | Terrain.PIT)) != 0) {
                    continue;
                }
                queued[next] = true;
                queue[tail++] = next;
            }
        }
    }

    @Override
    void cleanWalls() {
        if (rooms == null) {
            super.cleanWalls();
            return;
        }

        // Only neighbouring rooms can claim walls along an exterior platform.
        boolean[] footprint = stationRoomFootprint(false);
        boolean changed = false;
        for (int cell = 0; cell < length(); cell++) {
            // Preserve the intentional sealed fall chamber and its wall ring.
            footprint[cell] |= isDoorlessRoomCell(cell) || isDoorlessRoomBoundaryCell(cell);
            if (!footprint[cell] && (map[cell] == Terrain.WALL || map[cell] == Terrain.WALL_DECO)) {
                map[cell] = Terrain.CHASM;
                changed = true;
            }
            // Preserve deliberate terrain outside room rectangles (e.g. a bridge).
            if (map[cell] != Terrain.CHASM && map[cell] != Terrain.WALL
                    && map[cell] != Terrain.WALL_DECO) footprint[cell] = true;
            if (map[cell] == Terrain.CHASM) footprint[cell] = false;
        }
        if (changed) buildFlagMaps();
        discoverable = footprint;
        for (Room room : rooms) {
            if (room.type == Type.EXTERIOR_PLATFORM) markExteriorVacuum(room);
        }
        revealHull();
    }

}
