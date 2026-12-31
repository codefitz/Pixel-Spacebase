# Sprite audit · v1.0.8 beta

The audit started at `f15b0044`. The comparison sheets below show the corrected assets and [frame geometry](SPRITE_FRAME_REFERENCE.md).

[Inventory](artwork/sprite-audit/inventory.png) · [Walk and attack poses](artwork/sprite-audit/motion.png) · [Frame edges](artwork/sprite-audit/edges.png) · [Actors](artwork/sprite-audit/actors.png) · [Five sectors](artwork/sprite-audit/sectors.png)

## Inherited Pixel Dungeon artwork

At `45b503bf`, **21 of the 161 PNGs outside the rescue folder** still match whole images from the Shattered Pixel Dungeon fork. Some supply only a small detail, such as the clouds during descent. Several of the most recognisable leftovers are inside edited sheets and fall outside that count.

### Title and hero selection

The main menu draws the logo and stars from [title.png](../core/src/main/assets/title.png) and skips the embedded slogan. Add a unique `<item>` to `title_taglines` in [strings.xml](../core/src/main/res/values/strings.xml) to expand the rotation. Each launch chooses a random line excluding the previous one. Returning to the menu keeps the same line.

The old Pixel Spacebase lettering at the top of `banners.png` has no active caller. On the hero selection screen, `StartScene` now shows **Choose Your Hero** in the current logo’s blue and gold lettering. It occupies the existing 128×21 `SELECT_YOUR_HERO` slot.

### Boss Slain banner

The [victory banner](../core/src/main/assets/banners.png) now pairs cyan lettering and striped rails with the red Game Over design. It replaces the sword and stone lettering in the existing 128×35 logical slot. `GameScene.bossSlain()` shows it when the hero survives a boss victory.

### Approved artwork

| Where it appears | Artwork retained |
| --- | --- |
| Plasma anomaly on decks 13–14, 16–19 and 22, and the Quartermaster quest's plasma spark | [Both rows](../core/src/main/assets/elemental.png) are the original fire elementals with faces. |
| Acid-spitter cannon on decks 23–24 | [AcidicSprite](../core/src/main/java/com/wafitz/pixelspacebase/sprites/AcidicSprite.java) uses the green scorpion on [frames 14–24](../core/src/main/assets/scorpio.png) when `Bestiary.mutable` rolls the rare variant. |
| Unhelmeted Commander dying in armour rows 0 and 2 | [Poses 8–12](../core/src/main/assets/commander.png) in both rows match the original falling skull exactly. |

### Escape Pod Override (legacy and playtest only)

The [large image](../core/src/main/assets/escape_pod_override.png) and [item 46](../core/src/main/assets/items.png) match the Amulet of Yendor. **Skip the redraw for fresh runs.** [Deck 26](../core/src/main/java/com/wafitz/pixelspacebase/levels/LastLevel.java) launches from the bay through [EscapePodScene.launch](../core/src/main/java/com/wafitz/pixelspacebase/scenes/EscapePodScene.java), which switches straight to `LaunchScene` without displaying the override.

Old saves can retain a collected override. Restoring an untouched pedestal replaces it with the bay. God Mode can also supply the item under Quest items. Its pickup and End action can show the large image, as can the old rescue cradle stabilization ending gated by `amuletObtained`. Keep the assets while those paths remain supported.

### Keep or review in context

