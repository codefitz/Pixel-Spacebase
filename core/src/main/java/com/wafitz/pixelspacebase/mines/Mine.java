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
package com.wafitz.pixelspacebase.mines;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Shielding;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroSubClass;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.particles.SparkParticle;
import com.wafitz.pixelspacebase.items.MedigelDroplet;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.equippablemodules.FrontierTechShield;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class Mine implements Bundlable {

    public String mineName = Messages.get(this, "name");

    public int image;
    public int pos;
    protected boolean stimulant;

    public void mine() {
        mine(false);
    }

    public void mine(boolean deliberate) {
        Char ch = Actor.findChar(pos);
        if (!deliberate && ch == SpacebaseRun.hero && HoverPod.equipped(SpacebaseRun.hero) != null) return;

        if (ch instanceof Hero && ((Hero) ch).subClass == HeroSubClass.WARDEN) {
            Buff.affect(ch, Shielding.class).level(ch.HT / 3);
        }

        wither();
        activate();
    }

    public abstract void activate();

    public void wither() {
        SpacebaseRun.level.uproot(pos);
        int terrain = SpacebaseRun.level.map[pos];
        if (terrain == Terrain.EMPTY || terrain == Terrain.LIGHTEDVENT ||
                terrain == Terrain.EMBERS || terrain == Terrain.EMPTY_DECO) {
            Level.set(pos, Terrain.SPENT_MINE);
            GameScene.updateMap(pos);
        }

        if (SpacebaseRun.visible[pos]) {
            CellEmitter.get(pos).burst(SparkParticle.FACTORY, 6);
        }

        if (SpacebaseRun.hero.subClass == HeroSubClass.WARDEN) {

            int naturalismLevel = 0;
            FrontierTechShield.Naturalism naturalism = SpacebaseRun.hero.buff(FrontierTechShield.Naturalism.class);
            if (naturalism != null) {
                naturalismLevel = naturalism.itemLevel() + 1;
            }

            if (Random.Int(5 - (naturalismLevel / 2)) == 0) {
                Item device = Generator.random(Generator.Category.DEVICE);

                if (device instanceof AlienEgg.Device) {
                    if (Random.Int(15) - SpacebaseRun.limitedDrops.alienTechDevice.count >= 0) {
                        SpacebaseRun.level.drop(device, pos).sprite.drop();
                        SpacebaseRun.limitedDrops.alienTechDevice.count++;
                    }
                } else
                    SpacebaseRun.level.drop(device, pos).sprite.drop();
            }
            if (Random.Int(5 - naturalismLevel) == 0) {
                SpacebaseRun.level.drop(new MedigelDroplet(), pos).sprite.drop();
            }
        }
    }

    private static final String POS = "pos";

    @Override
    public void restoreFromBundle(Bundle bundle) {
        pos = bundle.getInt(POS);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put(POS, pos);
    }

    public String desc() {
        return Messages.get(this, "desc");
    }

    public static class Device extends Item {

        static final String AC_SET = "SET";
        static final String AC_USE = "USE";

        protected static final float TIME_TO_SET_MINE = 1f;

        {
            stackable = true;
            defaultAction = AC_SET;
        }

        protected Class<? extends Mine> mineClass;

        public Class<? extends Item> craftingClass;

        @Override
        public ArrayList<String> actions(Hero hero) {
            ArrayList<String> actions = super.actions(hero);
            actions.remove(AC_THROW);
            actions.add(AC_SET);
            return actions;
        }

        @Override
        protected void onThrow(int cell) {
            if (SpacebaseRun.level.map[cell] == Terrain.CRAFTING || Level.pit[cell] || SpacebaseRun.level.vents.get(cell) != null) {
                super.onThrow(cell);
            } else {
                SpacebaseRun.level.mine(this, cell);
            }
        }

        @Override
        public void execute(Hero hero, String action) {

            if (action.equals(AC_THROW)) action = AC_SET;

            super.execute(hero, action);

            if (action.equals(AC_SET)) {

                hero.spend(TIME_TO_SET_MINE);
                hero.busy();
                ((Device) detach(hero.belongings.backpack)).onThrow(hero.pos);

                hero.sprite.operate(hero.pos);

            }
        }

        public Mine couch(int pos) {
            try {
                if (SpacebaseRun.visible[pos]) {
                    Sample.INSTANCE.play(Assets.SND_PLANT);
                }
                Mine mine = mineClass.newInstance();
                mine.pos = pos;
                return mine;
            } catch (Exception e) {
                PixelSpacebase.reportException(e);
                return null;
            }
        }

        @Override
        public boolean isUpgradable() {
            return false;
        }

        @Override
        public boolean isIdentified() {
            return true;
        }

        @Override
        public int cost() {
            return 10 * quantity;
        }

        @Override
        public String desc() {
            return Messages.get(mineClass, "desc");
        }

        public String minename() {
            return Messages.get(mineClass, "name");
        }

        @Override
        public String info() {
            return Messages.get(Device.class, "info", name(), desc(), minename());
        }

        @Override
        public boolean goesInOrdnanceKit() {
            return true;
        }
    }

    public static class StimulantDevice extends Device {

        {
            defaultAction = AC_USE;
        }

        @Override
        public ArrayList<String> actions(Hero hero) {
            ArrayList<String> actions = super.actions(hero);
            actions.remove(AC_THROW);
            actions.remove(AC_SET);
            actions.add(AC_USE);
            return actions;
        }

        @Override
        public void execute(Hero hero, String action) {
            super.execute(hero, action);

            if (action.equals(AC_USE)) {
                hero.preserveShapeshiftForNextSpend();
                hero.spend(TIME_TO_SET_MINE);
                hero.busy();

                detach(hero.belongings.backpack);
                Mine mine = couch(hero.pos);
                if (mine != null) {
                    mine.stimulant = true;
                    mine.activate();
                }

                hero.sprite.operate(hero.pos);
            }
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc");
        }

        @Override
        public String info() {
            return Messages.get(StimulantDevice.class, "info", name(), desc());
        }

        @Override
        public boolean goesInOrdnanceKit() {
            return false;
        }

        @Override
        public boolean goesInPlasmidKit() {
            return true;
        }
    }
}
