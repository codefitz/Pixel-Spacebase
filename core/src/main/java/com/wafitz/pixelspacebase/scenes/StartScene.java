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

import com.wafitz.pixelspacebase.DeveloperTools;
import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.GamesInProgress;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.effects.BannerSprites;
import com.wafitz.pixelspacebase.effects.BannerSprites.Type;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.ui.ExitButton;
import com.wafitz.pixelspacebase.ui.Icons;
import com.wafitz.pixelspacebase.ui.RedButton;
import com.wafitz.pixelspacebase.ui.RenderedTextMultiline;
import com.wafitz.pixelspacebase.ui.Starfield;
import com.wafitz.pixelspacebase.windows.WndChallenges;
import com.wafitz.pixelspacebase.windows.WndClass;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.BitmaskEmitter;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Button;
import com.watabou.utils.Callback;

import java.util.HashMap;
import java.util.Locale;

public class StartScene extends PixelScene {

    private static final float BUTTON_HEIGHT = 24;
    private static final float GAP = 2;

    private static final float WIDTH_P = 116;
    private static final float HEIGHT_P = 220;

    private static final float WIDTH_L = 224;
    private static final float HEIGHT_L = 124;

    private static HashMap<HeroClass, ClassShield> shields = new HashMap<>();

    private float buttonX;
    private float buttonY;

    private GameButton btnLoad;
    private GameButton btnNewGame;

    private Group unlock;
    private RenderedTextMultiline unlockShapeshifter;
    private RenderedTextMultiline unlockDM3000;
    private RenderedTextMultiline unlockCaptain;

    public static HeroClass curClass;

    @Override
    public void create() {

        super.create();

        Badges.loadGlobal();

        uiCamera.visible = false;

        int w = Camera.main.width;
        int h = Camera.main.height;

        float width, height;
        if (PixelSpacebase.landscape()) {
            width = WIDTH_L;
            height = HEIGHT_L;
        } else {
            width = WIDTH_P;
            height = HEIGHT_P;
        }

        float left = (w - width) / 2;
        float top = (h - height) / 2;
        float bottom = h - top;

        Starfield starfield = new Starfield();
        starfield.setSize(w, h);
        add(starfield);

        Image title = BannerSprites.get(Type.SELECT_YOUR_HERO);
        title.x = (w - title.width()) / 2;
        title.y = top;
        align(title);
        add(title);

        buttonX = left;
        buttonY = bottom - BUTTON_HEIGHT;

        btnNewGame = new GameButton(Messages.get(this, "new")) {
            @Override
            protected void onClick() {
                if (GamesInProgress.check(curClass) != null) {
                    StartScene.this.add(new WndOptions(
                            Messages.get(StartScene.class, "really"),
                            Messages.get(StartScene.class, "warning"),
                            Messages.get(StartScene.class, "yes"),
                            Messages.get(StartScene.class, "no")) {
                        @Override
                        protected void onSelect(int index) {
                            if (index == 0) {
                                startNewGame();
                            }
                        }
                    });

                } else {
                    startNewGame();
                }
            }
        };
        add(btnNewGame);

        btnLoad = new GameButton(Messages.get(this, "load")) {
            @Override
            protected void onClick() {
                InterlevelScene.mode = InterlevelScene.Mode.CONTINUE;
                Game.switchScene(InterlevelScene.class);
            }
        };
        add(btnLoad);

        float centralHeight = buttonY - title.y - title.height();

        HeroClass[] classes = {
                HeroClass.COMMANDER, HeroClass.DM3000, HeroClass.SHAPESHIFTER, HeroClass.CAPTAIN
        };
        for (HeroClass cl : classes) {
            ClassShield shield = new ClassShield(cl);
            shields.put(cl, shield);
            add(shield);
        }
        if (PixelSpacebase.landscape()) {
            float shieldW = width / 4;
            float shieldH = Math.min(centralHeight, shieldW);
            top = title.y + title.height + (centralHeight - shieldH) / 2;
            for (int i = 0; i < classes.length; i++) {
                ClassShield shield = shields.get(classes[i]);
                shield.setRect(left + i * shieldW, top, shieldW, shieldH);
                align(shield);
            }

            ChallengeButton challenge = new ChallengeButton();
            challenge.setPos(
                    w / 2 - challenge.width() / 2,
                    top + shieldH / 2 - challenge.height() / 2);
            add(challenge);

        } else {
            float shieldW = width / 2;
            float shieldH = Math.min(centralHeight / 2, shieldW * 1.2f);
            top = title.y + title.height() + centralHeight / 2 - shieldH;
            for (int i = 0; i < classes.length; i++) {
                ClassShield shield = shields.get(classes[i]);
                shield.setRect(
                        left + (i % 2) * shieldW,
                        top + (i / 2) * shieldH,
                        shieldW, shieldH);
                align(shield);
            }

            ChallengeButton challenge = new ChallengeButton();
            challenge.setPos(
                    w / 2 - challenge.width() / 2,
                    top + shieldH - challenge.height() / 2);
            align(challenge);
            add(challenge);

        }

        unlock = new Group();
        add(unlock);

        unlockShapeshifter = createUnlockText(Messages.get(this, "unlock_shapeshifter"), width, w / 2f, buttonY);
        unlock.add(unlockShapeshifter);
        unlockDM3000 = createUnlockText(Messages.get(this, "unlock_dm3000"), width, w / 2f, buttonY);
        unlock.add(unlockDM3000);
        unlockCaptain = createUnlockText(Messages.get(this, "unlock_captain"), width, w / 2f, buttonY);
        unlock.add(unlockCaptain);
        unlock.visible = false;

        ExitButton btnExit = new ExitButton();
        btnExit.setPos(Camera.main.width - btnExit.width(), 0);
        add(btnExit);
        if (DeveloperTools.ENABLED) {
            RedButton dev = new RedButton("DEV") {
                @Override protected void onClick() {
                    DeveloperTools.show();
                }
            };
            dev.setRect(0, 0, 28, 16);
            add(dev);
        }

        curClass = null;
        updateClass(HeroClass.values()[PixelSpacebase.lastClass()]);

        fadeIn();

        Badges.loadingListener = new Callback() {
            @Override
            public void call() {
                if (Game.scene() == StartScene.this) {
                    PixelSpacebase.switchNoFade(StartScene.class);
                }
            }
        };
    }

