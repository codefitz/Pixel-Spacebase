package com.wafitz.pixelspacebase.ui;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.messages.Messages;

public class AsteroidTile extends CustomTileVisual {
    public AsteroidTile() {
        tx = Assets.ALIEN_COLONY_TILES;
    }

    public AsteroidTile(int cell, int width, boolean mineral) {
        this();
        pos(cell % width, cell / width);
        ofsY = mineral ? 1 : 0;
    }

    @Override
    public CustomTileVisual create() {
        name = Messages.get(this, "name");
        return super.create();
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc");
    }
}
