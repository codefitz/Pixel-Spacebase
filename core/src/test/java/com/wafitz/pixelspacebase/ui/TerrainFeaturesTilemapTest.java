package com.wafitz.pixelspacebase.ui;

import com.wafitz.pixelspacebase.levels.Terrain;
import org.junit.Test;

import static org.junit.Assert.*;

public class TerrainFeaturesTilemapTest {
    @Test
    public void cracksHintAtHiddenVentsAndClearAfterDiscovery() {
        assertTrue(TerrainFeaturesTilemap.hasFloorCrack(Terrain.HIDDEN_VENT, .95f));
        assertTrue(TerrainFeaturesTilemap.hasFloorCrack(Terrain.EMPTY, .01f));
        assertFalse(TerrainFeaturesTilemap.hasFloorCrack(Terrain.EMPTY, .5f));
        assertFalse(TerrainFeaturesTilemap.hasFloorCrack(Terrain.VENT, .01f));
        assertFalse(TerrainFeaturesTilemap.hasFloorCrack(Terrain.INACTIVE_VENT, .01f));
    }
}
