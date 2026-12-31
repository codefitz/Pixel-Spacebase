# Tile Sheet Layout

Use this when requesting or planning tile art changes:

![Annotated tile sheet layout](tile-sheet-layout.png)

The image is generated from the canonical Maintenance sheet, `core/src/main/assets/tiles0.png`, but the same frame layout applies to every terrain sheet:

- `tiles0.png` - Maintenance
- `tiles1.png` - Security Block
- `tiles2.png` - Operations (Lower Engineering)
- `tiles3.png` - Habitation Ring
- `tiles4.png` - Command

## Important Notes

- Frame numbers are tile-sheet frame numbers, not always terrain IDs.
- `ENTRANCE` and `EXIT` are visually swapped in the sheet mapping:
  - Frame `7` is `EXIT`, the next-deck route.
  - Frame `8` is `ENTRANCE`, the previous-deck route.
- `SECRET_DOOR`, `HIDDEN_VENT`, `VENT`, and `INACTIVE_VENT` do not have unique base frames in `SpacebaseTilemap`; they reuse wall/floor frames plus discovery or overlay behavior.
- `WATER` uses the separate `water*.png` animated texture in gameplay. Frame `63` is still listed because `SpacebaseTilemap` maps water there for stitching/reference behavior.
- Frames `38-47` are alternate variants used by the tile renderer for visual variety.

## Habitat-specific floors

In `tiles3.png`, the dark mauve deck uses frame `1` and variants `38` and `47`. Warm cream walls use frames `4` and `40`, with decorated panels in `12` and `42`. Frame `19` places the arrival terminal on the Habitat transporter floor from `transporter_rooms.png` (frame `32`). Frames `64` and `65` retain the old transporter floor and wall. The Holodeck still uses the floor beneath its entrance. Frame `66` contains the original frame `1` artwork and supplies the changing-room dry floor, without random variants. Water and room fixtures retain their own visuals.

The changing-room fixtures now also use editable frames in `tiles3.png`:

| Frame (zero-based) | Artwork | Pixel origin (x, y) |
| --- | --- | --- |
| 66 | Bathroom floor | 128, 256 |
| 67 | Shower, first frame | 192, 256 |
| 68 | Lockers | 256, 256 |
| 69 | Steam vent grille | 320, 256 |
| 80–86 | Remaining shower frames | 0–384, 320 |

Each 64 × 64 frame renders at 16 × 16 game units. The shower cycles through frame 67 then 80–86 at 12 fps. Frames 48–63 provide transparent edges over the scrolling `shower_water.png` texture. `ChangingRoomArtwork` retains the original fixture designs for reference. Steam particles are emitted separately.

## Command

In `tiles4.png`, frames `1`, `38` and `47` vary the reflections on black deck plates. Frames `4` and `40` are off-white walls, with displays in `12` and `42`. Frame `16` also serves as scorched plating after plasma cools. The planetary hologram appears on the standard deck in `21` and on workshop stripes in `22`. Frames `28` and `29` are the locked and open escape hatches.

Frames `48–63` overlay the scrolling `command_plasma.png`. Start at `63` and subtract `1`, `2`, `4` and `8` for adjoining deck edges to the north, east, south and west respectively.

The final boss bridge uses the lower half of `tiles4.png`. The viewport starts at frame `64` (7 × 1), palms at `71` (1 × 1), the hologram at `73` (3 × 3), flower displays at `76` (2 × 2) and the captain's console at `80` (5 × 2). Each new row advances 16 frames. The layout in `DeepContainmentCoreLevel` positions the fixtures and keeps the plasma channels open to the north and south.

## Transporter rooms

`transporter_rooms.png` uses 64 × 64 frames in 16 columns. Security starts at 0, Engineering at 16, Habitat and the workshop at 32, and Containment at 48. Add the following offsets to the sector start.

| Offset | Artwork |
| --- | --- |
| 0–3 | Floor, wall, emitter bank, operator console |
| 4–12 | White disk in row-major order across a 3 × 3 floor area |
| 13 | Compact base for obstructed pads |
| 14–15 | Pulsing arrival and departure markers |
| 64–67 | Curved corners, top left through bottom right |
| 68–70 | Left, right and bottom rails |

Only the marked centre cell triggers travel. The room layer follows saved pad positions and falls back to the compact base when a fixture, hazard or wall interrupts the disk. Maintenance ladders and the escape hatch bypass the pad layer.
