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
package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Journal;
import com.wafitz.pixelspacebase.levels.LastLevel;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.SiphonDrone;
import com.wafitz.pixelspacebase.items.EquipableItem;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.blasters.HoverPodBlaster;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.melee.SpecialReforge;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.MeleeWeapon;
import com.wafitz.pixelspacebase.items.quest.DroneParts;
import com.wafitz.pixelspacebase.items.quest.ScrewDriver;
import com.wafitz.pixelspacebase.items.quest.SpareBaseParts;
import com.wafitz.pixelspacebase.items.upgrades.UpgradePatch;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.levels.Room.Type;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.LeonardSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.windows.WndLeonardReward;
import com.wafitz.pixelspacebase.windows.WndQuest;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Collection;

public class Leonard extends CrewMember {

    {
        spriteClass = LeonardSprite.class;

        properties.add(Property.IMMOVABLE);
    }

    @Override
    public boolean interact() {

        sprite.turnTo(pos, SpacebaseRun.hero.pos);

        if (!Quest.given) {

            GameScene.show(new WndQuest(this,
                    Quest.alternative ? Messages.get(this, "bats_1") : Messages.get(this, "parts_1", SpacebaseRun.hero.givenName())) {

                @Override
                public void onBackPressed() {
                    super.onBackPressed();

                    Quest.given = true;
                    Quest.completed = false;

                    ScrewDriver pick = new ScrewDriver();
                    if (pick.doPickUp(SpacebaseRun.hero)) {
                        GLog.i(Messages.get(SpacebaseRun.hero, "you_now_have", pick.name()));
                    } else {
                        SpacebaseRun.level.drop(pick, SpacebaseRun.hero.pos).sprite.drop();
                    }

                    if (Quest.alternative) {
                        Quest.spawnDroneTargets();
                    }
                }
            });

            Journal.add(Journal.Feature.TROLL);

        } else if (!Quest.completed) {
            if (Quest.alternative) {

                ScrewDriver pick = SpacebaseRun.hero.belongings.getItem(ScrewDriver.class);
                DroneParts parts = SpacebaseRun.hero.belongings.getItem(DroneParts.class);
                if (pick == null) {
                    tell(Messages.get(this, "lost_screw"));
                } else if (parts == null || parts.quantity() < Quest.DRONE_PARTS_REQUIRED) {
                    tell(Messages.get(this, "bats_2", SpacebaseRun.hero.givenName()));
                } else {
                    parts.detachAll(SpacebaseRun.hero.belongings.backpack);
                    completeQuest(pick);
                }

            } else {

                ScrewDriver pick = SpacebaseRun.hero.belongings.getItem(ScrewDriver.class);
                SpareBaseParts parts = SpacebaseRun.hero.belongings.getItem(SpareBaseParts.class);
                if (pick == null) {
                    tell(Messages.get(this, "lost_screw"));
                } else if (parts == null || parts.quantity() < 15) {
                    tell(Messages.get(this, "parts_2"));
                } else {
                    parts.detachAll(SpacebaseRun.hero.belongings.backpack);
                    completeQuest(pick);
                }

            }
        } else if (!Quest.reforged) {

            GameScene.show(new WndLeonardReward(this));

        } else {

            tell(Messages.get(this, "thanks", SpacebaseRun.hero.givenName()));

        }

        return false;
    }

    private void tell(String text) {
        GameScene.show(new WndQuest(this, text));
    }

    private void completeQuest(ScrewDriver tool) {
        if (tool.isEquipped(SpacebaseRun.hero)) {
            tool.doUnequip(SpacebaseRun.hero, false);
        }
        tool.detach(SpacebaseRun.hero.belongings.backpack);

        Quest.completed = true;
        Quest.reforged = false;

        GameScene.show(new WndQuest(this,
                Messages.get(this, "completed", SpacebaseRun.hero.givenName())) {
            @Override
            public void hide() {
                super.hide();
                GameScene.show(new WndLeonardReward(Leonard.this));
            }
        });
    }

