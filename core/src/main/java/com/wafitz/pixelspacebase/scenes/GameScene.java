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
package com.wafitz.pixelspacebase.scenes;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.FogOfWar;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.buffs.Hunger;
import com.wafitz.pixelspacebase.actors.hero.Belongings;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.actors.blobs.Blob;
import com.wafitz.pixelspacebase.actors.mobs.HullListener;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.effects.BannerSprites;
import com.wafitz.pixelspacebase.effects.BlobEmitter;
import com.wafitz.pixelspacebase.effects.EmoIcon;
import com.wafitz.pixelspacebase.effects.Flare;
import com.wafitz.pixelspacebase.effects.FloatingText;
import com.wafitz.pixelspacebase.effects.Ripple;
import com.wafitz.pixelspacebase.effects.EffectSprite;
import com.wafitz.pixelspacebase.items.DroneController;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.MedigelContainer;
import com.wafitz.pixelspacebase.items.TorchBattery;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.blasters.HoverPodBlaster;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.items.containers.OrdnanceKit;
import com.wafitz.pixelspacebase.items.containers.UtilityKit;
import com.wafitz.pixelspacebase.items.containers.PlasmidKit;
import com.wafitz.pixelspacebase.items.food.Food;
import com.wafitz.pixelspacebase.items.quest.ScrewDriver;
import com.wafitz.pixelspacebase.items.upgrades.PhaseShiftUpgrade;
import com.wafitz.pixelspacebase.effects.TeleportEffect;
import com.wafitz.pixelspacebase.effects.TeleportTransition;
import com.wafitz.pixelspacebase.levels.SecurityBlockLevel;
import com.wafitz.pixelspacebase.levels.RegularLevel;
import com.wafitz.pixelspacebase.levels.features.Chasm;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.mines.Mine;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.DiscardedItemSprite;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.ui.ActionIndicator;
import com.wafitz.pixelspacebase.ui.AttackIndicator;
import com.wafitz.pixelspacebase.ui.Banner;
import com.wafitz.pixelspacebase.ui.BuffIndicator;
import com.wafitz.pixelspacebase.ui.BusyIndicator;
import com.wafitz.pixelspacebase.ui.CustomTileVisual;
import com.wafitz.pixelspacebase.ui.GameLog;
import com.wafitz.pixelspacebase.ui.HealthIndicator;
import com.wafitz.pixelspacebase.ui.HunterSignature;
import com.wafitz.pixelspacebase.ui.HunterSensorMarkers;
import com.wafitz.pixelspacebase.ui.TeleporterPads;
import com.wafitz.pixelspacebase.ui.LootIndicator;
import com.wafitz.pixelspacebase.ui.QuickSlotButton;
import com.wafitz.pixelspacebase.ui.ResumeIndicator;
import com.wafitz.pixelspacebase.ui.StatusPane;
import com.wafitz.pixelspacebase.ui.SpacebaseBackdrop;
import com.wafitz.pixelspacebase.ui.Tag;
import com.wafitz.pixelspacebase.ui.TerrainFeaturesTilemap;
import com.wafitz.pixelspacebase.ui.WaterLayer;
import com.wafitz.pixelspacebase.ui.Toast;
import com.wafitz.pixelspacebase.ui.Toolbar;
import com.wafitz.pixelspacebase.ui.Window;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.windows.WndBotMake;
import com.wafitz.pixelspacebase.windows.WndContainer;
import com.wafitz.pixelspacebase.windows.WndContainer.Mode;
import com.wafitz.pixelspacebase.windows.WndGame;
import com.wafitz.pixelspacebase.windows.WndHero;
import com.wafitz.pixelspacebase.windows.WndInfoCell;
import com.wafitz.pixelspacebase.windows.WndInfoItem;
import com.wafitz.pixelspacebase.windows.WndInfoMine;
import com.wafitz.pixelspacebase.windows.WndInfoMob;
import com.wafitz.pixelspacebase.windows.WndInfoVent;
import com.wafitz.pixelspacebase.windows.WndItem;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.wafitz.pixelspacebase.windows.WndStory;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

public class GameScene extends PixelScene {

    static GameScene scene;

    private WaterLayer water;
    private SpacebaseTilemap tiles;
    private TerrainFeaturesTilemap terrainFeatures;
    private FogOfWar fog;
    private HeroSprite hero;

    private StatusPane pane;

    private GameLog log;

    private BusyIndicator busy;

    private static CellSelector cellSelector;

    private Group terrain;
    private SpacebaseBackdrop spaceBackdrop;
    private Group customTiles;
    private Group levelVisuals;
    private TeleporterPads teleporterPads;
    private boolean teleporting;
    private Group ripples;
    private Group mines;
    private Group vents;
    private Group heaps;
    private Group mobs;
    private Group hunterSignatures;
    private HunterSensorMarkers hunterSensorMarkers;
    private Group emitters;
    private Group effects;
    private Group gases;
    private Group spells;
    private Group statuses;
    private Group emoicons;

    private Toolbar toolbar;
    private Toast prompt;

    private AttackIndicator attack;
    private LootIndicator loot;
    private ActionIndicator action;
    private ResumeIndicator resume;
    private ItemActionTag emergencyMedigel;
    private ItemActionTag equipmentToggle;
    private ItemActionTag switchWeapon;
    private ItemActionTag podLaser;
    private ItemActionTag podRepair;
    private ItemActionTag suitSpecial;
    private ItemActionTag salvage;
    private ItemActionTag consumeSupplies;
    private ItemActionTag equippedItems;
    private TextureFilm equipmentIcons;

