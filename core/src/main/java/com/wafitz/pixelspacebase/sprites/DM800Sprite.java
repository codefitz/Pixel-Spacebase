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
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.mobs.DM800;
import com.wafitz.pixelspacebase.effects.Beam;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.effects.particles.SparkParticle;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class DM800Sprite extends MobSprite {

    private int zapPos;
    private boolean heavyZap;

    private Animation charging;
    private Emitter chargeParticles;

    public DM800Sprite() {
        super();

        texture(Assets.DM800);

        TextureFilm frames = new TextureFilm(texture, 20, 22);

        idle = new Animation(4, true);
        idle.frames(frames, 0, 0, 0, 0, 1);

        run = new Animation(10, true);
        run.frames(frames, 0, 2, 0, 3);

        attack = new Animation(12, false);
        attack.frames(frames, 4, 5, 5);

        charging = new Animation(6, true);
        charging.frames(frames, 6, 6);

        chargeParticles = centerEmitter();
        chargeParticles.autoKill = false;
        chargeParticles.pour(LaserChargeParticle.ATTRACTING, 0.05f);
        chargeParticles.on = false;

        zap = new Animation(12, false);
        zap.frames(frames, 6, 7, 7);

        die = new Animation(10, false);
        die.frames(frames, 8, 9, 10, 11);

        play(idle);
    }

    @Override
    public void link(Char ch) {
        super.link(ch);
        if (ch instanceof DM800 && ((DM800) ch).beamCharged) {
            play(charging);
        }
    }

    @Override
    public void update() {
        super.update();
        chargeParticles.pos(center());
        chargeParticles.visible = visible;
    }

    public void charge(int pos) {
        turnTo(ch.pos, pos);
        play(charging);
    }

    public void fireLaser(int pos, boolean heavy) {
        zapPos = pos;
        heavyZap = heavy;
        turnTo(ch.pos, pos);
        play(zap);
    }

    @Override
    public void zap(int pos) {
        fireLaser(pos, false);
    }

    @Override
    public void play(Animation anim) {
        chargeParticles.on = anim == charging;
        super.play(anim);
    }

    public void showBeam(int pos, boolean heavy) {
        PointF target = SpacebaseTilemap.tileCenterToWorld(pos);
        parent.add(heavy
                ? new Beam.HeavyLaserRay(center(), target)
                : new Beam.LaserRay(center(), target));
    }

    @Override
    public void onComplete(Animation anim) {
        super.onComplete(anim);

        if (anim == zap) {
            if (SpacebaseRun.visible[ch.pos] || SpacebaseRun.visible[zapPos]) {
                showBeam(zapPos, heavyZap);
            }
            if (heavyZap) {
                ((DM800) ch).fireChargedLaser();
            } else {
                ((DM800) ch).onQuickLaserComplete();
            }
            ch.next();
        } else if (anim == die) {
            chargeParticles.killAndErase();
            emitter().burst(SparkParticle.FACTORY, 10);
            emitter().burst(Speck.factory(Speck.WOOL), 10);
        }
    }

    @Override
    public int blood() {
        return 0xFFFFFF88;
    }

    private static class LaserChargeParticle extends PixelParticle {

        static final Emitter.Factory ATTRACTING = new Emitter.Factory() {
            @Override
            public void emit(Emitter emitter, int index, float x, float y) {
                ((LaserChargeParticle) emitter.recycle(LaserChargeParticle.class)).resetAttract(x, y);
            }

            @Override
            public boolean lightMode() {
                return true;
            }
        };

        LaserChargeParticle() {
            super();
            color(0xFF2828);
            lifespan = 0.45f;
        }

        void resetAttract(float x, float y) {
            revive();
            left = lifespan;
            speed.polar(Random.Float(PointF.PI2), Random.Float(16, 30));
            this.x = x - speed.x * lifespan;
            this.y = y - speed.y * lifespan;
        }

        @Override
        public void update() {
            super.update();
            size(4 - (am = left / lifespan) * 3);
        }
    }
}
