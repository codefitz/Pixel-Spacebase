package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.mobs.FeralShapeshifter;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.RestoredShapeshifterSprite;
import com.wafitz.pixelspacebase.windows.WndQuest;

public class RestoredShapeshifter extends AlienResident {
    {
        spriteClass = RestoredShapeshifterSprite.class;
    }

    @Override
    public boolean interact() {
        sprite.turnTo(pos, SpacebaseRun.hero.pos);
        GameScene.show(new WndQuest(this, Messages.get(FeralShapeshifter.class, "defeated")));
        return false;
    }
}