    public static boolean canForge(Item item) {
        return !(item instanceof HoverPodBlaster) && item.isUpgradable();
    }

    public static String verify(Item item1, Item item2) {

        if (item1 == item2) {
            return Messages.get(Leonard.class, "same_item");
        }

        if (item1.getClass() != item2.getClass() && !canCombineWeapons(item1, item2)) {
            return Messages.get(Leonard.class, "diff_type");
        }

        if (!item1.isIdentified() || !item2.isIdentified()) {
            return Messages.get(Leonard.class, "un_ided");
        }

        if (item1.malfunctioning || item2.malfunctioning) {
            return Messages.get(Leonard.class, "malfunctioning");
        }

        if (item1.level() < 0 || item2.level() < 0) {
            return Messages.get(Leonard.class, "degraded");
        }

        if ((item1 instanceof MeleeWeapon && ((MeleeWeapon) item1).isMirrored())
                || (item2 instanceof MeleeWeapon && ((MeleeWeapon) item2).isMirrored())
                || !canForge(item1) || !canForge(item2)) {
            return Messages.get(Leonard.class, "cant_reforge");
        }

        return null;
    }

    private static boolean canCombineWeapons(Item first, Item second) {
        return (isForgeableMelee(first) && isForgeableMelee(second))
                || (first instanceof Blaster && second instanceof Blaster);
    }

    private static boolean isForgeableMelee(Item item) {
        return item instanceof MeleeWeapon && !(item instanceof DM3000Launcher);
    }

    public static int reforgeLevel(Item first, Item second) {
        return Math.max(first.level(), second.level()) + 1;
    }

    public static Item reforgeSurvivor(Item first, Item second) {
        if (first instanceof LoaderArm && !(second instanceof LoaderArm)) return first;
        if (second instanceof LoaderArm && !(first instanceof LoaderArm)) return second;

        Hero hero = SpacebaseRun.hero;
        if (hero != null && isForgeableMelee(first) && isForgeableMelee(second)
                && SpecialReforge.recipe(first, second) == null) {
            if (first.isEquipped(hero)) return first;
            if (second.isEquipped(hero)) return second;
        }
        if (first.level() != second.level()) return first.level() > second.level() ? first : second;
        if (first.getClass() != second.getClass() && isForgeableMelee(first) && isForgeableMelee(second)
                && ((MeleeWeapon) second).tier > ((MeleeWeapon) first).tier) {
            return second;
        }
        return first;
    }

    public static void upgrade(Item item1, Item item2) {
        upgrade(item1, item2, true);
    }

    public static boolean upgrade(Item item1, Item item2, boolean completeQuest) {

        if (item1 == null || item2 == null) return false;
        String error = verify(item1, item2);
        if (error != null) {
            GLog.w(error);
            return false;
        }

        Hero hero = SpacebaseRun.hero;
        if (!hero.isAlive()
                || !(item1.isEquipped(hero) || hero.belongings.backpack.contains(item1))
                || !(item2.isEquipped(hero) || hero.belongings.backpack.contains(item2))) {
            GLog.w(Messages.get(Leonard.class, "missing_items"));
            return false;
        }

        Item first = reforgeSurvivor(item1, item2);
        Item second = first == item1 ? item2 : item1;

        SpecialReforge recipe = SpecialReforge.recipe(first, second);
        if (recipe != null) {
            MeleeWeapon result = recipe.forge((MeleeWeapon) first);
            for (Item input : new Item[]{first, second}) {
                if (input.isEquipped(SpacebaseRun.hero)) {
                    ((EquipableItem) input).doUnequip(SpacebaseRun.hero, false);
                }
                input.detachAll(SpacebaseRun.hero.belongings.backpack);
            }
            if (!result.collect(SpacebaseRun.hero.belongings.backpack)) {
                SpacebaseRun.level.drop(result, SpacebaseRun.hero.pos).sprite.drop();
            }
            Badges.validateItemLevelAquired(result);
        } else {
            if (!canCombineWeapons(first, second) && first.isEquipped(hero)
                    && !((EquipableItem) first).doUnequip(hero, true, false)) {
                return false;
            }
            if (second.isEquipped(hero) && !((EquipableItem) second).doUnequip(hero, false, false)) {
                return false;
            }
            second.detachAll(hero.belongings.backpack);
            first.level(reforgeLevel(first, second)); //prevents on-upgrade effects like enhance/enhancement removal
            if (first instanceof HoverPod) ((HoverPod) first).reinforce();
            Badges.validateItemLevelAquired(first);
        }
        Sample.INSTANCE.play(Assets.SND_EVOKE);
        UpgradePatch.upgrade(hero);
        Item.evoke(hero);
        hero.spendAndNext(2f);

        if (completeQuest) {
            Quest.reforged = true;
            Journal.remove(Journal.Feature.TROLL);
        }
        return true;
    }

