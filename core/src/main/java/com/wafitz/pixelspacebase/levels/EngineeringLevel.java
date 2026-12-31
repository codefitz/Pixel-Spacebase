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
package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Leonard;
import com.wafitz.pixelspacebase.effects.particles.SparkParticle;
import com.wafitz.pixelspacebase.levels.Room.Type;
import com.wafitz.pixelspacebase.levels.painters.Painter;
import com.wafitz.pixelspacebase.levels.vents.ConfusionVent;
import com.wafitz.pixelspacebase.levels.vents.ExplosiveVent;
import com.wafitz.pixelspacebase.levels.vents.FireVent;
import com.wafitz.pixelspacebase.levels.vents.FlashingVent;
import com.wafitz.pixelspacebase.levels.vents.FlockVent;
import com.wafitz.pixelspacebase.levels.vents.FrostVent;
import com.wafitz.pixelspacebase.levels.vents.GrippingVent;
import com.wafitz.pixelspacebase.levels.vents.GuardianVent;
import com.wafitz.pixelspacebase.levels.vents.LightningVent;
import com.wafitz.pixelspacebase.levels.vents.OozeVent;
import com.wafitz.pixelspacebase.levels.vents.ParalyticVent;
import com.wafitz.pixelspacebase.levels.vents.PitfallVent;
import com.wafitz.pixelspacebase.levels.vents.PoisonVent;
import com.wafitz.pixelspacebase.levels.vents.RockfallVent;
import com.wafitz.pixelspacebase.levels.vents.SpearVent;
import com.wafitz.pixelspacebase.levels.vents.SummoningVent;
import com.wafitz.pixelspacebase.levels.vents.TeleportationVent;
import com.wafitz.pixelspacebase.levels.vents.VenomVent;
import com.wafitz.pixelspacebase.levels.vents.WarpingVent;
import com.wafitz.pixelspacebase.messages.Messages;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class EngineeringLevel extends RegularLevel {

    {
        color1 = 0x534f3e;
        color2 = 0xb9d661;

        viewDistance = 6;
    }

    @Override
    public String tilesTex() {
        return Assets.TILES_ENGINEERING;
    }

    @Override
    public String waterTex() {
        return Assets.WATER_ENGINEERING;
    }

    protected boolean[] water() {
        boolean[] water = new boolean[length()];
        if (rooms == null) return water;

        ArrayList<Room> unplaced = new ArrayList<>();
        int placed = 0;
        for (Room room : rooms) {
            if (!isWaterFeatureRoom(room)) continue;
            boolean wantFeature = feeling == Feeling.WATER ? Random.Int(5) != 0 : Random.Int(100) < 45;
            if (wantFeature) {
                if (addWaterFeature(water, room)) placed++;
            } else {
                unplaced.add(room);
            }
        }

        if (placed == 0) {
            while (!unplaced.isEmpty()) {
                Room room = unplaced.remove(Random.Int(unplaced.size()));
                if (addWaterFeature(water, room)) break;
            }
        }

        return water;
    }

    private boolean isWaterFeatureRoom(Room room) {
        if (room == null || room.type != Type.STANDARD) return false;
        if (room.width() < 4 || room.height() < 4) return false;
        for (int y = room.top + 1; y < room.bottom; y++) {
            for (int x = room.left + 1; x < room.right; x++) {
                int cell = x + y * width();
                if (map[cell] != Terrain.EMPTY || (heaps != null && heaps.get(cell) != null)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean addWaterFeature(boolean[] water, Room room) {
        ArrayList<Point> openings = roomOpenings(room);
        Rect middle = middleWaterFeature(room, openings);
        ArrayList<Rect> wallFeatures = new ArrayList<>();
        for (int side = 0; side < 4; side++) {
            Rect wallFeature = wallWaterFeature(room, side, openings);
            if (wallFeature != null) wallFeatures.add(wallFeature);
        }

        Rect chosen;
        if (middle != null && !wallFeatures.isEmpty()) {
            chosen = Random.Int(2) == 0 ? middle : Random.element(wallFeatures);
        } else if (middle != null) {
            chosen = middle;
        } else if (!wallFeatures.isEmpty()) {
            chosen = Random.element(wallFeatures);
        } else {
            return false;
        }

        for (int y = chosen.top; y < chosen.bottom; y++) {
            for (int x = chosen.left; x < chosen.right; x++) {
                water[x + y * width()] = true;
            }
        }
        return true;
    }

    private ArrayList<Point> roomOpenings(Room room) {
        ArrayList<Point> openings = new ArrayList<>();
        for (int x = room.left + 1; x < room.right; x++) {
            if (map[x + room.top * width()] != Terrain.WALL) openings.add(new Point(x, room.top));
            if (map[x + room.bottom * width()] != Terrain.WALL) openings.add(new Point(x, room.bottom));
        }
        for (int y = room.top + 1; y < room.bottom; y++) {
            if (map[room.left + y * width()] != Terrain.WALL) openings.add(new Point(room.left, y));
            if (map[room.right + y * width()] != Terrain.WALL) openings.add(new Point(room.right, y));
        }
        for (Room.Door door : room.connected.values()) {
            if (door != null) openings.add(door);
        }
        return openings;
    }

    private Rect middleWaterFeature(Room room, ArrayList<Point> openings) {
        int iw = room.width() - 1;
        int ih = room.height() - 1;
        int maxW = iw - 2;
        int maxH = ih - 2;
        if (maxW < 1 || maxH < 1 || maxW * maxH < 2) return null;

        int fw = feeling == Feeling.WATER ? maxW
                : (maxW <= 2 ? maxW : Random.IntRange(2, Math.min(maxW, 4)));
        int fh = feeling == Feeling.WATER ? maxH
                : (maxH <= 2 ? maxH : Random.IntRange(2, Math.min(maxH, 4)));
        int fx = room.left + 1 + (iw - fw) / 2;
        int fy = room.top + 1 + (ih - fh) / 2;
        Rect rect = new Rect(fx, fy, fx + fw, fy + fh);
        return rectClearOfOpenings(rect, openings) ? rect : null;
    }

    private Rect wallWaterFeature(Room room, int side, ArrayList<Point> openings) {
        boolean horizontal = side < 2;
        int wallCoord = side == 0 ? room.top : side == 1 ? room.bottom : side == 2 ? room.left : room.right;
        int inward = (side == 0 || side == 2) ? 1 : -1;
        int aMin = horizontal ? room.left + 1 : room.top + 1;
        int aMax = horizontal ? room.right - 1 : room.bottom - 1;
        int perp = horizontal ? room.height() - 1 : room.width() - 1;
        int maxDepth = Math.min(2, perp - 2);
        if (maxDepth < 1) return null;

        int bestStart = -1;
        int bestLen = 0;
        int runStart = -1;
        for (int a = aMin; a <= aMax + 1; a++) {
            boolean ok = false;
            if (a <= aMax) {
                int wx = horizontal ? a : wallCoord;
                int wy = horizontal ? wallCoord : a;
                int ix = horizontal ? a : wallCoord + inward;
                int iy = horizontal ? wallCoord + inward : a;
                ok = map[wx + wy * width()] == Terrain.WALL && clearOfOpenings(ix, iy, openings);
            }
            if (ok) {
                if (runStart < 0) runStart = a;
            } else if (runStart >= 0) {
                int len = a - runStart;
                if (len > bestLen) {
                    bestStart = runStart;
                    bestLen = len;
                }
                runStart = -1;
            }
        }
        if (bestLen < 2) return null;

        int bestEnd = bestStart + bestLen - 1;
        if (bestStart == aMin && bestEnd == aMax && bestLen >= 4) {
            bestStart++;
            bestLen -= 2;
        }

        int maxLen = feeling == Feeling.WATER ? bestLen : Math.min(bestLen, 4);
        int len = feeling == Feeling.WATER ? maxLen : Random.IntRange(2, maxLen);
        int start = bestStart + (bestLen - len) / 2;
        int depth = (maxDepth >= 2 && (feeling == Feeling.WATER || Random.Int(2) == 0)) ? 2 : 1;

        Rect rect = buildWallRect(horizontal, wallCoord, inward, start, len, depth);
        if (depth > 1 && !rectClearOfOpenings(rect, openings)) {
            rect = buildWallRect(horizontal, wallCoord, inward, start, len, 1);
        }
        return rectClearOfOpenings(rect, openings) ? rect : null;
    }

    private Rect buildWallRect(boolean horizontal, int wallCoord, int inward, int start, int len, int depth) {
        if (horizontal) {
            int y = inward > 0 ? wallCoord + 1 : wallCoord - depth;
            return new Rect(start, y, start + len, y + depth);
        }
        int x = inward > 0 ? wallCoord + 1 : wallCoord - depth;
        return new Rect(x, start, x + depth, start + len);
    }

    private boolean rectClearOfOpenings(Rect rect, ArrayList<Point> openings) {
        for (int y = rect.top; y < rect.bottom; y++) {
            for (int x = rect.left; x < rect.right; x++) {
                if (!clearOfOpenings(x, y, openings)) return false;
            }
        }
        return true;
    }

    private boolean clearOfOpenings(int x, int y, ArrayList<Point> openings) {
        for (Point o : openings) {
            if (Math.abs(x - o.x) <= 1 && Math.abs(y - o.y) <= 1) return false;
        }
        return true;
    }

    protected boolean[] lightedvent() {
        return Patch.generate(this, feeling == Feeling.LIGHTEDVENT ? 0.55f : 0.35f, 3);
    }

    @Override
    protected Class<?>[] ventClasses() {
        return new Class[]{FireVent.class, FrostVent.class, PoisonVent.class, SpearVent.class, VenomVent.class,
                ExplosiveVent.class, FlashingVent.class, GrippingVent.class, ParalyticVent.class, LightningVent.class, RockfallVent.class, OozeVent.class,
                ConfusionVent.class, FlockVent.class, GuardianVent.class, PitfallVent.class, SummoningVent.class, TeleportationVent.class,
                WarpingVent.class};
    }

    @Override
    protected float[] ventChances() {
        return new float[]{8, 8, 8, 8, 8,
                4, 4, 4, 4, 4, 4, 4,
                2, 2, 2, 2, 2, 2,
                1};
    }

    @Override
    protected boolean assignRoomType() {
        if (!super.assignRoomType()) return false;

        return !(!Leonard.Quest.spawn(rooms) && SpacebaseRun.depth == 14);

    }

    @Override
    protected void decorate() {

        for (Room room : rooms) {
            if (room.type != Room.Type.STANDARD) {
                continue;
            }

            if (room.width() <= 3 || room.height() <= 3) {
                continue;
            }

            int s = room.square();

            if (Random.Int(s) > 8) {
                int corner = (room.left + 1) + (room.top + 1) * width();
                if (map[corner] != Terrain.WATER && map[corner - 1] == Terrain.WALL && map[corner - width()] == Terrain.WALL) {
                    map[corner] = Terrain.WALL;
                    vents.remove(corner);
                }
            }

            if (Random.Int(s) > 8) {
                int corner = (room.right - 1) + (room.top + 1) * width();
                if (map[corner] != Terrain.WATER && map[corner + 1] == Terrain.WALL && map[corner - width()] == Terrain.WALL) {
                    map[corner] = Terrain.WALL;
                    vents.remove(corner);
                }
            }

            if (Random.Int(s) > 8) {
                int corner = (room.left + 1) + (room.bottom - 1) * width();
                if (map[corner] != Terrain.WATER && map[corner - 1] == Terrain.WALL && map[corner + width()] == Terrain.WALL) {
                    map[corner] = Terrain.WALL;
                    vents.remove(corner);
                }
            }

            if (Random.Int(s) > 8) {
                int corner = (room.right - 1) + (room.bottom - 1) * width();
                if (map[corner] != Terrain.WATER && map[corner + 1] == Terrain.WALL && map[corner + width()] == Terrain.WALL) {
                    map[corner] = Terrain.WALL;
                    vents.remove(corner);
                }
            }

            for (Room n : room.connected.keySet()) {
                if ((n.type == Room.Type.STANDARD || n.type == Room.Type.TUNNEL) && Random.Int(3) == 0) {
                    Painter.set(this, room.connected.get(n), Terrain.EMPTY_DECO);
                }
            }
        }

        for (int i = width() + 1; i < length() - width(); i++) {
            if (map[i] == Terrain.EMPTY) {
                int n = 0;
                if (map[i + 1] == Terrain.WALL) {
                    n++;
                }
                if (map[i - 1] == Terrain.WALL) {
                    n++;
                }
                if (map[i + width()] == Terrain.WALL) {
                    n++;
                }
                if (map[i - width()] == Terrain.WALL) {
                    n++;
                }
                if (Random.Int(6) <= n) {
                    map[i] = Terrain.EMPTY_DECO;
                }
            }
        }

        for (int i = 0; i < length(); i++) {
            if (map[i] == Terrain.WALL && Random.Int(12) == 0) {
                map[i] = Terrain.WALL_DECO;
            }
        }

        placeSign();

        if (SpacebaseRun.bossLevel(SpacebaseRun.depth + 1)) {
            return;
        }

        for (Room r : rooms) {
            if (r.type == Type.STANDARD) {
                for (Room n : r.neigbours) {
                    if (n.type == Type.STANDARD && !r.connected.containsKey(n)) {
                        Rect w = r.intersect(n);
                        if (w.left == w.right && w.bottom - w.top >= 5) {

                            w.top += 2;
                            w.bottom -= 1;

                            w.right++;

                            if (!wallTouchesWater(w.left, w.top, 1, w.height())) {
                                Painter.fill(this, w.left, w.top, 1, w.height(), Terrain.CHASM);
                            }

                        } else if (w.top == w.bottom && w.right - w.left >= 5) {

                            w.left += 2;
                            w.right -= 1;

                            w.bottom++;

                            if (!wallTouchesWater(w.left, w.top, w.width(), 1)) {
                                Painter.fill(this, w.left, w.top, w.width(), 1, Terrain.CHASM);
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean wallTouchesWater(int x, int y, int w, int h) {
        for (int row = y - 1; row <= y + h; row++) {
            for (int col = x - 1; col <= x + w; col++) {
                if (col < 0 || col >= width() || row < 0 || row >= height()) continue;
                if (map[col + row * width()] == Terrain.WATER) return true;
            }
        }
        return false;
    }

    @Override
    public String tileName(int tile) {
        switch (tile) {
            case Terrain.LIGHTEDVENT:
                return Messages.get(EngineeringLevel.class, "lightedvent_name");
            case Terrain.OFFVENT:
                return Messages.get(EngineeringLevel.class, "off_vent_name");
            case Terrain.WATER:
                return Messages.get(EngineeringLevel.class, "water_name");
            default:
                return super.tileName(tile);
        }
    }

    @Override
    public String tileDesc(int tile) {
        switch (tile) {
            case Terrain.WATER:
                return Messages.get(EngineeringLevel.class, "water_desc");
            case Terrain.ENTRANCE:
                return Messages.get(EngineeringLevel.class, "entrance_desc");
            case Terrain.EXIT:
                return Messages.get(EngineeringLevel.class, "exit_desc");
            case Terrain.OFFVENT:
                return Messages.get(EngineeringLevel.class, "off_vent_desc");
            case Terrain.WALL_DECO:
                return Messages.get(EngineeringLevel.class, "wall_deco_desc");
            case Terrain.BOOKSHELF:
                return Messages.get(EngineeringLevel.class, "bookshelf_desc");
            default:
                return super.tileDesc(tile);
        }
    }

    @Override
    public Group addVisuals() {
        super.addVisuals();
        addCavesVisuals(this, visuals);
        return visuals;
    }

    public static void addCavesVisuals(Level level, Group group) {
        if (!hasLeonardQuest(level)) return;

        for (int i = 0; i < level.length(); i++) {
            if (level.map[i] == Terrain.WALL_DECO) {
                group.add(new Vein(i));
            }
        }
    }

    private static boolean hasLeonardQuest(Level level) {
        if (!(level instanceof EngineeringLevel)) return false;

        EngineeringLevel engineering = (EngineeringLevel) level;
        if (engineering.rooms != null) {
            for (Room room : engineering.rooms) {
                if (room.type == Type.LEONARD) return true;
            }
        }
        // Older or partially restored layouts may retain the NPC without its room marker.
        if (level.mobs != null) {
            for (Mob mob : level.mobs) {
                if (mob instanceof Leonard) return true;
            }
        }
        return false;
    }

    private static class Vein extends Group {

        private int pos;

        private float delay;

        public Vein(int pos) {
            super();

            this.pos = pos;

            delay = Random.Float(2);
        }

        @Override
        public void update() {

            if (visible = SpacebaseRun.visible[pos]) {

                super.update();

                if ((delay -= Game.elapsed) <= 0) {

                    //The engineering wrench can salvage the panel, which removes its sparks too.
                    if (SpacebaseRun.level.map[pos] != Terrain.WALL_DECO) {
                        kill();
                        return;
                    }

                    delay = Random.Float();

                    PointF p = SpacebaseTilemap.tileToWorld(pos);
                    ((SparkParticle) recycle(SparkParticle.class)).reset(
                            p.x + Random.Float(SpacebaseTilemap.SIZE),
                            p.y + Random.Float(SpacebaseTilemap.SIZE));
                }
            }
        }
    }

}
