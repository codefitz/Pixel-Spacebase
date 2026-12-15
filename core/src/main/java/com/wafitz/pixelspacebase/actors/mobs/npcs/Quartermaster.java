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

import com.wafitz.pixelspacebase.Challenges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Journal;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.quest.CeremonialCandle;
import com.wafitz.pixelspacebase.items.quest.Embers;
import com.wafitz.pixelspacebase.items.quest.Lazer;
import com.wafitz.pixelspacebase.levels.SecurityBlockLevel;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.mines.HunterTrapper;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.QuartermasterSprite;
import com.wafitz.pixelspacebase.windows.WndQuest;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Collection;

public class Quartermaster extends NPC {

    {
        spriteClass = QuartermasterSprite.class;

        properties.add(Property.IMMOVABLE);
    }

    @Override
    protected boolean act() {
        throwItem();
        return super.act();
    }

    @Override
    public int defenseSkill(Char enemy) {
        return 1000;
    }

    @Override
    public void damage(int dmg, Object src) {
    }

    @Override
    public void add(Buff buff) {
    }

    @Override
    public boolean reset() {
        return true;
    }

    @Override
    public boolean interact() {

        sprite.turnTo(pos, SpacebaseRun.hero.pos);
        if (Quest.rewardClaimed()) {
            yell(Messages.get(this, "waiting"));
            return false;
        }
        if (Quest.given) {

            Item item;
            switch (Quest.type) {
                case 1:
                default:
                    item = SpacebaseRun.hero.belongings.getItem(Lazer.class);
                    break;
                case 2:
                    item = SpacebaseRun.hero.belongings.getItem(Embers.class);
                    break;
                case 3:
                    item = SpacebaseRun.hero.belongings.getItem(HunterTrapper.Device.class);
                    break;
            }

            if (item != null) {
                GameScene.show(new com.wafitz.pixelspacebase.windows.WndQuartermaster(this, item));
            } else {
                String msg = "";
                switch (Quest.type) {
                    case 1:
                        msg = Messages.get(this, "reminder_lazer", SpacebaseRun.hero.givenName());
                        break;
                    case 2:
                        msg = Messages.get(this, "reminder_ember", SpacebaseRun.hero.givenName());
                        break;
                    case 3:
                        msg = Messages.get(this, "reminder_device", SpacebaseRun.hero.givenName());
                        break;
                }
                GameScene.show(new WndQuest(this, msg));
            }

        } else {

            String msg1 = "";
            String msg2 = "";
            switch (SpacebaseRun.hero.heroClass) {
                case COMMANDER:
                    msg1 += Messages.get(this, "intro_commander");
                    break;
                case SHAPESHIFTER:
                    msg1 += Messages.get(this, "intro_shapeshifter");
                    break;
                case DM3000:
                    msg1 += Messages.get(this, "intro_dm3000", SpacebaseRun.hero.givenName());
                    break;
                case CAPTAIN:
                    msg1 += Messages.get(this, "intro_captain");
                    break;
            }

            msg1 += Messages.get(this, "intro_1");

            switch (Quest.type) {
                case 1:
                    msg2 += Messages.get(this, "intro_lazer");
                    break;
                case 2:
                    msg2 += Messages.get(this, "intro_ember");
                    break;
                case 3:
                    msg2 += Messages.get(this, "intro_device");
                    break;
            }

            msg2 += Messages.get(this, "intro_2");
            final String msg2final = msg2;
            final NPC quartermaster = this;

            GameScene.show(new WndQuest(quartermaster, msg1) {
                @Override
                public void hide() {
                    super.hide();
                    GameScene.show(new WndQuest(quartermaster, msg2final));
                }
            });

            Journal.add(Journal.Feature.GUNSMITH);
            Quest.given = true;
        }

        return false;
    }

    public static class Quest {

        private static int type;
        // 1 = corpse dust quest
        // 2 = elemental embers quest
        // 3 = bio-charge core quest

        private static boolean spawned;

        private static boolean given;

        public static Blaster blaster1;
        public static Blaster blaster2;

        public static void reset() {
            spawned = false;
            type = 0;

            blaster1 = null;
            blaster2 = null;
        }