    @Override
    public void destroy() {

        Badges.saveGlobal();
        Badges.loadingListener = null;

        super.destroy();

    }

    private void updateClass(HeroClass cl) {

        if (curClass == cl) {
            if (!shields.get(cl).locked) add(new WndClass(cl));
            return;
        }

        if (curClass != null) {
            shields.get(curClass).highlight(false);
        }
        shields.get(curClass = cl).highlight(true);

        if (!shields.get(cl).locked) {

            unlock.visible = false;

            GamesInProgress.Info info = GamesInProgress.check(curClass);
            if (info != null) {

                btnLoad.visible = true;
                btnLoad.secondary(Messages.format(Messages.get(this, "depth_level"), info.depth, info.level), info.challenges);
                btnNewGame.visible = true;
                btnNewGame.secondary(Messages.get(this, "erase"), false);

                float w = (Camera.main.width - GAP) / 2 - buttonX;

                btnLoad.setRect(
                        buttonX, buttonY, w, BUTTON_HEIGHT);
                btnNewGame.setRect(
                        btnLoad.right() + GAP, buttonY, w, BUTTON_HEIGHT);

            } else {
                btnLoad.visible = false;

                btnNewGame.visible = true;
                btnNewGame.secondary(null, false);
                btnNewGame.setRect(buttonX, buttonY, Camera.main.width - buttonX * 2, BUTTON_HEIGHT);
            }

        } else {

            showUnlockMessage(cl);
            btnLoad.visible = false;
            btnNewGame.visible = false;

        }
    }

    private RenderedTextMultiline createUnlockText(String message, float width, float centerX, float y) {
        RenderedTextMultiline text = PixelScene.renderMultiline(message, 9);
        text.maxWidth((int) width);
        text.hardlight(0xFFFF00);
        text.setPos(centerX - text.width() / 2, y + (BUTTON_HEIGHT - text.height()) / 2);
        align(text);
        text.visible = false;
        return text;
    }

