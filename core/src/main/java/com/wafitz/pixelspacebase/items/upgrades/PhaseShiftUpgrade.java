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
package com.wafitz.pixelspacebase.items.upgrades;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Camoflage;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.effects.Speck;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;

public class PhaseShiftUpgrade extends Upgrade {

    {
        initials = 9;
    }

    @Override
    protected void doRead() {

        Sample.INSTANCE.play(Assets.SND_READ);
        Camoflage.dispel();

        teleportHero(curUser);
        setKnown();

        readAnimation();
    }

    public static void teleportHero(Hero hero) {

        int count = 10;
        int pos;
        do {
            pos = SpacebaseRun.level.randomRespawnCell();
            if (count-- <= 0) {
                break;
            }
        } while (pos == -1);

        if (pos == -1 || SpacebaseRun.bossLevel()) {

            GLog.w(Messages.get(PhaseShiftUpgrade.class, "no_tele"));

        } else {

            appear(hero, pos);
            SpacebaseRun.level.press(pos, hero);
            SpacebaseRun.observe();
            GameScene.updateFog();

            GLog.i(Messages.get(PhaseShiftUpgrade.class, "tele"));

        }
    }

    public static void appear(Char ch, int pos) {
        appear(ch, pos, false);
    }

    public static void appear(Char ch, int pos, boolean exact) {
        ch.sprite.interruptMotion();

        if (exact) ch.move(pos, true);
        else ch.move(pos);
        ch.sprite.place(pos);

        if (ch.invisible == 0) {
            ch.sprite.alpha(0);
            ch.sprite.parent.add(new AlphaTweener(ch.sprite, 1, 0.4f));
        }

        ch.sprite.emitter().start(Speck.factory(Speck.LIGHT), 0.2f, 3);
        Sample.INSTANCE.play(Assets.SND_TELEPORT);
    }

    @Override
    public int cost() {
        return isKnown() ? 30 * quantity : super.cost();
    }
}
