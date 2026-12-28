# Targeted Release: v1.0.7

Open feature work and outstanding gameplay acceptance from v1.0.6 continue here. The [v1.0.6 release record and checklist](docs/PLAN_v1.0.6_ARCHIVE.md#release-preparation) track the completed implementation and the work needed to package that release.

## Follow-up Issues and Features

Use the `1.0.7-dev` debug build for normal damage and instant full-health revival in place with a charged Portal Tunneler in quickslot 3 and a Hoverpod in the backpack. DM3000 also starts with two utility batteries and a powercell. The debug build uses its own Android application ID and saves. Use a release build for clone consumption, final death, rescue defeat and ordinary starting-inventory checks.

- [ ] **Identify any remaining blank icons in the Pixel Dungeon rescue.** The current Android 37 debug build showed distinct backpack icons and tabs for Utility Kit, Ordnance Kit, Plasmid Kit and Blaster Holster in a staged Commander visit. All four hero appearances rendered in controlled visits. The original blank items were unspecified and did not reproduce in the sampled inventory.
  - Unmapped items now use their Spacebase icons instead of a faint generic placeholder. The atlas check and debug build passed. In the next playtest batch, check the utility battery, powercell, Portal Tunneler and pet carrier in the backpack and in a quickslot during the visit. Check known kit icons alongside them.
- [ ] **Verify portal tunneler use after SET and UNSET in game.** Added UNSET to clear the saved return coordinate without spending charge or requiring equipment; TUNNEL remains available with or without a marker. Corrected targeting/help text to explain random self-teleportation versus creature relocation, used value comparisons for actions, and defaulted saves without a marker field to unset. Three focused regression tests and debug/minified release builds passed. The full suite ran 136 tests with the same five previously recorded failures (two EclipseSaber tests, YRescueReturnCallback, YRescue ticket persistence and HoverpodArtwork). Code inspection did not reproduce SET disabling TUNNEL; confirm charged self-targeting, RETURN on the same/across decks, clearing/re-setting, quickslot use and save/reload on the affected save/device before closing the report. A 30 November Android 37 run with controlled saves confirmed charged self-targeting after SET and UNSET at one charge per use, same-deck RETURN, clearing and re-setting, quickslot activation, and cold reload retaining the marker and quickslot. A staged deck 6 load returned to the exact saved deck 1 tile. The originally affected save/device remains to be checked.
- [x] Scope additional paid services for Y's alien colony. Start with a mechanic for equipment malfunctions and a technician for DM3000 repairs. Prices below are provisional.
  - [x] **Equipment mechanic — 125 parts.** Clear a known malfunction or malfunctioning enhancement from one selected piece of equipment, including equipped gear. Reuse the applicable Repair Upgrade effects. Preserve item levels and leave identification to the existing specialist.
  - [x] **Robotics technician — 100 parts.** Restore DM3000 to full HP for the same price the doctor charges other heroes. Leave its power level, status effects and ammunition alone.
  - Both providers use the colony's resident interactions and artwork, confirm the price, and charge parts and one turn on success. They are placed on new and restored visits.
  - [ ] Verify both services in game, including cancellation, insufficient parts and repeat visits on a restored colony save.
- [x] Restyle Command with dark graphite plating, recessed red-alert lighting, status-coded doors and quieter plasma. The Command Core and final corridor share the updated palette.
  - [ ] Verify route and hazard legibility in game on Command decks and at the core, including in low light and on restored saves.
- [x] Simplify the Predator and Hunter suit sprites with flatter armour colours and clearer helmets at the existing sprite sizes.
  - [ ] Check both sprites at normal game scale, including the Predator's attack and the Hunter suit's flight animation.
- [x] Replace Yog Duza with the Breach Child, a child suspended inside a breach in the light. The Verdigris and Cinder Angels shield it while alive. An adjacent hit can trigger a repulsion pulse in place of spawning grubs; previously saved grubs can still load.
  - [x] Place one or two reactor grubs beside an inactive vent on newly generated Command decks 22–24. A wounded grub flees to the nearest reachable inactive vent.
  - [x] Add fragile Breach Motes to the final fight. The Child starts shedding them after it comes into view, one every two turns with at most two alive. Motes disappear after a hit or when the Child dies.
  - [ ] Verify the angels' size, attack animations and shielding, the Breach Child's repulsion and mote cadence, and grub escapes in game. Check a restored encounter and confirm victory opens the escape route.
- [x] Add an optional Deck 1 escape-pod airlock shortcut into the Breach Child arena, with a warning and a choice to turn back.
  - [x] Add a return door inside the arena. Retreating to Deck 1 while either angel survives melts the airlock shut for that run.
  - [ ] Playtest both dialogue choices, the return door, retreat before and after defeating the angels, and save/reload on both decks.
- [x] Merge different handheld melee weapons or different blasters at the Upgrade Bench. The equipped weapon stays equipped and takes the higher input level plus one. If neither is equipped, the higher-level weapon gains one level. At equal levels with neither equipped, the higher-tier melee weapon wins, then the first selection breaks any remaining tie. The confirmation names the weapon consumed and the resulting upgrade. Brightsaber + Darksaber still yields an Eclipse Saber.
  - [ ] Playtest mixed melee and blaster merges, cancellation, equipped weapons, holster and quickslot updates, and save/reload. Check balance when feeding low-tier weapons into a stronger weapon.
- [x] Add the Hull Listener, a blind enemy that tracks vibrations and marks a tile before a potentially lethal strike for 50% of maximum HP, rounded up. Eligible station decks can spawn one, capped at two appearances per run. Durability and evasion scale at spawn, with faster recovery on deeper decks.
  - [ ] Playtest hearing, the warning and dodge window, lethal damage, recovery, placement across depths, and save/reload during the wind-up.
- [x] Add the Hunter suit's required Biological Detector with its green icon. Find one near the entrance on the first deck where the Hunter suit drops as loot. Workshop crafting unlocks on Deck 11 or the first Hunter suit drop, whichever comes first.
- [x] Start all three Hunter scanners at 880 parts each. Add 10% of each recipe’s base price per sector reached after unlock, before crafting discounts.
  - [ ] Playtest the drop, recipe unlock and green life signs with the detector equipped in darkness.

## Decisions and Features to Scope

- [ ] **Scope the pixel-art overhaul.** List the assets to replace, agree the style and frame conventions, and split the work into reviewable batches using the sprite-direction map. Retain the original tribute artwork already archived for possible Easter eggs.

## Carried-over In-game Verification

Previous build and playthrough results are in the [v1.0.6 release record](docs/PLAN_v1.0.6_ARCHIVE.md#travel-rescues-and-saved-games).

### Equipment and Combat

- [ ] Confirm MELT on the previously affected save/device no longer loses a carried blaster or integrated launcher. The fresh-run emulator comparison did not reproduce the original loss; the new picker protection, cancellation and ordinary melee-weapon conversion were verified separately.
- [ ] Confirm the Hoverpod torch toggles through its action and worn-pod quickslot, uses normal torch range without batteries, survives saves/travel, and switches off on removal or destruction. Old saves should default to off.
- [ ] Check whether ordinary play supports the battery supply before the first powercell. In controlled Android 37 debug checkpoints, DM3000 reached critical power, drained one utility battery in one turn and gained accelerated blaster recharge. Newly generated decks 7 and 11 each contained one loose battery and a workshop stack of two. The deck 11 workshop offered a powercell for 3,000 parts. With staged funds, buying deducted 3,000 parts, fitting cleared critical power, and a cold reload retained the equipped cell. After removal, normal power depletion resumed. A 30 November fresh Android 37 run used 10 starting strength, standard starting gear and damage enabled. DM3000 defeated six xenomorphs, collected one loose battery, and reached deck 2 with 13/20 HP and zero parts. The deck 1 workshop offered two batteries for 150 parts. To isolate depletion, DM3000 waited on deck 2: critical power took the first HP at 20/20 and continued draining HP. At 9 HP, draining the loose battery cleared critical power immediately while HP stayed at 9. DM3000 then resumed exploring and fighting and reached 21/25 HP after nine total kills. A continuation from that checkpoint used the same build with damage enabled. DM3000 collected the loose battery on deck 2, reached deck 3 at 21/25 HP and deck 4 at 19/25 HP, and entered deck 4 with one utility battery in reserve and zero parts. It did not need to drain or buy a battery during the continuation. A chest changeling killed DM3000 on deck 4 while it was investigating a container for parts. A separate deck 11 fixture used 45 HP, 16 strength, a +3 Hunter Space Suit and spanner, spare batteries, food, grenades and 4,000 parts with combat damage enabled. The workshop charged 3,000 parts, equipping the powercell cleared critical power, and a cold reload retained both the armour and the equipped powercell. Battery supply and affordability through the first powercell still need verification.
- [ ] Check later ordinary decks, older saved inventory and stock, and sustained battery supply across normal combat to balance DM3000 before it finds a powercell. In a fresh Android 37 run, DM3000 generated one loose utility battery and two workshop batteries on each of decks 1 and 2. The deck 1 listing offered two for 150 parts. A fresh Commander deck 1 had one workshop battery and no loose battery. With damage enabled in the debug build, DM3000 picked up the loose battery, fired at a xenomorph, and drained the battery while adjacent to it. Draining consumed one battery and advanced the same one turn as waiting from the same save. The drain added an extra quarter charge over waiting and left three turns of accelerated recharge. The run used repositioned checkpoints for the pickup and stairs and retained the debug starting gear.
- [ ] Confirm DM3000's EXTRACT WATER repairs up to 5 HP per food serving without hunger, blaster charging or eating effects. Medigel must not heal it; CLEANSE/quickslots remove acid and fire, and droplets fill the container even while damaged. Focused Medigel emulator checks passed; include normal combat, travel and droplet collection in the broader playthrough.
- [ ] Review the remaining mirrored arm silhouettes during combat and deck travel across standard armour tiers.
- [ ] Confirm Shapeshifter quickslots preserve special-item and equipment actions while ordinary weapons/blasters remain throwable. Unknown caches must apply their effect immediately, consume one item and normal use time, and sort revealed grenades into ordnance without losing quantities, quickslots or stacks when the kit is full.
- [ ] Confirm Command decontamination stations appear near the entrance on new and restored decks. Rinsing takes one turn, clears acid/fire and leaves water on ordinary floors; Medigel extinguishing uses one charge without healing.
- [ ] Confirm Repair Blaster door warnings cover doors along the beam path. Cancel must spend no charge or turn; Fire anyway must remain available.
- [ ] Confirm the life bar shows current HP only, and level-5 queen eggs/xenomorph spawns stay on walkable ground outside the sealed rescue chamber.
- [x] Add an optional fifth quickslot in v1.0.7.1. Choose it in Settings. On narrow screens it sits above the fourth slot. Android 37 debug playtesting confirmed assignment, the throw prompt and a cold reload retaining both the fifth slot setting and the assigned item. The save-compatibility test covers four- and five-slot placeholder layouts.
- [x] Finish the contextual side buttons for the jetpack, Hoverpod headlight, suit special, Medigel, food or battery, and equipped items. The food and battery buttons appear when hunger or low power sets in. The equipped-items button opens the existing item actions.
  - Staged Android 37 runs verified the Commander headlight, jetpack, suit targeting, equipped-item actions, eating and extinguishing, plus DM3000's suit special, Cleanse and Drain in landscape. Save inspection confirmed one Medigel charge per use and one ration or battery consumed.
  - In mirrored landscape, seven simultaneous controls wrapped to a second column and the wrapped equipped-items button opened normally.
  - Fixed all four upgraded class suits failing to restore from saves. The Commander suit reloaded with its jetpack still on. All 181 unit tests and both Android builds passed.

### Travel, Rescues and Saved Games

- [ ] Complete the broader older-save compatibility review for changed items, immunity rules, cat state, Y flags and travel. Retain serialized aliases and provide safe defaults where needed.

- [ ] Confirm the yellow pulse beside the toolbar and that routes stop when visibility changes while the torch stays lit. The follow-up Android 37 pass confirmed visible multi-tile routing, diagonal single steps into darkness, wall and step feedback, stopping after one step when the torch expired, clearing exploration in darkness and quickslot torch activation without equipment.
- [ ] Confirm Holodeck recovery on the originally affected save/device when available. Include Engineering chamber falls in the broader travel playthrough.
- [ ] Complete the [staged Y rescue acceptance checks](docs/Y_RESCUE_PLAN.md#android-37-acceptance-pass). The 30 November emulator pass confirmed the deck 5 countdown, first ordinary rescue, origin returns, planet purchase, cat and saved cargo transfer, Sleeper victory and defeat, unlit maze exit and Hunter overlay, and the Commander's Pixel Dungeon visit. The linked pass lists the remaining cases.
- [ ] Confirm new runs reject unrelated deck files and produce normal loot from level 6 onward. Check legacy unmarked-deck handling, skipped unfinished bosses approached from below and current-run victory requirements for completed legacy boss decks.
- [ ] Confirm teleport-pad departure/arrival effects, locked departures, colours and travel/save behaviour across deck types, with Maintenance ladders retained. Confirm the implemented v1.0.6 filled centres in game, including dimmed locked pads and both Holodeck phases.
- [ ] Review the [Deck 26 escape and survivor rescue plan](docs/ESCAPE_POD_PLAN.md). Verify the original launch and stay flow for legacy override saves.

### Rooms and Visuals

- [ ] Confirm normal Habitat fire spread and burning after sprinkler removal on newly generated and existing decks, including travel/save/reload. Controlled legacy-buff retirement and Medigel suppression checks passed; the sprinkler implementation in the v1.0.5 archive is historical and superseded by this change.
- [x] Add occasional hull doors opening into space and optional detached wings on larger regular decks from Deck 3. Both transporters stay on the main section.
  - [x] Guard every detached dead end and stock it with deck-scaled parts. Put bonus gear and a Grav-Lift Plasmid in a far chest.
  - [ ] Fly out and back through a standalone door, cross to a detached wing by flight and Portal Tunneler, then check the return vent and save/reload on both sides.
- [ ] Confirm exterior platforms look like exposed bridges and new layouts leave two tiles of open space at the tip; existing saved layouts should remain intact.
- [ ] Confirm shared hull corners retain interior fog while revealing only exterior hull walls; enclosed gaps stay covered. Check that Engineering decks, including floor 11, have no black exterior rectangles.
- [ ] Confirm Hunter detection uses green biological signatures, blue heap-item silhouettes and red trap silhouettes with each trap's artwork. Include unidentified caches, Pixel Dungeon artwork and the intended darkness/module/activation conditions.
- [ ] Review the refreshed Loader, Hoverpod, Jeda/Master, Hunter and Roman Soldier art in game: scale, canopy/occupant visibility, portraits, icons, animation alignment and weapon/claw clearance.
- [ ] Review DM3000's unarmoured and suit variants, integrated launcher arm, muzzle placement and descriptions; review the Bulwark Exosuit, Boarding Rig, Reactor Chassis and retained Shapeshifter art, including clone appearances.
- [ ] Confirm all 12 plasmid injectors and the green Medigel, blue Adrenal and purple Forcefield Stim icons, including splash colours and items restored from saves.

## Longer-term Backlog

- [ ] Download/upload save files (future paid feature).
- [ ] Custom asset skin uploads (future paid feature).
- [ ] Audit code cleanup and refactoring opportunities, then scope concrete improvements.
