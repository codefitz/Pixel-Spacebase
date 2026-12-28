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
package com.wafitz.pixelspacebase.actors.blobs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.Burning;
import com.wafitz.pixelspacebase.effects.BlobEmitter;
import com.wafitz.pixelspacebase.effects.particles.FlameParticle;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.mines.Mine;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.ui.EvaLockerTile;

public class Fire extends Blob {

    @Override
    protected void evolve() {

        boolean[] flamable = Level.flamable;
        int cell;
        int fire;

        boolean observe = false;

        for (int i = area.left - 1; i <= area.right; i++) {
            for (int j = area.top - 1; j <= area.bottom; j++) {
                cell = i + j * SpacebaseRun.level.width();
                if (cur[cell] > 0) {

                    burn(cell);

                    fire = cur[cell] - 1;
                    if (fire <= 0 && flamable[cell]) {

                        SpacebaseRun.level.destroy(cell);

                        observe = true;
                        GameScene.updateMap(cell);

                    }

                } else {

                    if (flamable[cell]
                            && (cur[cell - 1] > 0
                            || cur[cell + 1] > 0
                            || cur[cell - SpacebaseRun.level.width()] > 0
                            || cur[cell + SpacebaseRun.level.width()] > 0)) {
                        fire = 4;
                        burn(cell);
                        area.union(i, j);
                    } else {
                        fire = 0;
                    }

                }

                volume += (off[cell] = fire);
            }
        }

        if (observe) {
            SpacebaseRun.observe();
        }
    }

    private void burn(int pos) {
        EvaLockerTile.breach(pos, false);
        Char ch = Actor.findChar(pos);
        if (ch != null) {
            Buff.affect(ch, Burning.class).reignite(ch);
        }

        Heap heap = SpacebaseRun.level.heaps.get(pos);
        if (heap != null) {
            heap.burn();
        }

        Mine mine = SpacebaseRun.level.mines.get(pos);
        if (mine != null) {
            mine.wither();
        }
    }

    @Override
    public void use(BlobEmitter emitter) {
        super.use(emitter);
        emitter.start(FlameParticle.FACTORY, 0.03f, 0);
    }

    @Override
    public String tileDesc() {
        return Messages.get(this, "desc");
    }
}
