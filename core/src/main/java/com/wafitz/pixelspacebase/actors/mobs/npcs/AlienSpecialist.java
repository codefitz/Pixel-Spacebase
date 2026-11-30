package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.windows.WndContainer;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;

public class AlienSpecialist extends AlienResident {
    private static final int PRICE = 75;

    @Override public boolean interact() {
        sprite.turnTo(pos, SpacebaseRun.hero.pos);
        if (SpacebaseRun.parts < PRICE) {
            GameScene.show(new WndMessage(Messages.get(this, "need_parts", PRICE)));
        } else {
            GameScene.selectItem(this::offerIdentification, WndContainer.Mode.UNIDENTIFED,
                    Messages.get(this, "prompt"));
        }
        return false;
    }

    private void offerIdentification(Item item) {
        if (item == null || item.isIdentified()) return;
        GameScene.show(new WndOptions(name, Messages.get(this, "offer", item.name(), PRICE, SpacebaseRun.parts),
                Messages.get(this, "identify"), Messages.get(AlienTrader.class, "leave")) {
            @Override protected void onSelect(int index) {
                if (index == 0) identify(item);
            }
        });
    }

    private void identify(Item item) {
        if (item.isIdentified()) return;
        if (SpacebaseRun.parts < PRICE) {
            GameScene.show(new WndMessage(Messages.get(AlienTrader.class, "no_parts")));
            return;
        }
        item.identify();
        SpacebaseRun.parts -= PRICE;
        item.updateQuickslot();
        GameScene.show(new WndMessage(Messages.get(this, "identified", item.toString())));
        SpacebaseRun.hero.spendAndNext(1f);
    }
}
