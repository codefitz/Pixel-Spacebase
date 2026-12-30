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
package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.blobs.ToxicGas;
import com.wafitz.pixelspacebase.actors.blobs.VenomGas;
import com.wafitz.pixelspacebase.actors.buffs.Burning;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.sprites.CloneSprite;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.HashSet;

public class WeakClone extends NPC {

    {
        spriteClass = CloneSprite.class;

        state = HUNTING;
    }

    public int tier;

    private int attack;
    private int damage;

    private static final String TIER = "tier";
    private static final String ATTACK = "attack";
    private static final String DAMAGE = "damage";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(TIER, tier);
        bundle.put(ATTACK, attack);
        bundle.put(DAMAGE, damage);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        tier = bundle.getInt(TIER);
        attack = bundle.getInt(ATTACK);
        damage = bundle.getInt(DAMAGE);
    }

    public void duplicate(Hero hero) {
        tier = HeroSprite.armorRow(hero);
        attack = hero.attackSkill(hero);
        damage = hero.damageRoll();
    }

    @Override
    public int attackSkill(Char target) {
        return attack;
    }

    @Override
    public int damageRoll() {
        return damage;
    }

    @Override
    public int attackProc(Char enemy, int damage) {
        int dmg = super.attackProc(enemy, damage);

        destroy();
        sprite.die();

        return dmg;
    }

    protected Char chooseEnemy() {

        if (enemy == null || !enemy.isAlive()) {
            HashSet<Mob> enemies = new HashSet<>();
            for (Mob mob : SpacebaseRun.level.mobs) {
                if (mob.hostile && Level.fieldOfView[mob.pos]) {
                    enemies.add(mob);
                }
            }

            enemy = enemies.size() > 0 ? Random.element(enemies) : null;
        }

        return enemy;
    }

    @Override
    public CharSprite sprite() {
        CharSprite s = super.sprite();
        if (s instanceof CloneSprite) ((CloneSprite) s).updateArmor(tier);
        return s;
    }

    @Override
    public boolean interact() {

        int curPos = pos;

        moveSprite(pos, SpacebaseRun.hero.pos);
        move(SpacebaseRun.hero.pos);

        SpacebaseRun.hero.sprite.move(SpacebaseRun.hero.pos, curPos);
        SpacebaseRun.hero.move(curPos);

        SpacebaseRun.hero.spend(1 / SpacebaseRun.hero.speed());
        SpacebaseRun.hero.busy();

        return true;
    }

    private static final HashSet<Class<?>> IMMUNITIES = new HashSet<>();

    static {
        IMMUNITIES.add(ToxicGas.class);
        IMMUNITIES.add(VenomGas.class);
        IMMUNITIES.add(Burning.class);
    }

    @Override
    public HashSet<Class<?>> immunities() {
        return IMMUNITIES;
    }
}
