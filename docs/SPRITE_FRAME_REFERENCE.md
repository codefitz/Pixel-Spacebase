# Character sprite directions and frames

Use this map when editing the campaign hero and suit atlases, clones, and the Jeda Knight, Jeda Master, Roman Soldier and alien predator sheets. The filenames below refer to packaged PNGs in [the asset directory](../core/src/main/assets).

The [weapon alignment preview](artwork/sprite-audit/weapon-poses.png) shows the Commander with a Brightsaber facing right and the Captain with a Hunter Disc facing left. Each set shows unarmoured, uniform, space suit, Hunter, prison jumpsuit and class armour in order. Columns show poses 0–7 and 13–20. Death hides the weapon. Attack and zap finish on pose 0.

## Facing and indexing

- Draw the unflipped profile facing screen right, or slightly toward the viewer and to the right. [CharSprite.turnTo](../core/src/main/java/com/wafitz/pixelspacebase/sprites/CharSprite.java#L197) leaves the image unflipped when the destination or target is in a column to the right and mirrors it horizontally for a column to the left. Diagonals follow their horizontal component. Same-column actions retain the previous facing.
- Standing retains the current flip. Walking and fighting select an animation after setting facing, so both directions share the same frames. Keep the lead foot changes within a walk cycle and the weapon swing within an attack cycle consistent with that one base orientation.
- [TextureFilm](../pd-classes/src/main/java/com/watabou/noosa/TextureFilm.java) uses zero-based frames, left to right and then top to bottom. For a flat sheet with `C` columns, frame `n` is at column `n % C`, row `n / C` (integer division). The hero atlases first select an armour row, then number frames from zero within it.
- Dimensions are width × height. Logical pixels are the sizes passed to the game. The packed textures below use four physical PNG pixels per logical pixel.

## Hero and suit sheets

In filename patterns, `<class>` is `commander`, `captain`, `dm3000` or `shapeshifter`.

| Artwork | Packed PNG | Logical cell | PNG cell | Layout and runtime fit |
| --- | --- | --- | --- | --- |
| Base hero and ordinary armour | `<class>.png` | 12×15 | 48×60 | 1024×512 atlas. Each armour row starts at PNG y = tier × 60, and frame n starts at x = n × 48. Only columns 0–20 are used by the hero animations. |
| DM3000 astromech and Hunter | `<class>.png` | 12×15 | 48×60 | The astromech is DM3000 tier 2 (y = 120). Hunter is tier 3 (y = 180) for all classes. Hunter rendering insets one logical pixel on every edge, then scales the remaining 10×13 cell by 18/13 horizontally and 16/13 vertically. |
| Shapeshifter weapon arms | `shapeshifter_forms/<form>.png` | 16×15 | 64×60 | 21 poses per row. Hunter trims one logical pixel from the top and bottom, then applies the same scale to the full 16×13 span. See the [attack poses](artwork/sprite-audit/motion.png). |
| Separate weapon overlays | `hero_weapons.png` | 8×8 | 32×32 | 8 columns. The game flips the weapon with the hero and reflects its x position across the hero frame. DM-3000, weapon forms, vehicles, item forms and Pixel Dungeon visits skip this overlay. |
| Class armour | `class_armor_<class>.png` | 16×16 | 64×64 | 21 columns × 1 row. The tier-six campaign portrait uses frame 0 of this sheet. |
| Hoverpod | `hoverpod_<class>.png` | 20×20 | 80×80 | 21 columns × 1 row. This is the live piloted sheet. The base atlas tier-four frames supply compact portraits. |
| Heavy Loader | `loader_<class>.png` | 48×28 | 192×112 | 4 columns × 3 rows. Rendering scales both axes by 20/28. Preserve the wide gutter for claw extension. |
| Weak clone | Base hero or class-armour PNG | As above | As above | Uses the saved clone tier. Campaign tier six uses the dedicated class-armour sheet. |

[HeroSprite](../core/src/main/java/com/wafitz/pixelspacebase/sprites/HeroSprite.java) supplies the first two animation sets below. [CloneSprite](../core/src/main/java/com/wafitz/pixelspacebase/sprites/CloneSprite.java) supplies the third. Frame sequences are in playback order, including held and repeated poses.

| Animation | Base hero, Hunter, class armour and Hoverpod | Heavy Loader | Weak clone |
| --- | --- | --- | --- |
| Stand / idle | 0, 0, 0, 1, 0, 0, 1, 1 | 0, 1 | 0, 0, 0, 1, 0, 0, 1, 1 |
| Ground movement | 2, 3, 4, 5, 6, 7 | 2, 3, 4, 5 | 2, 3, 4, 5, 6, 7 |
| Attack | 13, 14, 15, 0 | 6, 7, 0 | 13, 14, 15, 0 |
| Zap | Attack sequence | Attack sequence | — |
| Death | 8, 9, 10, 11, 12, 11 | 10, 11 | 0 |
| Operate | 16, 17, 16, 17 | 8, 9, 8, 9 | — |
| Flight / jump | 18 | 0 | — |
| Read | 19, 20 (held), 19 | Operate sequence | — |

The ordinary campaign portrait samples logical columns 0–11 of the first cell. Prison jumpsuits use row 7 in the campaign and row 1 in the rescue. Base, class and weapon-form sheets have matching `vacuum/` variants. When the Shapeshifter takes item form, every action uses the selected item frame from the item atlas. The Pixel Dungeon rescue switches to [its own hero atlases](../core/src/main/java/com/wafitz/pixelspacebase/sprites/PixelDungeonSkins.java) with the standard hero pose sequence and native 1× cells.

## Enemy sheets

| Character and code | Packed PNG | Logical / PNG cell | Grid | Stand / idle | Ground movement | Attack and special poses | Death |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [Jeda Knight](../core/src/main/java/com/wafitz/pixelspacebase/sprites/JedaKnightSprite.java) | `jeda_knight.png` | 16×16 / 64×64 | 17×2 | 1, 0, 1, 2 | 11, 12, 13, 14, 15, 16 | 3, 4, 3, 4. Kick 5, 6, 5. | 1, 7, 8, 8, 9, 10 |
| [Jeda Master](../core/src/main/java/com/wafitz/pixelspacebase/sprites/SeniorSprite.java) | `jeda_knight.png` | 16×16 / 64×64 | 17×2 | 18, 17, 18, 19 | 28, 29, 30, 31, 32, 33 | 20, 21, 20, 21. Kick 22, 23, 22. | 18, 24, 25, 25, 26, 27 |
| [Roman Soldier](../core/src/main/java/com/wafitz/pixelspacebase/sprites/HolodeckLegionarySprite.java) | `holodeck_legionary.png` | 24×24 / 96×96 | 3×2 | 0, 1 | 0, 1, 2, 3, 4, 5 | 1, 2, 3 | 5, 4, 3 |
| [Alien predator](../core/src/main/java/com/wafitz/pixelspacebase/sprites/ScorpioSprite.java) | `predator.png` | 18×17 / 72×68 | 4×3 | 0 × 8, then 1, 2 repeated three times | 5, 5, 6, 6 | 0, 3, 4. Ranged zap uses the same sequence and launches a dart on completion. | 0, 7, 8, 9, 10 |

The Jeda Knight occupies the top row and the Master the bottom row of their shared sheet. The Roman Soldier reuses poses across all four animations and displays its 96×96 cells at 2/3 scale. Predator cell 11 is unused. Its acidic variant still uses the original `scorpio.png` through [AcidicSprite](../core/src/main/java/com/wafitz/pixelspacebase/sprites/AcidicSprite.java).

For art review, compare idle and movement silhouettes on a shared baseline, check the attack reach and muzzle position with both horizontal facings, and step through the affected poses in game. The frame mapping records what the game selects. Pose alignment and visual scale are checked in the release plan's in-game review.
