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
package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Hologram;
import com.wafitz.pixelspacebase.items.plasmids.CryoGrenade;
import com.wafitz.pixelspacebase.items.plasmids.ExperiencePlasmid;
import com.wafitz.pixelspacebase.items.plasmids.GravLiftPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.plasmids.FireGrenade;
import com.wafitz.pixelspacebase.items.plasmids.HealingPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.CloakPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.ParalysisGrenade;
import com.wafitz.pixelspacebase.items.plasmids.PolymerPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.TitanPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.SecurityPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.MyoFiberPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.ToxicGrenade;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.armor.HunterSpaceSuit;
import com.wafitz.pixelspacebase.items.armor.Loader;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.armor.Uniform;
import com.wafitz.pixelspacebase.items.equippablemodules.AlienDNA;
import com.wafitz.pixelspacebase.items.equippablemodules.EquippableModule;
import com.wafitz.pixelspacebase.items.equippablemodules.BuggyCompiler;
import com.wafitz.pixelspacebase.items.equippablemodules.FrontierTechShield;
import com.wafitz.pixelspacebase.items.equippablemodules.GravityGun;
import com.wafitz.pixelspacebase.items.equippablemodules.HoloPad;
import com.wafitz.pixelspacebase.items.equippablemodules.McGyvrModule;
import com.wafitz.pixelspacebase.items.equippablemodules.PortableMaker;
import com.wafitz.pixelspacebase.items.equippablemodules.StealthModule;
import com.wafitz.pixelspacebase.items.equippablemodules.StrongForcefield;
import com.wafitz.pixelspacebase.items.equippablemodules.SurveyorModule;
import com.wafitz.pixelspacebase.items.equippablemodules.SurvivalModule;
import com.wafitz.pixelspacebase.items.equippablemodules.TechToolkit;
import com.wafitz.pixelspacebase.items.equippablemodules.TimeFolder;
import com.wafitz.pixelspacebase.items.equippablemodules.WormholeGenerator;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.blasters.Disintegrator;
import com.wafitz.pixelspacebase.items.blasters.DominationBlaster;
import com.wafitz.pixelspacebase.items.blasters.EMP;
import com.wafitz.pixelspacebase.items.blasters.FlameThrower;
import com.wafitz.pixelspacebase.items.blasters.FreezeThrower;
import com.wafitz.pixelspacebase.items.blasters.LazerGun;
import com.wafitz.pixelspacebase.items.blasters.MissileBlaster;
import com.wafitz.pixelspacebase.items.blasters.ShockBlaster;
import com.wafitz.pixelspacebase.items.blasters.VampiricBlaster;
import com.wafitz.pixelspacebase.items.blasters.VenomBlaster;
import com.wafitz.pixelspacebase.items.blasters.WaveBlaster;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.food.Food;
import com.wafitz.pixelspacebase.items.food.MysteryMeat;
import com.wafitz.pixelspacebase.items.food.Pasty;
import com.wafitz.pixelspacebase.items.modules.AccuracyModule;
import com.wafitz.pixelspacebase.items.modules.AttackModule;
import com.wafitz.pixelspacebase.items.modules.BallisticModule;
import com.wafitz.pixelspacebase.items.modules.ElementsModule;
import com.wafitz.pixelspacebase.items.modules.EvasionModule;
import com.wafitz.pixelspacebase.items.modules.ForceModule;
import com.wafitz.pixelspacebase.items.modules.Module;
import com.wafitz.pixelspacebase.items.modules.PowerModule;
import com.wafitz.pixelspacebase.items.modules.SpeedModule;
import com.wafitz.pixelspacebase.items.modules.SteelModule;
import com.wafitz.pixelspacebase.items.modules.TargetingModule;
import com.wafitz.pixelspacebase.items.modules.TechModule;
import com.wafitz.pixelspacebase.items.upgrades.EchoLocationUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.EnhancementUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.RepairUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.DiagnosticScanUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.KnockoutUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.MappingUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.PsionicBlastUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.RechargeUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.Upgrade;
import com.wafitz.pixelspacebase.items.upgrades.PhaseShiftUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.PanicUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.UpgradePatch;
import com.wafitz.pixelspacebase.items.upgrades.AllGearUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.WeakCloneUpgrade;
import com.wafitz.pixelspacebase.items.weapon.Weapon;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightHammer;
import com.wafitz.pixelspacebase.items.weapon.melee.BrightSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.melee.DarkSaber;
import com.wafitz.pixelspacebase.items.weapon.melee.Dirk;
import com.wafitz.pixelspacebase.items.weapon.melee.RepulsorBaton;
import com.wafitz.pixelspacebase.items.weapon.melee.DualBlade;
import com.wafitz.pixelspacebase.items.weapon.melee.Flail;
import com.wafitz.pixelspacebase.items.weapon.melee.RaiderBlade;
import com.wafitz.pixelspacebase.items.weapon.melee.HoloAxe;
import com.wafitz.pixelspacebase.items.weapon.melee.HoloScimitar;
import com.wafitz.pixelspacebase.items.weapon.melee.ImperialShield;
import com.wafitz.pixelspacebase.items.weapon.melee.Knuckles;
import com.wafitz.pixelspacebase.items.weapon.melee.LazerSword;
import com.wafitz.pixelspacebase.items.weapon.melee.LazerWhip;
import com.wafitz.pixelspacebase.items.weapon.melee.MCPickAxe;
import com.wafitz.pixelspacebase.items.weapon.melee.OrbMelder;
import com.wafitz.pixelspacebase.items.weapon.melee.Sai;
import com.wafitz.pixelspacebase.items.weapon.melee.PhaseCutter;
import com.wafitz.pixelspacebase.items.weapon.melee.Spanner;
import com.wafitz.pixelspacebase.items.weapon.melee.Spear;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonAxe;
import com.wafitz.pixelspacebase.items.weapon.melee.UltonShield;
import com.wafitz.pixelspacebase.items.weapon.melee.Wrench;
import com.wafitz.pixelspacebase.items.weapon.missiles.CurareDart;
import com.wafitz.pixelspacebase.items.weapon.missiles.Dart;
import com.wafitz.pixelspacebase.items.weapon.missiles.HunterDisc;
import com.wafitz.pixelspacebase.items.weapon.missiles.HunterJavelin;
import com.wafitz.pixelspacebase.items.weapon.missiles.IncendiaryDart;
import com.wafitz.pixelspacebase.items.weapon.missiles.Nanobots;
import com.wafitz.pixelspacebase.items.weapon.missiles.Shuriken;
import com.wafitz.pixelspacebase.mines.AdrenalBoost;
import com.wafitz.pixelspacebase.mines.AlienEgg;
import com.wafitz.pixelspacebase.mines.DisorientationMine;
import com.wafitz.pixelspacebase.mines.FireMine;
import com.wafitz.pixelspacebase.mines.FlashMine;
import com.wafitz.pixelspacebase.mines.HunterTrapper;
import com.wafitz.pixelspacebase.mines.IceMine;
import com.wafitz.pixelspacebase.mines.KnockoutMine;
import com.wafitz.pixelspacebase.mines.KoltoPod;
import com.wafitz.pixelspacebase.mines.Mine;
import com.wafitz.pixelspacebase.mines.TeleportationPod;
import com.wafitz.pixelspacebase.mines.VenomMine;
import com.wafitz.pixelspacebase.mines.WeakForcefield;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class Generator {

    public enum Category {
        WEAPON(100, Weapon.class),
        WEP_T1(0, Weapon.class),
        WEP_T2(0, Weapon.class),
        WEP_T3(0, Weapon.class),
        WEP_T4(0, Weapon.class),
        WEP_T5(0, Weapon.class),
        ARMOR(60, Armor.class),
        PLASMID(500, Plasmid.class),
        UPGRADE(400, Upgrade.class),
        BLASTER(40, Blaster.class),
        MODULE(15, Module.class),
        EQUIPPABLE_MODULE(15, EquippableModule.class),
        DEVICE(50, Mine.Device.class),
        FOOD(0, Food.class),
        PARTS(500, Parts.class);

        public Class<?>[] classes;
        public float[] probs;

        public float prob;
        public Class<? extends Item> superClass;

        Category(float prob, Class<? extends Item> superClass) {
            this.prob = prob;
            this.superClass = superClass;
        }

        public static int order(Item item) {
            for (int i = 0; i < values().length; i++) {
                if (values()[i].superClass.isInstance(item)) {
                    return i;
                }
            }

            return item instanceof Container ? Integer.MAX_VALUE : Integer.MAX_VALUE - 1;
        }
    }

    private static final float[][] floorSetTierProbs = new float[][]{
            {0, 70, 20, 8, 2},
            {0, 25, 50, 20, 5},
            {0, 10, 40, 40, 10},
            {0, 5, 20, 50, 25},
            {0, 2, 8, 20, 70}
    };

    private static HashMap<Category, Float> categoryProbs = new HashMap<>();

    static final float[] INITIAL_ARTIFACT_PROBS = new float[]{0, 1, 0, 1, 0, 1, 1, 1, 1, 0, 0, 0, 1, 1};

    static {

        Category.PARTS.classes = new Class<?>[]{
                Parts.class};
        Category.PARTS.probs = new float[]{1};

        Category.UPGRADE.classes = new Class<?>[]{
                DiagnosticScanUpgrade.class,
                PhaseShiftUpgrade.class,
                RepairUpgrade.class,
                UpgradePatch.class,
                RechargeUpgrade.class,
                MappingUpgrade.class,
                EchoLocationUpgrade.class,
                PanicUpgrade.class,
                KnockoutUpgrade.class,
                EnhancementUpgrade.class,
                PsionicBlastUpgrade.class,
                WeakCloneUpgrade.class,
                AllGearUpgrade.class};
        Category.UPGRADE.probs = new float[]{30, 10, 20, 0, 15, 15, 12, 8, 8, 0, 4, 10, 2};

        Category.PLASMID.classes = new Class<?>[]{
                HealingPlasmid.class,
                ExperiencePlasmid.class,
                ToxicGrenade.class,
                ParalysisGrenade.class,
                FireGrenade.class,
                GravLiftPlasmid.class,
                MyoFiberPlasmid.class,
                SecurityPlasmid.class,
                PolymerPlasmid.class,
                CloakPlasmid.class,
                TitanPlasmid.class,
                CryoGrenade.class};
        Category.PLASMID.probs = new float[]{45, 4, 15, 10, 15, 10, 0, 20, 12, 10, 0, 10};

        //TODO: add last ones when implemented
        Category.BLASTER.classes = new Class<?>[]{
                MissileBlaster.class,
                ShockBlaster.class,
                Disintegrator.class,
                FlameThrower.class,
                VenomBlaster.class,
                WaveBlaster.class,
                //WandOfLivingEarth.class,
                FreezeThrower.class,
                LazerGun.class,
                //WandOfWarding.class,
                VampiricBlaster.class,
                DominationBlaster.class,
                EMP.class};
        Category.BLASTER.probs = new float[]{5, 4, 4, 4, 4, 3, /*3,*/ 4, 3, /*3,*/ 3, 3, 3};

        //see generator.randomWeapon
        Category.WEAPON.classes = new Class<?>[]{};
        Category.WEAPON.probs = new float[]{};

        Category.WEP_T1.classes = new Class<?>[]{
                Spanner.class,
                Knuckles.class,
                Dagger.class,
                DM3000Launcher.class,
                HunterDisc.class,
                Dart.class
        };
        Category.WEP_T1.probs = new float[]{1, 1, 1, 0, 0.5f, 1};

        Category.WEP_T2.classes = new Class<?>[]{
                Wrench.class,
                MCPickAxe.class,
                Spear.class,
                RepulsorBaton.class,
                Dirk.class,
                IncendiaryDart.class
        };
        Category.WEP_T2.probs = new float[]{6, 5, 5, 4, 4, 6};

        Category.WEP_T3.classes = new Class<?>[]{
                LazerSword.class,
                PhaseCutter.class,
                HoloScimitar.class,
                UltonShield.class,
                Sai.class,
                LazerWhip.class,
                Shuriken.class,
                CurareDart.class
        };
        Category.WEP_T3.probs = new float[]{6, 5, 5, 4, 4, 4, 6, 6};

        Category.WEP_T4.classes = new Class<?>[]{
                RaiderBlade.class,
                HoloAxe.class,
                Flail.class,
                DarkSaber.class,
                BrightSaber.class,
                HunterJavelin.class
        };
        Category.WEP_T4.probs = new float[]{6, 5, 5, 4, 4, 6};

        Category.WEP_T5.classes = new Class<?>[]{
                DualBlade.class,
                BrightHammer.class,
                OrbMelder.class,
                UltonAxe.class,
                ImperialShield.class,
                Nanobots.class
        };
        Category.WEP_T5.probs = new float[]{6, 5, 5, 4, 4, 6};

        //see Generator.randomArmor
        Category.ARMOR.classes = new Class<?>[]{
                Uniform.class,
                SpaceSuit.class,
                HunterSpaceSuit.class,
                HoverPod.class,
                Loader.class};
        Category.ARMOR.probs = new float[]{0, 0, 0, 0, 0};

        Category.FOOD.classes = new Class<?>[]{
                Food.class,
                Pasty.class,
                MysteryMeat.class};
        Category.FOOD.probs = new float[]{4, 1, 0};

        Category.MODULE.classes = new Class<?>[]{
                AccuracyModule.class,
                EvasionModule.class,
                ElementsModule.class,
                ForceModule.class,
                AttackModule.class,
                SpeedModule.class,
                BallisticModule.class, //currently removed from drop tables, pending rework
                PowerModule.class,
                TargetingModule.class,
                SteelModule.class,
                TechModule.class};
        Category.MODULE.probs = new float[]{1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1};

        Category.EQUIPPABLE_MODULE.classes = new Class<?>[]{
                StrongForcefield.class,
                AlienDNA.class,
                StealthModule.class,
                SurvivalModule.class,
                McGyvrModule.class,
                FrontierTechShield.class,
                SurveyorModule.class,
                TimeFolder.class,
                BuggyCompiler.class,
                TechToolkit.class, //currently removed from drop tables, pending rework.
                HoloPad.class, //starts with no chance of spawning, chance is set directly after the hologram quest.
                PortableMaker.class,
                GravityGun.class,
                WormholeGenerator.class
        };
        Category.EQUIPPABLE_MODULE.probs = INITIAL_ARTIFACT_PROBS.clone();

        Category.DEVICE.classes = new Class<?>[]{
                FireMine.Device.class,
                IceMine.Device.class,
                VenomMine.Device.class,
                FlashMine.Device.class,
                KoltoPod.Device.class,
                WeakForcefield.Device.class,
                TeleportationPod.Device.class,
                HunterTrapper.Device.class,
                AlienEgg.Device.class,
                KnockoutMine.Device.class,
                DisorientationMine.Device.class,
                AdrenalBoost.Device.class};
        Category.DEVICE.probs = new float[]{12, 12, 12, 12, 12, 12, 12, 0, 4, 12, 12, 1};
    }

    public static void reset() {
        for (Category cat : Category.values()) {
            categoryProbs.put(cat, cat.prob);
        }
    }

    public static Item random() {
        return random(Random.chances(categoryProbs));
    }

    public static Item random(Category cat) {
        try {

            categoryProbs.put(cat, categoryProbs.get(cat) / 2);

            switch (cat) {
                case ARMOR:
                    return randomArmor();
                case WEAPON:
                    return randomWeapon();
                case EQUIPPABLE_MODULE:
                    Item item = randomEquippableModule();
                    //if we're out of artifacts, return a ring instead.
                    return item != null ? item : random(Category.MODULE);
                default:
                    float[] probabilities = cat.probs;
                    if (cat == Category.UPGRADE && SpacebaseRun.limitedDrops.allGearUpgrade.count >= 2) {
                        probabilities = cat.probs.clone();
                        probabilities[probabilities.length - 1] = 0;
                    }
                    return ((Item) cat.classes[Random.chances(probabilities)].newInstance()).random();
            }

        } catch (Exception e) {

            PixelSpacebase.reportException(e);
            return null;

        }
    }

    public static Item random(Class<? extends Item> cl) {
        try {

            return cl.newInstance().random();

        } catch (Exception e) {

            PixelSpacebase.reportException(e);
            return null;

        }
    }

    public static Item survivorLoot() {
        int roll = Random.Int(3);
        if (roll == 0) {
            Item module = randomEquippableModule();
            if (module != null) return module;
            roll = Random.Int(2) + 1;
        }
        int tier = Random.IntRange(3, 5);
        if (roll == 1) return random(Category.ARMOR.classes[tier - 1].asSubclass(Armor.class));
        return random(wepTiers[tier - 1]);
    }

    public static Armor randomArmor() {
        return randomArmor(SpacebaseRun.depth / 5);
    }

    public static Armor randomArmor(int floorSet) {

        floorSet = (int) GameMath.gate(0, floorSet, floorSetTierProbs.length - 1);

        try {
            Armor a = (Armor) Category.ARMOR.classes[Random.chances(floorSetTierProbs[floorSet])].newInstance();
            a.random();
            return a;
        } catch (Exception e) {
            PixelSpacebase.reportException(e);
            return null;
        }
    }

    public static final Category[] wepTiers = new Category[]{
            Category.WEP_T1,
            Category.WEP_T2,
            Category.WEP_T3,
            Category.WEP_T4,
            Category.WEP_T5
    };

    public static Weapon randomWeapon() {
        return randomWeapon(SpacebaseRun.depth / 5);
    }

    public static Weapon randomWeapon(int floorSet) {

        floorSet = (int) GameMath.gate(0, floorSet, floorSetTierProbs.length - 1);

        try {
            Category c = wepTiers[Random.chances(floorSetTierProbs[floorSet])];
            Weapon w = (Weapon) c.classes[Random.chances(c.probs)].newInstance();
            w.random();
            return w;
        } catch (Exception e) {
            PixelSpacebase.reportException(e);
            return null;
        }
    }

    //enforces uniqueness of artifacts throughout a run.
    public static EquippableModule randomEquippableModule() {

        try {
            Category cat = Category.EQUIPPABLE_MODULE;
            int i = Random.chances(cat.probs);

            //if no artifacts are left, return null
            if (i == -1) {
                return null;
            }

            EquippableModule artifact = (EquippableModule) cat.classes[i].newInstance();

            //remove the chance of spawning this artifact.
            cat.probs[i] = 0;
            spawnedArtifacts.add(cat.classes[i].getSimpleName());

            artifact.random();

            return artifact;

        } catch (Exception e) {
            PixelSpacebase.reportException(e);
            return null;
        }
    }

    static boolean hasGeneratedEquippableModule(Item item) {
        return spawnedArtifacts.contains(item.getClass().getSimpleName());
    }

    public static boolean removeEquippableModule(EquippableModule artifact) {
        if (spawnedArtifacts.contains(artifact.getClass().getSimpleName()))
            return false;

        Category cat = Category.EQUIPPABLE_MODULE;
        for (int i = 0; i < cat.classes.length; i++)
            if (cat.classes[i].equals(artifact.getClass())) {
                if (cat.probs[i] == 1) {
                    cat.probs[i] = 0;
                    spawnedArtifacts.add(artifact.getClass().getSimpleName());
                    return true;
                } else
                    return false;
            }

        return false;
    }

    //resets artifact probabilities for new runs
    public static void initArtifacts() {
        Category.EQUIPPABLE_MODULE.probs = INITIAL_ARTIFACT_PROBS.clone();

        //checks for hologram quest completion, adds the holopad accordingly.
        if (Hologram.Quest.completed()) Category.EQUIPPABLE_MODULE.probs[10] = 1;

        spawnedArtifacts = new ArrayList<>();
    }

    private static ArrayList<String> spawnedArtifacts = new ArrayList<>();

    private static final String ARTIFACTS = "artifacts";

    //used to store information on which artifacts have been spawned.
    public static void storeInBundle(Bundle bundle) {
        bundle.put(ARTIFACTS, spawnedArtifacts.toArray(new String[spawnedArtifacts.size()]));
    }

    public static void restoreFromBundle(Bundle bundle) {
        initArtifacts();

        if (bundle.contains(ARTIFACTS)) {
            Collections.addAll(spawnedArtifacts, bundle.getStringArray(ARTIFACTS));
            Category cat = Category.EQUIPPABLE_MODULE;

            for (String artifact : spawnedArtifacts)
                for (int i = 0; i < cat.classes.length; i++)
                    if (cat.classes[i].getSimpleName().equals(artifact))
                        cat.probs[i] = 0;
        }
    }
}
