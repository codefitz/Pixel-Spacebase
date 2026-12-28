package com.wafitz.pixelspacebase.items.weapon.melee;

import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;

public class UltonCleaver extends MeleeWeapon {
    {
        tier = 6;
        image = ItemSpriteSheet.ULTON_CLEAVER;
        ACC = 1.15f;
    }

    @Override public int max(int level) {
        return 45 + 7 * level;
    }
}