    @Override
    public void create() {

        Music.INSTANCE.play(musicForDepth(), true);
        Music.INSTANCE.volume(PixelSpacebase.musicVol() / 10f);

        PixelSpacebase.lastClass(SpacebaseRun.hero.heroClass.ordinal());

        super.create();
        Camera.main.zoom(GameMath.gate(minZoom, defaultGameZoom() + PixelSpacebase.zoom(), maxZoom));

        scene = this;

        terrain = new Group();
        add(terrain);

        // Space is visible only where the terrain has no station tile.
        spaceBackdrop = new SpacebaseBackdrop();
        spaceBackdrop.visible = !(SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel)
                && !(SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.PixelDungeonLevel);
        terrain.add(spaceBackdrop);

        water = new WaterLayer(SpacebaseRun.level.waterTex(),
                SpacebaseRun.level.map, SpacebaseRun.level.width());
        terrain.add(water);

        tiles = new SpacebaseTilemap();
        terrain.add(tiles);

        teleporterPads = new TeleporterPads(SpacebaseRun.level, terrain);

        ripples = new Group();
        terrain.add(ripples);

        customTiles = new Group();
        terrain.add(customTiles);

        for (CustomTileVisual visual : SpacebaseRun.level.customTiles) {
            addCustomTile(visual.create());
        }

        terrainFeatures = new TerrainFeaturesTilemap(SpacebaseRun.level.mines, SpacebaseRun.level.vents);
        terrainFeatures.addFloorCracks(terrain);
        terrain.add(terrainFeatures);

        levelVisuals = SpacebaseRun.level.addVisuals();
        add(levelVisuals);

        add(teleporterPads);

        heaps = new Group();
        add(heaps);

        int size = SpacebaseRun.level.heaps.size();
        for (int i = 0; i < size; i++) {
            addHeapSprite(SpacebaseRun.level.heaps.valueAt(i));
        }

        emitters = new Group();
        effects = new Group();
        emoicons = new Group();

        mobs = new Group();
        add(mobs);

        hunterSignatures = new Group();

        for (Mob mob : SpacebaseRun.level.mobs) {
            addMobSprite(mob);
            if (Statistics.amuletObtained) {
                mob.beckon(SpacebaseRun.hero.pos);
            }
        }

        add(emitters);
        add(effects);

        gases = new Group();
        add(gases);

        for (Blob blob : SpacebaseRun.level.blobs.values()) {
            blob.emitter = null;
            addBlobSprite(blob);
        }

        fog = new FogOfWar(SpacebaseRun.level.width(), SpacebaseRun.level.height());
        add(fog);

        hunterSensorMarkers = new HunterSensorMarkers();
        add(hunterSensorMarkers);

        add(hunterSignatures);

        for (Mob mob : SpacebaseRun.level.mobs) {
            if (mob instanceof HullListener) addHullStrikeWarning((HullListener) mob);
        }

        spells = new Group();
        add(spells);

        statuses = new Group();
        add(statuses);

        add(emoicons);

        hero = new HeroSprite();
        hero.place(SpacebaseRun.hero.pos);
        hero.updateArmor();
        mobs.add(hero);
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel) {
            add(new com.wafitz.pixelspacebase.ui.MazeNavigationMarkers(
                    (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level, hero));
        }

        add(new HealthIndicator());

        add(cellSelector = new CellSelector(tiles));

        pane = new StatusPane();
        pane.camera = uiCamera;
        pane.setSize(uiCamera.width, 0);
        add(pane);
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel) {
            com.wafitz.pixelspacebase.ui.HunterMazeOverlay map = new com.wafitz.pixelspacebase.ui.HunterMazeOverlay(
                    (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level,
                    Math.max(0, uiCamera.width - 100), pane.bottom() + 4);
            map.camera = uiCamera;
            add(map);
            com.wafitz.pixelspacebase.ui.MazeExitCompass compass = new com.wafitz.pixelspacebase.ui.MazeExitCompass(
                    (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level, 4, pane.bottom() + 12);
            compass.camera = uiCamera;
            add(compass);
        }

        toolbar = new Toolbar();
        toolbar.camera = uiCamera;
        toolbar.setRect(0, uiCamera.height - toolbar.height(), uiCamera.width, toolbar.height());
        add(toolbar);

        attack = new AttackIndicator();
        attack.camera = uiCamera;
        add(attack);

        loot = new LootIndicator();
        loot.camera = uiCamera;
        add(loot);

        action = new ActionIndicator();
        action.camera = uiCamera;
        add(action);

        resume = new ResumeIndicator();
        resume.camera = uiCamera;
        add(resume);

        log = new GameLog();
        log.camera = uiCamera;
        add(log);

        emergencyMedigel = new ItemActionTag(0x72CC9C, new ItemSprite(ItemSpriteSheet.AIRTANK, null)) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                MedigelContainer gel = hero.belongings.getItem(MedigelContainer.class);
                String action = gel == null ? null : gel.emergencyAction(hero);
                if (action != null && canUseItemActions(hero)) {
                    GameScene.ready();
                    gel.execute(hero, action);
                }
            }
        };
        add(emergencyMedigel);

