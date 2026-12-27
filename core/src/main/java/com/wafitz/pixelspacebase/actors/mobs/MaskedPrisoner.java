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
package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.ToxicGas;
import com.wafitz.pixelspacebase.actors.buffs.LockedFloor;
import com.wafitz.pixelspacebase.actors.buffs.Poison;
import com.wafitz.pixelspacebase.actors.hero.HeroSubClass;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.items.PhaseRifle;
import com.wafitz.pixelspacebase.items.TrainingManual;
import com.wafitz.pixelspacebase.items.equippablemodules.PortableMaker;
import com.wafitz.pixelspacebase.items.upgrades.MappingUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.PsionicBlastUpgrade;
import com.wafitz.pixelspacebase.items.weapon.enhancements.Grim;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.SecurityBossLevel;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.levels.vents.SpearVent;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.MaskedPrisonerSprite;
import com.wafitz.pixelspacebase.ui.BossHealthBar;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.HashSet;

public class MaskedPrisoner extends Mob {

    {
        spriteClass = MaskedPrisonerSprite.class;

        HP = HT = 120;
        EXP = 20;
        defenseSkill = 20;

        HUNTING = new Hunting();

        flying = true; //doesn't literally fly, but he is fleet-of-foot enough to avoid hazards

        properties.add(Property.BOSS);
    }

    @Override
    protected void onAdd() {
        //when he's removed and re-added to the fight, his time is always set to now.
        spend(-cooldown());
        super.onAdd();
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(6, 20);
    }

    @Override
    public int attackSkill(Char target) {
        return 20;
    }

    @Override
    public int drRoll() {
        return Random.NormalIntRange(0, 5);
    }

    @Override
    public void damage(int dmg, Object src) {

        int beforeHitHP = HP;
        super.damage(dmg, src);
        dmg = beforeHitHP - HP;

        LockedFloor lock = SpacebaseRun.hero.buff(LockedFloor.class);
        if (lock != null) {
            int multiple = beforeHitHP > HT / 2 ? 1 : 4;
            lock.addTime(dmg * multiple);
        }

        //phase 2 of the fight is over
        if (HP == 0 && beforeHitHP <= HT / 2) {
            ((SecurityBossLevel) SpacebaseRun.level).progress();
            return;
        }

        int hpBracket = beforeHitHP > HT / 2 ? 12 : 20;

        //phase 1 of the fight is over
        if (beforeHitHP > HT / 2 && HP <= HT / 2) {
            HP = src instanceof PhaseRifle ? HT / 2 : (HT / 2) - 1;
            if (!Statistics.yGone()) {
                GLog.n("%s: \"%s\" ", Messages.get(Y.class, "name"), Messages.get(Y.class, this instanceof CaptainBoss ? "captain_interesting" : "masked_prisoner_interesting"));
            }
            ((SecurityBossLevel) SpacebaseRun.level).progress();
            BossHealthBar.bleed(true);

            //if masked prisoner has lost a certain amount of hp, jump
        } else if (beforeHitHP / hpBracket != HP / hpBracket) {
            jump();
        }
    }

    @Override
    public boolean isAlive() {
        return SpacebaseRun.level.mobs.contains(this); //MaskedPrisoner has special death rules, see prisonbosslevel.progress()
    }

    @Override
    public void die(Object cause) {

        if (SpacebaseRun.hero.subClass == HeroSubClass.NONE) {
            SpacebaseRun.level.drop(new TrainingManual(), pos).sprite.drop();
        }

        resolveFight(cause);

        Badges.validateBossSlain();

        PortableMaker beacon = SpacebaseRun.hero.belongings.getItem(PortableMaker.class);
        if (beacon != null) {
            beacon.upgrade();
        }

        yell(Messages.get(this, "defeated"));
        com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.bossVictory();
    }

    protected void resolveFight(Object cause) {
        GameScene.bossSlain();
        super.die(cause);
    }

    @Override
    protected boolean canAttack(Char enemy) {
        return new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
    }

