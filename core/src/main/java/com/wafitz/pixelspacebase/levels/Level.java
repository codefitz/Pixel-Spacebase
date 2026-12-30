/*
 * Pixel Dungeon, Copyright (C) 2012-2015  Oleg Dolya
 * Shattered Pixel Dungeon, Copyright (C) 2014-2016 Evan Debenham
 * Pixel Spacebase, Copyright (C) 2017 Wes Fitzpatrick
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
import com.wafitz.pixelspacebase.Challenges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.Blob;
import com.wafitz.pixelspacebase.actors.blobs.Craft;
import com.wafitz.pixelspacebase.actors.blobs.HealingTank;
import com.wafitz.pixelspacebase.actors.blobs.Plasma;
import com.wafitz.pixelspacebase.actors.blobs.WellWater;
import com.wafitz.pixelspacebase.actors.buffs.Awareness;
import com.wafitz.pixelspacebase.actors.buffs.Blindness;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Camoflaged;
import com.wafitz.pixelspacebase.actors.buffs.IntruderAlert;
import com.wafitz.pixelspacebase.actors.buffs.LockedFloor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.mobs.Bestiary;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.RotHeart;
import com.wafitz.pixelspacebase.actors.mobs.RotLasher;
import com.wafitz.pixelspacebase.effects.particles.FlowParticle;
import com.wafitz.pixelspacebase.effects.particles.WindParticle;
import com.wafitz.pixelspacebase.items.MedigelDroplet;
import com.wafitz.pixelspacebase.items.MedigelContainer;
import com.wafitz.pixelspacebase.items.Bomb;
import com.wafitz.pixelspacebase.items.EnhancementChip;
import com.wafitz.pixelspacebase.items.plasmids.HealingPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.TitanPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.MyoFiberPlasmid;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.items.equippablemodules.HoloPad;
import com.wafitz.pixelspacebase.items.equippablemodules.TechToolkit;
import com.wafitz.pixelspacebase.items.equippablemodules.TimeFolder;
import com.wafitz.pixelspacebase.items.containers.OrdnanceKit;
import com.wafitz.pixelspacebase.items.containers.UtilityKit;
import com.wafitz.pixelspacebase.items.food.AlienPod;
import com.wafitz.pixelspacebase.items.food.Food;
import com.wafitz.pixelspacebase.items.food.SynthesizedFood;
import com.wafitz.pixelspacebase.items.QuantumChest;
import com.wafitz.pixelspacebase.items.keys.Key;
import com.wafitz.pixelspacebase.items.modules.TechModule;
import com.wafitz.pixelspacebase.items.upgrades.EnhancementUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.upgrades.UpgradePatch;
import com.wafitz.pixelspacebase.levels.features.Chasm;
import com.wafitz.pixelspacebase.levels.features.Door;
import com.wafitz.pixelspacebase.levels.features.OffVent;
import com.wafitz.pixelspacebase.levels.painters.Painter;
import com.wafitz.pixelspacebase.levels.vents.ExplosiveVent;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.mechanics.ShadowCaster;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.mines.AlienEgg;
import com.wafitz.pixelspacebase.mines.Mine;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.wafitz.pixelspacebase.utils.BArray;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;

public abstract class Level implements Bundlable {

    public enum Feeling {
        NONE,
        CHASM,
        WATER,
        LIGHTEDVENT,
        DARK
    }

    protected int width;
    protected int height;
    protected int length;

    private static final float TIME_TO_RESPAWN = 50;
    private static final int MAX_RANDOM_RESPAWN_ATTEMPTS = 30;

    public int version;
    public int[] map;
    public boolean[] visited;
    public boolean[] mapped;
    public boolean[] vacuum;
    public boolean[] pressurized;

    public int viewDistance = SpacebaseRun.isChallenged(Challenges.DARKNESS) ? 3 : 8;
    protected int litViewDistance = viewDistance;

    //FIXME should not be static!
    public static boolean[] fieldOfView;

    public static boolean[] passable;
    public static boolean[] losBlocking;
    public static boolean[] flamable;
    public static boolean[] secret;
    public static boolean[] solid;
    public static boolean[] avoid;
    public static boolean[] water;
    public static boolean[] pit;

    public static boolean[] discoverable;
    private static boolean[] hullFootprint;
    static boolean[] exteriorSpace;

    public Feeling feeling = Feeling.NONE;
    public boolean floorBreakerOn = true;

    public int entrance;
    public int exit;

    //when a boss level has become locked.
    public boolean locked = false;
    public boolean rescueBossDefeated;

    public HashSet<Mob> mobs;
    public SparseArray<Heap> heaps;
    public HashMap<Class<? extends Blob>, Blob> blobs;
    public SparseArray<Mine> mines;
    public SparseArray<Vent> vents;
    public HashSet<CustomTileVisual> customTiles;
    private final HashSet<Integer> rinseWaterCells = new HashSet<>();

    ArrayList<Item> itemsToSpawn = new ArrayList<>();

    protected Group visuals;

    public int color1 = 0x004400;
    public int color2 = 0x88CC44;


    private static final String VERSION = "version";
    private static final String MAP = "map";
    private static final String VISITED = "visited";
    private static final String MAPPED = "mapped";
    private static final String VACUUM = "vacuum";
    private static final String PRESSURIZED = "pressurized";
    private static final String ENTRANCE = "entrance";
    private static final String EXIT = "exit";
    private static final String LOCKED = "locked";
    private static final String HEAPS = "heaps";
    private static final String MINES = "mines";
    private static final String VENTS = "vents";
    private static final String CUSTOM_TILES = "customTiles";
    private static final String MOBS = "mobs";
    private static final String BLOBS = "blobs";
    private static final String FEELING = "feeling";
    private static final String FLOOR_BREAKER_ON = "floorBreakerOn";
    private static final String LIT_VIEW_DISTANCE = "litViewDistance";
    private static final String DOORLESS_ROOM_CENTER = "doorlessRoomCenter";
    private static final String DOORLESS_ROOM_RADIUS = "doorlessRoomRadius";
    private static final String DOORLESS_ROOM_HALF_HEIGHT = "doorlessRoomHalfHeight";

    public int breachedLockerDoor = -1;
    private int doorlessRoomCenter = -1;
    private int doorlessRoomRadius = 1;
    private int doorlessRoomHalfHeight = -1;

    private enum FallRoomFeature { PLAIN, FLOOR_HOLE, AIRLOCK, HEALING_POD, EXPLOSIVE_VENTS }

    public void create() {

        rinseWaterCells.clear();

        Random.seed(SpacebaseRun.seedCurDepth());

        setupSize();
        PathFinder.setMapSize(width(), height());
        passable = new boolean[length()];
        losBlocking = new boolean[length()];
        flamable = new boolean[length()];
        secret = new boolean[length()];
        solid = new boolean[length()];
        avoid = new boolean[length()];
        water = new boolean[length()];
        pit = new boolean[length()];

        map = new int[length()];
        visited = new boolean[length()];
        Arrays.fill(visited, false);
        mapped = new boolean[length()];
        Arrays.fill(mapped, false);
        vacuum = new boolean[length()];
        Arrays.fill(vacuum, false);
        pressurized = new boolean[length()];
        Arrays.fill(pressurized, false);
        litViewDistance = viewDistance;

        if (SpacebaseRun.depth != 0 && !(SpacebaseRun.bossLevel() || SpacebaseRun.depth == 21) /*final shop floor*/) {
            addItemToSpawn(Generator.random(Generator.Category.FOOD));
            if (SpacebaseRun.hero.heroClass == HeroClass.DM3000) {
                addItemToSpawn(new TorchBattery());
            }

            int bonus = TechModule.getBonus(SpacebaseRun.hero, TechModule.Wealth.class);

            if (SpacebaseRun.posNeeded()) {
                if (Random.Float() > Math.pow(0.925, bonus))
                    addItemToSpawn(new TitanPlasmid());
                else
                    addItemToSpawn(new MyoFiberPlasmid());
                SpacebaseRun.limitedDrops.strengthTech.count++;
            }
            if (SpacebaseRun.souNeeded()) {
                if (Random.Float() > Math.pow(0.925, bonus))
                    addItemToSpawn(new EnhancementUpgrade());
                else
                    addItemToSpawn(new UpgradePatch());
                SpacebaseRun.limitedDrops.upgradeDrops.count++;
            }
            if (SpacebaseRun.asNeeded()) {
                if (Random.Float() > Math.pow(0.925, bonus))
                    addItemToSpawn(new EnhancementChip());
                addItemToSpawn(new EnhancementChip());
                SpacebaseRun.limitedDrops.arcaneStyli.count++;
            }

            HoloPad holopad = SpacebaseRun.hero.belongings.getItem(HoloPad.class);
            if (holopad != null && !holopad.malfunctioning) {
                //this way if a holopad is dropped later in the game, player still has a chance to max it out.
                int holoBatteriesNeeded = (int) Math.ceil((float) ((SpacebaseRun.depth / 2) - holopad.droppedHoloBatteries) / 3);

                for (int i = 1; i <= holoBatteriesNeeded; i++) {
                    //the player may miss a single petal and still max their holopad.
                    if (holopad.droppedHoloBatteries < 11) {
                        addItemToSpawn(new HoloPad.HoloBattery());
                        holopad.droppedHoloBatteries++;
                    }
                }
            }

            if (SpacebaseRun.depth > 1) {
                if (Random.Int(4) == 0) {
                    addItemToSpawn(new TorchBattery());
                }

                switch (Random.Int(10)) {
                    case 0:
                        if (!SpacebaseRun.bossLevel(SpacebaseRun.depth + 1)) {
                            feeling = Feeling.CHASM;
                        }
                        break;
                    case 1:
                        feeling = Feeling.WATER;
                        break;
                    case 2:
                        feeling = Feeling.LIGHTEDVENT;
                        break;
                    case 3:
                        feeling = Feeling.DARK;
                        addItemToSpawn(new TorchBattery());
                        viewDistance = darkViewDistance(litViewDistance);
                        break;
                }
            }
        }


        do {
            Arrays.fill(map, feeling == Feeling.CHASM ? Terrain.CHASM : Terrain.WALL);

            mobs = new HashSet<>();
            heaps = new SparseArray<>();
            blobs = new HashMap<>();
            mines = new SparseArray<>();
            vents = new SparseArray<>();
            customTiles = new HashSet<>();

            floorBreakerOn = feeling != Feeling.DARK;

        } while (!build());
        decorate();

        createDoorlessRoom();

        buildFlagMaps();
        Plasma.seed(this);
        cleanWalls();
        if (this instanceof RegularLevel) ((RegularLevel) this).addVoidDoors();

        createMobs();
        createItems();
        createDoorlessRoomReward();

        com.wafitz.pixelspacebase.actors.mobs.npcs.DecontaminationStation.install(this);

        Random.seed();
    }

    // Randomised Level Sizing
    protected void setupSize() {
        if (width == 0 || height == 0) {
            if (SpacebaseRun.bossLevel()) {
                width = height = 32; // Default
            } else {
                width = Random.Int(16, 52);
                // If width lt or eq 24, then 30 else 16, if width gt or eq 44 then 36 else 52)
                height = Random.Int(width <= 24 ? 30 : 16, width >= 44 ? 36 : 52);
            }
            length = width * height;
        }
    }

    public void reset() {

        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (!mob.reset()) {
                mobs.remove(mob);
            }
        }
        createMobs();
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {

        version = bundle.getInt(VERSION);

        if (bundle.contains("width") && bundle.contains("height")) {
            width = bundle.getInt("width");
            height = bundle.getInt("height");
        } else
            width = height = 32; //default sizes
        length = width * height;
        PathFinder.setMapSize(width(), height());

        mobs = new HashSet<>();
        heaps = new SparseArray<>();
        blobs = new HashMap<>();
        mines = new SparseArray<>();
        vents = new SparseArray<>();
        customTiles = new HashSet<>();

        map = bundle.getIntArray(MAP);
        rinseWaterCells.clear();
        if (bundle.contains("rinseWaterCells")) {
            for (int cell : bundle.getIntArray("rinseWaterCells")) {
                if (cell >= 0 && cell < length() && map[cell] == Terrain.WATER) rinseWaterCells.add(cell);
            }
        }

        visited = bundle.getBooleanArray(VISITED);
        mapped = bundle.getBooleanArray(MAPPED);
        boolean hasStoredVacuum = bundle.contains(VACUUM);
        vacuum = hasStoredVacuum ? bundle.getBooleanArray(VACUUM) : new boolean[length()];
        if (vacuum == null || vacuum.length != length()) {
            vacuum = new boolean[length()];
            hasStoredVacuum = false;
        }
        pressurized = bundle.contains(PRESSURIZED) ? bundle.getBooleanArray(PRESSURIZED) : new boolean[length()];
        if (pressurized == null || pressurized.length != length()) {
            pressurized = new boolean[length()];
        }
        if (!hasStoredVacuum || !hasAnyVacuum()) {
            rebuildVacuumFromTerrain();
        }

        entrance = bundle.getInt(ENTRANCE);
        exit = bundle.getInt(EXIT);

        locked = bundle.getBoolean(LOCKED);
        rescueBossDefeated = bundle.getBoolean("rescueBossDefeated");

        //for pre-0.3.0c saves
        /*if (version < 44) {
            map = Terrain.convertTrapsFrom43(map, vents);
        }

        //for pre-0.4.3 saves
        if (version < 130) {
            map = Terrain.convertTilesFrom129(map);
        }*/

        Collection<Bundlable> collection = bundle.getCollection(HEAPS);
        for (Bundlable h : collection) {
            Heap heap = (Heap) h;
            if (!heap.isEmpty() || heap.isStation() || heap.type == Heap.Type.WORKSHOP_STORAGE || heap.type == Heap.Type.WORKSHOP_UPGRADE || heap.type == Heap.Type.MAKER_BENCH)
                heaps.put(heap.pos, heap);
        }

        collection = bundle.getCollection(MINES);
        for (Bundlable p : collection) {
            Mine mine = (Mine) p;
            mines.put(mine.pos, mine);
        }

        collection = bundle.getCollection(VENTS);
        for (Bundlable p : collection) {
            Vent vent = (Vent) p;
            vents.put(vent.pos, vent);
        }

        collection = bundle.getCollection(CUSTOM_TILES);
        for (Bundlable p : collection) {
            CustomTileVisual vis = (CustomTileVisual) p;
            customTiles.add(vis);
        }

        collection = bundle.getCollection(MOBS);
        for (Bundlable m : collection) {
            Mob mob = (Mob) m;
            if (mob != null) {
                mobs.add(mob);
                if ((mob instanceof RotHeart || mob instanceof RotLasher) && insideMap(mob.pos)
                        && (map[mob.pos] == Terrain.LIGHTEDVENT || map[mob.pos] == Terrain.OFFVENT)) {
                    map[mob.pos] = Terrain.EMPTY_SP;
                }
            }
        }

        collection = bundle.getCollection(BLOBS);
        for (Bundlable b : collection) {
            Blob blob = (Blob) b;
            blobs.put(blob.getClass(), blob);
        }

        feeling = bundle.getEnum(FEELING, Feeling.class);
        floorBreakerOn = bundle.contains(FLOOR_BREAKER_ON)
                ? bundle.getBoolean(FLOOR_BREAKER_ON)
                : feeling != Feeling.DARK;
        litViewDistance = bundle.contains(LIT_VIEW_DISTANCE)
                ? bundle.getInt(LIT_VIEW_DISTANCE)
                : viewDistance;
        if (feeling == Feeling.DARK && !floorBreakerOn) {
            viewDistance = darkViewDistance(litViewDistance);
        } else {
            viewDistance = litViewDistance;
        }

        breachedLockerDoor = bundle.contains("breachedLockerDoor") ? bundle.getInt("breachedLockerDoor") : -1;
        if (bundle.contains(DOORLESS_ROOM_CENTER)) {
            doorlessRoomCenter = bundle.getInt(DOORLESS_ROOM_CENTER);
            doorlessRoomRadius = bundle.contains(DOORLESS_ROOM_RADIUS)
                    ? bundle.getInt(DOORLESS_ROOM_RADIUS) : 1;
            doorlessRoomHalfHeight = bundle.contains(DOORLESS_ROOM_HALF_HEIGHT)
                    ? bundle.getInt(DOORLESS_ROOM_HALF_HEIGHT) : doorlessRoomRadius;
        } else {
            // Existing saves predate this room; add it to their current level too.
            createDoorlessRoom();
            createDoorlessRoomReward();
        }

        buildFlagMaps();
        Plasma.seed(this);
        cleanWalls();
        com.wafitz.pixelspacebase.actors.mobs.npcs.DecontaminationStation.install(this);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put(VERSION, Game.versionCode);
        bundle.put("width", width);
        bundle.put("height", height);
        bundle.put(MAP, map);
        int[] rinseCells = new int[rinseWaterCells.size()];
        int rinseIndex = 0;
        for (int cell : rinseWaterCells) rinseCells[rinseIndex++] = cell;
        bundle.put("rinseWaterCells", rinseCells);
        bundle.put(VISITED, visited);
        bundle.put(MAPPED, mapped);
        bundle.put(VACUUM, vacuum);
        bundle.put(PRESSURIZED, pressurized);
        bundle.put(ENTRANCE, entrance);
        bundle.put(EXIT, exit);
        bundle.put(LOCKED, locked);
        bundle.put("rescueBossDefeated", rescueBossDefeated);
        bundle.put(HEAPS, heaps.values());
        bundle.put(MINES, mines.values());
        bundle.put(VENTS, vents.values());
        bundle.put(CUSTOM_TILES, customTiles);
        bundle.put(MOBS, mobs);
        bundle.put(BLOBS, blobs.values());
        bundle.put(FEELING, feeling);
        bundle.put(FLOOR_BREAKER_ON, floorBreakerOn);
        bundle.put(LIT_VIEW_DISTANCE, litViewDistance);
        bundle.put("breachedLockerDoor", breachedLockerDoor);
        bundle.put(DOORLESS_ROOM_CENTER, doorlessRoomCenter);
        bundle.put(DOORLESS_ROOM_RADIUS, doorlessRoomRadius);
        bundle.put(DOORLESS_ROOM_HALF_HEIGHT, doorlessRoomHalfHeight());
    }

    protected boolean needsDoorlessRoom() {
        return true;
    }

    static boolean shouldAssignExteriorPlatform(int depth) {
        // One bit per platform deck keeps both ends of a jump in sync across saves and layout retries.
        return depth > 1 && depth <= 24 && depth != 21 && !SpacebaseRun.bossLevel(depth)
                && (SpacebaseRun.seed & (1L << depth)) != 0;
    }

    private void createDoorlessRoom() {
        if (!needsDoorlessRoom() || (SpacebaseRun.isRescueSideLevel() && !SpacebaseRun.bossLevel())) return;
        if (!shouldAssignExteriorPlatform(SpacebaseRun.nextDepth(SpacebaseRun.depth))) return;
        paintDoorlessRoom();
    }

    private void paintDoorlessRoom() {
        boolean[] station = this instanceof RegularLevel && ((RegularLevel) this).rooms != null
                ? ((RegularLevel) this).stationRoomFootprint(true) : null;
        int shape = Random.Int(3);
        int roomWidth = shape == 1 ? 7 : 5;
        int roomHeight = shape == 2 ? 7 : 5;
        ArrayList<Integer> candidates = doorlessRoomCandidates(roomWidth, roomHeight, station);
        if (candidates.isEmpty() && shape != 0) {
            roomWidth = roomHeight = 5;
            candidates = doorlessRoomCandidates(roomWidth, roomHeight, station);
        }
        if (candidates.isEmpty()) {
            // Rare compact/fixed maps still get a one-cell chamber with a sealed wall border.
            roomWidth = roomHeight = 3;
            candidates = doorlessRoomCandidates(roomWidth, roomHeight, null);
        }
        if (candidates.isEmpty()) {
            throw new IllegalStateException("Unable to place a sealed fall chamber on level " + SpacebaseRun.depth);
        }

        FallRoomFeature feature = roomWidth == 3 ? FallRoomFeature.PLAIN : randomFallRoomFeature();
        int candidateIndex = Random.Int(candidates.size());
        int topLeft = candidates.get(candidateIndex);
        int[] airlock = null;
        if (feature == FallRoomFeature.AIRLOCK && station != null && !SpacebaseRun.bossLevel()) {
            boolean[] exterior = findExteriorSpace(width(), height(), station);
            for (int i = 0; i < candidates.size() && airlock == null; i++) {
                int candidate = candidates.get((candidateIndex + i) % candidates.size());
                airlock = findFallRoomAirlock(candidate, roomWidth, roomHeight, station, exterior);
                if (airlock != null) topLeft = candidate;
            }
        }
        doorlessRoomRadius = roomWidth / 2 - 1;
        doorlessRoomHalfHeight = roomHeight / 2 - 1;
        int left = topLeft % width();
        int top = topLeft / width();
        for (int y = 0; y < roomHeight; y++) {
            for (int x = 0; x < roomWidth; x++) {
                int cell = (top + y) * width() + left + x;
                boolean interior = x > 0 && y > 0 && x < roomWidth - 1 && y < roomHeight - 1;
                map[cell] = interior ? Terrain.EMPTY : Terrain.WALL;
                if (visited != null) visited[cell] = false;
                if (mapped != null) mapped[cell] = false;
                if (vacuum != null) vacuum[cell] = false;
                if (pressurized != null) pressurized[cell] = false;
            }
        }
        doorlessRoomCenter = (top + roomHeight / 2) * width() + left + roomWidth / 2;
        decorateFallRoom(feature, airlock);
    }

    private ArrayList<Integer> doorlessRoomCandidates(int roomWidth, int roomHeight, boolean[] station) {
        ArrayList<Integer> candidates = new ArrayList<>();
        for (int y = 1; y + roomHeight < height(); y++) {
            for (int x = 1; x + roomWidth < width(); x++) {
                boolean clear = true;
                for (int dy = 0; dy < roomHeight && clear; dy++) {
                    for (int dx = 0; dx < roomWidth; dx++) {
                        int cell = (y + dy) * width() + x + dx;
                        int terrain = map[cell];
                        boolean interior = dx > 0 && dx < roomWidth - 1 && dy > 0 && dy < roomHeight - 1;
                        if ((terrain != Terrain.WALL && terrain != Terrain.CHASM)
                                || (station != null && station[cell] && interior)
                                || (this instanceof RegularLevel
                                && ((RegularLevel) this).reservedForVoidCrossing(cell))
                                || findMob(cell) != null
                                || heaps.get(cell) != null || mines.get(cell) != null
                                || vents.get(cell) != null) {
                            clear = false;
                            break;
                        }
                    }
                }
                if (clear) candidates.add(y * width() + x);
            }
        }
        return candidates;
    }

    private static FallRoomFeature randomFallRoomFeature() {
        switch (Random.Int(10)) {
            case 0: return FallRoomFeature.EXPLOSIVE_VENTS;
            case 1: return FallRoomFeature.HEALING_POD;
            case 2:
            case 3: return FallRoomFeature.FLOOR_HOLE;
            case 4:
            case 5: return FallRoomFeature.AIRLOCK;
            default: return FallRoomFeature.PLAIN;
        }
    }

    private int[] findFallRoomAirlock(int topLeft, int roomWidth, int roomHeight,
                                     boolean[] station, boolean[] exterior) {
        // Leave a one-tile vacuum gap between the chamber and an ordinary room on the deck.
        int center = topLeft + roomHeight / 2 * width() + roomWidth / 2;
        for (int step : new int[]{1, -1, width(), -width()}) {
            int door = center + step * (Math.abs(step) == 1 ? roomWidth / 2 : roomHeight / 2);
            int gap = door + step;
            int dock = gap + step;
            int landing = dock + step;
            if (!insideMap(gap) || !insideMap(dock) || !insideMap(landing)
                    || !exterior[door] || !exterior[gap] || !station[dock]
                    || (map[gap] != Terrain.WALL && map[gap] != Terrain.CHASM)
                    || (map[dock] != Terrain.WALL && map[dock] != Terrain.WALL_DECO)
                    || (map[landing] != Terrain.EMPTY && map[landing] != Terrain.EMPTY_DECO)
                    || heaps.get(gap) != null || vents.get(gap) != null || mines.get(gap) != null
                    || heaps.get(dock) != null || vents.get(dock) != null || mines.get(dock) != null
                    || findMob(gap) != null || findMob(dock) != null) continue;
            Room room = ((RegularLevel) this).room(landing);
            if (room != null && room.type == Room.Type.STANDARD) return new int[]{door, gap, dock};
        }
        return null;
    }

    private void decorateFallRoom(FallRoomFeature feature, int[] airlock) {
        if (airlock != null) {
            map[airlock[0]] = Terrain.DOOR;
            map[airlock[1]] = Terrain.CHASM;
            setVacuum(airlock[1]);
            map[airlock[2]] = Terrain.DOOR;
        } else if (feature == FallRoomFeature.FLOOR_HOLE || feature == FallRoomFeature.HEALING_POD) {
            int[] offsets = {-1, 1, -width(), width()};
            int cell = doorlessRoomCenter + offsets[Random.Int(offsets.length)];
            if (feature == FallRoomFeature.FLOOR_HOLE) {
                map[cell] = Terrain.CHASM;
            } else {
                map[cell] = Terrain.HEALING_TANK;
                Blob tank = blobs.get(HealingTank.class);
                if (tank == null) {
                    tank = new HealingTank();
                    blobs.put(HealingTank.class, tank);
                }
                tank.device(this, cell, 1);
            }
        } else if (feature == FallRoomFeature.EXPLOSIVE_VENTS) {
            for (int y = -doorlessRoomHalfHeight(); y <= doorlessRoomHalfHeight(); y++) {
                for (int x = -doorlessRoomRadius; x <= doorlessRoomRadius; x++) {
                    if (x == 0 && y == 0) continue;
                    int cell = doorlessRoomCenter + y * width() + x;
                    map[cell] = Terrain.VENT;
                    ExplosiveVent vent = new ExplosiveVent();
                    vent.visible = true;
                    vents.put(cell, vent.set(cell));
                }
            }
        }
    }

    private void createDoorlessRoomReward() {
        if (doorlessRoomCenter < 0) return;

        Item[] supplies = SpacebaseRun.isChallenged(Challenges.NO_FOOD)
                ? new Item[]{new Parts(Random.IntRange(5, 12)), new TorchBattery()}
                : new Item[]{new Parts(Random.IntRange(5, 12)), new TorchBattery(), new SynthesizedFood()};
        Random.shuffle(supplies);
        placeRoomLoot(supplies[0], doorlessRoomCenter);
        if (Random.Int(2) == 0) {
            int cell = doorlessRoomCenter + 1;
            placeRoomLoot(supplies[1], doorlessRoomRadius > 0 && map[cell] == Terrain.EMPTY
                    ? cell : doorlessRoomCenter);
        }
        if (Random.Int(5) != 0) return;

        Item reward = bonusEquipment();
        if (reward != null) placeRoomLoot(reward, doorlessRoomCenter);
    }

    static Item bonusEquipment() {
        int sector = SpacebaseRun.depth / 5 + 1;
        return SpacebaseRun.isChallenged(Challenges.NO_ARMOR) || Random.Int(2) == 0
                ? Generator.randomWeapon(sector) : Generator.randomArmor(sector);
    }

    Heap placeRoomLoot(Item item, int cell) {
        // The destination level may be loading off-screen. This is placed loot, not a drop action.
        Heap heap = heaps.get(cell);
        if (heap == null) {
            heap = new Heap();
            heap.pos = cell;
            heaps.put(cell, heap);
        }
        heap.drop(item);
        return heap;
    }

    private int doorlessRoomHalfHeight() {
        return doorlessRoomHalfHeight < 0 ? doorlessRoomRadius : doorlessRoomHalfHeight;
    }

    public boolean isDoorlessRoomCell(int cell) {
        if (doorlessRoomCenter < 0 || !insideMap(cell)) return false;
        int dx = Math.abs(cell % width() - doorlessRoomCenter % width());
        int dy = Math.abs(cell / width() - doorlessRoomCenter / width());
        return (dx <= doorlessRoomRadius && dy <= doorlessRoomHalfHeight())
                || (isDoorlessRoomBoundaryCell(cell) && (map[cell] == Terrain.DOOR || map[cell] == Terrain.OPEN_DOOR));
    }

    protected boolean isDoorlessRoomBoundaryCell(int cell) {
        if (doorlessRoomCenter < 0 || !insideMap(cell)) return false;
        int dx = Math.abs(cell % width() - doorlessRoomCenter % width());
        int dy = Math.abs(cell / width() - doorlessRoomCenter / width());
        return dx <= doorlessRoomRadius + 1 && dy <= doorlessRoomHalfHeight() + 1
                && (dx == doorlessRoomRadius + 1 || dy == doorlessRoomHalfHeight() + 1);
    }

    public int doorlessRoomLandingCell() {
        return doorlessRoomCenter;
    }

    public int fallLandingCell(boolean intoDoorlessRoom) {
        if (SpacebaseRun.bossLevel()) {
            // Chasm arrivals use the stranded-room rescue, not the boss approach.
            // Phase-swapping boss maps can retain a saved centre after erasing its room.
            if (!hasIntactDoorlessRoom()) {
                paintDoorlessRoom();
                createDoorlessRoomReward();
                buildFlagMaps();
                cleanWalls();
            }
            return doorlessRoomLandingCell();
        }
        int cell = intoDoorlessRoom || Random.Int(4) == 0
                ? doorlessRoomLandingCell() : randomRespawnCell();
        return cell >= 0 ? cell : randomRespawnCell();
    }

    private boolean hasIntactDoorlessRoom() {
        if (!insideMap(doorlessRoomCenter) || doorlessRoomRadius < 0 || doorlessRoomRadius > 2
                || doorlessRoomHalfHeight() > 2 || map[doorlessRoomCenter] != Terrain.EMPTY
                || findMob(doorlessRoomCenter) != null) return false;
        int cx = doorlessRoomCenter % width();
        int cy = doorlessRoomCenter / width();
        int horizontalBorder = doorlessRoomRadius + 1;
        int verticalBorder = doorlessRoomHalfHeight() + 1;
        if (cx - horizontalBorder < 1 || cy - verticalBorder < 1
                || cx + horizontalBorder >= width() - 1 || cy + verticalBorder >= height() - 1) return false;
        for (int y = cy - verticalBorder; y <= cy + verticalBorder; y++) {
            for (int x = cx - horizontalBorder; x <= cx + horizontalBorder; x++) {
                int terrain = map[y * width() + x];
                boolean interior = Math.abs(x - cx) <= doorlessRoomRadius
                        && Math.abs(y - cy) <= doorlessRoomHalfHeight();
                if (interior ? (Terrain.flags[terrain] & Terrain.SOLID) != 0
                        : terrain != Terrain.WALL && terrain != Terrain.WALL_DECO) return false;
            }
        }
        return true;
    }

    public int rescueBossLandingCell() { return bossFallLandingCell(); }

    private int bossFallLandingCell() {
        // Fall placement happens before switchLevel updates PathFinder's map
        // size. Use this map's coordinates rather than respawn neighbour offsets.
        int origin = insideMap(entrance) ? entrance : 0;
        int best = -1;
        int bestDistance = Integer.MAX_VALUE;
        for (int cell = 0; cell < length(); cell++) {
            if (!passable[cell] || map[cell] == Terrain.CHASM || isPlasmaCell(cell)
                    || isDoorlessRoomCell(cell) || findMob(cell) != null) continue;
            int distance = Math.abs(cell % width() - origin % width())
                    + Math.abs(cell / width() - origin / width());
            if (distance < bestDistance) {
                best = cell;
                bestDistance = distance;
            }
        }
        if (best < 0) {
            throw new IllegalStateException("No valid boss fall landing on level " + SpacebaseRun.depth);
        }
        return best;
    }

    public void restoreFloorLighting() {
        floorBreakerOn = true;
        viewDistance = litViewDistance;
    }

    public void dimFloorLighting() {
        floorBreakerOn = false;
        viewDistance = darkViewDistance(litViewDistance);
    }

    protected int darkViewDistance(int distance) {
        return (int) Math.ceil(distance / 3f);
    }

    public int tunnelTile() {
        return feeling == Feeling.CHASM ? Terrain.EMPTY_SP : Terrain.EMPTY;
    }

    public void setVacuum(int cell) {
        if (vacuum != null && insideMap(cell)) {
            if (pressurized != null) {
                pressurized[cell] = false;
            }
            vacuum[cell] = true;
        }
    }

    public void setPressurized(int cell) {
        if (insideMap(cell)) {
            if (pressurized != null) {
                pressurized[cell] = true;
            }
            if (vacuum != null) {
                vacuum[cell] = false;
            }
        }
    }

    public boolean isVacuum(int cell) {
        if (vacuum == null || !insideMap(cell)) {
            return false;
        }
        if (pressurized != null && pressurized[cell]) {
            return false;
        }
        if (!vacuum[cell] && isExposedBridgeCell(cell)) {
            vacuum[cell] = true;
        }
        return vacuum[cell];
    }

    public boolean isOpenToVacuum(int cell) {
        return isVacuum(cell) || (map[cell] == Terrain.OPEN_DOOR &&
                (isVacuum(cell - 1) || isVacuum(cell + 1) ||
                 isVacuum(cell - width()) || isVacuum(cell + width())));
    }

    private boolean hasAnyVacuum() {
        if (vacuum == null) {
            return false;
        }
        for (boolean cell : vacuum) {
            if (cell) {
                return true;
            }
        }
        return false;
    }

    private void rebuildVacuumFromTerrain() {
        if (vacuum == null || map == null) {
            return;
        }
        for (int cell = 0; cell < map.length; cell++) {
            if ((pressurized == null || !pressurized[cell]) && isExposedBridgeCell(cell)) {
                vacuum[cell] = true;
            }
        }
    }

    /*
     * Bridge exposure regression guide (all rotations, see HeroHelmetTest).
     * X is the EMPTY_SP tile being checked. B is another EMPTY_SP tile,
     * . is CHASM, # is hull and D is an open or closed door.
     *
     * Straight    T     Cross    Airlock    Interior
     *   ...      .B.     .B.       #D#        BBB
     *   BXB      BXB     BXB       BXB        BXB
     *   ...      ...     .B.       .B.        BBB
     *
     * The first four X tiles are exposed unless explicitly pressurized.
     * A crossing can have zero exposed sides. At an airlock only the two
     * far corners show space. The interior alone gives no evidence of vacuum.
     *
     * Opening D exposes the doorway to X. Closing D must leave X exposed.
     * HeroSprite.needsHelmet also checks gear. Without life support the hero
     * must keep the normal sprite even when the doorway or bridge is exposed.
     */
    private boolean isExposedBridgeCell(int cell) {
        if (map[cell] != Terrain.EMPTY_SP) {
            return false;
        }

        int x = cell % width();
        int y = cell / width();
        if (x <= 0 || y <= 0 || x >= width() - 1 || y >= height() - 1) {
            return false;
        }

        boolean left = isVacuumBackedTerrain(cell - 1);
        boolean right = isVacuumBackedTerrain(cell + 1);
        boolean up = isVacuumBackedTerrain(cell - width());
        boolean down = isVacuumBackedTerrain(cell + width());

        if (exposedSideCount(left, right, up, down) >= 2) return true;

        int w = width();
        if (isBridgeEntrance(cell, -w, 1) || isBridgeEntrance(cell, w, 1)
                || isBridgeEntrance(cell, -1, w) || isBridgeEntrance(cell, 1, w)) return true;

        return (left || map[cell - 1] == Terrain.EMPTY_SP)
                && (right || map[cell + 1] == Terrain.EMPTY_SP)
                && (up || map[cell - w] == Terrain.EMPTY_SP)
                && (down || map[cell + w] == Terrain.EMPTY_SP)
                && isVacuumBackedTerrain(cell - w - 1) && isVacuumBackedTerrain(cell - w + 1)
                && isVacuumBackedTerrain(cell + w - 1) && isVacuumBackedTerrain(cell + w + 1);
    }

    private boolean isBridgeEntrance(int cell, int towardDoor, int across) {
        int door = map[cell + towardDoor];
        if (door != Terrain.DOOR && door != Terrain.OPEN_DOOR) return false;
        int beyond = cell - towardDoor;
        return (map[beyond] == Terrain.EMPTY_SP || map[beyond] == Terrain.CHASM)
                && (map[cell - across] == Terrain.EMPTY_SP || map[cell - across] == Terrain.CHASM)
                && (map[cell + across] == Terrain.EMPTY_SP || map[cell + across] == Terrain.CHASM)
                && isVacuumBackedTerrain(beyond - across) && isVacuumBackedTerrain(beyond + across);
    }

    private boolean isVacuumBackedTerrain(int cell) {
        return insideMap(cell) && map[cell] == Terrain.CHASM;
    }

    private int exposedSideCount(boolean left, boolean right, boolean up, boolean down) {
        int count = 0;
        if (left) count++;
        if (right) count++;
        if (up) count++;
        if (down) count++;
        return count;
    }

    public int width() {
        if (width == 0)
            setupSize();
        return width;
    }

    public int height() {
        if (height == 0)
            setupSize();
        return height;
    }

    public int length() {
        if (length == 0)
            setupSize();
        return length;
    }

    public String tilesTex() {
        return null;
    }

    public String waterTex() {
        return null;
    }

    /** Command coolant is plasma only on the Command decks, not on other water levels. */
    public boolean isPlasmaCell(int cell) {
        return insideMap(cell)
                && (this instanceof DeepContainmentDeckLevel || this instanceof DeepContainmentCoreLevel)
                && map[cell] == Terrain.WATER && !rinseWaterCells.contains(cell);
    }

    public boolean isRinseWaterCell(int cell) {
        return insideMap(cell) && map[cell] == Terrain.WATER && rinseWaterCells.contains(cell);
    }

    public void makeRinsePuddle(int cell) {
        if (!insideMap(cell)) return;
        rinseWaterCells.add(cell);
        set(cell, Terrain.WATER);
        Plasma plasma = (Plasma) blobs.get(Plasma.class);
        if (plasma != null) plasma.clear(cell);
    }

    /** Stabilises one Command plasma cell into weak, traversable, scorched plating. */
    public boolean stabilisePlasma(int cell) {
        if (!isPlasmaCell(cell)) return false;

        Plasma plasma = blobs == null ? null : (Plasma) blobs.get(Plasma.class);
        if (plasma != null) plasma.clear(cell);
        set(cell, Terrain.STABILIZED_PLASMA);
        GameScene.updateMap(cell);
        return true;
    }

    /** A blast ruptures plasma or weakened stabilised plating, leaving an open chasm. */
    public boolean rupturePlasmaFloor(int cell) {
        boolean plasmaCell = isPlasmaCell(cell);
        boolean weakPlating = insideMap(cell) && map[cell] == Terrain.STABILIZED_PLASMA;
        if (!plasmaCell && !weakPlating) return false;

        if (plasmaCell) {
            Plasma plasma = blobs == null ? null : (Plasma) blobs.get(Plasma.class);
            if (plasma != null) plasma.clear(cell);
        }
        set(cell, Terrain.CHASM);
        GameScene.updateMap(cell);
        return true;
    }

    abstract protected boolean build();

    abstract protected void decorate();

    abstract protected void createMobs();

    abstract protected void createItems();

    public void seal() {
        if (!locked) {
            locked = true;
            Buff.affect(SpacebaseRun.hero, LockedFloor.class);
        }
    }

    public void unseal() {
        if (locked) {
            locked = false;
        }
    }

    public Group addVisuals() {
        if (visuals == null || visuals.parent == null) {
            visuals = new Group();
        } else {
            visuals.clear();
        }
        for (int i = 0; i < length(); i++) {
            if (pit[i]) {
                visuals.add(new WindParticle.Wind(i));
                if (i >= width() && water[i - width()]) {
                    visuals.add(new FlowParticle.Flow(i - width()));
                }
            }
        }
        return visuals;
    }

    public int nMobs() {
        return 0;
    }

    public boolean isUnoccupied(int cell) {
        return heaps.get(cell) == null && findMob(cell) == null;
    }

    public Mob findMob(int pos) {
        for (Mob mob : mobs) {
            if (mob.pos == pos) {
                return mob;
            }
        }
        return null;
    }

    public Actor respawner() {
        return new Actor() {

            {
                actPriority = 1; //as if it were a buff.
            }

            @Override
            protected boolean act() {
                if (mobs.size() < nMobs()) {

                    Mob mob = Bestiary.mutable(SpacebaseRun.depth);
                    if (mob != null) {
                        mob.state = mob.WANDERING;
                    }
                    mob.pos = randomRespawnCell();
                    if (SpacebaseRun.hero.isAlive() && mob.pos != -1 && distance(SpacebaseRun.hero.pos, mob.pos) >= 4) {
                        GameScene.add(mob);
                        if (Statistics.amuletObtained) {
                            mob.beckon(SpacebaseRun.hero.pos);
                        }
                    }
                }
                spend(SpacebaseRun.level.feeling == Feeling.DARK || Statistics.amuletObtained ? TIME_TO_RESPAWN / 2 : TIME_TO_RESPAWN);
                return true;
            }
        };
    }

    public int randomRespawnCell() {
        int attempts = MAX_RANDOM_RESPAWN_ATTEMPTS;

        while (attempts-- > 0) {
            int cell = Random.Int(length());
            if (passable[cell] && !isDoorlessRoomCell(cell)
                    && !SpacebaseRun.visible[cell] && Actor.findChar(cell) == null) {
                return cell;
            }
        }

        int candidate = -1;
        int validCells = 0;
        for (int i = 0; i < length(); i++) {
            if (passable[i] && !isDoorlessRoomCell(i)
                    && !SpacebaseRun.visible[i] && Actor.findChar(i) == null) {
                validCells++;
                // Reservoir sampling keeps each valid cell equally likely without extra allocations.
                if (Random.Int(validCells) == 0) {
                    candidate = i;
                }
            }
        }

        return candidate;
    }

    public int randomDestination() {
        int cell;
        do {
            cell = Random.Int(length());
        } while (!passable[cell] || isDoorlessRoomCell(cell) || isPlasmaCell(cell));
        return cell;
    }

    public void addItemToSpawn(Item item) {
        if (item != null) {
            itemsToSpawn.add(item);
        }
    }

    public Item findPrizeItem() {
        return findPrizeItem(null);
    }

    public Item findPrizeItem(Class<? extends Item> match) {
        if (itemsToSpawn.size() == 0)
            return null;

        if (match == null) {
            Item item = Random.element(itemsToSpawn);
            itemsToSpawn.remove(item);
            return item;
        }

        for (Item item : itemsToSpawn) {
            if (match.isInstance(item)) {
                itemsToSpawn.remove(item);
                return item;
            }
        }

        return null;
    }

    void buildFlagMaps() {

        fieldOfView = new boolean[length()];

        passable = new boolean[length()];
        losBlocking = new boolean[length()];
        flamable = new boolean[length()];
        secret = new boolean[length()];
        solid = new boolean[length()];
        avoid = new boolean[length()];
        water = new boolean[length()];
        pit = new boolean[length()];

        for (int i = 0; i < length(); i++) {
            int flags = Terrain.flags[map[i]];
            passable[i] = (flags & Terrain.PASSABLE) != 0;
            losBlocking[i] = (flags & Terrain.LOS_BLOCKING) != 0;
            flamable[i] = (flags & Terrain.FLAMABLE) != 0;
            secret[i] = (flags & Terrain.SECRET) != 0;
            solid[i] = (flags & Terrain.SOLID) != 0;
            avoid[i] = (flags & Terrain.AVOID) != 0;
            water[i] = (flags & Terrain.LIQUID) != 0;
            pit[i] = (flags & Terrain.PIT) != 0;
        }

        int lastRow = length() - width();
        for (int i = 0; i < width(); i++) {
            passable[i] = avoid[i] = false;
            passable[lastRow + i] = avoid[lastRow + i] = false;
        }
        for (int i = width(); i < lastRow; i += width()) {
            passable[i] = avoid[i] = false;
            passable[i + width() - 1] = avoid[i + width() - 1] = false;
        }
    }

    public void destroy(int pos) {

        // Keep the emergency door intact until the hero can leave.
        if (pos == breachedLockerDoor || isDoorlessRoomBoundaryCell(pos)) return;

        if (!SpacebaseTilemap.waterStitcheable.contains(map[pos])) {
            for (int j = 0; j < PathFinder.NEIGHBOURS4.length; j++) {
                if (water[pos + PathFinder.NEIGHBOURS4[j]]) {
                    set(pos, Terrain.WATER);
                    return;
                }
            }
        }

        set(pos, Terrain.EMBERS);
    }

    void cleanWalls() {
        discoverable = new boolean[length()];

        for (int i = 0; i < length(); i++) {

            boolean touchesOpenCell = false;
            boolean touchesGround = false;
            int cx = i % width();
            int cy = i / width();
            for (int y = Math.max(0, cy - 1); y <= Math.min(height() - 1, cy + 1); y++) {
                for (int x = Math.max(0, cx - 1); x <= Math.min(width() - 1, cx + 1); x++) {
                    int n = x + y * width();
                    touchesOpenCell |= map[n] != Terrain.WALL && map[n] != Terrain.WALL_DECO;
                    touchesGround |= !pit[n];
                }
            }
            discoverable[i] = touchesOpenCell && touchesGround && map[i] != Terrain.CHASM;
        }
        revealHull();
    }

    protected void revealHull() {
        hullFootprint = discoverable;
        exteriorSpace = findExteriorSpace(width(), height(), discoverable);
        if (mapped == null) return;
        for (int cell = 0; cell < length(); cell++) {
            if ((map[cell] == Terrain.WALL || map[cell] == Terrain.WALL_DECO)
                    && isHullCell(cell, width(), height(), discoverable)) mapped[cell] = true;
        }
    }

    public static boolean isHullCell(int cell, int width, int height, boolean[] footprint) {
        if (cell < 0 || cell >= footprint.length || !footprint[cell]) return false;
        int cx = cell % width;
        int cy = cell / width;
        boolean[] exterior = footprint == hullFootprint ? exteriorSpace
                : findExteriorSpace(width, height, footprint);
        for (int y = cy - 1; y <= cy + 1; y++) {
            for (int x = cx - 1; x <= cx + 1; x++) {
                if (x < 0 || x >= width || y < 0 || y >= height
                        || exterior[x + y * width]) return true;
            }
        }
        return false;
    }

    /** Only unused cells reachable from the map border belong to outer space. */
    static boolean[] findExteriorSpace(int width, int height, boolean[] footprint) {
        boolean[] exterior = new boolean[footprint.length];
        int[] queue = new int[footprint.length];
        int head = 0, tail = 0;
        for (int cell = 0; cell < footprint.length; cell++) {
            int x = cell % width, y = cell / width;
            if (!footprint[cell] && (x == 0 || x == width - 1 || y == 0 || y == height - 1)) {
                exterior[cell] = true;
                queue[tail++] = cell;
            }
        }
        while (head < tail) {
            int cell = queue[head++];
            int x = cell % width, y = cell / width;
            for (int direction = 0; direction < 4; direction++) {
                int nx = x + (direction == 0 ? -1 : direction == 1 ? 1 : 0);
                int ny = y + (direction == 2 ? -1 : direction == 3 ? 1 : 0);
                if (nx < 0 || nx >= width || ny < 0 || ny >= height) continue;
                int next = nx + ny * width;
                if (!footprint[next] && !exterior[next]) {
                    exterior[next] = true;
                    queue[tail++] = next;
                }
            }
        }
        return exterior;
    }

    public static void set(int cell, int terrain) {
        if (terrain != Terrain.WATER) SpacebaseRun.level.rinseWaterCells.remove(cell);
        Painter.set(SpacebaseRun.level, cell, terrain);

        if (SpacebaseRun.level.vents != null
                && terrain != Terrain.VENT && terrain != Terrain.HIDDEN_VENT && terrain != Terrain.INACTIVE_VENT) {
            SpacebaseRun.level.vents.remove(cell);
        }

        int flags = Terrain.flags[terrain];
        passable[cell] = (flags & Terrain.PASSABLE) != 0;
        losBlocking[cell] = (flags & Terrain.LOS_BLOCKING) != 0;
        flamable[cell] = (flags & Terrain.FLAMABLE) != 0;
        secret[cell] = (flags & Terrain.SECRET) != 0;
        solid[cell] = (flags & Terrain.SOLID) != 0;
        avoid[cell] = (flags & Terrain.AVOID) != 0;
        pit[cell] = (flags & Terrain.PIT) != 0;
        water[cell] = (flags & Terrain.LIQUID) != 0;
    }

    public static boolean blocksItem(Item item) {
        return (SpacebaseRun.isChallenged(Challenges.NO_FOOD) && (item instanceof Food || item instanceof AlienEgg.Device)) ||
                (SpacebaseRun.isChallenged(Challenges.NO_ARMOR) && item instanceof Armor) ||
                (SpacebaseRun.isChallenged(Challenges.NO_HEALING) && item instanceof HealingPlasmid) ||
                (SpacebaseRun.isChallenged(Challenges.NO_HERBALISM) && (item instanceof Mine.Device || item instanceof MedigelDroplet || item instanceof OrdnanceKit)) ||
                (SpacebaseRun.isChallenged(Challenges.NO_UPGRADES) && ((item instanceof Upgrade && !(item instanceof UpgradePatch || item instanceof EnhancementUpgrade)) || item instanceof UtilityKit)) ||
                item == null;
    }

    public Heap drop(Item item, int cell) {
        if (blocksItem(item)) {
            //create a dummy heap, give it a dummy sprite, don't add it to the game, and return it.
            //effectively nullifies whatever the logic calling this wants to do, including dropping items.
            Heap heap = new Heap();
            ItemSprite sprite = heap.sprite = new ItemSprite();
            sprite.link(heap);
            return heap;

        }

        // Quest keys cannot be allowed to soft-lock the run if a boss dies in plasma.
        if (isPlasmaCell(cell) && (item instanceof Key || item instanceof QuantumChest)) {
            int safeCell = nearestSafeDropCell(cell);
            if (safeCell >= 0) cell = safeCell;
        }

        if (isPlasmaCell(cell)) {
            if (SpacebaseRun.visible != null && cell < SpacebaseRun.visible.length && SpacebaseRun.visible[cell]) {
                Heap.burnFX(cell);
                GLog.w(Messages.get(Plasma.class, "item_burned"));
            }
            Heap ignored = new Heap();
            ignored.pos = cell;
            ItemSprite sprite = ignored.sprite = new ItemSprite();
            sprite.link(ignored);
            return ignored;
        }

        if ((map[cell] == Terrain.CRAFTING) && (
                !(item instanceof Mine.Device || item instanceof AlienPod) ||
                        item instanceof AlienEgg.Device ||
                        (item instanceof AlienPod && (((AlienPod) item).plasmidAttrib != null || heaps.get(cell) != null)) ||
                        SpacebaseRun.hero.buff(TechToolkit.crafting.class) != null && SpacebaseRun.hero.buff(TechToolkit.crafting.class).isMalfunctioning())) {
            int n;
            do {
                n = cell + PathFinder.NEIGHBOURS8[Random.Int(8)];
            } while (map[n] != Terrain.EMPTY_SP);
            cell = n;
        }

        Heap heap = heaps.get(cell);
        if (heap == null) {

            heap = new Heap();
            heap.seen = SpacebaseRun.visible[cell];
            heap.pos = cell;
            if (map[cell] == Terrain.CHASM || (SpacebaseRun.level != null && pit[cell])) {
                SpacebaseRun.dropToChasm(item);
                GameScene.discard(heap);
            } else {
                heaps.put(cell, heap);
                GameScene.add(heap);
            }

        } else if (heap.isStation() || heap.type == Heap.Type.LOCKED_CHEST || heap.type == Heap.Type.CRYSTAL_CHEST) {

            int n;
            do {
                n = cell + PathFinder.NEIGHBOURS8[Random.Int(8)];
            } while (!Level.passable[n] && !Level.avoid[n]);
            return drop(item, n);

        }
        heap.drop(item);

        if (hasMedigelBatteryReaction(heap)) {
            new Bomb().explode(cell);
            return heap;
        }

        if (SpacebaseRun.level != null) {
            press(cell, null);
        }

        return heap;
    }

    private int nearestSafeDropCell(int origin) {
        int best = -1;
        int bestDistance = Integer.MAX_VALUE;
        int originX = origin % width();
        int originY = origin / width();
        for (int cell = 0; cell < length(); cell++) {
            if (!passable[cell] || pit[cell] || map[cell] == Terrain.CHASM || isPlasmaCell(cell)) continue;
            int distance = Math.abs(cell % width() - originX) + Math.abs(cell / width() - originY);
            if (distance < bestDistance) {
                best = cell;
                bestDistance = distance;
            }
        }
        return best;
    }

    private boolean hasMedigelBatteryReaction(Heap heap) {
        boolean battery = false;
        boolean medigel = false;

        for (Item item : heap.items) {
            battery |= item instanceof TorchBattery
                    || item instanceof HoloPad.HoloBattery
                    || item instanceof TimeFolder.TimeBattery;
            medigel |= item instanceof MedigelDroplet
                    || item instanceof MedigelContainer && ((MedigelContainer) item).hasMedigel();
        }

        return battery && medigel;
    }

    public Mine mine(Mine.Device device, int pos) {

        Mine mine = mines.get(pos);
        if (mine != null) {
            mine.wither();
        }

        if (map[pos] == Terrain.OFFVENT) {
            set(pos, Terrain.TRAMPLED_OFFVENT);
        }

        mine = device.couch(pos);
        mines.put(pos, mine);

        GameScene.mineDevice(pos);

        return mine;
    }

    public void uproot(int pos) {
        mines.remove(pos);
        GameScene.updateMap(pos);
    }

    public Vent setVent(Vent vent, int pos) {
        Vent existingVent = vents.get(pos);
        if (existingVent != null) {
            vents.remove(pos);
        }
        vent.set(pos);
        vents.put(pos, vent);
        GameScene.updateMap(pos);
        return vent;
    }

    public void disarmVent(int pos) {
        set(pos, Terrain.INACTIVE_VENT);
        vents.remove(pos);
        GameScene.updateMap(pos);
    }

    public void discover(int cell) {
        set(cell, Terrain.discover(map[cell]));
        Vent vent = vents.get(cell);
        if (vent != null)
            vent.reveal();
        GameScene.updateMap(cell);
    }

    public boolean canPress(int cell) {
        switch (map[cell]) {
            case Terrain.HIDDEN_VENT:
            case Terrain.VENT:
            case Terrain.OFFVENT:
            case Terrain.WELL:
            case Terrain.HEALING_TANK:
            case Terrain.REPAIR_BAY:
            case Terrain.DOOR:
                return true;
            default:
                return mines.get(cell) != null;
        }
    }

    public void press(int cell, Char ch) {
        press(cell, ch, false);
    }

    public void press(int cell, Char ch, boolean deliberate) {

        if (ch != null && pit[cell] && !ch.flying) {
            if (ch == SpacebaseRun.hero) {
                Chasm.heroFall(cell);
            } else if (ch instanceof Mob) {
                Chasm.mobFall((Mob) ch);
            }
            return;
        }

        if (!deliberate && ch instanceof Hero && map[cell] != Terrain.DOOR
                && ((Hero) ch).canPressFromAbove()) return;

        Vent vent = null;

        switch (map[cell]) {

            case Terrain.HIDDEN_VENT:
                GLog.i(Messages.get(Level.class, "hidden_plate"));
            case Terrain.VENT:
                vent = vents.get(cell);
                break;

            case Terrain.OFFVENT:
                OffVent.trample(this, cell, ch, deliberate);
                break;

            case Terrain.WELL:
            case Terrain.HEALING_TANK:
            case Terrain.REPAIR_BAY:
                WellWater.affectCell(cell);
                break;

            case Terrain.CRAFTING:
                if (ch == null) {
                    Craft.transmute(cell);
                }
                break;

            case Terrain.DOOR:
                Door.enter(cell);
                break;
        }

        TimeFolder.timeFreeze timeFreeze = SpacebaseRun.hero.buff(TimeFolder.timeFreeze.class);

        if (vent != null) {
            if (timeFreeze == null) {

                if (ch == SpacebaseRun.hero)
                    SpacebaseRun.hero.interrupt();

                vent.mine(deliberate);

            } else {

                Sample.INSTANCE.play(Assets.SND_TRAP);

                discover(cell);

                timeFreeze.setDelayedPress(cell);

            }
        }

        Mine mine = mines.get(cell);
        if (mine != null) {
            mine.mine(deliberate);
        }
    }

    public void mobPress(Mob mob) {

        int cell = mob.pos;

        if (pit[cell] && !mob.flying) {
            Chasm.mobFall(mob);
            return;
        }

        Vent vent = null;
        switch (map[cell]) {

            case Terrain.VENT:
                vent = vents.get(cell);
                break;

            case Terrain.OFFVENT:
                OffVent.trample(this, cell, mob, false);
                break;

            case Terrain.DOOR:
                Door.enter(cell);
                break;
        }

        if (vent != null) {
            vent.mine();
        }

        Mine mine = mines.get(cell);
        if (mine != null) {
            mine.mine();
        }
    }

    public void updateFieldOfView(Char c, boolean[] fieldOfView) {

        int cx = c.pos % width();
        int cy = c.pos / width();

        boolean sighted = c.buff(Blindness.class) == null && c.buff(Camoflaged.class) == null
                && c.buff(TimeFolder.timeStasis.class) == null && c.isAlive();
        if (sighted) {
            ShadowCaster.castShadow(cx, cy, fieldOfView, c.viewDistance);
        } else {
            BArray.setFalse(fieldOfView);
        }

        int sense = 1;
        //Currently only the hero can get mind vision
        if (c.isAlive() && c == SpacebaseRun.hero) {
            for (Buff b : c.buffs(IntruderAlert.class)) {
                sense = Math.max(((IntruderAlert) b).distance, sense);
            }
        }

        if (!sighted || sense > 1) {

            int ax = Math.max(0, cx - sense);
            int bx = Math.min(cx + sense, width() - 1);
            int ay = Math.max(0, cy - sense);
            int by = Math.min(cy + sense, height() - 1);

            int len = bx - ax + 1;
            int pos = ax + ay * width();
            for (int y = ay; y <= by; y++, pos += width()) {
                System.arraycopy(discoverable, pos, fieldOfView, pos, len);
            }
        }

        //Currently only the hero can get mind vision or awareness
        if (c.isAlive() && c == SpacebaseRun.hero) {
            SpacebaseRun.hero.mindVisionEnemies.clear();
            if (c.buff(IntruderAlert.class) != null) {
                for (Mob mob : mobs) {
                    int p = mob.pos;

                    if (!fieldOfView[p]) {
                        SpacebaseRun.hero.mindVisionEnemies.add(mob);
                    }
                    for (int i : PathFinder.NEIGHBOURS9)
                        fieldOfView[p + i] = true;

                }
            } else if (((Hero) c).heroClass == HeroClass.CAPTAIN) {
                for (Mob mob : mobs) {
                    int p = mob.pos;
                    if (distance(c.pos, p) == 2) {

                        if (!fieldOfView[p]) {
                            SpacebaseRun.hero.mindVisionEnemies.add(mob);
                        }
                        for (int i : PathFinder.NEIGHBOURS9)
                            fieldOfView[p + i] = true;
                    }
                }
            }
            if (c.buff(Awareness.class) != null) {
                for (Heap heap : heaps.values()) {
                    int p = heap.pos;
                    for (int i : PathFinder.NEIGHBOURS9)
                        fieldOfView[p + i] = true;
                }
            }
        }

        if (c == SpacebaseRun.hero) {
            if (floorBreakerOn) {
                lightCurrentRoom(c.pos, fieldOfView);
            }
            for (Heap heap : heaps.values())
                if (!heap.seen && fieldOfView[heap.pos])
                    heap.seen = true;
        }

    }

    protected void lightCurrentRoom(int cell, boolean[] fieldOfView) {
    }

    public int distance(int a, int b) {
        int ax = a % width();
        int ay = a / width();
        int bx = b % width();
        int by = b / width();
        return Math.max(Math.abs(ax - bx), Math.abs(ay - by));
    }

    public boolean adjacent(int a, int b) {
        return distance(a, b) == 1;
    }

    //returns true if the input is a valid tile within the level
    public boolean insideMap(int tile) {
        //top and bottom row and beyond
        return !((tile < width || tile >= length - width) ||
                //left and right column
                (tile % width == 0 || tile % width == width - 1));
    }

    public Point cellToPoint(int cell) {
        return new Point(cell % width(), cell / width());
    }

    public int pointToCell(Point p) {
        return p.x + p.y * width();
    }

    public String tileName(int tile) {

        switch (tile) {
            case Terrain.CHASM:
                return Messages.get(Level.class, "chasm_name");
            case Terrain.EMPTY:
            case Terrain.EMPTY_SP:
            case Terrain.EMPTY_DECO:
            case Terrain.HIDDEN_VENT:
                return Messages.get(Level.class, "floor_name");
            case Terrain.STABILIZED_PLASMA:
                return Messages.get(DeepContainmentDeckLevel.class, "stabilised_plating_name");
            case Terrain.BREAKER:
                return Messages.get(Level.class, "breaker_name");
            case Terrain.LIGHTEDVENT:
                return Messages.get(Level.class, "lightedvent_name");
            case Terrain.WATER:
                return Messages.get(Level.class, "water_name");
            case Terrain.WALL:
            case Terrain.WALL_DECO:
            case Terrain.SECRET_DOOR:
                return Messages.get(Level.class, "wall_name");
            case Terrain.DOOR:
                return Messages.get(Level.class, "closed_door_name");
            case Terrain.OPEN_DOOR:
                return Messages.get(Level.class, "open_door_name");
            case Terrain.ENTRANCE:
                return Messages.get(Level.class, "entrace_name");
            case Terrain.EXIT:
                return Messages.get(Level.class, "exit_name");
            case Terrain.EMBERS:
                return Messages.get(Level.class, "embers_name");
            case Terrain.SEALED_DOOR:
            case Terrain.LOCKED_DOOR:
                return Messages.get(Level.class, "locked_door_name");
            case Terrain.PEDESTAL:
                return Messages.get(Level.class, "pedestal_name");
            case Terrain.BARRICADE:
                return Messages.get(Level.class, "barricade_name");
            case Terrain.OFFVENT:
                return Messages.get(Level.class, "off_vent_name");
            case Terrain.LOCKED_EXIT:
                return Messages.get(Level.class, "locked_exit_name");
            case Terrain.UNLOCKED_EXIT:
                return Messages.get(Level.class, "unlocked_exit_name");
            case Terrain.SIGN:
                return Messages.get(Level.class, "sign_name");
            case Terrain.WELL:
                return Messages.get(Level.class, "well_name");
            case Terrain.HEALING_TANK:
                return Messages.get(Level.class, "healing_tank_name");
            case Terrain.REPAIR_BAY:
                return Messages.get(Level.class, "repair_bay_name");
            case Terrain.EMPTY_WELL:
                return Messages.get(Level.class, "empty_well_name");
            case Terrain.STATUE:
            case Terrain.STATUE_SP:
                return Messages.get(Level.class, "statue_name");
            case Terrain.INACTIVE_VENT:
            case Terrain.TRAMPLED_OFFVENT:
                return Messages.get(Level.class, "inactive_vent_name");
            case Terrain.BOOKSHELF:
                return Messages.get(Level.class, "bookshelf_name");
            case Terrain.CRAFTING:
                return Messages.get(Level.class, "crafting_name");
            default:
                return Messages.get(Level.class, "default_name");
        }
    }

    public String tileDesc(int tile) {

        switch (tile) {
            case Terrain.CHASM:
                return Messages.get(Level.class, "chasm_desc");
            case Terrain.STABILIZED_PLASMA:
                return Messages.get(DeepContainmentDeckLevel.class, "stabilised_plating_desc");
            case Terrain.WATER:
                return Messages.get(Level.class, "water_desc");
            case Terrain.ENTRANCE:
                return Messages.get(Level.class, "entrance_desc");
            case Terrain.EXIT:
            case Terrain.UNLOCKED_EXIT:
                return Messages.get(Level.class, "exit_desc");
            case Terrain.EMBERS:
                return Messages.get(Level.class, "embers_desc");
            case Terrain.OFFVENT:
                return Messages.get(Level.class, "off_vent_desc");
            case Terrain.SEALED_DOOR:
                return Messages.get(Level.class, "sealed_door_desc");
            case Terrain.LOCKED_DOOR:
                return Messages.get(Level.class, "locked_door_desc");
            case Terrain.LOCKED_EXIT:
                return Messages.get(Level.class, "locked_exit_desc");
            case Terrain.BARRICADE:
                return Messages.get(Level.class, "barricade_desc");
            case Terrain.SIGN:
                return Messages.get(Level.class, "sign_desc");
            case Terrain.INACTIVE_VENT:
            case Terrain.TRAMPLED_OFFVENT:
                return Messages.get(Level.class, "inactive_vent_desc");
            case Terrain.STATUE:
            case Terrain.STATUE_SP:
                return Messages.get(Level.class, "statue_desc");
            case Terrain.CRAFTING:
                return Messages.get(Level.class, "crafting_desc");
            case Terrain.BREAKER:
                return SpacebaseRun.level.floorBreakerOn
                        ? Messages.get(Level.class, "breaker_desc_on")
                        : Messages.get(Level.class, "breaker_desc_off");
            case Terrain.HEALING_TANK:
                return Messages.get(Level.class, "healing_tank_desc");
            case Terrain.REPAIR_BAY:
                return Messages.get(Level.class, "repair_bay_desc");
            case Terrain.EMPTY_WELL:
                return Messages.get(Level.class, "empty_well_desc");
            default:
                return Messages.get(Level.class, "default_desc");
        }
    }
}
