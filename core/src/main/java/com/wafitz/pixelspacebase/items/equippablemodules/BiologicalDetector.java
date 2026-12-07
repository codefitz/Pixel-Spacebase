package com.wafitz.pixelspacebase.items.equippablemodules;

import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.items.EquipableItem;
import com.wafitz.pixelspacebase.items.armor.Armor;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.utils.GLog;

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

    @Override
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        Armor armor = hero.belongings.armor;
        if (armor != null && armor.hasHunterTracking() && isEquipped(hero) && !malfunctioning) {
            GLog.w(Messages.get(this, "suit_worn"));
            return false;
        }
        return super.doUnequip(hero, collect, single);
    }

    public static boolean isInstalled(Hero hero) {
        return equippedAndWorking(hero.belongings.misc1) || equippedAndWorking(hero.belongings.misc2);
    }

    private static boolean equippedAndWorking(EquipableItem item) {
        return item instanceof BiologicalDetector && !item.malfunctioning;
    }
}
