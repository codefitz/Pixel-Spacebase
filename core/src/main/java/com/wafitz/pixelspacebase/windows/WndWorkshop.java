package com.wafitz.pixelspacebase.windows;

import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.Statistics;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.npcs.MakerBot;
import com.wafitz.pixelspacebase.items.Heap;
import com.wafitz.pixelspacebase.items.Generator;
import com.wafitz.pixelspacebase.items.equippablemodules.EquippableModule;
import com.wafitz.pixelspacebase.items.equippablemodules.HunterScanner;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.utils.GLog;
import com.wafitz.pixelspacebase.items.Item;
import com.wafitz.pixelspacebase.items.WorkshopCatalog;
import com.wafitz.pixelspacebase.items.WorkshopCatalog.Recipe;
import com.wafitz.pixelspacebase.items.WorkshopCatalog.Section;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.scenes.GameScene;
import com.wafitz.pixelspacebase.scenes.PixelScene;
import com.wafitz.pixelspacebase.sprites.ItemSprite;
import com.wafitz.pixelspacebase.sprites.ItemSpriteSheet;
import com.wafitz.pixelspacebase.ui.RedButton;
import com.wafitz.pixelspacebase.ui.RenderedTextMultiline;
import com.wafitz.pixelspacebase.ui.ScriptPane;
import com.wafitz.pixelspacebase.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WndWorkshop extends Window {
    private static final int ROW_HEIGHT = 30;
    private static final int HEADER_HEIGHT = 21;

    private final Heap bench;
    private final Section section;
    private final List<Recipe> recipes = new ArrayList<>();

    public static void open(Heap bench) {
        GameScene.show(new WndWorkshop(bench, null));
    }

    private WndWorkshop(Heap bench, Section section) {
        this.bench = bench;
        this.section = section;
        int width = Math.min(144, PixelScene.uiCamera.width - 20);
        int height = Math.min(152, PixelScene.uiCamera.height - 20);
        resize(width, height);

        if (section == null || section == Section.BACKPACK) {
            List<Section> categories = new ArrayList<>();
            for (Section category : Section.values()) {
                if (category.parent == section) categories.add(category);
            }
            float rowHeight = (float) height / (categories.size() + 1);
            float y = 0;
            for (Section category : categories) {
                RedButton button = new RedButton(categoryName(category)) {
                    @Override
                    protected void onClick() {
                        switchTo(category);
                    }
                };
                button.setRect(0, y, width, rowHeight - 2);
                add(button);
                y += rowHeight;
            }
            boolean makerBench = bench.type == Heap.Type.MAKER_BENCH;
            String lastAction = section == Section.BACKPACK ? "back" : makerBench ? "recycle" : "merge";
            RedButton action = new RedButton(label(lastAction)) {
                @Override
                protected void onClick() {
                    if (section == Section.BACKPACK) {
                        switchTo(null);
                        return;
                    }
                    hide();
                    if (makerBench) MakerBot.render();
                    else GameScene.show(new WndLeonard(new ItemSprite(ItemSpriteSheet.UPGRADE_BENCH, null),
                            label("merge"), SpacebaseRun.hero, false));
                }
            };
            action.setRect(0, y, width, rowHeight - 2);
            add(action);
            return;
        }

        RedButton back = new RedButton(label("back")) {
            @Override
            protected void onClick() {
                switchTo(section.parent);
            }
        };
        back.setRect(0, 0, back.reqWidth() + 4, HEADER_HEIGHT - 2);
        add(back);

        RenderedTextMultiline header = PixelScene.renderMultiline(6);
        header.text(label("header", categoryName(section), SpacebaseRun.parts), (int) (width - back.right() - 4));
        header.setPos(back.right() + 3, 2);
        add(header);

        ScriptPane list = new ScriptPane(new Component()) {
            @Override
            public void onClick(float x, float y) {
                int row = (int) (y / ROW_HEIGHT);
                if (y >= 0 && row < recipes.size()) inspect(recipes.get(row));
            }
        };
        for (Recipe recipe : WorkshopCatalog.recipes()) {
            if (recipe.section != section || Level.blocksItem(recipe.item)) continue;

            int y = recipes.size() * ROW_HEIGHT;
            recipes.add(recipe);
            Component content = list.content();
            ColorBlock divider = new ColorBlock(width - 3, 1, 0xFF444444);
            divider.y = y;
            content.add(divider);

            Item item = recipe.item;
            ItemSprite icon = ItemSprite.forShop(item);
            icon.x = 2;
            icon.y = y + (ROW_HEIGHT - icon.height) / 2f;
            content.add(icon);

            RenderedTextMultiline name = PixelScene.renderMultiline(7);
            name.text(Messages.titleCase(item.trueName()), width - 24);
            name.setPos(21, y + 3);
            content.add(name);

            RenderedTextMultiline price = PixelScene.renderMultiline(6);
            price.text(status(recipe), width - 24);
            price.setPos(21, y + ROW_HEIGHT - 9);
            if (canBuild(recipe)) price.hardlight(TITLE_COLOR);
            content.add(price);
        }
        list.content().setSize(width, recipes.size() * ROW_HEIGHT);
        add(list);
        list.setRect(0, HEADER_HEIGHT, width, height - HEADER_HEIGHT);
    }

    private String status(Recipe recipe) {
        if (recipe.deck > Statistics.deepestFloor) return label("locked", recipe.price, recipe.deck);
        if (recipe.alreadyOwned(SpacebaseRun.hero)) return label("owned", recipe.price);
        if (recipe.alreadyGenerated()) return label("unavailable", recipe.price);
        return label("parts", recipe.price);
    }

    private boolean canBuild(Recipe recipe) {
        return SpacebaseRun.hero.isAlive()
                && SpacebaseRun.level.heaps.get(bench.pos) == bench
                && (SpacebaseRun.hero.pos == bench.pos || SpacebaseRun.level.adjacent(SpacebaseRun.hero.pos, bench.pos))
                && Statistics.deepestFloor >= recipe.deck && SpacebaseRun.parts >= recipe.price
                && !recipe.alreadyOwned(SpacebaseRun.hero) && !recipe.alreadyGenerated()
                && !Level.blocksItem(recipe.item);
    }

    private void inspect(Recipe recipe) {
        String name = Messages.titleCase(recipe.item.trueName());
        String details = status(recipe) + "\n\n" + recipe.item.desc();
        if (!canBuild(recipe)) {
            GameScene.show(new WndTitledMessage(ItemSprite.forShop(recipe.item), name, details));
            return;
        }
        GameScene.show(new WndOptions(name, details, label("build"), label("cancel")) {
            @Override
            protected void onSelect(int index) {
                if (index != 0 || !canBuild(recipe)) return;
                Hero hero = SpacebaseRun.hero;
                Item item = recipe.item;
                SpacebaseRun.parts -= recipe.price;
                if (!item.doPickUp(hero)) {
                    SpacebaseRun.parts += recipe.price;
                    GLog.w(label("full"));
                    return;
                }
                item.identify();
                if (item instanceof HunterScanner) {
                    ((HunterScanner) item).recordPurchasePrice(recipe.price);
                }
                if (item instanceof EquippableModule) {
                    Generator.removeEquippableModule((EquippableModule) item);
                }
                switchTo(section);
            }
        });
    }

    private void switchTo(Section category) {
        hide();
        GameScene.show(new WndWorkshop(bench, category));
    }

    private String categoryName(Section category) {
        return label(category.name().toLowerCase(Locale.ROOT));
    }

    private String label(String key, Object... args) {
        return Messages.get(WndWorkshop.class, key, args);
    }
}
