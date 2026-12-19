# Deck 26 escape and survivor rescue

The bay, direct launch, receiver pairing and seven-person rescue mission are playable. Confirmed launch records one of four outcomes. The 21-second cinematic includes the exterior flight, cockpit, atmospheric descent and beach landing. The closing shot holds with surf, the ending title and the rescue count. Tap or press Back at any point to go to rankings.

## First visit

Keep the damaged bridge and the dry, safe landing. Attach six numbered pods to the rim, two on each side and two across the top. Leave the bridge entrance clear. Each pod has a visible hull beyond the platform, a reachable hatch and a distinct ready or occupied light. Tapping a hatch walks the hero into interaction range. Walking across the bay never launches a pod.

Replace the central override pickup with a fixed teleport receiver. With the Portal Tunneler in inventory, offer **Match tunneler frequency**. Confirm the link with matching lights and a short sound. Without it, explain what is missing and leave boarding available. Pairing is optional and starts no mission. Warn before pairing. Matching permanently clears personal markers and disables local tunnelling, SET and UNSET for every tunneler in the run. RETURN and the quickslot now lead only to the Deck 26 receiver, at no charge.

At any empty hatch, show the pod number, cat status and rescue count. Offer two choices and allow Back to dismiss.

- **Leave now** confirms departure in this pod. If anyone remains, show how many will be left behind before confirmation.
- **Return and save survivors** reserves this pod and starts the mission. If unpaired, point to the receiver. If the tunneler is missing, allow the hero to go and find it. Explain that they must bring it back to link it before sending anyone.

## Rescue loop

Rescue the five chapter survivors, Chief Engineer Leonard and the Quartermaster. The cat escapes if it is in a carrier equipped or stored in the hero’s backpack or actively following the hero on the launch deck. The hologram is a distress call and Y can leave independently.

1. Reserve an empty pod to unlock Crew rescue in the journal. It lists seeded survivor decks, mission character locations, losses and pod assignments. Until the game has recorded a mission character’s deck it shows the search range.
2. Travel back through the station. Reverse travel generates skipped decks and uses the normal approach for undefeated bosses. Missing chapter survivors can be placed on safe, reachable tiles. Confirmed deaths persist even before reservation.
3. Talk to finish a quest, or choose **Send to pod bay**. Sending a character ends access to their missions and rewards. The Quartermaster now stays after handing over the reward. For older saves where they already left, look on Deck 7.
4. Each transfer requires a paired tunneler and costs one charge. The five passenger pods each seat two. Fill empty pods in numerical order before assigning second seats. Amber pods list their passengers. The blue pod is reserved for the hero. Switch to another empty pod at any time in the bay.
5. Return to Deck 26 from the journal or transfer confirmation without spending a charge, even with a lost tunneler. Locked encounters and side journeys block return. Continue exploring or confirm launch at an empty hatch.

Staged Android 37 checks covered a survivor transfer, charge and deck persistence, both named crew, shared occupancy, journal counts and a cold reload with all seven aboard. A natural full run, older saves and physical device checks remain open.

## Four endings

Use one skippable in-engine sequence for all four endings. Combine the actual hero, cat and survivor sprites with layered pixel-art illustrations. Give each outcome its own final shot, ranking caption and permanent badge.

| Rescued | Cat aboard | Closing shot | Achievement |
| --- | --- | --- | --- |
| 0–6 | No | Hero steps onto the shore alone | First Footprints |
| 0–6 | Yes | Cat jumps down beside the hero | Nine Lives |
| 7 | No | Seven evacuees join the hero on the shore | All Hands |
| 7 | Yes | The cat leads the whole crew up the beach | No One Left Behind |

Rescued passengers launch safely even if the hero leaves early. Show their pods peeling away towards a separate landing site and credit the exact number saved. Reserve the reunion and full rescue badges for all seven. Award exactly one ending badge per launch. Collecting all four takes separate runs.

## Ending storyboard

The planned bay departure would bring the running time to about 25 seconds. Playback currently starts at the exterior shot. Captions are rendered separately from the artwork.

| Time | Presentation | Action |
| --- | --- | --- |
| 0–6 s | In-game sprites | The selected hatch seals under flashing bay lights. The clamps release with a heavy clunk and the pod detaches. |
| 4–9 s | Exterior illustration | The pod clears the damaged station. Move the pod and exhaust across a slowly drifting starfield. Bring in one additional pod per occupied passenger pod. |
| 9–13 s | Illustrated cockpit with sprites | Show the player's class at the controls. If carried, the cat climbs onto the dashboard and watches the station recede. |
| 13–19 s | Illustrated descent with animated pods | Clouds part over an Earthlike world with oceans and a green shoreline. With one to six rescues, show the other pods peeling away. With seven, keep the formation together through landing. |
| 19–25 s | Illustrated beach with sprites | The hatch opens. Play the closing action from the outcome table, then hold on the final composition with the sound of waves. |

