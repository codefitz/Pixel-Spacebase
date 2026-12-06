package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.Assets;
import com.watabou.noosa.TextureFilm;

public class HullListenerSprite extends MobSprite {
    private final Animation strike;

    public HullListenerSprite() {
        texture(Assets.HULL_LISTENER);
        TextureFilm frames = new TextureFilm(texture, 16, 16);

        idle = new Animation(3, true);
        idle.frames(frames, 0, 1);
        run = new Animation(8, true);
        run.frames(frames, 0, 2, 1, 3);
        strike = new Animation(10, false);
        strike.frames(frames, 6, 1, 0);
        die = new Animation(8, false);
        die.frames(frames, 1, 4, 5);

        play(idle);
    }

    public void strike(int cell) {
        turnTo(ch.pos, cell);
        play(strike);
    }

    @Override
    public void onComplete(Animation animation) {
        if (animation == strike) idle();
        else super.onComplete(animation);
    }
}
