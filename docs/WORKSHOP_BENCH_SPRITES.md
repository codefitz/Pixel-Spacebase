# Workshop bench sprites

The Upgrade Bench and Salvage Station use their own 64 x 64 item-atlas frames in `core/src/main/assets/items.png`:

| Object | Atlas column | Atlas row | Constant |
| --- | ---: | ---: | --- |
| Upgrade bench | 8 | 1 | `UPGRADE_BENCH` |
| Salvage Station (`MAKER_BENCH`) | 9 | 1 | `BREAKDOWN_BENCH` |

Columns and rows are zero-based. The command terminal remains at column 2, row 1. Standalone sprites are in `art/workshop-benches/` for further edits.

The Upgrade Bench is a low steel worktable with a vise and a cyan upward chevron. The Salvage Station is an upright recycler with an amber hopper and a salvage tray. Both were generated using the item-atlas container row as a style reference, sampled at their 16 × 16 logical display size, then expanded to 64 × 64 with nearest-neighbour sampling for the atlas.
