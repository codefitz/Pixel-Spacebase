package com.wafitz.pixelspacebase.actors.mobs.npcs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Buff;
import com.wafitz.pixelspacebase.actors.buffs.YRescueJourney;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.sprites.YSprite;
import com.wafitz.pixelspacebase.windows.WndOptions;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Handles return travel, standing in on decks without a resident Y. */
public class YRescuer extends NPC {
    {
        spriteClass = YSprite.class;
        properties.add(Property.IMMOVABLE);
    }

    public static ArrayList<Integer> rescueDestinations(int strandedDepth) {
        ArrayList<Integer> result = new ArrayList<>();
        // Ordinary gameplay decks only: no bosses, locked secret workshop, or ending deck.
        for (int depth = 1; depth <= 24; depth++) {
            if (depth != strandedDepth && !SpacebaseRun.bossLevel(depth)
                    && SpacebaseRun.canVisitDepth(depth)) result.add(depth);
        }
        return result;
    }

    /** Choose within the entrance-connected floor, never a sealed chamber or occupied cell.
     * Nearby enemies are deliberately NOT excluded: rescue is not a safe haven.
     */
    public static int randomReachableCell(Level level, int exclude) {
        return randomReachableCell(level, exclude, level.entrance);
    }

    private static int randomReachableCell(Level level, int exclude, int start) {
        boolean[] reached = new boolean[level.length()];
        ArrayList<Integer> queue = new ArrayList<>();
        ArrayList<Integer> candidates = new ArrayList<>();
        queue.add(start);
        reached[start] = true;
        for (int i = 0; i < queue.size(); i++) {
            int cell = queue.get(i);
            if (cell != exclude && level.isUnoccupied(cell) && Level.passable[cell]
                    && !level.isPlasmaCell(cell) && !level.isDoorlessRoomCell(cell)) {
                candidates.add(cell);
            }
            int x = cell % level.width();
            int y = cell / level.width();
            for (int next : new int[]{x > 0 ? cell - 1 : -1,
                    x + 1 < level.width() ? cell + 1 : -1,
                    y > 0 ? cell - level.width() : -1,
                    y + 1 < level.height() ? cell + level.width() : -1}) {
                if (next >= 0 && !reached[next] && Level.passable[next]
                        && !level.isPlasmaCell(next)) {
                    reached[next] = true;
                    queue.add(next);
                }
            }
        }
        return candidates.isEmpty() ? -1 : Random.element(candidates);
    }

    public static int safeReturnCell(Level level) {
        int cell = level.entrance;
        if (level.isUnoccupied(cell) && Level.passable[cell] && !level.isPlasmaCell(cell)
                && !level.isDoorlessRoomCell(cell)) return cell;
        return randomReachableCell(level, -1);
    }

    /** Sealed boss arenas can remove their entrance; use the saved origin area in that case. */
    public static int safeReturnCell(Level level, int origin) {
        int landing = safeReturnCell(level);
        if (landing >= 0 || origin < 0 || origin >= level.length()) return landing;
        int start = -1, distance = Integer.MAX_VALUE;
        for (int cell = 0; cell < level.length(); cell++) {
            if (!Level.passable[cell] || level.isPlasmaCell(cell) || level.isDoorlessRoomCell(cell)) continue;
            int delta = Math.abs(cell % level.width() - origin % level.width())
                    + Math.abs(cell / level.width() - origin / level.width());
            if (delta < distance) { start = cell; distance = delta; }
        }
        return start < 0 ? -1 : randomReachableCell(level, -1, start);
    }

    public static void placeOn(Level level) {
        YRescueJourney ticket = SpacebaseRun.hero.buff(YRescueJourney.class);
        boolean needed = ticket != null && ticket.sourceDepth > 0
                && ticket.atDestination(SpacebaseRun.depth)
                && ticket.phase == YRescueJourney.Phase.VISITING
                && ticket.destination != YRescueJourney.Destination.BOSS
                && ticket.destination != YRescueJourney.Destination.DARK_MAZE;
        // Check residents first so old saves keep the original Y regardless of mob order.
        for (Mob mob : level.mobs) {
            if (mob instanceof Y || mob instanceof YTrader) {
                needed = false;
                break;
            }
        }
        boolean present = false;
        for (Mob mob : level.mobs.toArray(new Mob[0])) {
            if (mob instanceof YRescuer) {
                if (!needed || present) mob.destroy();
                else present = true;
            }
        }
        if (needed && !present) {
            int cell = level instanceof com.wafitz.pixelspacebase.levels.AlienPlanetLevel
                    ? ((com.wafitz.pixelspacebase.levels.AlienPlanetLevel) level).rescueCell()
                    : level instanceof com.wafitz.pixelspacebase.levels.PixelDungeonLevel
                    ? ((com.wafitz.pixelspacebase.levels.PixelDungeonLevel) level).rescueCell()
                    : randomReachableCell(level, SpacebaseRun.hero.pos);
            if (cell >= 0) {
                YRescuer y = new YRescuer();
                y.pos = cell;
                level.mobs.add(y);
                Actor.add(y);
            }
        }
    }

    @Override protected boolean act() {
        throwItem();
        spend(TICK);
        return true;
    }
    @Override public int defenseSkill(Char enemy) { return 1000; }
    @Override public void damage(int dmg, Object src) { }
    @Override public void add(Buff buff) { }
    @Override public boolean reset() { return true; }

    @Override public boolean interact() {
        offerReturn(this);
        return false;
    }

    static boolean offerReturn(NPC y) {
        YRescueJourney ticket = SpacebaseRun.hero.buff(YRescueJourney.class);
        boolean resident = !(y instanceof YRescuer);
        if (ticket == null || ticket.sourceDepth < 1 || (resident && !ticket.searchingForY())) return false;

        if (!resident) ticket.markYFound();
        y.sprite.turnTo(y.pos, SpacebaseRun.hero.pos);
        String back = Messages.get(Y.class, "rescue_ask");
        String[] options = resident ? new String[]{back, Messages.get(Y.class, "rescue_stay")} : new String[]{back};
        String prompt = resident ? "rescue_offer" : ticket.destination == YRescueJourney.Destination.PIXEL_DUNGEON
                ? "dungeon_return" : "rescue_return";
        GameScene.show(new WndOptions(Messages.get(Y.class, "name"),
                Messages.get(Y.class, prompt, ticket.sourceDepth), options) {
            @Override protected void onSelect(int index) {
                if (resident) ticket.markYFound();
                if (index == 0) ticket.requestReturn();
            }
        });
        return true;
    }
}