        private static final String NODE = "gunsmith";

        private static final String SPAWNED = "spawned";
        private static final String TYPE = "type";
        private static final String GIVEN = "given";
        private static final String BLASTER1 = "blaster1";
        private static final String BLASTER2 = "blaster2";

        private static final String RITUALPOS = "ritualpos";

        public static void storeInBundle(Bundle bundle) {

            Bundle node = new Bundle();

            node.put(SPAWNED, spawned);

            if (spawned) {

                node.put(TYPE, type);

                node.put(GIVEN, given);

                node.put(BLASTER1, blaster1);
                node.put(BLASTER2, blaster2);

                if (type == 2) {
                    node.put(RITUALPOS, CeremonialCandle.ritualPos);
                }

            }

            bundle.put(NODE, node);
        }

        public static void restoreFromBundle(Bundle bundle) {

            Bundle node = bundle.getBundle(NODE);

            if (!node.isNull() && (spawned = node.getBoolean(SPAWNED))) {

                //TODO remove when pre-0.3.2 saves are no longer supported
                if (node.contains(TYPE)) {
                    type = node.getInt(TYPE);
                } else {
                    type = node.getBoolean("alternative") ? 1 : 3;
                }

                given = node.getBoolean(GIVEN);

                blaster1 = (Blaster) node.get(BLASTER1);
                blaster2 = (Blaster) node.get(BLASTER2);

                if (type == 2) {
                    CeremonialCandle.ritualPos = node.getInt(RITUALPOS);
                }

            } else {
                reset();
            }
        }

        public static boolean spawn(SecurityBlockLevel level, Room room, Collection<Room> rooms) {
            if (!spawned && (type != 0 || (SpacebaseRun.depth > 6 && Random.Int(10 - SpacebaseRun.depth) == 0))) {
                // decide between 1,2, or 3 for quest type.
                // but if the no herbalism challenge is enabled, only pick 1 or 2, no bio-charge core.
                if (type == 0)
                    type = Random.Int(SpacebaseRun.isChallenged(Challenges.NO_HERBALISM) ? 2 : 3) + 1;

                //note that we set the type but can fail here. This ensures that if a level needs to be re-generated
                //we don't re-roll the quest, it will try to assign itself to that new level with the same type.
                if (setRoom(rooms)) {
                    Quartermaster npc = new Quartermaster();
                    do {
                        npc.pos = level.pointToCell(room.random());
                        //Quartermaster must never spawn in the center.
                        //If he does, and the room is 3x3, there is no room for the stairs.
                    } while (npc.pos == level.pointToCell(room.center()));
                    level.mobs.add(npc);

                    spawned = true;

                    given = false;
                    blaster1 = (Blaster) Generator.random(Generator.Category.BLASTER);
                    blaster1.malfunctioning = false;
                    blaster1.identify();
                    blaster1.upgrade();

                    do {
                        blaster2 = (Blaster) Generator.random(Generator.Category.BLASTER);
                    } while (blaster2.getClass().equals(blaster1.getClass()));
                    blaster2.malfunctioning = false;
                    blaster2.identify();
                    blaster2.upgrade();

                    return true;
                } else {
                    return false;
                }
            } else {
                return true;
            }
        }

        private static boolean setRoom(Collection<Room> rooms) {
            Room questRoom = null;
            for (Room r : rooms) {
                if (r.type == Room.Type.STANDARD && r.width() > 5 && r.height() > 5) {
                    if (type == 2 || r.connected.size() == 1) {
                        questRoom = r;
                        break;
                    }
                }
            }

            if (questRoom == null) {
                return false;
            }

            switch (type) {
                case 1:
                default:
                    questRoom.type = Room.Type.MASS_GRAVE;
                    break;
                case 2:
                    questRoom.type = Room.Type.RITUAL_SITE;
                    break;
                case 3:
                    questRoom.type = Room.Type.ROT_GARDEN;
                    break;
            }

            return true;
        }

        public static boolean rewardClaimed() {
            return spawned && given && blaster1 == null && blaster2 == null;
        }

        public static void complete() {
            blaster1 = null;
            blaster2 = null;

            Journal.remove(Journal.Feature.GUNSMITH);
        }
    }
}
