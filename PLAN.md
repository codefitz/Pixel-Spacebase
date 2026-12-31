# v1.0.8 beta plan

The [v1.0.7 plan](docs/PLAN_v1.0.7_ARCHIVE.md) is archived. Save compatibility, endgame, balance, rescues, equipment and environment are complete and playtested. Older alpha saves are outside the beta scope.

## Artwork overhaul

- [x] Compare characters, equipment, enemies, icons and all five sectors at gameplay scale. See the [sprite audit](docs/SPRITE_AUDIT.md) for the comparison sheets and test results.
- [x] Fix the Pixel Dungeon weak clone crash and shield icons. Check inventory slots, quickslots and restored clones on Android.
- [x] Correct Hunter arm clipping, Loader claw remnants, portrait crops, class armour weapon positions and flight padding. Check both attack directions on Android.
- [x] Match proportions, perspective, pixel density, shading and material textures across the priority sprites in the audit. Keep each sector's palette distinct.

Use the [sprite inventory](SPRITE_INVENTORY.md), [tile map](docs/TILE_MAP_REFERENCE.md) and [tile sheet layout](docs/TILE_SHEET_LAYOUT.md) to track variants.

### Artwork refactor

- [x] Move weapon sprites to a dedicated sheet and draw the equipped weapon over the hero. Check [alignment across animation frames and armor types](docs/artwork/sprite-audit/weapon-poses.png).
- [x] [Archive 14 standalone sprite PNGs and the Loader SVG](art/archive/v1.0.8-unused-assets/sprites/) outside the packaged assets. Eleven PNGs match regions of `items.png`. The Hunter, Hoverpod and teleport pad strips differ from the current in-game sheets. The Loader SVG is editable source art.
- [ ] Split sprite sheets for easier manual editing. Group floor tiles by tile type and hero sprites by armor type.
- [x] Identify in-game artwork still unchanged from Pixel Dungeon and record where it appears and whether it needs updating in the [sprite audit](docs/SPRITE_AUDIT.md#inherited-pixel-dungeon-artwork).

### Sector tiles

| Sector | Direction |
| --- | --- |
| 1 · Maintenance | Approved. Keep as is. |
| 2 · Security | Approved. Keep as is. |
| 3 · Operations | Keep the existing art. Match water edges and corners to the surrounding floor. |
| 4 · Habitat | Keep the current detailing. Use warm cream walls inspired by the Millennium Falcon interior and Star Trek TNG corridors, with dark mauve floors. |
| 5 · Command | Give the sector a polished, high-contrast finish inspired by J.J. Abrams’ Star Trek interiors. Use glossy black floor tiles and off-white walls. Match plasma edges and corners to the new floor. |

- [x] Match Operations water edges and corners to the deck floor.
- [x] Recolour Habitat walls warm cream and deck plates dark mauve, preserving the existing detailing.
- [x] Redraw Command floors, walls and plasma transitions. Check straight edges, inside and outside corners and narrow strips in normal and low light.
- [x] Compare Security, Operations and Habitat side by side. Carry their shared designs into Command for doors, breaker switches, health and repair stations, exposed wiring panels, terminals and special rooms such as workshops. Match each interactive state so players can recognise it across sectors.
- [x] Design a new Command holo-statue subject while retaining the shared projector and hologram treatment.
- [x] Build the final boss arena as a Command bridge with a panoramic viewport, captain’s console, planetary hologram and twin plasma channels.

## Trash compactor death

- [x] On a fatal crush, show the frozen hero tumbling through space among spinning scraps of trash. Give the debris different speeds and rotations so it spreads out as it drifts away.
- [ ] Check that surviving a crush leaves play uninterrupted and that a fatal crush leads to the normal death screen and records the result once.

## Code cleanup and refactoring

- [ ] Run the unit suite before cleanup and investigate any remaining failures from the alpha.
- [ ] Remove confirmed dead code and simplify duplicated logic in small, behaviour-preserving changes. Rerun affected tests after each change.

## Beta release check

- [ ] Build the signed release APK. Start a fresh run, save, quit and resume on the same build. Check sprite contrast under live lighting, HUD portraits, weapon alignment in both directions and compactor death in the release build.
- [ ] Resume a Pixel Dungeon visit with a weak clone alive. Check its attack and both shields in the equipment and backpack views, then return to the station.

## Longer-term roadmap

- External save files with import and export.
- Custom skin asset uploads.
- Google Play integration.
- Add new achievements and redesign achievement icons.
