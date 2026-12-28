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
package com.wafitz.pixelspacebase.ui;

import com.wafitz.pixelspacebase.DeveloperTools;
import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.scenes.PixelScene;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.windows.WndGame;
import com.wafitz.pixelspacebase.windows.WndHero;
import com.wafitz.pixelspacebase.windows.WndJournal;
import com.watabou.input.Touchscreen.Touch;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TouchArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Button;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.ColorMath;

public class StatusPane extends Component {

    private static final int HP_BAR_X = 31;
    private static final int HP_BAR_Y = 4;
    private static final int HP_BAR_WIDTH = 64;
    private static final int HP_BAR_HEIGHT = 9;

    private static final int POD_BAR_HEIGHT = (HP_BAR_HEIGHT + 1) / 2;

    private static final int HP_BORDER = 0xFF8FA8A8;
    private static final int HP_TRACK = 0xFF14201F;
    private static final int HP_FILL = 0xFFE53945;
    private static final int HP_LOW_FILL = 0xFFFFB000;
    private static final int HP_CRITICAL_FILL = 0xFFFF4A4A;
    private static final int HP_SHIELD_FILL = 0xFF66E6FF;

    private ColorBlock bg;
    private Image avatarFrame;
    private Image avatar;
    private float warning;

    private int lastTier;
    private boolean lastHelmet;

    private ColorBlock hpBorder;
    private ColorBlock hpTrack;
    private ColorBlock hpFill;
    private ColorBlock hpShield;
    private ColorBlock podTrack;
    private ColorBlock podFill;
    private ColorBlock expTrack;
    private ColorBlock exp;
    private BitmapText hpText;
    private BitmapText podText;

    private BossHealthBar bossHP;

    private int lastLvl = -1;

    private BitmapText level;
    private BitmapText depth;

    private DangerIndicator danger;
    private BuffIndicator buffs;
    private Compass compass;

    private JournalButton btnJournal;
    private MenuButton btnMenu;

    private Toolbar.PickedUpItem pickedUp;

    @Override
    protected void createChildren() {

        bg = new ColorBlock(1, 1, 0xFF080F14);
        add(bg);

        avatarFrame = new Image(Assets.STATUS, 0, 0, 28, 32);
        add(avatarFrame);

        add(new TouchArea(0, 1, 31, 31) {
            @Override
            protected void onClick(Touch touch) {
                Image sprite = SpacebaseRun.hero.sprite;
                if (!sprite.isVisible()) {
                    Camera.main.focusOn(sprite);
                }
                GameScene.show(new WndHero());
            }
        });

        btnJournal = new JournalButton();
        add(btnJournal);

        btnMenu = new MenuButton();
        add(btnMenu);

        lastTier = HeroSprite.armorRow(SpacebaseRun.hero);
        lastHelmet = HeroSprite.wearingHelmet(SpacebaseRun.hero);
        avatar = HeroSprite.avatar(SpacebaseRun.hero.heroClass, lastTier, lastHelmet);
        add(avatar);

        compass = new Compass(SpacebaseRun.level.exit);
        add(compass);

        hpBorder = new ColorBlock(1, 1, HP_BORDER);
        add(hpBorder);

        hpTrack = new ColorBlock(1, 1, HP_TRACK);
        add(hpTrack);

        hpFill = new ColorBlock(1, 1, 0xFFFFFFFF);
        add(hpFill);

        hpShield = new ColorBlock(1, 1, HP_SHIELD_FILL);
        add(hpShield);

        podTrack = new ColorBlock(1, 1, 0xFFAD9955);
        add(podTrack);
        podFill = new ColorBlock(1, 1, 0xFFFFDF35);
        add(podFill);
        podText = new BitmapText(PixelScene.pixelFont);
        podText.hardlight(0xFFFFFF);
        podText.scale.set(0.6f);
        add(podText);

        hpText = new BitmapText(PixelScene.pixelFont);
        hpText.hardlight(0xF2FFFF);
        add(hpText);

        expTrack = new ColorBlock(1, 1, HP_TRACK);
        add(expTrack);
        exp = new ColorBlock(1, 1, 0xFF66E6FF);
        add(exp);

        bossHP = new BossHealthBar();
        add(bossHP);

        level = new BitmapText(PixelScene.pixelFont);
        level.hardlight(0xFFEBA4);
        add(level);

        depth = new BitmapText(SpacebaseRun.isRescueSideLevel() ? "?" : Integer.toString(SpacebaseRun.depth), PixelScene.pixelFont);
        depth.hardlight(0xCACFC2);
        depth.measure();
        add(depth);

        danger = new DangerIndicator();
        add(danger);

        buffs = new BuffIndicator(SpacebaseRun.hero);
        add(buffs);

        add(pickedUp = new Toolbar.PickedUpItem());
    }

