package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;

public class AlienRoboticsTechnician extends AlienResident {
    private static final int PRICE = 100;

    @Override public boolean interact() {
        Hero hero = SpacebaseRun.hero;
        sprite.turnTo(pos, hero.pos);
        if (hero.heroClass != HeroClass.DM3000) {
            GameScene.show(new WndMessage(Messages.get(this, "organic")));
        } else if (hero.HP >= hero.HT) {
            GameScene.show(new WndMessage(Messages.get(this, "healthy")));
        } else {
            GameScene.show(new WndOptions(name, Messages.get(this, "offer", PRICE, SpacebaseRun.parts),
                    Messages.get(this, "repair"), Messages.get(AlienTrader.class, "leave")) {
                @Override protected void onSelect(int index) {
                    if (index == 0) repair(hero);
                }
            });
        }
        return false;
    }

    private void repair(Hero hero) {
        if (hero.HP >= hero.HT) return;
        if (SpacebaseRun.parts < PRICE) {
            GameScene.show(new WndMessage(Messages.get(AlienTrader.class, "no_parts")));
            return;
        }

        hero.HP = hero.HT;
        SpacebaseRun.parts -= PRICE;
        hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
        hero.spendAndNext(1f);
    }
}
