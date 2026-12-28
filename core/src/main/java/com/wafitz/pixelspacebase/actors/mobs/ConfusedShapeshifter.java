/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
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
package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.Pushing;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.QuantumChest;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.items.upgrades.PsionicBlastUpgrade;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ConfusedShapeshifterSprite;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;

public class ConfusedShapeshifter extends Mob {

    private int level;

    {
        spriteClass = ConfusedShapeshifterSprite.class;

        properties.add(Property.DEMONIC);
    }

    public ArrayList<Item> items;

    private static final String LEVEL = "level";
    private static final String ITEMS = "items";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(ITEMS, items);
        bundle.put(LEVEL, level);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void restoreFromBundle(Bundle bundle) {
        items = new ArrayList<>((Collection<Item>) ((Collection<?>) bundle.getCollection(ITEMS)));
        adjustStats(bundle.getInt(LEVEL));
        super.restoreFromBundle(bundle);
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(HT / 10, HT / 4);
    }

    @Override
    public int attackSkill(Char target) {
        return 9 + level;
    }

    public void adjustStats(int level) {
        this.level = level;

        HP = HT = (1 + level) * 6;
        EXP = 2 + 2 * (level - 1) / 5;
        defenseSkill = attackSkill(null) / 2;

        enemySeen = true;
    }

    @Override
    public void die(Object cause) {

        super.die(cause);

        if (items != null) {
            for (Item item : items) {
                SpacebaseRun.level.drop(item, pos).sprite.drop();
            }
        }
    }

    @Override
    public boolean reset() {
        state = WANDERING;
        return true;
    }

    public static boolean guardsQuantumChest(List<Item> items) {
        for (Item item : items) {
            if (item instanceof QuantumChest) return true;
        }
        return false;
    }

    static ConfusedShapeshifter fromChest(List<Item> items, int depth) {
        ConfusedShapeshifter m = guardsQuantumChest(items) ? new RedShapeshifter() : new ConfusedShapeshifter();
        m.items = new ArrayList<>(items);
        m.adjustStats(depth);
        return m;
    }

    public static ConfusedShapeshifter spawnAt(int pos, List<Item> items) {
        Char ch = Actor.findChar(pos);
        if (ch != null) {
            ArrayList<Integer> candidates = new ArrayList<>();
            for (int n : PathFinder.NEIGHBOURS8) {
                int cell = pos + n;
                if ((Level.passable[cell] || Level.avoid[cell]) && Actor.findChar(cell) == null) {
                    candidates.add(cell);
                }
            }
            if (candidates.size() > 0) {
                int newPos = Random.element(candidates);
                Actor.addDelayed(new Pushing(ch, ch.pos, newPos), -1);

                ch.pos = newPos;
                // trigger traps, doors, vents, etc. for the displaced character
                if (ch instanceof Mob) {
                    SpacebaseRun.level.mobPress((Mob) ch);
                } else {
                    SpacebaseRun.level.press(newPos, ch);
                }
            } else {
                return null;
            }
        }

        ConfusedShapeshifter m = fromChest(items, SpacebaseRun.depth);
        m.pos = pos;
        m.state = m.HUNTING;
        GameScene.add(m, 1);

        m.sprite.turnTo(pos, SpacebaseRun.hero.pos);

        if (SpacebaseRun.visible[m.pos]) {
            CellEmitter.get(pos).burst(Speck.factory(Speck.STAR), 10);
            Sample.INSTANCE.play(Assets.SND_MIMIC);
        }

        if (m instanceof RedShapeshifter) {
            GameScene.show(new WndMessage(Messages.get(m, "reveal")));
            return m;
        }

        //generate an extra reward for killing the mimic
        switch (Random.Int(5)) {
            case 0:
            case 1:
                m.items.add(new Parts().random());
                break;
            case 2:
                m.items.add(Generator.randomArmor().identify());
                break;
            case 3:
                m.items.add(Generator.randomWeapon().identify());
                break;
            case 4:
                m.items.add(Generator.random(Generator.Category.MODULE).identify());
                break;
        }

        return m;
    }

    private static final HashSet<Class<?>> IMMUNITIES = new HashSet<>();

    static {
        IMMUNITIES.add(PsionicBlastUpgrade.class);
    }

    @Override
    public HashSet<Class<?>> immunities() {
        return IMMUNITIES;
    }
}
