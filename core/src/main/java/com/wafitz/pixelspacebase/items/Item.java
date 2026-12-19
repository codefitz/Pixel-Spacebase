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
package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Combo;
import com.wafitz.pixelspacebase.actors.buffs.Shapeshifted;
import com.wafitz.pixelspacebase.actors.buffs.Targeted;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.weapon.Weapon;
import com.wafitz.pixelspacebase.items.weapon.missiles.HunterDisc;
import com.wafitz.pixelspacebase.items.weapon.missiles.MissileWeapon;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.CellSelector;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.sprites.MissileSprite;
import com.wafitz.pixelspacebase.ui.QuickSlotButton;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Item implements Bundlable {

    private static final String TXT_TO_STRING_LVL = "%s %+d";
    private static final String TXT_TO_STRING_X = "%s x%d";

    private static final float TIME_TO_THROW = 1.0f;
    protected static final float TIME_TO_PICK_UP = 1.0f;
    private static final float TIME_TO_DROP = 0.5f;

    private static final String AC_DROP = "DROP";
    protected static final String AC_THROW = "THROW";
    protected static final String AC_SHIFT = "SHIFT";

    public String defaultAction;
    public boolean usesTargeting;

    protected String name = Messages.get(this, "name");
    public int image = 0;

    public boolean stackable = false;
    protected int quantity = 1;

    private int level = 0;
    private boolean takenByY;

    public boolean levelKnown = false;

    public boolean malfunctioning;
    public boolean malfunctioningKnown;

    // Unique items persist through revival
    public boolean unique = false;

    // whether an item can be included in heroes remains
    public boolean bones = false;

    private static Comparator<Item> itemComparator = new Comparator<Item>() {
        @Override
        public int compare(Item lhs, Item rhs) {
            return Generator.Category.order(lhs) - Generator.Category.order(rhs);
        }
    };

    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = new ArrayList<>();
        actions.add(AC_DROP);
        actions.add(AC_THROW);
        if (hero.heroClass == HeroClass.SHAPESHIFTER && !isEquipped(hero)) {
            actions.add(AC_SHIFT);
        }
        return actions;
    }

    public int rescueLootJourney;
    public int rescueLootId;

    public boolean canQuickslot(Hero hero) {
        return defaultAction != null || hero.heroClass == HeroClass.SHAPESHIFTER && canBeThrown(hero);
    }

    public boolean doPickUp(Hero hero) {
        if (collect(hero.belongings.backpack)) {
            com.wafitz.pixelspacebase.actors.buffs.YRescueJourney journey = hero.buff(
                    com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.class);
            if (journey != null) journey.recordArenaLoot(this);

            if (canQuickslot(hero)) {
                SpacebaseRun.quickslot.assignPickup(this, hero.belongings.backpack, PixelSpacebase.quickSlots());
            }
            GameScene.pickUp(this);
            Sample.INSTANCE.play(Assets.SND_ITEM);
            hero.spendAndNext(TIME_TO_PICK_UP);
            if (takenByY) {
                takenByY = false;
                GLog.n(Messages.get(Hero.class, "weapon_returned", name()));
            }
            return true;

        } else {
            return false;
        }
    }

    public void doDrop(Hero hero) {
        hero.spendAndNext(TIME_TO_DROP);
        SpacebaseRun.level.drop(detachAll(hero.belongings.backpack), hero.pos).sprite.drop(hero.pos);
    }

    //resets an item's properties, to ensure consistency between runs
    public void reset() {
        //resets the name incase the language has changed.
        name = Messages.get(this, "name");
    }

    public void doThrow(Hero hero) {
        GameScene.selectCell(thrower);
    }

    public void execute(Hero hero, String action) {

        curUser = hero;
        curItem = this;

        Combo combo = hero.buff(Combo.class);
        if (combo != null) combo.detach();

        if (action.equals(AC_DROP)) {

            doDrop(hero);

        } else if (action.equals(AC_THROW)) {

            doThrow(hero);

        } else if (action.equals(AC_SHIFT)) {

            doShapeshift(hero);

        }
    }

    public void execute(Hero hero) {
        String action = shapeshifterThrowsByDefault(hero) ? AC_THROW : defaultAction;
        if (hero.heroClass == HeroClass.SHAPESHIFTER && (action == null || !actions(hero).contains(action))) {
            action = AC_THROW;
        }
        execute(hero, action);
    }

    public boolean canBeThrown(Hero hero) {
        return actions(hero).contains(AC_THROW);
    }

    public void executeQuickslot(Hero hero) {
        if (hero.heroClass != HeroClass.SHAPESHIFTER) {
            execute(hero);
            return;
        }
        // Refresh dynamic cache/ability actions before deciding what the slot does.
        ArrayList<String> available = actions(hero);
        boolean specialAction = defaultAction != null && !AC_THROW.equals(defaultAction);
        if (specialAction) {
            if (available.contains(defaultAction)) execute(hero, defaultAction);
            else if (this instanceof EquipableItem && available.contains("EQUIP")) execute(hero, "EQUIP");
        } else if (this instanceof EquipableItem && !(this instanceof Weapon)) {
            if (available.contains("EQUIP")) execute(hero, "EQUIP");
        } else if (available.contains(AC_THROW)) {
            execute(hero, AC_THROW);
        }
    }

    protected boolean shapeshifterThrowsByDefault(Hero hero) {
        return false;
    }

    protected void onThrow(int cell) {
        Char enemy = Actor.findChar(cell);
        if (curUser.heroClass == HeroClass.SHAPESHIFTER && !(this instanceof Blaster)
                && enemy != null && enemy != curUser) {
            if (Char.hit(curUser, enemy, false)) {
                int damage = shapeshifterThrowDamage();
                damage = Math.max(damage - enemy.drRoll(), 0);

                Sample.INSTANCE.play(Assets.SND_HIT, 1, 1, Random.Float(0.8f, 1.25f));
                enemy.damage(damage, this);
                enemy.sprite.bloodBurstA(curUser.sprite.center(), damage);
                enemy.sprite.flash();
                enemy.sprite.showStatus(CharSprite.NEGATIVE, "%d", damage);
                Buff.detach(curUser, Shapeshifted.class);
            } else {
                enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
            }
            return;
        }

        Heap heap = SpacebaseRun.level.drop(this, cell);
        if (!heap.isEmpty()) {
            heap.sprite.drop(cell);
        }
    }

    private int shapeshifterThrowDamage() {
        if (this instanceof Weapon) {
            return ((Weapon) this).damageRoll(curUser);
        }

        int strengthBonus = Math.max(0, curUser.STR() - 10);
        return Random.NormalIntRange(1, 3 + strengthBonus);
    }

    private void doShapeshift(Hero hero) {
        Buff.detach(hero, Shapeshifted.class);

        Item item = detach(hero.belongings.backpack);
        if (item == null) {
            return;
        }

        SpacebaseRun.level.drop(item, hero.pos).sprite.drop(hero.pos);
        hero.spendAndNext(TIME_TO_PICK_UP);
        Buff.affect(hero, Shapeshifted.class).setItemImage(item.image());
        GLog.i(Messages.get(Item.class, "shapeshift", item.name()));
    }

    public boolean collect(Container container) {

        ArrayList<Item> items = container.items;

        if (items.contains(this)) {
            return true;
        }

        for (Item item : items) {
            if (item instanceof Container && ((Container) item).grab(this)) {
                return collect((Container) item);
            }
        }

        if (stackable) {
            for (Item item : items) {
                if (isSimilar(item)) {
                    item.quantity += quantity;
                    item.updateQuickslot();
                    return true;
                }
            }
        }

        if (items.size() < container.size) {

            if (SpacebaseRun.hero != null && SpacebaseRun.hero.isAlive()) {
                Badges.validateItemLevelAquired(this);
            }

            items.add(this);
            if (stackable || this instanceof HunterDisc) SpacebaseRun.quickslot.replaceSimilar(this);
            updateQuickslot();
            Collections.sort(items, itemComparator);
            return true;

        } else {

            GLog.n(Messages.get(Item.class, "pack_full", name()));
            return false;

        }
    }

    public boolean collect() {
        return collect(SpacebaseRun.hero.belongings.backpack);
    }

    public boolean goesInOrdnanceKit() {
        return false;
    }

    public boolean goesInUtilityKit() {
        return false;
    }

    public boolean goesInPlasmidKit() {
        return false;
    }

    public final Item detach(Container container) {

        if (quantity <= 0) {

            return null;

        } else if (quantity == 1) {

            if (stackable || this instanceof HunterDisc) {
                SpacebaseRun.quickslot.convertToPlaceholder(this);
            }

            return detachAll(container);

        } else {

            quantity--;
            updateQuickslot();

            try {

                //pssh, who needs copy constructors?
                Item detached = getClass().newInstance();
                Bundle copy = new Bundle();
                this.storeInBundle(copy);
                detached.restoreFromBundle(copy);
                detached.quantity(1);

                detached.onDetach();
                return detached;
            } catch (Exception e) {
                PixelSpacebase.reportException(e);
                return null;
            }
        }
    }

    public final Item detachAll(Container container) {
        SpacebaseRun.quickslot.clearItem(this);
        updateQuickslot();

        for (Item item : container.items) {
            if (item == this) {
                container.items.remove(this);
                item.onDetach();
                return this;
            } else if (item instanceof Container) {
                Container bag = (Container) item;
                if (bag.contains(this)) {
                    return detachAll(bag);
                }
            }
        }

        return this;
    }

    public boolean isSimilar(Item item) {
        return getClass() == item.getClass();
    }

    protected void onDetach() {
    }

    public int level() {
        return level;
    }

    public void level(int value) {
        level = value;

        updateQuickslot();
    }

    public Item upgrade() {

        malfunctioning = false;
        this.level++;

        updateQuickslot();

        return this;
    }

    final public Item upgrade(int n) {
        for (int i = 0; i < n; i++) {
            upgrade();
        }

        return this;
    }

    public Item degrade() {

        this.level--;

        return this;
    }

    final public Item degrade(int n) {
        for (int i = 0; i < n; i++) {
            degrade();
        }

        return this;
    }

    public int visiblyUpgraded() {
        return levelKnown ? level : 0;
    }

    public boolean visiblyMalfunctioning() {
        return malfunctioning && malfunctioningKnown;
    }

    public boolean isUpgradable() {
        return true;
    }

    public boolean isIdentified() {
        return levelKnown && malfunctioningKnown;
    }

    public boolean isEquipped(Hero hero) {
        return false;
    }

    public Item identify() {

        levelKnown = true;
        malfunctioningKnown = true;

        return this;
    }

    public static void evoke(Hero hero) {
        hero.sprite.emitter().burst(Speck.factory(Speck.EVOKE), 5);
    }

    @Override
    public String toString() {

        String name = name();

        if (visiblyUpgraded() != 0)
            name = Messages.format(TXT_TO_STRING_LVL, name, visiblyUpgraded());

        if (quantity > 1)
            name = Messages.format(TXT_TO_STRING_X, name, quantity);

        return name;

    }

    public String name() {
        return name;
    }

    public final String trueName() {
        return name;
    }

    public int image() {
        return image;
    }

    public ItemSprite.Glowing glowing() {
        return null;
    }

    public Emitter emitter() {
        return null;
    }

    public String info() {
        return desc();
    }

    public String desc() {
        return Messages.get(this, "desc");
    }

    public int quantity() {
        return quantity;
    }

    public Item quantity(int value) {
        quantity = value;
        return this;
    }

    public int cost() {
        return 0;
    }

    public int resaleValue() {
        return cost();
    }

    public static Item virtual(Class<? extends Item> cl) {
        try {

            Item item = cl.newInstance();
            item.quantity = 0;
            return item;

        } catch (Exception e) {
            PixelSpacebase.reportException(e);
            return null;
        }
    }

    public Item random() {
        return this;
    }

    public String status() {
        return quantity != 1 ? Integer.toString(quantity) : null;
    }

    public void updateQuickslot() {
        QuickSlotButton.refresh();
    }

    private static final String QUANTITY = "quantity";
    private static final String LEVEL = "level";
    private static final String LEVEL_KNOWN = "levelKnown";
    private static final String MALFUNCTIONING = "malfunctioning";
    private static final String MALFUNCTIONING_KNOWN = "malfunctioningKnown";
    private static final String TAKEN_BY_Y = "takenByY";
    private static final String OLDSLOT = "quickslot";
    private static final String QUICKSLOT = "quickslotpos";

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put(QUANTITY, quantity);
        bundle.put(LEVEL, level);
        bundle.put(LEVEL_KNOWN, levelKnown);
        bundle.put(MALFUNCTIONING, malfunctioning);
        bundle.put(MALFUNCTIONING_KNOWN, malfunctioningKnown);
        bundle.put(TAKEN_BY_Y, takenByY);
        if (rescueLootJourney > 0) {
            bundle.put("rescueLootJourney", rescueLootJourney);
            bundle.put("rescueLootId", rescueLootId);
        }
        if (SpacebaseRun.quickslot.contains(this)) {
            bundle.put(QUICKSLOT, SpacebaseRun.quickslot.getSlot(this));
        }
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        quantity = bundle.getInt(QUANTITY);
        levelKnown = bundle.getBoolean(LEVEL_KNOWN);
        malfunctioningKnown = bundle.getBoolean(MALFUNCTIONING_KNOWN);

        int level = bundle.getInt(LEVEL);
        if (level > 0) {
            upgrade(level);
        } else if (level < 0) {
            degrade(-level);
        }

        malfunctioning = bundle.getBoolean(MALFUNCTIONING);
        takenByY = bundle.getBoolean(TAKEN_BY_Y);
        rescueLootJourney = bundle.getInt("rescueLootJourney");
        rescueLootId = bundle.getInt("rescueLootId");

        //only want to populate slot on first load.
        if (SpacebaseRun.hero == null) {
            //support for pre-0.2.3 saves and rankings
            if (bundle.contains(OLDSLOT)) {
                SpacebaseRun.quickslot.setSlot(0, this);
            } else if (bundle.contains(QUICKSLOT)) {
                SpacebaseRun.quickslot.setSlot(bundle.getInt(QUICKSLOT), this);
            }
        }
    }

    public void markTakenByY() {
        takenByY = true;
    }

    public int throwPos(Hero user, int dst) {
        return new Ballistica(user.pos, dst, Ballistica.PROJECTILE).collisionPos;
    }

    public void cast(final Hero user, int dst) {

        final int cell = throwPos(user, dst);
        user.sprite.zap(cell);
        user.busy();

        Sample.INSTANCE.play(Assets.SND_MISS, 0.6f, 0.6f, 1.5f);

        Char enemy = Actor.findChar(cell);
        QuickSlotButton.aim(enemy);

        // FIXME!!!
        float delay = TIME_TO_THROW;
        if (this instanceof MissileWeapon) {
            delay *= ((MissileWeapon) this).speedFactor(user);
            if (enemy != null) {
                Targeted mark = user.buff(Targeted.class);
                if (mark != null) {
                    if (mark.object == enemy.id()) {
                        delay *= 0.5f;
                    }
                    user.remove(mark);
                }
            }
        }
        final float finalDelay = delay;

        ((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
                reset(user.pos, cell, this, new Callback() {
                    @Override
                    public void call() {
                        Item.this.detach(user.belongings.backpack).onThrow(cell);
                        user.spendAndNext(finalDelay);
                    }
                });
    }

    protected static Hero curUser = null;
    protected static Item curItem = null;
    private static CellSelector.Listener thrower = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer target) {
            if (target != null) {
                curItem.cast(curUser, target);
            }
        }

        @Override
        public String prompt() {
            return Messages.get(Item.class, "prompt");
        }
    };
}