    @Override
    public int defenseSkill(Char enemy) {
        return isRunning() ? 4 : 1000;
    }

    @Override
    public void damage(int dmg, Object src) {
        if (isRunning()) super.damage(dmg, src);
    }

    @Override
    public void add(Buff buff) {
    }

    @Override
    public boolean reset() {
        return true;
    }

    public static class Quest {

        public static final int DRONE_PARTS_REQUIRED = 4;

        private static boolean spawned;

        private static boolean alternative;
        private static boolean given;
        private static boolean completed;
        private static boolean reforged;

        public static void reset() {
            spawned = false;
            given = false;
            completed = false;
            reforged = false;
        }

        public static boolean collectingDroneParts() {
            return spawned && alternative && given && !completed && !LastLevel.Rescue.leonardAboard();
        }

        public static void evacuate() {
            given = false;
            Journal.remove(Journal.Feature.TROLL);
        }

        public static void rewardCollected() {
            reforged = true;
            Journal.remove(Journal.Feature.TROLL);
        }

        private static void spawnDroneTargets() {
            for (int i = 0; i < DRONE_PARTS_REQUIRED; i++) {
                int cell = SpacebaseRun.level.randomRespawnCell();
                if (cell == -1) {
                    return;
                }

                SiphonDrone drone = new SiphonDrone();
                drone.pos = cell;
                GameScene.add(drone);
            }
        }

        private static final String NODE = "blacksmith";

        private static final String SPAWNED = "spawned";
        private static final String ALTERNATIVE = "alternative";
        private static final String GIVEN = "given";
        private static final String COMPLETED = "completed";
        private static final String REFORGED = "reforged";

        public static void storeInBundle(Bundle bundle) {

            Bundle node = new Bundle();

            node.put(SPAWNED, spawned);

            if (spawned) {
                node.put(ALTERNATIVE, alternative);
                node.put(GIVEN, given);
                node.put(COMPLETED, completed);
                node.put(REFORGED, reforged);
            }

            bundle.put(NODE, node);
        }

        public static void restoreFromBundle(Bundle bundle) {

            Bundle node = bundle.getBundle(NODE);

            if (!node.isNull() && (spawned = node.getBoolean(SPAWNED))) {
                alternative = node.getBoolean(ALTERNATIVE);
                given = node.getBoolean(GIVEN);
                completed = node.getBoolean(COMPLETED);
                reforged = node.getBoolean(REFORGED);
            } else {
                reset();
            }
        }

        public static boolean spawn(Collection<Room> rooms) {
            if (!spawned && SpacebaseRun.depth > 11 && Random.Int(15 - SpacebaseRun.depth) == 0) {

                Room leonard;
                for (Room r : rooms) {
                    if (r.type == Type.STANDARD && r.width() > 4 && r.height() > 4) {
                        leonard = r;
                        leonard.type = Type.LEONARD;

                        spawned = true;
                        alternative = Random.Int(2) == 0;

                        given = false;

                        break;
                    }
                }
            }
            return spawned;
        }
    }
}
