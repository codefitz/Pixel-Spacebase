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
package com.wafitz.pixelspacebase.actors.hero;

import com.wafitz.pixelspacebase.DeveloperTools;
import com.wafitz.pixelspacebase.actors.buffs.YRescueJourney;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.Bones;
import com.wafitz.pixelspacebase.BuildConfig;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.GamesInProgress;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.Rankings;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.mobs.HullListener;
import com.wafitz.pixelspacebase.actors.blobs.Fire;
import com.wafitz.pixelspacebase.actors.blobs.ConfusionGas;
import com.wafitz.pixelspacebase.actors.blobs.ParalyticGas;
import com.wafitz.pixelspacebase.actors.blobs.StenchGas;
import com.wafitz.pixelspacebase.actors.blobs.ToxicGas;
import com.wafitz.pixelspacebase.actors.blobs.VenomGas;
import com.wafitz.pixelspacebase.actors.buffs.Berserk;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Burning;
import com.wafitz.pixelspacebase.actors.buffs.Camoflage;
import com.wafitz.pixelspacebase.actors.buffs.Combo;
import com.wafitz.pixelspacebase.actors.buffs.Fury;
import com.wafitz.pixelspacebase.actors.buffs.Hunger;
import com.wafitz.pixelspacebase.actors.buffs.Knockout;
import com.wafitz.pixelspacebase.actors.buffs.Paralysis;
import com.wafitz.pixelspacebase.actors.buffs.Poison;
import com.wafitz.pixelspacebase.actors.buffs.Regeneration;
import com.wafitz.pixelspacebase.actors.buffs.Shielding;
import com.wafitz.pixelspacebase.actors.buffs.Shapeshifted;
import com.wafitz.pixelspacebase.actors.buffs.Targeted;
import com.wafitz.pixelspacebase.actors.buffs.Terror;
import com.wafitz.pixelspacebase.actors.buffs.CombatFocus;
import com.wafitz.pixelspacebase.actors.buffs.Vertigo;
import com.wafitz.pixelspacebase.actors.buffs.XenoInfection;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.Drone;
import com.wafitz.pixelspacebase.actors.mobs.npcs.NPC;
import com.wafitz.pixelspacebase.actors.mobs.npcs.StationCat;
import com.wafitz.pixelspacebase.actors.blobs.Plasma;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.CheckedCell;
import com.wafitz.pixelspacebase.effects.Flare;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.items.EscapePodOverride;
import com.wafitz.pixelspacebase.items.Clone;
import com.wafitz.pixelspacebase.items.MedigelDroplet;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.plasmids.TitanPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.MyoFiberPlasmid;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Heap.Type;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.KindOfWeapon;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.armor.Loader;
import com.wafitz.pixelspacebase.items.armor.enhancements.EMP;
import com.wafitz.pixelspacebase.items.armor.enhancements.Flow;
import com.wafitz.pixelspacebase.items.armor.enhancements.Forcefield;
import com.wafitz.pixelspacebase.items.armor.enhancements.Obfuscation;
import com.wafitz.pixelspacebase.items.armor.enhancements.Speed;
import com.wafitz.pixelspacebase.items.armor.enhancements.Viscosity;
import com.wafitz.pixelspacebase.items.blasters.BlasterWeapon;
import com.wafitz.pixelspacebase.items.equippablemodules.GravityGun;
import com.wafitz.pixelspacebase.items.equippablemodules.HoloPad;
import com.wafitz.pixelspacebase.items.equippablemodules.StrongForcefield;
import com.wafitz.pixelspacebase.items.equippablemodules.SurveyorModule;
import com.wafitz.pixelspacebase.items.equippablemodules.SurvivalModule;
import com.wafitz.pixelspacebase.items.equippablemodules.TimeFolder;
import com.wafitz.pixelspacebase.items.food.AlienPod;
import com.wafitz.pixelspacebase.items.food.Food;
import com.wafitz.pixelspacebase.items.keys.Key;
import com.wafitz.pixelspacebase.items.modules.AttackModule;
import com.wafitz.pixelspacebase.items.modules.ElementsModule;
import com.wafitz.pixelspacebase.items.modules.EvasionModule;
import com.wafitz.pixelspacebase.items.modules.ForceModule;
import com.wafitz.pixelspacebase.items.modules.PowerModule;
import com.wafitz.pixelspacebase.items.modules.SpeedModule;
import com.wafitz.pixelspacebase.items.modules.SteelModule;
import com.wafitz.pixelspacebase.items.upgrades.EnhancementUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.MappingUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.upgrades.UpgradePatch;
import com.wafitz.pixelspacebase.items.weapon.Weapon;
import com.wafitz.pixelspacebase.actors.buffs.Domination;
import com.wafitz.pixelspacebase.items.blasters.WaveBlaster;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.items.weapon.melee.PhotonMaul;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonCleaver;
import com.wafitz.pixelspacebase.items.weapon.melee.Flail;
import com.wafitz.pixelspacebase.items.weapon.melee.LoaderArm;
import com.wafitz.pixelspacebase.items.weapon.missiles.MissileWeapon;
import com.wafitz.pixelspacebase.levels.DeepContainmentCoreLevel;
import com.wafitz.pixelspacebase.levels.LastLevel;
import com.wafitz.pixelspacebase.levels.CompactorLevel;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.SecurityBlockLevel;
import com.wafitz.pixelspacebase.levels.SecurityBossLevel;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.levels.features.Chasm;
import com.wafitz.pixelspacebase.levels.features.CraftingTerminal;
import com.wafitz.pixelspacebase.levels.features.FloorBreaker;
import com.wafitz.pixelspacebase.levels.features.Sign;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.mines.KoltoPod;
import com.wafitz.pixelspacebase.mines.WeakForcefield;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.scenes.InterlevelScene;
import com.wafitz.pixelspacebase.scenes.EscapePodScene;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.ui.AttackIndicator;
import com.wafitz.pixelspacebase.ui.BuffIndicator;
import com.wafitz.pixelspacebase.ui.QuickSlotButton;
import com.wafitz.pixelspacebase.ui.StatusPane;
import com.wafitz.pixelspacebase.utils.BArray;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.windows.WndBotMake;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.wafitz.pixelspacebase.windows.WndResurrect;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;

public class Hero extends Char {

    {
        actPriority = 0; //acts at priority 0, baseline for the rest of behaviour.
    }

    public static final int MAX_LEVEL = 30;

    private static final int STARTING_STR = 10;

    private static final float TIME_TO_REST = 1f;
    private static final float TIME_TO_SEARCH = 2f;
    private static final float SHAPESHIFTER_WATER_RECOVERY_DELAY = 3f;
    private static final float SHAPESHIFTER_EXP_SCALE = 0.8f;
    private static final int SHAPESHIFTER_FIRST_STRENGTH_LEVEL = 10;
    private static final int SHAPESHIFTER_SECOND_STRENGTH_LEVEL = 20;

    public HeroClass heroClass = HeroClass.SHAPESHIFTER;
    public HeroSubClass subClass = HeroSubClass.NONE;

    private int attackSkill = 10;
    private int defenseSkill = 5;

    public boolean ready = false;
    private boolean damageInterrupt = true;
    private boolean emergencyEating = false;
    public HeroAction curAction = null;
    public HeroAction lastAction = null;
    private boolean preserveShapeshiftForNextSpend;

    private Char enemy;

    private Item theKey;

    public boolean resting = false;
    private boolean vacuumWarningActive = false;
    private int vacuumReturnCell = -1;

    public MissileWeapon rangedWeapon = null;
    public Belongings belongings;

    public int STR;
    public boolean weakened = false;

    private float awareness;

    public int lvl = 1;
    public int exp = 0;

    private ArrayList<Mob> visibleEnemies;

    //This list is maintained so that some logic checks can be skipped
    // for enemies we know we aren't seeing normally, resultign in better performance
    public ArrayList<Mob> mindVisionEnemies = new ArrayList<>();

    public Hero() {
        super();
        name = Messages.get(this, "name");

        HP = HT = 20;
        STR = STARTING_STR;
        awareness = 0.1f;

        belongings = new Belongings(this);

        visibleEnemies = new ArrayList<>();
    }

    public int STR() {
        int STR = this.STR;

        STR += PowerModule.getBonus(this, PowerModule.Might.class);

        return weakened ? STR - 2 : STR;
    }

    private static final String ATTACK = "attackSkill";
    private static final String DEFENSE = "defenseSkill";
    private static final String STRENGTH = "STR";
    private static final String LEVEL = "lvl";
    private static final String EXPERIENCE = "exp";
    private static final String XENO_INFECTION_REACTION_SHOWN = "xenoInfectionReactionShown";
    private static final String VACUUM_WARNING_ACTIVE = "vacuumWarningActive";
    private static final String VACUUM_RETURN_CELL = "vacuumReturnCell";
    private static final String SHAPESHIFTER_WATER_RECOVERY = "shapeshifterWaterRecovery";
    private static final String SHAPESHIFTER_STRENGTH_PROGRESSION = "shapeshifterStrengthProgression";

