package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.QuantumChest;
import com.wafitz.pixelspacebase.items.Torch;
import org.junit.Test;

import static org.junit.Assert.*;

public class RedShapeshifterTest {
    @Test
    public void disguisedGuardianKeepsThePortableChestAfterTheHeapIsRemoved() {
        Heap heap = new Heap();
        heap.type = Heap.Type.CONFUSEDSHAPESHIFTER;
        heap.drop(new Torch());
        int disguise = heap.image();
        ConfusedShapeshifter ordinary = ConfusedShapeshifter.fromChest(heap.items, 2);
        assertEquals(ConfusedShapeshifter.class, ordinary.getClass());

        QuantumChest chest = new QuantumChest();
        heap.drop(chest);
        assertEquals(disguise, heap.image());
        ConfusedShapeshifter guardian = ConfusedShapeshifter.fromChest(heap.items, 2);
        heap.items.clear();
        assertTrue(guardian instanceof RedShapeshifter);
        assertTrue(guardian.properties().contains(Char.Property.MINIBOSS));
        assertTrue(guardian.HT > ordinary.HT);
        assertTrue(guardian.items.contains(chest));
    }
}
