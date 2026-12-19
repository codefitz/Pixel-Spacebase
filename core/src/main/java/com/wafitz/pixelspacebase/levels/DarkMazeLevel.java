package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.mobs.npcs.AlienResident;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.Char;
import com.wafitz.pixelspacebase.actors.buffs.Blindness;
import com.wafitz.pixelspacebase.actors.buffs.Camoflaged;
import com.wafitz.pixelspacebase.actors.buffs.Light;
import com.wafitz.pixelspacebase.actors.buffs.YRescueJourney;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterScanner;
import com.wafitz.pixelspacebase.items.equippablemodules.TimeFolder;
import com.wafitz.pixelspacebase.mechanics.ShadowCaster;
import com.wafitz.pixelspacebase.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

/** An unlit, separately saved maze with local tactile tiles, torch sight and Hunter mapping. */
public class DarkMazeLevel extends Level {
    public static final int SCAN_RADIUS = 4;
    public boolean[] hunterScanned;
    public volatile boolean exitReached;
    public boolean chase, caught;
    private static final int HEAD_START = 8;
    // Navigation feedback is transient; it does not disclose maze geometry.
    public String navigationMessage;
    public volatile int navigationRevision;
    private int stepsTaken;

    @Override public String tilesTex() { return Assets.TILES_MAINTENANCE; }
    @Override public String waterTex() { return Assets.WATER_MAINTENANCE; }
    @Override protected void setupSize() { width = 25; height = 19; length = width * height; }

    @Override public void create() {
        // Avoid limited station drops, bones, and campaign progression.
        setupSize();
        Random.seed(SpacebaseRun.seed ^ ((long) SpacebaseRun.hero.buff(YRescueJourney.class).journeyId * 104729));
        try {
            PathFinder.setMapSize(width, height);
            map = new int[length]; visited = new boolean[length]; mapped = new boolean[length];
            hunterScanned = new boolean[length]; vacuum = new boolean[length]; pressurized = new boolean[length];
            Arrays.fill(pressurized, true);
            mobs = new HashSet<>(); heaps = new SparseArray<>(); blobs = new HashMap<>();
            mines = new SparseArray<>(); vents = new SparseArray<>(); customTiles = new HashSet<>();
            feeling = Feeling.NONE; floorBreakerOn = false; viewDistance = litViewDistance = 0;
            build(); buildFlagMaps(); cleanWalls();
        } finally { Random.seed(); }
    }

    @Override protected boolean build() {
        Arrays.fill(map, Terrain.WALL);
        entrance = 1 + width;
        map[entrance] = Terrain.EMPTY;
        ArrayList<Integer> stack = new ArrayList<>(); stack.add(entrance);
        while (!stack.isEmpty()) {
            int cell = stack.get(stack.size() - 1), x = cell % width, y = cell / width;
            ArrayList<Integer> choices = new ArrayList<>();
            for (int next : new int[]{x > 2 ? cell - 2 : -1, x < width - 3 ? cell + 2 : -1,
                    y > 2 ? cell - 2 * width : -1, y < height - 3 ? cell + 2 * width : -1}) {
                if (next >= 0 && map[next] == Terrain.WALL) choices.add(next);
            }
            if (choices.isEmpty()) stack.remove(stack.size() - 1);
            else {
                int next = Random.element(choices);
                map[(cell + next) / 2] = map[next] = Terrain.EMPTY;
                stack.add(next);
            }
        }
        // The last cell of a breadth-first traversal is a reachable, distant dead end.
        boolean[] seen = new boolean[length]; seen[entrance] = true;
        ArrayList<Integer> queue = new ArrayList<>(); queue.add(entrance);
        for (int i = 0; i < queue.size(); i++) {
            int cell = queue.get(i); exit = cell;
            for (int next : new int[]{cell - 1, cell + 1, cell - width, cell + width}) {
                if (next >= 0 && next < length && !seen[next] && map[next] == Terrain.EMPTY) {
                    seen[next] = true; queue.add(next);
                }
            }
        }
        map[exit] = Terrain.EXIT;
        return true;
    }

    @Override protected void revealHull() { }

    // Called only when preparing a new arrival, never when resuming a saved chase.
    public int startVisit() {
        exitReached = caught = false;
        mobs.removeIf(mob -> mob instanceof Pursuer);
        chase = Statistics.yVisitedMaze;
        Statistics.yVisitedMaze = true;
        if (!chase) return entrance;

        PathFinder.buildDistanceMap(exit, passable, length);
        int farthest = entrance;
        for (int i = 0; i < length; i++) {
            if (PathFinder.distance[i] < Integer.MAX_VALUE
                    && PathFinder.distance[i] > PathFinder.distance[farthest]) farthest = i;
        }
        Pursuer alien = new Pursuer();
        alien.pos = farthest;
        mobs.add(alien);
        // The entrance is often the farthest cell. Give the hero a head start.
        return PathFinder.find(farthest, exit, passable).get(HEAD_START - 1);
    }

    public static class Pursuer extends AlienResident {
        @Override protected boolean act() {
            DarkMazeLevel maze = (DarkMazeLevel) SpacebaseRun.level;
            int target = SpacebaseRun.hero.pos;
            if (maze.exitReached) return false;
            if (maze.adjacent(pos, target) || pos == target) {
                maze.catchHero();
                return false;
            }
            int step = PathFinder.getStep(pos, target, passable);
            spend(1.25f * TICK);
            if (step < 0) return true;
            // A following companion must not permanently block a one-tile corridor.
            Char blocker = Actor.findChar(step);
            if (blocker != null) {
                if (blocker.properties().contains(Property.IMMOVABLE)) return true;
                blocker.move(pos, true);
                blocker.sprite.place(pos);
            }
            int from = pos;
            move(step);
            sprite.move(from, pos);
            return true;
        }

