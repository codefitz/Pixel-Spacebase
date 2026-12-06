package com.wafitz.pixelspacebase.actors.buffs;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.Actor;
import com.wafitz.pixelspacebase.actors.mobs.npcs.Y;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.io.IOException;

/** Counts player turns spent in the sealed fall chamber before calling Y. */
public class StrandedRoomRescue extends Buff {

    private static final String TURNS = "turns";
    private static final String ROOM_DEPTH = "roomDepth";
    private static final String REFUSED = "refused";

    private int turns = 0;
    private int roomDepth = -1;
    // Null until Y decides whether to help.
    private Boolean refused;
    private boolean dialogueShown;

    private int rescueDelay() {
        return 4 + Math.max(1, Statistics.sealedRoomFalls);
    }

    /** Called once when the hero spends time on an action, regardless of its duration. */
    public void recordHeroTurn() {
        if (refused == null && target == SpacebaseRun.hero
                && SpacebaseRun.level != null
                && SpacebaseRun.depth == roomDepth
                && SpacebaseRun.level.isDoorlessRoomCell(target.pos)) {
            turns++;
            if (turns >= rescueDelay()) {
                // Let the actor loop dispatch the rescue after this action, even for fast actions.
                spend(-cooldown());
            }
        }
    }

    @Override
    public boolean attachTo(com.wafitz.pixelspacebase.actors.Char target) {
        boolean attached = super.attachTo(target);
        if (attached) roomDepth = SpacebaseRun.depth;
        return attached;
    }

    @Override
    public boolean act() {
        if (target != SpacebaseRun.hero
                || SpacebaseRun.level == null
                || SpacebaseRun.depth != roomDepth
                || !SpacebaseRun.level.isDoorlessRoomCell(target.pos)) {
            detach();
            return true;
        }

        if (turns >= rescueDelay() && !dialogueShown && !Boolean.TRUE.equals(refused)) {
            if (refused == null) {
                refused = Statistics.yRescueDepartures > 0 && Random.Int(100) == 0;
            }
            try {
                SpacebaseRun.saveAll();
            } catch (IOException error) {
                PixelSpacebase.reportException(error);
            }
            dialogueShown = true;
            Y.rescueStrandedHero(refused, this::detach);
        }
        spend(Actor.TICK);
        return true;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(TURNS, turns);
        bundle.put(ROOM_DEPTH, roomDepth);
        if (refused != null) bundle.put(REFUSED, refused.booleanValue());
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        turns = bundle.getInt(TURNS);
        roomDepth = bundle.getInt(ROOM_DEPTH);
        refused = bundle.contains(REFUSED) ? bundle.getBoolean(REFUSED) : null;
    }
}
