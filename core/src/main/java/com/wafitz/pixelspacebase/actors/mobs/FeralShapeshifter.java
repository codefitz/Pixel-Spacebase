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
package com.wafitz.pixelspacebase.actors.mobs;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Badges;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.Blob;
import com.wafitz.pixelspacebase.actors.blobs.ShapeshifterWarn;
import com.wafitz.pixelspacebase.actors.blobs.ToxicGas;
import com.wafitz.pixelspacebase.actors.buffs.Acid;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.LockedFloor;
import com.wafitz.pixelspacebase.effects.CellEmitter;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.effects.particles.ElmoParticle;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.equippablemodules.PortableMaker;
import com.wafitz.pixelspacebase.items.keys.MasterKeycard;
import com.wafitz.pixelspacebase.items.modules.TechModule;
import com.wafitz.pixelspacebase.items.upgrades.PsionicBlastUpgrade;
import com.wafitz.pixelspacebase.items.weapon.enhancements.Grim;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.FeralShapeshifterSprite;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.mobs.npcs.RestoredShapeshifter;
import com.wafitz.pixelspacebase.ui.BossHealthBar;
import com.wafitz.pixelspacebase.utils.BArray;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.HashSet;

public class FeralShapeshifter extends Mob {

    {
        HP = HT = 100;
        EXP = 10;
        defenseSkill = 8;
        spriteClass = FeralShapeshifterSprite.class;

        loot = new PortableMaker().identify();
        lootChance = 0.333f;

        properties.add(Property.BOSS);
        properties.add(Property.DEMONIC);
    }

    private int pumpedUp = 0;

    @Override
    public int damageRoll() {
        int min = 1;
        int max = (HP * 2 <= HT) ? 15 : 10;
        if (pumpedUp > 0) {
            pumpedUp = 0;
            PathFinder.buildDistanceMap(pos, BArray.not(Level.solid, null), 2);
            for (int i = 0; i < PathFinder.distance.length; i++) {
                if (PathFinder.distance[i] < Integer.MAX_VALUE)
                    CellEmitter.get(i).burst(ElmoParticle.FACTORY, 10);
            }
            Sample.INSTANCE.play(Assets.SND_BURNING);
            return Random.NormalIntRange(min * 3, max * 3);
        } else {
            return Random.NormalIntRange(min, max);
        }
    }

    @Override
    public int attackSkill(Char target) {
        int attack = 10;
        if (HP * 2 <= HT) attack = 15;
        if (pumpedUp > 0) attack *= 2;
        return attack;
    }

    @Override
    public int defenseSkill(Char enemy) {
        return (int) (super.defenseSkill(enemy) * ((HP * 2 <= HT) ? 1.5 : 1));
    }

    @Override
    public int drRoll() {
        return Random.NormalIntRange(0, 2);
    }

    @Override
    public boolean act() {

        if (Level.water[pos] && HP < HT) {
            sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
            if (HP * 2 == HT) {
                BossHealthBar.bleed(false);
                ((FeralShapeshifterSprite) sprite).spray(false);
            }
            HP++;
        }

        return super.act();
    }

    @Override
    protected boolean canAttack(Char enemy) {
        return (pumpedUp > 0) ? distance(enemy) <= 2 : super.canAttack(enemy);
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        if (Random.Int(3) == 0) {
            Buff.affect(enemy, Acid.class);
            enemy.sprite.burst(0x000000, 5);
        }

        if (pumpedUp > 0) {
            Camera.main.shake(3, 0.2f);
        }

        return damage;
    }

    @Override
    protected boolean doAttack(Char enemy) {
        if (pumpedUp == 1) {
            ((FeralShapeshifterSprite) sprite).pumpUp();
            PathFinder.buildDistanceMap(pos, BArray.not(Level.solid, null), 2);
            for (int i = 0; i < PathFinder.distance.length; i++) {
                if (PathFinder.distance[i] < Integer.MAX_VALUE)
                    GameScene.add(Blob.device(i, 2, ShapeshifterWarn.class));
            }
            pumpedUp++;

            spend(attackDelay());

            return true;
        } else if (pumpedUp >= 2 || Random.Int((HP * 2 <= HT) ? 2 : 5) > 0) {

            boolean visible = SpacebaseRun.visible[pos];

            if (visible) {
                if (pumpedUp >= 2) {
                    ((FeralShapeshifterSprite) sprite).pumpAttack();
                } else
                    sprite.attack(enemy.pos);
            } else {
                attack(enemy);
            }

            spend(attackDelay());

            return !visible;

        } else {

            pumpedUp++;

            ((FeralShapeshifterSprite) sprite).pumpUp();

            for (int i = 0; i < PathFinder.NEIGHBOURS9.length; i++) {
                int j = pos + PathFinder.NEIGHBOURS9[i];
                if (!Level.solid[j]) {
                    GameScene.add(Blob.device(j, 2, ShapeshifterWarn.class));
                }
            }

            if (SpacebaseRun.visible[pos]) {
                sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "!!!"));
                GLog.n(Messages.get(this, "pumpup"));
            }

