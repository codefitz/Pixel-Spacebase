package com.wafitz.pixelspacebase.effects;

import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import org.junit.Test;

import static org.junit.Assert.*;

public class CompactorDeathTest {
    @Test public void tumblesAwayThenShowsGameOverOnce() {
        float previous = Game.elapsed;
        try {
            Group scene = new Group();
            Image body = new Image();
            int[] banners = {0};
            CompactorDeath death = new CompactorDeath(body, () -> banners[0]++);
            death.add(body);
            scene.add(death);
            Game.elapsed = 1;
            scene.update();
            assertTrue(body.scale.x < 3);
            assertTrue(body.angle > 0);
            scene.update();
            assertEquals(0, banners[0]);
            scene.update();
            assertFalse(death.exists);
            scene.update();
            assertEquals(1, banners[0]);
        } finally {
            Game.elapsed = previous;
        }
    }
}
