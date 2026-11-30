package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;

public class AlienDoctor extends AlienResident {
    private static final int PRICE = 100;

    @Override public boolean interact() {
        Hero hero = SpacebaseRun.hero;
        sprite.turnTo(pos, hero.pos);
        if (hero.heroClass == HeroClass.DM3000) {
            GameScene.show(new WndMessage(Messages.get(this, "robot")));
        } else if (hero.HP >= hero.HT) {
            GameScene.show(new WndMessage(Messages.get(this, "healthy")));
        } else {
            GameScene.show(new WndOptions(name, Messages.get(this, "offer", PRICE, SpacebaseRun.parts),
                    Messages.get(this, "heal"), Messages.get(AlienTrader.class, "leave")) {
                @Override protected void onSelect(int index) {
                    if (index == 0) treat(hero);
                }
            });
        }
        return false;
    }

    private void treat(Hero hero) {
        if (SpacebaseRun.parts < PRICE) {
            GameScene.show(new WndMessage(Messages.get(AlienTrader.class, "no_parts")));
            return;
        }
        if (hero.medicalHealing(hero.HT - hero.HP) == 0) return;
        SpacebaseRun.parts -= PRICE;
        hero.sprite.emitter().start(Speck.factory(Speck.HEALING), 0.4f, 4);
        hero.spendAndNext(1f);
    }
}
