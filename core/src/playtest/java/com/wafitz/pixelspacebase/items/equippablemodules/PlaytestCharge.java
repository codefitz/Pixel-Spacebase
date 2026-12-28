package com.wafitz.pixelspacebase.items.equippablemodules;

public final class PlaytestCharge {
    public static void fill(EquippableModule module) {
        if (module.chargeCap > 0) module.charge = module.chargeCap;
    }
}
