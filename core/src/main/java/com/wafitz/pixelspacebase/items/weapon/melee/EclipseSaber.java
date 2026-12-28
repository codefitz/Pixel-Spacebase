package com.wafitz.pixelspacebase.items.weapon.melee;

import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;

/** Reforged light and dark blades, retaining the dark blade's surprise strikes. */
public class EclipseSaber extends DarkSaber {
    {
        tier = 5;
        image = ItemSpriteSheet.BRIGHT_SABER;
    }

    @Override public int max(int level) {
        return 30 + level * 7;
    }

    @Override public ItemSprite.Glowing glowing() {
        ItemSprite.Glowing enhancementGlow = super.glowing();
        return enhancementGlow != null ? enhancementGlow : new ItemSprite.Glowing(0x9966FF);
    }
}
