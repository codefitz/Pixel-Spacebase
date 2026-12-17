package com.wafitz.pixelspacebase.items.blasters;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.effects.Beam;
import com.wafitz.pixelspacebase.items.armor.HoverPod;
import com.wafitz.pixelspacebase.items.containers.BlasterHolster;
import com.wafitz.pixelspacebase.items.containers.Container;
import com.wafitz.pixelspacebase.items.weapon.melee.DM3000Launcher;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.mechanics.Ballistica;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class HoverPodBlaster extends DamageBlaster {

    private static final String AC_EQUIP = "EQUIP";
    private static final String AC_UNEQUIP = "UNEQUIP";
    private static final String EQUIPPED = "equipped";

    private boolean equipped;

    public HoverPodBlaster() {
        image = ItemSpriteSheet.LIGHTBLASTER;
        usesTargeting = false;
        identify();
    }

    public Container displayContainer(Hero hero) {
        BlasterHolster holster = hero.belongings.getItem(BlasterHolster.class);
        return holster != null ? holster : hero.belongings.backpack;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = new ArrayList<>();
        if (HoverPod.equippedBlaster(hero) == this) {
            actions.add(equipped ? AC_UNEQUIP : AC_EQUIP);
            if (equipped) actions.add(AC_SHOOT);
        }
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        if (!actions(hero).contains(action)) return;
        if (AC_SHOOT.equals(action)) {
            super.execute(hero, action);
        } else {
            equipped = AC_EQUIP.equals(action);
            usesTargeting = equipped;
            updateQuickslot();
            hero.spendAndNext(1f);
        }
    }

    @Override
    public void executeQuickslot(Hero hero) {
        execute(hero, equipped ? AC_SHOOT : AC_EQUIP);
    }

    @Override
    public boolean isEquipped(Hero hero) {
        return equipped && HoverPod.equippedBlaster(hero) == this;
    }

    @Override
    protected boolean canShoot(Hero hero) {
        return isEquipped(hero);
    }

    @Override
    public int min(int lvl) {
        return 2 + lvl;
    }

    @Override
    public int max(int lvl) {
        return 7 + 3 * lvl;
    }

    @Override
    public int cost() {
        return 0;
    }

    @Override
    public String info() {
        return desc() + "\n\n" + statsDesc();
    }

    @Override
    protected int zapDistance(Ballistica bolt) {
        // Solid obstacles stop the ordinary bolt one cell before the impact.
        if (bolt.dist + 1 < bolt.path.size() && !Level.losBlocking[bolt.collisionPos]
                && (bolt.dist == 0 || Actor.findChar(bolt.collisionPos) == null)) {
            int terrain = SpacebaseRun.level.map[bolt.path.get(bolt.dist + 1)];
            if (terrain == Terrain.BARRICADE || terrain == Terrain.BOOKSHELF) return bolt.dist + 1;
        }
        return bolt.dist;
    }

    @Override
    protected void fx(Ballistica bolt, Callback callback) {
        int cell = bolt.path.get(zapDistance(bolt));
        Beam ray = new Beam.LightRay(curUser.sprite.center(), SpacebaseTilemap.tileCenterToWorld(cell));
        ray.lightness(1f);
        curUser.sprite.parent.add(ray);
        callback.call();
    }

    @Override
    protected void onZap(Ballistica bolt) {
        int cell = bolt.path.get(zapDistance(bolt));
        Char target = Actor.findChar(cell);
        if (target != null) {
            processSoulMark(target, chargesPerCast());
            target.damage(damageRoll(), this);
        } else {
            int terrain = SpacebaseRun.level.map[cell];
            if (terrain == Terrain.BARRICADE || terrain == Terrain.BOOKSHELF) {
                SpacebaseRun.level.destroy(cell);
                GameScene.updateMap(cell);
                SpacebaseRun.observe();
            }
        }
    }

    @Override
    public void onHit(DM3000Launcher launcher, Char attacker, Char defender, int damage) {
        // The pod blaster cannot be installed in the DM3000 launcher.
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(EQUIPPED, equipped);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        equipped = bundle.getBoolean(EQUIPPED);
        usesTargeting = equipped;
    }
}