| Artwork | Where it appears | Recommendation |
| --- | --- | --- |
| [DM-300](../core/src/main/assets/dm300.png) | Deck 15 before earning the third boss badge, unless playing DM-3000. Otherwise the boss is DM-800. | Keep the tracked robot unless the aim is to retire every recognisable returning character. It fits the station machinery. |
| [Larva](../core/src/main/assets/larva.png) | Reactor grubs beside inactive vents on decks 22–24. The older `ContainmentMass.Larva` class also refers to it. | Keep the grub shape. Add a reactor glow if it needs to stand out on black floors. |
| [Active holodeck](../core/src/main/assets/holodeck_tiles_active.png) | Deck 20 while Caesar's simulation is running. 37 of 54 nonempty cells match the old city atlas, including stone walls, carpet, statues and bookshelves. | The historical setting fits. Review the masonry and doors if the arena should look more Roman. The [powered-down sheet](../core/src/main/assets/holodeck_tiles_powered_down.png) has no exact cell matches. |
| Water and chasms | `water0.png` and `water1.png` supply Maintenance and Security, including their boss maps. The dark maze also selects `water0.png`. `water4.png` belongs to the fallback `DeadEndLevel`. | Keep the approved sectors. Command uses `command_plasma.png`. The only exact 16×16 match in the five main terrain sheets is solid black cell 0 in sectors 1, 2, 3 and 5. The Security arena also has this cell. |
| [Item sheet](../core/src/main/assets/items.png) | Besides 46, exact matches are 4 (unknown catalogue item), 392 (seasonal candy cane), 401 (dust) and 404 (pickaxe). | Keep the question mark and candy cane. No active item assignment found for 401 or 404. The thermal rockbreaker uses the separate `PICK_AXE` slot. |
| [Small](../core/src/main/assets/buffs.png) and [large](../core/src/main/assets/large_buffs.png) status icons | HUD, hero panel and buff details. Both sizes match at 28 of 43 named indices, covering fire, poison, hunger, blindness and other effects. | Keep familiar symbols. For a later UI pass the indices are 2–10, 12, 15–19, 22, 25–29, 33–34 and 38–42. Knockout (29) matches old cell 30. |
| `consumable_icons.png` and `spell_icons.png` | Plasmid and upgrade corner marks in `ItemSlot`. Floating food, map, charge, mastery and berserk indicators in `EffectSprite`. | Keep the small cues. Consider a terminal symbol for the open mastery book if revising the Training Manual. |
| `icons.png`, `locked_badge.png`, `shadow.png` | Sleep and alert above actors, resume indicator, locked achievements and window shadows. The WATA crop also matches but has no direct caller. | Keep. The 64 achievement cells in `badges.png` have all changed. |
| `effects.png`, `specks.png`, `surface.png` | Combat effects, particles and two cloud strips during launch descent. | Keep. Only the clouds from the old surface scene are selected. |
| `font1x.png`, `font2x.png`, `pixel_font.png`, `pixelfont.ttf` | Bitmap fonts in `PixelScene`. Rendered text defaults to bold condensed sans serif. Only the classic font setting selects the TTF. | Keep for legibility and layout. The TTF is byte-identical and counted separately from PNGs. |

### Packaged leftovers and deliberate reuse

- **Rescue visits.** All 13 files under `pixel_dungeon/` match the [pinned manifest](artwork/pixel-dungeon/manifest.json) by SHA-256. Keep the [visit skins](artwork/pixel-dungeon/README.md) intact.
- **No normal spawn or placement found.** `undead.png` is still the skeleton strip. Caesar's summoned `Undead` selects `HolodeckLegionarySprite`. The old halls sheet in `custom_tiles/alien_planet_tiles.png` belongs to a legacy overlay removed by `SecurityBossLevel`. The current alien colony uses the separate root file. `custom_tiles/weak_floor.png` belongs to an old room type excluded from restored specials. Check save compatibility before removing any of these.
- **Unused part of a live sheet.** Cells 3–5, 11–13 and 19–21 in `custom_tiles/security_quests.png` match the old prison quest rubble. `RitualSitePainter` selects only the new left-hand 3×3 marker.
- **Changed artwork with familiar outlines.** The Outer Colony scout, Jawar, war machine and feral shapeshifter retain silhouettes from the gnoll, thief, golem and Goo respectively. The Commander and Captain also share some hero poses. These are visual review candidates if the goal extends to recognisable shapes. Their changed pixels are excluded from the exact matches.

### Comparison method

Compared the 174 PNGs in `core/src/main/assets` with the local Pixel Dungeon source snapshot `842286d3`, Shattered Pixel Dungeon `v0.4.3c` (same PNGs as the Spacebase rollback `b7e2b712`) and the pinned visit assets. Whole-image comparisons used decoded RGBA at native or nearest-neighbour 4× scale, ignoring RGB under fully transparent pixels. All five Android launcher images differ from the fork. Frame checks used zero-based indices, the [sprite inventory](../SPRITE_INVENTORY.md), tile and item grids, and UI crop coordinates. Counts describe sheet contents. Appearance in play was traced through source, without a device run. Cropped, repainted or rearranged fragments may remain.

