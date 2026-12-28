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
package com.wafitz.pixelspacebase.windows;

import com.wafitz.pixelspacebase.QuickSlot;
import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Rankings;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.hero.Belongings;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.PixelScene;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.ui.BadgesList;
import com.wafitz.pixelspacebase.ui.Icons;
import com.wafitz.pixelspacebase.ui.ItemSlot;
import com.wafitz.pixelspacebase.ui.RedButton;
import com.wafitz.pixelspacebase.ui.ScriptPane;
import com.wafitz.pixelspacebase.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Button;

import java.util.Locale;

public class WndRanking extends WndTabbed {

    private static final int WIDTH = 115;
    private static final int HEIGHT = 144;

    interface TextWidth {
        float measure(String text);
    }

    /** Fit labels without overrunning empty strings or splitting a Unicode code point. */
    static String fitItemName(String text, float availableWidth, TextWidth measure) {
        if (text == null || text.isEmpty() || availableWidth <= 0) return "";
        if (measure.measure(text) <= availableWidth) return text;
        String suffix = "...";
        if (measure.measure(suffix) > availableWidth) return "";
        while (!text.isEmpty()) {
            text = text.substring(0, text.offsetByCodePoints(text.length(), -1));
            String shortened = text + suffix;
            if (measure.measure(shortened) <= availableWidth) return shortened;
        }
        return suffix;
    }

    private Thread thread;
    private String error = null;

    private Image busy;

    public WndRanking(final Rankings.Record rec) {

        super();
        resize(WIDTH, HEIGHT);

        thread = new Thread() {
            @Override
            public void run() {
                try {
                    Badges.loadGlobal();
                    Rankings.INSTANCE.loadGameData(rec);
                } catch (Exception e) {
                    error = Messages.get(WndRanking.class, "error");
                }
            }
        };
        thread.start();

        busy = Icons.BUSY.get();
        busy.origin.set(busy.width / 2, busy.height / 2);
        busy.angularSpeed = 720;
        busy.x = (WIDTH - busy.width) / 2;
        busy.y = (HEIGHT - busy.height) / 2;
        add(busy);
    }

    @Override
    public void update() {
        super.update();

        if (thread != null && !thread.isAlive()) {
            thread = null;
            if (error == null) {
                remove(busy);
                createControls();
            } else {
                hide();
                Game.scene().add(new WndError(error));
            }
        }
    }

    private void createControls() {

        String[] labels =
                {Messages.get(this, "stats"), Messages.get(this, "items"), Messages.get(this, "badges")};
        Group[] pages =
                {new StatsTab(), new ItemsTab(), new BadgesTab()};

        for (int i = 0; i < pages.length; i++) {

            add(pages[i]);

            Tab tab = new RankingTab(labels[i], pages[i]);
            add(tab);
        }

        layoutTabs();

        select(0);
    }

    private class RankingTab extends LabeledTab {

        private Group page;

        RankingTab(String label, Group page) {
            super(label);
            this.page = page;
        }

        @Override
        protected void select(boolean value) {
            super.select(value);
            if (page != null) {
                page.visible = page.active = selected;
            }
        }
    }

    private class StatsTab extends Group {

        private int GAP = 4;

        StatsTab() {
            super();

            if (SpacebaseRun.challenges > 0) GAP--;

            String heroClass = SpacebaseRun.hero.className();

            IconTitle title = new IconTitle();
            title.icon(HeroSprite.avatar(SpacebaseRun.hero.heroClass, HeroSprite.armorRow(SpacebaseRun.hero)));
            title.label(Messages.get(this, "title", SpacebaseRun.hero.lvl, heroClass).toUpperCase(Locale.ENGLISH));
            title.color(Window.SHPX_COLOR);
            title.setRect(0, 0, WIDTH, 0);
            add(title);

            float pos = title.bottom();

            if (SpacebaseRun.challenges > 0) {
                RedButton btnCatalogus = new RedButton(Messages.get(this, "challenges")) {
                    @Override
                    protected void onClick() {
                        Game.scene().add(new WndChallenges(SpacebaseRun.challenges, false));
                    }
                };
                btnCatalogus.setRect(0, pos, btnCatalogus.reqWidth() + 2, btnCatalogus.reqHeight() + 2);
                add(btnCatalogus);

                pos = btnCatalogus.bottom();
            }

            pos += GAP + GAP;

            pos = statSlot(this, Messages.get(this, "str"), Integer.toString(SpacebaseRun.hero.STR), pos);
            pos = statSlot(this, Messages.get(this, "health"), Integer.toString(SpacebaseRun.hero.HT), pos);

            pos += GAP;

            pos = statSlot(this, Messages.get(this, "duration"), Integer.toString((int) Statistics.duration), pos);

            pos += GAP;

            pos = statSlot(this, Messages.get(this, "depth"), Integer.toString(Statistics.deepestFloor), pos);
            pos = statSlot(this, Messages.get(this, "enemies"), Integer.toString(Statistics.enemiesSlain), pos);
            pos = statSlot(this, Messages.get(this, "parts"), Integer.toString(Statistics.partsCollected), pos);

            pos += GAP;

            pos = statSlot(this, Messages.get(this, "food"), Integer.toString(Statistics.foodEaten), pos);
            pos = statSlot(this, Messages.get(this, "crafting"), Integer.toString(Statistics.plasmidsMade), pos);
            pos = statSlot(this, Messages.get(this, "clones"), Integer.toString(Statistics.clonesSpent), pos);
        }

