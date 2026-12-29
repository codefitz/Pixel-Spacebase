package com.wafitz.pixelspacebase.levels;

import com.wafitz.pixelspacebase.DeveloperTools;
import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.Mob;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.MedigelDroplet;
import com.wafitz.pixelspacebase.items.Parts;
import com.wafitz.pixelspacebase.items.PhaseRifle;
import com.wafitz.pixelspacebase.items.blasters.Blaster;
import com.wafitz.pixelspacebase.levels.vents.LightningVent;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.scenes.InterlevelScene;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.sprites.MobSprite;
import com.wafitz.pixelspacebase.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.Arrays;

public class CompactorLevel extends Level {
    static final int LIMIT = 10;
    private int turns;
    private int closed;
    boolean open;

    @Override public String tilesTex() { return Assets.TILES_ENGINEERING; }
    @Override public String waterTex() { return Assets.WATER_ENGINEERING; }
    @Override public Actor respawner() { return null; }

    // The whole room is lit, so the normal unseen-cell search always fails.
    @Override public int randomRespawnCell() {
        int cell;
        do {
            cell = randomDestination();
        } while (cell == exit || cell == SpacebaseRun.hero.pos);
        return cell;
    }

    @Override protected void setupSize() {
        width = LIMIT * 2 + 1;
        height = 9;
        length = width * height;
    }

    @Override protected boolean build() {
        Arrays.fill(map, Terrain.WALL);
        for (int y = 1; y < height - 1; y++)
            Arrays.fill(map, y * width + 1, (y + 1) * width - 1, Terrain.EMPTY);
        entrance = 7 * width + LIMIT;
        exit = width + LIMIT;
        map[exit] = Terrain.INACTIVE_VENT;
        return true;
    }

    @Override public void destroy(int pos) {
        if (map[pos] != Terrain.WALL) super.destroy(pos);
    }

    @Override protected void decorate() {
        for (int y = 1; y < height - 1; y++)
            for (int x = 1; x < width - 1; x++)
                if (x != LIMIT && (x + 3 * y) % 5 == 0) map[y * width + x] = Terrain.EMPTY_DECO;
    }

    @Override protected void lightCurrentRoom(int cell, boolean[] sight) {
        Arrays.fill(sight, true);
    }

    @Override protected void createMobs() {
        Plate plate = new Plate();
        plate.pos = exit;
        mobs.add(plate);
    }

    @Override protected void createItems() {
        drop(new Parts(50), entrance - width - 2);
        drop(new MedigelDroplet(), entrance - 3 * width + 2);
        for (int y = 1; y <= 6; y++) {
            drop(new Junk(), y * width + 2 + y % 4);
            drop(new Junk(), y * width + width - 3 - (y * 3) % 5);
        }
    }

    public int remaining() { return LIMIT - turns; }
    public void recordTurn() {
        if (!DeveloperTools.god()) turns++;
    }

    // Melee spends time before its animation delivers the hit.
    public boolean resolveTurn(Hero hero) {
        if (open) {
            hero.interrupt();
            InterlevelScene.returnDepth = 1;
            InterlevelScene.returnAtEntrance = true;
            InterlevelScene.rescueScatter = false;
            InterlevelScene.mode = InterlevelScene.Mode.RETURN;
            Game.switchScene(InterlevelScene.class);
            return true;
        }
        if (DeveloperTools.god() || closed == turns) return false;
        advanceWalls(hero);
        GameScene.updateMap();
        Sample.INSTANCE.play(Assets.SND_ROCKS);
        if (closed == LIMIT) {
            hero.permanentDeath(CompactorLevel.class, Messages.get(this, "crushed"));
            return true;
        }
        GLog.w(Messages.get(this, "closing", remaining()));
        return false;
    }

    void advanceWalls(Hero hero) {
        while (closed < turns && closed < LIMIT) {
            closed++;
            for (int y = 1; y < height - 1; y++) {
                seal(y * width + closed, 1, hero);
                if (closed < LIMIT) seal(y * width + width - 1 - closed, -1, hero);
            }
        }
    }

    private void seal(int cell, int direction, Hero hero) {
        int target = cell + direction;
        if (closed < LIMIT && hero.pos == cell) {
            // The immovable vent plate occupies the top centre square.
            hero.pos = target == exit ? exit + width : target;
            hero.interrupt();
            if (hero.sprite != null) hero.sprite.place(hero.pos);
        }
        Heap heap = heaps.get(cell);
        if (heap != null) {
            Heap destination = closed < LIMIT ? heaps.get(target) : null;
            if (closed == LIMIT) {
                heap.destroy();
            } else if (destination != null) {
                for (Item item : heap.items) destination.drop(item);
                heap.destroy();
            } else {
                heaps.remove(cell);
                heap.pos = target;
                heaps.put(target, heap);
                if (heap.sprite != null) heap.sprite.place(target);
            }
        }
        Level.set(cell, Terrain.WALL);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("turns", turns);
        bundle.put("closed", closed);
        bundle.put("open", open);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        turns = bundle.getInt("turns");
        closed = bundle.getInt("closed");
        open = bundle.getBoolean("open");
    }

    public static class Plate extends Mob {
        {
            spriteClass = PlateSprite.class;
            properties.add(Property.IMMOVABLE);
            state = PASSIVE;
            HP = HT = 1;
            EXP = 0;
        }

        @Override protected boolean act() {
            spend(TICK);
            return true;
        }

        @Override public void damage(int damage, Object source) {
            if (source == SpacebaseRun.hero || source instanceof Blaster || source == LightningVent.LIGHTNING)
                ((CompactorLevel) SpacebaseRun.level).open = true;
        }

        @Override public void die(Object source) {
            // The phase rifle skips damage for non-boss targets.
            if (source instanceof PhaseRifle) ((CompactorLevel) SpacebaseRun.level).open = true;
        }
    }

    public static class PlateSprite extends MobSprite {
        public PlateSprite() {
            texture(Assets.COMPACTOR_PANEL);
            idle = new Animation(1, true);
            idle.frames(new TextureFilm(texture, 16, 16), 0);
            // Completion callbacks distinguish attacks and deaths by animation identity.
            run = idle.clone();
            attack = idle.clone();
            die = idle.clone();
            play(idle);
        }
    }

    public static class Junk extends Item {
        {
            image = ItemSpriteSheet.SALVAGED_PARTS;
            stackable = true;
        }

        @Override public boolean isUpgradable() { return false; }
        @Override public boolean isIdentified() { return true; }
    }
}
