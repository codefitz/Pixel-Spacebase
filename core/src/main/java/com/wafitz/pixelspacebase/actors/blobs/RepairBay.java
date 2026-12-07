package com.wafitz.pixelspacebase.actors.blobs;

import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.effects.BlobEmitter;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;

public class RepairBay extends HealingTank {

    public static void place(Level level, int cell) {
        level.map[cell] = Terrain.REPAIR_BAY;
        RepairBay bay = new RepairBay();
        bay.device(level, cell, 1);
        level.blobs.put(RepairBay.class, bay);
    }

    static boolean needsRepair(Hero hero) {
        HoverPod pod = HoverPod.equipped(hero);
        return (hero.heroClass == HeroClass.DM3000 && hero.HP < hero.HT)
                || (pod != null && pod.integrity() > 0 && pod.integrity() < pod.maxIntegrity());
    }

    static int repair(Hero hero) {
        int repaired = 0;
        if (hero.heroClass == HeroClass.DM3000 && hero.HP < hero.HT) {
            hero.HP++;
            repaired++;
        }
        HoverPod pod = HoverPod.equipped(hero);
        if (pod != null) repaired += pod.repair(1);
        return repaired;
    }

    @Override
    public void use(BlobEmitter emitter) {
        this.emitter = emitter;
        emitter.start(Speck.factory(Speck.STEAM), 0.5f, 0);
    }

    @Override
    public String tileDesc() {
        return null;
    }
}
