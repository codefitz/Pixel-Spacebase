package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;

import org.junit.Test;

import java.io.DataInputStream;
import java.io.FileInputStream;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class TechToolkitTest {

    @Test
    public void toolkitMessagesResolveWithoutBrewTerminology() {
        String[] keys = {
                "name", "ac_make", "prompt", "desc",
                "desc_malfunctioning", "desc_equipped", "desc_empty",
                "desc_perfect", "desc_best", "desc_unknown",
                "added", "duplicate", "need_identified",
                "useless", "perfect", "best", "worse",
                "wrong_order", "right_order", "both_orders"
        };
        for (String key : keys) {
            String value = Messages.get(TechToolkit.class, key);
            assertNotEquals("Missing message for key: " + key, "!!!NO TEXT FOUND!!!", value);
            assertFalse("Unexpected brew wording in key " + key + ": " + value,
                    value.toLowerCase(Locale.US).contains("brew"));
        }
    }

    @Test
    public void mixDescriptionAndItemDescriptionUseSynthesisWording() {
        TechToolkit toolkit = new TechToolkit();
        assertEquals("1 reacted well, but in the wrong order", toolkit.mixDesc(1, 0));
        assertEquals("2 reacted perfectly", toolkit.mixDesc(0, 2));
        assertEquals("1 reacted well, but in the wrong order and 1 reacted perfectly",
                toolkit.mixDesc(1, 1));

        String desc = toolkit.desc();
        assertFalse(desc.toLowerCase(Locale.US).contains("brew"));
        assertTrue(desc.contains("catalyst mixture"));
        assertTrue(desc.contains("synthesize"));
    }

    @Test
    public void iconSlotPreservesAtlasDimensionsAndRgbaFormat() throws Exception {
        assertEquals(245, ItemSpriteSheet.TECH_TOOLKIT);
        try (DataInputStream png = new DataInputStream(new FileInputStream("src/main/assets/items.png"))) {
            assertEquals(0x89504E470D0A1A0AL, png.readLong());
            assertEquals(13, png.readInt());
            assertEquals(0x49484452, png.readInt());
            assertEquals(1024, png.readInt());
            assertEquals(2048, png.readInt());
            assertEquals(8, png.readUnsignedByte());
            assertEquals(6, png.readUnsignedByte());
        }
    }
}
