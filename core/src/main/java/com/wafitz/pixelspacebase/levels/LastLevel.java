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
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.items.equippablemodules.PortableMaker;
import com.watabou.noosa.audio.Sample;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.mobs.npcs.StationCat;
import com.wafitz.pixelspacebase.items.EscapePodOverride;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.levels.painters.Painter;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.EscapePodScene;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.noosa.Group;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.Arrays;

public class LastLevel extends Level {

    {
        color1 = 0x801500;
        color2 = 0xa68521;

        viewDistance = 8;
    }

    // Clockwise from the upper left. Each nose extends one cell beyond its hatch.
    private static final int[][] PODS = {
            {-2, -4, 0, -1}, {2, -4, 0, -1},
            {4, -2, 1, 0}, {4, 2, 1, 0},
            {-4, 2, -1, 0}, {-4, -2, -1, 0}
    };

    @Override
    protected void setupSize() {
        if (width == 0 || height == 0) {
            width = 16;
            height = 64;
        }
        length = width * height;
    }

    @Override
    public String tilesTex() {
        return Assets.TILES_CONTAINMENT_DECK;
    }

    @Override
    public String waterTex() {
        return Assets.WATER_CONTAINMENT_DECK;
    }

    @Override
    public void create() {
        super.create();
        for (int i = 0; i < length(); i++) {
            int flags = Terrain.flags[map[i]];
            if ((flags & Terrain.PIT) != 0) {
                passable[i] = avoid[i] = false;
                solid[i] = true;
            }
        }
    }

    @Override
    protected boolean needsDoorlessRoom() {
        return false;
    }

    @Override
    protected boolean build() {

        Arrays.fill(map, Terrain.CHASM);

        int mid = width / 2;

        Painter.fill(this, 0, height - 1, width, 1, Terrain.WALL);
        Painter.fill(this, mid - 1, 10, 3, (height - 11), Terrain.EMPTY);
        Painter.fill(this, mid - 2, height - 3, 5, 1, Terrain.EMPTY);
        Painter.fill(this, mid - 3, height - 2, 7, 1, Terrain.EMPTY);

        Painter.fill(this, mid - 2, 9, 5, 7, Terrain.EMPTY);
        Painter.fill(this, mid - 3, 10, 7, 5, Terrain.EMPTY);

        // The entire span is vented, even where the hull is still intact.
        for (int y = 16; y < height - 3; y++) {
            int center = y * width + mid;
            map[center - 2] = map[center + 2] = Terrain.WALL;
            for (int cell = center - 1; cell <= center + 1; cell++) {
                setVacuum(cell);
            }
        }

        // Stagger the breaches and tear away part of the deck beneath each one.
        // Keep the centre lane intact from landing to landing.
        for (int side : new int[]{-1, 1}) {
            for (int y = 18 + Random.Int(5); y < height - 6; y += Random.IntRange(6, 10)) {
                int gap = Random.IntRange(1, 4);
                Painter.fill(this, mid + 2 * side, y, 1, gap, Terrain.CHASM);
                if (gap > 1) {
                    Painter.fill(this, mid + side, y + 1, 1, gap - 1, Terrain.CHASM);
                }
            }
        }

        entrance = (height - 2) * width() + mid;
        map[entrance] = Terrain.ENTRANCE;

        exit = 12 * width() + mid;
        installBay();

        feeling = Feeling.NONE;
        viewDistance = 8;

        return true;
    }

