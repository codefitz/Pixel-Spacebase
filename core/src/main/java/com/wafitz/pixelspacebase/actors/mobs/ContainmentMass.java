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

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.Blob;
import com.wafitz.pixelspacebase.actors.blobs.Fire;
import com.wafitz.pixelspacebase.actors.blobs.ToxicGas;
import com.wafitz.pixelspacebase.actors.buffs.Acid;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Burning;
import com.wafitz.pixelspacebase.actors.buffs.Hypnotise;
import com.wafitz.pixelspacebase.actors.buffs.LockedFloor;
import com.wafitz.pixelspacebase.actors.buffs.Paranoid;
import com.wafitz.pixelspacebase.actors.buffs.Poison;
import com.wafitz.pixelspacebase.actors.buffs.Sleep;
import com.wafitz.pixelspacebase.actors.buffs.Terror;
import com.wafitz.pixelspacebase.actors.buffs.Vertigo;
import com.wafitz.pixelspacebase.effects.particles.ElmoParticle;
import com.wafitz.pixelspacebase.effects.particles.ShadowParticle;
import com.wafitz.pixelspacebase.items.PhaseRifle;
import com.wafitz.pixelspacebase.items.blasters.WaveBlaster;
import com.wafitz.pixelspacebase.items.keys.MasterKeycard;
import com.wafitz.pixelspacebase.items.upgrades.PsionicBlastUpgrade;
import com.wafitz.pixelspacebase.items.weapon.enhancements.Grim;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.BreachMoteSprite;
import com.wafitz.pixelspacebase.sprites.BurningFistSprite;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.LarvaSprite;
import com.wafitz.pixelspacebase.sprites.RottingFistSprite;
import com.wafitz.pixelspacebase.sprites.ContainmentMassSprite;
import com.wafitz.pixelspacebase.ui.BossHealthBar;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class ContainmentMass extends Mob {

    private static final int MOTES_PER_TURN = 5;
    private static final int MOTE_LIMIT = 20;
    private static final String MOTE_TURNS = "moteTurns";
    private boolean sheddingMotes;

    {
        spriteClass = ContainmentMassSprite.class;

        HP = HT = 300;

        EXP = 50;

        state = PASSIVE;

        properties.add(Property.BOSS);
        properties.add(Property.IMMOVABLE);
        properties.add(Property.DEMONIC);
    }

    public ContainmentMass() {
        super();
    }

    public void spawnAngels() {
        RottingFist verdigris = new RottingFist();
        BurningFist cinder = new BurningFist();

        do {
            verdigris.pos = pos + PathFinder.NEIGHBOURS8[Random.Int(8)];
            cinder.pos = pos + PathFinder.NEIGHBOURS8[Random.Int(8)];
        }
        while (!Level.passable[verdigris.pos] || !Level.passable[cinder.pos] || verdigris.pos == cinder.pos);

        GameScene.add(verdigris);
        GameScene.add(cinder);

        notice();
    }

    @Override
    protected boolean act() {
        //heals 1 health per turn
        HP = Math.min(HT, HP + 1);

        if (sheddingMotes) {
            shedMotes();
        } else {
            sheddingMotes = SpacebaseRun.visible[pos];
        }

        return super.act();
    }

    private void shedMotes() {
        Level level = SpacebaseRun.level;
        int livingMotes = 0;
        for (Mob mob : level.mobs) {
            if (mob instanceof BreachMote && ++livingMotes >= MOTE_LIMIT) return;
        }

        ArrayList<Integer> cells = new ArrayList<>();
        for (int offset : PathFinder.NEIGHBOURS8) {
            int cell = pos + offset;
            if (Level.passable[cell] && !level.isPlasmaCell(cell) && Actor.findChar(cell) == null) {
                cells.add(cell);
            }
        }
        int count = Math.min(MOTES_PER_TURN, MOTE_LIMIT - livingMotes);
        for (int i = 0; i < count && !cells.isEmpty(); i++) {
            BreachMote mote = new BreachMote();
            mote.pos = cells.remove(Random.Int(cells.size()));
            mote.aggro(SpacebaseRun.hero);
            mote.target = SpacebaseRun.hero.pos;
            GameScene.add(mote, TICK);
        }
    }

    @Override
    public void damage(int dmg, Object src) {

        HashSet<Mob> fists = new HashSet<>();

        for (Mob mob : SpacebaseRun.level.mobs)
            if (mob instanceof RottingFist || mob instanceof BurningFist)
                fists.add(mob);

        for (Mob fist : fists)
            fist.beckon(pos);

        if (!(src instanceof PhaseRifle)) dmg >>= fists.size();

        super.damage(dmg, src);


        LockedFloor lock = SpacebaseRun.hero.buff(LockedFloor.class);
        if (lock != null) lock.addTime(dmg * 0.5f);

    }

    @Override
    public int defenseProc(Char enemy, int damage) {
        if (damage > 0 && SpacebaseRun.level.adjacent(pos, enemy.pos)) {
            sprite.emitter().burst(ElmoParticle.FACTORY, 8);
            int outward = enemy.pos + (enemy.pos - pos);
            Ballistica trajectory = new Ballistica(enemy.pos, outward, Ballistica.MAGIC_BOLT);
            WaveBlaster.throwChar(enemy, trajectory, 1);
        }

        for (Mob mob : SpacebaseRun.level.mobs) {
            if (mob instanceof BurningFist || mob instanceof RottingFist || mob instanceof Larva) {
                mob.aggro(enemy);
            }
        }

        return super.defenseProc(enemy, damage);
    }

    @Override
    public void beckon(int cell) {
    }

    @SuppressWarnings("unchecked")
    @Override
    public void die(Object cause) {

        for (Mob mob : (Iterable<Mob>) SpacebaseRun.level.mobs.clone()) {
            if (mob instanceof BurningFist || mob instanceof RottingFist) {
                mob.die(cause);
            } else if (mob instanceof BreachMote) {
                ((BreachMote) mob).dissipate();
            }
        }

        GameScene.bossSlain();
        SpacebaseRun.level.drop(new MasterKeycard(SpacebaseRun.depth), pos).sprite.drop();
        super.die(cause);

        yell(Messages.get(this, "defeated"));
        com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.bossVictory();
    }

    @Override
    public void notice() {
        super.notice();
        BossHealthBar.assignBoss(this);
        yell(Messages.get(this, "notice"));
    }

    private static final HashSet<Class<?>> IMMUNITIES = new HashSet<>();

    static {

        IMMUNITIES.add(Grim.class);
        IMMUNITIES.add(Terror.class);
        IMMUNITIES.add(Paranoid.class);
        IMMUNITIES.add(Hypnotise.class);
        IMMUNITIES.add(Sleep.class);
        IMMUNITIES.add(Burning.class);
        IMMUNITIES.add(ToxicGas.class);
        IMMUNITIES.add(PsionicBlastUpgrade.class);
        IMMUNITIES.add(Vertigo.class);
    }

    @Override
    public HashSet<Class<?>> immunities() {
        return IMMUNITIES;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        // Preserve the old countdown format where -1 means unseen.
        bundle.put(MOTE_TURNS, sheddingMotes ? 1 : -1);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (bundle.contains(MOTE_TURNS)) sheddingMotes = bundle.getInt(MOTE_TURNS) >= 0;
        BossHealthBar.assignBoss(this);
    }

    public static class BreachMote extends Mob {

        {
            spriteClass = BreachMoteSprite.class;
            HP = HT = 5;
            defenseSkill = 5;
            EXP = 0;
            state = HUNTING;
            flying = true;
        }

        @Override
        public int attackSkill(Char target) {
            return 32;
        }

        @Override
        public int damageRoll() {
            return Random.IntRange(3, 6);
        }

        @Override
        public boolean attack(Char target) {
            boolean hit = super.attack(target);
            if (hit && isAlive()) dissipate();
            return hit;
        }

        private void dissipate() {
            hostile = false;
            destroy();
            sprite.die();
        }
    }

    // These nested names are embedded in saved encounters and rankings.
    public static class RottingFist extends Mob {

        private static final int REGENERATION = 4;

        {
            spriteClass = RottingFistSprite.class;

            HP = HT = 300;
            defenseSkill = 25;

            EXP = 0;

            state = WANDERING;

            properties.add(Property.BOSS);
            properties.add(Property.DEMONIC);
        }

        @Override
        public int attackSkill(Char target) {
            return 36;
        }

        @Override
        public int damageRoll() {
            return Random.NormalIntRange(20, 50);
        }

        @Override
        public int drRoll() {
            return Random.NormalIntRange(0, 15);
        }

        @Override
        public int attackProc(Char enemy, int damage) {
            if (Random.Int(3) == 0) {
                Buff.affect(enemy, Acid.class);
                enemy.sprite.burst(0xFF000000, 5);
            }

            return damage;
        }

        @Override
        public boolean act() {

            if (Level.water[pos] && HP < HT) {
                sprite.emitter().burst(ShadowParticle.UP, 2);
                HP += REGENERATION;
            }

            return super.act();
        }

        @Override
        public void damage(int dmg, Object src) {
            super.damage(dmg, src);
            LockedFloor lock = SpacebaseRun.hero.buff(LockedFloor.class);
            if (lock != null) lock.addTime(dmg * 0.5f);
        }

        private static final HashSet<Class<?>> RESISTANCES = new HashSet<>();

        static {
            RESISTANCES.add(ToxicGas.class);
            RESISTANCES.add(Grim.class);
            RESISTANCES.add(PsionicBlastUpgrade.class);
        }

        @Override
        public HashSet<Class<?>> resistances() {
            return RESISTANCES;
        }

        private static final HashSet<Class<?>> IMMUNITIES = new HashSet<>();

        static {
            IMMUNITIES.add(Paranoid.class);
            IMMUNITIES.add(Sleep.class);
            IMMUNITIES.add(Terror.class);
            IMMUNITIES.add(Poison.class);
            IMMUNITIES.add(Vertigo.class);
        }

        @Override
        public HashSet<Class<?>> immunities() {
            return IMMUNITIES;
        }
    }

    /** Y's parting gift tracks the hero even beyond normal sight. */
    public static class SummonedAngel extends RottingFist {
        @Override protected Char chooseEnemy() {
            state = HUNTING;
            return SpacebaseRun.hero;
        }

        @Override protected boolean seesEnemy(Char enemy) {
            return enemy == SpacebaseRun.hero && enemy.isAlive();
        }
    }

    public static class BurningFist extends Mob {

        {
            spriteClass = BurningFistSprite.class;

            HP = HT = 200;
            defenseSkill = 25;

            EXP = 0;

            state = WANDERING;

            properties.add(Property.BOSS);
            properties.add(Property.DEMONIC);
        }

        @Override
        public int attackSkill(Char target) {
            return 36;
        }

        @Override
        public int damageRoll() {
            return Random.NormalIntRange(26, 32);
        }

        @Override
        public int drRoll() {
            return Random.NormalIntRange(0, 15);
        }

        @Override
        protected boolean canAttack(Char enemy) {
            return new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
        }

        @Override
        public boolean attack(Char enemy) {

            if (!SpacebaseRun.level.adjacent(pos, enemy.pos)) {
                spend(attackDelay());

                if (hit(this, enemy, true)) {

                    int dmg = damageRoll();
                    enemy.damage(dmg, this);

                    enemy.sprite.bloodBurstA(sprite.center(), dmg);
                    enemy.sprite.flash();

                    if (!enemy.isAlive() && enemy == SpacebaseRun.hero) {
                        SpacebaseRun.fail(getClass());
                        GLog.n(Messages.get(Char.class, "kill", name));
                    }
                    return true;

                } else {

                    enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
                    return false;
                }
            } else {
                return super.attack(enemy);
            }
        }

        @Override
        public boolean act() {

            for (int i = 0; i < PathFinder.NEIGHBOURS9.length; i++) {
                GameScene.add(Blob.device(pos + PathFinder.NEIGHBOURS9[i], 2, Fire.class));
            }

            return super.act();
        }

        @Override
        public void damage(int dmg, Object src) {
            super.damage(dmg, src);
            LockedFloor lock = SpacebaseRun.hero.buff(LockedFloor.class);
            if (lock != null) lock.addTime(dmg * 0.5f);
        }

        private static final HashSet<Class<?>> RESISTANCES = new HashSet<>();

        static {
            RESISTANCES.add(ToxicGas.class);
            RESISTANCES.add(Grim.class);

        }

        @Override
        public HashSet<Class<?>> resistances() {
            return RESISTANCES;
        }

        private static final HashSet<Class<?>> IMMUNITIES = new HashSet<>();

        static {
            IMMUNITIES.add(Paranoid.class);
            IMMUNITIES.add(Sleep.class);
            IMMUNITIES.add(Terror.class);
            IMMUNITIES.add(Burning.class);
            IMMUNITIES.add(PsionicBlastUpgrade.class);
            IMMUNITIES.add(Vertigo.class);
        }

        @Override
        public HashSet<Class<?>> immunities() {
            return IMMUNITIES;
        }
    }

    // Only encounters saved before the redesign can still contain larvae.
    public static class Larva extends Mob {

        {
            spriteClass = LarvaSprite.class;

            HP = HT = 25;
            defenseSkill = 20;

            EXP = 0;

            state = HUNTING;

            properties.add(Property.DEMONIC);
        }

        @Override
        public int attackSkill(Char target) {
            return 30;
        }

        @Override
        public int damageRoll() {
            return Random.NormalIntRange(22, 30);
        }

        @Override
        public int drRoll() {
            return Random.NormalIntRange(0, 8);
        }

    }
}
