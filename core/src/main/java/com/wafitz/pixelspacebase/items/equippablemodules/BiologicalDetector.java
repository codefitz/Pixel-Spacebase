package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;

public class BiologicalDetector extends HunterScanner {

    {
        image = ItemSpriteSheet.BIO_DETECTOR;
    }

    @Override
    public boolean collect(Container container) {
        if (!super.collect(container)) return false;
        Statistics.biologicalDetectorFound = true;
        return true;
    }


    public static boolean active() {
        return active(BiologicalDetector.class);
    }
}
