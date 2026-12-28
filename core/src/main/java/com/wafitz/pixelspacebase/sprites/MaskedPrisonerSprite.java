/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015  Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2016 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

public class MaskedPrisonerSprite extends MobSprite {

    private final Animation cast;
    private final int projectile;

    public MaskedPrisonerSprite() {
        this(false);
    }

    protected MaskedPrisonerSprite(boolean captain) {
        projectile = captain ? ItemSpriteSheet.HUNTERDISC : ItemSpriteSheet.SHURIKEN;
        texture(captain ? Assets.CLASS_ARMOR_CAPTAIN : Assets.MASKED_PRISONER);
        TextureFilm frames = new TextureFilm(texture, captain ? ClassArmorArtwork.FRAME_SIZE : 14, 16);

        idle = new Animation(2, true);
        idle.frames(frames, 0, 0, 0, 1);
        run = new Animation(15, false);
        attack = new Animation(15, false);
        die = new Animation(8, false);
        if (captain) {
            run.frames(frames, 2, 3, 4, 5, 6, 7, 0);
            attack.frames(frames, 13, 14, 15, 0);
            die.frames(frames, 0, 16, 17, 17, 16);
        } else {
            run.frames(frames, 2, 3, 4, 5, 0);
            attack.frames(frames, 6, 7, 7, 0);
            die.frames(frames, 8, 9, 10, 10, 10, 10, 10, 10);
        }
        cast = attack.clone();
        play(run.clone());
    }

    @Override
    public void move(int from, int to) {

        place(to);

        play(run);
        turnTo(from, to);

        isMoving = true;

        if (Level.water[to]) {
            GameScene.ripple(to);
        }

    }

    @Override
    public void attack(int cell) {
        if (!SpacebaseRun.level.adjacent(cell, ch.pos)) {

            final Char enemy = Actor.findChar(cell);

            ((MissileSprite) parent.recycle(MissileSprite.class)).
                    reset(ch.pos, cell, projectile, null, new Callback() {
                        @Override
                        public void call() {
                            ch.next();
                            if (enemy != null) ch.attack(enemy);
                        }
                    });

            play(cast);
            turnTo(ch.pos, cell);

        } else {

            super.attack(cell);

        }
    }

    @Override
    public void onComplete(Animation anim) {
        if (anim == run) {
            synchronized (this) {
                isMoving = false;
                idle();

                notifyAll();
            }
        } else {
            super.onComplete(anim);
        }
    }
}
