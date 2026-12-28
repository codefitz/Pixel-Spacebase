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
import com.wafitz.pixelspacebase.Journal;
import com.wafitz.pixelspacebase.actors.mobs.npcs.CrewMember;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.npcs.NPC;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Leonard;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Quartermaster;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Survivor;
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
import com.wafitz.pixelspacebase.levels.painters.Workshop;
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
            width = 20;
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
        buildBay();
        int side = Random.Int(2) == 0 ? -1 : 1;
        int doorX = width / 2 + side * 2;
        int top = Random.IntRange(17, height - 12);
        int left = side < 0 ? doorX - 7 : doorX;
        Room room = new Room();
        room.set(left, top, left + 7, top + 7);
        room.connected.put(new Room(), new Room.Door(doorX, top + 3));
        Workshop.paint(this, room);
        int door = doorX + (top + 3) * width;
        map[door] = Terrain.DOOR;
        map[door - side] = Terrain.EMPTY;
        return true;
    }

    void buildBay() {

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
        // The first five slots retain their original chapter order in older saves.
        static final int QUARTERMASTER = 5, LEONARD = 6;
        static final int[] passengers = new int[7]; // 0 waiting, -1 lost, otherwise pod number
        static final int[] appearances = new int[QUARTERMASTER];
        static int quartermasterDeck, leonardDeck;

        public static boolean leonardAboard() {
            return passengers[LEONARD] > 0;
        }

        public static boolean active() {
            return reservedPod != 0;
        }

        static int slot(Mob npc) {
            if (npc instanceof Quartermaster) return QUARTERMASTER;
            if (npc instanceof Leonard) return LEONARD;
            if (npc instanceof Survivor) {
                for (int i = 0; i < QUARTERMASTER; i++) {
                    if (RegularLevel.survivorDepth(SpacebaseRun.seed, i) == SpacebaseRun.depth) return i;
                }
            }
            return -1;
        }

        public static boolean lost(CrewMember npc) {
            int i = slot(npc);
            if (i < 0 || SpacebaseRun.isRescueSideLevel() || passengers[i] != 0) return false;
            passengers[i] = -1;
            GLog.n(msg("death", label(i)));
            return true;
        }

        public static void reconcile(Level level, int arrival) {
            if (!(level instanceof RegularLevel) || SpacebaseRun.isRescueSideLevel()) return;
            int depth = SpacebaseRun.depth;
            boolean survivor = false, quartermaster = false;
            for (Mob npc : level.mobs.toArray(new Mob[0])) {
                int i = slot(npc);
                if (i < 0) continue;
                if (i == LEONARD) leonardDeck = depth;
                else if (i == QUARTERMASTER) {
                    quartermasterDeck = depth;
                    quartermaster = true;
                } else survivor = true;
                if (passengers[i] != 0) level.mobs.remove(npc);
            }
            if (!active()) return;
            RegularLevel deck = (RegularLevel) level;
            if (!survivor) {
                for (int i = 0; i < QUARTERMASTER; i++) {
                    if (passengers[i] == 0 && depth == RegularLevel.survivorDepth(SpacebaseRun.seed, i)) {
                        deck.placeMissingCrew(new Survivor(), arrival);
                    }
                }
            }
            // Older versions removed the Quartermaster when the reward was collected.
            if (!quartermaster && quartermasterDeck == 0 && depth == 7
                    && passengers[QUARTERMASTER] == 0 && Quartermaster.Quest.rewardClaimed()) {
                deck.placeMissingCrew(new Quartermaster(), arrival);
            }
        }

        static int count(int pod) {
            int count = 0;
            for (int seat : passengers) if (seat == pod) count++;
            return count;
        }

        public static final class Launch {
            private final int[] survivors = appearances.clone();

            public int appearance(int slot) {
                return survivors[slot];
            }

            public final int hatch, rescued, companionPods;
            public final boolean cat;
            public final Badges.Badge badge;

            Launch(int hatch, boolean cat) {
                this.hatch = hatch;
                this.cat = cat;
                rescued = saved();
                int pods = 0;
                for (int i = 1; i <= PODS.length; i++) {
                    if (occupied(i)) pods++;
                }
                companionPods = pods;
                if (allRescued()) {
                    badge = cat ? Badges.Badge.NO_ONE_LEFT_BEHIND : Badges.Badge.ALL_HANDS;
                } else {
                    badge = cat ? Badges.Badge.NINE_LIVES : Badges.Badge.FIRST_FOOTPRINTS;
                }
            }

            public boolean allRescued() {
                return rescued == passengers.length;
            }
        }

        private static Launch launch;

        public static Launch launch() {
            return launch;
        }

        static boolean confirmLaunch(int hatch, boolean cat) {
            if (launch != null || hatch < 1 || hatch > PODS.length || occupied(hatch)) return false;
            launch = new Launch(hatch, cat);
            return true;
        }

        static int saved() {
            return passengers.length - count(0) - count(-1);
        }

        static int transfer(int i, PortableMaker maker) {
            if (!paired || maker == null || passengers[i] != 0) return 0;
            return board(i, maker);
        }

        // Until the hero chooses a hatch, leave the last pod available.
        private static int heroPod() {
            return active() ? reservedPod : PODS.length;
        }

        private static int board(int i, PortableMaker maker) {
            // Fill empty pods first, then the second seats. Keep the hero's pod free.
            for (int seats = 0; seats < 2; seats++) {
                for (int pod = 1; pod <= PODS.length; pod++) {
                    if (pod != heroPod() && count(pod) == seats) {
                        if (maker != null && !maker.spendRescueCharge()) return 0;
                        passengers[i] = pod;
                        return pod;
                    }
                }
            }
            return 0;
        }

        static String label(int i) {
            if (i == LEONARD) return "Leonard";
            if (i == QUARTERMASTER) return Messages.capitalize(Messages.get(Quartermaster.class, "name"));
            return msg("crew", RegularLevel.survivorDepth(SpacebaseRun.seed, i));
        }

        static String msg(String key, Object... args) {
            return Messages.get(LastLevel.class, key, args);
        }

        public static void showRoster() {
            StringBuilder text = new StringBuilder(msg("progress", saved(), passengers.length, reservedPod));
            for (int i = 0; i < passengers.length; i++) {
                int pod = passengers[i];
                text.append("\n").append(label(i)).append(" - ");
                if (pod > 0) text.append(msg("pod", pod));
                else if (pod < 0) text.append(msg("lost"));
                else if (i < QUARTERMASTER) text.append(msg("waiting"));
                else {
                    int depth = i == LEONARD ? leonardDeck : quartermasterDeck;
                    text.append(depth > 0 ? msg("deck", depth) : msg(i == LEONARD ? "engineering" : "security"));
                }
            }
            if (!paired) text.append("\n").append(msg("link_first"));
            if (SpacebaseRun.depth == 26 && !SpacebaseRun.isRescueSideLevel()) {
                GameScene.show(new WndMessage(text.toString()));
                return;
            }
            GameScene.show(new WndOptions(msg("mission"), text.toString(), msg("back_bay"), msg("stay")) {
                @Override protected void onSelect(int index) {
                    if (index == 0) PortableMaker.returnToBay();
                }
            });
        }

        static double survivalChance(int depth) {
            // The current deck was crossed in play. Deck 26 is the safe bay.
            return Math.pow(0.9, Math.max(0, 25 - depth));
        }

        private static void depart(NPC npc, int i) {
            if (npc instanceof Survivor) appearances[i] = ((Survivor) npc).appearance();
            if (i == LEONARD) Leonard.Quest.evacuate();
            if (i == QUARTERMASTER) Journal.remove(Journal.Feature.GUNSMITH);
        }

        public static void reachedExit(CrewMember npc) {
            int i = slot(npc);
            if (i < 0 || passengers[i] != 0 || SpacebaseRun.isRescueSideLevel()) return;
            if (Random.Float() < survivalChance(SpacebaseRun.depth)) {
                int pod = board(i, null);
                GLog.p(msg("arrived", label(i), pod, saved(), passengers.length));
            } else {
                lost(npc);
            }
            npc.destroy();
            npc.sprite.killAndErase();
        }

        public static boolean offer(NPC npc) {
            if (Statistics.deepestFloor < 26) return false;
            if (!(npc instanceof CrewMember) || SpacebaseRun.isRescueSideLevel()) return false;
            CrewMember crew = (CrewMember) npc;
            int i = slot(npc);
            if (i < 0 || passengers[i] != 0) return false;
            if (crew.isRunning() && !paired) {
                GLog.i(msg("running", label(i)));
                return true;
            }
            String text = paired ? msg("cost") : msg("risk", Math.max(0, 25 - SpacebaseRun.depth));
            if (i >= QUARTERMASTER && !crew.isRunning()) text += " " + msg("quest_warning");
            String[] choices = crew.isRunning() ? new String[]{msg("send"), msg("later")}
                    : new String[]{msg(paired ? "send" : "run"), msg("talk"), msg("later")};
            GameScene.show(new WndOptions(label(i), text, choices) {
                @Override protected void onSelect(int index) {
                    if (!SpacebaseRun.level.mobs.contains(npc) || !npc.isAlive()) return;
                    if (index == 1 && !crew.isRunning()) npc.interact();
                    if (index != 0) return;
                    if (!paired) {
                        depart(npc, i);
                        crew.runToExit();
                        GLog.i(msg("running", label(i)));
                        return;
                    }
                    PortableMaker maker = SpacebaseRun.hero.belongings.getItem(PortableMaker.class);
                    int pod = transfer(i, maker);
                    if (pod == 0) {
                        GameScene.show(new WndMessage(msg(maker == null ? "missing" : !paired ? "link_first" : "empty")));
                        return;
                    }
                    depart(npc, i);
                    CellEmitter.get(npc.pos).burst(Speck.factory(Speck.LIGHT), 6);
                    Sample.INSTANCE.play(Assets.SND_BEACON);
                    npc.destroy();
                    npc.sprite.killAndErase();
                    String result = msg("sent", pod, saved(), passengers.length);
                    if (saved() == passengers.length) result += " " + msg("ready");
                    GameScene.show(new WndOptions(label(i), result,
                            msg("back_bay"), msg("stay")) {
                        @Override protected void onSelect(int choice) {
                            if (choice == 0) PortableMaker.returnToBay();
                        }
                    });
                }
            });
            return true;
        }

        public static void reset() {
            quartermasterDeck = leonardDeck = 0;
            launch = null;
            paired = false;
            reservedPod = 0;
            Arrays.fill(passengers, 0);
            Arrays.fill(appearances, 0);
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
            return pod > 0 && count(pod) > 0;
        }

        public static void storeInBundle(Bundle quests) {
            quests.put("quartermasterDeck", quartermasterDeck);
            quests.put("leonardDeck", leonardDeck);
            quests.put("receiverPaired", paired);
            quests.put("reservedPod", reservedPod);
            quests.put("podPassengers", passengers);
            quests.put("podAppearances", appearances);
        }

        public static void restoreFromBundle(Bundle quests) {
            reset();
            paired = quests.getBoolean("receiverPaired");
            int reserved = quests.getInt("reservedPod");
            quartermasterDeck = quests.getInt("quartermasterDeck");
            leonardDeck = quests.getInt("leonardDeck");
            if (reserved >= 1 && reserved <= PODS.length) reservedPod = reserved;
            int[] saved = quests.getIntArray("podPassengers");
            if (saved == null) return;
            int[] looks = quests.contains("podAppearances") ? quests.getIntArray("podAppearances") : null;
            if (looks != null && looks.length == appearances.length) {
                System.arraycopy(looks, 0, appearances, 0, appearances.length);
            }
            for (int i = 0; i < Math.min(saved.length, passengers.length); i++) {
                int pod = saved[i];
                if (pod == -1 || (pod > 0 && pod <= PODS.length && pod != heroPod()
                        && count(pod) < (saved.length == 5 ? 1 : 2))) {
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
            super.create();
            updateColour();
            return this;
        }

        private void updateColour() {
            resetColor();
            if (Rescue.occupied(number())) hardlight(0xffaa55);
            else if (number() > 0 && number() == Rescue.reservedPod) hardlight(0x66ccff);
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
            String text = Rescue.msg("occupied", number);
            for (int i = 0; i < Rescue.passengers.length; i++) {
                if (Rescue.passengers[i] == number) text += "\n" + Rescue.label(i);
            }
            GameScene.show(new WndMessage(text));
            return;
        }
        String text = Rescue.msg(StationCat.escapesWithHero() ? "launch_cat" : "launch")
                + "\n" + Rescue.msg("departure", Rescue.saved(), Rescue.count(0), Rescue.count(-1));
        GameScene.show(new WndOptions(Rescue.msg("pod", number), text,
                Rescue.msg("leave"), Rescue.msg(Rescue.active() ? "reserve" : "start"), Rescue.msg("stay")) {
            @Override
            protected void onSelect(int index) {
                if (index == 1) {
                    Rescue.reservedPod = number;
                    for (CustomTileVisual visual : customTiles) {
                        if (visual instanceof BayTile) {
                            ((BayTile) visual).updateColour();
                        }
                    }
                    Rescue.showRoster();
                    return;
                }
                if (index != 0 || !Rescue.confirmLaunch(number, StationCat.escapesWithHero())) return;
                Badges.validateVictory();
                Badges.validateEnding(Rescue.launch().badge);
                EscapePodScene.launch(LastLevel.class);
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
