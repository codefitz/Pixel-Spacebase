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
package com.wafitz.pixelspacebase.levels.painters;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.blobs.RepairBay;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.npcs.YTrader;
import com.wafitz.pixelspacebase.actors.mobs.npcs.MakerBot;
import com.wafitz.pixelspacebase.items.EnhancementChip;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.Torch;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.items.food.SynthesizedFood;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.plasmids.TitanPlasmid;
import com.wafitz.pixelspacebase.items.weapon.melee.PhaseCutter;
import com.wafitz.pixelspacebase.levels.LastWorkshopLevel;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedList;

public class Workshop extends Painter {

    private static final int TEMPLATE_WIDTH = 7;
    private static final int TEMPLATE_HEIGHT = 7;
    private static final String STORED_ITEMS = "quantumChestItems";

    private static final String INSTALLED = "quantumChestInstalled";
    private static boolean installed;
    private static ArrayList<Item> storedItems;

    public static int guardianDeck() {
        return installed ? -1 : 1 + (int) (SpacebaseRun.seed & 3);
    }

    public static boolean installStorage(Level level, int pos) {
        if (installed || !workshopCells(level)[pos]) return false;
        int cell = freeStorageCell(level);
        if (cell < 0) return false;
        installed = true;
        placeFixture(level, cell, Heap.Type.WORKSHOP_STORAGE);
        return true;
    }

    private static int freeStorageCell(Level level) {
        for (Heap heap : level.heaps.values()) {
            if (heap.type == Heap.Type.WORKSHOP_UPGRADE && level.heaps.get(heap.pos - 1) == null) {
                return heap.pos - 1;
            }
        }
        boolean[] cells = workshopCells(level);
        for (int cell = cells.length - 1; cell >= 0; cell--) {
            if (cells[cell] && level.heaps.get(cell) == null) return cell;
        }
        return -1;
    }

    public static void resetStorage() {
        installed = false;
        storedItems = new ArrayList<>();
    }

    public static void storeInBundle(Bundle bundle) {
        bundle.put(INSTALLED, installed);
        bundle.put(STORED_ITEMS, storedItems == null ? new ArrayList<Item>() : storedItems);
    }

    public static void restoreFromBundle(Bundle bundle) {
        // Runs predating the guardian already have storage on visited decks.
        installed = !bundle.contains(INSTALLED) || bundle.getBoolean(INSTALLED);
        storedItems = new ArrayList<>();
        if (bundle.contains(STORED_ITEMS)) {
            for (Bundlable item : bundle.getCollection(STORED_ITEMS)) {
                if (item instanceof Item) {
                    storedItems.add((Item) item);
                }
            }
        }
    }

    public static void paint(Level level, Room room) {

        fill(level, room, Terrain.WALL);

        Rect workshop = fixedWorkshop(room);
        fill(level, workshop, 1, Terrain.EMPTY_SP);
        for (Room.Door door : room.connected.values()) {
            carveAccessPath(level, room, workshop, door);
        }

        int makerPos = makerBotPosition(level, workshop);
        int[] storageCells = storageCells(level, workshop);
        int upgradePos = upgradeBenchPosition(level, workshop);
        ArrayList<Integer> itemCells = itemCells(level, workshop, makerPos, upgradePos, storageCells);
        for (Room.Door door : room.connected.values()) {
            Point entry = nearestInteriorPoint(workshop, door);
            itemCells.remove(Integer.valueOf(entry.x + entry.y * level.width()));
        }
        placeStations(level, workshop, itemCells);
        int pos = itemStartIndex(level, itemCells, room.entrance());
        boolean hasChip = Random.Int(12) == 0;
        level.drop(new SynthesizedFood(), itemCells.get(pos++ % itemCells.size()));
        level.drop(new TorchBattery().quantity(SpacebaseRun.hero.heroClass == HeroClass.DM3000 ? 2 : 1),
                itemCells.get(pos++ % itemCells.size()));
        if (hasChip) {
            level.drop(new EnhancementChip(), itemCells.get(pos++ % itemCells.size()));
        }
        if (SpacebaseRun.depth == 1 || SpacebaseRun.depth == 22) {
            level.drop(new Torch(), itemCells.get(pos % itemCells.size()));
        }
        if (SpacebaseRun.depth % 5 == 3) {
            RepairBay.place(level, itemCells.get(pos % itemCells.size()));
        }

        if (installed) placeStorageChests(level, storageCells);
        placeFixture(level, upgradePos, Heap.Type.WORKSHOP_UPGRADE);
        placeMakerBot(level, makerPos);

        for (Room.Door door : room.connected.values()) {
            door.set(Room.Door.Type.REGULAR);
        }

    }

