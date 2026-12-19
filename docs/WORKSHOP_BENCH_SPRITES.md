# Workshop bench sprites

Workshop fixtures use individual 64 x 64 item-atlas frames in `core/src/main/assets/items.png`:

| Object | Atlas column | Atlas row | Constant |
| --- | ---: | ---: | --- |
| Upgrade bench | 8 | 1 | `UPGRADE_BENCH` |
| Workbench (`MAKER_BENCH`) | 9 | 1 | `BREAKDOWN_BENCH` |
| Plasmid Vending Machine | 12 | 1 | `PLASMID_VENDOR` |
| Mods Station | 13 | 1 | `MODS_STATION` |
| Kitchenette | 14 | 1 | `KITCHENETTE` |
| Recycle Bin | 15 | 1 | `RECYCLE_BIN` |

Columns and rows are zero-based. The command terminal remains at column 2, row 1. Standalone sprites are in `art/workshop-benches/` for further edits.

The Upgrade Bench is a low steel worktable with a vise and a cyan upward chevron. The Workbench has an amber hopper and a parts tray. The other stations show coloured injectors, a cyan circuit board, a steaming microwave and a green recycling bin. Each logical pixel covers a 4 × 4 block in the atlas.
