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

import com.watabou.utils.Bundle;

public class Statistics {

    public static int partsCollected;
    public static int deepestFloor;
    public static int firstHunterSuitDeck;
    public static boolean biologicalDetectorFound;
    public static int enemiesSlain;
    public static int foodEaten;
    public static int plasmidsMade;
    public static int waterThings;
    public static int nightHunt;
    public static int clonesSpent;

    public static float duration;

    public static boolean qualifiedForNoKilling = false;
    static boolean completedWithNoKilling = false;

    public static boolean amuletObtained = false;
    public static int rescueCradleDepths = 0;
    public static int yRescueDepartures = 0;
    public static int sealedRoomFalls = 0;
    public static boolean yVisitedMaze;
    public static boolean compactorVisited;
    public static boolean breachShortcutMelted;
    private static int yZaps;

    public static boolean yGone() {
        return yZaps >= 5;
    }

    public static void recordYZap() {
        yZaps++;
    }

    public static void reset() {

        partsCollected = 0;
        deepestFloor = 0;
        firstHunterSuitDeck = 0;
        biologicalDetectorFound = false;
        enemiesSlain = 0;
        foodEaten = 0;
        plasmidsMade = 0;
        waterThings = 0;
        nightHunt = 0;
        clonesSpent = 0;

        duration = 0;

        qualifiedForNoKilling = false;

        amuletObtained = false;
        rescueCradleDepths = 0;
        yRescueDepartures = 0;
        sealedRoomFalls = 0;
        yVisitedMaze = false;
        yZaps = 0;
        compactorVisited = false;
        breachShortcutMelted = false;

    }

    private static final String PARTS = "score";
    private static final String DEEPEST = "maxDepth";
    private static final String SLAIN = "enemiesSlain";
    private static final String FOOD = "foodEaten";
    private static final String CRAFTING = "plasmidsMade";
    private static final String WATERTHINGS = "priranhas";
    private static final String NIGHT = "nightHunt";
    private static final String CLONES = "clonesSpent";
    private static final String DURATION = "duration";
    private static final String ESCAPE_POD_OVERRIDE = "amuletObtained";
    private static final String RESCUE_CRADLES = "rescueCradleDepths";
    static final String SEALED_ROOM_FALLS = "sealedRoomFalls";

    public static void storeInBundle(Bundle bundle) {
        bundle.put(PARTS, partsCollected);
        bundle.put(DEEPEST, deepestFloor);
        bundle.put("firstHunterSuitDeck", firstHunterSuitDeck);
        bundle.put("biologicalDetectorFound", biologicalDetectorFound);
        bundle.put(SLAIN, enemiesSlain);
        bundle.put(FOOD, foodEaten);
        bundle.put(CRAFTING, plasmidsMade);
        bundle.put(WATERTHINGS, waterThings);
        bundle.put(NIGHT, nightHunt);
        bundle.put(CLONES, clonesSpent);
        bundle.put(DURATION, duration);
        bundle.put(ESCAPE_POD_OVERRIDE, amuletObtained);
        bundle.put(RESCUE_CRADLES, rescueCradleDepths);
        bundle.put("yRescueDepartures", yRescueDepartures);
        bundle.put(SEALED_ROOM_FALLS, sealedRoomFalls);
        bundle.put("yVisitedMaze", yVisitedMaze);
        bundle.put("yZaps", yZaps);
        bundle.put("compactorVisited", compactorVisited);
        bundle.put("breachShortcutMelted", breachShortcutMelted);
    }

    public static void restoreFromBundle(Bundle bundle) {
        partsCollected = bundle.getInt(PARTS);
        deepestFloor = bundle.getInt(DEEPEST);
        firstHunterSuitDeck = bundle.getInt("firstHunterSuitDeck");
        biologicalDetectorFound = bundle.getBoolean("biologicalDetectorFound");
        enemiesSlain = bundle.getInt(SLAIN);
        foodEaten = bundle.getInt(FOOD);
        plasmidsMade = bundle.getInt(CRAFTING);
        waterThings = bundle.getInt(WATERTHINGS);
        nightHunt = bundle.getInt(NIGHT);
        clonesSpent = bundle.getInt(CLONES);
        duration = bundle.getFloat(DURATION);
        amuletObtained = bundle.getBoolean(ESCAPE_POD_OVERRIDE);
        rescueCradleDepths = bundle.getInt(RESCUE_CRADLES);
        yRescueDepartures = Math.max(0, bundle.getInt("yRescueDepartures"));
        sealedRoomFalls = Math.max(0, bundle.getInt(SEALED_ROOM_FALLS));
        yVisitedMaze = bundle.getBoolean("yVisitedMaze") || bundle.getBoolean("yPunishedZap");
        yZaps = bundle.getInt("yZaps");
        if (bundle.getBoolean("yPunishedZap")) yZaps = Math.max(1, yZaps);
        compactorVisited = bundle.getBoolean("compactorVisited");
        breachShortcutMelted = bundle.getBoolean("breachShortcutMelted");
    }

}