    private float shapeshifterWaterRecovery;
    private int shapeshifterStrengthProgression;
    private boolean xenoInfectionReactionShown;

    public boolean markXenoInfectionReactionShown() {
        if (xenoInfectionReactionShown) return false;
        xenoInfectionReactionShown = true;
        return true;
    }

    @Override
    public void storeInBundle(Bundle bundle) {

        super.storeInBundle(bundle);

        heroClass.storeInBundle(bundle);
        subClass.storeInBundle(bundle);

        bundle.put(ATTACK, attackSkill);
        bundle.put(DEFENSE, defenseSkill);

        bundle.put(STRENGTH, STR);

        bundle.put(LEVEL, lvl);
        bundle.put(EXPERIENCE, exp);
        bundle.put(XENO_INFECTION_REACTION_SHOWN, xenoInfectionReactionShown);
        bundle.put(VACUUM_WARNING_ACTIVE, vacuumWarningActive);
        bundle.put(VACUUM_RETURN_CELL, vacuumReturnCell);
        bundle.put(SHAPESHIFTER_WATER_RECOVERY, shapeshifterWaterRecovery);
        bundle.put(SHAPESHIFTER_STRENGTH_PROGRESSION, shapeshifterStrengthProgression);

        belongings.storeInBundle(bundle);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);

        heroClass = HeroClass.restoreInBundle(bundle);
        subClass = HeroSubClass.restoreInBundle(bundle);

        attackSkill = bundle.getInt(ATTACK);
        defenseSkill = bundle.getInt(DEFENSE);

        STR = bundle.getInt(STRENGTH);
        updateAwareness();

        lvl = bundle.getInt(LEVEL);
        exp = bundle.getInt(EXPERIENCE);
        xenoInfectionReactionShown = bundle.getBoolean(XENO_INFECTION_REACTION_SHOWN);
        vacuumWarningActive = bundle.getBoolean(VACUUM_WARNING_ACTIVE);
        vacuumReturnCell = bundle.contains(VACUUM_RETURN_CELL) ? bundle.getInt(VACUUM_RETURN_CELL) : -1;
        shapeshifterWaterRecovery = bundle.getFloat(SHAPESHIFTER_WATER_RECOVERY);
        shapeshifterStrengthProgression = bundle.contains(SHAPESHIFTER_STRENGTH_PROGRESSION)
                ? bundle.getInt(SHAPESHIFTER_STRENGTH_PROGRESSION)
                : 0;
        applyShapeshifterStrengthProgression(false);