    //masked prisoner's attack is always visible
    @Override
    protected boolean doAttack(Char enemy) {
        if (enemy == SpacebaseRun.hero)
            SpacebaseRun.hero.resting = false;
        sprite.attack(enemy.pos);
        spend(attackDelay());
        return true;
    }

    private void jump() {

        for (int i = 0; i < 4; i++) {
            int ventPos;
            do {
                ventPos = Random.Int(SpacebaseRun.level.length());
            } while (!Level.fieldOfView[ventPos] || Level.solid[ventPos]);

            if (SpacebaseRun.level.map[ventPos] == Terrain.INACTIVE_VENT) {
                SpacebaseRun.level.setVent(new SpearVent().reveal(), ventPos);
                Level.set(ventPos, Terrain.VENT);
                MappingUpgrade.discover(ventPos);
            }
        }

        if (enemy == null) enemy = chooseEnemy();

        int newPos;
        //if we're in phase 1, want to warp around within the room
        if (HP > HT / 2) {
            // A small rotunda can run out of free vents. Select uniformly from those left.
            newPos = -1;
            int choices = 0;
            for (int cell = 0; cell < SpacebaseRun.level.length(); cell++) {
                int tile = SpacebaseRun.level.map[cell];
                if ((tile == Terrain.INACTIVE_VENT || tile == Terrain.VENT)
                        && !Level.solid[cell] && !SpacebaseRun.level.adjacent(cell, enemy.pos)
                        && Actor.findChar(cell) == null && Random.Int(++choices) == 0) {
                    newPos = cell;
                }
            }
            if (newPos == -1) return;

            //otherwise go wherever, as long as it's a little bit away
        } else {
            do {
                newPos = Random.Int(SpacebaseRun.level.length());
            } while (
                    Level.solid[newPos] ||
                            SpacebaseRun.level.distance(newPos, enemy.pos) < 8 ||
                            Actor.findChar(newPos) != null);
        }

        if (SpacebaseRun.visible[pos]) CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);


        sprite.move(pos, newPos);
        move(newPos);

        if (SpacebaseRun.visible[newPos]) CellEmitter.get(newPos).burst(Speck.factory(Speck.WOOL), 6);
        Sample.INSTANCE.play(Assets.SND_PUFF);

        spend(1 / speed());
    }

    @Override
    public void notice() {
        super.notice();
        BossHealthBar.assignBoss(this);
        if (HP <= HT / 2) BossHealthBar.bleed(true);
        if (HP == HT) {
            yell(Messages.get(this, "notice_mine", SpacebaseRun.hero.givenName()));
        } else {
            yell(Messages.get(this, "notice_face", SpacebaseRun.hero.givenName()));
        }
    }

    private static final HashSet<Class<?>> RESISTANCES = new HashSet<>();

    static {
        RESISTANCES.add(ToxicGas.class);
        RESISTANCES.add(Poison.class);
        RESISTANCES.add(Grim.class);
        RESISTANCES.add(PsionicBlastUpgrade.class);
    }

    @Override
    public HashSet<Class<?>> resistances() {
        return RESISTANCES;
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (HT == 1) {
            // Old test saves reached the maze with -1 HP.
            HT = 120;
            HP = HP > 0 ? HT : HT / 2 - 1;
        }
        BossHealthBar.assignBoss(this);
        if (HP <= HT / 2) BossHealthBar.bleed(true);
    }

    //masked prisoner is always hunting
    private class Hunting extends Mob.Hunting {

        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            enemySeen = enemyInFOV;
            if (enemyInFOV && !isCharmedBy(enemy) && canAttack(enemy)) {

                return doAttack(enemy);

            } else {

                if (SpacebaseRun.level instanceof SecurityBossLevel
                        && ((SecurityBossLevel) SpacebaseRun.level).prisonFight()) {
                    target = SpacebaseRun.hero.pos;
                    int oldPos = pos;
                    if (getCloser(target)) {
                        spend(1 / speed());
                        return moveSprite(oldPos, pos);
                    }
                } else if (enemyInFOV) {
                    target = enemy.pos;
                } else {
                    chooseEnemy();
                    target = enemy.pos;
                }

                spend(TICK);
                return true;

            }
        }
    }
}