    @Override
    protected void layout() {

        height = 32;

        bg.size(width, height);

        avatar.x = bg.x + 15 - avatar.width / 2f;
        avatar.y = bg.y + 16 - avatar.height / 2f;
        PixelScene.align(avatar);

        compass.x = avatar.x + avatar.width / 2f - compass.origin.x;
        compass.y = avatar.y + avatar.height / 2f - compass.origin.y;
        PixelScene.align(compass);

        hpBorder.x = HP_BAR_X;
        hpBorder.size(HP_BAR_WIDTH, HP_BAR_HEIGHT);

        hpTrack.x = hpFill.x = hpShield.x = HP_BAR_X + 1;
        hpTrack.size(HP_BAR_WIDTH - 2, HP_BAR_HEIGHT - 2);

        podTrack.x = podFill.x = HP_BAR_X;
        podTrack.y = podFill.y = 0;
        podTrack.size(HP_BAR_WIDTH, POD_BAR_HEIGHT);

        expTrack.x = exp.x = HP_BAR_X;
        expTrack.y = exp.y = HP_BAR_Y + HP_BAR_HEIGHT + 2;
        expTrack.size(HP_BAR_WIDTH, 1);

        bossHP.setPos(6 + (width - bossHP.width()) / 2, 20);

        depth.x = width - 35.5f - depth.width() / 2f;
        depth.y = 8f - depth.baseLine() / 2f;
        PixelScene.align(depth);

        danger.setPos(width - danger.width(), 20);

        buffs.setPos(31, 18);

        btnJournal.setPos(width - 42, 1);

        btnMenu.setPos(width - btnMenu.width(), 1);

        layoutHealthText();
    }

    @Override
    public void update() {
        super.update();

        float health = SpacebaseRun.hero.HP;
        float shield = SpacebaseRun.hero.SHLD;
        float max = SpacebaseRun.hero.HT;

        if (!SpacebaseRun.hero.isAlive()) {
            avatar.tint(0x000000, 0.5f);
        } else if ((health / max) < 0.3f) {
            warning += Game.elapsed * 5f * (0.4f - (health / max));
            warning %= 1f;
            avatar.tint(ColorMath.interpolate(warning, 0x660000, 0xCC0000, 0x660000), 0.5f);
        } else {
            avatar.resetColor();
        }

        HoverPod pod = HoverPod.equipped(SpacebaseRun.hero);
        hpBorder.y = pod == null ? HP_BAR_Y : POD_BAR_HEIGHT;
        hpTrack.y = hpFill.y = hpBorder.y + 1;

        float healthPercent = Math.max(0, Math.min(1, health / max));
        float shieldPercent = Math.max(0, Math.min(1, shield / max));
        hpFill.hardlight(healthPercent <= 0.25f ? HP_CRITICAL_FILL : healthPercent <= 0.5f ? HP_LOW_FILL : HP_FILL);
        hpFill.size((HP_BAR_WIDTH - 2) * healthPercent, HP_BAR_HEIGHT - 2);
        // Shield occupies a thin strip, including when health is already full.
        hpShield.size((HP_BAR_WIDTH - 2) * shieldPercent, 1);
        hpShield.x = hpTrack.x;
        hpShield.y = hpTrack.y + HP_BAR_HEIGHT - 3;
        hpShield.visible = shield > 0;

        podTrack.visible = podFill.visible = podText.visible = pod != null;
        if (pod != null) {
            podFill.size(HP_BAR_WIDTH * (float) pod.integrity() / pod.maxIntegrity(), POD_BAR_HEIGHT);
            podText.text(pod.integrity() + "/" + pod.maxIntegrity());
            podText.measure();
            podText.x = podTrack.x + (HP_BAR_WIDTH - podText.width()) / 2f;
            podText.y = podTrack.y + (POD_BAR_HEIGHT - podText.height()) / 2f;
            PixelScene.align(podText);
        }

        hpText.text(DeveloperTools.god() ? "GOD" : Integer.toString((int) health));
        hpText.measure();
        layoutHealthText();

        exp.size(HP_BAR_WIDTH * Math.max(0f, Math.min(1f,
                (float) SpacebaseRun.hero.exp / SpacebaseRun.hero.maxExp())), 1);

        if (SpacebaseRun.hero.lvl != lastLvl) {

            if (lastLvl != -1) {
                Emitter emitter = (Emitter) recycle(Emitter.class);
                emitter.revive();
                emitter.pos(27, 27);
                emitter.burst(Speck.factory(Speck.STAR), 12);
            }

            lastLvl = SpacebaseRun.hero.lvl;
            level.text(Integer.toString(lastLvl));
            level.measure();
            level.x = 27.5f - level.width() / 2f;
            level.y = 28.0f - level.baseLine() / 2f;
            PixelScene.align(level);
        }

        int tier = HeroSprite.armorRow(SpacebaseRun.hero);
        boolean helmet = HeroSprite.wearingHelmet(SpacebaseRun.hero);
        if (tier != lastTier || helmet != lastHelmet) {
            lastHelmet = helmet;
            lastTier = tier;
            avatar.copy(HeroSprite.avatar(SpacebaseRun.hero.heroClass, tier, helmet));
            layout();
        }
    }