        belongings.restoreFromBundle(bundle);
    }

    public static void preview(GamesInProgress.Info info, Bundle bundle) {
        info.level = bundle.getInt(LEVEL);
    }

    public String className() {
        return subClass == null || subClass == HeroSubClass.NONE ? heroClass.title() : subClass.title();
    }

    public String givenName() {
        return name.equals(Messages.get(this, "name")) ? Messages.titleCase(heroClass.title()) : name;
    }

    public void live() {
        Buff.affect(this, Regeneration.class);
        Buff.affect(this, Hunger.class);
    }

    public int tier() {
        if (belongings.armor == null) return 0;
        return belongings.armor.isClassArmor() ? 6 : belongings.armor.tier;
    }

    @Override
    public boolean attack(Char enemy) {
        boolean hit = super.attack(enemy);
        if (hit) HullListener.hearHero(this);
        return hit;
    }

    public void afterWeaponHit(Char enemy, int damage) {
        if (rangedWeapon != null || !isAlive()) return;
        KindOfWeapon weapon = meleeWeapon();
        boolean cleave = weapon instanceof UltonCleaver && !enemy.isAlive() && damage >= 2;
        if (!cleave && !(weapon instanceof PhotonMaul && Random.Int(4) == 0)) return;

        for (int offset : PathFinder.NEIGHBOURS8) {
            Char target = Actor.findChar(pos + offset);
            if (!(target instanceof Mob) || !target.isAlive() || !((Mob) target).hostile
                    || ((Mob) target).ally || target.buff(Domination.class) != null) continue;
            if (cleave) {
                target.damage(damage / 2, this);
            } else {
                Buff.prolong(target, Paralysis.class, 1f);
                Ballistica push = new Ballistica(target.pos, target.pos + offset, Ballistica.MAGIC_BOLT);
                WaveBlaster.throwChar(target, push, 1);
            }
        }
    }

    public boolean shoot(Char enemy, MissileWeapon wep) {

        rangedWeapon = wep;
        boolean result = attack(enemy);
        Camoflage.dispel();
        if (result) {
            Buff.detach(this, Shapeshifted.class);
        }
        rangedWeapon = null;

        return result;
    }

    @Override
    public int attackSkill(Char target) {
        float accuracy = 1;
        if (rangedWeapon != null && SpacebaseRun.level.distance(pos, target.pos) == 1) {
            accuracy *= 0.5f;
        }

        KindOfWeapon wep = rangedWeapon != null ? rangedWeapon : meleeWeapon();
        int skill = attackSkill + (rangedWeapon != null && belongings.armor != null
                && belongings.armor.hasHunterTracking() ? 1 : 0);
        if (wep != null) {
            return (int) (skill * accuracy * wep.accuracyFactor(this));
        } else {
            return (int) (skill * accuracy);
        }
    }

    @Override
    public int defenseSkill(Char enemy) {

        int bonus = EvasionModule.getBonus(this, EvasionModule.Evasion.class);

        float evasion = (float) Math.pow(1.125, bonus);
        if (belongings.armor == null) evasion *= 1.25f;
        if (paralysed > 0) {
            evasion /= 2;
        }

        int aEnc = belongings.armor != null ? belongings.armor.STRReq() - STR() : 10 - STR();

        if (aEnc > 0) {
            return (int) (defenseSkill * evasion / Math.pow(1.5, aEnc));
        } else {

            bonus = 0;
            if (heroClass == HeroClass.SHAPESHIFTER) bonus += -aEnc;

            if (belongings.armor != null && belongings.armor.hasEnhancement(Speed.class))
                bonus += 5 + belongings.armor.level() * 1.5f;

            return Math.round((defenseSkill + bonus) * evasion);
        }
    }

    @Override
    public int drRoll() {
        int dr = 0;
        Shielding bark = buff(Shielding.class);

        if (belongings.armor != null) {
            dr += Random.NormalIntRange(belongings.armor.DRMin(), belongings.armor.DRMax());
            if (STR() < belongings.armor.STRReq()) {
                dr -= 2 * (belongings.armor.STRReq() - STR());
                dr = Math.max(dr, 0);
            }
        }
        KindOfWeapon weapon = meleeWeapon();
        if (weapon != null)
            dr += Random.NormalIntRange(0, weapon.defenseFactor(this));
        if (bark != null) dr += Random.NormalIntRange(0, bark.level());

        return dr;
    }

    @Override
    public int damageRoll() {
        KindOfWeapon wep = rangedWeapon != null ? rangedWeapon : meleeWeapon();
        int dmg;
        int bonus = ForceModule.getBonus(this, ForceModule.Force.class);

        if (wep != null) {
            dmg = wep.damageRoll(this) + bonus;
        } else {
            if (bonus != 0) {
                dmg = ForceModule.damageRoll(this);
            } else {
                dmg = Random.NormalIntRange(1, Math.max(STR() - 8, 1));
            }
        }
        if (dmg < 0) dmg = 0;
        if (subClass == HeroSubClass.BERSERKER) {
            berserk = Buff.affect(this, Berserk.class);
            dmg = berserk.damageFactor(dmg);
        }
        return buff(Fury.class) != null ? (int) (dmg * 1.5f) : dmg;
    }

    @Override
    public float speed() {

        float speed = super.speed();

        int hasteLevel = SpeedModule.getBonus(this, SpeedModule.Haste.class);

        if (hasteLevel != 0)
            speed *= Math.pow(1.2, hasteLevel);

        Armor armor = belongings.armor;

        if (armor != null) {

            if (armor.hasEnhancement(Speed.class)) {
                speed *= (1.1f + 0.01f * belongings.armor.level());
            } else if (armor.hasEnhancement(Flow.class) && Level.water[pos]) {
                speed *= (1.5f + 0.05f * belongings.armor.level());
            }
        }

        int aEnc = armor != null ? armor.STRReq() - STR() : 0;
        if (aEnc > 0) {

            return (float) (speed / Math.pow(1.2, aEnc));

        } else {

            return ((HeroSprite) sprite).sprint(subClass == HeroSubClass.FREERUNNER && !isStarving()) ?
                    invisible > 0 ?
                            2f * speed :
                            1.5f * speed :
                    speed;

        }
    }

    public KindOfWeapon meleeWeapon() {
        BlasterWeapon blaster = BlasterWeapon.selectedBlaster(this);
        return blaster != null && blaster.isHeld() ? null : belongings.weapon;
    }

    public boolean canSurpriseAttack() {
        KindOfWeapon weapon = meleeWeapon();
        if (!(weapon instanceof Weapon))
            return true;

        if (STR() < ((Weapon) weapon).STRReq())
            return false;

        return !(weapon instanceof Flail && rangedWeapon == null);

    }

    public boolean canAttack(Char enemy) {
        if (enemy == null || pos == enemy.pos)
            return false;

        //can always attack adjacent enemies
        if (SpacebaseRun.level.adjacent(pos, enemy.pos))
            return true;

        KindOfWeapon wep = meleeWeapon();

        if (wep != null && SpacebaseRun.level.distance(pos, enemy.pos) <= wep.reachFactor(this)) {

            boolean[] passable = BArray.not(Level.solid, null);
            for (Mob m : SpacebaseRun.level.mobs)
                passable[m.pos] = false;

            PathFinder.buildDistanceMap(enemy.pos, passable, wep.reachFactor(this));

            return PathFinder.distance[pos] <= wep.reachFactor(this);

        } else {
            return false;
        }
    }

    public float attackDelay() {
        KindOfWeapon wep = rangedWeapon != null ? rangedWeapon : meleeWeapon();
        if (wep != null) {

            return wep.speedFactor(this);

        } else {
            //Normally putting furor speed on unarmed attacks would be unnecessary
            //But there's going to be that one guy who gets a furor+force ring combo
            //This is for that one guy, you shall get your fists of fury!
            int bonus = AttackModule.getBonus(this, AttackModule.Furor.class);
            return (float) (0.2 + (1 - 0.2) * Math.pow(0.85, bonus));
        }
    }

    @Override
    public void spend(float time) {
        boolean preserveShapeshift = preserveShapeshiftForNextSpend;
        preserveShapeshiftForNextSpend = false;
        if (time > 0) {
            if (this == SpacebaseRun.hero && SpacebaseRun.level instanceof CompactorLevel)
                ((CompactorLevel) SpacebaseRun.level).recordTurn();
            com.wafitz.pixelspacebase.actors.buffs.StrandedRoomRescue rescue = buff(
                    com.wafitz.pixelspacebase.actors.buffs.StrandedRoomRescue.class);
            if (rescue != null) rescue.recordHeroTurn();
            YRescueJourney journey = buff(YRescueJourney.class);
            if (journey != null) journey.recordHeroTurn();
        }
        TimeFolder.timeFreeze buff = buff(TimeFolder.timeFreeze.class);
        if (!(buff != null && buff.processTime(time))) {
            super.spend(time);
            if (time > 0) HullListener.heroSpentTime(this);
            recoverInWater(time);
            if (time > 0
                    && !preserveShapeshift
                    && !(curAction instanceof HeroAction.Attack)
                    && !(curAction instanceof HeroAction.Move)) {
                Buff.detach(this, Shapeshifted.class);
            }
        }
    }

    public void preserveShapeshiftForNextSpend() {
        preserveShapeshiftForNextSpend = true;
    }

    public int medicalHealing(int amount) {
        if (amount <= 0 || HP >= HT) {
            return 0;
        }

        if (heroClass == HeroClass.DM3000) {
            return 0;
        }

        int adjusted = amount;
        if (heroClass == HeroClass.SHAPESHIFTER) {
            adjusted = Math.max(1, adjusted / 2);
        }

        int effect = Math.min(HT - HP, adjusted);
        HP += effect;
        return effect;
    }

    private void recoverInWater(float time) {
        if (time <= 0
                || (heroClass != HeroClass.SHAPESHIFTER && heroClass != HeroClass.DM3000)
                || flying
                || HP >= HT
                || isStarving()
                || pos < 0
                || SpacebaseRun.level.isPlasmaCell(pos)
                || !Level.water[pos]) {
            shapeshifterWaterRecovery = 0;
            return;
        }

        shapeshifterWaterRecovery += time;
        while (shapeshifterWaterRecovery >= SHAPESHIFTER_WATER_RECOVERY_DELAY && HP < HT) {
            shapeshifterWaterRecovery -= SHAPESHIFTER_WATER_RECOVERY_DELAY;
            HP++;
            if (sprite != null) {
                sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
                sprite.showStatus(CharSprite.POSITIVE, "+1HP");
            }
        }
    }

    public void spendAndNext(float time) {
        busy();
        spend(time);
        next();
    }

    @Override
    public boolean act() {
        if (SpacebaseRun.level instanceof CompactorLevel
                && ((CompactorLevel) SpacebaseRun.level).resolveTurn(this)) return false;
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel
                && ((com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level).exitReached) return false;
        YRescueJourney journey = buff(YRescueJourney.class);
        if (journey != null && isAlive() && journey.searchExpired()) {
            interrupt();
            resting = false;
            journey.phase = YRescueJourney.Phase.RESOLVING;
        }
        if (journey != null && journey.phase == YRescueJourney.Phase.RESOLVING) return false;

        super.act();

        if (paralysed > 0) {

            curAction = null;

            spendAndNext(TICK);
            return false;
        }

        checkVisibleMobs();


        if (curAction == null) {

            if (resting) {
                spend(TIME_TO_REST);
                next();
                return false;
            }

            ready();
            return false;

        } else {

            resting = false;

            ready = false;

            if (curAction instanceof HeroAction.Move) {

                return actMove((HeroAction.Move) curAction);

            } else if (curAction instanceof HeroAction.SwapDrone) {

                return actSwapDrone((HeroAction.SwapDrone) curAction);

            } else if (curAction instanceof HeroAction.Interact) {

                return actInteract((HeroAction.Interact) curAction);

            } else if (curAction instanceof HeroAction.WorkshopMake) {

                return actMake((HeroAction.WorkshopMake) curAction);

            } else if (curAction instanceof HeroAction.PickUp) {

                return actPickUp((HeroAction.PickUp) curAction);

            } else if (curAction instanceof HeroAction.OpenChest) {

                return actOpenChest((HeroAction.OpenChest) curAction);

            } else if (curAction instanceof HeroAction.Unlock) {

                return actUnlock((HeroAction.Unlock) curAction);

            } else if (curAction instanceof HeroAction.Descend) {

                return actDescend((HeroAction.Descend) curAction);

            } else if (curAction instanceof HeroAction.Ascend) {

                return actAscend((HeroAction.Ascend) curAction);

            } else if (curAction instanceof HeroAction.Attack) {

                return actAttack((HeroAction.Attack) curAction);

            } else if (curAction instanceof HeroAction.Make) {

                return actMake((HeroAction.Make) curAction);

            } else if (curAction instanceof HeroAction.Operate) {

                return actOperate((HeroAction.Operate) curAction);

            }
        }

        return false;
    }

    public void busy() {
        ready = false;
    }

    private void ready() {
        if (sprite.looping()) sprite.idle();
        curAction = null;
        damageInterrupt = true;
        ready = true;

        AttackIndicator.updateState();

        GameScene.ready();
    }

    public void interrupt() {
        if (isAlive() && curAction != null && curAction instanceof HeroAction.Move && curAction.dst != pos) {
            lastAction = curAction;
        }
        curAction = null;
    }

    public void resume() {
        curAction = lastAction;
        lastAction = null;
        damageInterrupt = false;
        next();
    }

    private boolean actMove(HeroAction.Move action) {

        if (action.press && action.dst == pos && canPressFromAbove()
                && SpacebaseRun.level.canPress(pos)) {
            SpacebaseRun.level.press(pos, this, true);
            spend(TICK);
            curAction = null;
            return true;
        }

        if (getCloser(action.dst)) {

            return true;

        } else {
            if (SpacebaseRun.level.adjacent(pos, action.dst)
                    && (SpacebaseRun.level.map[action.dst] == Terrain.BARRICADE
                    || SpacebaseRun.level.map[action.dst] == Terrain.BOOKSHELF)
                    && loaderArmEquipped()) {
                smashLoaderObstacle(action.dst, Terrain.EMPTY);
                return false;
            }

            if (pos == action.dst && SpacebaseRun.level instanceof SecurityBossLevel) {
                ((SecurityBossLevel) SpacebaseRun.level).useTransporter(pos);
            }
            if (SpacebaseRun.level.map[pos] == Terrain.SIGN) {
                Sign.read(pos);
            }
            ready();

            return false;
        }
    }

    private boolean actSwapDrone(HeroAction.SwapDrone action) {
        Drone drone = action.drone;
        // Recheck the target: a controller can be scrapped while approaching it.
        if (!drone.isAlive() || !drone.ally || drone.hostile
                || Actor.findChar(drone.pos) != drone) {
            ready();
            return false;
        }
        if (!SpacebaseRun.level.adjacent(pos, drone.pos)) {
            if (Level.fieldOfView[drone.pos] && getCloser(drone.pos)) return true;
            ready();
            return false;
        }
        // A flying drone can occupy a chasm or wall that the hero cannot enter.
        // Vertigo could redirect either move and leave the two actors overlapping.
        if (rooted || drone.rooted || buff(Vertigo.class) != null
                || drone.buff(Vertigo.class) != null
                || Level.solid[drone.pos]
                || !(Level.passable[drone.pos] || (flying && Level.avoid[drone.pos]))
                || (!flying && Level.pit[drone.pos])) {
            ready();
            return false;
        }
        int heroCell = pos;
        int droneCell = drone.pos;
        ready();
        drone.move(heroCell);
        drone.sprite.move(droneCell, heroCell);
        sprite.move(heroCell, droneCell);
        move(droneCell); // Normal movement applies vents, plasma and vacuum rules.
        spend(1 / speed());
        busy();
        return true;
    }

    private boolean actInteract(HeroAction.Interact action) {

        NPC npc = action.npc;

        if (SpacebaseRun.level.adjacent(pos, npc.pos)) {

            ready();
            sprite.turnTo(pos, npc.pos);
            if (LastLevel.Rescue.offer(npc)) return false;
            return npc.interact();

        } else {

            if (Level.fieldOfView[npc.pos] && getCloser(npc.pos)) {

                return true;

            } else {
                ready();
                return false;
            }

        }
    }

    private boolean actMake(HeroAction.WorkshopMake action) {
        int dst = action.dst;
        if (pos == dst || SpacebaseRun.level.adjacent(pos, dst)) {

            ready();

            Heap heap = SpacebaseRun.level.heaps.get(dst);
            if (heap != null && heap.type == Type.TO_MAKE && heap.size() == 1) {
                GameScene.show(new WndBotMake(heap, true));
            }

            return false;

        } else if (getCloser(dst)) {

            return true;

        } else {
            ready();
            return false;
        }
    }

    private boolean actMake(HeroAction.Make action) {
        int dst = action.dst;
        if (SpacebaseRun.visible[dst]) {

            ready();
            CraftingTerminal.operate(this, dst);
            return false;

        } else if (getCloser(dst)) {

            return true;

        } else {
            ready();
            return false;
        }
    }

    private boolean actOperate(HeroAction.Operate action) {
        int dst = action.dst;
        if (pos == dst || SpacebaseRun.level.adjacent(pos, dst)) {

            ready();
            sprite.operate(dst);
            if (SpacebaseRun.level.map[dst] == Terrain.BREAKER) {
                FloorBreaker.operate(dst);
            } else if (SpacebaseRun.level instanceof LastLevel) {
                ((LastLevel) SpacebaseRun.level).operate(dst);
            }
            return false;

        } else if (getCloser(dst)) {

            return true;

        } else {
            ready();
            return false;
        }
    }

    private boolean actPickUp(HeroAction.PickUp action) {
        int dst = action.dst;
        if (pos == dst) {

            Heap heap = SpacebaseRun.level.heaps.get(pos);
            if (heap != null) {
                Item item = heap.peek();
                if (item.doPickUp(this)) {
                    YRescueJourney journey = buff(YRescueJourney.class);
                    if (journey != null) journey.recordArenaLoot(item);
                    heap.pickUp();

                    if (item instanceof MedigelDroplet
                            || item instanceof TimeFolder.TimeBattery
                            || item instanceof HoloPad.HoloBattery
                            || item instanceof Key) {
                        //Do Nothing
                    } else {

                        boolean important =
                                ((item instanceof UpgradePatch || item instanceof EnhancementUpgrade) && ((Upgrade) item).isKnown()) ||
                                        ((item instanceof MyoFiberPlasmid || item instanceof TitanPlasmid) && ((Plasmid) item).isKnown());
                        if (important) {
                            GLog.p(Messages.get(this, "you_now_have", item.name()));
                        } else {
                            GLog.i(Messages.get(this, "you_now_have", item.name()));
                        }
                    }

                    if (!heap.isEmpty()) {
                        GLog.i(Messages.get(this, "something_else"));
                    }
                    curAction = null;
                } else {
                    heap.sprite.drop();
                    ready();
                }
            } else {
                ready();
            }

            return false;

        } else if (getCloser(dst)) {

            return true;

        } else {
            ready();
            return false;
        }
    }

    private boolean actOpenChest(HeroAction.OpenChest action) {
        int dst = action.dst;
        if (SpacebaseRun.level.adjacent(pos, dst) || pos == dst) {

            Heap heap = SpacebaseRun.level.heaps.get(dst);
            if (heap != null && (heap.type != Type.HEAP && heap.type != Type.TO_MAKE)) {

                if ((heap.type == Type.LOCKED_CHEST || heap.type == Type.CRYSTAL_CHEST)
                        && belongings.specialKeys[SpacebaseRun.depth] < 1) {

                    GLog.w(Messages.get(this, "locked_chest"));
                    ready();
                    return false;

                }

                if (heap.type == Type.JAMMED_CHEST) {
                    GLog.w(Messages.get(this, "jammed_chest"));
                    ready();
                    return false;
                }

                switch (heap.type) {
                    case CMD_TERMINAL:
                        Sample.INSTANCE.play(Assets.SND_TOMB);
                        Camera.main.shake(1, 0.5f);
                        break;
                    case EMPTY_SPACESUIT:
                    case REMAINS:
                        break;
                    default:
                        Sample.INSTANCE.play(Assets.SND_UNLOCK);
                }

                spend(Key.TIME_TO_UNLOCK);
                sprite.operate(dst);

            } else {
                ready();
            }

            return false;

        } else if (getCloser(dst)) {

            return true;

        } else {
            ready();
            return false;
        }
    }

    private boolean actUnlock(HeroAction.Unlock action) {
        int doorCell = action.dst;
        if (SpacebaseRun.level.adjacent(pos, doorCell)) {

            boolean hasKey = false;
            int door = SpacebaseRun.level.map[doorCell];

            if (door == Terrain.LOCKED_DOOR && loaderArmEquipped()) {
                smashLoaderObstacle(doorCell, Terrain.OPEN_DOOR);
                return false;
            }

            if (door == Terrain.LOCKED_DOOR
                    && belongings.ironKeys[SpacebaseRun.depth] > 0) {

                hasKey = true;

            } else if (door == Terrain.LOCKED_EXIT
                    && belongings.specialKeys[SpacebaseRun.depth] > 0) {

                hasKey = true;

            }

            if (hasKey) {

                spend(Key.TIME_TO_UNLOCK);
                sprite.operate(doorCell);

                Sample.INSTANCE.play(Assets.SND_UNLOCK);

            } else {
                GLog.w(Messages.get(this, "locked_door"));
                ready();
            }

            return false;

        } else if (getCloser(doorCell)) {

            return true;

        } else {
            ready();
            return false;
        }
    }

    private boolean loaderArmEquipped() {
        return belongings.armor instanceof Loader && belongings.weapon instanceof LoaderArm;
    }

    private void smashLoaderObstacle(int cell, int replacement) {
        curAction = null;
        sprite.turnTo(pos, cell);
        Sample.INSTANCE.play(Assets.SND_HIT);
        Level.set(cell, replacement);
        if (SpacebaseRun.level instanceof SecurityBossLevel)
            ((SecurityBossLevel) SpacebaseRun.level).doorOpened(cell);
        GameScene.updateMap(cell);
        spendAndNext(1f);
    }

    private boolean actDescend(HeroAction.Descend action) {
        int stairs = action.dst;
        if (pos == stairs && pos == SpacebaseRun.level.exit) {

            curAction = null;

            YRescueJourney journey = buff(YRescueJourney.class);
            if (journey != null && journey.visitingStation()) {
                GameScene.show(new WndOptions(Messages.get(Y.class, "name"),
                        Messages.get(Y.class, "rescue_exit", journey.sourceDepth),
                        Messages.get(Y.class, "rescue_continue"), Messages.get(Y.class, "rescue_ask")) {
                    @Override protected void onSelect(int index) {
                        if (index == 0) confirmCatAndDescend();
                        else journey.requestReturn();
                    }

                    @Override public void onBackPressed() {
                        hide();
                        ready();
                    }
                });
            } else {
                confirmCatAndDescend();
            }
            return false;

        } else if (getCloser(stairs)) {

            return true;

        } else {
            ready();
            return false;
        }
    }

    private void confirmCatAndDescend() {
        if (StationCat.isFollowing() && SpacebaseRun.bossLevel(SpacebaseRun.depth + 1)) {
            GameScene.show(new WndOptions(
                    Messages.get(this, "cat_boss_title"),
                    Messages.get(this, "cat_boss_warning"),
                    Messages.get(this, "cat_boss_bring"),
                    Messages.get(this, "cat_boss_leave")) {
                @Override
                protected void onSelect(int index) {
                    if (index == 1) {
                        StationCat.abandonFollower(SpacebaseRun.level);
                    }
                    proceedDescend();
                }
            });
        } else {
            proceedDescend();
        }
    }

    private void proceedDescend() {
            YRescueJourney journey = buff(YRescueJourney.class);
            if (journey != null && journey.visitingStation()) journey.detach();

            Buff buff = buff(TimeFolder.timeFreeze.class);
            if (buff != null) buff.detach();

            for (Mob mob : SpacebaseRun.level.mobs.toArray(new Mob[0]))
                if (mob instanceof HoloPad.HologramHero) mob.destroy();

            GameScene.travelByPad(InterlevelScene.Mode.DESCEND);
    }

    private boolean actAscend(HeroAction.Ascend action) {
        int stairs = action.dst;
        if (pos == stairs && isBreachShortcutDoor(stairs)) {
            travelThroughBreachShortcut();
            return false;
        }
        if (pos == stairs && pos == SpacebaseRun.level.entrance) {

            if (SpacebaseRun.depth == 1) {

                if (belongings.getItem(EscapePodOverride.class) == null) {
                    ready();
                    if (Statistics.breachShortcutMelted) {
                        GameScene.show(new WndMessage(Messages.get(this, "breach_shortcut_melted")));
                    } else {
                        GameScene.show(new WndOptions(
                                Messages.get(this, "breach_shortcut_title"),
                                Messages.get(this, "breach_shortcut_warning"),
                                Messages.get(this, "breach_shortcut_proceed"),
                                Messages.get(this, "breach_shortcut_cancel")) {
                            @Override
                            protected void onSelect(int index) {
                                if (index == 0) travelThroughBreachShortcut();
                            }
                        });
                    }
                } else {
                    EscapePodScene.launch(EscapePodOverride.victoryCause());
                }

            } else {

                curAction = null;

                Hunger hunger = buff(Hunger.class);
                if (hunger != null && !hunger.isStarving()) {
                    hunger.reduceHunger(-Hunger.STARVING / 10);
                }

                Buff buff = buff(TimeFolder.timeFreeze.class);
                if (buff != null) buff.detach();

                for (Mob mob : SpacebaseRun.level.mobs.toArray(new Mob[0]))
                    if (mob instanceof HoloPad.HologramHero) mob.destroy();

                GameScene.travelByPad(InterlevelScene.Mode.ASCEND);
            }

            return false;

        } else if (getCloser(stairs)) {

            return true;

        } else {
            ready();
            return false;
        }
    }

    private boolean isBreachShortcutDoor(int cell) {
        return !SpacebaseRun.isRescueSideLevel()
                && SpacebaseRun.level instanceof DeepContainmentCoreLevel
                && ((DeepContainmentCoreLevel) SpacebaseRun.level).isShortcutDoor(cell);
    }

    private void travelThroughBreachShortcut() {
        curAction = null;
        Buff.detach(this, TimeFolder.timeFreeze.class);
        for (Mob mob : SpacebaseRun.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof HoloPad.HologramHero) mob.destroy();
        }
        GameScene.travelByPad(InterlevelScene.Mode.BREACH_SHORTCUT);
    }

    private boolean actAttack(HeroAction.Attack action) {

        enemy = action.target;

        if (enemy.isAlive() && canAttack(enemy) && !isCharmedBy(enemy)) {

            Camoflage.dispel();
            spend(attackDelay());
            sprite.attack(enemy.pos);

            return false;

        } else {

            if (Level.fieldOfView[enemy.pos] && getCloser(enemy.pos)) {

                return true;

            } else {
                ready();
                return false;
            }

        }
    }

    public Char enemy() {
        return enemy;
    }

    public void rest(boolean fullRest) {
        spendAndNext(TIME_TO_REST);
        if (!fullRest) {
            sprite.showStatus(CharSprite.DEFAULT, Messages.get(this, "wait"));
        }
        resting = fullRest;
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        KindOfWeapon wep = rangedWeapon != null ? rangedWeapon : meleeWeapon();

        if (wep != null) damage = wep.proc(this, enemy, damage);

        if (buff(Shapeshifted.class) != null
                && enemy instanceof Mob
                && ((Mob) enemy).surprisedBy(this)) {
            damage += Math.max(3, Math.round(damage * 0.5f));
        }

        switch (subClass) {
            case SNIPER:
                if (rangedWeapon != null) {
                    Buff.prolong(this, Targeted.class, attackDelay() * 1.1f).object = enemy.id();
                }
                break;
            default:
        }


        return damage;
    }

    @Override
    public int defenseProc(Char enemy, int damage) {
        WeakForcefield.Armor armor = buff(WeakForcefield.Armor.class);
        if (armor != null) {
            damage = armor.absorb(damage);
        }

        KoltoPod.Health health = buff(KoltoPod.Health.class);
        if (health != null) {
            health.absorb(damage);
        }

        if (belongings.armor != null) {
            damage = belongings.armor.proc(enemy, this, damage);
        }

        return damage;
    }

    @Override
    public void damage(int dmg, Object src) {
        if (DeveloperTools.god()) return;
        YRescueJourney journey = buff(YRescueJourney.class);
        if (journey != null && journey.phase == YRescueJourney.Phase.RESOLVING) return;
        if (buff(TimeFolder.timeStasis.class) != null)
            return;

        // Toxic gas deals direct damage; stop it before shields or damage procs are spent.
        if (src instanceof ToxicGas && belongings.armor != null
                && belongings.armor.providesLifeSupport())
            return;

        HoverPod pod = HoverPod.equipped(this);
        boolean hullStrike = src instanceof HullListener;
        if (dmg > 0 && pod != null && HoverPod.blocksImpact(src)) {
            pod.absorbHit(this, src);
            return;
        }

        // Command plasma cuts through ordinary armor; Loader plating is the exception.
        if (src instanceof Plasma) {
            if (belongings.armor instanceof Loader) return;

            // The Frontier shield's active forcefield can absorb some of a plasma strike.
            WeakForcefield.Armor field = buff(WeakForcefield.Armor.class);
            if (field != null) dmg = field.absorbPlasma(dmg);
            if (dmg <= 0) return;
        }

        if (!(src instanceof Hunger || src instanceof Viscosity.DeferedDamage) && damageInterrupt) {
            interrupt();
            resting = false;
        }

        if (this.buff(Knockout.class) != null) {
            Buff.detach(this, Knockout.class);
            GLog.w(Messages.get(this, "pain_resist"));
        }

        if (!hullStrike) {
            StrongForcefield.Shield shield = buff(StrongForcefield.Shield.class);
            if (shield != null) {
                dmg = shield.proc(dmg, (src instanceof Char ? (Char) src : null), this);
            }

            int tenacity = SteelModule.getBonus(this, SteelModule.Tenacity.class);
            if (tenacity != 0) //(HT - HP)/HT = heroes current % missing health.
                dmg = (int) Math.ceil((float) dmg * Math.pow(0.85, tenacity * ((float) (HT - HP) / HT)));

            //TODO improve this when I have proper damage source logic
            if (belongings.armor != null && belongings.armor.hasEnhancement(EMP.class)
                    && ElementsModule.FULL.contains(src.getClass())) {
                dmg -= Random.NormalIntRange(belongings.armor.DRMin(), belongings.armor.DRMax()) / 2;
            }
        }

        if (subClass == HeroSubClass.BERSERKER && berserk == null) {
            berserk = Buff.affect(this, Berserk.class);
        }

        super.damage(dmg, src, hullStrike);

        if (!emergencyEating && heroClass != HeroClass.DM3000 && isAlive() && HP > 0 && HP * 4 <= HT) {
            emergencyEat();
        }
    }

    private void emergencyEat() {
        Food food = emergencyFood();
        if (food == null) {
            return;
        }

        emergencyEating = true;
        try {
            GLog.w(Messages.get(this, "auto_eat"));
            food.emergencyEat(this);
        } finally {
            emergencyEating = false;
        }
    }

    private Food emergencyFood() {
        for (Item item : belongings.backpack.items) {
            if (!(item instanceof Food)) {
                continue;
            }

            if (item instanceof AlienPod && ((AlienPod) item).plasmidAttrib == null) {
                continue;
            }

            if (item.actions(this).contains(Food.AC_USE)) {
                return (Food) item;
            }
        }
        return null;
    }

    private void checkVisibleMobs() {
        ArrayList<Mob> visible = new ArrayList<>();

        boolean newMob = false;

        Mob target = null;
        for (Mob m : SpacebaseRun.level.mobs) {
            if (Level.fieldOfView[m.pos] && m.hostile) {
                visible.add(m);
                if (!visibleEnemies.contains(m)) {
                    newMob = true;
                }

                if (!mindVisionEnemies.contains(m) && QuickSlotButton.autoAim(m) != -1) {
                    if (target == null) {
                        target = m;
                    } else if (distance(target) > distance(m)) {
                        target = m;
                    }
                }
            }
        }

        if (target != null && (QuickSlotButton.lastTarget == null ||
                !QuickSlotButton.lastTarget.isAlive() ||
                !SpacebaseRun.visible[QuickSlotButton.lastTarget.pos])) {
            QuickSlotButton.target(target);
        }

        if (newMob) {
            interrupt();
            resting = false;
        }

        visibleEnemies = visible;
    }

    public int visibleEnemies() {
        return visibleEnemies.size();
    }

    public Mob visibleEnemy(int index) {
        return visibleEnemies.get(index % visibleEnemies.size());
    }

    public boolean canFlyOver(int cell) {
        // Deck 26 seals its pits to prevent walking or jumping off the bridge.
        Level level = SpacebaseRun.level;
        return flying && level.insideMap(cell) && level.map[cell] == Terrain.CHASM;
    }

    private boolean getCloser(final int target) {

        com.wafitz.pixelspacebase.levels.DarkMazeLevel maze =
                SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel
                        ? (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level : null;
        if (maze != null && (!maze.canStep(pos, target) || path != null)
                && !maze.navigationVisible(target)) {
            path = null;
            return false;
        }

        if (target == pos) {
            path = null;
            return false;
        }

        if (rooted) {
            Camera.main.shake(1, 1f);
            return false;
        }

        int step = -1;

        if (SpacebaseRun.level.adjacent(pos, target)) {

            path = null;

            if (Actor.findChar(target) == null) {
                if (Level.pit[target] && !flying && !Level.solid[target]) {
                    if (!Chasm.jumpConfirmed) {
                        Chasm.heroJump(this);
                        interrupt();
                    } else {
                        Chasm.heroFall(target);
                    }
                    return false;
                }
                if (Level.passable[target] || Level.avoid[target] || canFlyOver(target)) {
                    step = target;
                }
            }

        } else {

            boolean newPath = false;
            if (path == null || path.isEmpty() || !SpacebaseRun.level.adjacent(pos, path.getFirst()))
                newPath = true;
            else if (path.getLast() != target)
                newPath = true;
            else {
                //looks ahead for path validity, up to length-1 or 2.
                //Note that this is shorter than for mobs, so that mobs usually yield to the hero
                int lookAhead = (int) GameMath.gate(0, path.size() - 1, 2);
                for (int i = 0; i < lookAhead; i++) {
                    int cell = path.get(i);
                    if ((!Level.passable[cell] && !canFlyOver(cell))
                            || (!flying && SpacebaseRun.level.isPlasmaCell(cell))
                            || (SpacebaseRun.visible[cell] && Actor.findChar(cell) != null)) {
                        newPath = true;
                        break;
                    }
                }
            }

            if (newPath) {

                int len = SpacebaseRun.level.length();
                boolean[] p = Level.passable;
                boolean[] v = SpacebaseRun.level.visited;
                boolean[] m = SpacebaseRun.level.mapped;
                boolean[] passable = new boolean[len];
                for (int i = 0; i < len; i++) {
                    passable[i] = (p[i] && (v[i] || m[i])) || canFlyOver(i);
                }

                path = SpacebaseRun.findPath(this, pos, target, passable, Level.fieldOfView);
            }

            if (path == null) return false;
            step = path.removeFirst();

        }

        if (step != -1) {
            if (!SpacebaseRun.level.isVacuum(pos) && !SpacebaseRun.level.isVacuum(step)) {
                vacuumWarningActive = false;
                vacuumReturnCell = -1;
            }

            if (needsVacuumWarningBeforeStep(step)) {
                vacuumWarningActive = true;
                vacuumReturnCell = pos;
                path = null;
                showVacuumWarning();
                ready();
                return false;
            }

            int moveTime = 1;
            if (belongings.armor != null && belongings.armor.hasEnhancement(Forcefield.class) &&
                    (SpacebaseRun.level.map[pos] == Terrain.DOOR
                            || SpacebaseRun.level.map[pos] == Terrain.OPEN_DOOR
                            || SpacebaseRun.level.map[step] == Terrain.DOOR
                            || SpacebaseRun.level.map[step] == Terrain.OPEN_DOOR)) {
                moveTime *= 2;
            }
            boolean running = !SpacebaseRun.level.adjacent(pos, target);
            sprite.move(pos, step);
            move(step);
            if (running && !flying) HullListener.hearHero(this);

            // Unarmored movement is faster, but attacks and other timed actions are unchanged.
            spend(moveTime / (speed() * (belongings.armor == null ? 1.5f : 1f)));

            return true;

        } else {

            return false;

        }

    }

    public boolean canPressFromAbove() {
        return flying || (belongings != null && HoverPod.equipped(this) != null);
    }

    public boolean handle(int cell) {
        return handle(cell, false);
    }

    public boolean handle(int cell, boolean mapTap) {

        if (cell == -1) {
            return false;
        }

        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel && cell != pos) {
            com.wafitz.pixelspacebase.levels.DarkMazeLevel maze = (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level;
            if (!maze.canStep(pos, cell) && !maze.navigationVisible(cell)) {
                GLog.i(Messages.get(maze, "one_step"));
                return false;
            }
            if (!Level.passable[cell]) {
                maze.recordBlockedStep();
                GLog.i(Messages.get(maze, "blocked"));
                return false;
            }
            path = null;
        }

        Char ch;
        Heap heap;

        heap = SpacebaseRun.level.heaps.get(cell);
        int bayTarget;

        if (mapTap && cell == pos && canPressFromAbove() && SpacebaseRun.level.canPress(cell)) {

            curAction = new HeroAction.Move(cell, true);
            lastAction = null;

        } else if (SpacebaseRun.level.map[cell] == Terrain.CRAFTING
                && (cell != pos || (mapTap && canPressFromAbove()))) {

            curAction = new HeroAction.Make(cell);

        } else if (Level.fieldOfView[cell] && (ch = Actor.findChar(cell)) instanceof Mob) {

            if (ch instanceof Drone && ((Drone) ch).ally && !((Drone) ch).hostile) {
                curAction = new HeroAction.SwapDrone((Drone) ch);
            } else if (ch instanceof NPC) {
                curAction = new HeroAction.Interact((NPC) ch);
            } else {
                BlasterWeapon blaster = BlasterWeapon.selectedBlaster(this);
                if (blaster != null && blaster.isHeld() && ((Mob) ch).hostile && !isCharmedBy(ch)) {
                    blaster.shootAt(this, cell);
                    return false; // The blaster handles turn advancement.
                }
                curAction = new HeroAction.Attack(ch);
            }

        } else if (heap != null) {
            // wafitz.v1: Auto pickup no matter what

            switch (heap.type) {
                case HEAP:
                    curAction = new HeroAction.PickUp(cell);
                    break;
                case TO_MAKE:
                    curAction = heap.size() == 1 && heap.peek().cost() > 0 ?
                            new HeroAction.WorkshopMake(cell) :
                            new HeroAction.PickUp(cell);
                    break;
                default:
                    curAction = new HeroAction.OpenChest(cell);
            }

        } else if (SpacebaseRun.level instanceof LastLevel
                && (bayTarget = ((LastLevel) SpacebaseRun.level).operationTarget(cell)) >= 0) {

            curAction = new HeroAction.Operate(bayTarget);

        } else if (SpacebaseRun.level.map[cell] == Terrain.BREAKER) {

            curAction = new HeroAction.Operate(cell);

        } else if (SpacebaseRun.level.map[cell] == Terrain.LOCKED_DOOR || SpacebaseRun.level.map[cell] == Terrain.LOCKED_EXIT) {

            curAction = new HeroAction.Unlock(cell);

        } else if (SpacebaseRun.depth > 0 && !SpacebaseRun.isRescueSideLevel() && cell == SpacebaseRun.level.exit && SpacebaseRun.depth < 26) {

            curAction = new HeroAction.Descend(cell);

        } else if (isBreachShortcutDoor(cell)
                || (SpacebaseRun.depth > 0 && !SpacebaseRun.isRescueSideLevel() && cell == SpacebaseRun.level.entrance)) {

            curAction = new HeroAction.Ascend(cell);

        } else {

            curAction = new HeroAction.Move(cell, false);
            lastAction = null;

        }

        return true;
    }

    public void earnExp(int exp) {

        this.exp += exp;
        float percent = exp / (float) maxExp();

        GravityGun.gravityRecharge gravityRecharge = buff(GravityGun.gravityRecharge.class);
        if (gravityRecharge != null) gravityRecharge.gainExp(percent);

        SurvivalModule.hornRecharge horn = buff(SurvivalModule.hornRecharge.class);
        if (horn != null) horn.gainCharge(percent);

        if (subClass == HeroSubClass.BERSERKER) {
            berserk = Buff.affect(this, Berserk.class);
            berserk.recover(percent);
        }

        boolean levelUp = false;
        while (this.exp >= maxExp()) {
            this.exp -= maxExp();
            if (lvl < MAX_LEVEL) {
                lvl++;
                levelUp = true;

                HT += 5;
                HP += 5;
                attackSkill++;
                defenseSkill++;
                applyShapeshifterStrengthProgression(true);

            } else {
                Buff.prolong(this, CombatFocus.class, 30f);
                this.exp = 0;

                GLog.p(Messages.get(this, "level_cap"));
                Sample.INSTANCE.play(Assets.SND_LEVELUP);
            }

            if (lvl < 10) {
                updateAwareness();
            }
        }

        if (levelUp) {

            GLog.p(Messages.get(this, "new_level"), lvl);
            sprite.showStatus(CharSprite.POSITIVE, Messages.get(Hero.class, "level_up"));
            Sample.INSTANCE.play(Assets.SND_LEVELUP);

            Badges.validateLevelReached();
        }
    }

    public int maxExp() {
        int maxExp = 5 + lvl * 5;
        if (heroClass == HeroClass.SHAPESHIFTER) {
            maxExp = Math.max(1, Math.round(maxExp * SHAPESHIFTER_EXP_SCALE));
        }
        return maxExp;
    }

    private void applyShapeshifterStrengthProgression(boolean announce) {
        int target = shapeshifterStrengthProgressionForLevel();
        while (shapeshifterStrengthProgression < target) {
            shapeshifterStrengthProgression++;
            STR++;
            if (announce) {
                GLog.p(Messages.get(this, "shapeshifter_strength"));
                sprite.showStatus(CharSprite.POSITIVE, "+1STR");
            }
        }
    }

    private int shapeshifterStrengthProgressionForLevel() {
        if (heroClass != HeroClass.SHAPESHIFTER) {
            return 0;
        } else if (lvl >= SHAPESHIFTER_SECOND_STRENGTH_LEVEL) {
            return 2;
        } else if (lvl >= SHAPESHIFTER_FIRST_STRENGTH_LEVEL) {
            return 1;
        } else {
            return 0;
        }
    }

    void updateAwareness() {
        awareness = (float) (1 - Math.pow(
                (heroClass == HeroClass.SHAPESHIFTER ? 0.85 : 0.90),
                (1 + Math.min(lvl, 9)) * 0.5
        ));
    }

    public boolean isStarving() {
        return buff(Hunger.class) != null && buff(Hunger.class).isStarving();
    }

    @Override
    public void add(Buff buff) {

        if (buff(TimeFolder.timeStasis.class) != null)
            return;

        super.add(buff);

        if (sprite != null) {
            String msg = buff.heroMessage();
            if (msg != null) {
                GLog.w(msg);
            }

            if (buff instanceof Paralysis || buff instanceof Vertigo) {
                interrupt();
            }

        }

        BuffIndicator.refreshHero();
    }

    @Override
    public void remove(Buff buff) {
        super.remove(buff);

        BuffIndicator.refreshHero();
    }

    @Override
    public int stealth() {
        int stealth = super.stealth();

        stealth += EvasionModule.getBonus(this, EvasionModule.Evasion.class);

        if (belongings.armor != null && belongings.armor.hasEnhancement(Obfuscation.class)) {
            stealth += belongings.armor.level();
        }
        return stealth;
    }

    @Override
    public void die(Object cause) {
        if (DeveloperTools.god()) {
            HP = HT;
            return;
        }

        curAction = null;
        YRescueJourney journey = buff(YRescueJourney.class);
        if (journey != null && journey.rescueLethalDefeat()) return;

        Clone clone = null;

        //look for revival items in player inventory, prioritize stabilized ones.
        for (Item item : belongings) {
            if (item instanceof Clone) {
                if (clone == null || ((Clone) item).isStabilized()) {
                    clone = (Clone) item;
                }
            }
        }

        if (clone != null && clone.isStabilized()) {
            this.HP = HT / 4;

            //ensures that you'll get to act first in almost any case, to prevent reviving and then instantly dieing again.
            Buff.detach(this, Paralysis.class);
            spend(-cooldown());

            new Flare(8, 32).color(0xFFFF66, true).show(sprite, 2f);
            CellEmitter.get(this.pos).start(Speck.factory(Speck.LIGHT), 0.2f, 3);

            clone.detach(belongings.backpack);

            Sample.INSTANCE.play(Assets.SND_TELEPORT);
            GLog.w(Messages.get(this, "revive"));
            Statistics.clonesSpent++;

            return;
        }

        Actor.fixTime();
        super.die(cause);

        if (clone == null) {

            reallyDie(cause);

        } else {

            SpacebaseRun.deleteGame(SpacebaseRun.hero.heroClass, false);
            GameScene.show(new WndResurrect(clone, cause));

        }
    }

    // No body remains for a clone or a rescue.
    public void permanentDeath(Class<?> cause, String message) {
        if (DeveloperTools.god()) {
            HP = HT;
            return;
        }
        curAction = null;
        berserk = null;
        Actor.fixTime();
        super.die(cause);
        reallyDie((Doom) () -> {
            GLog.n(message);
            if (!BuildConfig.DEBUG) Rankings.INSTANCE.submit(false, cause);
        });
    }

    public static void reallyDie(Object cause) {

        int length = SpacebaseRun.level.length();
        int[] map = SpacebaseRun.level.map;
        boolean[] visited = SpacebaseRun.level.visited;
        boolean[] discoverable = Level.discoverable;

        for (int i = 0; i < length; i++) {

            int terr = map[i];

            if (discoverable[i]) {

                visited[i] = true;
                if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
                    SpacebaseRun.level.discover(i);
                }
            }
        }

        Bones.leave();

        SpacebaseRun.observe();
        GameScene.updateFog();

        SpacebaseRun.hero.belongings.identify();

        int pos = SpacebaseRun.hero.pos;

        ArrayList<Integer> passable = new ArrayList<>();
        for (Integer ofs : PathFinder.NEIGHBOURS8) {
            int cell = pos + ofs;
            if ((Level.passable[cell] || Level.avoid[cell]) && SpacebaseRun.level.heaps.get(cell) == null) {
                passable.add(cell);
            }
        }
        Collections.shuffle(passable);

        ArrayList<Item> items = new ArrayList<>(SpacebaseRun.hero.belongings.backpack.items);
        for (Integer cell : passable) {
            if (items.isEmpty()) {
                break;
            }

            Item item = Random.element(items);
            SpacebaseRun.level.drop(item, cell).sprite.drop(pos);
            items.remove(item);
        }

        GameScene.gameOver();

        if (cause instanceof Hero.Doom) {
            ((Hero.Doom) cause).onDeath();
        }

        SpacebaseRun.deleteGame(SpacebaseRun.hero.heroClass, true);
    }

    //effectively cache this buff to prevent having to call buff(Berserk.class) a bunch.
    //This is relevant because we call isAlive during drawing, which has both performance
    //and concurrent modification implications if that method calls buff(Berserk.class)
    private Berserk berserk;

    @Override
    public boolean isAlive() {
        if (subClass == HeroSubClass.BERSERKER
                && berserk != null
                && berserk.berserking()) {
            return true;
        }
        return super.isAlive();
    }

    @Override
    public void move(int step, boolean teleporting) {
        int previousPos = pos;
        super.move(step, teleporting);

        if (!flying) {

            if (Level.water[pos]) {
                Sample.INSTANCE.play(Assets.SND_WATER, 1, 1, Random.Float(0.8f, 1.25f));
            } else {
                Sample.INSTANCE.play(Assets.SND_STEP);
            }
            SpacebaseRun.level.press(pos, this);
        }
        if (SpacebaseRun.level instanceof SecurityBossLevel)
            ((SecurityBossLevel) SpacebaseRun.level).step(pos);
        checkVacuumExposure(previousPos);
        if (SpacebaseRun.level instanceof com.wafitz.pixelspacebase.levels.DarkMazeLevel) {
            com.wafitz.pixelspacebase.levels.DarkMazeLevel maze =
                    (com.wafitz.pixelspacebase.levels.DarkMazeLevel) SpacebaseRun.level;
            maze.recordStep(previousPos, pos);
            maze.checkExit(pos);
        }
    }

    private void checkVacuumExposure(int previousPos) {
        if (canSurviveVacuum()) {
            vacuumWarningActive = false;
            vacuumReturnCell = -1;
            return;
        }

        boolean wasInVacuum = SpacebaseRun.level.isVacuum(previousPos);
        boolean isInVacuum = SpacebaseRun.level.isVacuum(pos);

        if (!isInVacuum) {
            if (wasInVacuum && vacuumWarningActive && pos != vacuumReturnCell) {
                killByVacuum();
                return;
            }
            vacuumWarningActive = false;
            vacuumReturnCell = -1;
            return;
        }

        if (vacuumWarningActive && wasInVacuum) {
            killByVacuum();
        } else if (!vacuumWarningActive) {
            vacuumWarningActive = true;
            vacuumReturnCell = previousPos;
            showVacuumWarning();
        }
    }

    private void showVacuumWarning() {
        GameScene.show(new WndMessage(Messages.get(this, "vacuum_warning")));
    }

    private void killByVacuum() {
        damage(HP + HT, new Doom() {
            @Override
            public void onDeath() {
                SpacebaseRun.fail(getClass());
                GLog.n(Messages.get(Hero.class, "vacuum_death"));
            }
        });
    }

    private boolean needsVacuumWarningBeforeStep(int step) {
        return !vacuumWarningActive
                && !SpacebaseRun.level.isVacuum(pos)
                && SpacebaseRun.level.isVacuum(step)
                && !canSurviveVacuum();
    }

    private boolean canSurviveVacuum() {
        return heroClass == HeroClass.DM3000
                || heroClass == HeroClass.SHAPESHIFTER
                || belongings.armor instanceof HoverPod
                || belongings.armor != null && belongings.armor.providesLifeSupport();
    }

    @Override
    public void onMotionComplete() {
        SpacebaseRun.observe();
        search(false);
    }

    @Override
    public void onAttackComplete() {

        AttackIndicator.target(enemy);

        boolean hit = attack(enemy);
        Buff.detach(this, Shapeshifted.class);

        if (subClass == HeroSubClass.GLADIATOR) {
            if (hit) {
                Buff.affect(this, Combo.class).hit(enemy);
            } else {
                Combo combo = buff(Combo.class);
                if (combo != null) combo.miss();
            }
        }

        curAction = null;

        super.onAttackComplete();
    }

    @Override
    public void onOperateComplete() {

        if (curAction instanceof HeroAction.Unlock) {

            int doorCell = ((HeroAction.Unlock) curAction).dst;
            int door = SpacebaseRun.level.map[doorCell];

            if (door == Terrain.LOCKED_DOOR) {
                if (!(SpacebaseRun.level instanceof SecurityBlockLevel)
                        && !(SpacebaseRun.level instanceof SecurityBossLevel
                        && ((SecurityBossLevel) SpacebaseRun.level).reusableKey())) {
                    belongings.ironKeys[SpacebaseRun.depth]--;
                }
            } else {
                belongings.specialKeys[SpacebaseRun.depth]--;
            }
            StatusPane.needsKeyUpdate = true;

            Level.set(doorCell, door == Terrain.LOCKED_DOOR ? Terrain.DOOR : Terrain.UNLOCKED_EXIT);
            GameScene.updateMap(doorCell);
            if (SpacebaseRun.level instanceof SecurityBossLevel)
                ((SecurityBossLevel) SpacebaseRun.level).doorOpened(doorCell);

        } else if (curAction instanceof HeroAction.OpenChest) {

            Heap heap = SpacebaseRun.level.heaps.get(((HeroAction.OpenChest) curAction).dst);
            if (heap.type == Type.EMPTY_SPACESUIT || heap.type == Type.REMAINS) {
                Sample.INSTANCE.play(Assets.SND_BONES);
            } else if (heap.type == Type.LOCKED_CHEST || heap.type == Type.CRYSTAL_CHEST) {
                belongings.specialKeys[SpacebaseRun.depth]--;
            }
            StatusPane.needsKeyUpdate = true;
            heap.open(this);
        }
        curAction = null;

        super.onOperateComplete();
    }

    /*private static CellSelector.Listener informer = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            GameScene.examineCell(cell);
        }

        @Override
        public String prompt() {
            return "Select a cell to examine";
        }
    };*/

    public boolean search(boolean intentional) {

        boolean smthFound = false;

        int positive = 0;
        int negative = 0;

        int distance = 1 + positive + negative;

        float level = intentional ? (2 * awareness - awareness * awareness) : awareness;
        if (distance <= 0) {
            level /= 2 - distance;
            distance = 1;
        }

        int cx = pos % SpacebaseRun.level.width();
        int cy = pos / SpacebaseRun.level.width();
        int ax = cx - distance;
        if (ax < 0) {
            ax = 0;
        }
        int bx = cx + distance;
        if (bx >= SpacebaseRun.level.width()) {
            bx = SpacebaseRun.level.width() - 1;
        }
        int ay = cy - distance;
        if (ay < 0) {
            ay = 0;
        }
        int by = cy + distance;
        if (by >= SpacebaseRun.level.height()) {
            by = SpacebaseRun.level.height() - 1;
        }

        SurveyorModule.Survey survey = buff(SurveyorModule.Survey.class);

        boolean hovering = !intentional && canPressFromAbove();

        //malfunctioning talisman of survey makes unintentionally finding things impossible.
        if (survey != null && survey.isMalfunctioning()) {
            level = -1;
        }

        for (int y = ay; y <= by; y++) {
            for (int x = ax, p = ax + y * SpacebaseRun.level.width(); x <= bx; x++, p++) {

                if (SpacebaseRun.visible[p]) {

                    if (intentional) {
                        sprite.parent.addToBack(new CheckedCell(p));
                    }

                    if (hovering && SpacebaseRun.level.map[p] == Terrain.HIDDEN_VENT) continue;
                    if (Level.secret[p] && (intentional || Random.Float() < level)) {

                        int oldValue = SpacebaseRun.level.map[p];

                        GameScene.discoverTile(p, oldValue);

                        SpacebaseRun.level.discover(p);

                        MappingUpgrade.discover(p);

                        smthFound = true;
                        //informer.onSelect(null);

                        if (survey != null && !survey.isMalfunctioning())
                            survey.charge();
                    }
                }
            }
        }


        if (smthFound && intentional) {
            sprite.showStatus(CharSprite.DEFAULT, Messages.get(this, "search"));
            sprite.operate(pos);
            if (survey != null && survey.isMalfunctioning()) {
                GLog.n(Messages.get(this, "search_distracted"));
                spendAndNext(TIME_TO_SEARCH * 3);
            } else {
                spendAndNext(TIME_TO_SEARCH);
            }

        }

        if (smthFound) {
            GLog.w(Messages.get(this, "noticed_smth"));
            Sample.INSTANCE.play(Assets.SND_SECRET);
            interrupt();
        /*} else if (intentional) {
                GameScene.selectCell(informer);*/
        }

        return smthFound;
    }

    public void resurrect(int resetLevel) {

        HP = HT;
        SpacebaseRun.parts = 0;
        exp = 0;

        belongings.resurrect(resetLevel);

        live();
    }

    @Override
    public HashSet<Class<?>> resistances() {
        ElementsModule.Resistance r = buff(ElementsModule.Resistance.class);
        HashSet<Class<?>> resistances = new HashSet<>(r == null ? super.resistances() : r.resistances());
        if (heroClass == HeroClass.DM3000) {
            resistances.add(Fire.class);
            resistances.add(ToxicGas.class);
            resistances.add(Burning.class);
            resistances.add(Poison.class);
        }
        return resistances;
    }

    public boolean isImmuneToXenoInfection() {
        return heroClass == HeroClass.DM3000 || heroClass == HeroClass.SHAPESHIFTER;
    }

    @Override
    public HashSet<Class<?>> immunities() {
        HashSet<Class<?>> immunities = new HashSet<>();
        for (Buff buff : buffs()) {
            for (Class<?> immunity : buff.immunities)
                immunities.add(immunity);
        }
        if (belongings.armor instanceof Loader) {
            immunities.add(Burning.class);
        }
        if (belongings.armor != null && belongings.armor.providesLifeSupport()) {
            immunities.add(ConfusionGas.class);
            immunities.add(ParalyticGas.class);
            immunities.add(StenchGas.class);
            immunities.add(ToxicGas.class);
            immunities.add(VenomGas.class);
        }
        if (heroClass == HeroClass.DM3000) {
            immunities.add(Poison.class);
            immunities.add(Terror.class);
            immunities.add(Paralysis.class);
            immunities.add(Vertigo.class);
            immunities.add(ConfusionGas.class);
            immunities.add(ParalyticGas.class);
            immunities.add(StenchGas.class);
            immunities.add(ToxicGas.class);
            immunities.add(VenomGas.class);
        }
        if (isImmuneToXenoInfection()) {
            immunities.add(XenoInfection.class);
        }
        return immunities;
    }

    @Override
    public void next() {
        if (isAlive())
            super.next();
    }

    public interface Doom {
        void onDeath();
    }
}
