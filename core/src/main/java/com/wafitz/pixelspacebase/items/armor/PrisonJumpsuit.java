package com.wafitz.pixelspacebase.items.armor;

import com.wafitz.pixelspacebase.sprites.ItemSprite;

public class PrisonJumpsuit extends Uniform {
    public static final int YELLOW = 0xffcb16;

    @Override public ItemSprite.Glowing glowing() {
        return new ItemSprite.Glowing(YELLOW, 0f);
    }
}
