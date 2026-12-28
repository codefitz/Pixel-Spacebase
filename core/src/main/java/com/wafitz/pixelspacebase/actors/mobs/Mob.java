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
import com.wafitz.pixelspacebase.Challenges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Domination;
import com.wafitz.pixelspacebase.actors.buffs.Hunger;
import com.wafitz.pixelspacebase.actors.buffs.Paranoid;
import com.wafitz.pixelspacebase.actors.buffs.Sleep;
import com.wafitz.pixelspacebase.actors.buffs.SoulMark;
import com.wafitz.pixelspacebase.actors.buffs.Terror;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroSubClass;
import com.wafitz.pixelspacebase.actors.mobs.npcs.CrewMember;
import com.wafitz.pixelspacebase.actors.mobs.npcs.StationCat;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.effects.Surprise;
import com.wafitz.pixelspacebase.effects.Wound;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.armor.Uniform;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.equippablemodules.TimeFolder;
import com.wafitz.pixelspacebase.items.modules.AccuracyModule;
import com.wafitz.pixelspacebase.items.modules.TechModule;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Level.Feeling;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.util.HashSet;

public abstract class Mob extends Char {

    {
        name = Messages.get(this, "name");
        actPriority = 2; //hero gets priority over mobs.
    }

    private static final String TXT_DIED = "You hear something died in the distance";

    protected static final String TXT_NOTICE1 = "?!";
    protected static final String TXT_RAGE = "#$%^";
    protected static final String TXT_EXP = "%+dEXP";

    public AiState SLEEPING = new Sleeping();
    public AiState HUNTING = new Hunting();
    public AiState WANDERING = new Wandering();
    public AiState FLEEING = new Fleeing();
    public AiState PASSIVE = new Passive();
    public AiState state = SLEEPING;

    public Class<? extends CharSprite> spriteClass;

    protected int target = -1;

    protected int defenseSkill = 0;

    protected int EXP = 1;
    protected int maxLvl = Hero.MAX_LEVEL;

    protected Char enemy;
    boolean enemySeen;
    private boolean alerted = false;
    private boolean disguiseProvoked = false;

    private static final float TIME_TO_WAKE_UP = 1f;

    public boolean hostile = true;
    public boolean ally = false;

    private static final String STATE = "state";
    private static final String SEEN = "seen";
    private static final String TARGET = "target";
    private static final String UNIFORM_PROVOKED = "uniformProvoked";

