package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.actors.mobs.npcs.NPC;
import com.wafitz.pixelspacebase.actors.mobs.npcs.YInterlude;
import com.wafitz.pixelspacebase.items.keys.SecurityKey;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.JawarSprite;
import com.wafitz.pixelspacebase.sprites.MakerBotSprite;
import com.wafitz.pixelspacebase.sprites.OldWarBotSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.windows.WndMessage;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.wafitz.pixelspacebase.windows.WndQuest;
import com.watabou.utils.Random;

import java.util.Arrays;

public class DetentionBlock {
    static final int CELL = 15 + 23 * 32, CELL_DOOR = 15 + 21 * 32;
    static final int BOSS = 15 + 7 * 32, BOSS_DOOR = 15 + 9 * 32;
    static final int GEAR = 6 + 18 * 32, PACK = 24 + 18 * 32;
    static final int PAD = 15 + 15 * 32;
    static final int[] DOORS = {CELL_DOOR, BOSS_DOOR, 9 + 18 * 32, 21 + 18 * 32,
            9 + 12 * 32, 21 + 12 * 32};

    static int[] layout() {
        int[] map = new int[32 * 32];
        Arrays.fill(map, Terrain.WALL);
        // Octagonal rotunda with four blind corners around the transporter.
        for (int y = 10; y <= 20; y++) {
            int inset = Math.max(0, Math.abs(y - 15) - 3);
            Arrays.fill(map, y * 32 + 10 + inset, y * 32 + 21 - inset, Terrain.EMPTY);
        }
        for (int x : new int[]{12, 18}) {
            for (int y : new int[]{12, 18}) {
                map[x + y * 32] = Terrain.WALL_DECO;
                map[x + (y < 15 ? y + 1 : y - 1) * 32] = Terrain.WALL;
            }
        }
        for (int x : new int[]{3, 22}) {
            room(map, x, 10);
            room(map, x, 16);
        }
        room(map, 12, 4);
        room(map, 12, 22);
        for (int door : DOORS) map[door] = Terrain.LOCKED_DOOR;
        for (int x : new int[]{11, 19}) {
            for (int y : new int[]{13, 15, 17}) map[x + y * 32] = Terrain.INACTIVE_VENT;
        }
        map[GEAR] = map[PACK] = Terrain.PEDESTAL;
        map[PAD] = Terrain.EXIT;
        return map;
    }

    private static void room(int[] map, int x, int y) {
        for (int row = y; row < y + 5; row++) {
            Arrays.fill(map, row * 32 + x, row * 32 + x + 6, Terrain.EMPTY);
        }
        map[x + 2 + (y - 1) * 32] = Terrain.WALL_DECO;
        map[x + 1 + y * 32] = Terrain.EMPTY_DECO;
        map[x + 4 + (y + 4) * 32] = Terrain.EMPTY_SP;
    }

    static NPC[] occupants() {
        Terminal terminal = new Terminal();
        terminal.pos = CELL + 1;
        Prisoner west = new Prisoner(), east = new Prisoner();
        west.pos = 5 + 11 * 32;
        east.pos = 25 + 11 * 32;
        return new NPC[]{terminal, west, east};
    }

    private static SecurityBossLevel level() { return (SecurityBossLevel) SpacebaseRun.level; }
    static String text(String key) { return Messages.get(DetentionBlock.class, key); }

    public static class Guard extends Mob {
        {
            spriteClass = OldWarBotSprite.class;
            properties.add(Property.MACHINE);
            HP = HT = 8;
            defenseSkill = 3;
            EXP = 0;
            state = HUNTING;
        }

        @Override public int attackSkill(Char target) { return 10; }
        @Override public int damageRoll() { return Random.NormalIntRange(1, 4); }

        @Override public void die(Object cause) {
            super.die(cause);
            SpacebaseRun.level.drop(new SecurityKey(SpacebaseRun.depth), pos).sprite.drop();
            GLog.h(text("key"));
        }
    }

    public static class Prisoner extends NPC {
        {
            spriteClass = JawarSprite.class;
            properties.add(Property.IMMOVABLE);
        }
        @Override public int defenseSkill(Char enemy) { return 1000; }
        @Override public void damage(int damage, Object source) { }
        @Override public void add(Buff buff) { }
        @Override public boolean reset() { return true; }
        @Override public boolean interact() {
            String line = pos % 32 < 15 ? "witness" : level().isCaptainFight() ? "captain" : "sleeper";
            GameScene.show(new WndQuest(this, text(line)));
            return false;
        }
    }

    public static class Terminal extends Prisoner {
        { spriteClass = MakerBotSprite.class; }

        @Override public boolean interact() {
            if (level().map[CELL_DOOR] != Terrain.LOCKED_DOOR) {
                GameScene.show(new WndMessage(level().directory()));
            } else if (level().appealed) {
                offer();
            } else {
                GameScene.show(new WndOptions(name, text("charges"), text("deny"), text("orders"), text("fine")) {
                    @Override protected void onSelect(int index) {
                        level().appealed = true;
                        GameScene.show(new WndOptions(name, text("reply" + index), text("continue")) {
                            @Override protected void onSelect(int ignored) { offer(); }
                        });
                    }
                });
            }
            return false;
        }

        private void offer() {
            if (Statistics.yGone()) {
                level().release(false);
                return;
            }
            for (Mob mob : level().mobs) {
                if (mob instanceof Visitor) {
                    ((Visitor) mob).interact();
                    return;
                }
            }
            Visitor visitor = new Visitor();
            for (int offset : new int[]{-1, 32, 33, -32, -31, 31, -33}) {
                visitor.pos = CELL + offset;
                if (visitor.pos != SpacebaseRun.hero.pos && level().isUnoccupied(visitor.pos)) break;
            }
            GameScene.add(visitor);
            visitor.interact();
        }
    }

    public static class Visitor extends YInterlude {
        @Override protected boolean act() { spend(TICK); return true; }

        @Override public boolean interact() {
            GameScene.show(new WndOptions(name, text("offer"), text("accept"), text("refuse")) {
                @Override protected void onSelect(int index) {
                    Visitor.this.destroy();
                    sprite.killAndErase();
                    level().release(index == 0);
                }
            });
            return false;
        }
    }
}
