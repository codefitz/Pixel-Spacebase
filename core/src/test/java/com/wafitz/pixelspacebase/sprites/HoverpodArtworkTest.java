package com.wafitz.pixelspacebase.sprites;

import java.io.DataInputStream;
import java.io.FileInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class HoverpodArtworkTest {
    @Test
    public void newArtworkKeepsTheExistingInventorySlotAndNativeAnimationGrid() throws Exception {
        assertEquals(163, ItemSpriteSheet.HOVERPOD);
        check("../art/archive/v1.0.8-unused-assets/sprites/hoverpod.png", 64, 64);
        check("../art/archive/v1.0.8-unused-assets/sprites/hoverpod_animations.png", 21 * 80, 80);
        for (String hero : new String[]{"captain", "commander", "shapeshifter", "dm3000"}) {
            check("src/main/assets/hoverpod_" + hero + ".png", 21 * 80, 80);
        }
    }

    private void check(String file, int width, int height) throws Exception {
        try (DataInputStream png = new DataInputStream(new FileInputStream(file))) {
            assertEquals(0x89504E470D0A1A0AL, png.readLong());
            assertEquals(13, png.readInt());
            assertEquals(0x49484452, png.readInt());
            assertEquals(width, png.readInt());
            assertEquals(height, png.readInt());
            assertEquals(8, png.readUnsignedByte());
            assertEquals(6, png.readUnsignedByte());
        }
    }
}
