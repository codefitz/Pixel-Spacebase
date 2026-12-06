package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.upgrades.RepairUpgrade;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.windows.WndContainer;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;

public class AlienMechanic extends AlienResident {
    private static final int PRICE = 125;

    @Override public boolean interact() {
        sprite.turnTo(pos, SpacebaseRun.hero.pos);
        if (SpacebaseRun.parts < PRICE) {
            GameScene.show(new WndMessage(Messages.get(this, "need_parts", PRICE)));
        } else {
            GameScene.selectItem(this::offerRepair, WndContainer.Mode.KNOWN_MALFUNCTION,
                    Messages.get(this, "prompt"));
        }
        return false;
    }

    private void offerRepair(Item item) {
        if (!RepairUpgrade.canFixKnownMalfunction(item)) return;
        GameScene.show(new WndOptions(name, Messages.get(this, "offer", item.name(), PRICE, SpacebaseRun.parts),
                Messages.get(this, "repair"), Messages.get(AlienTrader.class, "leave")) {
            @Override protected void onSelect(int index) {
                if (index == 0) repair(item);
            }
        });
    }

    private void repair(Item item) {
        if (SpacebaseRun.parts < PRICE) {
            GameScene.show(new WndMessage(Messages.get(AlienTrader.class, "no_parts")));
            return;
        }
        if (!RepairUpgrade.canFixKnownMalfunction(item) || !RepairUpgrade.fixMalfunction(item)) return;

        SpacebaseRun.parts -= PRICE;
        item.updateQuickslot();
        GameScene.show(new WndMessage(Messages.get(this, "repaired", item.name())));
        SpacebaseRun.hero.spendAndNext(1f);
    }
}
