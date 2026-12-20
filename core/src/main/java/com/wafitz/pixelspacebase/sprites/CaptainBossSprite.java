package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.windows.WndTitledMessage;
import com.watabou.noosa.Image;

public class CaptainBossSprite extends MaskedPrisonerSprite {

    public CaptainBossSprite() {
        super(true);
    }

    public void recover() {
        visible = true;
        paused = false;
        play(die);
    }

    @Override
    public void onComplete(Animation anim) {
        if (anim == die) {
            // The suit's hand movement leads into the bareheaded Captain, then the usual fade.
            play(null);
            Image captain = HeroSprite.avatar(HeroClass.CAPTAIN, 0);
            GameScene.show(new WndTitledMessage(captain, Messages.titleCase(ch.name), Messages.get(ch, "recovered")) {
                @Override
                public void hide() {
                    // Step clear of the training manual dropped on the boss tile.
                    CaptainBossSprite.this.copy(captain);
                    place(ch.pos + 1);
                    super.hide();
                    CaptainBossSprite.super.onComplete(anim);
                }
            });
            return;
        }
        super.onComplete(anim);
    }
}
