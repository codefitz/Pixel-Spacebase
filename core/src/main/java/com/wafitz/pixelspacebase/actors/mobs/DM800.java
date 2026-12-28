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

import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.ToxicGas;
import com.wafitz.pixelspacebase.actors.buffs.LockedFloor;
import com.wafitz.pixelspacebase.actors.buffs.Terror;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.particles.FlameParticle;
import com.wafitz.pixelspacebase.effects.particles.SparkParticle;
import com.wafitz.pixelspacebase.items.equippablemodules.PortableMaker;
import com.wafitz.pixelspacebase.items.equippablemodules.StrongForcefield;
import com.wafitz.pixelspacebase.items.keys.MasterKeycard;
import com.wafitz.pixelspacebase.items.upgrades.PsionicBlastUpgrade;
import com.wafitz.pixelspacebase.items.weapon.enhancements.Grim;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.DM800Sprite;
import com.wafitz.pixelspacebase.ui.BossHealthBar;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.HashSet;

public class DM800 extends Mob {

    {
        spriteClass = DM800Sprite.class;

        HP = HT = 220;
        EXP = 30;
        defenseSkill = 18;

        HUNTING = new Hunting();

        loot = new StrongForcefield().identify();
        lootChance = 0.333f;

        properties.add(Property.BOSS);
        properties.add(Property.MACHINE);
    }

    private Ballistica beam;
    private int beamTarget = -1;
    private int beamCooldown = 2;
    private int laserCooldown = 0;
    public boolean beamCharged;

