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
package com.wafitz.pixelspacebase.scenes;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.mobs.npcs.StationCat;
import com.wafitz.pixelspacebase.levels.LastLevel.Rescue;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.StationCatSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.input.Touchscreen.Touch;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.TouchArea;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;

public class SurfaceScene extends PixelScene {
    private static final float DURATION = 6f;
    private float time, w, h, unit, shore, podX, podY;
    private Image roof;
    private final Image[] crew = new Image[7];
    private final Group captions = new Group();
    private MovieClip pilot;
    private MovieClip.Animation idle;
    private Pet cat;
    private boolean opened;

    @Override
    public void create() {
        super.create();
        w = Camera.main.width;
        h = Camera.main.height;
        unit = Math.min(w, h);
        Image beach = new Image(Assets.ESCAPE_BEACH);
        beach.texture.filter(SmartTexture.LINEAR, SmartTexture.LINEAR);
        beach.scale.set(Math.max(w, h) / beach.width);
        beach.x = (w - beach.width()) * 0.34f;
        beach.y = (h - beach.height()) * 0.44f;
        shore = beach.y + beach.height() * 0.55f;
        add(beach);

        Rescue.Launch launch = Rescue.launch();
        boolean reunion = launch != null && launch.allRescued();
        boolean carried = launch == null ? StationCat.escapesWithHero() : launch.cat;
        podX = w * (reunion ? 0.15f : 0.28f);
        podY = shore + (h - shore) * 0.40f;
        float scale = unit * 0.21f / 16;
        // The canopy lifts off the orange base of the upright bay capsule.
        Image base = new Image(Assets.ESCAPE_BAY, 7 * 16, 12, 16, 4);
        base.scale.set(scale);
        base.x = podX - 8 * scale;
        base.y = podY - 4 * scale;
        shadow(podX, podY, 19 * scale);
        for (int side : new int[]{2, 13}) {
            ColorBlock strut = new ColorBlock(scale, 11 * scale, 0xFF50657C);
            strut.x = base.x + side * scale;
            strut.y = base.y - strut.height();
            add(strut);
        }
        ColorBlock interior = new ColorBlock(10 * scale, 9 * scale, 0xFF192636);
        interior.x = base.x + 3 * scale;
        interior.y = base.y - interior.height();
        add(interior);
        add(base);
        roof = new Image(Assets.ESCAPE_BAY, 7 * 16, 0, 16, 12);
        roof.scale.set(scale);
        roof.x = base.x;
        add(roof);

        if (reunion) {
            for (int i = 0; i < launch.companionPods; i++) {
                Image pod = new Image(Assets.ESCAPE_BAY, 7 * 16, 0, 16, 16);
                pod.scale.set(unit * 0.09f / 16);
                pod.x = w * (0.31f + 0.14f * i) - pod.width() / 2;
                pod.y = shore - pod.height() * 0.88f;
                shadow(pod.x + pod.width() / 2, pod.y + pod.height(), pod.width());
                add(pod);
            }
            for (int i = 0; i < crew.length; i++) {
                if (i == 5) crew[i] = new Image(Assets.QUARTERMASTER, 0, 0, 12, 14);
                else if (i == 6) crew[i] = new Image(Assets.LEONARD, 0, 0, 13, 16);
                else crew[i] = launch.appearance(i) == 1
                        ? new Image(Assets.NPC2, 0, 0, 12, 16)
                        : new Image(Assets.NPC, 0, 0, 13, 16);
                crew[i].scale.set(unit * 0.115f / crew[i].height);
                addWalker(crew[i]);
            }
        }

        pilot = new MovieClip(SpacebaseRun.hero.heroClass.spritesheet());
        TextureFilm suit = new TextureFilm(pilot.texture, 12, 15);
        idle = new MovieClip.Animation(2, true).frames(suit, 0, 0, 0, 1);
        pilot.play(new MovieClip.Animation(10, true).frames(suit, 2, 3, 4, 5, 6, 7));
        pilot.scale.set(unit * 0.15f / pilot.height);
        addWalker(pilot);
        if (carried) {
            cat = new Pet();
            cat.scale.set(unit * 0.115f / cat.height);
            addWalker(cat);
        }

        Badges.Badge ending = launch != null ? launch.badge :
                carried ? Badges.Badge.NINE_LIVES : Badges.Badge.FIRST_FOOTPRINTS;
        caption(Messages.get(this, ending.name()), 12, 0.055f);
        if (launch != null) caption(Messages.get(this, "saved", launch.rescued), 8, 0.055f + 16 / h);
        caption(Messages.get(this, "exit"), 8, 0.94f);
        add(captions);
        add(new TouchArea(0, 0, w, h) {
            @Override protected void onClick(Touch touch) {
                onBackPressed();
            }
        });
        pose();
        fadeIn();
    }

