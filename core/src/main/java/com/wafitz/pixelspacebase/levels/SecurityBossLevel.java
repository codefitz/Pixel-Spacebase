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
import com.wafitz.pixelspacebase.Bones;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.Blob;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.mobs.CaptainBoss;
import com.wafitz.pixelspacebase.actors.mobs.MaskedPrisoner;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.npcs.NPC;
import com.wafitz.pixelspacebase.actors.mobs.npcs.StationCat;
import com.wafitz.pixelspacebase.actors.mobs.npcs.YInterlude;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.effects.particles.ElmoParticle;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.blasters.MissileBlaster;
import com.wafitz.pixelspacebase.items.weapon.missiles.MissileWeapon;
import com.wafitz.pixelspacebase.levels.painters.MazePainter;
import com.wafitz.pixelspacebase.levels.vents.SpearVent;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.mines.Mine;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.wafitz.pixelspacebase.ui.HealthIndicator;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

import static com.wafitz.pixelspacebase.levels.DetentionBlock.*;

public class SecurityBossLevel extends Level {

    private static final int ALL_Y_MAZE_INTERLUDES_FOUND = 0x7;
    private static final int BOSS_DAMAGE_CAP = 20;
    private static final int MIN_RANGED_USES = 3;

    {
        color1 = 0x6a723d;
        color2 = 0x88924c;
    }

    private enum State {
        START,
        FIGHT_START,
        MAZE, // Existing saves only
        PURSUIT,
        FIGHT_ARENA,
        REPAIR,
        WON
    }

    private State state;
    private boolean detention, announced;
    boolean appealed;
    private PrisonLockers lockers;
    private int[] prison;
    private boolean[] explored;
    private final ArrayList<Heap> prisonHeaps = new ArrayList<>();
    private MaskedPrisoner maskedPrisoner;
    private int yMazeFound;
    private boolean yBalanceApplied;

    // Loose arena drops are returned to the prison on victory.
    private final ArrayList<Item> storedItems = new ArrayList<>();

    @Override
    public String tilesTex() {
        return state == State.FIGHT_ARENA ? Assets.TILES_SECURITY_ARENA : Assets.TILES_SECURITY_BLOCK;
    }

    @Override
    public String waterTex() {
        return Assets.WATER_SECURITY_BLOCK;
    }

    private static final String STATE = "state";
    private static final String MASKED_PRISONER = "masked_prisoner";
    private static final String Y_MAZE_FOUND = "yMazeFound";
    private static final String Y_BALANCE_APPLIED = "yBalanceApplied";
    private static final String STORED_ITEMS = "storeditems";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(STATE, state);
        bundle.put("detention", detention);
        bundle.put("appealed", appealed);
        bundle.put("announced", announced);
        bundle.put("lockers", lockers);
        if (prison != null) {
            bundle.put("prison", prison);
            bundle.put("explored", explored);
            bundle.put("prisonHeaps", prisonHeaps);
        }
        bundle.put(MASKED_PRISONER, maskedPrisoner);
        bundle.put(Y_MAZE_FOUND, yMazeFound);
        bundle.put(Y_BALANCE_APPLIED, yBalanceApplied);
        bundle.put(STORED_ITEMS, storedItems);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        state = bundle.getEnum(STATE, State.class);
        detention = bundle.getBoolean("detention");
        appealed = bundle.getBoolean("appealed");
        announced = bundle.getBoolean("announced");
        lockers = (PrisonLockers) bundle.get("lockers");
        if (bundle.contains("prison")) {
            prison = bundle.getIntArray("prison");
            explored = bundle.getBooleanArray("explored");
            for (Bundlable heap : bundle.getCollection("prisonHeaps")) prisonHeaps.add((Heap) heap);
        }
        yMazeFound = bundle.getInt(Y_MAZE_FOUND);
        yBalanceApplied = bundle.getBoolean(Y_BALANCE_APPLIED);

