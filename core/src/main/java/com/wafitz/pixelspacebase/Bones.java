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
package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.melee.MeleeWeapon;
import com.watabou.utils.Bundlable;
import java.io.FileNotFoundException;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.equippablemodules.EquippableModule;
import com.wafitz.pixelspacebase.items.weapon.missiles.MissileWeapon;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Iterator;

public class Bones {

    private static final String BONES_FILE = "bones.dat";

    private static final String LEVEL = "level";
    private static final String ITEM = "item";

    private static int depth = -1;
    private static Item item;

    // Separate from bones.dat, which is consumed on reaching the death deck.
    private static final String SALVAGE = "colony-salvage.dat";

    static ArrayList<Item> salvage(Iterable<Item> belongings) {
        ArrayList<Item> gear = new ArrayList<>();
        for (Item candidate : belongings) {
            if (!candidate.bones || candidate.unique || candidate.level() <= 0 || candidate.malfunctioning) continue;
            if (candidate instanceof Armor && !((Armor) candidate).hasMalfunctionEnhancement()
                    || candidate instanceof MeleeWeapon && !(candidate instanceof LoaderArm)
                    && !((MeleeWeapon) candidate).hasMalfunctionEnhance()) {
                gear.add(candidate);
                if (gear.size() == 3) break;
            }
        }
        return gear;
    }

    public static ArrayList<Item> colonyStock() {
        ArrayList<Item> gear = new ArrayList<>();
        if (SpacebaseRun.challenges != 0) return gear;
        try (InputStream input = Game.instance.openFileInput(SALVAGE)) {
            for (Bundlable saved : Bundle.read(input).getCollection(ITEM)) {
                if (!(saved instanceof Item)) continue;
                Item recovered = (Item) saved;
                recovered.reset();
                recovered.rescueLootJourney = recovered.rescueLootId = 0;
                gear.add(recovered.identify());
            }
        } catch (FileNotFoundException ignored) {
            // First visit before any losses.
        } catch (IOException error) {
            PixelSpacebase.reportException(error);
        }
        return gear;
    }

    public static void leave() {

        if (!Statistics.amuletObtained && SpacebaseRun.challenges == 0) {
            Bundle stock = new Bundle();
            stock.put(ITEM, salvage(SpacebaseRun.hero.belongings));
            try {
                SpacebaseRun.writeBundleAtomically(SALVAGE, stock);
            } catch (IOException error) {
                PixelSpacebase.reportException(error);
            }
        }

        depth = SpacebaseRun.depth;

        //heroes which have won the game, who die far above their farthest depth, or who are challenged drop no bones.
        if (Statistics.amuletObtained || (Statistics.deepestFloor - 5) >= depth || SpacebaseRun.challenges > 0) {
            depth = -1;
            return;
        }

        item = pickItem(SpacebaseRun.hero);

        Bundle bundle = new Bundle();
        bundle.put(LEVEL, depth);
        bundle.put(ITEM, item);

        try {
            OutputStream output = Game.instance.openFileOutput(BONES_FILE, Game.MODE_PRIVATE);
            Bundle.write(bundle, output);
            output.close();
        } catch (IOException e) {
            PixelSpacebase.reportException(e);
        }
    }

    private static Item pickItem(Hero hero) {
        Item item = null;
        if (Random.Int(2) == 0) {
            switch (Random.Int(5)) {
                case 0:
                    item = hero.belongings.weapon;
                    break;
                case 1:
                    item = hero.belongings.armor;
                    break;
                case 2:
                    item = hero.belongings.misc1;
                    break;
                case 3:
                    item = hero.belongings.misc2;
                    break;
                case 4:
                    item = SpacebaseRun.quickslot.randomNonePlaceholder();
                    break;
            }
            if (item != null && !item.bones)
                return pickItem(hero);
        } else {

            Iterator<Item> iterator = hero.belongings.backpack.iterator();
            Item curItem;
            ArrayList<Item> items = new ArrayList<>();
            while (iterator.hasNext()) {
                curItem = iterator.next();
                if (curItem.bones)
                    items.add(curItem);
            }

            if (Random.Int(3) < items.size()) {
                item = Random.element(items);
                if (item.stackable) {
                    if (item instanceof MissileWeapon) {
                        item.quantity(Random.NormalIntRange(1, item.quantity()));
                    } else {
                        item.quantity(Random.NormalIntRange(1, (item.quantity() + 1) / 2));
                    }
                }
            }
        }
        if (item == null) {
            if (SpacebaseRun.parts > 50) {
                item = new Parts(Random.NormalIntRange(50, SpacebaseRun.parts));
            } else {
                item = new Parts(50);
            }
        }
        return item;
    }

    public static Item get() {
        if (SpacebaseRun.isRescueSideLevel()) return null;
        if (depth == -1) {

            try {
                InputStream input = Game.instance.openFileInput(BONES_FILE);
                Bundle bundle = Bundle.read(input);
                input.close();

                depth = bundle.getInt(LEVEL);
                item = (Item) bundle.get(ITEM);

                return get();

            } catch (IOException e) {
                return null;
            }

        } else {
            //heroes who are challenged cannot find bones
            if (depth == SpacebaseRun.depth && SpacebaseRun.challenges == 0) {
                Game.instance.deleteFile(BONES_FILE);
                depth = 0;

                if (item instanceof EquippableModule) {
                    if (Generator.removeEquippableModule((EquippableModule) item)) {
                        try {
                            EquippableModule artifact = (EquippableModule) item.getClass().newInstance();
                            //caps displayed artifact level
                            artifact.transferUpgrade(Math.min(
                                    item.visiblyUpgraded(),
                                    1 + ((SpacebaseRun.depth * 3) / 10)));

                            artifact.malfunctioning = true;
                            artifact.malfunctioningKnown = true;

                            return artifact;
                        } catch (Exception e) {
                            PixelSpacebase.reportException(e);
                            return new Parts(item.cost());
                        }
                    } else {
                        return new Parts(item.cost());
                    }
                }

                if (item.isUpgradable()) {
                    item.malfunctioning = true;
                    item.malfunctioningKnown = true;
                    if (item.isUpgradable()) {
                        //gain 1 level every 3.333 floors down plus one additional level.
                        int lvl = 1 + ((SpacebaseRun.depth * 3) / 10);
                        if (lvl < item.level()) {
                            item.degrade(item.level() - lvl);
                        }
                        item.levelKnown = false;
                    }
                }

                item.reset();

                return item;
            } else {
                return null;
            }
        }
    }
}
