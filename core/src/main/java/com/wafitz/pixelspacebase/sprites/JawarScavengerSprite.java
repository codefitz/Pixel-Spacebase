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
import com.watabou.noosa.TextureFilm;

public class JawarScavengerSprite extends MobSprite {

    public JawarScavengerSprite() {
        super();

        texture(Assets.JAWAR);
        TextureFilm film = new TextureFilm(texture, 12, 13);

        idle = new Animation(1, true);
        idle.frames(film, 13, 13, 13, 14, 13, 13, 13, 13, 14);

        run = new Animation(15, true);
        run.frames(film, 13, 13, 15, 16, 16, 17);

        die = new Animation(10, false);
        die.frames(film, 18, 19, 20, 21, 22);

        attack = new Animation(12, false);
        attack.frames(film, 23, 24, 25, 13);

        idle();
    }
}
