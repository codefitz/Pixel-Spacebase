package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.sprites.CaptainBossSprite;
import com.watabou.noosa.audio.Sample;

public class CaptainBoss extends MaskedPrisoner {

    {
        spriteClass = CaptainBossSprite.class;
    }

    @Override
    protected void resolveFight(Object cause) {
        // Keep the boss rewards and XP without counting a kill or showing the slain banner.
        hostile = false;
        destroy();
        SpacebaseRun.level.rescueBossDefeated = true;
        Sample.INSTANCE.play(Assets.SND_BOSS);
        ((CaptainBossSprite) sprite).recover();
    }
}