    @Override
    protected void decorate() {
        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.EMPTY && Random.Int(10) == 0) {
                map[i] = Terrain.EMPTY_DECO;
            }
        }
    }

    @Override
    protected void createMobs() {
    }

    public Actor respawner() {
        return null;
    }

    @Override
    protected void createItems() {
        // Boarding is handled at the hatches.
    }

    private void installBay() {
        // Keep the old arrival cell walkable for travel and existing saves.
        map[exit] = Terrain.PEDESTAL;
        addTile(exit, 0);
        for (int i = 0; i < PODS.length; i++) {
            int[] pod = PODS[i];
            int hatch = exit + pod[0] + pod[1] * width();
            int nose = hatch + pod[2] + pod[3] * width();
            map[hatch] = map[nose] = Terrain.STATUE;
            addTile(hatch, i + 1);
            addTile(nose, PODS.length + i + 1);
        }
    }

    private void addTile(int cell, int frame) {
        BayTile tile = new BayTile(frame);
        tile.pos(cell % width(), cell / width());
        customTiles.add(tile);
    }

    public static class Rescue {
        static boolean paired;
        // A mission starts when the hero reserves a pod. Zero means no reservation.
        static int reservedPod;
        // One entry per chapter. Zero is unresolved, -1 is lost, 1–6 is the assigned pod.
        static final int[] passengers = new int[5];

        public static void reset() {
            paired = false;
            reservedPod = 0;
            Arrays.fill(passengers, 0);
        }

        public static boolean isPaired() {
            return paired;
        }

        static boolean pair(PortableMaker tunneler) {
            if (paired || tunneler == null) return false;
            tunneler.clearMarker();
            paired = true;
            return true;
        }

        static boolean occupied(int pod) {
            for (int passenger : passengers) {
                if (pod > 0 && passenger == pod) return true;
            }
            return false;
        }

        public static void storeInBundle(Bundle quests) {
            quests.put("receiverPaired", paired);
            quests.put("reservedPod", reservedPod);
            quests.put("podPassengers", passengers);
        }

        public static void restoreFromBundle(Bundle quests) {
            reset();
            paired = quests.getBoolean("receiverPaired");
            int reserved = quests.getInt("reservedPod");
            if (reserved < 1 || reserved > PODS.length) return;
            reservedPod = reserved;
            int[] saved = quests.getIntArray("podPassengers");
            if (saved == null) return;
            for (int i = 0; i < Math.min(saved.length, passengers.length); i++) {
                int pod = saved[i];
                if (pod >= -1 && pod <= PODS.length && pod != reserved && !occupied(pod)) {
                    passengers[i] = pod;
                }
            }
        }
    }

    public static class BayTile extends CustomTileVisual {
        public BayTile() { } // Restored by Bundle.

        private BayTile(int frame) {
            ofsX = frame;
        }

        int number() {
            return ofsX > PODS.length ? ofsX - PODS.length : ofsX;
        }

        @Override
        public CustomTileVisual create() {
            tx = Assets.ESCAPE_BAY;
            name = Messages.get(LastLevel.class, number() == 0 ? "receiver" : "pod", number());
            return super.create();
        }

        @Override
        public String desc() {
            return Messages.get(LastLevel.class, number() != 0 ? "pod_desc" : Rescue.paired ? "paired" : "offline");
        }
    }

    private BayTile tileAt(int cell) {
        for (CustomTileVisual tile : customTiles) {
            if (tile instanceof BayTile && tile.tileX + tile.tileY * width() == cell) return (BayTile) tile;
        }
        return null;
    }

    public int operationTarget(int cell) {
        BayTile tile = tileAt(cell);
        if (tile == null) return -1;
        if (tile.number() == 0) return exit;
        int[] pod = PODS[tile.number() - 1];
        return exit + pod[0] + pod[1] * width();
    }

    public void operate(int cell) {
        BayTile tile = tileAt(cell);
        if (tile == null) return;
        int number = tile.number();
        if (number == 0) {
            if (Rescue.paired || SpacebaseRun.hero.belongings.getItem(PortableMaker.class) == null) {
                GameScene.show(new WndMessage(tile.desc()));
                return;
            }
            GameScene.show(new WndOptions(Messages.get(LastLevel.class, "receiver"),
                    Messages.get(LastLevel.class, "pair_desc"),
                    Messages.get(LastLevel.class, "pair"), Messages.get(LastLevel.class, "cancel")) {
                @Override
                protected void onSelect(int index) {
                    if (index != 0 || !Rescue.pair(SpacebaseRun.hero.belongings.getItem(PortableMaker.class))) return;
                    CellEmitter.get(exit).burst(Speck.factory(Speck.LIGHT), 6);
                    SpacebaseRun.hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
                    Sample.INSTANCE.play(Assets.SND_BEACON);
                    GameScene.show(new WndMessage(tile.desc()));
                }
            });
            return;
        }
        if (Rescue.occupied(number)) {
            GameScene.show(new WndMessage(Messages.get(LastLevel.class, "occupied", number)));
            return;
        }
        GameScene.show(new WndOptions(Messages.get(LastLevel.class, "pod", number),
                Messages.get(LastLevel.class, StationCat.isCarried() ? "launch_cat" : "launch"),
                Messages.get(LastLevel.class, "leave"), Messages.get(LastLevel.class, "stay")) {
            @Override
            protected void onSelect(int index) {
                if (index != 0) return;
                Badges.validateVictory();
                EscapePodScene.launch(StationCat.isCarried() ? EscapePodOverride.CatRescue.class : LastLevel.class);
            }
        });
    }

    @Override
    public int randomRespawnCell() {
        int cell = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
        while (!passable[cell]) {
            cell = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
        }
        return cell;
    }

    @Override
    public String tileName(int tile) {
        switch (tile) {
            case Terrain.WATER:
                return Messages.get(LastLevel.class, "water_name");
            case Terrain.LIGHTEDVENT:
                return Messages.get(DeepContainmentDeckLevel.class, "lightedvent_name");
            case Terrain.OFFVENT:
                return Messages.get(DeepContainmentDeckLevel.class, "off_vent_name");
            case Terrain.STATUE:
            case Terrain.STATUE_SP:
                return Messages.get(LastLevel.class, "statue_name");
            case Terrain.PEDESTAL:
                return Messages.get(LastLevel.class, "pedestal_name");
            default:
                return super.tileName(tile);
        }
    }

    @Override
    public String tileDesc(int tile) {
        switch (tile) {
            case Terrain.WATER:
                return Messages.get(LastLevel.class, "water_desc");
            case Terrain.STATUE:
            case Terrain.STATUE_SP:
                return Messages.get(LastLevel.class, "statue_desc");
            case Terrain.PEDESTAL:
                return Messages.get(LastLevel.class, "pedestal_desc");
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

    private boolean removeUnclaimedOverride() {
        if (Statistics.amuletObtained || Statistics.rescueCradleDepths != 0 || tileAt(exit) != null) return false;
        Heap heap = heaps.get(exit);
        if (heap == null) return false;
        for (Item item : heap.items) {
            if (item instanceof EscapePodOverride) {
                heap.items.remove(item);
                if (heap.items.isEmpty()) heaps.remove(exit);
                return true;
            }
        }
        return false;
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        // Only convert the original unclaimed pedestal. A picked-up override can
        // be dropped again, so the heap alone isn't proof of an untouched run.
        if (removeUnclaimedOverride()) {
            for (int i = 0; i < length(); i++) {
                if (map[i] == Terrain.STATUE_SP) map[i] = Terrain.EMPTY;
            }
            installBay();
            buildFlagMaps();
            cleanWalls();
        }
        for (int i = 0; i < length(); i++) {
            // Remove the old platform pools while preserving player-created rinse puddles.
            if (map[i] == Terrain.WATER && !isRinseWaterCell(i)) {
                map[i] = Terrain.EMPTY;
                water[i] = false;
            }
            int flags = Terrain.flags[map[i]];
            if ((flags & Terrain.PIT) != 0) {
                passable[i] = avoid[i] = false;
                solid[i] = true;
            }
        }
    }
}