        Image equipmentIcon = new Image(Assets.BUFFS_LARGE);
        equipmentIcons = new TextureFilm(equipmentIcon.texture, 16, 16);
        equipmentToggle = new ItemActionTag(0xCDD5C0, equipmentIcon) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                Armor armor = hero.belongings.armor;
                String toggle = armor == null ? null : armor.toggleAction(hero);
                if (toggle != null && canUseItemActions(hero)) {
                    GameScene.ready();
                    armor.execute(hero, toggle);
                }
            }
        };
        add(equipmentToggle);

        switchWeapon = new ItemActionTag(0x72CC9C, new ItemSprite(ItemSpriteSheet.LIGHTBLASTER, null)) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                Blaster blaster = Blaster.selectedBlaster(hero);
                if (blaster != null && canUseItemActions(hero)) {
                    GameScene.ready();
                    blaster.toggleHold(hero);
                }
            }
        };
        add(switchWeapon);

        podLaser = new ItemActionTag(0xFFFFFF, new ItemSprite(ItemSpriteSheet.LIGHTBLASTER, null)) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                HoverPodBlaster laser = HoverPod.equippedBlaster(hero);
                if (laser != null && canUseItemActions(hero)) {
                    ready();
                    laser.executeQuickslot(hero);
                }
            }
        };
        add(podLaser);

        podRepair = new ItemActionTag(0x72CC9C, new ItemSprite(ItemSpriteSheet.PARTS, null)) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                HoverPod pod = HoverPod.equipped(hero);
                String repair = pod == null ? null : pod.partsRepairAction();
                if (repair != null && canUseItemActions(hero)) {
                    GameScene.ready();
                    pod.execute(hero, repair);
                }
            }
        };
        add(podRepair);

        suitSpecial = new ItemActionTag(0xC5A9E0, new ItemSprite(ItemSpriteSheet.ARMOR_KIT, null)) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                Armor armor = hero.belongings.armor;
                if (!canUseItemActions(hero) || armor == null) return;
                String special = armor.specialAction(hero);
                if (special != null) {
                    ready();
                    armor.execute(hero, special);
                }
            }
        };
        add(suitSpecial);

        salvage = new ItemActionTag(0xE9A65E, new ItemSprite(ScrewDriver.IMAGE, null)) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                if (!canUseItemActions(hero)) return;
                ScrewDriver wrench = hero.belongings.getItem(ScrewDriver.class);
                if (wrench != null) {
                    ready();
                    wrench.execute(hero, wrench.defaultAction);
                }
            }
        };
        add(salvage);

        consumeSupplies = new ItemActionTag(0xDDBD79, new ItemSprite(ItemSpriteSheet.RATION, null)) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                if (!canUseItemActions(hero)) return;
                Item supply = contextSupply(hero);
                if (supply != null) {
                    ready();
                    // Utility batteries use EAT (labelled Drain) to power DM3000.
                    supply.execute(hero, Food.AC_USE);
                }
            }
        };
        add(consumeSupplies);

        equippedItems = new ItemActionTag(0x8CADCE, new ItemSprite(ItemSpriteSheet.ARMOR_SPACESUIT, null)) {
            @Override
            protected void onClick() {
                Hero hero = SpacebaseRun.hero;
                if (canUseItemActions(hero)) showEquippedItems(hero);
            }
        };
        add(equippedItems);

        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel) {
            mazeMovement =
                    new com.wafitz.pixelspacebase.ui.MazeNavigationFeedback(
                            (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level,
                            uiCamera.width / 2, toolbar.controlsTop() - 16);
            mazeMovement.camera = uiCamera;
            add(mazeMovement);
        }
        layoutTags();

        busy = new BusyIndicator();
        busy.camera = uiCamera;
        busy.x = 1;
        busy.y = pane.bottom() + 1;
        add(busy);

        switch (InterlevelScene.mode) {
            case RESURRECT:
                PhaseShiftUpgrade.appear(SpacebaseRun.hero, SpacebaseRun.level.entrance);
                new Flare(8, 32).color(0xFFFF66, true).show(hero, 2f);
                break;
            case RETURN:
                PhaseShiftUpgrade.appear(SpacebaseRun.hero, SpacebaseRun.hero.pos);
                break;
            case FALL:
                Chasm.heroLand();
                break;
            case BREACH_SHORTCUT:
                if (SpacebaseRun.depth == 1 && Statistics.breachShortcutMelted) {
                    GLog.w(Messages.get(this, "breach_shortcut_melted"));
                }
                break;
            case DESCEND:
                switch (SpacebaseRun.depth) {
                    case 1:
                        WndStory.showChapter(WndStory.ID_OPERATIONS);
                        break;
                    case 6:
                        WndStory.showChapter(WndStory.ID_SECURITY_BLOCK);
                        break;
                    case 11:
                        WndStory.showChapter(WndStory.ID_LOWER_ENGINEERING);
                        break;
                    case 16:
                        WndStory.showChapter(WndStory.ID_HABITATION_COMMAND);
                        break;
                    case 22:
                        WndStory.showChapter(WndStory.ID_DEEP_CONTAINMENT);
                        break;
                }
                if (SpacebaseRun.hero.isAlive() && SpacebaseRun.depth != 22) {
                    Badges.validateNoKilling();
                }
                break;
            default:
        }

        ArrayList<Item> dropped = SpacebaseRun.isRescueSideLevel() ? null : SpacebaseRun.droppedItems.get(SpacebaseRun.depth);
        if (dropped != null) {
            for (Item item : dropped) {
                int pos = SpacebaseRun.level.randomRespawnCell();
                if (item instanceof Plasmid) {
                    ((Plasmid) item).shatter(pos);
                } else if (item instanceof Mine.Device) {
                    SpacebaseRun.level.mine((Mine.Device) item, pos);
                } else if (item instanceof DroneController) {
                    SpacebaseRun.level.drop(((DroneController) item).shatter(null, pos), pos);
                } else {
                    SpacebaseRun.level.drop(item, pos);
                }
            }
            SpacebaseRun.droppedItems.remove(SpacebaseRun.depth);
        }

        ArrayList<Heap> droppedHeaps = SpacebaseRun.isRescueSideLevel() ? null : SpacebaseRun.droppedHeaps.get(SpacebaseRun.depth);
        if (droppedHeaps != null) {
            for (Heap heap : droppedHeaps) {
                int pos = freeRespawnCell();
                heap.pos = pos;
                SpacebaseRun.level.heaps.put(pos, heap);
                add(heap);
            }
            SpacebaseRun.droppedHeaps.remove(SpacebaseRun.depth);
        }

        com.wafitz.pixelspacebase.actors.buffs.YRescueJourney journey = SpacebaseRun.hero.buff(
                com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.class);
        if (journey != null && journey.activeBossFight()) SpacebaseRun.level.press(SpacebaseRun.hero.pos, SpacebaseRun.hero);
        SpacebaseRun.hero.next();

        Camera.main.target = hero;

        if (InterlevelScene.mode != InterlevelScene.Mode.NONE) {
            if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.AlienPlanetLevel) {
                GLog.h(Messages.get(com.wafitz.pixelspacebase.levels.AlienPlanetLevel.class, "arrival"));
            } else if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel) {
                if (journey != null && journey.isPunishment() && InterlevelScene.mode == InterlevelScene.Mode.RETURN) {
                    GLog.n("%s: \"%s\"", Messages.get(Y.class, "name"), Messages.get(Y.class, "zap_punishment"));
                }
                String arrival = SpacebaseRun.hero.heroClass == HeroClass.DM3000 ? "arrival_dm3000" : "arrival";
                GLog.h(Messages.get(com.wafitz.pixelspacebase.levels.DarkMazeLevel.class, arrival));
            } else if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.PixelDungeonLevel) {
                GLog.h(Messages.get(com.wafitz.pixelspacebase.levels.PixelDungeonLevel.class, "arrival"));
            } else if (SpacebaseRun.depth < Statistics.deepestFloor) {
                GLog.h(Messages.get(this, "welcome_back"), SpacebaseRun.depth, SpacebaseRun.hero.givenName());
            } else {
                GLog.h(Messages.get(this, "welcome"), SpacebaseRun.depth, SpacebaseRun.hero.givenName());
                Sample.INSTANCE.play(SpacebaseRun.level instanceof SecurityBlockLevel ? Assets.SND_ALERT : Assets.SND_DESCEND);
            }

            switch (SpacebaseRun.level.feeling) {
                case CHASM:
                    GLog.w(Messages.get(this, "chasm"));
                    break;
                case WATER:
                    GLog.w(Messages.get(this, "water"));
                    break;
                case LIGHTEDVENT:
                    GLog.w(Messages.get(this, "lightedvent"));
                    break;
                case DARK:
                    GLog.w(Messages.get(this, "dark"));
                    break;
                default:
            }
            if (SpacebaseRun.level instanceof RegularLevel &&
                    ((RegularLevel) SpacebaseRun.level).secretDoors > Random.IntRange(3, 4)) {
                GLog.w(Messages.get(this, "secrets"));
            }

            announceNowPlaying();

            boolean teleportArrival = InterlevelScene.teleportTravel
                    && TeleporterPads.enabled(SpacebaseRun.level);
            InterlevelScene.mode = InterlevelScene.Mode.NONE;
            InterlevelScene.teleportTravel = false;

            if (teleportArrival) {
                int color = TeleporterPads.color(SpacebaseRun.level.map[SpacebaseRun.hero.pos]);
                hero.parent.add(new TeleportEffect(SpacebaseRun.hero, color, false, null));
                addToFront(new TeleportTransition(uiCamera, color, TeleportTransition.Stage.ARRIVAL, null));
                Sample.INSTANCE.play(Assets.SND_TELEPORT);
            } else {
                fadeIn();
            }
        }

    }

    private String musicForDepth() {
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.PixelDungeonLevel) return Assets.OXYGEN_WARNING;
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel) return Assets.OXYGEN_WARNING;
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.AlienPlanetLevel) return Assets.HABITATION;
        if (SpacebaseRun.depth >= 1 && SpacebaseRun.depth <= 4) {
            return Assets.OXYGEN_WARNING;
        } else if (SpacebaseRun.depth == 10) {
            return Assets.SECTOR_9;
        } else if (SpacebaseRun.depth >= 6 && SpacebaseRun.depth <= 9) {
            return Assets.LOCKDOWN;
        } else if (SpacebaseRun.depth >= 11 && SpacebaseRun.depth <= 14) {
            return Assets.PROTOCOL;
        } else if (SpacebaseRun.depth == 15) {
            return Assets.ENGINEERING_BOSS;
        } else if (SpacebaseRun.depth >= 16 && SpacebaseRun.depth <= 19) {
            return Assets.HABITATION;
        } else if (SpacebaseRun.depth == 20) {
            return Assets.HABITATION_BOSS;
        } else if (SpacebaseRun.depth >= 21 && SpacebaseRun.depth <= 24) {
            return Assets.BRIDGE;
        } else if (SpacebaseRun.depth == 25) {
            return Assets.BRIDGE_BOSS;
        } else {
            return Assets.TUNE;
        }
    }

    public void announceNowPlaying() {
        if (PixelSpacebase.nowPlaying()) {
            GLog.i(Messages.get(this, "now_playing", musicTitle(musicForDepth())));
        }
    }

    private String musicTitle(String track) {
        if (Assets.OXYGEN_WARNING.equals(track)) return Messages.get(this, "track_oxygen_warning");
        if (Assets.LOCKDOWN.equals(track)) return Messages.get(this, "track_lockdown");
        if (Assets.SECTOR_9.equals(track)) return Messages.get(this, "track_sector_9");
        if (Assets.PROTOCOL.equals(track)) return Messages.get(this, "track_protocol");
        if (Assets.ENGINEERING_BOSS.equals(track)) return Messages.get(this, "track_engineering_boss");
        if (Assets.HABITATION.equals(track)) return Messages.get(this, "track_habitation");
        if (Assets.HABITATION_BOSS.equals(track)) return Messages.get(this, "track_habitation_boss");
        if (Assets.BRIDGE.equals(track)) return Messages.get(this, "track_bridge");
        if (Assets.BRIDGE_BOSS.equals(track)) return Messages.get(this, "track_bridge_boss");
        return Messages.get(this, "track_pursuit");
    }

    private int freeRespawnCell() {
        int pos;
        do {
            pos = SpacebaseRun.level.randomRespawnCell();
        } while (SpacebaseRun.level.heaps.get(pos) != null);
        return pos;
    }

    public void destroy() {

        freezeEmitters = false;

        scene = null;
        Badges.saveGlobal();

        super.destroy();
    }

    @Override
    public synchronized void pause() {
        try {
            SpacebaseRun.saveAll();
            Badges.saveGlobal();
        } catch (IOException e) {
            PixelSpacebase.reportException(e);
        }
    }

    private final Thread t = new Thread() {
        @Override
        public void run() {
            Actor.process();
        }
    };

    @Override
    public synchronized void update() {
        if (SpacebaseRun.hero == null || scene == null) {
            return;
        }

        super.update();
        com.wafitz.pixelspacebase.actors.buffs.YRescueJourney rescue = SpacebaseRun.hero.buff(
                com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.class);
        if (rescue != null && rescue.phase == com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.Phase.RESOLVING)
            rescue.showBossExtraction();

        boolean mazeExit = false;
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel) {
            com.wafitz.pixelspacebase.levels.DarkMazeLevel maze = (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level;
            maze.checkExit(SpacebaseRun.hero.pos);
            mazeExit = maze.exitReached;
            if (mazeExit && SpacebaseRun.hero.isAlive() && !Actor.isActing() && !hero.isMoving && rescue != null
                    && rescue.phase == com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.Phase.VISITING) {
                rescue.requestReturn();
                return;
            }
        }

        if (!freezeEmitters) water.offset(-5 * Game.elapsed);

        if (!Actor.processing() && SpacebaseRun.hero.isAlive() && !mazeExit
                && (rescue == null || rescue.phase != com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.Phase.RESOLVING)) {
            if (!t.isAlive()) {
                //if cpu time is limited, game should prefer drawing the current frame
                t.setPriority(Thread.NORM_PRIORITY - 1);
                t.start();
            } else {
                synchronized (t) {
                    t.notify();
                }
            }
        }

        if (SpacebaseRun.hero.ready && SpacebaseRun.hero.paralysed == 0) {
            log.newLine();
        }

        boolean layoutChanged = false;
        if (tagAttack != attack.active ||
                tagLoot != loot.visible ||
                tagAction != action.visible ||
                tagResume != resume.visible) {

            //we only want to change the layout when new tags pop in, not when existing ones leave.
            layoutChanged = (attack.active && !tagAttack) ||
                    (loot.visible && !tagLoot) ||
                    (action.visible && !tagAction) ||
                    (resume.visible && !tagResume);

            tagAttack = attack.active;
            tagLoot = loot.visible;
            tagAction = action.visible;
            tagResume = resume.visible;
        }

        Hero currentHero = SpacebaseRun.hero;
        boolean canUseItems = canUseItemActions(currentHero);
        MedigelContainer gel = currentHero.belongings.getItem(MedigelContainer.class);
        boolean hasEmergencyAction = gel != null && gel.emergencyAction(currentHero) != null;
        boolean showEmergency = currentHero.isAlive() && gel != null
                && (gel.isEquipped(currentHero) || hasEmergencyAction);
        layoutChanged |= emergencyMedigel.setState(showEmergency, canUseItems && hasEmergencyAction, true);

        Armor armor = currentHero.belongings.armor;
        boolean showToggle = currentHero.isAlive() && armor != null && armor.toggleAction(currentHero) != null;
        boolean toggleOn = false;
        if (showToggle) {
            boolean jetpack = armor.hasHunterJetpack();
            equipmentToggle.icon.frame(equipmentIcons.get(jetpack ? BuffIndicator.JETPACK : BuffIndicator.LIGHT));
            toggleOn = jetpack ? armor.hunterJetpackOn() : HoverPod.torchActive(currentHero);
        }
        layoutChanged |= equipmentToggle.setState(showToggle, canUseItems, toggleOn);

        Blaster selected = Blaster.selectedBlaster(currentHero);
        if (selected != null) {
            int melee = currentHero.belongings.weapon == null ? ItemSpriteSheet.WEAPON_HOLDER
                    : currentHero.belongings.weapon.image();
            switchWeapon.setWeaponIcons(selected.isHeld() ? selected.image() : melee,
                    selected.isHeld() ? melee : selected.image());
        }
        layoutChanged |= switchWeapon.setState(currentHero.isAlive() && selected != null, canUseItems, true);

        HoverPodBlaster laser = HoverPod.equippedBlaster(currentHero);
        boolean armed = laser != null && laser.isEquipped(currentHero);
        layoutChanged |= podLaser.setState(currentHero.isAlive() && laser != null,
                canUseItems && (!armed || laser.curCharges > 0), armed);

        HoverPod pod = HoverPod.equipped(currentHero);
        boolean showRepair = currentHero.isAlive() && pod != null && pod.partsRepairAction() != null;
        layoutChanged |= podRepair.setState(showRepair, canUseItems, true);

        boolean showSpecial = currentHero.isAlive() && armor != null && armor.isClassArmor();
        boolean canUseSpecial = showSpecial && armor.specialAction(currentHero) != null;
        if (showSpecial) suitSpecial.setItemIcon(armor.image());
        layoutChanged |= suitSpecial.setState(showSpecial, canUseItems && canUseSpecial, true);

        boolean showSalvage = currentHero.isAlive() && ScrewDriver.salvageTarget(currentHero) != -1
                && currentHero.belongings.getItem(ScrewDriver.class) != null;
        layoutChanged |= salvage.setState(showSalvage, canUseItems, true);

        Item supply = currentHero.isAlive() ? contextSupply(currentHero) : null;
        if (supply != null) consumeSupplies.setItemIcon(supply.image());
        layoutChanged |= consumeSupplies.setState(supply != null, canUseItems, true);

        Belongings belongings = currentHero.belongings;
        boolean hasEquipment = armor != null || belongings.weapon != null
                || belongings.misc1 != null || belongings.misc2 != null;
        layoutChanged |= equippedItems.setState(currentHero.isAlive() && hasEquipment, canUseItems, true);

        if (layoutChanged) layoutTags();
        cellSelector.enable(currentHero.ready);
    }

    private static boolean canUseItemActions(Hero hero) {
        return hero.ready && hero.isAlive() && hero.paralysed == 0;
    }

    static Item contextSupply(Hero hero) {
        Hunger hunger = hero.buff(Hunger.class);
        if (hunger == null || hunger.hunger() < Hunger.HUNGRY) return null;
        return hero.heroClass == HeroClass.DM3000
                ? hero.belongings.getItem(TorchBattery.class)
                : hero.belongings.getItem(Food.class);
    }

    private static void showEquippedItems(Hero hero) {
        Belongings gear = hero.belongings;
        ArrayList<Item> items = new ArrayList<>(5);
        for (Item item : new Item[]{gear.weapon, gear.armor, gear.misc1, gear.misc2, HoverPod.equippedBlaster(hero)}) {
            if (item != null) items.add(item);
        }
        if (items.isEmpty()) return;

        String[] names = new String[items.size()];
        Image[] icons = new Image[items.size()];
        for (int i = 0; i < items.size(); i++) {
            names[i] = items.get(i).name();
            icons[i] = new ItemSprite(items.get(i));
        }
        ready();
        show(new WndOptions(Messages.get(GameScene.class, "equipped_items"), "", icons, names) {
            @Override
            protected void onSelect(int index) {
                show(new WndItem(null, items.get(index), true));
            }
        });
    }

    private static class ItemActionTag extends Tag {
        private final Image icon;
        private int itemIcon = -1;
        private ItemSprite alternate;
        private int alternateIcon = -1;

        ItemActionTag(int color, Image icon) {
            super(color);
            this.icon = icon;
            add(icon);
            setSize(24, 24);
            camera = uiCamera;
            bg.hardlight(color);
            visible = hotArea.active = false;
        }

        void setWeaponIcons(int active, int inactive) {
            if (alternate == null) {
                alternate = new ItemSprite(inactive, null);
                alternate.scale.set(0.5f);
                add(alternate);
            } else if (alternateIcon != inactive) {
                alternate.frame(inactive);
            }
            alternateIcon = inactive;
            setItemIcon(active);
        }

        void setItemIcon(int image) {
            if (itemIcon == image) return;
            itemIcon = image;
            ((ItemSprite) icon).frame(image);
            layout();
        }

        boolean setState(boolean show, boolean enabled, boolean highlighted) {
            boolean changed = visible != show;
            visible = hotArea.active = show;
            if (alternate != null) alternate.alpha(enabled ? 0.8f : 0.3f);
            icon.alpha(enabled ? (highlighted ? 1f : 0.6f) : 0.3f);
            return changed;
        }

        @Override
        protected void layout() {
            super.layout();
            icon.x = centerX() - icon.width() / 2;
            icon.y = centerY() - icon.height() / 2;
            if (alternate != null) {
                icon.x -= 3;
                icon.y -= 1;
                alternate.x = right() - alternate.width() - 1;
                alternate.y = bottom() - alternate.height() - 1;
                align(alternate);
            }
            align(icon);
        }
    }

    private com.wafitz.pixelspacebase.ui.MazeNavigationFeedback mazeMovement;
    private boolean tagAttack = false;
    private boolean tagLoot = false;
    private boolean tagAction = false;
    private boolean tagResume = false;

    public static void layoutTags() {

        if (scene == null) return;

        float pos = scene.toolbar.controlsTop();
        if (scene.mazeMovement != null) scene.mazeMovement.setTop(pos - 16);
        scene.layoutPrompt();

        ArrayList<Tag> tags = new ArrayList<>(12);
        if (scene.equipmentToggle.visible) tags.add(scene.equipmentToggle);
        if (scene.switchWeapon.visible) tags.add(scene.switchWeapon);
        if (scene.podLaser.visible) tags.add(scene.podLaser);
        if (scene.podRepair.visible) tags.add(scene.podRepair);
        if (scene.emergencyMedigel.visible) tags.add(scene.emergencyMedigel);
        if (scene.tagAttack) tags.add(scene.attack);
        if (scene.tagLoot) tags.add(scene.loot);
        if (scene.tagAction) tags.add(scene.action);
        if (scene.tagResume) tags.add(scene.resume);
        if (scene.suitSpecial.visible) tags.add(scene.suitSpecial);
        if (scene.consumeSupplies.visible) tags.add(scene.consumeSupplies);
        if (scene.salvage.visible) tags.add(scene.salvage);
        if (scene.equippedItems.visible) tags.add(scene.equippedItems);

        boolean flip = PixelSpacebase.flipTags();
        float tagWidth = scene.attack.width();
        float room = pos - scene.pane.bottom();
        int rows = Math.max(1, Math.min(tags.size(), (int) (room / 20)));
        float tagHeight = Math.min(24, (float) Math.floor(room / rows));
        int columns = Math.max(1, (tags.size() + rows - 1) / rows);
        float reservedWidth = columns * tagWidth;
        scene.log.setRect(flip ? reservedWidth : 0, pos, uiCamera.width - reservedWidth, 0);

        for (int i = 0; i < tags.size(); i++) {
            Tag tag = tags.get(i);
            float offset = (i / rows) * tagWidth;
            float left = flip ? offset : uiCamera.width - tagWidth - offset;
            tag.setRect(left, pos - (i % rows + 1) * tagHeight, tag.width(), tagHeight);
            tag.flip(flip);
        }
    }

    @Override
    protected void onBackPressed() {
        if (!cancel()) {
            add(new WndGame());
        }
    }

    @Override
    protected void onMenuPressed() {
        if (SpacebaseRun.hero.ready) {
            selectItem(null, WndContainer.Mode.ALL, null);
        }
    }

    public void addCustomTile(CustomTileVisual visual) {
        customTiles.add(visual.create());
    }

    public static void resetCustomTiles() {
        if (scene == null || SpacebaseRun.level == null) return;
        scene.customTiles.clear();
        for (CustomTileVisual visual : SpacebaseRun.level.customTiles) {
            scene.addCustomTile(visual);
        }
    }

    private void addHeapSprite(Heap heap) {
        ItemSprite sprite = heap.sprite = (ItemSprite) heaps.recycle(ItemSprite.class);
        sprite.revive();
        sprite.link(heap);
        heaps.add(sprite);
    }

    private void addDiscardedSprite(Heap heap) {
        heap.sprite = (DiscardedItemSprite) heaps.recycle(DiscardedItemSprite.class);
        heap.sprite.revive();
        heap.sprite.link(heap);
        heaps.add(heap.sprite);
    }

    private void addMineSprite(Mine mine) {

    }

    private void addVentSprite(Vent vent) {

    }

    private void addBlobSprite(final Blob gas) {
        if (gas.emitter == null) {
            gases.add(new BlobEmitter(gas));
        }
    }

    private void addMobSprite(Mob mob) {
        CharSprite sprite = mob.sprite();
        sprite.visible = SpacebaseRun.visible[mob.pos];
        mobs.add(sprite);
        sprite.link(mob);
        hunterSignatures.add(new HunterSignature(mob));
    }

    private synchronized void prompt(String text) {

        if (prompt != null) {
            prompt.killAndErase();
            prompt.destroy();
            prompt = null;
        }

        if (text != null) {
            prompt = new Toast(text) {
                @Override
                protected void onClose() {
                    cancel();
                }
            };
            prompt.camera = uiCamera;
            layoutPrompt();
            add(prompt);
        }
    }

    private void layoutPrompt() {
        if (prompt != null) {
            prompt.setPos((uiCamera.width - prompt.width()) / 2,
                    toolbar.controlsTop() - Math.max(34, prompt.height() + 2));
        }
    }

    private void showBanner(Banner banner) {
        banner.camera = uiCamera;
        banner.x = align(uiCamera, (uiCamera.width - banner.width) / 2);
        banner.y = align(uiCamera, (uiCamera.height - banner.height) / 3);
        addToFront(banner);
    }

    // -------------------------------------------------------

    public static void add(Mine mine) {
        if (scene != null) {
            scene.addMineSprite(mine);
        }
    }

    public static void add(Vent vent) {
        if (scene != null) {
            scene.addVentSprite(vent);
        }
    }

    public static void add(Blob gas) {
        Actor.add(gas);
        if (scene != null) {
            scene.addBlobSprite(gas);
        }
    }

    public static void add(Heap heap) {
        if (scene != null) {
            scene.addHeapSprite(heap);
        }
    }

    public static void discard(Heap heap) {
        if (scene != null) {
            scene.addDiscardedSprite(heap);
        }
    }

    public static void add(Mob mob) {
        SpacebaseRun.level.mobs.add(mob);
        Actor.add(mob);
        scene.addMobSprite(mob);
    }

    private void addHullStrikeWarning(HullListener listener) {
        ColorBlock warning = new ColorBlock(14, 14, 0xFFFF5929) {
            @Override
            public void update() {
                super.update();
                int cell = listener.markedCell();
                visible = listener.isAlive() && cell >= 0
                        && (SpacebaseRun.hero.pos == cell || SpacebaseRun.visible[cell]);
                if (visible) {
                    point(SpacebaseTilemap.tileToWorld(cell));
                    x += 1;
                    y += 1;
                }
            }
        };
        warning.alpha(0.45f);
        warning.visible = false;
        // The mark remains visible even when the hero's tile is in darkness.
        add(warning);
    }

    public static void addTemporarySprite(Mob mob) {
        CharSprite sprite = mob.sprite();
        sprite.link(mob);
        sprite.visible = SpacebaseRun.visible[mob.pos];
        scene.mobs.add(sprite);
    }

    public static void add(Mob mob, float delay) {
        SpacebaseRun.level.mobs.add(mob);
        Actor.addDelayed(mob, delay);
        scene.addMobSprite(mob);
    }

    public static void add(EmoIcon icon) {
        scene.emoicons.add(icon);
    }

    public static void effect(Visual effect) {
        scene.effects.add(effect);
    }

    public static Ripple ripple(int pos) {
        if (scene != null) {
            Ripple ripple = (Ripple) scene.ripples.recycle(Ripple.class);
            ripple.reset(pos);
            return ripple;
        } else {
            return null;
        }
    }

    public static EffectSprite spellSprite() {
        return (EffectSprite) scene.spells.recycle(EffectSprite.class);
    }

    public static Emitter emitter() {
        if (scene != null) {
            Emitter emitter = (Emitter) scene.emitters.recycle(Emitter.class);
            emitter.revive();
            return emitter;
        } else {
            return null;
        }
    }

    public static FloatingText status() {
        return scene != null ? (FloatingText) scene.statuses.recycle(FloatingText.class) : null;
    }

    public static void pickUp(Item item) {
        scene.toolbar.pickup(item);
    }

    public static void pickUpJournal(Item item) {
        scene.pane.pickup(item);
    }

    public static void resetMap() {
        if (scene != null) {
            scene.water.map(SpacebaseRun.level.map, SpacebaseRun.level.width());
            scene.tiles.useTileset(SpacebaseRun.level.tilesTex());
            scene.tiles.map(SpacebaseRun.level.map, SpacebaseRun.level.width());
            scene.terrainFeatures.map(SpacebaseRun.level.map, SpacebaseRun.level.width());
            if (scene.teleporterPads != null) scene.teleporterPads.refresh();
        }
        updateFog();
    }

    //updates the whole map
    public static void updateMap() {
        if (scene != null) {
            scene.water.updateMap();
            scene.tiles.updateMap();
            scene.terrainFeatures.updateMap();
            if (scene.teleporterPads != null) scene.teleporterPads.refresh();
        }
    }

    public static void updateMap(int cell) {
        if (scene != null) {
            scene.water.updateMapCell(cell);
            scene.tiles.updateMapCell(cell);
            scene.terrainFeatures.updateMapCell(cell);
            if (scene.teleporterPads != null) scene.teleporterPads.refresh();
        }
    }

    public static void mineDevice(int cell) {
        if (scene != null) {
            scene.terrainFeatures.growMine(cell);
        }
    }

    public static void discoverTile(int pos, int oldValue) {
        if (scene != null) {
            scene.tiles.discover(pos, oldValue);
        }
    }

    public static void show(Window wnd) {
        cancelCellSelector();
        scene.addToFront(wnd);
    }

    public static void updateFog() {
        if (scene != null)
            scene.fog.updateFog();
    }

    public static void updateFog(int x, int y, int w, int h) {
        if (scene != null) {
            scene.fog.updateFogArea(x, y, w, h);
        }
    }

    public static void afterObserve() {
        if (scene != null) {
            for (Mob mob : SpacebaseRun.level.mobs) {
                if (mob.sprite != null)
                    mob.sprite.visible = SpacebaseRun.visible[mob.pos];
            }
        }
    }

    public static void flash(int color) {
        scene.fadeIn(0xFF000000 | color, true);
    }

    public static void travelByPad(final InterlevelScene.Mode mode) {
        final GameScene departingScene = scene;
        final com.wafitz.pixelspacebase.actors.hero.Hero hero = SpacebaseRun.hero;
        InterlevelScene.mode = mode;
        InterlevelScene.teleportTravel = departingScene != null
                && TeleporterPads.showsPad(SpacebaseRun.level, hero.pos, SpacebaseRun.level.map[hero.pos]);
        if (departingScene != null && InterlevelScene.leavingThroughPodHatch()) {
            hero.busy();
            departingScene.addToFront(new FadeOutIn(0, 0.35f, 0, 0, new Callback() {
                @Override
                public void call() {
                    Game.switchScene(InterlevelScene.class);
                }
            }));
            return;
        }
        if (!InterlevelScene.teleportTravel) {
            Game.switchScene(InterlevelScene.class);
            return;
        }
        if (departingScene.teleporting) return;
        departingScene.teleporting = true;
        hero.busy();
        final int color = TeleporterPads.color(SpacebaseRun.level.map[hero.pos]);
        InterlevelScene.teleportColor = color;
        Sample.INSTANCE.play(Assets.SND_TELEPORT);
        hero.sprite.parent.add(new TeleportEffect(hero, color, true, new Callback() {
            @Override
            public void call() {
                if (scene != departingScene) return;
                departingScene.addToFront(new TeleportTransition(uiCamera, color,
                        TeleportTransition.Stage.DEPARTURE, new Callback() {
                    @Override
                    public void call() {
                        if (scene == departingScene) Game.switchScene(InterlevelScene.class);
                    }
                }));
            }
        }));
    }

    public static void flashThenShowMessage(int color, final String message) {
        if (scene == null) {
            return;
        }

        scene.addToFront(new FadeOutIn(color, 0.35f, 0.25f, 0.45f, new Callback() {
            @Override
            public void call() {
                if (scene != null) {
                    GameScene.show(new WndMessage(message));
                }
            }
        }));
    }

    private static class FadeOutIn extends ColorBlock {

        private final float fadeOutTime;
        private final float holdTime;
        private final float fadeInTime;
        private final Callback callback;

        private float time;

        private FadeOutIn(int color, float fadeOutTime, float holdTime, float fadeInTime, Callback callback) {
            super(uiCamera.width, uiCamera.height, 0xFF000000 | color);

            this.fadeOutTime = fadeOutTime;
            this.holdTime = holdTime;
            this.fadeInTime = fadeInTime;
            this.callback = callback;

            camera = uiCamera;
            alpha(0f);
        }

        @Override
        public void update() {
            super.update();

            time += Game.elapsed;

            if (time < fadeOutTime) {
                alpha(time / fadeOutTime);
            } else if (time < fadeOutTime + holdTime) {
                alpha(1f);
            } else if (time < fadeOutTime + holdTime + fadeInTime) {
                alpha(1f - (time - fadeOutTime - holdTime) / fadeInTime);
            } else {
                if (fadeInTime > 0) killAndErase();
                else { alpha(1f); active = false; }
                if (callback != null) {
                    callback.call();
                }
            }
        }
    }

    public static void gameOver() {
        Banner gameOver = new Banner(BannerSprites.get(BannerSprites.Type.GAME_OVER));
        gameOver.show(0x000000, 1f);
        scene.showBanner(gameOver);

        Sample.INSTANCE.play(Assets.SND_DEATH);
    }

    public static void bossSlain() {
        SpacebaseRun.level.rescueBossDefeated = true;
        if (SpacebaseRun.hero.isAlive()) {
            Banner bossSlain = new Banner(BannerSprites.get(BannerSprites.Type.BOSS_SLAIN));
            bossSlain.show(0xFFFFFF, 0.3f, 5f);
            scene.showBanner(bossSlain);

            Sample.INSTANCE.play(Assets.SND_BOSS);
        }
    }

    public static void handleCell(int cell) {
        cellSelector.select(cell);
    }

    public static void selectCell(CellSelector.Listener listener) {
        cellSelector.listener = listener;
        if (scene != null)
            scene.prompt(listener.prompt());
    }

    private static boolean cancelCellSelector() {
        if (cellSelector.listener != null && cellSelector.listener != defaultCellListener) {
            cellSelector.cancel();
            return true;
        } else {
            return false;
        }
    }

    public static WndContainer selectItem(WndContainer.Listener listener, WndContainer.Mode mode, String title) {
        cancelCellSelector();

        WndContainer wnd =
                mode == Mode.DEVICE ?
                        WndContainer.getContainer(OrdnanceKit.class, listener, mode, title) :
                        mode == Mode.UPGRADE ?
                                WndContainer.getContainer(UtilityKit.class, listener, mode, title) :
                                mode == Mode.PLASMID ?
                                        WndContainer.getContainer(PlasmidKit.class, listener, mode, title) :
                                        mode == Mode.BLASTER ?
                                                WndContainer.getContainer(BlasterHolster.class, listener, mode, title) :
                                                WndContainer.lastContainer(listener, mode, title);

        scene.addToFront(wnd);

        return wnd;
    }

    static boolean cancel() {
        if (SpacebaseRun.hero.curAction != null || SpacebaseRun.hero.resting) {

            SpacebaseRun.hero.curAction = null;
            SpacebaseRun.hero.resting = false;
            return true;

        } else {

            return cancelCellSelector();

        }
    }

    public static void ready() {
        selectCell(defaultCellListener);
        QuickSlotButton.cancel();
        if (scene != null && scene.toolbar != null) scene.toolbar.examining = false;
    }

    public static void examineCell(Integer cell) {
        if (cell == null) {
            return;
        }

        boolean hiddenMazeCell = SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel
                && cell != SpacebaseRun.level.exit && cell >= 0 && cell < SpacebaseRun.level.length()
                && !SpacebaseRun.visible[cell];
        if (cell < 0 || cell >= SpacebaseRun.level.length() || hiddenMazeCell
                || (!(SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel && cell == SpacebaseRun.level.exit)
                && !SpacebaseRun.level.visited[cell] && !SpacebaseRun.level.mapped[cell])) {
            GameScene.show(new WndMessage(Messages.get(GameScene.class, "dont_know")));
            return;
        }

        ArrayList<String> names = new ArrayList<>();
        final ArrayList<Object> objects = new ArrayList<>();

        collectExamineObjects(cell, names, objects, true);

        if (objects.isEmpty()) {
            GameScene.show(new WndInfoCell(cell));
        } else if (objects.size() == 1) {
            examineObject(objects.get(0));
        } else {
            GameScene.show(new WndOptions(Messages.get(GameScene.class, "choose_examine"),
                    Messages.get(GameScene.class, "multiple_examine"), names.toArray(new String[names.size()])) {
                @Override
                protected void onSelect(int index) {
                    examineObject(objects.get(index));
                }
            });

        }
    }

    public static void examineNearby() {
        final ArrayList<String> names = new ArrayList<>();
        final ArrayList<Object> objects = new ArrayList<>();

        int distance = 1;
        int cx = SpacebaseRun.hero.pos % SpacebaseRun.level.width();
        int cy = SpacebaseRun.hero.pos / SpacebaseRun.level.width();
        int ax = Math.max(0, cx - distance);
        int bx = Math.min(SpacebaseRun.level.width() - 1, cx + distance);
        int ay = Math.max(0, cy - distance);
        int by = Math.min(SpacebaseRun.level.height() - 1, cy + distance);

        for (int y = ay; y <= by; y++) {
            for (int x = ax, cell = ax + y * SpacebaseRun.level.width(); x <= bx; x++, cell++) {
                if (SpacebaseRun.level.visited[cell] || SpacebaseRun.level.mapped[cell]) {
                    collectExamineObjects(cell, names, objects, false);
                }
            }
        }

        if (objects.isEmpty()) {
            SpacebaseRun.hero.search(true);
        } else if (objects.size() == 1) {
            names.add(Messages.get(GameScene.class, "search"));
            GameScene.show(new WndOptions(Messages.get(GameScene.class, "nearby_examine"),
                    Messages.get(GameScene.class, "multiple_examine"), names.toArray(new String[names.size()])) {
                @Override
                protected void onSelect(int index) {
                    if (index == objects.size()) {
                        SpacebaseRun.hero.search(true);
                    } else {
                        examineObject(objects.get(index));
                    }
                }
            });
        } else {
            names.add(Messages.get(GameScene.class, "search"));
            GameScene.show(new WndOptions(Messages.get(GameScene.class, "nearby_examine"),
                    Messages.get(GameScene.class, "multiple_examine"), names.toArray(new String[names.size()])) {
                @Override
                protected void onSelect(int index) {
                    if (index == objects.size()) {
                        SpacebaseRun.hero.search(true);
                    } else {
                        examineObject(objects.get(index));
                    }
                }
            });
        }
    }

    private static void collectExamineObjects(int cell, ArrayList<String> names, ArrayList<Object> objects, boolean includeHero) {
        if (SpacebaseRun.visible[cell]) {
            if (includeHero && cell == SpacebaseRun.hero.pos) {
                objects.add(SpacebaseRun.hero);
                names.add(SpacebaseRun.hero.className().toUpperCase(Locale.ENGLISH));
            } else {
                Actor actor = Actor.findChar(cell);
                if (actor instanceof Mob) {
                    Mob mob = (Mob) actor;
                    objects.add(mob);
                    names.add(Messages.titleCase(mob.name));
                }
            }
        }

        Heap heap = SpacebaseRun.level.heaps.get(cell);
        if (heap != null && heap.seen) {
            objects.add(heap);
            names.add(Messages.titleCase(heap.toString()));
        }

        Mine mine = SpacebaseRun.level.mines.get(cell);
        if (mine != null) {
            objects.add(mine);
            names.add(Messages.titleCase(mine.mineName));
        }

        Vent vent = SpacebaseRun.level.vents.get(cell);
        if (vent != null && vent.visible) {
            objects.add(vent);
            names.add(Messages.titleCase(vent.name));
        }
    }

    private static void examineObject(Object o) {
        if (o == SpacebaseRun.hero) {
            GameScene.show(new WndHero());
        } else if (o instanceof Mob) {
            GameScene.show(new WndInfoMob((Mob) o));
        } else if (o instanceof Heap) {
            Heap heap = (Heap) o;
            if (heap.type == Heap.Type.TO_MAKE && heap.size() == 1 && heap.peek().cost() > 0) {
                GameScene.show(new WndBotMake(heap, false));
            } else {
                GameScene.show(new WndInfoItem(heap));
            }
        } else if (o instanceof Mine) {
            GameScene.show(new WndInfoMine((Mine) o));
        } else if (o instanceof Vent) {
            GameScene.show(new WndInfoVent((Vent) o));
        } else {
            GameScene.show(new WndMessage(Messages.get(GameScene.class, "dont_know")));
        }
    }


    private static boolean mazeMovementReady(com.wafitz.pixelspacebase.levels.DarkMazeLevel maze) {
        return scene != null && SpacebaseRun.level == maze && SpacebaseRun.hero != null
                && SpacebaseRun.hero.isAlive() && SpacebaseRun.hero.ready
                && SpacebaseRun.hero.paralysed == 0 && !maze.exitReached
                && scene.cellSelector != null && scene.cellSelector.listener == defaultCellListener;
    }

    private static final CellSelector.Listener defaultCellListener = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            int target = cell;
            if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel) {
                com.wafitz.pixelspacebase.levels.DarkMazeLevel maze =
                        (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level;
                if (!mazeMovementReady(maze)) return;
                target = maze.navigationTarget(SpacebaseRun.hero.pos, target);
            }
            if (SpacebaseRun.hero.handle(target, true)) {
                SpacebaseRun.hero.next();
            }
        }

        @Override
        public String prompt() {
            return null;
        }
    };
}