    private boolean isUnlocked(HeroClass cl) {
        switch (cl) {
            case CAPTAIN:
                // Keep pre-lock Captain saves playable.
                return Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_2) || GamesInProgress.check(cl) != null;
            case DM3000:
                return Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_3) || GamesInProgress.check(cl) != null;
            case SHAPESHIFTER:
                return Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_1);
            default:
                return true;
        }
    }

    private void showUnlockMessage(HeroClass cl) {
        unlock.visible = true;
        unlockShapeshifter.visible = cl == HeroClass.SHAPESHIFTER;
        unlockCaptain.visible = cl == HeroClass.CAPTAIN;
        unlockDM3000.visible = cl == HeroClass.DM3000;
    }

    private void startNewGame() {

        SpacebaseRun.hero = null;
        InterlevelScene.mode = InterlevelScene.Mode.DESCEND;

        if (PixelSpacebase.intro()) {
            PixelSpacebase.intro(false);
            Game.switchScene(IntroScene.class);
        } else {
            Game.switchScene(InterlevelScene.class);
        }
    }

    @Override
    protected void onBackPressed() {
        PixelSpacebase.switchNoFade(TitleScene.class);
    }

    private static class GameButton extends RedButton {

        private static final int SECONDARY_COLOR_N = 0xCACFC2;
        private static final int SECONDARY_COLOR_H = 0xFFFF88;

        private RenderedText secondary;

        GameButton(String primary) {
            super(primary);

            this.secondary.text(null);
        }

        @Override
        protected void createChildren() {
            super.createChildren();

            secondary = renderText(6);
            add(secondary);
        }

        @Override
        protected void layout() {
            super.layout();

            if (secondary.text().length() > 0) {
                text.y = y + (height - text.height() - secondary.baseLine()) / 2;

                secondary.x = x + (width - secondary.width()) / 2;
                secondary.y = text.y + text.height();
            } else {
                text.y = y + (height - text.baseLine()) / 2;
            }
            align(text);
            align(secondary);
        }

        void secondary(String text, boolean highlighted) {
            secondary.text(text);

            secondary.hardlight(highlighted ? SECONDARY_COLOR_H : SECONDARY_COLOR_N);
        }
    }

    private class ClassShield extends Button {

        private static final float MIN_BRIGHTNESS = 0.6f;

        private static final int BASIC_NORMAL = 0x444444;
        private static final int BASIC_HIGHLIGHTED = 0xCACFC2;

        private static final int MASTERY_NORMAL = 0x666644;
        private static final int MASTERY_HIGHLIGHTED = 0xFFFF88;

        private static final int WIDTH = 24;
        private static final int HEIGHT = 32;
        private static final float SCALE = 1.75f;

        private final HeroClass cl;
        private final boolean locked;

        private Image avatar;
        private RenderedText name;
        private Emitter emitter;

        private float brightness;

        private int normal;
        private int highlighted;

        ClassShield(HeroClass cl) {
            super();

            this.cl = cl;
            locked = !isUnlocked(cl);

            avatar.frame(cl.ordinal() * WIDTH, 0, WIDTH, HEIGHT);
            avatar.scale.set(SCALE);

            if (locked) {
                normal = 0x888888;
                highlighted = 0xCCCCCC;
            } else if (Badges.isUnlocked(cl.masteryBadge())) {
                normal = MASTERY_NORMAL;
                highlighted = MASTERY_HIGHLIGHTED;
            } else {
                normal = BASIC_NORMAL;
                highlighted = BASIC_HIGHLIGHTED;
            }

            name.text(locked ? "???" : cl.title().toUpperCase(Locale.ROOT));
            name.hardlight(normal);

            brightness = MIN_BRIGHTNESS;
            updateBrightness();
        }

        @Override
        protected void createChildren() {

            super.createChildren();

            avatar = new Image(Assets.AVATARS);
            add(avatar);

            name = PixelScene.renderText(9);
            add(name);

            emitter = new BitmaskEmitter(avatar);
            add(emitter);
        }

        @Override
        protected void layout() {

            super.layout();

            avatar.x = x + (width - avatar.width()) / 2;
            avatar.y = y + (height - avatar.height() - name.height()) / 2;
            align(avatar);

            name.x = x + (width - name.width()) / 2;
            name.y = avatar.y + avatar.height() + SCALE;
            align(name);

        }

        @Override
        protected void onTouchDown() {

            if (!locked) {
                emitter.revive();
                emitter.start(Speck.factory(Speck.LIGHT), 0.05f, 7);
            }

            Sample.INSTANCE.play(Assets.SND_CLICK, 1, 1, 1.2f);
            updateClass(cl);
        }

        @Override
        public void update() {
            super.update();

            if (brightness < 1.0f && brightness > MIN_BRIGHTNESS) {
                if ((brightness -= Game.elapsed) <= MIN_BRIGHTNESS) {
                    brightness = MIN_BRIGHTNESS;
                }
                updateBrightness();
            }
        }

        void highlight(boolean value) {
            if (value) {
                brightness = 1.0f;
                name.hardlight(highlighted);
            } else {
                brightness = 0.999f;
                name.hardlight(normal);
            }

            updateBrightness();
        }

        private void updateBrightness() {
            if (locked) {
                float grey = brightness * 0.55f;
                avatar.color(grey, grey, grey);
            } else {
                avatar.gm = avatar.bm = avatar.rm = avatar.am = brightness;
            }
        }
    }

    private class ChallengeButton extends Button {

        private Image image;

        ChallengeButton() {
            super();

            width = image.width;
            height = image.height;

            image.am = Badges.isUnlocked(Badges.Badge.VICTORY) ? 1.0f : 0.5f;
        }

        @Override
        protected void createChildren() {

            super.createChildren();

            image = Icons.get(PixelSpacebase.challenges() > 0 ? Icons.CHALLENGE_ON : Icons.CHALLENGE_OFF);
            add(image);
        }

        @Override
        protected void layout() {

            super.layout();

            image.x = x;
            image.y = y;
        }

        @Override
        protected void onClick() {
            if (Badges.isUnlocked(Badges.Badge.VICTORY)) {
                StartScene.this.add(new WndChallenges(PixelSpacebase.challenges(), true) {
                    public void onBackPressed() {
                        super.onBackPressed();
                        image.copy(Icons.get(PixelSpacebase.challenges() > 0 ?
                                Icons.CHALLENGE_ON : Icons.CHALLENGE_OFF));
                    }
                });
            } else {
                StartScene.this.add(new WndMessage(Messages.get(StartScene.class, "need_to_win")));
            }
        }

        @Override
        protected void onTouchDown() {
            Sample.INSTANCE.play(Assets.SND_CLICK);
        }
    }
}
