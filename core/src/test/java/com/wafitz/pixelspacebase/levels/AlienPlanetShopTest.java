package com.wafitz.pixelspacebase.levels;

import com.watabou.utils.PathFinder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class AlienPlanetShopTest {
    @Test public void landingRouteReachesTheShopAndY() {
        AlienPlanetLevel colony = new AlienPlanetLevel();
        colony.setupSize();
        colony.map = new int[colony.length()];
        colony.build();

        int width = colony.width();
        int doorway = 13 + 10 * width;
        assertEquals(Terrain.WALL, colony.map[doorway - 1]);
        assertEquals(Terrain.EMPTY_DECO, colony.map[doorway]);
        assertEquals(Terrain.WALL, colony.map[doorway + 1]);

        boolean[] walkable = new boolean[colony.length()];
        for (int cell = 0; cell < walkable.length; cell++) {
            walkable[cell] = (Terrain.flags[colony.map[cell]] & Terrain.PASSABLE) != 0;
        }
        PathFinder.setMapSize(width, colony.height());
        assertNotNull(PathFinder.find(colony.entrance, 13 + 9 * width, walkable));
        assertNotNull(PathFinder.find(colony.entrance, colony.rescueCell(), walkable));
    }
}