    public static void carryStockFrom(Level level) {
        if (level == null || level.heaps == null || !SpacebaseRun.workshopOnLevel()) {
            return;
        }

        if (storedItems == null) {
            storedItems = new ArrayList<>();
        }
        // Items stay in transit until delivery succeeds, including on the escape pod deck.

        for (int key : level.heaps.keyArray()) {
            Heap heap = level.heaps.get(key);
            if (heap == null || heap.items == null) {
                continue;
            }

            if (heap.type == Heap.Type.WORKSHOP_STORAGE) {
                storedItems.addAll(heap.items);
                heap.items.clear();
                if (heap.sprite != null) {
                    heap.sprite.view(heap.image(), heap.glowing());
                }
            }
        }
    }

    public static void deliverStorageTo(Level level) {
        if (level == null || level.heaps == null || storedItems == null || (!installed && storedItems.isEmpty())) {
            return;
        }

        ArrayList<Integer> cells = new ArrayList<>();
        for (int key : level.heaps.keyArray()) {
            Heap heap = level.heaps.get(key);
            if (heap != null && heap.type == Heap.Type.WORKSHOP_STORAGE) {
                cells.add(key);
            }
        }

        if (cells.isEmpty()) {
            int cell = freeStorageCell(level);
            if (cell < 0) return;
            placeFixture(level, cell, Heap.Type.WORKSHOP_STORAGE);
            cells.add(cell);
        }

        int index = 0;
        for (Item item : storedItems) {
            level.drop(item, cells.get(index % cells.size())).type = Heap.Type.WORKSHOP_STORAGE;
            index++;
        }
        storedItems.clear();
    }

    /**
     * Older saves can contain both workshop storage chests. Merge them into
     * one chest when the level is loaded so no stored items are lost.
     */
    public static void reconcileStorageChest(Level level) {
        if (level == null || level.heaps == null) {
            return;
        }

        int preferredCell = -1;
        boolean[] cells = storageCells(level);
        for (int cell = 0; cell < cells.length; cell++) {
            if (cells[cell]) {
                preferredCell = cell;
                break;
            }
        }

        Heap primary = preferredCell == -1 ? null : level.heaps.get(preferredCell);
        if (primary != null && primary.type != Heap.Type.WORKSHOP_STORAGE) {
            primary = null;
        }

        for (int cell : level.heaps.keyArray()) {
            Heap heap = level.heaps.get(cell);
            if (heap == null || heap.type != Heap.Type.WORKSHOP_STORAGE) {
                continue;
            }

            if (primary == null) {
                primary = heap;
            } else if (heap != primary) {
                if (heap.items != null) {
                    for (Item item : heap.items.toArray(new Item[0])) {
                        primary.drop(item);
                    }
                    heap.items.clear();
                    heap.items = null;
                }
                level.heaps.remove(cell);
                if (heap.sprite != null) {
                    heap.sprite.kill();
                }
            }
        }

        if (primary != null) {
            primary.type = Heap.Type.WORKSHOP_STORAGE;
            if (primary.sprite != null) {
                primary.sprite.view(primary.image(), primary.glowing());
            }
        }
    }

    public static Item[] gifts() {
        return new Item[]{new SpaceSuit().upgrade(2).identify(), new TitanPlasmid().identify(),
                new PhaseCutter().upgrade(2).identify()};
    }

    public static void placeGifts(Level level, int traderCell) {
        boolean[] cells = workshopCells(level);
        int cell = traderCell + 1;
        for (Item gift : gifts()) {
            if (Level.blocksItem(gift)) continue;
            while (cell < cells.length && (!cells[cell] || level.heaps.get(cell) != null
                    || level.findMob(cell) != null)) cell++;
            if (cell == cells.length) return;
            // During save migration the active scene and visibility can still belong to another deck.
            Heap heap = new Heap();
            heap.pos = cell;
            heap.drop(gift);
            level.heaps.put(cell++, heap);
        }
    }

    private static boolean[] workshopCells(Level level) {
        boolean[] cells = new boolean[level.length()];
        int start = workshopAnchor(level);

        if (start == -1) {
            return cells;
        }

        LinkedList<Integer> queue = new LinkedList<>();
        cells[start] = true;
        queue.add(start);

        while (!queue.isEmpty()) {
            int cell = queue.removeFirst();
            for (int offset : PathFinder.NEIGHBOURS4) {
                int next = cell + offset;
                if (!level.insideMap(next) || cells[next] || !isWorkshopFloor(level.map[next])) {
                    continue;
                }
                cells[next] = true;
                queue.add(next);
            }
        }

        return cells;
    }

