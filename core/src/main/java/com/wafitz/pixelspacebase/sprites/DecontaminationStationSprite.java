package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.Assets;
import com.watabou.noosa.TextureFilm;

public class DecontaminationStationSprite extends MobSprite {
    public DecontaminationStationSprite() {
        texture(Assets.DECONTAMINATION_STATION);
        TextureFilm frames = new TextureFilm(texture, 16, 16);
        idle = new Animation(1, true);
        idle.frames(frames, 0);
        run = idle.clone();
        attack = idle.clone();
        die = idle.clone();
        play(idle);
    }
}