    @Override
    public void storeInBundle(Bundle bundle) {

        super.storeInBundle(bundle);

        if (state == SLEEPING) {
            bundle.put(STATE, Sleeping.TAG);
        } else if (state == WANDERING) {
            bundle.put(STATE, Wandering.TAG);
        } else if (state == HUNTING) {
            bundle.put(STATE, Hunting.TAG);
        } else if (state == FLEEING) {
            bundle.put(STATE, Fleeing.TAG);
        } else if (state == PASSIVE) {
            bundle.put(STATE, Passive.TAG);
        }
        bundle.put(SEEN, enemySeen);
        bundle.put(TARGET, target);
        bundle.put(UNIFORM_PROVOKED, disguiseProvoked);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {

        super.restoreFromBundle(bundle);

        String state = bundle.getString(STATE);
        switch (state) {
            case Sleeping.TAG:
                this.state = SLEEPING;
                break;
            case Wandering.TAG:
                this.state = WANDERING;
                break;
            case Hunting.TAG:
                this.state = HUNTING;
                break;
            case Fleeing.TAG:
                this.state = FLEEING;
                break;
            case Passive.TAG:
                this.state = PASSIVE;
                break;
        }

        enemySeen = bundle.getBoolean(SEEN);

        target = bundle.getInt(TARGET);
        disguiseProvoked = bundle.getBoolean(UNIFORM_PROVOKED);
    }

    public CharSprite sprite() {
        CharSprite dungeonSprite = com.wafitz.pixelspacebase.sprites.PixelDungeonMobSprite.forMob(this);
        if (dungeonSprite != null) return dungeonSprite;
        CharSprite sprite = null;
        try {
            sprite = spriteClass.newInstance();
        } catch (Exception e) {
            PixelSpacebase.reportException(e);
        }
        return sprite;
    }

    @Override
    protected boolean act() {

        super.act();

        StationCat.killInBossRoom(this);

        boolean justAlerted = alerted;
        alerted = false;

        sprite.hideAlert();

        if (paralysed > 0) {
            enemySeen = false;
            spend(TICK);
            return true;
        }

        if (ignoresDisguisedHero() && enemy == SpacebaseRun.hero) {
            enemy = null;
            target = -1;
            if (state == HUNTING) state = WANDERING;
        }

        enemy = chooseEnemy();

        boolean enemyInFOV = seesEnemy(enemy);

        return state.act(enemyInFOV, justAlerted);
    }

    protected boolean seesEnemy(Char enemy) {
        return enemy != null && !(enemy == SpacebaseRun.hero && ignoresDisguisedHero())
                && (!(enemy instanceof StationCat) || ((StationCat) enemy).isActiveFollower())
                && enemy.isAlive() && Level.fieldOfView[enemy.pos] && enemy.invisible <= 0;
    }

    private Class<? extends Armor> disguiseSuit() {
        if (this instanceof RupturedCrewSuit) return SpaceSuit.class;
        if (this instanceof OuterColonyPsion) return HunterSpaceSuit.class;
        return null;
    }

    private boolean ignoresDisguisedHero() {
        Class<? extends Armor> suit = disguiseSuit();
        if (suit != null) {
            return hostile && !disguiseProvoked && SpacebaseRun.hero != null
                    && suit.isInstance(SpacebaseRun.hero.belongings.armor);
        }
        return shouldIgnoreUniformedHero(hostile, properties.contains(Property.MACHINE), disguiseProvoked,
                SpacebaseRun.hero != null && SpacebaseRun.hero.belongings.armor instanceof Uniform);
    }

    static boolean shouldIgnoreUniformedHero(boolean hostile, boolean machine, boolean provoked,
                                             boolean wearingUniform) {
        return hostile && machine && !provoked && wearingUniform;
    }

    public void provokeByHero() {
        if (hostile && SpacebaseRun.hero != null
                && (properties.contains(Property.MACHINE) || disguiseSuit() != null)
                && !disguiseProvoked) {
            disguiseProvoked = true;
            aggro(SpacebaseRun.hero);
            target = SpacebaseRun.hero.pos;
        }
    }

    protected Char chooseEnemy() {

        Terror terror = buff(Terror.class);
        if (terror != null) {
            Char source = (Char) Actor.findById(terror.object);
            if (source != null) {
                return source;
            }
        }

        if (hostile && !ally && buff(Domination.class) == null && buff(Paranoid.class) == null) {
            StationCat cat = preferredCat();
            if (cat != null) return cat;
        }

        //find a new enemy if..
        boolean newEnemy = false;
        //we have no enemy, or the current one is dead
        if (enemy == null || !enemy.isAlive() || state == WANDERING
                || (enemy instanceof StationCat && !((StationCat) enemy).isActiveFollower())
                || (enemy == SpacebaseRun.hero && ignoresDisguisedHero()))
            newEnemy = true;
            //We are corrupted, and current enemy is either the hero or another corrupted character.
        else if (buff(Domination.class) != null && (enemy == SpacebaseRun.hero || enemy.buff(Domination.class) != null))
            newEnemy = true;
            //We are amoked and current enemy is the hero
        else if (buff(Paranoid.class) != null && enemy == SpacebaseRun.hero)
            newEnemy = true;

        if (newEnemy) {

            HashSet<Char> enemies = new HashSet<>();

            //if the mob is corrupted...
            if (buff(Domination.class) != null) {

                //look for enemy mobs to attack, which are also not corrupted
                for (Mob mob : SpacebaseRun.level.mobs)
                    if (mob != this && Level.fieldOfView[mob.pos] && mob.hostile && mob.buff(Domination.class) == null)
                        enemies.add(mob);
                if (enemies.size() > 0) return Random.element(enemies);

                //otherwise go for nothing
                return null;

                //if the mob is amoked...
            } else if (buff(Paranoid.class) != null) {

                //try to find an enemy mob to attack first.
                for (Mob mob : SpacebaseRun.level.mobs)
                    if (mob != this && Level.fieldOfView[mob.pos] && mob.hostile)
                        enemies.add(mob);
                if (enemies.size() > 0) return Random.element(enemies);

                //try to find ally mobs to attack second.
                for (Mob mob : SpacebaseRun.level.mobs)
                    if (mob != this && Level.fieldOfView[mob.pos] && mob.ally)
                        enemies.add(mob);
                if (enemies.size() > 0) return Random.element(enemies);

                    //if there is nothing, go for the hero
                else return ignoresDisguisedHero() ? null : SpacebaseRun.hero;

            } else {

                //try to find ally mobs to attack.
                for (Mob mob : SpacebaseRun.level.mobs)
                    if (mob != this && Level.fieldOfView[mob.pos] && mob.ally)
                        enemies.add(mob);

                //and add the hero to the list of targets.
                if (!ignoresDisguisedHero()) enemies.add(SpacebaseRun.hero);

                //target one at random.
                return enemies.isEmpty() ? null : Random.element(enemies);

            }

        } else
            return enemy;
    }

    private StationCat preferredCat() {
        if (SpacebaseRun.level == null || SpacebaseRun.level.mobs == null) return null;
        StationCat closest = null;
        int distance = Integer.MAX_VALUE;
        for (Mob mob : SpacebaseRun.level.mobs) {
            if (mob instanceof StationCat && ((StationCat) mob).isActiveFollower() && seesEnemy(mob)) {
                int candidateDistance = SpacebaseRun.level.distance(pos, mob.pos);
                if (candidateDistance < distance) {
                    closest = (StationCat) mob;
                    distance = candidateDistance;
                }
            }
        }
        return closest;
    }

    protected boolean moveSprite(int from, int to) {

        if (sprite.isVisible() && (SpacebaseRun.visible[from] || SpacebaseRun.visible[to])) {
            sprite.move(from, to);
            return true;
        } else {
            sprite.place(to);
            return true;
        }
    }

    @Override
    public void add(Buff buff) {
        super.add(buff);
        if (buff instanceof Paranoid) {
            if (sprite != null) {
                sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "rage"));
            }
            state = HUNTING;
        } else if (buff instanceof Terror) {
            state = FLEEING;
        } else if (buff instanceof Sleep) {
            state = SLEEPING;
            this.sprite().showSleep();
            postpone(Sleep.SWS);
        }
    }

    @Override
    public void remove(Buff buff) {
        super.remove(buff);
        if (buff instanceof Terror) {
            sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "rage"));
            state = HUNTING;
        }
    }

    protected boolean canAttack(Char enemy) {
        return SpacebaseRun.level.adjacent(pos, enemy.pos);
    }

    protected boolean getCloser(int target) {

        if (rooted || target == pos) {
            return false;
        }

        int step = -1;

        if (SpacebaseRun.level.adjacent(pos, target)) {

            path = null;

            if (Actor.findChar(target) == null && Level.passable[target]) {
                step = target;
            }

        } else {

            boolean newPath = false;
            if (path == null || path.isEmpty() || !SpacebaseRun.level.adjacent(pos, path.getFirst()))
                newPath = true;
            else if (path.getLast() != target) {
                //if the new target is adjacent to the end of the path, adjust for that
                //rather than scrapping the whole path. Unless the path is too long,
                //in which case re-checking will likely result in a better path
                if (SpacebaseRun.level.adjacent(target, path.getLast()) && path.size() < SpacebaseRun.level.distance(pos, target)) {
                    int last = path.removeLast();

                    if (path.isEmpty()) {

                        //shorten for a closer one
                        if (SpacebaseRun.level.adjacent(target, pos)) {
                            path.add(target);
                            //extend the path for a further target
                        } else {
                            path.add(last);
                            path.add(target);
                        }

                    } else if (!path.isEmpty()) {
                        //if the new target is simply 1 earlier in the path shorten the path
                        if (path.getLast() == target) {

                            //if the new target is closer/same, need to modify end of path
                        } else if (SpacebaseRun.level.adjacent(target, path.getLast())) {
                            path.add(target);

                            //if the new target is further away, need to extend the path
                        } else {
                            path.add(last);
                            path.add(target);
                        }
                    }

                } else {
                    newPath = true;
                }

            }


            if (!newPath) {
                //looks ahead for path validity, up to length-1 or 4, but always at least 1.
                int lookAhead = (int) GameMath.gate(1, path.size() - 1, 4);
                for (int i = 0; i < lookAhead; i++) {
                    int cell = path.get(i);
                    if (!Level.passable[cell] || (SpacebaseRun.visible[cell] && Actor.findChar(cell) != null)) {
                        newPath = true;
                        break;
                    }
                }
            }

            if (newPath) {
                path = SpacebaseRun.findPath(this, pos, target,
                        Level.passable,
                        Level.fieldOfView);
            }

            if (path == null)
                return false;

            step = path.removeFirst();
        }
        if (step != -1) {
            move(step);
            return true;
        } else {
            return false;
        }
    }

    protected boolean getFurther(int target) {
        int step = SpacebaseRun.flee(this, pos, target,
                Level.passable,
                Level.fieldOfView);
        if (step != -1) {
            move(step);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void updateSpriteState() {
        super.updateSpriteState();
        if (SpacebaseRun.hero.buff(TimeFolder.timeFreeze.class) != null)
            sprite.add(CharSprite.State.PARALYSED);
    }

    @Override
    public void move(int step) {
        super.move(step);

        if (!flying) {
            SpacebaseRun.level.mobPress(this);
        }
    }

    protected float attackDelay() {
        return 1f;
    }

    protected boolean doAttack(Char enemy) {

        boolean visible = SpacebaseRun.visible[pos];

        if (visible) {
            sprite.attack(enemy.pos);
        } else {
            attack(enemy);
        }

        spend(attackDelay());

        return !visible;
    }

    @Override
    public void onAttackComplete() {
        attack(enemy);
        super.onAttackComplete();
    }

    @Override
    public int defenseSkill(Char enemy) {
        boolean seen = enemySeen || (enemy == SpacebaseRun.hero && !SpacebaseRun.hero.canSurpriseAttack());
        if (seen && paralysed == 0) {
            int defenseSkill = this.defenseSkill;
            int penalty = AccuracyModule.getBonus(enemy, AccuracyModule.Accuracy.class);
            if (penalty != 0 && enemy == SpacebaseRun.hero)
                defenseSkill *= Math.pow(0.75, penalty);
            return defenseSkill;
        } else {
            return 0;
        }
    }

    @Override
    public int defenseProc(Char enemy, int damage) {
        if (!enemySeen && enemy == SpacebaseRun.hero && SpacebaseRun.hero.canSurpriseAttack()) {
            if (((Hero) enemy).subClass == HeroSubClass.ASSASSIN) {
                damage *= 1.25f;
                Wound.hit(this);
            } else {
                Surprise.hit(this);
            }
        }

        //become aggro'd by a corrupted enemy
        if (enemy.buff(Domination.class) != null) {
            aggro(enemy);
            target = enemy.pos;
            if (state == SLEEPING || state == WANDERING)
                state = HUNTING;
        }

        if (buff(SoulMark.class) != null) {
            int restoration = Math.min(damage, HP);
            SpacebaseRun.hero.buff(Hunger.class).satisfy(restoration * 0.5f);
            SpacebaseRun.hero.HP = (int) Math.ceil(Math.min(SpacebaseRun.hero.HT, SpacebaseRun.hero.HP + (restoration * 0.25f)));
            SpacebaseRun.hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
        }

        return damage;
    }

    public boolean surprisedBy(Char enemy) {
        return !enemySeen && enemy == SpacebaseRun.hero;
    }

    public void aggro(Char ch) {
        enemy = ch;
        if (state != PASSIVE) {
            state = HUNTING;
        }
    }

    @Override
    public void damage(int dmg, Object src) {

        if (dmg > 0 && (src == SpacebaseRun.hero || src instanceof Blaster)) {
            provokeByHero();
        }

        Terror.recover(this);

        if (state == SLEEPING) {
            state = WANDERING;
        }
        alerted = true;

        super.damage(dmg, src);
    }


    @Override
    public void destroy() {

        super.destroy();

        SpacebaseRun.level.mobs.remove(this);

        if (SpacebaseRun.hero.isAlive()) {

            if (hostile) {
                Statistics.enemiesSlain++;
                Badges.validateMonstersSlain();
                Statistics.qualifiedForNoKilling = false;

                if (SpacebaseRun.level.feeling == Feeling.DARK) {
                    Statistics.nightHunt++;
                } else {
                    Statistics.nightHunt = 0;
                }
                Badges.validateNightHunter();
            }

            int exp = exp();
            if (exp > 0) {
                SpacebaseRun.hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "exp", exp));
                SpacebaseRun.hero.earnExp(exp);
            }
        }
    }

    public int exp() {
        return SpacebaseRun.hero.lvl <= maxLvl ? EXP : 0;
    }

    @Override
    public void die(Object cause) {

        super.die(cause);

        float lootChance = this.lootChance;
        int bonus = TechModule.getBonus(SpacebaseRun.hero, TechModule.Wealth.class);
        lootChance *= Math.pow(1.15, bonus);

        if (Random.Float() < lootChance && SpacebaseRun.hero.lvl <= maxLvl + 2) {
            Item loot = createLoot();
            if (loot != null)
                SpacebaseRun.level.drop(loot, pos).sprite.drop();
        }

        if (!(this instanceof CrewMember) && SpacebaseRun.hero.isAlive() && !SpacebaseRun.visible[pos]) {
            GLog.i(Messages.get(this, "died"));
        }
    }

    protected Object loot = null;
    protected float lootChance = 0;

    @SuppressWarnings("unchecked")
    protected Item createLoot() {
        Item item;
        if (loot instanceof Generator.Category) {

            item = Generator.random((Generator.Category) loot);

        } else if (loot instanceof Class<?>) {

            item = Generator.random((Class<? extends Item>) loot);

        } else {

            item = (Item) loot;

        }
        return item;
    }

    public boolean reset() {
        return false;
    }

    public void beckon(int cell) {

        notice();

        if (state != HUNTING) {
            state = WANDERING;
        }
        target = cell;
    }

    public String description() {
        return Messages.get(this, "desc");
    }

    public void notice() {
        sprite.showAlert();
    }

    public void yell(String str) {
        GLog.n("%s: \"%s\" ", name, str);
    }

    //returns true when a mob sees the hero, and is currently targeting them.
    public boolean focusingHero() {
        return enemySeen && (target == SpacebaseRun.hero.pos);
    }

    public interface AiState {
        boolean act(boolean enemyInFOV, boolean justAlerted);

        String status();
    }

    private class Sleeping implements AiState {

        static final String TAG = "SLEEPING";

        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            if (enemyInFOV && Random.Int(distance(enemy) + enemy.stealth() + (enemy.flying ? 2 : 0)) == 0) {

                enemySeen = true;

                notice();
                state = HUNTING;
                target = enemy.pos;

                if (SpacebaseRun.isChallenged(Challenges.SWARM_INTELLIGENCE)) {
                    for (Mob mob : SpacebaseRun.level.mobs) {
                        if (mob != Mob.this) {
                            mob.beckon(target);
                        }
                    }
                }

                spend(TIME_TO_WAKE_UP);

            } else {

                enemySeen = false;

                spend(TICK);

            }
            return true;
        }

        @Override
        public String status() {
            return Messages.get(this, "status", name);
        }
    }

    class Wandering implements AiState {

        static final String TAG = "WANDERING";

        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            if (enemyInFOV && (justAlerted || Random.Int(distance(enemy) / 2 + enemy.stealth()) == 0)) {

                enemySeen = true;

                notice();
                state = HUNTING;
                target = enemy.pos;

            } else {

                enemySeen = false;

                int oldPos = pos;
                if (target != -1 && getCloser(target)) {
                    spend(1 / speed());
                    return moveSprite(oldPos, pos);
                } else {
                    target = SpacebaseRun.level.randomDestination();
                    spend(TICK);
                }

            }
            return true;
        }

        @Override
        public String status() {
            return Messages.get(this, "status", name);
        }
    }

    class Hunting implements AiState {

        static final String TAG = "HUNTING";

        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            enemySeen = enemyInFOV;
            if (enemyInFOV && !isCharmedBy(enemy) && canAttack(enemy)) {

                return doAttack(enemy);

            } else {

                if (enemyInFOV) {
                    target = enemy.pos;
                }

                int oldPos = pos;
                if (target != -1 && getCloser(target)) {

                    spend(1 / speed());
                    return moveSprite(oldPos, pos);

                } else {

                    spend(TICK);
                    state = WANDERING;
                    target = SpacebaseRun.level.randomDestination();
                    return true;
                }
            }
        }

        @Override
        public String status() {
            return Messages.get(this, "status", name);
        }
    }

    class Fleeing implements AiState {

        static final String TAG = "FLEEING";

        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            enemySeen = enemyInFOV;
            //loses target when 0-dist rolls a 6 or greater.
            if (enemy == null || !enemyInFOV && 1 + Random.Int(SpacebaseRun.level.distance(pos, target)) >= 6) {
                target = -1;
            } else {
                target = enemy.pos;
            }

            int oldPos = pos;
            if (target != -1 && getFurther(target)) {

                spend(1 / speed());
                return moveSprite(oldPos, pos);

            } else {

                spend(TICK);
                nowhereToRun();

                return true;
            }
        }

        protected void nowhereToRun() {
        }

        @Override
        public String status() {
            return Messages.get(this, "status", name);
        }
    }

    private class Passive implements AiState {

        static final String TAG = "PASSIVE";

        @Override
        public boolean act(boolean enemyInFOV, boolean justAlerted) {
            enemySeen = false;
            spend(TICK);
            return true;
        }

        @Override
        public String status() {
            return Messages.get(this, "status", name);
        }
    }
}