Reuse the cockpit and beach backgrounds across all classes. Keep moving objects on separate transparent layers and use the existing engine for fades, sprite animation and sound. Frame the action so the hero, cat and companion pods remain visible in portrait and landscape.

## Implementation order

- [x] Build the bay in LastLevel. Route hatch and receiver interactions through the existing hero interaction system. Keep the level arrival coordinate usable for travel. Remove the new-run EscapePodOverride drop and prevent accidental travel beyond Deck 26.
- [x] Pair the receiver without spending charge and retire personal markers on confirmation. Store the reserved pod (zero until the mission starts) and seven crew outcomes in the run save. Derive occupancy from saved assignments. Reset on new runs.
- [x] Add the hatch option to reserve a pod and start the mission. Reconcile deck saves against the roster after interrupted transfers so retries cannot duplicate passengers or spend twice.
- [x] Add Survivor dialogue and Portal Tunneler checks, journal progress and return travel. Leave ordinary dialogue, unpaired tunnelling and unrelated Y rescue travel intact.
- [x] Replace the pickup-driven EscapePodScene flow for new runs. Audit Statistics.amuletObtained effects on respawns, music and bones. Keep the Deck 1 shortcut from becoming a second victory trigger. Retire the five sign-based RescueCradle and core-stabilisation route for new runs. Preserve the old route for saves already carrying the override or with cradle progress. Upgrade untouched saved bays without leaving a loose override. Keep legacy ranking and item aliases readable.
- [x] Resolve the ending once at confirmed launch using rescued count and StationCat.escapesWithHero(). Record victory, class credit, ending badge and ranking before save deletion. Pass the result to the movie. Preserve existing happy-ending credit even when skipped. Avoid awarding anything on pairing, boarding, cancellation or rescue alone.
- [x] Add the exterior station layer (`core/src/main/assets/escape_station.png`) and animate one capsule per occupied pod over the existing starfield. Legacy launches fly solo.
- [x] Check staged Android 37 flights in portrait and landscape with zero, one and seven rescues across the test runs. Verify automatic transition, tap and Back.
- [x] Show the class avatar at the controls, the receding station and the carried cat jumping onto the dashboard. Use the same cat on the surface.
- [x] Check all four class avatars across staged Android 37 cockpit runs, including portrait, landscape, with and without the cat, tap and Back.
- [x] Part the foreground clouds over the coast and steer the passenger pods towards a separate landing site for one to six rescues. Keep all pods with the pilot for seven rescues, even though six and seven both fill five passenger pods.
- [x] Check staged Android 37 descent in portrait and landscape across solo, six- and seven-survivor runs. Check tap to skip and automatic transition to the surface.
- [ ] Check palette, scale and silhouette on a physical phone.
- [x] Replace the temporary surface shot with the illustrated beach landing, cat and crew variations, and waves. Keep the rankings exit.
- [x] Save the five ordinary survivors' appearances at transfer. Older transfers without appearance data use the original survivor sprite. Legacy override launches have no crew manifest and omit the count.
- [x] Check all four beach outcomes across staged Android 37 runs. Verify 0/7, 6/7 and 7/7 captions, automatic playback from launch, tap during flight and tap or Back from the closing shot. These scene checks bypass victory recording.
- [x] Animate the selected hatch sealing, clamps releasing and pod detaching in a three-second bay close-up before the exterior shot. Legacy launches go straight to the exterior. Staged Android 37 checks covered hatches 2 and 6, both orientations, automatic transition, tap and Back. These checks bypass victory recording.

## Stages 5 and 6 verification

New runs leave the override flag off, preserving ordinary music, respawn timing and bones rules during rescue trips. Loading a carried override or existing cradle progress restores the legacy flag. Old ranking records without passenger data keep their original captions.

Staged Android 37 launches covered zero without the cat, six with the cat and seven with and without the cat. Each recorded one ranking, class credit and one ending badge. Happy End persisted and the run files were removed. A separate save and reload check converted an untouched pedestal, retained a dropped override with cradle progress and kept the legacy launch option for a carried override. The four badges currently reuse existing icons.

## Acceptance checks

- [ ] Check all six hatches, receiver, bridge access and dry floor on new and restored bays. Verify small-screen taps, occupied pods and changing reservation.
- [ ] Test no tunneler, unpaired, depleted, dropped, recovered and recharged states. Check that cancellation preserves markers, pairing clears them and reloading keeps RETURN locked to Deck 26. Test normal and shortcut runs with ordinary starting inventory.
- [ ] Reload before and after each transfer, after returning and after a death. Check lost survivors, missing placements, repeat interactions, full inventory, locked travel and early departure with one and six rescued.
- [ ] Test all four outcomes with and without skipping the movie. Verify the cat at launch, passenger count, badge persistence, ranking, single victory and save cleanup. Check a legacy override save and a partially completed cradle run.
- [ ] Check each playable class in the cockpit and on the beach in both orientations. Count companion pods for zero, one, five, six and seven rescues. Skip during launch, descent and the final shot and confirm the sequence exits cleanly to rankings without lingering audio.