        @Override public boolean interact() {
            ((DarkMazeLevel) SpacebaseRun.level).catchHero();
            return false;
        }
    }

    private void catchHero() {
        if (exitReached) return;
        caught = true;
        exitReached = true;
    }

    public int resultingParts(int parts) {
        if (!chase || !exitReached) return parts;
        return caught ? 0 : (int) Math.min(Integer.MAX_VALUE, 2L * parts);
    }

    public boolean canStep(int from, int to) {
        return from >= 0 && from < length && to >= 0 && to < length
                && distance(from, to) == 1;
    }

    public boolean navigationVisible(int cell) {
        return cell >= 0 && cell < length && (visited[cell] || mapped[cell]);
    }

    /** Route to a known destination; otherwise feel one step toward the tap. */
    public int navigationTarget(int from, int target) {
        if (from < 0 || from >= length || target < 0 || target >= length) return -1;
        if (navigationVisible(target)) return target;
        int dx = target % width - from % width;
        int dy = target / width - from / width;
        if (dx == 0 && dy == 0) return from;
        int step = from + Integer.signum(dx) + Integer.signum(dy) * width;
        return canStep(from, step) ? step : -1;
    }

    public void recordStep(int from, int to) {
        if (from == to) return;
        stepsTaken++;
        int dx = Integer.signum(to % width - from % width);
        int dy = Integer.signum(to / width - from / width);
        String key = dy < 0 ? (dx < 0 ? "northwest" : dx > 0 ? "northeast" : "north")
                : dy > 0 ? (dx < 0 ? "southwest" : dx > 0 ? "southeast" : "south")
                : dx < 0 ? "west" : "east";
        String direction = Messages.get(this, key);
        navigationMessage = Messages.get(this, "step_feedback", direction, stepsTaken);
        navigationRevision++;
    }

    public void recordBlockedStep() {
        navigationMessage = Messages.get(this, "wall_feedback");
        navigationRevision++;
    }

    public boolean hunterMappingActive() {
        return HunterScanner.active(HunterScanner.class);
    }

    public void scanFromHero() {
        if (!hunterMappingActive()) return;
        if (hunterScanned == null || hunterScanned.length != length) hunterScanned = new boolean[length];
        int cx = SpacebaseRun.hero.pos % width, cy = SpacebaseRun.hero.pos / width;
        for (int y = Math.max(0, cy - SCAN_RADIUS); y <= Math.min(height - 1, cy + SCAN_RADIUS); y++) {
            for (int x = Math.max(0, cx - SCAN_RADIUS); x <= Math.min(width - 1, cx + SCAN_RADIUS); x++) {
                hunterScanned[x + y * width] = true;
            }
        }
    }

    @Override public void updateFieldOfView(Char ch, boolean[] sight) {
        Arrays.fill(sight, false);
        // Only torchlight reveals corridors here.
        boolean torchActive = ch == SpacebaseRun.hero ? SpacebaseRun.heroTorchActive() : ch.buff(Light.class) != null;
        if (torchActive && ch.buff(Blindness.class) == null
                && ch.buff(Camoflaged.class) == null && ch.buff(TimeFolder.timeStasis.class) == null && ch.isAlive()) {
            ShadowCaster.castShadow(ch.pos % width, ch.pos / width, sight, Light.DISTANCE);
        }
        if (ch == SpacebaseRun.hero) {
            SpacebaseRun.hero.mindVisionEnemies.clear();
            for (int i = 0; i < length; i++) {
                if (sight[i] || distance(ch.pos, i) <= 1) visited[i] = true;
            }
            if (chase) {
                for (Mob mob : mobs) {
                    if (mob instanceof Pursuer && adjacent(ch.pos, mob.pos)) sight[mob.pos] = true;
                }
            }
            scanFromHero();
        }
    }

    public void checkExit(int cell) { if (cell == exit) exitReached = true; }
    @Override public void press(int cell, Char ch) {
        super.press(cell, ch);
        if (ch == SpacebaseRun.hero) checkExit(cell);
    }
    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("mazeChase", chase);
        bundle.put("mazeCaught", caught);
        bundle.put("hunterScanned", hunterScanned); bundle.put("mazeExitReached", exitReached);
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        hunterScanned = bundle.contains("hunterScanned") ? bundle.getBooleanArray("hunterScanned") : new boolean[length];
        exitReached = bundle.getBoolean("mazeExitReached");
        floorBreakerOn = false; viewDistance = litViewDistance = 0;
        chase = bundle.getBoolean("mazeChase");
        caught = bundle.getBoolean("mazeCaught");
    }
    @Override public String tileName(int tile) {
        return Messages.get(this, tile == Terrain.EXIT ? "exit_name" : tile == Terrain.WALL ? "wall_name" : "floor_name");
    }
    @Override public String tileDesc(int tile) {
        return Messages.get(this, tile == Terrain.EXIT ? "exit_desc" : "terrain_desc");
    }
    @Override protected void decorate() { }
    @Override protected void createItems() { }
    @Override protected void createMobs() { }
    @Override public Actor respawner() { return null; }
    @Override public int randomRespawnCell() { return entrance; }
}
