package com.watabou.noosa;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TextureFilmTest {
    @Test
    public void everyArmourRowFitsOneFullAnimation() {
        // Standard and rescue sheets have padding. Mirrored weapon sheets have none.
        for (int height : new int[]{128, 105}) {
            float step = 15f / height;
            for (int tier = 0; tier < 7; tier++) {
                float span = ((tier + 1) * step - tier * step) * height;
                assertEquals("height " + height + ", tier " + tier, 1, TextureFilm.frameCount(span, 15));
            }
        }
        assertEquals(21, TextureFilm.frameCount(256, 12));
        assertEquals(21, TextureFilm.frameCount(336, 16));
    }
}