    private static boolean[] storageCells(Level level) {
        boolean[] workshopCells = workshopCells(level);
        boolean[] storageCells = new boolean[level.length()];
        int bottom = -1;

        for (int cell = 0; cell < workshopCells.length; cell++) {
            if (workshopCells[cell]) {
                bottom = Math.max(bottom, cell / level.width());
            }
        }

        if (bottom == -1) {
            return storageCells;
        }

        int left = Integer.MAX_VALUE;
        for (int cell = 0; cell < workshopCells.length; cell++) {
            if (workshopCells[cell] && cell / level.width() == bottom) {
                left = Math.min(left, cell % level.width());
            }
        }

        storageCells[left + bottom * level.width()] = true;
        return storageCells;
    }

    private static boolean isWorkshopFloor(int tile) {
        return tile == Terrain.EMPTY_SP || tile == Terrain.WATER;
    }

    static ArrayList<Item> storageForCurrentDepth() {
        if (storedItems == null) {
            storedItems = new ArrayList<>();
        }
        return storedItems;
    }

    public static boolean canHostFixedLayout(Room room) {
        return canFitTemplate(room);
    }

    private static Rect fixedWorkshop(Room room) {
        int width = TEMPLATE_WIDTH;
        int height = TEMPLATE_HEIGHT;
        if (!canFitTemplate(room)) {
            throw new IllegalArgumentException("Workshop room cannot fit fixed template.");
        } else if (room.width() < TEMPLATE_WIDTH || room.height() < TEMPLATE_HEIGHT) {
            width = TEMPLATE_HEIGHT;
            height = TEMPLATE_WIDTH;
        }
        int left = room.left + (room.width() - width) / 2;
        int top = room.top + (room.height() - height) / 2;
        return new Rect(left, top, left + width, top + height);
    }

    private static boolean canFitTemplate(Room room) {
        return room.width() >= TEMPLATE_WIDTH && room.height() >= TEMPLATE_HEIGHT
                || room.width() >= TEMPLATE_HEIGHT && room.height() >= TEMPLATE_WIDTH;
    }

    private static void carveAccessPath(Level level, Room room, Rect workshop, Point door) {
        Point target = nearestInteriorPoint(workshop, door);
        Point step = new Point();
        if (door.x == room.left) {
            step.set(+1, 0);
        } else if (door.x == room.right) {
            step.set(-1, 0);
        } else if (door.y == room.top) {
            step.set(0, +1);
        } else {
            step.set(0, -1);
        }

        Point p = new Point(door).offset(step);
        while (p.x != target.x || p.y != target.y) {
            set(level, p, Terrain.EMPTY_SP);
            if (p.x < target.x) {
                p.x++;
            } else if (p.x > target.x) {
                p.x--;
            } else if (p.y < target.y) {
                p.y++;
            } else if (p.y > target.y) {
                p.y--;
            }
        }
        set(level, target, Terrain.EMPTY_SP);
    }

    private static Point nearestInteriorPoint(Rect workshop, Point point) {
        return new Point(
                Math.max(workshop.left + 1, Math.min(workshop.right - 1, point.x)),
                Math.max(workshop.top + 1, Math.min(workshop.bottom - 1, point.y))
        );
    }

    private static int makerBotPosition(Level level, Rect workshop) {
        int row = level instanceof LastWorkshopLevel ? workshop.top + 1 : workshop.bottom - 1;
        return workshop.left + 3 + row * level.width();
    }

    private static int[] storageCells(Level level, Rect workshop) {
        return new int[]{
                workshop.left + 1 + (workshop.bottom - 1) * level.width()
        };
    }

    private static int upgradeBenchPosition(Level level, Rect workshop) {
        return workshop.left + 2 + (workshop.bottom - 1) * level.width();
    }

    private static ArrayList<Integer> itemCells(Level level, Rect workshop, int makerPos, int upgradePos, int[] storageCells) {
        ArrayList<Integer> cells = new ArrayList<>();
        for (int y = workshop.top + 1; y < workshop.bottom; y++) {
            for (int x = workshop.left + 1; x < workshop.right; x++) {
                int cell = x + y * level.width();
                if (cell != makerPos && cell != upgradePos && !contains(storageCells, cell)) {
                    cells.add(cell);
                }
            }
        }
        return cells;
    }