    private void shadow(float x, float y, float width) {
        ColorBlock shade = new ColorBlock(width, unit * 0.012f, 0x554C261D);
        shade.x = x - width / 2;
        shade.y = y - shade.height() / 2;
        add(shade);
    }

    private void addWalker(Image sprite) {
        add(new ColorBlock(sprite.width() * 0.85f, unit * 0.01f, 0x584C261D) {
            @Override public void update() {
                visible = sprite.visible;
                x = sprite.x + (sprite.width() - width()) / 2;
                y = sprite.y + sprite.height() * (sprite == cat ? 0.81f : 0.98f);
            }
        });
        add(sprite);
    }

    private void caption(String text, int size, float y) {
        RenderedText label = renderText(text, size);
        label.x = align((w - label.width()) / 2);
        label.y = align(y * h);
        captions.add(label);
    }

    @Override
    public void update() {
        super.update();
        if (time >= DURATION) return;
        time += Game.elapsed;
        if (!opened && time >= 0.65f) {
            opened = true;
            Sample.INSTANCE.play(Assets.SND_OPEN);
        }
        pose();
        float volume = PixelSpacebase.musicVol() / 10f;
        if (time >= DURATION) {
            Music.INSTANCE.play(Assets.SHORE, true);
            Music.INSTANCE.volume(volume);
        } else if (time > 4) {
            Music.INSTANCE.volume(volume * (DURATION - time) / 2);
        }
    }

    private float progress(float start, float duration) {
        return Math.max(0, Math.min(1, (time - start) / duration));
    }

    private void pose() {
        roof.y = podY - roof.height() * (16f / 12 + progress(0.65f, 0.65f) * 0.72f);
        float sand = h - shore;
        boolean reunion = crew[0] != null;
        for (int i = 0; i < crew.length && reunion; i++) {
            Image person = crew[i];
            float walk = progress(1.25f + i * 0.2f, 2.8f);
            person.visible = walk > 0;
            int row = i < 4 ? 0 : 1;
            float start = 0.31f + 0.14f * (row == 0 ? i + 1 : i - 4);
            float end = row == 0 ? 0.34f + i * 0.16f : 0.26f + (i - 4) * 0.16f;
            person.x = w * (start + (end - start) * walk) - person.width() / 2;
            person.y = shore + sand * (0.32f + row * 0.32f) * walk - person.height()
                    - unit * 0.009f * Math.abs((float) Math.sin(walk * 8 * Math.PI));
        }

        float walk = progress(1.25f, 3.55f);
        pilot.visible = walk > 0;
        if (walk == 1) pilot.play(idle);
        pilot.x = podX + (w * (reunion ? 0.73f : 0.54f) - podX) * walk - pilot.width() / 2;
        pilot.y = podY + sand * 0.3f * walk - pilot.height();
        if (cat != null) {
            float jump = progress(reunion ? 1.02f : 2f, 0.7f);
            float run = progress(reunion ? 1.72f : 2.7f, 2.4f);
            cat.visible = jump > 0;
            if (run < 1) cat.jump();
            else cat.idle();
            cat.x = podX + w * (0.2f * jump + (reunion ? 0.54f : 0.21f) * run) - cat.width() / 2;
            cat.y = podY + sand * (0.16f * jump + 0.16f * run) - cat.height() * 13 / 16
                    - unit * 0.48f * jump * (1 - jump);
        }
        captions.visible = time >= DURATION;
    }

    @Override protected void onBackPressed() {
        Game.switchScene(RankingsScene.class);
    }

    @Override public void destroy() {
        Badges.saveGlobal();
        super.destroy();
    }

    static class Pet extends StationCatSprite {
        void jump() {
            play(run);
        }

        @Override public void onComplete(Animation anim) {
            if (anim == run) idle();
        }
    }
}
