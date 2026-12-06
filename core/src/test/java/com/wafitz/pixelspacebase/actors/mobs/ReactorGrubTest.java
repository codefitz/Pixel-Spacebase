package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.levels.Terrain;
import com.watabou.utils.PathFinder;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ReactorGrubTest {

    @Test
    public void choosesNearestReachableVentAndWaitsWhenAllAreBlocked() {
        PathFinder.setMapSize(7, 7);
        int[] map = new int[49];
        boolean[] walkable = new boolean[map.length];
        for (int cell : new int[]{16, 23, 24, 25, 26}) walkable[cell] = true;
        for (int vent : new int[]{15, 16, 26}) map[vent] = Terrain.INACTIVE_VENT;

        assertEquals(16, ReactorGrub.nearestVent(23, map, walkable));
        walkable[16] = false;
        assertEquals(26, ReactorGrub.nearestVent(23, map, walkable));
        walkable[25] = false;
        assertEquals(-1, ReactorGrub.nearestVent(23, map, walkable));
    }
}
