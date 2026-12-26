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
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.blasters.BlasterWeapon;
import com.wafitz.pixelspacebase.items.blasters.HoverPodBlaster;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.scenes.PixelScene;
import com.wafitz.pixelspacebase.utils.BArray;
import com.wafitz.pixelspacebase.windows.WndContainer;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Button;
import com.watabou.utils.PathFinder;

import java.util.Arrays;

public class QuickSlotButton extends Button implements WndContainer.Listener {

    private static QuickSlotButton[] instance = new QuickSlotButton[QuickSlot.SIZE];
    private int slotNum;

    private ItemSlot slot;

    private static Image crossB;
    private static Image crossM;

    private static boolean[] passableCache;
    private static int cachedPos = -1;

    private static boolean targeting = false;
    public static Char lastTarget = null;

    public QuickSlotButton(int slotNum) {
        super();
        this.slotNum = slotNum;
        item(select(slotNum));

        instance[slotNum] = this;
    }

    @Override
    public void destroy() {
        super.destroy();

        reset();
    }

    public static void reset() {
        instance = new QuickSlotButton[QuickSlot.SIZE];

        lastTarget = null;
    }

    @Override
    protected void createChildren() {
        super.createChildren();

        slot = new ItemSlot() {
            @Override
            protected void onClick() {
                if (targeting) {
                    int cell = autoAim(lastTarget, select(slotNum));

                    if (cell != -1) {
                        GameScene.handleCell(cell);
                    } else {
                        //couldn't auto-aim, just target the position and hope for the best.
                        GameScene.handleCell(lastTarget.pos);
                    }
                } else {
                    Item item = select(slotNum);
                    if (item.usesTargeting)
                        useTargeting();
                    item.executeQuickslot(SpacebaseRun.hero);
                }
            }

            @Override
            protected boolean onLongClick() {
                return QuickSlotButton.this.onLongClick();
            }

            @Override
            protected void onTouchDown() {
                icon.lightness(0.7f);
            }

            @Override
            protected void onTouchUp() {
                icon.resetColor();
                updateBlasterTint();
            }

            @Override
            public void item(Item item) {
                super.item(item);
                updateBlasterTint();
            }

            private void updateBlasterTint() {
                if (item instanceof BlasterWeapon && !(item instanceof HoverPodBlaster)
                        && SpacebaseRun.hero != null && SpacebaseRun.hero.heroClass == HeroClass.SHAPESHIFTER) {
                    icon.tint(0x777777, ((BlasterWeapon) item).isHeld() ? 0f : 0.75f);
                }
            }
        };
        slot.showParams(true, false, true);
        add(slot);

        crossB = Icons.TARGET.get();
        crossB.visible = false;
        add(crossB);

        crossM = new Image();
        crossM.copy(crossB);
        crossM.hardlight(0xFF3333);
    }

    @Override
    protected void layout() {
        super.layout();

        slot.fill(this);

        crossB.x = x + (width - crossB.width) / 2;
        crossB.y = y + (height - crossB.height) / 2;
        PixelScene.align(crossB);
    }

    @Override
    protected void onClick() {
        GameScene.selectItem(this, WndContainer.Mode.QUICKSLOT, Messages.get(this, "select_item"));
    }

    @Override
    protected boolean onLongClick() {
        GameScene.selectItem(this, WndContainer.Mode.QUICKSLOT, Messages.get(this, "select_item"));
        return true;
    }

    private static Item select(int slotNum) {
        return SpacebaseRun.quickslot.getItem(slotNum);
    }

    @Override
    public void onSelect(Item item) {
        if (item != null) {
            SpacebaseRun.quickslot.setSlot(slotNum, item);
            refresh();
        }
    }

    public void item(Item item) {
        slot.item(item);
        enableSlot();
    }

    public void enable(boolean value) {
        active = value;
        if (value) {
            enableSlot();
        } else {
            slot.enable(false);
        }
    }

    private void enableSlot() {
        slot.enable(SpacebaseRun.quickslot.isNonePlaceholder(slotNum));
    }

    private void useTargeting() {

        if (lastTarget != null &&
                Actor.chars().contains(lastTarget) &&
                lastTarget.isAlive() &&
                SpacebaseRun.visible[lastTarget.pos]) {

            targeting = true;
            mark(lastTarget);
            crossB.x = x + (width - crossB.width) / 2;
            crossB.y = y + (height - crossB.height) / 2;
            crossB.visible = true;

        } else {

            lastTarget = null;
            targeting = false;

        }

    }

    public static int autoAim(Char target) {
        //will use generic projectile logic if no item is specified
        return autoAim(target, new Item());
    }

    /**
     * Attempts to find a cell near {@code target} that will guarantee a hit.
     * <p>
     * PathFinder calculations were a hotspot during profiling due to
     * allocations of a new boolean map every call. Results are now cached
     * and rebuilt only when the target position changes to reduce overhead.
     */
    private static int autoAim(Char target, Item item) {

        //first try to directly target
        if (item.throwPos(SpacebaseRun.hero, target.pos) == target.pos) {
            return target.pos;
        }

        //rebuild passable map only when target changed
        if (passableCache == null || passableCache.length != SpacebaseRun.level.length()) {
            passableCache = new boolean[SpacebaseRun.level.length()];
        }
        if (cachedPos != target.pos) {
            Arrays.fill(passableCache, true);
            PathFinder.buildDistanceMap(target.pos, passableCache, 2);
            cachedPos = target.pos;
        }

        //search nearby tiles within 2 cells for a valid throw path
        for (int i = 0; i < PathFinder.distance.length; i++) {
            if (PathFinder.distance[i] < Integer.MAX_VALUE
                    && item.throwPos(SpacebaseRun.hero, i) == target.pos)
                return i;
        }

        //couldn't find a cell, give up.
        return -1;
    }

    public static void refresh() {
        for (int i = 0; i < instance.length; i++) {
            if (instance[i] != null) {
                instance[i].item(select(i));
            }
        }
    }

    public static void target(Char target) {
        if (target != SpacebaseRun.hero) {
            lastTarget = target;

            HealthIndicator.instance.target(target);
        }
    }

    public static void aim(Char target) {
        target(target);

        if (target != null && target != SpacebaseRun.hero && target.sprite != null && target.sprite.parent != null) {
            mark(target);
        } else if (!targeting && crossM != null) {
            crossM.remove();
        }
    }

    private static void mark(Char target) {
        if (crossM != null) {
            crossM.remove();
            target.sprite.parent.add(crossM);
            crossM.point(SpacebaseTilemap.tileToWorld(target.pos));
            crossM.hardlight(0xFF3333);
            crossM.visible = true;
        }
    }

    public static void cancel() {
        if (crossM != null) {
            crossM.remove();
        }
        if (targeting) {
            if (crossB != null) {
                crossB.visible = false;
            }
            targeting = false;
        }
    }
}