## Pixel Dungeon visits

- **Weak clones.** Single-Use Hologram Defence and Multiplicity can both spawn a clone. During a rescue, [WeakClone](../core/src/main/java/com/wafitz/pixelspacebase/actors/mobs/npcs/WeakClone.java) now accepts the friendly sheep sprite without casting it to a campaign clone. On the station, new clones copy the hero's artwork row, including row 7 for a prison jumpsuit. Class armour still sets the larger frame before placement.
- **Shields.** [PixelDungeonSkins](../core/src/main/java/com/wafitz/pixelspacebase/sprites/PixelDungeonSkins.java) keeps the Ulton Shield (115) and Imperial Shield (132) on the station sheet. Both previously used the empty weapon slot (dungeon frame 5). Of 203 named station cells, 141 now select 110 distinct dungeon cells and 62 retain station art. None select the transparent dungeon frame 119.
- **Contrast.** The Ulton Shield has a dark rim for bright Maintenance plates. The utility battery (10) has a pair of terminals and the powercell (11) has a light rim and yellow bolt for dark Command floors. All five sector palettes are unchanged.

![Station and rescue inventory icons with both shields distinct from the empty slot](artwork/sprite-audit/inventory.png)

## Movement and portraits

| Fix | What to look for |
| --- | --- |
| Hunter weapon arms | The Shapeshifter keeps the full width of all 11 forms, including the tips in pose 14. Ordinary Hunter suits keep their original crop. |
| Heavy Loader | The [packer](../scripts/PrepareLoaderSprites.java) gives the extended claw to punch pose 6 and excludes it from recoil pose 7 for all four pilots. |
| Class armour | [HeroSprite](../core/src/main/java/com/wafitz/pixelspacebase/sprites/HeroSprite.java) positions weapons separately for poses 13–15. The Captain's Disc and Commander's Brightsaber follow the hand in either direction. |
| Portraits | Standard portraits use all 12 columns, restoring the left edge on the Captain and DM-3000. Campaign class armour keeps its 16×16 portrait. |
| Flight | Pose 18 on the unhelmeted Commander and Captain uses a transparent top row in place of a repeated scanline. The feet and jets stay in place. |

![Full Hunter attacks, portrait edges and class armour flight poses](artwork/sprite-audit/edges.png)

## Verification

- The [sprite inventory](../SPRITE_INVENTORY.md) covers 688 frame selections across 70 actor variants. All fit. Larva death frame 8 is the only empty selection and accompanies a particle splash.
- The debug build and 314 unit tests passed. `java scripts/VerifyClassArmourArtwork.java` passed all 84 poses. Its preservation check compares the original Shapeshifter class row and all 21 dedicated poses, leaving unrelated armour rows independent.
- A temporary Android emulator test checked all 203 icons, both shield inventory and quickslot views, 32 portraits and fresh and bundle-restored clones in station, rescue and return states. It checked 132 Hunter attack frames across the 11 forms, three poses, two directions and both atmosphere settings.
- Offscreen Android rendering confirmed matching mirrored silhouettes for the Captain and Commander attacks, plus 16 Loader punch and recoil combinations and four class flight poses.

## Sprite consistency pass

The DM-800 and masked prisoner now have broader heads in their upright poses. The three metal suits, including helmeted variants, use larger blocks of colour, shared shadow tones and distinct highlights for red plating, white ceramic and brass. The pilots retain their original faces. The prisoner's translucent collapse and the suits' propulsion effects retain their original pixels.

The [lineup](artwork/sprite-audit/lineup.png) compares the earlier artwork above with the installed sprites below. The Scout and Jeda Knight are unchanged. The pass preserves the bottom edge of all 149 frames across eight runtime sheets. The original artwork installers predate this pass and will overwrite the refinements if rerun.

## Remaining release checks

The [sector sheet](artwork/sprite-audit/sectors.png) uses a uniform 47% black overlay for the lower panels. Check contrast under live lighting and portrait placement in the HUD. The earlier emulator checks restored individual clones. The [release check](../PLAN.md#beta-release-check) still includes resuming a complete saved visit with a clone alive and returning to the station.
