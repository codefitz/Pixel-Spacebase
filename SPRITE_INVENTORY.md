# Sprite Inventory

Checked against the v1.0.8 beta sprite classes and packaged assets. See the [sprite audit](docs/SPRITE_AUDIT.md) for comparisons and the [frame reference](docs/SPRITE_FRAME_REFERENCE.md) for playback order.

The [v1.0.8 sprite archive](art/archive/v1.0.8-unused-assets/sprites/) holds standalone item icons, the Loader SVG and animation strips for Hunter, Hoverpod and teleport pads. The artwork installers write these files separately from the runtime sheets. Keep the class-specific Hoverpod sheets, vacuum variants and Pixel Dungeon skins packaged.

Column notes

- `Sheet px` is the actual PNG size.
- `Frame px` is the physical PNG frame size. Divide by four for logical dimensions, except for native-resolution assets marked 1×.
- `Grid` and `Frames in sheet` are calculated from `Sheet px / Frame px`, rounded down.
- `Unique frame indexes used` counts each selected index once per row in this table, including variant offsets.
- Many sheets have spare pixels because the original art sheets are wider than the exact animation frames used by the class.

## Shared / Dynamic Sheets

For each `<class>` use `commander`, `dm3000`, `shapeshifter` or `captain`. Base atlases, class armour and all 11 weapon forms have matching `vacuum/` sheets. Grid counts are per file. Hunter uses row 3 and inventory slots 162 and 170. Hoverpod uses row 4 for portraits and slot 163 in inventory. See the [Hunter](docs/hunter-suit-artwork.md) and [Hoverpod](docs/hoverpod-artwork.md) artwork notes for earlier versions.

| Sprite use | Asset | Sheet px | Frame px | Grid | Frames in sheet | Notes |
|---|---:|---:|---:|---:|---:|---|
| `HeroSprite` commander | `commander.png` | 1024x512 | 48x60 | 21x8 | 168 | Uses hero tier row offsets. |
| `HeroSprite` DM-3000 | `dm3000.png` | 1024x512 | 48x60 | 21x8 | 168 | Uses hero tier row offsets. |
| `HeroSprite` shapeshifter | `shapeshifter.png` | 1024x512 | 48x60 | 21x8 | 168 | Also used as the tier offset reference sheet. |
| `HeroSprite` captain | `captain.png` | 1024x512 | 48x60 | 21x8 | 168 | Uses hero tier row offsets. |
| Class armour | `class_armor_<class>.png` | 1344x64 | 64x64 | 21x1 | 21 | Tier 6 including campaign portraits and clones. |
| Piloted Hoverpod | `hoverpod_<class>.png` | 1680x80 | 80x80 | 21x1 | 21 | 20 logical pixels square. |
| Heavy Loader | `loader_<class>.png` | 768x336 | 192x112 | 4x3 | 12 | Scaled by 20/28 on both axes. |
| Shapeshifter arms | `shapeshifter_forms/<form>.png` | 1344x480 | 64x60 | 21x8 | 168 | Arm and body share a frame. |
| Weapon overlays | `hero_weapons.png` | 256x128 | 32x32 | 8x4 | 32 | Slots 0–29 populated. |
| `CloneSprite` | hero class sheet | 1024x512 | 48x60 | 21x8 | 168 | Campaign rows 0–5 and 7 (jumpsuit). Uses poses 0–7 and 13–15. |
| `ItemSprite` | `items.png` | 1024x2048 | 64x64 | 16x32 | 512 | 203 distinct named cells. |
| Visit heroes | `pixel_dungeon/warrior.png`, `mage.png`, `rogue.png`, `ranger.png` | 256x128 | 12x15 | 21x8 | 168 | 1×. Rows 0–6. |
| Visit items | `pixel_dungeon/items.png` | 128x256 | 16x16 | 8x16 | 128 | 1×. Unmapped items keep their station artwork. |

## Character / Mob Sprites

