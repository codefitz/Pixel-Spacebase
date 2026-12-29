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
import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.plasmids.HealingPlasmid;
import com.wafitz.pixelspacebase.items.plasmids.SecurityPlasmid;
import com.wafitz.pixelspacebase.items.food.AlienPod;
import com.wafitz.pixelspacebase.items.modules.PowerModule;
import com.wafitz.pixelspacebase.items.blasters.MissileBlaster;
import com.wafitz.pixelspacebase.items.upgrades.MappingUpgrade;
import com.wafitz.pixelspacebase.items.upgrades.UpgradePatch;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.items.weapon.melee.Dagger;
import com.wafitz.pixelspacebase.items.weapon.melee.Knuckles;
import com.wafitz.pixelspacebase.items.weapon.missiles.Dart;
import com.wafitz.pixelspacebase.items.weapon.missiles.HunterDisc;
import com.wafitz.pixelspacebase.messages.Messages;
import com.watabou.utils.Bundle;

public enum HeroClass {

    COMMANDER("commander"),
    DM3000("dm3000"),
    SHAPESHIFTER("shapeshifter"),
    CAPTAIN("captain");

    private String title;

    HeroClass(String title) {
        this.title = title;
    }

    public void initHero(Hero hero) {

        hero.heroClass = this;

        switch (this) {
            case COMMANDER:
                initCommander(hero);
                break;

            case DM3000:
                initDM3000(hero);
                break;

            case SHAPESHIFTER:
                initShapeshifter(hero);
                break;

            case CAPTAIN:
                initCaptain(hero);
                break;
        }

        if (DeveloperTools.ENABLED) DeveloperTools.equip(hero);
        hero.updateAwareness();
    }

    public Badges.Badge masteryBadge() {
        switch (this) {
            case COMMANDER:
                return Badges.Badge.MASTERY_COMMANDER;
            case DM3000:
                return Badges.Badge.MASTERY_DM3000;
            case SHAPESHIFTER:
                return Badges.Badge.MASTERY_SHAPESHIFTER;
            case CAPTAIN:
                return Badges.Badge.MASTERY_CAPTAIN;
        }
        return null;
    }

    private static void equipDaggerAndDarts(Hero hero) {
        (hero.belongings.weapon = new Dagger()).identify();
        Dart darts = new Dart(8);
        darts.identify().collect();
        SpacebaseRun.quickslot.setSlot(0, darts);
    }

    private static void initCommander(Hero hero) {
        equipDaggerAndDarts(hero);
        new PowerModule().upgrade().identify().collect();
        new HealingPlasmid().setKnown();
    }

    private static void initDM3000(Hero hero) {
        DM3000Launcher launcher = new DM3000Launcher(new MissileBlaster());
        (hero.belongings.weapon = launcher).identify();
        launcher.activate(hero);
        SpacebaseRun.quickslot.setSlot(0, launcher);
        new Dagger().identify().collect();
        new UpgradePatch().setKnown();
    }

    private static void initShapeshifter(Hero hero) {
        equipDaggerAndDarts(hero);
        new AlienPod().identify().collect();
        new MappingUpgrade().setKnown();
    }

    private static void initCaptain(Hero hero) {

        (hero.belongings.weapon = new Knuckles()).identify();
        HunterDisc hunterDisc = new HunterDisc();
        hunterDisc.identify().collect();
        new HealingPlasmid().identify().collect();

        SpacebaseRun.quickslot.setSlot(0, hunterDisc);

        new SecurityPlasmid().setKnown();
    }

    public String title() {
        return Messages.get(HeroClass.class, title);
    }

    public String spritesheet() {

        switch (this) {
            case COMMANDER:
                return Assets.COMMANDER;
            case DM3000:
                return Assets.DM3000;
            case SHAPESHIFTER:
                return Assets.SHAPESHIFTER;
            case CAPTAIN:
                return Assets.CAPTAIN;
        }

        return null;
    }

    public String[] perks() {

        switch (this) {
            case COMMANDER:
                return new String[]{
                        Messages.get(HeroClass.class, "commander_perk1"),
                        Messages.get(HeroClass.class, "commander_perk2"),
                        Messages.get(HeroClass.class, "commander_perk3"),
                        Messages.get(HeroClass.class, "commander_perk4"),
                        Messages.get(HeroClass.class, "commander_perk5"),
                };
            case DM3000:
                return new String[]{
                        Messages.get(HeroClass.class, "dm3000_perk1"),
                        Messages.get(HeroClass.class, "dm3000_perk2"),
                        Messages.get(HeroClass.class, "dm3000_perk3"),
                        Messages.get(HeroClass.class, "dm3000_perk4"),
                        Messages.get(HeroClass.class, "dm3000_perk5"),
                };
            case SHAPESHIFTER:
                return new String[]{
                        Messages.get(HeroClass.class, "shapeshifter_perk1"),
                        Messages.get(HeroClass.class, "shapeshifter_perk2"),
                        Messages.get(HeroClass.class, "shapeshifter_perk3"),
                        Messages.get(HeroClass.class, "shapeshifter_perk4"),
                        Messages.get(HeroClass.class, "shapeshifter_perk5"),
                        Messages.get(HeroClass.class, "shapeshifter_perk6"),
                };
            case CAPTAIN:
                return new String[]{
                        Messages.get(HeroClass.class, "captain_perk1"),
                        Messages.get(HeroClass.class, "captain_perk2"),
                        Messages.get(HeroClass.class, "captain_perk3"),
                        Messages.get(HeroClass.class, "captain_perk4"),
                        Messages.get(HeroClass.class, "captain_perk5"),
                };
        }

        return null;
    }

    private static final String CLASS = "class";

    public void storeInBundle(Bundle bundle) {
        bundle.put(CLASS, toString());
    }

    public static HeroClass restoreInBundle(Bundle bundle) {
        String value = bundle.getString(CLASS);
        return value.length() > 0 ? valueOf(value) : SHAPESHIFTER;
    }
}
