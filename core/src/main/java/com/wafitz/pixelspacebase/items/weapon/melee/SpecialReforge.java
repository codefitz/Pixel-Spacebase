package com.wafitz.pixelspacebase.items.weapon.melee;

import com.wafitz.pixelspacebase.items.Item;

public enum SpecialReforge {
    ECLIPSE(BrightSaber.class, DarkSaber.class, "fuse_sabers"),
    CLEAVER(HoloAxe.class, UltonAxe.class, "forge_cleaver"),
    MAUL(HoloAxe.class, BrightHammer.class, "forge_maul");

    private final Class<? extends MeleeWeapon> a, b;
    public final String buttonKey;

    SpecialReforge(Class<? extends MeleeWeapon> a, Class<? extends MeleeWeapon> b, String buttonKey) {
        this.a = a;
        this.b = b;
        this.buttonKey = buttonKey;
    }

    public static SpecialReforge recipe(Item first, Item second) {
        if (first == null || second == null) return null;
        for (SpecialReforge r : values()) {
            if ((first.getClass() == r.a && second.getClass() == r.b)
                    || (first.getClass() == r.b && second.getClass() == r.a)) return r;
        }
        return null;
    }

    public MeleeWeapon forge(MeleeWeapon stronger) {
        MeleeWeapon result;
        switch (this) {
            case ECLIPSE: result = new EclipseSaber(); break;
            case CLEAVER: result = new UltonCleaver(); break;
            case MAUL: result = new PhotonMaul(); break;
            default: throw new AssertionError(this);
        }
        result.level(stronger.level() + 1);
        result.applyForgeStrength(stronger.STRReq());
        result.enhancement = stronger.enhancement;
        result.convert = stronger.convert;
        result.identify();
        return result;
    }
}
