package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.levels.painters.Workshop;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.windows.WndMessage;

import java.util.ArrayList;

public class QuantumChest extends Item {
    private static final String AC_INSTALL = "INSTALL";

    {
        image = ItemSpriteSheet.PORTABLE_QUANTUM_CHEST;
        unique = true;
        levelKnown = malfunctioningKnown = true;
        defaultAction = AC_INSTALL;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_INSTALL);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (!AC_INSTALL.equals(action) || !hero.belongings.backpack.contains(this)) return;

        if (Workshop.installStorage(SpacebaseRun.level, hero.pos)) {
            detachAll(hero.belongings.backpack);
            hero.spendAndNext(1f);
            GameScene.show(new WndMessage(Messages.get(this, "installed")));
        } else {
            GameScene.show(new WndMessage(Messages.get(this, "need_workshop")));
        }
    }
}
