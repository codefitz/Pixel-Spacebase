package com.wafitz.pixelspacebase.effects;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.sprites.HeroSprite;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;

public class CompactorDeath extends Group {
    private static final float DURATION = 3f;
    private final Image body;
    private final Callback finished;
    private float time;

    public CompactorDeath(Camera camera, Hero hero, Callback finished) {
        this(HeroSprite.avatar(hero.heroClass, HeroSprite.armorRow(hero), HeroSprite.wearingHelmet(hero)), finished);
        this.camera = camera;
        Image stars = new Image(Assets.SPACEBASE_STARFIELD);
        stars.scale.set((Math.max(camera.width, camera.height) + 12f) / stars.width);
        stars.speed.x = -3;
        add(stars);

        float span = Math.min(camera.width, camera.height);
        for (int i = 0; i < 14; i++) {
            Image scrap = new ItemSprite(ItemSpriteSheet.SALVAGED_PARTS, null);
            double direction = i * Math.PI / 7;
            float dx = (float) Math.cos(direction), dy = (float) Math.sin(direction);
            float speed = span * (.07f + .023f * (i * 3 % 5));
            scrap.scale.set(.45f + .14f * (i % 4));
            scrap.angle = i * 47;
            scrap.angularSpeed = (i % 2 == 0 ? 1 : -1) * (65 + 13 * i);
            scrap.speed.set(dx * speed, dy * speed);
            place(scrap, dx * 24, dy * 24);
        }

        body.speed.set(span * .055f, -span * .035f);
        place(body, -span * .08f, span * .05f);
    }

    CompactorDeath(Image body, Callback finished) {
        this.body = body;
        this.finished = finished;
        body.tint(.83f, 1.17f, 1.33f, .6f);
        body.angularSpeed = 145;
        body.scale.set(3);
    }

    private void place(Image image, float dx, float dy) {
        image.origin.set(image.width / 2, image.height / 2);
        image.x = camera.width / 2f + dx - image.origin.x;
        image.y = camera.height / 2f + dy - image.origin.y;
        add(image);
    }

    @Override public void update() {
        super.update();
        time += Game.elapsed;
        body.scale.set(3 / (1 + time));
        if (time >= DURATION) {
            killAndErase();
            finished.call();
        }
    }
}
