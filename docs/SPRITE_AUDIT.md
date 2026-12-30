# Sprite audit · v1.0.8 beta

The audit started at `f15b0044`. The comparison sheets below show the corrected assets and [frame geometry](SPRITE_FRAME_REFERENCE.md).

[Inventory](artwork/sprite-audit/inventory.png) · [Walk and attack poses](artwork/sprite-audit/motion.png) · [Frame edges](artwork/sprite-audit/edges.png) · [Actors](artwork/sprite-audit/actors.png) · [Five sectors](artwork/sprite-audit/sectors.png)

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
