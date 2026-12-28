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
package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Camoflage;
import com.wafitz.pixelspacebase.actors.buffs.LockedFloor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.upgrades.PhaseShiftUpgrade;
import com.wafitz.pixelspacebase.levels.LastLevel.Rescue;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.features.Chasm;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.CellSelector;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.scenes.InterlevelScene;
import com.wafitz.pixelspacebase.sprites.ItemSprite.Glowing;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.ui.QuickSlotButton;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class PortableMaker extends EquippableModule {

    private static final float TIME_TO_USE = 1;

    private static final String AC_ZAP = "ZAP";
    private static final String AC_SET = "SET";
    private static final String AC_RETURN = "RETURN";
    private static final String AC_UNSET = "UNSET";

    public int returnDepth = -1;
    private int returnPos;

    {
        image = ItemSpriteSheet.PORTABLE_MAKER;

        levelCap = 3;

        charge = 0;
        chargeCap = 3 + level();

        defaultAction = AC_ZAP;
    }

    private static final String DEPTH = "depth";
    private static final String POS = "pos";

    public static PortableMaker fullyCharged() {
        PortableMaker tunneler = new PortableMaker();
        tunneler.charge = tunneler.chargeCap;
        return tunneler;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        if (Rescue.isPaired()) return;
        bundle.put(DEPTH, returnDepth);
        if (returnDepth != -1) {
            bundle.put(POS, returnPos);
        }
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        returnDepth = bundle.contains(DEPTH) ? bundle.getInt(DEPTH) : -1;
        returnPos = bundle.getInt(POS);
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (Rescue.isPaired()) {
            actions.add(AC_RETURN);
            return actions;
        }
        actions.add(AC_ZAP);
        actions.add(AC_SET);
        if (returnDepth != -1) {
            actions.add(AC_RETURN);
            actions.add(AC_UNSET);
        }
        return actions;
    }

    public void clearMarker() {
        returnDepth = -1;
        returnPos = 0;
    }

    @Override
    public void executeQuickslot(Hero hero) {
        if (Rescue.isPaired()) execute(hero, AC_RETURN);
        else super.executeQuickslot(hero);
    }

    @Override
    public void execute(Hero hero, String action) {

        if (SpacebaseRun.depth == 0 && (AC_SET.equals(action) || AC_RETURN.equals(action))) {
            GLog.w(Messages.get(this, "preventing"));
            return;
        }
        boolean paired = Rescue.isPaired();
        if (paired && (AC_SET.equals(action) || AC_UNSET.equals(action) || AC_ZAP.equals(action))) return;
        if (paired && AC_RETURN.equals(action)) {
            if (SpacebaseRun.isRescueSideLevel() || SpacebaseRun.level.locked) {
                GLog.w(Messages.get(this, "preventing"));
                return;
            }
            if (SpacebaseRun.depth == 26) {
                GLog.i(Messages.get(this, "at_bay"));
                return;
            }
        }
        super.execute(hero, action);

        if (AC_UNSET.equals(action)) {
            clearMarker();
            updateQuickslot();
            return;
        }

        if (!paired && AC_RETURN.equals(action) && returnDepth == -1) return;

        boolean markerAction = AC_SET.equals(action) || AC_RETURN.equals(action);
        if ((markerAction || AC_ZAP.equals(action)) && SpacebaseRun.bossLevel()) {
            if (markerAction) hero.spend(TIME_TO_USE);
            GLog.w(Messages.get(this, "preventing"));
            return;
        }

        if (markerAction) {
            for (int offset : PathFinder.NEIGHBOURS8) {
                if (Actor.findChar(hero.pos + offset) != null) {
                    GLog.w(Messages.get(this, "creatures"));
                    return;
                }
            }
        }

        if (AC_ZAP.equals(action)) {

            int chargesToUse = SpacebaseRun.depth > 20 ? 2 : 1;

            if (!isEquipped(hero)) {
                GLog.i(Messages.get(EquippableModule.class, "need_to_equip"));
                QuickSlotButton.cancel();

            } else if (charge < chargesToUse) {
                GLog.i(Messages.get(this, "no_charge"));
                QuickSlotButton.cancel();

            } else {
                selectDestination(hero, chargesToUse);
            }

        } else if (AC_SET.equals(action)) {

            returnDepth = SpacebaseRun.depth;
            returnPos = hero.pos;

            hero.spend(PortableMaker.TIME_TO_USE);
            hero.busy();

            hero.sprite.operate(hero.pos);
            Sample.INSTANCE.play(Assets.SND_BEACON);

            GLog.i(Messages.get(this, "return"));

        } else if (AC_RETURN.equals(action)) {

            if (SpacebaseRun.isRescueSideLevel()) {
                com.wafitz.pixelspacebase.actors.buffs.YRescueJourney ticket = hero.buff(
                        com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.class);
                if (ticket != null) ticket.requestReturn();
                return;
            }
            if (!paired && returnDepth == SpacebaseRun.depth) {
                if (returnPos != hero.pos && checkDestination(hero, returnPos)) {
                    tunnelTo(hero, returnPos, false);
                }
            } else {

                travel(paired ? 26 : returnDepth, paired ? -1 : returnPos);
            }


        }
    }

    public boolean spendRescueCharge() {
        if (charge < 1) return false;
        charge--;
        updateQuickslot();
        return true;
    }

    public static void returnToBay() {
        if (SpacebaseRun.isRescueSideLevel() || SpacebaseRun.level.locked) {
            GLog.w(Messages.get(PortableMaker.class, "preventing"));
        } else if (SpacebaseRun.depth == 26) {
            GLog.i(Messages.get(PortableMaker.class, "at_bay"));
        } else {
            travel(26, -1);
        }
    }

    private static void travel(int depth, int pos) {
        Buff buff = SpacebaseRun.hero.buff(TimeFolder.timeFreeze.class);
        if (buff != null) buff.detach();

        for (Mob mob : SpacebaseRun.level.mobs.toArray(new Mob[0]))
            if (mob instanceof HoloPad.HologramHero) mob.destroy();

        InterlevelScene.mode = InterlevelScene.Mode.RETURN;
        InterlevelScene.returnDepth = depth;
        InterlevelScene.returnPos = pos; // -1 lands at the deck exit (receiver).
        Game.switchScene(InterlevelScene.class);
    }

    private void selectDestination(Hero hero, int chargesToUse) {
        GameScene.selectCell(new CellSelector.Listener() {
            @Override
            public void onSelect(Integer target) {
                if (target == null || target == hero.pos || !checkDestination(hero, target)) return;

                Camoflage.dispel();
                charge -= chargesToUse;
                updateQuickslot();
                tunnelTo(hero, target, true);
            }

            @Override
            public String prompt() {
                return Messages.get(PortableMaker.class, "prompt");
            }
        });
    }

    private boolean checkDestination(Hero hero, int target) {
        if (target >= 0 && target < SpacebaseRun.level.length()
                && canLandAt(target, SpacebaseRun.level.insideMap(target), hero.flying)) {
            return true;
        }
        GLog.w(Messages.get(this, "tele_fail"));
        return false;
    }

    static boolean canLandAt(int target, boolean interior, boolean flying) {
        if (Level.solid[target] || Actor.findChar(target) != null) return false;
        if (Level.pit[target] && !flying) return true;
        return interior && (Level.passable[target] || Level.avoid[target]);
    }

    private void tunnelTo(Hero hero, int target, boolean spendTurn) {
        if (Level.pit[target] && !hero.flying) {
            if (spendTurn) hero.spend(TIME_TO_USE);
            Chasm.heroFall(target);
            return;
        }

        PhaseShiftUpgrade.appear(hero, target, true);
        SpacebaseRun.observe();
        GameScene.updateFog();
        if (spendTurn) hero.spendAndNext(TIME_TO_USE);
    }

    @Override
    protected ModuleBuff passiveBuff() {
        return new beaconRecharge();
    }

    @Override
    public Item upgrade() {
        if (level() == levelCap) return this;
        chargeCap++;
        GLog.p(Messages.get(this, "levelup"));
        return super.upgrade();
    }

    @Override
    public String desc() {
        if (Rescue.isPaired()) return Messages.get(this, "desc_paired");
        String desc = super.desc();
        if (returnDepth != -1) {
            desc += "\n\n" + Messages.get(this, "desc_set", returnDepth);
        }
        return desc;
    }

    private static final Glowing WHITE = new Glowing(0xFFFFFF);

    @Override
    public Glowing glowing() {
        return Rescue.isPaired() || returnDepth != -1 ? WHITE : null;
    }

    private class beaconRecharge extends ModuleBuff {
        @Override
        public boolean act() {
            LockedFloor lock = target.buff(LockedFloor.class);
            if (charge < chargeCap && !malfunctioning && (lock == null || lock.regenOn())) {
                partialCharge += 1 / (100f - (chargeCap - charge) * 10f);

                if (partialCharge >= 1) {
                    partialCharge--;
                    charge++;

                    if (charge == chargeCap) {
                        partialCharge = 0;
                    }
                }
            }

            updateQuickslot();
            spend(TICK);
            return true;
        }
    }
}
