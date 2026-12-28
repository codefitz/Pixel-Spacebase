package com.wafitz.pixelspacebase.items;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Camoflage;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.ContainmentMass;
import com.wafitz.pixelspacebase.actors.mobs.HullListener;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.effects.Beam;
import com.wafitz.pixelspacebase.items.blasters.BlasterWeapon;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.CellSelector;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.ui.QuickSlotButton;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class PhaseRifle extends BlasterWeapon {
    private static final String LOAD = "LOAD";
    private static final String SHOOT = "SHOOT";

    {
        image = ItemSpriteSheet.WARDINGBLASTER;
        defaultAction = LOAD;
    }

    private void setLoaded(boolean loaded) {
        defaultAction = loaded ? SHOOT : LOAD;
        usesTargeting = loaded;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (canShoot(hero)) actions.add(defaultAction);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (!canShoot(hero) || !defaultAction.equals(action)) return;
        if (LOAD.equals(action)) {
            if (!load(hero)) {
                GLog.w(Messages.get(this, "no_battery"));
                return;
            }
            GLog.i(Messages.get(this, "loaded"));
            hero.busy();
            hero.sprite.operate(hero.pos);
        } else {
            GameScene.selectCell(new CellSelector.Listener() {
                @Override
                public void onSelect(Integer cell) {
                    shoot(hero, cell);
                }

                @Override
                public String prompt() {
                    return Messages.get(PhaseRifle.this, "prompt");
                }
            });
        }
    }

    @Override
    public void shootAt(Hero hero, int cell) {
        if (!canShoot(hero)) return;
        if (LOAD.equals(defaultAction)) execute(hero, LOAD);
        else shoot(hero, cell);
    }

    private void shoot(Hero hero, Integer cell) {
        if (!canShoot(hero)) return;
        int end = fire(hero, cell);
        if (end == -1) return;
        Char target = Actor.findChar(end);
        hero.busy();
        hero.sprite.zap(end);
        hero.sprite.parent.add(new Beam.DeathRay(hero.sprite.center(), SpacebaseTilemap.tileCenterToWorld(end)));
        Sample.INSTANCE.play(Assets.SND_RAY);
        HullListener.hearHero(hero);
        QuickSlotButton.aim(target);
        if (target instanceof Mob && ((Mob) target).hostile && !((Mob) target).ally
                && Char.hit(hero, target, true)) {
            strike((Mob) target);
        } else {
            GLog.i(Messages.get(PhaseRifle.this, "miss"));
        }
        Camoflage.dispel();
        hero.spendAndNext(1f);
    }

    boolean load(Hero hero) {
        TorchBattery battery = hero.belongings.getItem(TorchBattery.class);
        if (battery == null || !LOAD.equals(defaultAction)) return false;
        battery.detach(hero.belongings.backpack);
        setLoaded(true);
        updateQuickslot();
        hero.spend(1f);
        return true;
    }

    int fire(Hero hero, Integer cell) {
        if (cell == null || cell == hero.pos || !SHOOT.equals(defaultAction)) return -1;
        setLoaded(false);
        updateQuickslot();
        return new Ballistica(hero.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_CHARS).collisionPos;
    }

    void strike(Mob target) {
        if (target.properties().contains(Char.Property.BOSS)) {
            target.damage(target.HT / (target instanceof ContainmentMass ? 10 : 4), this);
        } else {
            target.die(this);
        }
    }

    @Override
    public String status() {
        return SHOOT.equals(defaultAction) ? "1/1" : "0/1";
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("loaded", SHOOT.equals(defaultAction));
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        setLoaded(bundle.getBoolean("loaded"));
    }

    @Override public boolean isUpgradable() { return false; }
    @Override public boolean isIdentified() { return true; }
    @Override public int cost() { return 80; }
}
