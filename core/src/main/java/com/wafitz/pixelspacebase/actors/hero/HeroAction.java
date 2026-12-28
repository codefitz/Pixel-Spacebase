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
package com.wafitz.pixelspacebase.actors.hero;

import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.mobs.Drone;
import com.wafitz.pixelspacebase.actors.mobs.npcs.NPC;

public class HeroAction {

    public int dst;

    public static class Move extends HeroAction {
        public final boolean press;

        public Move(int dst, boolean press) {
            this.press = press;
            this.dst = dst;
        }
    }

    public static class PickUp extends HeroAction {
        public PickUp(int dst) {
            this.dst = dst;
        }
    }

    public static class OpenChest extends HeroAction {
        public OpenChest(int dst) {
            this.dst = dst;
        }
    }

    public static class WorkshopMake extends HeroAction {
        public WorkshopMake(int dst) {
            this.dst = dst;
        }
    }

    public static class Interact extends HeroAction {
        public NPC npc;

        public Interact(NPC npc) {
            this.npc = npc;
        }
    }

    public static class SwapDrone extends HeroAction {
        public final Drone drone;

        public SwapDrone(Drone drone) {
            this.drone = drone;
        }
    }

    public static class Unlock extends HeroAction {
        public Unlock(int door) {
            this.dst = door;
        }
    }

    public static class Descend extends HeroAction {
        public Descend(int stairs) {
            this.dst = stairs;
        }
    }

    public static class Ascend extends HeroAction {
        public Ascend(int stairs) {
            this.dst = stairs;
        }
    }

    public static class Make extends HeroAction {
        public Make(int pot) {
            this.dst = pot;
        }
    }

    public static class Operate extends HeroAction {
        public Operate(int target) {
            this.dst = target;
        }
    }

    public static class Attack extends HeroAction {
        public Char target;

        public Attack(Char target) {
            this.target = target;
        }
    }
}
