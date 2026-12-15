package com.wafitz.pixelspacebase.scenes;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.mobs.npcs.StationCat;
import com.wafitz.pixelspacebase.levels.LastLevel.Rescue;
import com.watabou.gltextures.SmartTexture;
import com.watabou.input.Touchscreen.Touch;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TouchArea;
import com.watabou.noosa.audio.Music;

/** Victory is already recorded. This scene only plays the flight from the bay. */
public class LaunchScene extends PixelScene {
    private static final float FLIGHT = 5f;
    private static final float COCKPIT = 4f;
    private final Image[] pods = new Image[6];
    private final ColorBlock[] trails = new ColorBlock[pods.length];
    private Image station;
    private Image cabin;
    private SurfaceScene.Pet cat;
    private ColorBlock shade;
    private float elapsed;

    @Override
    public void create() {
        super.create();
        Music.INSTANCE.play(Assets.HAPPY, true);
        int w = Camera.main.width, h = Camera.main.height;
        Image stars = new Image(Assets.SPACEBASE_STARFIELD);
        stars.scale.set((Math.max(w, h) + 20f) / stars.width);
        stars.speed.x = -3;
        add(stars);

        station = new Image(Assets.ESCAPE_STATION);
        station.texture.filter(SmartTexture.LINEAR, SmartTexture.LINEAR);
        add(station);

        Rescue.Launch launch = Rescue.launch();
        int companions = launch == null ? 0 : launch.companionPods;
        for (int i = companions; i >= 0; i--) {
            trails[i] = new ColorBlock(1, 1, 0xFF60E6FF);
            add(trails[i]);
            // Frame 9 is the right-facing capsule in the bay tilesheet.
            pods[i] = new Image(Assets.ESCAPE_BAY, 9 * 16, 0, 16, 16);
            add(pods[i]);
        }
        shade = new ColorBlock(w, h, 0xFF000000);
        add(shade);
        add(new TouchArea(0, 0, w, h) {
            @Override
            protected void onClick(Touch touch) {
                onBackPressed();
            }
        });
        animateFlight();
    }

    @Override
    public void update() {
        super.update();
        elapsed += Game.elapsed;
        if (elapsed < FLIGHT) {
            animateFlight();
        } else if (elapsed < FLIGHT + COCKPIT) {
            if (cabin == null) enterCockpit();
            animateCockpit(elapsed - FLIGHT);
        } else {
            Game.switchScene(SurfaceScene.class);
        }
    }

    private void animateFlight() {
        float w = Camera.main.width, h = Camera.main.height;
        boolean portrait = h > w;
        float t = elapsed / FLIGHT;
        float width = Math.min(w * (portrait ? 1f : 0.63f), h * (portrait ? 0.68f : 1.2f));
        station.scale.set(width * (1 - 0.18f * t) / station.width);
        station.x = (portrait ? w * 0.5f : width * 0.51f) - station.width() / 2;
        station.y = h * (portrait ? 0.14f : 0.04f);
        float hatchX = station.x + station.width() * 0.4f;
        float hatchY = station.y + station.height();

        for (int i = 0; i < pods.length && pods[i] != null; i++) {
            Image pod = pods[i];
            ColorBlock trail = trails[i];
            float progress = (elapsed - 0.45f - i * 0.32f) / 4.15f;
            pod.visible = trail.visible = progress > 0;
            if (!pod.visible) continue;

            progress = Math.min(1, progress);
            float flight = progress * progress;
            float size = Math.min(w, h) * (0.032f + 0.12f * flight);
            pod.scale.set(size / pod.width);
            float x = hatchX + (w * 0.85f - hatchX) * flight;
            float y = hatchY + (h * 0.84f - hatchY) * progress;
            // Fan out the escorts below the ring while the lead pod approaches camera.
            if (i > 0) {
                float side = i % 2 == 0 ? 1 : -1;
                if (portrait) x += (side > 0 ? 0.17f : -0.35f) * w * progress;
                else y += side * h * 0.11f * progress;
            }
            pod.x = x - size / 2;
            pod.y = y - size / 2;
            trail.size(size * (0.64f + 0.1f * (float) Math.sin(42 * elapsed + i)), size * 0.15f);
            trail.x = pod.x - trail.width() + size * 0.1f;
            trail.y = y - trail.height() / 2;
        }
        fadeShot(elapsed, FLIGHT);
    }

    private void enterCockpit() {
        float w = Camera.main.width, h = Camera.main.height;
        add(new ColorBlock(w, h, 0xFF000000));
        cabin = new Image(Assets.ESCAPE_COCKPIT);
        cabin.texture.filter(SmartTexture.LINEAR, SmartTexture.LINEAR);
        cabin.scale.set(Math.min(h / cabin.height, w * (w < h ? 1.55f : 1f) / cabin.width));
        cabin.x = (w - cabin.width()) / 2;
        cabin.y = h - cabin.height();
        add(cabin);
        if (cabin.y > 0) {
            // Extend only the glass on tall screens. Keep the roof and dash at native aspect.
            float scale = cabin.scale.x;
            Image roof = new Image(cabin.texture, 0, 0, 384, 32);
            roof.scale.set(scale);
            roof.x = cabin.x;
            add(roof);
            Image glass = new Image(cabin.texture, 0, 32, 384, 112);
            glass.x = cabin.x;
            glass.y = roof.height();
            glass.scale.set(scale, scale + cabin.y / glass.height);
            add(glass);
        }
        bringToFront(station);

        Rescue.Launch launch = Rescue.launch();
        if (launch == null ? StationCat.isCarried() : launch.cat) {
            cat = new SurfaceScene.Pet();
            cat.scale.set(cabin.height() * 0.26f / cat.height);
            add(cat);
        }

        // Crop the class avatar at the waist against the bottom of the console.
        Image pilot = new Image(Assets.AVATARS, SpacebaseRun.hero.heroClass.ordinal() * 24, 0, 24, 18);
        pilot.scale.set(cabin.height() * 0.47f / pilot.height);
        pilot.x = cabin.x + cabin.width() * (w < h ? 0.17f : 0.055f);
        pilot.y = cabin.y + cabin.height() - pilot.height();
        add(pilot);
        bringToFront(shade);
    }

    private void animateCockpit(float time) {
        float w = cabin.width(), h = cabin.height();
        station.scale.set(w * 0.36f / (1 + time * 0.39f) / station.width);
        station.x = cabin.x + w * (0.52f + 0.025f * time) - station.width() / 2;
        station.y = cabin.y * 0.5f + h * 0.345f - station.height() / 2;

        if (cat != null) {
            float jump = Math.min(1, (time - 0.85f) / 0.65f);
            cat.visible = jump >= 0;
            if (cat.visible) {
                if (jump < 1) cat.jump();
                else cat.idle();
                float start = cabin.y > 0 ? 0.36f : 0.26f;
                cat.x = cabin.x + w * (start + (0.64f - start) * jump) - cat.width() / 2;
                // Feet sit three pixels above the bottom of the 16-pixel frame.
                cat.y = cabin.y + h * (0.94f - 0.27f * jump - 0.72f * jump * (1 - jump))
                        - cat.height() * 13 / 16;
            }
        }
        fadeShot(time, COCKPIT);
    }

    private void fadeShot(float time, float duration) {
        shade.alpha(Math.max(0, 1 - Math.min(time, duration - time) / 0.4f));
    }

    @Override
    protected void onBackPressed() {
        Game.switchScene(SurfaceScene.class);
    }
}