    public boolean isOverdrive() {
        return HP * 2 <= HT;
    }

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(18, 25);
    }

    @Override
    public int attackSkill(Char target) {
        return 28;
    }

    @Override
    public int drRoll() {
        return Random.NormalIntRange(2, 10);
    }

    @Override
    protected boolean canAttack(Char enemy) {
        if (beamCharged) {
            return true;
        }

        beam = null;
        beamTarget = -1;

        if (beamCooldown == 0 && enemy.invisible == 0 && Level.fieldOfView[enemy.pos]) {
            Ballistica aim = new Ballistica(pos, enemy.pos, Ballistica.STOP_TERRAIN);
            if (aim.subPath(1, aim.dist).contains(enemy.pos)) {
                beam = aim;
                beamTarget = aim.collisionPos;
                return true;
            }
        }

        if (laserCooldown == 0 && enemy.invisible == 0 && !SpacebaseRun.level.adjacent(pos, enemy.pos)) {
            Ballistica aim = new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE);
            if (aim.collisionPos == enemy.pos) {
                return true;
            }
        }

        return super.canAttack(enemy);
    }

    @Override
    protected boolean act() {
        if (state == FLEEING) {
            state = HUNTING;
        }
        if (beam == null && beamTarget != -1) {
            beam = new Ballistica(pos, beamTarget, Ballistica.STOP_TERRAIN);
            if (sprite != null) {
                sprite.turnTo(pos, beamTarget);
            }
        }
        if (beamCooldown > 0) {
            beamCooldown--;
        }
        if (laserCooldown > 0) {
            laserCooldown--;
        }
        return super.act();
    }

    @Override
    protected Char chooseEnemy() {
        if (beamCharged && enemy != null) return enemy;
        return super.chooseEnemy();
    }

    @Override
    protected boolean getCloser(int target) {
        if (!beamCharged) {
            beam = null;
            beamTarget = -1;
        }
        return super.getCloser(target);
    }

    @Override
    protected boolean doAttack(Char enemy) {
        if (beamCharged) {
            if (beam == null && beamTarget != -1) {
                beam = new Ballistica(pos, beamTarget, Ballistica.STOP_TERRAIN);
            }
            if (beam == null) {
                beamCharged = false;
                return super.doAttack(enemy);
            }

            spend(attackDelay());

            if (sprite != null && SpacebaseRun.visible != null && SpacebaseRun.visible[pos]) {
                ((DM800Sprite) sprite).fireLaser(beam.collisionPos, true);
                return false;
            } else {
                if (sprite != null && sprite.parent != null && SpacebaseRun.visible != null && SpacebaseRun.visible[beam.collisionPos]) {
                    ((DM800Sprite) sprite).showBeam(beam.collisionPos, true);
                }
                fireChargedLaser();
                return true;
            }
        }

        if (beamCooldown == 0 && beam != null) {
            beamCharged = true;
            beamTarget = beam.collisionPos;
            boolean visible = SpacebaseRun.visible != null && SpacebaseRun.visible[pos];
            if (sprite != null) {
                ((DM800Sprite) sprite).charge(enemy.pos);
                if (visible) {
                    sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "target_locked"));
                }
            }
            if (visible) {
                GLog.w(Messages.get(this, "lock_on"));
            }
            spend(attackDelay());
            return true;
        }

        if (!SpacebaseRun.level.adjacent(pos, enemy.pos)) {
            spend(attackDelay());

            if (sprite != null && SpacebaseRun.visible != null && SpacebaseRun.visible[pos]) {
                ((DM800Sprite) sprite).fireLaser(enemy.pos, false);
                return false;
            } else {
                if (sprite != null && sprite.parent != null && SpacebaseRun.visible != null && SpacebaseRun.visible[enemy.pos]) {
                    ((DM800Sprite) sprite).showBeam(enemy.pos, false);
                }
                fireQuickLaser(enemy);
                return true;
            }
        }

        return super.doAttack(enemy);
    }

    public void onQuickLaserComplete() {
        fireQuickLaser(enemy);
    }

    void fireQuickLaser(Char target) {
        laserCooldown = isOverdrive() ? 1 : 2;

        if (target != null && target.isAlive()) {
            if (hit(this, target, true)) {
                int dmg = isOverdrive()
                        ? Random.NormalIntRange(16, 24)
                        : Random.NormalIntRange(14, 21);
                target.damage(dmg, this);

                if (SpacebaseRun.visible != null && SpacebaseRun.visible[target.pos] && target.sprite != null) {
                    target.sprite.flash();
                    CellEmitter.center(target.pos).burst(SparkParticle.FACTORY, 6);
                }

                if (!target.isAlive() && target == SpacebaseRun.hero) {
                    SpacebaseRun.fail(getClass());
                    GLog.n(Messages.get(this, "laser_kill"));
                }
            } else if (target.sprite != null) {
                target.sprite.showStatus(CharSprite.NEUTRAL, target.defenseVerb());
            }
        }

        if (sprite != null) {
            sprite.idle();
        }
    }

    public void fireChargedLaser() {
        if (!beamCharged || beam == null) {
            return;
        }

        beamCharged = false;
        beamCooldown = isOverdrive() ? Random.IntRange(2, 4) : Random.IntRange(4, 6);
        laserCooldown = Math.max(laserCooldown, 1);

        boolean terrainAffected = false;

        for (int cell : beam.subPath(1, beam.dist)) {
            if (Level.flamable != null && Level.flamable[cell]) {
                SpacebaseRun.level.destroy(cell);
                GameScene.updateMap(cell);
                terrainAffected = true;
            }

            if (SpacebaseRun.visible != null && SpacebaseRun.visible[cell]) {
                CellEmitter.center(cell).burst(SparkParticle.FACTORY, 3);
            }

            Char ch = Actor.findChar(cell);
            if (ch == null) {
                continue;
            }

            if (hit(this, ch, true)) {
                ch.damage(Random.NormalIntRange(24, 34), this);

                if (SpacebaseRun.visible != null && SpacebaseRun.visible[cell] && ch.sprite != null) {
                    ch.sprite.flash();
                    CellEmitter.center(cell).burst(FlameParticle.FACTORY, 4);
                }

                if (!ch.isAlive() && ch == SpacebaseRun.hero) {
                    SpacebaseRun.fail(getClass());
                    GLog.n(Messages.get(this, "laser_kill"));
                }
            } else if (ch.sprite != null) {
                ch.sprite.showStatus(CharSprite.NEUTRAL, ch.defenseVerb());
            }
        }

        if (terrainAffected) {
            SpacebaseRun.observe();
        }

        if (Camera.main != null) {
            Camera.main.shake(2, 0.3f);
        }

        beam = null;
        beamTarget = -1;
        if (sprite != null) {
            sprite.idle();
        }
    }

    @Override
    public void damage(int dmg, Object src) {
        boolean wasOverdrive = isOverdrive();
        super.damage(dmg, src);

        if (isAlive() && !wasOverdrive && isOverdrive()) {
            BossHealthBar.bleed(true);
            beamCooldown = Math.min(beamCooldown, 1);
            laserCooldown = 0;
            yell(Messages.get(this, "overdrive"));
        }

        if (SpacebaseRun.hero != null) {
            LockedFloor lock = SpacebaseRun.hero.buff(LockedFloor.class);
            if (lock != null && (src == null || !immunities().contains(src.getClass()))) {
                lock.addTime(dmg * 1.5f);
            }
        }
    }

    @Override
    public void die(Object cause) {
        super.die(cause);

        GameScene.bossSlain();
        SpacebaseRun.level.drop(new MasterKeycard(SpacebaseRun.depth), pos).sprite.drop();

        Badges.validateBossSlain();

        PortableMaker beacon = SpacebaseRun.hero.belongings.getItem(PortableMaker.class);
        if (beacon != null) {
            beacon.upgrade();
        }

        yell(Messages.get(this, "defeated"));
        com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.bossVictory();
    }

    @Override
    public void notice() {
        super.notice();
        BossHealthBar.assignBoss(this);
        if (isOverdrive()) {
            BossHealthBar.bleed(true);
        }
        yell(Messages.get(this, "notice"));
    }

    private static final String BEAM_TARGET = "beamTarget";
    private static final String BEAM_COOLDOWN = "beamCooldown";
    private static final String LASER_COOLDOWN = "laserCooldown";
    private static final String BEAM_CHARGED = "beamCharged";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(BEAM_TARGET, beamTarget);
        bundle.put(BEAM_COOLDOWN, beamCooldown);
        bundle.put(LASER_COOLDOWN, laserCooldown);
        bundle.put(BEAM_CHARGED, beamCharged);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (bundle.contains(BEAM_TARGET)) {
            beamTarget = bundle.getInt(BEAM_TARGET);
        }
        beamCooldown = bundle.getInt(BEAM_COOLDOWN);
        laserCooldown = bundle.getInt(LASER_COOLDOWN);
        beamCharged = bundle.getBoolean(BEAM_CHARGED);
        BossHealthBar.assignBoss(this);
        if (isOverdrive()) {
            BossHealthBar.bleed(true);
        }
    }

    private static final HashSet<Class<?>> RESISTANCES = new HashSet<>();

    static {
        RESISTANCES.add(Grim.class);
        RESISTANCES.add(PsionicBlastUpgrade.class);
    }

    @Override
    public HashSet<Class<?>> resistances() {
        return RESISTANCES;
    }

    private static final HashSet<Class<?>> IMMUNITIES = new HashSet<>();

    static {
        IMMUNITIES.add(ToxicGas.class);
        IMMUNITIES.add(Terror.class);
    }

    @Override
    public HashSet<Class<?>> immunities() {
        return IMMUNITIES;
    }

    private class Hunting extends Mob.Hunting {
        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            if (beamCharged && enemy != null) {
                enemyInFOV = true;
            }
            return super.act(enemyInFOV, justAlerted);
        }
    }
}