        private float statSlot(Group parent, String label, String value, float pos) {

            RenderedText txt = PixelScene.renderText(label, 7);
            txt.y = pos;
            parent.add(txt);

            txt = PixelScene.renderText(value, 7);
            txt.x = WIDTH * 0.65f;
            txt.y = pos;
            PixelScene.align(txt);
            parent.add(txt);

            return pos + GAP + txt.baseLine();
        }
    }

    private class ItemsTab extends Group {

        private float pos;

        ItemsTab() {
            super();

            Belongings stuff = SpacebaseRun.hero.belongings;
            if (stuff.weapon != null) {
                addItem(stuff.weapon);
            }
            if (stuff.armor != null) {
                addItem(stuff.armor);
            }
            if (stuff.misc1 != null) {
                addItem(stuff.misc1);
            }
            if (stuff.misc2 != null) {
                addItem(stuff.misc2);
            }

            pos = 0;
            int shownSlots = QuickSlot.SIZE;
            while (shownSlots > 4 && SpacebaseRun.quickslot.getItem(shownSlots - 1) == null) {
                shownSlots--;
            }
            int slotWidth = (WIDTH + 1) / shownSlots - 1;
            for (int i = 0; i < shownSlots; i++) {
                if (SpacebaseRun.quickslot.getItem(i) != null) {
                    QuickSlotButton slot = new QuickSlotButton(SpacebaseRun.quickslot.getItem(i));

                    slot.setRect(pos, 116, slotWidth, 28);

                    add(slot);

                } else {
                    ColorBlock bg = new ColorBlock(slotWidth, 28, 0x9953564D);
                    bg.x = pos;
                    bg.y = 116;
                    add(bg);
                }
                pos += slotWidth + 1;
            }
        }

        private void addItem(Item item) {
            ItemButton slot = new ItemButton(item);
            // Group.width is zero here; use the ranking window's actual content width.
            slot.setRect(0, pos, WndRanking.WIDTH, ItemButton.HEIGHT);
            add(slot);

            pos += slot.height() + 1;
        }
    }

    private class BadgesTab extends Group {

        BadgesTab() {
            super();

            camera = WndRanking.this.camera;

            ScriptPane list = new BadgesList(false);
            add(list);

            list.setSize(WIDTH, HEIGHT);
        }
    }

    private class ItemButton extends Button {

        public static final int HEIGHT = 28;

        private Item item;

        private ItemSlot slot;
        private ColorBlock bg;
        private RenderedText name;

        ItemButton(Item item) {

            super();

            this.item = item;

            slot.item(item);
            if (item.malfunctioning && item.malfunctioningKnown) {
                bg.ra = +0.2f;
                bg.ga = -0.1f;
            } else if (!item.isIdentified()) {
                bg.ra = 0.1f;
                bg.ba = 0.1f;
            }
        }

        @Override
        protected void createChildren() {

            // wafitz.v5: Fixed Height declaration
            bg = new ColorBlock(WIDTH, HEIGHT, 0x9953564D);
            add(bg);

            slot = new ItemSlot();
            add(slot);

            name = PixelScene.renderText("?", 7);
            add(name);

            super.createChildren();
        }

        @Override
        protected void layout() {
            bg.x = x;
            bg.y = y;

            slot.setRect(x, y, WIDTH, HEIGHT);
            PixelScene.align(slot);

            name.x = slot.right() + 2;
            name.y = y + (height - name.baseLine()) / 2;
            PixelScene.align(name);

            String str = fitItemName(Messages.titleCase(item.name()), right() - name.x,
                    text -> {
                        name.text(text);
                        return name.width();
                    });
            name.text(str);

            super.layout();
        }

        @Override
        protected void onTouchDown() {
            bg.brightness(1.5f);
            Sample.INSTANCE.play(Assets.SND_CLICK, 0.7f, 0.7f, 1.2f);
        }

        protected void onTouchUp() {
            bg.brightness(1.0f);
        }

        @Override
        protected void onClick() {
            Game.scene().add(new WndItem(null, item));
        }
    }

    private class QuickSlotButton extends ItemSlot {

        public static final int HEIGHT = 28;

        private Item item;
        private ColorBlock bg;

        QuickSlotButton(Item item) {
            super(item);
            this.item = item;
        }

        @Override
        protected void createChildren() {
            bg = new ColorBlock(WIDTH, HEIGHT, 0x9953564D);
            add(bg);

            super.createChildren();
        }

        @Override
        protected void layout() {
            bg.x = x;
            bg.y = y;
            bg.size(width, height);

            super.layout();
        }

        @Override
        protected void onTouchDown() {
            bg.brightness(1.5f);
            Sample.INSTANCE.play(Assets.SND_CLICK, 0.7f, 0.7f, 1.2f);
        }

        protected void onTouchUp() {
            bg.brightness(1.0f);
        }

        @Override
        protected void onClick() {
            Game.scene().add(new WndItem(null, item));
        }
    }
}
