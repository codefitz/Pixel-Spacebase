package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.sprites.ConfusedShapeshifterSprite;

public class RedShapeshifter extends ConfusedShapeshifter {
    {
        spriteClass = RedSprite.class;
        properties.add(Property.MINIBOSS);
    }

    @Override
    public void adjustStats(int level) {
        super.adjustStats(level);
        HT += 8;
        HP = HT;
    }

    public static class RedSprite extends ConfusedShapeshifterSprite {
        public RedSprite() {
            resetColor();
        }

        @Override
        public void resetColor() {
            super.resetColor();
            gm = bm = 0.22f;
            ra = 0.25f;
        }
    }
}
