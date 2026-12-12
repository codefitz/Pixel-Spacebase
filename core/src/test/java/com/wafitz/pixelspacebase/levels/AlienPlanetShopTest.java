package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.plasmids.Plasmid;
import com.wafitz.pixelspacebase.items.plasmids.TitanPlasmid;
import com.wafitz.pixelspacebase.items.weapon.melee.PhaseCutter;
import com.watabou.utils.SparseArray;
import com.watabou.utils.PathFinder;
import java.util.HashMap;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class AlienPlanetShopTest {
    @Test public void shopHasThreeFreePickupsAndOneBench() {
        AlienPlanetLevel colony = new AlienPlanetLevel();
        colony.map = new int[colony.length()];
        colony.build();
        Plasmid.initColors();
        HashMap<Integer, Heap> placed = new HashMap<>();
        colony.heaps = new SparseArray<Heap>() {
            @Override public void put(int key, Heap value) { placed.put(key, value); }
            @Override public Heap get(int key) { return placed.get(key); }
        };
        Level previous = SpacebaseRun.level;
        boolean[] visible = SpacebaseRun.visible;
        try {
            SpacebaseRun.level = null;
            SpacebaseRun.visible = new boolean[colony.length()];
            colony.createItems();
            assertEquals(4, placed.size());
            int row = 6 * colony.width();
            assertEquals(SpaceSuit.class, placed.get(row + 11).peek().getClass());
            assertEquals(TitanPlasmid.class, placed.get(row + 13).peek().getClass());
            assertEquals(PhaseCutter.class, placed.get(row + 15).peek().getClass());
            assertEquals(Heap.Type.MAKER_BENCH, placed.get(8 * colony.width() + 15).type);
        } finally {
            SpacebaseRun.level = previous;
            SpacebaseRun.visible = visible;
        }
    }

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
