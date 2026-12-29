package com.wafitz.pixelspacebase.ui;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.armor.SpaceSuit;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.RegularLevel;
import com.wafitz.pixelspacebase.levels.Room;
import com.wafitz.pixelspacebase.levels.Terrain;
import com.wafitz.pixelspacebase.levels.features.Chasm;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.sprites.CharSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Point;
import com.watabou.noosa.tweeners.PosTweener;

public class EvaLockerTile extends CustomTileVisual {
    public static final int DAMAGED = 0, MOUNT = 1, HATCH = 2;
    private static final int LIT_MOUNT = 3;

    public static void add(Level level, int x, int y, int frame) {
        EvaLockerTile tile = new EvaLockerTile();
        tile.pos(x, y);
        tile.ofsX = frame;
        level.customTiles.add(tile);
    }

    public static void breach(int cell, boolean explosion) {
        if (!(SpacebaseRun.level instanceof RegularLevel)) return;
        RegularLevel level = (RegularLevel) SpacebaseRun.level;
        if (level.customTiles == null) return;
        for (CustomTileVisual visual : level.customTiles) {
            if (!(visual instanceof EvaLockerTile) || visual.ofsX != HATCH) continue;
            int hatch = visual.tileX + visual.tileY * level.width();
            if (level.distance(cell, hatch) > 1) continue;

            // The hatch is on a shared wall. Only fire on the locker side can reach it.
            for (int inside : new int[]{hatch - 1, hatch + 1}) {
                Room room = level.room(inside);
                if (room == null || room.type != Room.Type.EVA_LOCKER) continue;
                if (!explosion && cell != hatch && cell != inside) continue;

                level.customTiles.remove(visual);
                visual.killAndErase();
                Level.set(hatch, Terrain.CHASM);
                if (level.insideMap(hatch)) level.setVacuum(hatch);
                else Level.avoid[hatch] = false; // Keep the map boundary impassable.
                GameScene.updateMap(hatch);
                Hero hero = SpacebaseRun.hero;
                boolean occupied = room.inside(level.cellToPoint(hero.pos));
                // Saved rooms retain their bounds but not their door connections.
                for (Point point : room.getPoints()) {
                    if (room.inside(point)) continue;
                    int door = level.pointToCell(point);
                    if (level.map[door] != Terrain.DOOR && level.map[door] != Terrain.OPEN_DOOR
                            && level.map[door] != Terrain.LOCKED_DOOR) continue;
                    if (occupied || hero.pos == door) {
                        level.breachedLockerDoor = door;
                    } else {
                        Level.set(door, Terrain.SEALED_DOOR);
                        GameScene.updateMap(door);
                    }
                    break;
                }
                if (occupied || SpacebaseRun.visible[hatch]) {
                    Sample.INSTANCE.play(Assets.SND_FALLING);
                    GLog.w(Messages.get(visual, "breach"));
                }
                for (Mob mob : level.mobs.toArray(new Mob[0])) {
                    if (room.inside(level.cellToPoint(mob.pos))) {
                        mob.destroy();
                        eject(mob.sprite, hatch);
                    }
                }
                if (occupied && hero.isAlive()
                        && (hero.belongings.armor == null || hero.belongings.armor.tier <= 1)) {
                    hero.permanentDeath(Chasm.OpenSpace.class, Messages.get(visual, "lost"));
                    if (!hero.isAlive()) eject(hero.sprite, hatch);
                }
                return;
            }
        }
    }

    private static void eject(CharSprite sprite, int hatch) {
        if (sprite == null || sprite.parent == null) return;
        sprite.parent.add(new PosTweener(sprite, sprite.worldToCamera(hatch), 0.4f) {
            @Override protected void updateValues(float progress) {
                super.updateValues(progress);
                sprite.scale.set(1 - progress * progress);
            }

            @Override protected void onComplete() {
                sprite.killAndErase();
                parent.erase(this);
            }
        });
    }

    public boolean isMountAt(int cell) {
        return ofsX == MOUNT && tileX + tileY * SpacebaseRun.level.width() == cell;
    }

    @Override
    public CustomTileVisual create() {
        tx = Assets.EVA_LOCKER;
        name = Messages.get(this, "name_" + ofsX);
        return super.create();
    }

    @Override
    public void update() {
        super.update();
        if (ofsX != MOUNT) return;
        Heap heap = SpacebaseRun.level.heaps.get(tileX + tileY * SpacebaseRun.level.width());
        int frame = heap != null && heap.peek() instanceof SpaceSuit ? LIT_MOUNT : MOUNT;
        if (frame != ofsX + txX) {
            txX = frame - ofsX;
            create();
        }
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc_" + ofsX);
    }
}
