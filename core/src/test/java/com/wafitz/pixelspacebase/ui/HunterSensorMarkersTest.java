package com.wafitz.pixelspacebase.ui;

import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.QuantumChest;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.items.equippablemodules.TimeFolder;
import com.wafitz.pixelspacebase.items.keys.GoldenKey;
import com.wafitz.pixelspacebase.items.quest.DroneParts;
import com.wafitz.pixelspacebase.items.weapon.melee.Spanner;
import com.wafitz.pixelspacebase.levels.Terrain;
import org.junit.Test;

import static com.wafitz.pixelspacebase.ui.HunterSensorMarkers.itemSignal;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class HunterSensorMarkersTest {

    @Test
    public void outlineShowsOnlyWallsAndDoorsWithoutTheirDetails() {
        for (int wall : new int[]{Terrain.WALL, Terrain.WALL_DECO}) {
            assertEquals(1, HunterSensorMarkers.outlineTile(wall));
        }
        for (int door : new int[]{Terrain.DOOR, Terrain.OPEN_DOOR, Terrain.LOCKED_DOOR, Terrain.SECRET_DOOR}) {
            assertEquals(2, HunterSensorMarkers.outlineTile(door));
        }
        for (int other : new int[]{Terrain.EMPTY, Terrain.EXIT, Terrain.WELL, Terrain.BREAKER, Terrain.HIDDEN_VENT}) {
            assertEquals(0, HunterSensorMarkers.outlineTile(other));
        }
    }

    @Test
    public void scannerTexturesAreOpaqueWithBlueItemsAndRedTraps() {
        assertEquals(255, HunterSensorMarkers.ITEM_SIGNAL >>> 24);
        assertEquals(255, HunterSensorMarkers.TRAP_SIGNAL >>> 24);
        int itemRed = (HunterSensorMarkers.ITEM_SIGNAL >>> 16) & 255;
        int itemGreen = (HunterSensorMarkers.ITEM_SIGNAL >>> 8) & 255;
        int itemBlue = HunterSensorMarkers.ITEM_SIGNAL & 255;
        assertTrue(itemBlue > itemRed && itemBlue > itemGreen);
        int trapRed = (HunterSensorMarkers.TRAP_SIGNAL >>> 16) & 255;
        int trapBlue = HunterSensorMarkers.TRAP_SIGNAL & 255;
        assertTrue(trapRed > trapBlue);
    }

    @Test
    public void deepScanPrioritizesTheWholePileWithoutIdentifyingGear() {
        Heap heap = new Heap();
        heap.items.add(new Parts(5));
        assertEquals(0, itemSignal(heap, true, false));
        assertEquals(HunterSensorMarkers.ITEM_SIGNAL, itemSignal(heap, false, false));
        Spanner weapon = new Spanner();
        weapon.level(1);
        heap.items.add(weapon);
        assertEquals(HunterSensorMarkers.UPGRADE_SIGNAL, itemSignal(heap, false, false));
        heap.items.addFirst(new TimeFolder());
        assertEquals(HunterSensorMarkers.RARE_SIGNAL, itemSignal(heap, false, false));
        heap.items.add(new GoldenKey());
        assertEquals(HunterSensorMarkers.QUEST_SIGNAL, itemSignal(heap, false, false));
        weapon.malfunctioning = true;
        assertEquals(HunterSensorMarkers.MALFUNCTION_SIGNAL, itemSignal(heap, false, false));
        assertFalse(weapon.malfunctioningKnown);
        assertFalse(weapon.levelKnown);
        assertFalse(heap.seen);
    }

    @Test
    public void deepScanReadsContainersAndIgnoresWorkshopStock() {
        Heap heap = new Heap();
        heap.type = Heap.Type.CHEST;
        assertEquals(0, itemSignal(heap, false, true));
        SpaceSuit suit = new SpaceSuit();
        suit.level(2);
        heap.items.add(suit);
        for (Heap.Type type : new Heap.Type[]{Heap.Type.CHEST, Heap.Type.LOCKED_CHEST,
                Heap.Type.JAMMED_CHEST, Heap.Type.CRYSTAL_CHEST, Heap.Type.EMPTY_SPACESUIT, Heap.Type.REMAINS}) {
            heap.type = type;
            assertEquals(HunterSensorMarkers.UPGRADE_SIGNAL, itemSignal(heap, false, true));
        }
        heap.items.add(new DroneParts());
        assertEquals(HunterSensorMarkers.QUEST_SIGNAL, itemSignal(heap, false, false));
        heap.type = Heap.Type.WORKSHOP_STORAGE;
        assertEquals(0, itemSignal(heap, false, true));
        heap.type = Heap.Type.TO_MAKE;
        assertEquals(0, itemSignal(heap, false, true));
    }

    @Test
    public void onlyPairedScannersExposeDisguisedChestsEvenAtCloseRange() {
        Heap heap = new Heap();
        heap.type = Heap.Type.CHEST;
        heap.items.add(new QuantumChest());
        int chestImage = heap.image();
        assertEquals(HunterSensorMarkers.RARE_SIGNAL, itemSignal(heap, false, true));
        heap.type = Heap.Type.CONFUSEDSHAPESHIFTER;
        assertEquals(HunterSensorMarkers.RARE_SIGNAL, itemSignal(heap, false, false));
        assertEquals(0, itemSignal(heap, true, false));
        assertEquals(HunterSensorMarkers.BIO_SIGNAL, itemSignal(heap, false, true));
        assertEquals(HunterSensorMarkers.BIO_SIGNAL, itemSignal(heap, true, true));
        assertEquals(chestImage, heap.image());
    }
}
