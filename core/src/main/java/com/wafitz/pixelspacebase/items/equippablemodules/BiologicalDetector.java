package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.EquipableItem;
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
        Hero hero = SpacebaseRun.hero;
        return hero != null && SpacebaseRun.level != null && !SpacebaseRun.level.floorBreakerOn
                && (equippedAndWorking(hero.belongings.misc1) || equippedAndWorking(hero.belongings.misc2));
    }

    private static boolean equippedAndWorking(EquipableItem item) {
        return item instanceof BiologicalDetector && !item.malfunctioning;
    }
}
