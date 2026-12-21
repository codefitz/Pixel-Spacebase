package com.wafitz.pixelspacebase.items.weapon.melee;

import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;

public class PhotonMaul extends MeleeWeapon {
    {
        tier = 6;
        image = ItemSpriteSheet.PHOTON_MAUL;
        ACC = 1.20f;
    }

    @Override public int STRReq(int level) {
        return super.STRReq(level) - 2;
    }
}