        //in some states the masked prisoner won't be in the world, in others he will be.
        if (state == State.START || state == State.MAZE || state == State.PURSUIT) {
            maskedPrisoner = (MaskedPrisoner) bundle.get(MASKED_PRISONER);
        } else {
            for (Mob mob : mobs) {
                if (mob instanceof MaskedPrisoner) {
                    maskedPrisoner = (MaskedPrisoner) mob;
                    break;
                }
            }
        }

        for (Bundlable item : bundle.getCollection(STORED_ITEMS)) {
            storedItems.add((Item) item);
        }

        removeLegacyArenaOverlays();
    }

    @Override
    protected boolean build() {

        detention = true;
        map = layout();

        state = State.START;
        yMazeFound = 0;
        entrance = CELL;
        exit = 0;

        resetVents();

        return true;
    }

    @Override
    protected void decorate() {
        //do nothing, all decorations are hard-coded.
    }

    @Override
    protected void createMobs() {
        if (detention) {
            if (state != State.START || maskedPrisoner != null) return;
            for (NPC npc : occupants()) mobs.add(npc);
        }
        maskedPrisoner = Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_2) || SpacebaseRun.hero.heroClass == HeroClass.CAPTAIN
                ? new MaskedPrisoner() : new CaptainBoss();
    }

    public boolean isCaptainFight() {
        return maskedPrisoner instanceof CaptainBoss;
    }

    public Actor respawner() {
        return null;
    }

    @Override
    protected void createItems() {
        Item item = Bones.get();
        if (item != null) {
            drop(item, randomRespawnCell()).type = Heap.Type.REMAINS;
        }
    }

    public void arrive() {
        if (!detention || isDoorlessRoomCell(SpacebaseRun.hero.pos)) return;
        // An ascent from deck 11 can reach a rescued boss deck before the pad is repaired.
        if (state == State.REPAIR && SpacebaseRun.hero.pos == 0) SpacebaseRun.hero.pos = PAD;
        if (lockers != null || state != State.START) return;
        Hero hero = SpacebaseRun.hero;
        hero.pos = CELL;
        entrance = 0; // No backtracking from custody.
        hero.belongings.ironKeys[SpacebaseRun.depth] = 0;
        lockers = new PrisonLockers();
        lockers.confiscate(hero);
        seal();
    }

    public void announce() {
        if (lockers == null || announced) return;
        announced = true;
        Sample.INSTANCE.play(Assets.SND_ALERT);
        GameScene.show(new WndMessage(text("arrest")));
    }

    void release(boolean accepted) {
        if (state != State.START || map[CELL_DOOR] != Terrain.LOCKED_DOOR) return;
        if (accepted) {
            set(CELL_DOOR, Terrain.OPEN_DOOR);
            Guard guard = new Guard();
            guard.pos = CELL_DOOR - 64;
            guard.provokeByHero();
            GameScene.add(guard);
            GLog.w(text("guard"));
            Sample.INSTANCE.play(Assets.SND_UNLOCK);
        } else {
            for (int door : DOORS) {
                set(door, Terrain.EMBERS);
                CellEmitter.get(door).burst(ElmoParticle.FACTORY, 8);
            }
            Sample.INSTANCE.play(Assets.SND_BLAST);
            GLog.w(text("breach"));
            progress();
        }
        revealPrison();
        GameScene.updateMap();
        SpacebaseRun.observe();
        GameScene.show(new WndMessage(text(accepted ? "released" : "breach") + "\n\n" + directory()));
    }

    String directory() {
        if (state == State.WON) return text("closed");
        if (state == State.REPAIR) return text("return");
        if (state == State.PURSUIT) return text("pursuit");
        return text("directory") + "\n\n" + text(prisonFight() ? "cover" : "warning");
    }

    private void revealPrison() {
        // Only the security blueprint is on file. Keep exterior rescue chambers hidden.
        int[] plan = layout();
        for (int i = 0; i < plan.length; i++) {
            if (plan[i] != Terrain.WALL) mapped[i] = true;
        }
    }

    public boolean reusableKey() { return detention; }

    public void doorOpened(int cell) {
        if (detention && state == State.START && cell == BOSS_DOOR) progress();
    }

    public boolean prisonFight() { return detention && state == State.FIGHT_START; }

    public void step(int cell) {
        if (!detention || state == State.FIGHT_ARENA || lockers == null) return;
        if (state == State.START && map[BOSS_DOOR] != Terrain.LOCKED_DOOR) progress();
        if ((cell == GEAR && lockers.hasGear()) || (cell == PACK && lockers.hasPack())) {
            lockers.recover(SpacebaseRun.hero, cell == GEAR);
            set(cell, Terrain.EMPTY_SP);
            GameScene.updateMap(cell);
            Sample.INSTANCE.play(Assets.SND_UNLOCK);
            GLog.h(text(cell == GEAR ? "gear" : "pack"));
        }
    }

    public void useTransporter(int cell) {
        if (!detention || cell != PAD || state == State.FIGHT_ARENA || state == State.WON) return;
        if (state == State.PURSUIT || state == State.REPAIR) {
            boolean repair = state == State.REPAIR;
            GameScene.show(new WndOptions(text("pad"), text(repair ? "repair" : "coordinates"),
                    text(repair ? "fix" : "follow"), text("wait")) {
                @Override protected void onSelect(int index) {
                    if (index != 0) return;
                    if (repair) {
                        state = State.WON;
                        exit = PAD;
                        Sample.INSTANCE.play(Assets.SND_UNLOCK);
                        GLog.h(text("fixed"));
                    } else progress();
                }
            });
        } else GLog.w(tileDesc(Terrain.EXIT));
    }

    public void reclaimProperty() {
        if (lockers == null) return;
        if (lockers.hasGear()) lockers.recover(SpacebaseRun.hero, true);
        if (lockers.hasPack()) lockers.recover(SpacebaseRun.hero, false);
    }

    private void escape() {
        state = State.PURSUIT;
        Actor.remove(maskedPrisoner);
        mobs.remove(maskedPrisoner);
        HealthIndicator.instance.target(null);
        maskedPrisoner.sprite.killAndErase();
        maskedPrisoner.pos = PAD;
        CellEmitter.get(PAD).burst(Speck.factory(Speck.WOOL), 16);
        Sample.INSTANCE.play(Assets.SND_TELEPORT);
        GLog.h(text("pursuit"));
        SpacebaseRun.hero.interrupt();
        GameScene.show(new WndMessage(text("pursuit")));
    }

    private void leavePrison() {
        prison = map;
        explored = visited;
        for (Heap heap : heaps.values()) {
            prisonHeaps.add(heap);
            heaps.remove(heap.pos);
            if (heap.sprite != null) heap.sprite.kill();
            heap.sprite = null;
        }
        Sample.INSTANCE.play(Assets.SND_TELEPORT);
    }

    private void returnToPrison() {
        Hero hero = SpacebaseRun.hero;
        hero.interrupt();
        hero.pos = PAD + 32;
        hero.sprite.interruptMotion();
        hero.sprite.place(hero.pos);
        maskedPrisoner.pos = PAD - 32;
        maskedPrisoner.sprite.place(maskedPrisoner.pos);
        clearEntities(null);
        state = State.REPAIR;
        for (int door : DOORS) prison[door] = Terrain.OPEN_DOOR;
        prison[CELL] = Terrain.ENTRANCE;
        prison[GEAR] = prison[PACK] = Terrain.EMPTY_SP;
        changeMap(prison);
        // The destination stays disabled until the player repairs the route.
        exit = 0;
        visited = explored;
        revealPrison();
        prison = null;
        explored = null;
        for (Heap heap : prisonHeaps) {
            heaps.put(heap.pos, heap);
            GameScene.add(heap);
        }
        prisonHeaps.clear();
        for (NPC npc : occupants()) GameScene.add(npc);
        reclaimProperty();
        maskedPrisoner.die(hero);
        for (Item item : storedItems) drop(item, PAD + 1);
        storedItems.clear();
        if (!Statistics.yGone()) summonYInterlude();
        SpacebaseRun.observe();
        Sample.INSTANCE.play(Assets.SND_TELEPORT);
        if (!SpacebaseRun.isRescueSideLevel()) GameScene.show(new WndMessage(text("return")));
    }

    private int randomSecurityCell() {
        int pos = 1 + 8 * 32; //initial position at top-left room

        //randomly assign a room.
        pos += Random.Int(4) * (4 * 32); //one of the 4 rows
        pos += Random.Int(2) * 6; // one of the 2 columns

        //and then a certain tile in that room.
        pos += Random.Int(3) + Random.Int(3) * 32;

        return pos;
    }

    @Override public int rescueBossLandingCell() {
        if (detention && state == State.START) return CELL;
        int cell = 5 + 27 * width();
        return passable[cell] ? cell : super.rescueBossLandingCell();
    }

    @Override
    public void press(int cell, Char ch) {

        super.press(cell, ch);

        if (!detention && ch == SpacebaseRun.hero) {
            //hero enters masked prisoner's chamber
            if (state == State.START
                    && new Room().set(2, 25, 8, 32).inside(cellToPoint(cell))) {
                progress();
            }

            //hero finishes the maze
            else if (state == State.MAZE
                    && new Room().set(4, 0, 7, 4).inside(cellToPoint(cell))) {
                progress();
            }
        }
    }

    @Override
    public int randomRespawnCell() {
        if (detention) {
            if (state != State.START || lockers != null) return super.randomRespawnCell();
            return CELL - 1;
        }
        return 5 + 2 * 32 + PathFinder.NEIGHBOURS8[Random.Int(8)]; //random cell adjacent to the entrance.
    }

    @Override
    public String tileName(int tile) {
        if (detention && tile == Terrain.PEDESTAL) return text("locker");
        if (detention && tile == Terrain.EXIT && state != State.WON) return text("pad");
        switch (tile) {
            case Terrain.WATER:
                return Messages.get(SecurityBlockLevel.class, "water_name");
            default:
                return super.tileName(tile);
        }
    }

    @Override
    public String tileDesc(int tile) {
        if (detention && tile == Terrain.PEDESTAL) return text("locker_desc");
        if (detention && tile == Terrain.EXIT && state != State.WON) {
            if (state == State.REPAIR) return text("repair");
            if (state == State.PURSUIT) return text("coordinates");
            return text(prisonFight() ? "fighting" : "lockdown");
        }
        switch (tile) {
            case Terrain.EMPTY_DECO:
                return Messages.get(SecurityBlockLevel.class, "empty_deco_desc");
            case Terrain.BOOKSHELF:
                return Messages.get(SecurityBlockLevel.class, "bookshelf_desc");
            default:
                return super.tileDesc(tile);
        }
    }

    private void resetVents() {
        vents.clear();

        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.INACTIVE_VENT) {
                Vent t = new SpearVent().reveal();
                t.active = false;
                setVent(t, i);
                map[i] = Terrain.INACTIVE_VENT;
            }
        }
    }

    private void changeMap(int[] map) {
        this.map = map.clone();
        buildFlagMaps();
        cleanWalls();
        removeLegacyArenaOverlays();

        exit = entrance = 0;
        for (int i = 0; i < length(); i++)
            if (map[i] == Terrain.ENTRANCE)
                entrance = i;
            else if (map[i] == Terrain.EXIT)
                exit = i;

        visited = new boolean[length()];
        mapped = new boolean[length()];
        for (Blob blob : blobs.values()) {
            blob.fullyClear();
        }
        addVisuals(); //this also resets existing visuals
        resetVents();


        GameScene.resetMap();
        if (PixelSpacebase.scene() instanceof GameScene) {
            ((GameScene) PixelSpacebase.scene()).resetCustomTiles();
        }
        SpacebaseRun.observe();
    }

    private void removeLegacyArenaOverlays() {
        ArrayList<CustomTileVisual> toRemove = new ArrayList<>();
        for (CustomTileVisual visual : customTiles) {
            if (visual instanceof AlienPlanetSurface) {
                toRemove.add(visual);
            }
        }
        customTiles.removeAll(toRemove);
    }

    private void clearEntities(Room safeArea) {
        if (StationCat.retreatFrom(this)) {
            GLog.i(Messages.get(StationCat.class, "retreat"));
        }
        for (Heap heap : heaps.values()) {
            if (safeArea == null || !safeArea.inside(cellToPoint(heap.pos))) {
                for (Item item : heap.items)
                    storedItems.add(item);
                heap.destroy();
            }
        }
        for (Mob mob : SpacebaseRun.level.mobs.toArray(new Mob[SpacebaseRun.level.mobs.size()])) {
            if (mob != maskedPrisoner && (safeArea == null || !safeArea.inside(cellToPoint(mob.pos)))) {
                mob.destroy();
                if (mob.sprite != null)
                    mob.sprite.killAndErase();
            }
        }
        for (Mine mine : mines.values()) {
            if (safeArea == null || !safeArea.inside(cellToPoint(mine.pos))) {
                mines.remove(mine.pos);
            }
        }
    }

    public void progress() {
        switch (state) {
            //moving to the beginning of the fight
            case START:
                seal();
                if (!detention) {
                    set(5 + 25 * 32, Terrain.LOCKED_DOOR);
                    GameScene.updateMap(5 + 25 * 32);
                }

                maskedPrisoner.state = maskedPrisoner.HUNTING;
                maskedPrisoner.pos = detention ? BOSS : 5 + 28 * 32;
                GameScene.add(maskedPrisoner);
                maskedPrisoner.notice();

                state = State.FIGHT_START;
                break;

            // At half health the prisoner hijacks the transporter.
            case FIGHT_START:
                if (detention) {
                    escape();
                    break;
                }
                // A save from before detention still has the original prison geometry.

                changeMap(MAP_MAZE);
                clearEntities((Room) new Room().set(0, 5, 8, 32)); //clear all but the entrance

                Actor.remove(maskedPrisoner);
                mobs.remove(maskedPrisoner);
                HealthIndicator.instance.target(null);
                maskedPrisoner.sprite.kill();

                Room maze = new Room();
                maze.set(10, 1, 31, 29);
                maze.connected.put(null, new Room.Door(10, 2));
                maze.connected.put(maze, new Room.Door(20, 29));
                MazePainter.paint(this, maze);
                buildFlagMaps();
                cleanWalls();
                GameScene.resetMap();
                if (!Statistics.yGone()) summonMazeYInterludes(maze);

                GameScene.flash(0xFFFFFF);
                Sample.INSTANCE.play(Assets.SND_BLAST);

                state = State.MAZE;
                break;

            // Both routes share the existing planet encounter.
            case PURSUIT:
            case MAZE:
                SpacebaseRun.hero.interrupt();
                if (detention) {
                    leavePrison();
                    SpacebaseRun.hero.pos = 14 + 5 * 32;
                } else SpacebaseRun.hero.pos += 9 + 3 * 32;
                SpacebaseRun.hero.sprite.interruptMotion();
                SpacebaseRun.hero.sprite.place(SpacebaseRun.hero.pos);

                state = State.FIGHT_ARENA;
                changeMap(MAP_ARENA);
                GLog.n(Messages.get(this, "planet_arrival"));
                clearEntities(null);

                maskedPrisoner.state = maskedPrisoner.HUNTING;
                do {
                    maskedPrisoner.pos = Random.Int(length());
                } while (solid[maskedPrisoner.pos] || distance(maskedPrisoner.pos, SpacebaseRun.hero.pos) < 8);
                GameScene.add(maskedPrisoner);
                maskedPrisoner.notice();

                break;

            //arena ended, fight over.
            case FIGHT_ARENA:
                unseal();
                if (detention) {
                    returnToPrison();
                    break;
                }

                CustomTileVisual vis = new exitVisual();
                vis.pos(11, 8);
                customTiles.add(vis);
                ((GameScene) PixelSpacebase.scene()).addCustomTile(vis);

                SpacebaseRun.hero.interrupt();
                SpacebaseRun.hero.pos = 5 + 27 * 32;
                SpacebaseRun.hero.sprite.interruptMotion();
                SpacebaseRun.hero.sprite.place(SpacebaseRun.hero.pos);

                maskedPrisoner.pos = 5 + 28 * 32;
                maskedPrisoner.sprite.place(5 + 28 * 32);

                state = State.WON;
                changeMap(MAP_END);
                clearEntities(null);

                maskedPrisoner.die(SpacebaseRun.hero);
                if (!Statistics.yGone()) summonYInterlude();

                for (Item item : storedItems)
                    drop(item, randomSecurityCell());

                break;
        }
    }

    public int recordMazeYFound(int appearance) {
        if (appearance >= 1 && appearance <= 3) {
            yMazeFound |= 1 << (appearance - 1);
            if (yMazeFound == ALL_Y_MAZE_INTERLUDES_FOUND && !yBalanceApplied) {
                balanceMaskedPrisonerArena();
                yBalanceApplied = true;
            }
        }
        return Math.max(1, Integer.bitCount(yMazeFound));
    }

    private void balanceMaskedPrisonerArena() {
        if (bestRangedUses() < MIN_RANGED_USES) {
            MissileBlaster blaster = new MissileBlaster();
            blaster.identify();
            blaster.malfunctioning = blaster.malfunctioningKnown = false;
            blaster.curCharges = Math.max(blaster.curCharges, MIN_RANGED_USES);
            if (!blaster.collect(SpacebaseRun.hero.belongings.backpack)) {
                SpacebaseRun.hero.belongings.backpack.items.add(blaster);
            }
            return;
        }

        KindOfWeapon equipped = SpacebaseRun.hero.belongings.weapon;
        Item target = weaponToHold(equipped, SpacebaseRun.hero.belongings.backpack);
        if (target != null && offensiveScore(target) > BOSS_DAMAGE_CAP) {
            target.markTakenByY();
            GLog.n(Messages.get(Hero.class, "weapon_taken", target.name()));
            if (target == equipped) {
                equipped.unequipForConfiscation(SpacebaseRun.hero);
                storedItems.add(equipped);
            } else {
                Item removed = target.detachAll(SpacebaseRun.hero.belongings.backpack);
                if (removed != null) {
                    storedItems.add(removed);
                }
            }
        }
    }

    private int bestRangedUses() {
        int best = 0;
        for (Item item : SpacebaseRun.hero.belongings) {
            if (item instanceof Blaster) {
                Blaster blaster = (Blaster) item;
                if (!blaster.malfunctioning) {
                    best = Math.max(best, blaster.curCharges);
                }
            } else if (item instanceof MissileWeapon) {
                best = Math.max(best, item.quantity());
            }
        }
        return best;
    }

    Item weaponToHold(KindOfWeapon equipped, Iterable<Item> backpack) {
        Item strongest = null;
        int bestScore = 0;

        for (Item item : backpack) {
            if (equipped != null && !equipped.isMirrored()
                    && item instanceof KindOfWeapon && !(item instanceof MissileWeapon)
                    && !((KindOfWeapon) item).isMirrored()) {
                return equipped;
            }
            if (equipped != null && !equipped.isMirrored()
                    && item instanceof KindOfWeapon && !(item instanceof MissileWeapon)) {
                continue;
            }
            int score = offensiveScore(item);
            if (score > bestScore) {
                bestScore = score;
                strongest = item;
            }
        }

        return strongest;
    }

    private int offensiveScore(Item item) {
        if (item instanceof MissileWeapon) {
            return item.quantity() >= MIN_RANGED_USES ? ((MissileWeapon) item).max() + item.quantity() : 0;
        } else if (item instanceof Blaster) {
            Blaster blaster = (Blaster) item;
            return blaster.curCharges >= MIN_RANGED_USES ? 8 + blaster.level() * 2 + blaster.curCharges : 0;
        } else if (item instanceof KindOfWeapon) {
            return ((KindOfWeapon) item).max();
        }
        return 0;
    }

    private void summonMazeYInterludes(Room maze) {
        int[] bands = new int[]{1, 2, 3};
        for (int i = 0; i < bands.length; i++) {
            int pos = randomMazeInterludeCell(maze, bands[i]);
            if (pos == -1) {
                continue;
            }

            YInterlude y = new YInterlude(-1, i + 1, isCaptainFight());
            y.pos = pos;
            GameScene.add(y);
            if (y.sprite != null) {
                y.sprite.emitter().burst(Speck.factory(Speck.WOOL), 10);
            }
        }
    }

    private int randomMazeInterludeCell(Room maze, int band) {
        int top = maze.top + 1 + (maze.height() - 2) * (band - 1) / 3;
        int bottom = maze.top + 1 + (maze.height() - 2) * band / 3;
        int fallback = -1;

        for (int tries = 0; tries < 80; tries++) {
            int x = Random.IntRange(maze.left + 1, maze.right - 1);
            int y = Random.IntRange(top, bottom);
            int cell = x + y * width();
            if (canHostMazeInterlude(cell)) {
                return cell;
            }
        }

        for (int y = top; y <= bottom; y++) {
            for (int x = maze.left + 1; x < maze.right; x++) {
                int cell = x + y * width();
                if (canHostMazeInterlude(cell)) {
                    fallback = cell;
                }
            }
        }
        return fallback;
    }

    private boolean canHostMazeInterlude(int cell) {
        return insideMap(cell)
                && passable[cell]
                && Actor.findChar(cell) == null
                && heaps.get(cell) == null
                && distance(cell, entrance) > 5
                && distance(cell, exit) > 5;
    }

    private void summonYInterlude() {
        int pos = -1;
        for (int offset : PathFinder.NEIGHBOURS8) {
            int cell = SpacebaseRun.hero.pos + offset;
            if (passable[cell] && cell != exit && (!detention || cell != PAD) && Actor.findChar(cell) == null) {
                pos = cell;
                break;
            }
        }

        if (pos == -1) {
            return;
        }

        YInterlude y = new YInterlude(SpacebaseRun.hero.pos, 0, isCaptainFight());
        y.pos = pos;
        GameScene.add(y);
        if (y.sprite != null) {
            y.sprite.emitter().burst(Speck.factory(Speck.WOOL), 15);
        }
    }

    @Override
    public Group addVisuals() {
        super.addVisuals();
        SecurityBlockLevel.addPrisonVisuals(this, visuals);
        return visuals;
    }

    private static final int W = Terrain.WALL;
    private static final int D = Terrain.DOOR;
    private static final int L = Terrain.LOCKED_DOOR;
    private static final int e = Terrain.EMPTY;
    private static final int S = Terrain.SIGN;

    private static final int T = Terrain.INACTIVE_VENT;

    private static final int E = Terrain.ENTRANCE;
    private static final int X = Terrain.EXIT;

    private static final int M = Terrain.WALL_DECO;
    private static final int P = Terrain.PEDESTAL;

    private static final int[] MAP_MAZE =
            {W, W, W, W, W, M, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, e, e, e, W, W, M, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    e, e, e, D, e, e, e, D, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, W, e, e, e, W, W, M, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, W, W, M, W, W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, W, W, D, W, W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, W, W, e, W, W, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, M, W, W, e, W, W, M, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, D, e, D, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, M, W, W, e, W, W, M, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, D, e, D, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, M, W, W, e, W, W, M, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, D, e, D, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, M, W, W, e, W, W, M, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, D, e, D, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, M, W, W, e, W, W, M, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, W, W, e, W, W, W, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, M, W, D, W, M, W, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, T, T, T, T, T, W, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, T, T, T, T, T, W, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, T, T, T, T, T, W, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W,
                    W, W, W, T, T, T, T, T, W, e, W, W, W, W, W, W, W, W, W, W, e, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, T, T, T, T, T, W, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W};

    private static final int[] MAP_ARENA =
            {W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W,
                    W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W,
                    W, e, e, e, e, e, W, e, e, e, e, e, W, W, M, W, W, e, e, e, e, e, W, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, W, e, e, e, e, W, W, e, e, e, W, W, e, e, e, e, W, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, M, W, e, e, e, e, e, D, e, e, e, D, e, e, e, e, e, W, M, e, e, e, e, W, W, W, W,
                    W, e, e, W, W, W, W, e, e, e, e, W, W, e, e, e, W, W, e, e, e, e, W, W, W, W, e, e, W, W, W, W,
                    W, e, e, e, e, e, e, e, e, e, e, e, W, W, M, W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, e, e, e, W, W, e, e, e, e, e, e, e, W, W, e, e, e, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, e, W, e, e, e, W, W, W, W,
                    W, e, e, W, W, D, W, W, e, e, e, e, W, e, e, e, W, e, e, e, e, W, W, D, W, W, e, e, W, W, W, W,
                    W, e, W, W, e, e, e, W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, e, e, e, W, W, e, W, W, W, W,
                    W, e, W, M, e, e, e, M, W, e, e, e, e, e, M, e, e, e, e, e, W, M, e, e, e, M, W, e, W, W, W, W,
                    W, e, W, W, e, e, e, W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, e, e, e, W, W, e, W, W, W, W,
                    W, e, e, W, W, D, W, W, e, e, e, e, W, e, e, e, W, e, e, e, e, W, W, D, W, W, e, e, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, e, W, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, e, e, e, W, W, e, e, e, e, e, e, e, W, W, e, e, e, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, W, e, e, e, e, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, e, e, e, e, e, e, W, W, M, W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W,
                    W, e, e, W, W, W, W, e, e, e, e, W, W, e, e, e, W, W, e, e, e, e, W, W, W, W, e, e, W, W, W, W,
                    W, e, e, e, e, M, W, e, e, e, e, e, D, e, e, e, D, e, e, e, e, e, W, M, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, W, e, e, e, e, W, W, e, e, e, W, W, e, e, e, e, W, e, e, e, e, e, W, W, W, W,
                    W, e, e, e, e, e, W, e, e, e, e, e, W, W, M, W, W, e, e, e, e, e, W, e, e, e, e, e, W, W, W, W,
                    W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, W, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W,
                    W, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W,
                    W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W};

    private static final int[] MAP_END =
            {W, W, W, W, W, M, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, e, E, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, S, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, W, D, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, W, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, M, W, W, e, W, W, M, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, D, e, D, e, e, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, M, W, W, e, W, W, M, e, W, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, D, e, D, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, M, W, W, e, W, W, e, e, e, e, e, e, e, e, e, e, e, e, e, X, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, D, e, D, e, e, e, W, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, M, W, W, e, W, W, e, W, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, W, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, D, e, D, e, e, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, e, e, e, W, e, W, e, e, e, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, M, W, W, e, W, W, M, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, W, e, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, M, W, D, W, M, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, T, T, T, T, T, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, T, T, T, T, T, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, T, T, P, T, T, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, T, T, T, T, T, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, T, T, T, T, T, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W,
                    W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W, W};


    private static class exitVisual extends CustomTileVisual {

        {
            name = "security exit";

            tx = Assets.SECURITY_EXIT;
            txX = txY = 0;
            tileW = 12;
            tileH = 15;
        }

        //for compatibility with pre-0.4.3 saves
        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            pos(11, 8);
        }

        @Override
        public String desc() {
            return super.desc();
        }
    }

    public static class AlienPlanetSurface extends CustomTileVisual {

        {
            name = Messages.get(this, "name");

            tx = Assets.ALIEN_PLANET_TILES;
            txX = 0;
            txY = 3;
        }

        void variant(int value) {
            ofsX = value;
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc");
        }
    }
}
