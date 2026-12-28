package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseTilemap;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

import java.util.Arrays;

/** A visual layer derived from the current pads, including those restored mid-fight. */
public final class TransporterRooms extends Tilemap {
    private final int[] frames;

    public TransporterRooms(Level level) {
        super(Assets.TRANSPORTER_ROOMS, new TextureFilm(Assets.TRANSPORTER_ROOMS,
                SpacebaseTilemap.SIZE, SpacebaseTilemap.SIZE));
        frames = new int[level.length()];
        map(new int[level.length()], level.width());
    }

    @Override
    protected boolean needsRender(int pos) {
        return data[pos] >= 0 && Level.discoverable[pos];
    }

    public synchronized void refresh(Level level, Iterable<Integer> pads) {
        Arrays.fill(frames, -1);
        for (int pad : pads) paint(level, pad, frames);
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] != data[i]) {
                data[i] = frames[i];
                updateMapCell(i);
            }
        }
    }

    public static int sector(Level level) {
        if (level instanceof SecurityBlockLevel || level instanceof SecurityBossLevel) return 0;
        if (level instanceof EngineeringLevel || level instanceof EngineeringBossLevel) return 16;
        if (level instanceof DeepContainmentDeckLevel || level instanceof DeepContainmentCoreLevel
                || level instanceof LastLevel) return 48;
        return 32;
    }

    private static Room room(Level level, int pad) {
        if (!(level instanceof RegularLevel)) return null;
        RegularLevel deck = (RegularLevel) level;
        return pad == deck.entrance ? deck.roomEntrance : pad == deck.exit ? deck.roomExit : null;
    }

    private static boolean floor(int terrain) {
        return terrain == Terrain.EMPTY || terrain == Terrain.EMPTY_DECO || terrain == Terrain.EMPTY_SP
                || terrain == Terrain.HIDDEN_VENT;
    }

    private static boolean wall(int terrain) {
        return terrain == Terrain.WALL || terrain == Terrain.WALL_DECO || terrain == Terrain.SECRET_DOOR;
    }

    static void paint(Level level, int pad, int[] frames) {
        // The Holodeck has its own full-width arrival bay under the live pad.
        if (level instanceof HolodeckBossLevel && pad == level.entrance) return;
        int w = level.width(), px = pad % w, py = pad / w;
        int row = sector(level);
        Room room = room(level, pad);
        // Fixed arenas and older maps may have no room record. Stay local to the pad.
        int left = room == null ? Math.max(0, px - 2) : room.left;
        int right = room == null ? Math.min(w - 1, px + 2) : room.right;
        int top = room == null ? Math.max(0, py - 2) : room.top;
        int bottom = room == null ? Math.min(level.height() - 1, py + 2) : room.bottom;
        boolean fromLeft = ((pad + py) & 1) == 0;
        int console = -1;
        for (int offset = 1; offset < right - left; offset++) {
            int x = fromLeft ? left + offset : right - offset;
            if (wall(level.map[top * w + x])) {
                console = x;
                break;
            }
        }
        int margin = room == null ? 0 : 1;
        boolean wide = px > left + margin && px < right - margin
                && py > top + margin && py < bottom - margin;
        for (int y = top; y <= bottom; y++) {
            for (int x = left; x <= right; x++) {
                int cell = x + y * w;
                int terrain = level.map[cell];
                if (cell == pad) continue;
                if (floor(terrain)) {
                    frames[cell] = row;
                } else {
                    if (Math.abs(x - px) <= 1 && Math.abs(y - py) <= 1) wide = false;
                    if (wall(terrain)) {
                        // The lower half of the atlas holds the four corners and side rails.
                        int panel = 1;
                        if (x == left || x == right) {
                            panel = (y == top ? 64 : y == bottom ? 66 : 68) + (x == left ? 0 : 1);
                        } else if (y == top) {
                            panel = x == console ? 3 : 2;
                        } else if (y == bottom) {
                            panel = 70;
                        }
                        frames[cell] = row + panel;
                    }
                }
            }
        }
        if (wide) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    frames[pad + dy * w + dx] = row + 8 + dy * 3 + dx;
                }
            }
        } else {
            frames[pad] = row + 13;
        }
    }
}
