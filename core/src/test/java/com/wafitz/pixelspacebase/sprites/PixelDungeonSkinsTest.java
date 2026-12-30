package com.wafitz.pixelspacebase.sprites;

import com.wafitz.pixelspacebase.Assets;
import com.wafitz.pixelspacebase.SpacebaseRun;
import com.wafitz.pixelspacebase.actors.hero.Hero;
import com.wafitz.pixelspacebase.actors.mobs.npcs.WeakClone;
import com.wafitz.pixelspacebase.items.armor.PrisonJumpsuit;
import com.wafitz.pixelspacebase.levels.Level;
import com.wafitz.pixelspacebase.levels.PixelDungeonLevel;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PixelDungeonSkinsTest {
    @Test
    public void cloneKeepsJumpsuitRowAndAcceptsAlternateVisitSprite() {
        Hero hero = new Hero();
        hero.belongings.armor = new PrisonJumpsuit();
        WeakClone clone = new WeakClone();
        clone.duplicate(hero);
        assertEquals(7, clone.tier);
        // Stand in for the visit skin without loading Android textures.
        clone.spriteClass = MobSprite.class;
        assertEquals(MobSprite.class, clone.sprite().getClass());
    }

    @Test
    public void shieldsKeepTheirIconsWhileTheEmptySlotUsesTheDungeonPlaceholder() throws Exception {
        Level previous = SpacebaseRun.level;
        java.lang.reflect.Field identity = SpacebaseRun.class.getDeclaredField("rescueLevelIdentity");
        identity.setAccessible(true);
        String previousIdentity = (String) identity.get(null);
        try {
            SpacebaseRun.level = new PixelDungeonLevel();
            SpacebaseRun.selectRescueLevel("dungeon_1");
            assertEquals(Assets.PD_ITEMS, PixelDungeonSkins.itemSheet(ItemSpriteSheet.WEAPON_HOLDER));
            assertEquals(5, PixelDungeonSkins.itemFrame(ItemSpriteSheet.WEAPON_HOLDER));
            for (int shield : new int[]{ItemSpriteSheet.ULTON_SHIELD, ItemSpriteSheet.GNOLLSHIELD}) {
                assertEquals(Assets.ITEMS, PixelDungeonSkins.itemSheet(shield));
                assertEquals(shield, PixelDungeonSkins.itemFrame(shield));
            }
        } finally {
            SpacebaseRun.selectRescueLevel(previousIdentity);
            SpacebaseRun.level = previous;
        }
    }
}