| Sprite class | Asset | Sheet px | Frame px | Grid | Frames in sheet | Unique frame indexes used | Notes |
|---|---:|---:|---:|---:|---:|---:|---|
| `AlienSprite` | `alien_colonist.png` | 16x16 | 16x16 | 1x1 | 1 | 1 | 1×. |
| `CaptainBossSprite` | `class_armor_captain.png` | 1344x64 | 64x64 | 21x1 | 21 | 13 | Frames 0–7 and 13–17. |
| `CellTerminalSprite` | `cell_terminal.png` | 64x64 | 64x64 | 1x1 | 1 | 1 | |
| `DecontaminationStationSprite` | `decontamination_station.png` | 16x16 | 16x16 | 1x1 | 1 | 1 | 1×. |
| `HullListenerSprite` | `hull_listener.png` | 448x64 | 64x64 | 7x1 | 7 | 7 | Strike starts at 6. |
| `CompactorLevel.PlateSprite` | `compactor_panel.png` | 64x64 | 64x64 | 1x1 | 1 | 1 | |
| `RestoredShapeshifterSprite` | `shapeshifter.png` | 1024x512 | 48x60 | 21x8 | 168 | 1 | Frame 0. |
| `AcidicSprite` | `scorpio.png` | 1024x256 | 72x68 | 14x3 | 42 | 11 | Sheet dimensions are not an exact multiple of frame size. |
| `AlbinoSprite` | `xenomorph.png` | 1024x256 | 64x60 | 16x4 | 64 | 15 | Sheet dimensions are not an exact multiple of frame size. |
| `JawarScavengerSprite` | `jawar.png` | 624x312 | 48x52 | 13x6 | 78 | 13 | Frames 13–25. |
| `OuterColonyShockTrooperSprite` | `outer_colony_shock_trooper.png` | 528x128 | 48x64 | 11x2 | 22 | 11 |  |
| `BreachMoteSprite` | `breach_mote.png` | 200x48 | 40x48 | 5x1 | 5 | 5 | Hover, strike and dissipation. |
| `BurningFistSprite` | `burning_fist.png` | 728x104 | 104x104 | 7x1 | 7 | 7 | Cinder Angel. |
| `ConfusedShapeshifterSprite` | `confused_shapeshifter.png` | 1024x64 | 64x64 | 16x1 | 16 | 10 |  |
| `ContainmentEchoSprite` | `containment_echo.png` | 256x64 | 64x60 | 4x1 | 4 | 4 | Sheet dimensions are not an exact multiple of frame size. |
| `ContainmentMassSprite` | `containment_mass.png` | 880x96 | 88x96 | 10x1 | 10 | 10 | Breach Child. |
| `MaintenanceCrawlerSprite` | `maintenance_crawler.png` | 1024x128 | 64x64 | 16x2 | 32 | 14 |  |
| `DM300Sprite` | `dm300.png` | 1024x128 | 88x80 | 11x1 | 11 | 9 | Sheet dimensions are not an exact multiple of frame size. |
| `DM800Sprite` | `dm800.png` | 320x264 | 80x88 | 4x3 | 12 | 12 | Hunter-killer chrome endoskeleton; idle, walk, melee, laser charge/fire, and shutdown poses. |
| `DroneSprite` | `drone.png` | 1024x64 | 64x64 | 16x1 | 16 | 11 |  |
| `ElementalSprite` | `elemental.png` | 1024x128 | 48x56 | 21x2 | 42 | 14 | Sheet dimensions are not an exact multiple of frame size. |
| `EyeSprite` | `eye.png` | 1024x128 | 64x72 | 16x1 | 16 | 10 | Sheet dimensions are not an exact multiple of frame size. |
| `FacehuggerSprite` | `facehugger.png` | 1024x64 | 64x64 | 16x1 | 16 | 10 |  |
| `FeralShapeshifterSprite` | `feral_shapeshifter.png` | 1024x64 | 80x56 | 12x1 | 12 | 11 | Sheet dimensions are not an exact multiple of frame size. |
| `ArmoredCrawlerSprite` | `maintenance_crawler.png` | 1024x128 | 64x64 | 16x2 | 32 | 14 |  |
| `BithAcolyteSprite` | `bith_acolyte.png` | 1024x64 | 48x64 | 21x1 | 21 | 15 | Sheet dimensions are not an exact multiple of frame size. |
| `QuartermasterSprite` | `quartermaster.png` | 256x64 | 48x56 | 5x1 | 5 | 4 | Sheet dimensions are not an exact multiple of frame size. |
| `HolodeckMonarchSprite` | `holodeck_monarch.png` | 1024x64 | 64x64 | 16x1 | 16 | 16 |  |
| `HolodeckLegionarySprite` | `holodeck_legionary.png` | 288x192 | 96x96 | 3x2 | 6 | 6 | Roman-style hard-light projection; 24x24 logical frames at 4x pixel scale. |
| `HologramSprite` | `hologram.png` | 512x64 | 56x60 | 9x1 | 9 | 8 | Sheet dimensions are not an exact multiple of frame size. |
| `HoodedRaiderCommanderSprite` | `outer_colony_scout.png` | 1024x128 | 48x60 | 21x2 | 42 | 11 | Shared sheet with `OuterColonyScoutSprite`. |
| `ImpSprite` | `npc2.png` | 288x64 | 48x56 | 6x1 | 6 | 5 | Sheet dimensions are not an exact multiple of frame size. |
| `JedaKnightSprite` | `jeda_knight.png` | 1088x128 | 64x64 | 17x2 | 34 | 17 | Frames 0–16. |
| `LarvaSprite` | `larva.png` | 512x32 | 48x32 | 10x1 | 10 | 9 | Transparent frame 8 accompanies the death splash. |
| `LeonardSprite` | `leonard.png` | 256x64 | 52x64 | 4x1 | 4 | 4 | Sheet dimensions are not an exact multiple of frame size. |
| `MakerBotSprite` | `maker_bot.png` | 128x64 | 56x56 | 2x1 | 2 | 1 | Sheet dimensions are not an exact multiple of frame size. |
| `MaskedPrisonerSprite` | `masked_prisoner.png` | 616x64 | 56x64 | 11x1 | 11 | 11 | Standard prisoner. |
| `NewbornElementalSprite` | `elemental.png` | 1024x128 | 48x56 | 21x2 | 42 | 14 | Sheet dimensions are not an exact multiple of frame size. |
| `OldWarBotSprite` | `old_war_bot.png` | 864x180 | 48x60 | 18x3 | 54 | 16 | Sheet dimensions are not an exact multiple of frame size. |
| `OuterColonyPsionSprite` | `outer_colony_psion.png` | 1008x60 | 48x60 | 21x1 | 21 | 16 | Hunter poses, alien violet armour and acid-green accents. |
| `OuterColonyScoutSprite` | `outer_colony_scout.png` | 1024x128 | 48x60 | 21x2 | 42 | 11 | Sheet dimensions are not an exact multiple of frame size. |
| `QueenXenoSprite` | `queen_xeno.png` | 512x256 | 64x68 | 8x3 | 24 | 14 | Frames 0–6 and festive 8–14. |
| `ReplicatorSwarmSprite` | `replicator_swarm.png` | 1024x64 | 64x64 | 16x1 | 16 | 15 |  |
| `RotHeartSprite` | `rot_heart.png` | 512x64 | 64x64 | 8x1 | 8 | 8 |  |
| `RotLasherSprite` | `rot_lasher.png` | 336x64 | 48x64 | 7x1 | 7 | 7 | |
| `RottingFistSprite` | `rotting_fist.png` | 728x104 | 104x104 | 7x1 | 7 | 7 | Verdigris Angel. |
| `RupturedCrewSuitSprite` | `ruptured_crew_suit.png` | 1008x60 | 48x60 | 21x1 | 21 | 16 | Spacesuit poses with empty, visorless helmet. |
| `ScorpioSprite` | `predator.png` | 288x204 | 72x68 | 4x3 | 12 | 11 | Masked alien predator; idle, shoulder-launcher attack, walk and death poses. Acidic variant retains the old sheet. |
| `SeniorSprite` | `jeda_knight.png` | 1088x128 | 64x64 | 17x2 | 34 | 17 | Frames 17–33. |
| `ShieldedShockTrooperSprite` | `outer_colony_shock_trooper.png` | 528x128 | 48x64 | 11x2 | 22 | 11 | Shared sheet with `OuterColonyShockTrooperSprite`. |
| `SignalLeechSprite` | `signal_leech.png` | 192x180 | 48x60 | 4x3 | 12 | 11 | Molten plasma bug; transparent padding; final cell unused. |
| `SignalSirenSprite` | `signal_siren.png` | 240x180 | 48x60 | 5x3 | 15 | 13 | Floating jellyfish-like alien; last two cells unused. |
| `SiphonDroneSprite` | `siphon_drone.png` | 512x64 | 60x60 | 8x1 | 8 | 7 | Sheet dimensions are not an exact multiple of frame size. |
| `StationCatSprite` | `station_cat.png` | 320x64 | 40x64 | 8x1 | 8 | 8 |  |
| `SurvivorSprite` | `npc.png` | 416x192 | 52x64 | 8x3 | 24 | 4 | Default appearance. |
| `SurvivorSprite` | `npc2.png` | 288x64 | 48x64 | 6x1 | 6 | 4 | Alternate appearance. Imp uses a shorter cell. |
| `JawarSprite` | `jawar.png` | 624x312 | 48x52 | 13x6 | 78 | 13 | Frames 0–12. |
| `ToughXenoSprite` | `xenomorph.png` | 1024x256 | 64x60 | 16x4 | 64 | 15 | Sheet dimensions are not an exact multiple of frame size. |
| `TurretSprite` | `turret.png` | 512x64 | 56x60 | 9x1 | 9 | 8 | Sheet dimensions are not an exact multiple of frame size. |
| `YSprite` | `y.png` | 256x64 | 48x56 | 5x1 | 5 | 5 |  |
| `UndeadSprite` | `undead.png` | 1024x64 | 48x64 | 21x1 | 21 | 17 | Sheet dimensions are not an exact multiple of frame size. |
| `WarMachineSprite` | `war_machine.png` | 1024x64 | 64x64 | 16x1 | 16 | 14 |  |
| `WaterThingSprite` | `water_thing.png` | 1024x64 | 48x64 | 21x1 | 21 | 15 | Sheet dimensions are not an exact multiple of frame size. |
| `XenomorphSprite` | `xenomorph.png` | 1024x256 | 64x60 | 16x4 | 64 | 15 | Sheet dimensions are not an exact multiple of frame size. |

## Pixel Dungeon actors

`PixelDungeonMobSprite` uses these 1× files under `pixel_dungeon/`. See the [visit mapping](docs/artwork/pixel-dungeon/README.md) for actor selection.

| Appearance | Asset | Sheet px | Frame px | Grid | Frames in sheet | Unique frame indexes used |
| --- | --- | --- | --- | --- | --- | --- |
| Shopkeeper | `pixel_dungeon/shopkeeper.png` | 32x16 | 14x14 | 2x1 | 2 | 2 |
| Pet | `pixel_dungeon/pet.png` | 128x16 | 16x16 | 8x1 | 8 | 7 |
| Sheep | `pixel_dungeon/sheep.png` | 64x16 | 16x15 | 4x1 | 4 | 4 |
| Rat | `pixel_dungeon/rat.png` | 256x32 | 16x15 | 16x2 | 32 | 15 |
| Crab | `pixel_dungeon/crab.png` | 256x16 | 16x16 | 16x1 | 16 | 14 |
| Gnoll | `pixel_dungeon/gnoll.png` | 256x16 | 12x15 | 21x1 | 21 | 11 |
