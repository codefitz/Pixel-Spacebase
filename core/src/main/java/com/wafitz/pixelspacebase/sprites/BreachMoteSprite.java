package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.Assets;
import com.watabou.noosa.TextureFilm;

public class BreachMoteSprite extends MobSprite {

    public BreachMoteSprite() {
        texture(Assets.BREACH_MOTE);
        TextureFilm frames = new TextureFilm(texture, 10, 12);

        idle = new Animation(5, true);
        idle.frames(frames, 0, 1);
        run = idle.clone();
        attack = new Animation(8, false);
        attack.frames(frames, 0, 2);
        die = new Animation(10, false);
        die.frames(frames, 2, 3, 4);

        play(idle);
    }

    @Override
    public int blood() {
        return 0x9deaff;
    }
}