            spend(attackDelay());

            return true;
        }
    }

    @Override
    public boolean attack(Char enemy) {
        boolean result = super.attack(enemy);
        pumpedUp = 0;
        return result;
    }

    @Override
    protected boolean getCloser(int target) {
        pumpedUp = 0;
        return super.getCloser(target);
    }

    @Override
    public void move(int step) {
        SpacebaseRun.level.seal();
        super.move(step);
    }

    @Override
    public void damage(int dmg, Object src) {
        boolean bleeding = (HP * 2 <= HT);
        super.damage(dmg, src);
        if ((HP * 2 <= HT) && !bleeding) {
            BossHealthBar.bleed(true);
            GLog.w(Messages.get(this, "enraged_text"));
            sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "enraged"));
            ((FeralShapeshifterSprite) sprite).spray(true);
            yell(Messages.get(this, "gluuurp"));
        }
        LockedFloor lock = SpacebaseRun.hero.buff(LockedFloor.class);
        if (lock != null) lock.addTime(dmg * 2);
    }

    @Override
    public void die(Object cause) {

        int dropCell = SpacebaseRun.hero.pos;
        for (int offset : PathFinder.NEIGHBOURS8) {
            int cell = pos + offset;
            if (Level.passable[cell] && !Level.pit[cell] && !SpacebaseRun.level.isPlasmaCell(cell)
                    && Actor.findChar(cell) == null && SpacebaseRun.level.heaps.get(cell) == null) {
                dropCell = cell;
                break;
            }
        }
        resolveBossFight(dropCell);

        SpacebaseRun.level.unseal();

        GameScene.bossSlain();
        SpacebaseRun.level.drop(new MasterKeycard(SpacebaseRun.depth), dropCell).sprite.drop(pos);

        Badges.validateBossSlain();
        com.wafitz.pixelspacebase.actors.buffs.YRescueJourney.bossVictory();
    }

    private void resolveBossFight(int dropCell) {
        destroy();

        if (sprite != null) {
            CellEmitter.center(pos).burst(Speck.factory(Speck.LIGHT), 20);
            Sample.INSTANCE.play(Assets.SND_TELEPORT);
            if (sprite instanceof FeralShapeshifterSprite) {
                ((FeralShapeshifterSprite) sprite).clearSpray();
            }
            sprite.killAndErase();
        }
        RestoredShapeshifter restored = new RestoredShapeshifter();
        restored.pos = pos;
        GameScene.add(restored);

        float lootChance = this.lootChance;
        int bonus = TechModule.getBonus(SpacebaseRun.hero, TechModule.Wealth.class);
        lootChance *= Math.pow(1.15, bonus);

        if (Random.Float() < lootChance && SpacebaseRun.hero.lvl <= maxLvl + 2) {
            Item loot = createLoot();
            if (loot != null) SpacebaseRun.level.drop(loot, dropCell).sprite.drop(pos);
        }
    }

    @Override
    public void notice() {
        super.notice();
        BossHealthBar.assignBoss(this);
        yell(Messages.get(this, "notice"));
    }

    private final String PUMPEDUP = "pumpedup";

    @Override
    public void storeInBundle(Bundle bundle) {

        super.storeInBundle(bundle);

        bundle.put(PUMPEDUP, pumpedUp);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {

        super.restoreFromBundle(bundle);

        pumpedUp = bundle.getInt(PUMPEDUP);
        if (state != SLEEPING) BossHealthBar.assignBoss(this);
        if ((HP * 2 <= HT)) BossHealthBar.bleed(true);

    }

    private static final HashSet<Class<?>> RESISTANCES = new HashSet<>();

    static {
        RESISTANCES.add(ToxicGas.class);
        RESISTANCES.add(Grim.class);
        RESISTANCES.add(PsionicBlastUpgrade.class);
    }

    @Override
    public HashSet<Class<?>> resistances() {
        return RESISTANCES;
    }
}
