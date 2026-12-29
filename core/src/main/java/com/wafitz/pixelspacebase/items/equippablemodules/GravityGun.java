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

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Cripple;
import com.wafitz.pixelspacebase.actors.buffs.LockedFloor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.effects.GravityTether;
import com.wafitz.pixelspacebase.effects.Halo;
import com.wafitz.pixelspacebase.effects.Pushing;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.features.Chasm;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.CellSelector;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.ui.QuickSlotButton;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class GravityGun extends EquippableModule {

    private static final String AC_SHOOT = "SHOOT";

    {
        image = ItemSpriteSheet.GRAVITY_GUN;

        levelCap = 5;
        exp = 0;

        charge = 5;

        defaultAction = AC_SHOOT;
        usesTargeting = true;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (isEquipped(hero) && charge > 0 && !malfunctioning)
            actions.add(AC_SHOOT);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {

        super.execute(hero, action);

        if (action.equals(AC_SHOOT)) {

            curUser = hero;

            if (!isEquipped(hero)) {
                GLog.i(Messages.get(EquippableModule.class, "need_to_equip"));
                QuickSlotButton.cancel();

            } else if (charge < 1) {
                GLog.i(Messages.get(this, "no_charge"));
                QuickSlotButton.cancel();

            } else if (malfunctioning) {
                GLog.w(Messages.get(this, "malfunctioning"));
                QuickSlotButton.cancel();

            } else {
                GameScene.selectCell(caster);
            }

        }
    }

    private CellSelector.Listener caster = new CellSelector.Listener() {

        @Override
        public void onSelect(Integer target) {
            if (target == null) return;
            Level deck = SpacebaseRun.level;
            if (SpacebaseRun.visible[target] || deck.visited[target] || deck.mapped[target]) {
                Char occupant = Actor.findChar(target);
                if (occupant != null && occupant != curUser) {
                    if (!(occupant instanceof Mob) || !canLift((Mob) occupant)) {
                        GLog.w(Messages.get(GravityGun.class, "cant_pull"));
                        return;
                    }
                    QuickSlotButton.cancel();
                    curUser.sprite.parent.add(new GravityTether(curUser.pos, target, null));
                    GameScene.selectCell(new ThrowTarget(curUser, (Mob) occupant));
                    return;
                }

                Heap heap = deck.heaps.get(target);
                if (heap != null && heap.type == Heap.Type.HEAP && heap.peek() != null) {
                    grab(curUser, heap);
                    return;
                }

                //ballistica does not go through walls on pre-rework boss arenas
                int missileProperties = (SpacebaseRun.depth == 10 || SpacebaseRun.depth == 15 || SpacebaseRun.depth == 20 || SpacebaseRun.depth == 25) ?
                        Ballistica.PROJECTILE : Ballistica.STOP_CHARS | Ballistica.STOP_TARGET;

                final Ballistica pull = new Ballistica(curUser.pos, target, missileProperties);

                // Keep the wall grapple, but never pull an intervening character.
                if (Actor.findChar(pull.collisionPos) != null) {
                    GLog.i(Messages.get(GravityGun.class, "nothing_to_grab"));
                } else if (Level.solid[pull.path.get(pull.dist)]
                        || (pull.dist > 0 && Level.solid[pull.path.get(pull.dist - 1)])
                        || (pull.path.size() > pull.dist + 1 && Level.solid[pull.path.get(pull.dist + 1)])
                        //if the player is trying to grapple the edge of the map, let them.
                        || (pull.path.size() == pull.dist + 1)) {
                    int newPos = -1;
                    for (int i : pull.subPath(1, pull.dist)) {
                        if (!Level.solid[i] && Actor.findChar(i) == null) newPos = i;
                    }
                    if (newPos == -1) {
                        GLog.w(Messages.get(GravityGun.class, "does_nothing"));
                    } else {
                        final int newHeroPos = newPos;
                        int chargeUse = SpacebaseRun.level.distance(curUser.pos, newHeroPos);
                        if (chargeUse > charge) {
                            GLog.w(Messages.get(GravityGun.class, "no_charge"));
                            return;
                        } else {
                            charge -= chargeUse;
                            updateQuickslot();
                        }
                        curUser.busy();
                        curUser.sprite.parent.add(new GravityTether(curUser.pos, target, new Callback() {
                            public void call() {
                                Actor.add(new Pushing(curUser, curUser.pos, newHeroPos, new Callback() {
                                    public void call() {
                                        SpacebaseRun.level.press(newHeroPos, curUser);
                                    }
                                }));
                                curUser.spendAndNext(1f);
                                curUser.pos = newHeroPos;
                                SpacebaseRun.observe();
                                GameScene.updateFog();
                            }
                        }));
                    }

                } else {
                    GLog.i(Messages.get(GravityGun.class, "nothing_to_grab"));
                }

            }

        }

        @Override
        public String prompt() {
            return Messages.get(GravityGun.class, "prompt");
        }
    };

    void grab(Hero hero, Heap heap) {
        if (heap.peek().doPickUp(hero)) {
            heap.pickUp();
            charge--;
            updateQuickslot();
        }
    }

    static boolean canLift(Mob mob) {
        return mob.hostile && !mob.ally && mob.isAlive()
                && !mob.properties().contains(Char.Property.IMMOVABLE);
    }

    static boolean isVoid(int cell) {
        // The space backdrop includes unused map cells outside the hull.
        return Level.pit[cell] || !Level.discoverable[cell];
    }

    static boolean canLand(int cell) {
        Level deck = SpacebaseRun.level;
        return Actor.findChar(cell) == null && (isVoid(cell)
                || ((SpacebaseRun.visible[cell] || deck.visited[cell] || deck.mapped[cell])
                && !Level.solid[cell] && (Level.passable[cell] || Level.avoid[cell])));
    }

    void land(Hero hero, Mob enemy, int cell) {
        if (isVoid(cell)) {
            // Keep death effects and quest drops on the deck at the launch tile.
            Chasm.mobFall(enemy);
        } else {
            int damage = SpacebaseRun.level.distance(enemy.pos, cell) + level();
            enemy.pos = cell;
            enemy.damage(damage, hero);
            if (enemy.isAlive()) SpacebaseRun.level.press(cell, enemy);
        }
    }

    // The hero keeps the turn while aiming. Cancelling releases the target for free.
    private class ThrowTarget implements CellSelector.Listener {
        private final Hero hero;
        private final Mob enemy;

        ThrowTarget(Hero hero, Mob enemy) {
            this.hero = hero;
            this.enemy = enemy;
            enemy.sprite.parent.addToBack(new Halo(12, 0x55CCFF, 0.65f) {
                @Override
                public void update() {
                    if (!GameScene.isSelecting(ThrowTarget.this)) {
                        killAndErase();
                        return;
                    }
                    visible = enemy.sprite.visible;
                    point(enemy.sprite.x + enemy.sprite.width / 2, enemy.sprite.y + enemy.sprite.height / 2);
                    alpha(brightness + 0.2f * (float) Math.sin(Game.timeTotal * 5));
                }
            });
        }

        @Override
        public void onSelect(Integer cell) {
            if (cell == null) return;
            if (!canLand(cell)) {
                GLog.w(Messages.get(GravityGun.class, "invalid_landing"));
                GameScene.selectCell(new ThrowTarget(hero, enemy));
                return;
            }

            charge--;
            updateQuickslot();
            Actor.add(new Pushing(enemy, enemy.pos, cell, () -> land(hero, enemy, cell)));
            hero.spendAndNext(1f);
        }

        @Override
        public String prompt() {
            return Messages.get(GravityGun.class, "throw_prompt", enemy.name);
        }
    }

    @Override
    protected ModuleBuff passiveBuff() {
        return new gravityRecharge();
    }

    @Override
    public String desc() {
        String desc = super.desc();

        if (isEquipped(SpacebaseRun.hero)) {
            desc += "\n\n";
            if (malfunctioning)
                desc += Messages.get(this, "desc_malfunctioning");
            else
                desc += Messages.get(this, "desc_equipped");
        }
        return desc;
    }

    public class gravityRecharge extends ModuleBuff {

        @Override
        public boolean act() {
            int chargeTarget = 5 + (level() * 2);
            LockedFloor lock = target.buff(LockedFloor.class);
            if (charge < chargeTarget && !malfunctioning && (lock == null || lock.regenOn())) {
                partialCharge += 1 / (40f - (chargeTarget - charge) * 2f);
            } else if (malfunctioning && Random.Int(100) == 0) {
                Buff.prolong(target, Cripple.class, 10f);
            }

            if (partialCharge >= 1) {
                partialCharge--;
                charge++;
            }

            updateQuickslot();

            spend(TICK);

            return true;
        }

        public void gainExp(float levelPortion) {
            if (malfunctioning) return;

            exp += Math.round(levelPortion * 100);

            //past the soft charge cap, gaining  charge from leveling is slowed.
            if (charge > 5 + (level() * 2)) {
                levelPortion *= (5 + ((float) level() * 2)) / charge;
            }
            partialCharge += levelPortion * 10f;

            if (exp > 100 + level() * 50 && level() < levelCap) {
                exp -= 100 + level() * 50;
                GLog.p(Messages.get(this, "levelup"));
                upgrade();
            }

        }
    }
}
