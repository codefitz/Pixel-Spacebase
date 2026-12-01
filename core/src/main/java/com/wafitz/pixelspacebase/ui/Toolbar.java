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

import com.wafitz.pixelspacebase.QuickSlot;
import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.scenes.CellSelector;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.windows.WndCatalogs;
import com.wafitz.pixelspacebase.windows.WndContainer;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Button;
import com.watabou.noosa.ui.Component;

public class Toolbar extends Component {

    private static final int QUICKSLOT_WIDTH = 22;

    private Tool btnWait;
    private Tool btnSearch;
    private Tool btnInventory;
    private QuickslotTool[] btnQuick;

    private PickedUpItem pickedUp;

    private boolean lastEnabled = true;
    public boolean examining = false;

    private static Toolbar instance;

    public enum Mode {
        SPLIT,
        GROUP,
        CENTER
    }

    public Toolbar() {
        super();

        instance = this;

        height = btnInventory.height();
    }

    @Override
    protected void createChildren() {

        add(btnWait = new Tool(24, 0, 20, 26) {
            @Override
            protected void onClick() {
                examining = false;
                SpacebaseRun.hero.rest(false);
            }

            protected boolean onLongClick() {
                examining = false;
                SpacebaseRun.hero.rest(true);
                return true;
            }

        });

        add(btnSearch = new Tool(44, 0, 20, 26) {
            @Override
            protected void onClick() {
                GameScene.examineNearby();

                // wafitz.v2 Swapped the function, you're probably using search more than examine.

            }

            // wafitz.v5: TODO: Add this functionality to normal cell selection (do away with long press of magnifying glass
            @Override
            protected boolean onLongClick() {
                GameScene.selectCell(informer);
                examining = true;
                return true;
            }
        });

        btnQuick = new QuickslotTool[QuickSlot.SIZE];

        for (int i = btnQuick.length - 1; i >= 0; i--) {
            add(btnQuick[i] = new QuickslotTool(64, 0, QUICKSLOT_WIDTH, 24, i));
        }

        add(btnInventory = new Tool(0, 0, 24, 26) {
            private PartsIndicator parts;

            @Override
            protected void onClick() {
                GameScene.show(new WndContainer(SpacebaseRun.hero.belongings.backpack, null, WndContainer.Mode.ALL, null));
            }

            protected boolean onLongClick() {
                GameScene.show(new WndCatalogs());
                return true;
            }

            @Override
            protected void createChildren() {
                super.createChildren();
                parts = new PartsIndicator();
                add(parts);
            }

            @Override
            protected void layout() {
                super.layout();
                parts.fill(this);
            }

        });

        add(pickedUp = new PickedUpItem());
    }

    @Override
    protected void layout() {

        int slots = PixelSpacebase.quickSlots();
        int rowSlots = wrapsQuickslot() ? slots - 1 : slots;

        for (int i = 0; i < btnQuick.length; i++) {
            btnQuick[i].visible = slots > i;
            btnQuick[i].enable(lastEnabled && btnQuick[i].visible);
            //decides on quickslot layout, depending on available screen size.
            if (rowSlots == 4 && i < rowSlots && width < 150) {
                if (width < 139) {
                    if ((PixelSpacebase.flipToolbar() && i == 3) ||
                            (!PixelSpacebase.flipToolbar() && i == 0)) {
                        btnQuick[i].border(0, 0);
                        btnQuick[i].frame(88, 0, 17, 24);
                    } else {
                        btnQuick[i].border(0, 1);
                        btnQuick[i].frame(88, 0, 18, 24);
                    }
                } else {
                    if (i == 0 && !PixelSpacebase.flipToolbar() ||
                            i == 3 && PixelSpacebase.flipToolbar()) {
                        btnQuick[i].border(0, 2);
                        btnQuick[i].frame(106, 0, 19, 24);
                    } else if (i == 0 && PixelSpacebase.flipToolbar() ||
                            i == 3 && !PixelSpacebase.flipToolbar()) {
                        btnQuick[i].border(2, 1);
                        btnQuick[i].frame(86, 0, 20, 24);
                    } else {
                        btnQuick[i].border(0, 1);
                        btnQuick[i].frame(88, 0, 18, 24);
                    }
                }
            } else {
                btnQuick[i].border(2, 2);
                btnQuick[i].frame(64, 0, QUICKSLOT_WIDTH, 24);
            }

        }

        float right = width;
        switch (Mode.valueOf(PixelSpacebase.toolbarMode())) {
            case SPLIT:
                btnWait.setPos(x, y);
                btnSearch.setPos(btnWait.right(), y);

                btnInventory.setPos(right - btnInventory.width(), y);

                break;

            //center = group but.. well.. centered, so all we need to do is pre-emptively set the right side further in.
            case CENTER:
                float toolbarWidth = btnWait.width() + btnSearch.width() + btnInventory.width();
                for (int i = 0; i < rowSlots; i++) {
                    toolbarWidth += btnQuick[i].width();
                }
                right = (width + toolbarWidth) / 2;

            case GROUP:
                btnWait.setPos(right - btnWait.width(), y);
                btnSearch.setPos(btnWait.left() - btnSearch.width(), y);
                btnInventory.setPos(btnSearch.left() - btnInventory.width(), y);

                break;
        }

        float slotRight = btnInventory.left();
        for (int i = 0; i < rowSlots; i++) {
            btnQuick[i].setPos(slotRight - btnQuick[i].width(), y + 2);
            slotRight = btnQuick[i].left();
        }
        if (rowSlots < slots) {
            QuickslotTool extra = btnQuick[rowSlots];
            extra.setPos(slotRight, controlsTop());
        }

        for (int i = slots; i < btnQuick.length; i++) {
            btnQuick[i].setPos(x, bottom());
        }

        right = width;

        if (PixelSpacebase.flipToolbar()) {

            btnWait.setPos((right - btnWait.right()), y);
            btnSearch.setPos((right - btnSearch.right()), y);
            btnInventory.setPos((right - btnInventory.right()), y);

            for (int i = 0; i < slots; i++) {
                btnQuick[i].setPos(right - btnQuick[i].right(), btnQuick[i].top());
            }

        }

    }

