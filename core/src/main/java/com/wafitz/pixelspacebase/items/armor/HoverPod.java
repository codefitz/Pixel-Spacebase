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
package com.wafitz.pixelspacebase.items.armor;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.Plasma;
import com.wafitz.pixelspacebase.actors.buffs.Light;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.hero.HeroClass;
import com.wafitz.pixelspacebase.items.Bomb;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.blasters.HoverPodBlaster;
import com.wafitz.pixelspacebase.levels.vents.LightningVent;
import com.wafitz.pixelspacebase.levels.vents.Vent;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.mines.Mine;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class HoverPod extends Armor {

    private static final int BASE_INTEGRITY = 15;
    private static final String INTEGRITY = "integrity";
    private static final String REINFORCEMENTS = "reinforcements";
    private static final String TORCH_ON = "torchOn";
    private static final String BLASTER = "blaster";
    private static final String AC_REPAIR_PARTS = "REPAIR_PARTS";
    private static final int PARTS_PER_POINT = 5;
    private static final String AC_TORCH_ON = "TORCH_ON";
    private static final String AC_TORCH_OFF = "TORCH_OFF";
    private static final float TIME_TO_SWITCH = 1f;

    private int integrity = BASE_INTEGRITY;
    private int reinforcements;
    private boolean torchOn;
    private HoverPodBlaster blaster = new HoverPodBlaster();

    {
        image = ItemSpriteSheet.HOVERPOD;
    }

    public HoverPod() {
        super(4);
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(INTEGRITY, integrity);
        bundle.put(REINFORCEMENTS, reinforcements);
        bundle.put(TORCH_ON, torchOn);
        bundle.put(BLASTER, blaster);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        reinforcements = Math.max(0, bundle.getInt(REINFORCEMENTS));
        integrity = bundle.contains(INTEGRITY)
                ? Math.max(0, Math.min(bundle.getInt(INTEGRITY), maxIntegrity()))
                : maxIntegrity();
        torchOn = bundle.getBoolean(TORCH_ON);
        if (bundle.contains(BLASTER)) blaster = (HoverPodBlaster) bundle.get(BLASTER);
    }

    @Override
    public void reset() {
        super.reset();
        reinforcements = 0;
        integrity = BASE_INTEGRITY;
        torchOn = false;
        blaster.reset();
    }

    @Override
    public String toggleAction(Hero hero) {
        if (!isEquipped(hero) || integrity <= 0) return null;
        return torchOn ? AC_TORCH_OFF : AC_TORCH_ON;
    }

    public String partsRepairAction() {
        return integrity > 0 && integrity < maxIntegrity() ? AC_REPAIR_PARTS : null;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        String toggle = toggleAction(hero);
        if (toggle != null) actions.add(toggle);
        String repair = partsRepairAction();
        if (repair != null) actions.add(repair);
        return actions;
    }

    @Override
    public void execute(Hero hero) {
        if (isEquipped(hero)) execute(hero, torchOn ? AC_TORCH_OFF : AC_TORCH_ON);
        else if (hero.heroClass == HeroClass.SHAPESHIFTER) super.execute(hero);
        else execute(hero, AC_EQUIP);
    }

    @Override
    public void executeQuickslot(Hero hero) {
        if (isEquipped(hero)) execute(hero);
        else super.executeQuickslot(hero);
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (AC_REPAIR_PARTS.equals(action)) offerPartsRepair(hero);
        if (isEquipped(hero) && integrity > 0
                && (AC_TORCH_ON.equals(action) || AC_TORCH_OFF.equals(action))) {
            torchOn = AC_TORCH_ON.equals(action);
            refreshSight(hero);
            GLog.i(Messages.get(this, torchOn ? "torch_started" : "torch_stopped"));
            hero.sprite.operate(hero.pos);
            hero.spendAndNext(TIME_TO_SWITCH);
            updateQuickslot();
        }
    }

    @Override
    public void activate(Char ch) {
        super.activate(ch);
        if (ch instanceof Hero) {
            blaster.charge(ch);
            refreshSight((Hero) ch);
        }
    }

    @Override
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        if (!super.doUnequip(hero, collect, single)) return false;
        onRemoved(hero);
        return true;
    }

    @Override
    public void forceUnequip(Hero hero) {
        super.forceUnequip(hero);
        onRemoved(hero);
    }

    public void onRemoved(Hero hero) {
        torchOn = false;
        blaster.stopCharging();
        SpacebaseRun.quickslot.clearItem(blaster);
        blaster.updateQuickslot();
        refreshSight(hero);
    }

    private static void refreshSight(Hero hero) {
        if (SpacebaseRun.level == null || hero != SpacebaseRun.hero) return;
        hero.viewDistance = SpacebaseRun.heroViewDistance();
        SpacebaseRun.observe(Math.max(hero.viewDistance, Light.DISTANCE) + 1);
    }

    public int integrity() {
        return integrity;
    }

    public int maxIntegrity() {
        return BASE_INTEGRITY + reinforcements;
    }

    public boolean repair() {
        return repair(maxIntegrity()) > 0;
    }

    public int repair(int amount) {
        int restored = integrity <= 0 ? 0 : Math.min(amount, maxIntegrity() - integrity);
        if (restored <= 0) return 0;
        integrity += restored;
        updateQuickslot();
        return restored;
    }

    private void offerPartsRepair(Hero hero) {
        if (!isEquipped(hero) && !hero.belongings.backpack.contains(this)) return;
        int points = affordableRepair();
        if (points == 0) {
            GLog.w(Messages.get(this, "repair_no_parts", PARTS_PER_POINT));
            return;
        }
        GameScene.show(new WndOptions(name(), Messages.get(this, "repair_offer", points, points * PARTS_PER_POINT),
                Messages.get(this, "ac_repair_parts"), Messages.get(this, "repair_cancel")) {
            @Override
            protected void onSelect(int index) {
                if (index != 0 || !isEquipped(hero) && !hero.belongings.backpack.contains(HoverPod.this)) return;
                int repaired = repairWithParts(points);
                if (repaired > 0) {
                    GLog.p(Messages.get(HoverPod.this, "repair_done", repaired, repaired * PARTS_PER_POINT));
                    hero.spendAndNext(1f);
                }
            }
        });
    }

    private int affordableRepair() {
        return Math.min(maxIntegrity() - integrity, SpacebaseRun.parts / PARTS_PER_POINT);
    }

    int repairWithParts(int limit) {
        int restored = repair(Math.min(limit, affordableRepair()));
        SpacebaseRun.parts -= restored * PARTS_PER_POINT;
        return restored;
    }

    @Override
    public Item upgrade(boolean inscribe) {
        super.upgrade(inscribe);
        reinforcements++;
        repair(1);
        return this;
    }

    public void reinforce() {
        reinforcements++;
        integrity = maxIntegrity();
        updateQuickslot();
    }

    public void absorbHit(Hero hero, Object source) {
        if (!isEquipped(hero) || integrity <= 0) return;
        int loss = 1;
        if (source instanceof Char) {
            Char attacker = (Char) source;
            if (attacker.properties().contains(Char.Property.BOSS)) loss = 3;
            else if (attacker.properties().contains(Char.Property.MINIBOSS)) loss = 2;
        }
        integrity = Math.max(0, integrity - loss);
        updateQuickslot();
        if (integrity > 0) {
            if (hero.sprite != null) hero.sprite.showStatus(CharSprite.WARNING, "%d/%d", integrity, maxIntegrity());
        } else {
            GLog.w(Messages.get(this, "destroyed"));
            forceUnequip(hero);
            new Bomb().explode(hero.pos, hero);
        }
    }

    @Override
    public String status() {
        return Integer.toString(integrity);
    }

    @Override
    public String info() {
        return super.info() + "\n\n" + Messages.get(this, "integrity", integrity, maxIntegrity())
                + "\n" + Messages.get(this, torchOn ? "torch_status_on" : "torch_status_off");
    }

    public static HoverPod equipped(Hero hero) {
        return hero != null && hero.belongings.armor instanceof HoverPod
                ? (HoverPod) hero.belongings.armor : null;
    }

    public static boolean torchActive(Hero hero) {
        HoverPod pod = equipped(hero);
        return pod != null && pod.integrity > 0 && pod.torchOn;
    }

    public static HoverPodBlaster equippedBlaster(Hero hero) {
        HoverPod pod = equipped(hero);
        return pod != null && pod.integrity > 0 ? pod.blaster : null;
    }

    public static boolean blocksImpact(Object source) {
        return source instanceof Char || source instanceof Item || source instanceof Vent
                || source instanceof Plasma
                || source instanceof Mine || source == LightningVent.LIGHTNING;
    }

}
