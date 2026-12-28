package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.Assets;
import com.watabou.noosa.TextureFilm;

public class CellTerminalSprite extends MobSprite {
    public CellTerminalSprite() {
        texture(Assets.CELL_TERMINAL);
        TextureFilm frames = new TextureFilm(texture, 16, 16);
        idle = new Animation(1, true);
        idle.frames(frames, 0);
        run = idle.clone();
        attack = idle.clone();
        die = idle.clone();
        play(idle);
    }

    // Wall-mounted screens always face into the cell.
    @Override public void turnTo(int from, int to) { }
}