    private boolean wrapsQuickslot() {
        float fullWidth = btnWait.width() + btnSearch.width() + btnInventory.width() + QUICKSLOT_WIDTH * btnQuick.length;
        return PixelSpacebase.quickSlots() == btnQuick.length && width < fullWidth;
    }

    public float controlsTop() {
        return wrapsQuickslot() ? y - btnQuick[btnQuick.length - 1].height() + 2 : y;
    }

    public static void updateLayout() {
        if (instance != null) instance.layout();
        GameScene.layoutTags();
    }

    @Override
    public void update() {
        super.update();

        if (lastEnabled != (SpacebaseRun.hero.ready && SpacebaseRun.hero.isAlive())) {
            lastEnabled = (SpacebaseRun.hero.ready && SpacebaseRun.hero.isAlive());

            for (Gizmo tool : members) {
                if (tool instanceof Tool && tool.visible) {
                    ((Tool) tool).enable(lastEnabled);
                }
            }
        }

        if (!SpacebaseRun.hero.isAlive()) {
            btnInventory.enable(true);
        }
    }

    public void pickup(Item item) {
        pickedUp.reset(item,
                btnInventory.centerX(),
                btnInventory.centerY(),
                false);
    }

    private static CellSelector.Listener informer = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer cell) {
            instance.examining = false;
            GameScene.examineCell(cell);
        }

        @Override
        public String prompt() {
            return "Select something to examine it.";
        }
    };

    private static class Tool extends Button {

        private static final int BGCOLOR = 0x7B8073;

        private Image base;

        Tool(int x, int y, int width, int height) {
            super();

            hotArea.blockWhenInactive = true;
            frame(x, y, width, height);
        }

        public void frame(int x, int y, int width, int height) {
            base.frame(x, y, width, height);

            this.width = width;
            this.height = height;
        }

        @Override
        protected void createChildren() {
            super.createChildren();

            base = new Image(Assets.TOOLBAR);
            add(base);
        }

        @Override
        protected void layout() {
            super.layout();

            base.x = x;
            base.y = y;
        }

        @Override
        protected void onTouchDown() {
            base.brightness(1.4f);
        }

        @Override
        protected void onTouchUp() {
            if (active) {
                base.resetColor();
            } else {
                base.tint(BGCOLOR, 0.7f);
            }
        }

        public void enable(boolean value) {
            if (value != active) {
                if (value) {
                    base.resetColor();
                } else {
                    base.tint(BGCOLOR, 0.7f);
                }
                active = value;
            }
        }
    }

    private static class QuickslotTool extends Tool {

        private QuickSlotButton slot;
        private int borderLeft = 2;
        private int borderRight = 2;

        QuickslotTool(int x, int y, int width, int height, int slotNum) {
            super(x, y, width, height);

            slot = new QuickSlotButton(slotNum);
            add(slot);
        }

        void border(int left, int right) {
            borderLeft = left;
            borderRight = right;
            layout();
        }

        @Override
        protected void layout() {
            super.layout();
            slot.setRect(x + borderLeft, y + 2, width - borderLeft - borderRight, height - 4);
        }

        @Override
        public void enable(boolean value) {
            super.enable(value);
            slot.enable(value);
        }
    }

    static class PickedUpItem extends ItemSprite {

        private static final float DISTANCE = SpacebaseTilemap.SIZE;
        private static final float DURATION = 0.2f;

        private float dstX;
        private float dstY;
        private float left;

        private boolean rising = false;

        PickedUpItem() {
            super();

            originToCenter();

            active =
                    visible =
                            false;
        }

        public void reset(Item item, float dstX, float dstY, boolean rising) {
            view(item);

            active =
                    visible =
                            true;

            this.rising = rising;

            this.dstX = dstX - ItemSprite.SIZE / 2;
            this.dstY = dstY - ItemSprite.SIZE / 2;
            left = DURATION;

            x = this.dstX - DISTANCE;
            if (rising) y = this.dstY + DISTANCE;
            else y = this.dstY - DISTANCE;
            alpha(1);
        }

        @Override
        public void update() {
            super.update();

            if ((left -= Game.elapsed) <= 0) {

                visible =
                        active =
                                false;
                if (emitter != null) emitter.on = false;

            } else {
                float p = left / DURATION;
                scale.set((float) Math.sqrt(p));
                float offset = DISTANCE * p;

                x = dstX - offset;
                if (rising) y = dstY + offset;
                else y = dstY - offset;
            }
        }
    }
}