    private void layoutHealthText() {
        if (hpText != null) {
            hpText.x = HP_BAR_X + (HP_BAR_WIDTH - hpText.width()) / 2f;
            hpText.y = hpBorder.y + (HP_BAR_HEIGHT - hpText.baseLine()) / 2f + 1f;
            PixelScene.align(hpText);
        }
    }

    public void pickup(Item item) {
        pickedUp.reset(item,
                btnJournal.icon.x + btnJournal.icon.width() / 2f,
                btnJournal.icon.y + btnJournal.icon.height() / 2f,
                true);
    }

    public static boolean needsKeyUpdate = false;

    private static class JournalButton extends Button {

        private Image bg;
        //used to display key state to the player
        private Image icon;

        public JournalButton() {
            super();

            width = bg.width + 13; //includes the depth display to the left
            height = bg.height + 4;
        }

        @Override
        protected void createChildren() {
            super.createChildren();

            bg = new Image(Assets.MENU, 2, 2, 13, 11);
            add(bg);

            icon = new Image(Assets.MENU, 31, 0, 11, 7);
            add(icon);
            needsKeyUpdate = true;
        }

        @Override
        protected void layout() {
            super.layout();

            bg.x = x + 13;
            bg.y = y + 2;

            icon.x = bg.x + (bg.width() - icon.width()) / 2f;
            icon.y = bg.y + (bg.height() - icon.height()) / 2f;
            PixelScene.align(icon);
        }

        @Override
        public void update() {
            super.update();
            if (needsKeyUpdate)
                updateKeyDisplay();
        }

        public void updateKeyDisplay() {
            needsKeyUpdate = false;

            boolean foundKeys = false;
            boolean blackKey = false;
            boolean specialKey = false;
            int ironKeys = 0;
            for (int i = 1; i <= Math.min(SpacebaseRun.depth, 25); i++) {
                if (SpacebaseRun.hero.belongings.ironKeys[i] > 0 || SpacebaseRun.hero.belongings.specialKeys[i] > 0) {
                    foundKeys = true;

                    if (i < SpacebaseRun.depth) {
                        blackKey = true;

                    } else {
                        if (SpacebaseRun.hero.belongings.specialKeys[i] > 0) {
                            specialKey = true;
                        }
                        ironKeys = SpacebaseRun.hero.belongings.ironKeys[i];
                    }
                }
            }

            if (!foundKeys) {
                icon.frame(31, 0, 11, 7);
            } else {
                int left = 46, top = 0, width = 0, height = 7;
                if (blackKey) {
                    left = 43;
                    width += 3;
                }
                if (specialKey) {
                    top = 8;
                    width += 3;
                }
                width += ironKeys * 3;
                width = Math.min(width, 9);
                icon.frame(left, top, width, height);
            }
            layout();

        }

        @Override
        protected void onTouchDown() {
            bg.brightness(1.5f);
            icon.brightness(1.5f);
            Sample.INSTANCE.play(Assets.SND_CLICK);
        }

        @Override
        protected void onTouchUp() {
            bg.resetColor();
            icon.resetColor();
        }

        @Override
        protected void onClick() {
            GameScene.show(new WndJournal());
        }

    }

    private static class MenuButton extends Button {

        private Image image;

        public MenuButton() {
            super();

            width = image.width + 4;
            height = image.height + 4;
        }

        @Override
        protected void createChildren() {
            super.createChildren();

            image = new Image(Assets.MENU, 17, 2, 12, 11);
            add(image);
        }

        @Override
        protected void layout() {
            super.layout();

            image.x = x + 2;
            image.y = y + 2;
        }

        @Override
        protected void onTouchDown() {
            image.brightness(1.5f);
            Sample.INSTANCE.play(Assets.SND_CLICK);
        }

        @Override
        protected void onTouchUp() {
            image.resetColor();
        }

        @Override
        protected void onClick() {
            GameScene.show(new WndGame());
        }
    }
}
