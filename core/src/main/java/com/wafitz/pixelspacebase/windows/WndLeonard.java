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

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Chrome;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Leonard;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.weapon.melee.SpecialReforge;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.scenes.PixelScene;
import com.wafitz.pixelspacebase.ui.ItemSlot;
import com.wafitz.pixelspacebase.ui.RedButton;
import com.wafitz.pixelspacebase.ui.RenderedTextMultiline;
import com.wafitz.pixelspacebase.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

public class WndLeonard extends Window {

    private static final int BTN_SIZE = 36;
    private static final float GAP = 2;
    private static final float BTN_GAP = 10;
    private static final int WIDTH = 116;

    private ItemButton btnPressed;

    private ItemButton btnItem1;
    private ItemButton btnItem2;
    private RedButton btnReforge;
    private boolean completeQuest;

    public WndLeonard(Leonard troll, Hero hero) {
        this(troll.sprite(), Messages.titleCase(troll.name), hero, true);
    }

    public WndLeonard(Image icon, String title, Hero hero, boolean completeQuest) {

        super();
        this.completeQuest = completeQuest;

        IconTitle titlebar = new IconTitle();
        titlebar.icon(icon);
        titlebar.label(title);
        titlebar.setRect(0, 0, WIDTH, 0);
        add(titlebar);

        RenderedTextMultiline message = PixelScene.renderMultiline(Messages.get(this, "prompt"), 6);
        message.maxWidth(WIDTH);
        message.setPos(0, titlebar.bottom() + GAP);
        add(message);

        btnItem1 = new ItemButton() {
            @Override
            protected void onClick() {
                btnPressed = btnItem1;
                GameScene.selectItem(itemSelector, WndContainer.Mode.FORGE, Messages.get(WndLeonard.class, "select"));
            }
        };
        btnItem1.setRect((WIDTH - BTN_GAP) / 2 - BTN_SIZE, message.top() + message.height() + BTN_GAP, BTN_SIZE, BTN_SIZE);
        add(btnItem1);

        btnItem2 = new ItemButton() {
            @Override
            protected void onClick() {
                btnPressed = btnItem2;
                GameScene.selectItem(itemSelector, WndContainer.Mode.FORGE, Messages.get(WndLeonard.class, "select"));
            }
        };
        btnItem2.setRect(btnItem1.right() + BTN_GAP, btnItem1.top(), BTN_SIZE, BTN_SIZE);
        add(btnItem2);

        btnReforge = new RedButton(Messages.get(this, "reforge")) {
            @Override
            protected void onClick() {
                Item first = btnItem1.item;
                Item second = btnItem2.item;
                if (isMixedWeaponPair(first, second)) {
                    Item survivor = Leonard.reforgeSurvivor(first, second);
                    Item consumed = survivor == first ? second : first;
                    String title = Messages.get(WndLeonard.class, "merge_weapons");
                    String message = Messages.get(WndLeonard.class, "merge_confirm",
                            survivor.name(), Leonard.reforgeLevel(first, second), consumed.toString());
                    GameScene.show(new WndOptions(title, message, title, Messages.get(WndLeonard.class, "cancel")) {
                        @Override
                        protected void onSelect(int index) {
                            if (index == 0 && Leonard.upgrade(first, second, completeQuest)) {
                                WndLeonard.this.hide();
                            }
                        }
                    });
                } else if (Leonard.upgrade(first, second, completeQuest)) {
                    hide();
                }
            }
        };
        btnReforge.enable(false);
        btnReforge.setRect(0, btnItem1.bottom() + BTN_GAP, WIDTH, 20);
        add(btnReforge);


        resize(WIDTH, (int) btnReforge.bottom());
    }

    protected WndContainer.Listener itemSelector = new WndContainer.Listener() {
        @Override
        public void onSelect(Item item) {
            if (item != null) {
                btnPressed.item(item);

                if (btnItem1.item != null && btnItem2.item != null) {
                    String result = Leonard.verify(btnItem1.item, btnItem2.item);
                    if (result != null) {
                        GameScene.show(new WndMessage(result));
                        btnReforge.enable(false);
                    } else {
                        String key = "reforge";
                        SpecialReforge recipe = SpecialReforge.recipe(btnItem1.item, btnItem2.item);
                        if (recipe != null) {
                            key = recipe.buttonKey;
                        } else if (isMixedWeaponPair(btnItem1.item, btnItem2.item)) {
                            key = "merge_weapons";
                        }
                        btnReforge.text(Messages.get(WndLeonard.class, key));
                        btnReforge.enable(true);
                    }
                }
            }
        }
    };

    private static boolean isMixedWeaponPair(Item first, Item second) {
        return first.getClass() != second.getClass() && SpecialReforge.recipe(first, second) == null;
    }

    private static class ItemButton extends Component {

        protected NinePatch bg;
        protected ItemSlot slot;

        public Item item = null;

        @Override
        protected void createChildren() {
            super.createChildren();

            bg = Chrome.get(Chrome.Type.BUTTON);
            add(bg);

            slot = new ItemSlot() {
                @Override
                protected void onTouchDown() {
                    bg.brightness(1.2f);
                    Sample.INSTANCE.play(Assets.SND_CLICK);
                }

                @Override
                protected void onTouchUp() {
                    bg.resetColor();
                }

                @Override
                protected void onClick() {
                    ItemButton.this.onClick();
                }
            };
            slot.enable(true);
            add(slot);
        }

        protected void onClick() {
        }

        @Override
        protected void layout() {
            super.layout();

            bg.x = x;
            bg.y = y;
            bg.size(width, height);

            slot.setRect(x + 2, y + 2, width - 4, height - 4);
        }

        public void item(Item item) {
            slot.item(this.item = item);
        }
    }
}
