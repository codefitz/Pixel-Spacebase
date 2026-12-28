package com.wafitz.pixelspacebase.items.blasters;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/** Weapons that share the shapeshifter's blaster slot. */
public abstract class BlasterWeapon extends Item {
    private static final String AC_HOLD = "HOLD";
    private static final String AC_STOW = "STOW";
    // Save the selection on the item so identical blasters remain distinguishable.
    private static final String SHAPESHIFTER_HELD = "shapeshifterHeld";
    private boolean selected;
    private boolean held;

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (hero.heroClass == HeroClass.SHAPESHIFTER && hero.belongings.backpack.contains(this)) {
            actions.add(held ? AC_STOW : AC_HOLD);
        }
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (AC_HOLD.equals(action) || AC_STOW.equals(action)) {
            if (!actions(hero).contains(action)) return;
            BlasterWeapon previous = selectedBlaster(hero);
            if (previous != null) previous.selected = previous.held = false;
            selected = true;
            held = AC_HOLD.equals(action);
            updateQuickslot();
            if (hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
            hero.spendAndNext(1f);
        }
    }

    public abstract void shootAt(Hero hero, int cell);

    public static BlasterWeapon selectedBlaster(Hero hero) {
        if (hero.heroClass == HeroClass.SHAPESHIFTER) {
            for (Item item : hero.belongings.backpack) {
                if (item instanceof BlasterWeapon && ((BlasterWeapon) item).selected) return (BlasterWeapon) item;
            }
        }
        return null;
    }

    public static void stowSelected(Hero hero) {
        BlasterWeapon blaster = selectedBlaster(hero);
        if (blaster != null) blaster.held = false;
    }

    public boolean isHeld() {
        return held;
    }

    public void toggleHold(Hero hero) {
        execute(hero, held ? AC_STOW : AC_HOLD);
    }

    protected boolean canShoot(Hero hero) {
        return hero.heroClass != HeroClass.SHAPESHIFTER || held && hero.belongings.backpack.contains(this);
    }

    @Override
    public void onDetach() {
        boolean wasHeld = held;
        selected = held = false;
        Hero hero = SpacebaseRun.hero;
        if (wasHeld && hero != null && hero.sprite instanceof HeroSprite) ((HeroSprite) hero.sprite).updateArmor();
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        if (selected) bundle.put(SHAPESHIFTER_HELD, held);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        selected = bundle.contains(SHAPESHIFTER_HELD);
        held = selected && bundle.getBoolean(SHAPESHIFTER_HELD);
    }
}