    private static void placeStorageChests(Level level, int[] storageCells) {
        for (int cell : storageCells) {
            placeFixture(level, cell, Heap.Type.WORKSHOP_STORAGE);
        }
        deliverStorageTo(level);
    }

    public static void placeFixture(Level level, int cell, Heap.Type type) {
        Heap heap = level.heaps.get(cell);
        if (heap == null) {
            heap = new Heap();
            heap.seen = SpacebaseRun.visible[cell];
            heap.pos = cell;
            heap.type = type;
            level.heaps.put(cell, heap);
            GameScene.add(heap);
        } else {
            heap.type = type;
        }
    }

    private static boolean contains(int[] cells, int cell) {
        for (int c : cells) {
            if (c == cell) {
                return true;
            }
        }
        return false;
    }

    public static void restoreStations(Level level, Room room) {
        if (!canHostFixedLayout(room)) return;
        Rect area = fixedWorkshop(room);
        ArrayList<Integer> cells = itemCells(level, area, makerBotPosition(level, area),
                upgradeBenchPosition(level, area), storageCells(level, area));
        cells.removeIf(cell -> !isWorkshopFloor(level.map[cell]) || level.heaps.get(cell) != null
                || level.findMob(cell) != null);
        placeStations(level, area, cells);
    }

    private static void placeStations(Level level, Rect area, ArrayList<Integer> cells) {
        int left = area.left + 1 + (area.top + 2) * level.width();
        int right = left + area.width() - 3;
        int lower = (area.height() - 4) * level.width();
        int[] preferred = {left, right, left + lower, right + lower};
        Heap.Type[] stations = {Heap.Type.PLASMID_VENDOR, Heap.Type.MODS_STATION,
                Heap.Type.KITCHENETTE, Heap.Type.RECYCLE_BIN};
        EnumSet<Heap.Type> existing = EnumSet.noneOf(Heap.Type.class);
        for (Heap heap : level.heaps.values()) existing.add(heap.type);

        for (int i = 0; i < stations.length && !cells.isEmpty(); i++) {
            if (existing.contains(stations[i])) continue;
            int cell = preferred[i];
            int outside = cell + (i % 2 == 0 ? -1 : 1);

            // Move along the wall if a door or supplies occupy the usual spot.
            if (level.map[outside] != Terrain.WALL || !cells.contains(cell)) cell += i < 2 ? level.width() : -level.width();
            if (!cells.contains(cell)) cell = cells.get(0);
            cells.remove(Integer.valueOf(cell));

            // During generation and restore the active scene can belong to another deck.
            Heap heap = new Heap();
            heap.type = stations[i];
            heap.pos = cell;
            level.heaps.put(cell, heap);
        }
    }

    private static int itemStartIndex(Level level, ArrayList<Integer> itemCells, Point entrance) {
        int entranceCell = entrance.x + entrance.y * level.width();
        int nearestIndex = 0;
        int nearestDistance = Integer.MAX_VALUE;
        for (int i = 0; i < itemCells.size(); i++) {
            int cell = itemCells.get(i);
            int distance = Math.abs(cell % level.width() - entranceCell % level.width())
                    + Math.abs(cell / level.width() - entranceCell / level.width());
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestIndex = i;
            }
        }
        return nearestIndex;
    }

    private static void placeMakerBot(Level level, int pos) {
        if (level instanceof LastWorkshopLevel) {
            if (Statistics.yGone()) return;
            Mob makerbot = new YTrader();
            makerbot.pos = pos;
            level.mobs.add(makerbot);

            for (int i = 0; i < PathFinder.NEIGHBOURS9.length; i++) {
                int p = makerbot.pos + PathFinder.NEIGHBOURS9[i];
                if (level.map[p] == Terrain.EMPTY_SP) {
                    level.map[p] = Terrain.WATER;
                }
            }
        } else {
            Heap makerBench = new Heap();
            makerBench.pos = pos;
            makerBench.type = Heap.Type.MAKER_BENCH;
            makerBench.seen = SpacebaseRun.visible[pos];
            level.heaps.put(pos, makerBench);
            GameScene.add(makerBench);
        }
    }

    private static int workshopAnchor(Level level) {
        for (Mob mob : level.mobs) {
            if (mob instanceof MakerBot || mob instanceof YTrader) {
                return mob.pos;
            }
        }

        for (Heap heap : level.heaps.values()) {
            if (heap.type == Heap.Type.MAKER_BENCH) {
                return heap.pos;
            }
        }

        return -1;
    }

}
