# Deck 26 escape and survivor rescue

The bay, direct launch and optional receiver pairing are playable. Survivor missions and the cinematic remain planned.

## First visit

Keep the damaged bridge and the dry, safe landing. Attach six numbered pods to the rim, two on each side and two across the top. Leave the bridge entrance clear. Each pod has a visible hull beyond the platform, a reachable hatch and a distinct ready or occupied light. Tapping a hatch walks the hero into interaction range. Walking across the bay never launches a pod.

Replace the central override pickup with a fixed teleport receiver. With the Portal Tunneler in inventory, offer **Match tunneler frequency**. Confirm the link with matching lights and a short sound. Without it, explain what is missing and leave boarding available. Pairing is optional and starts no mission. Warn before pairing. Matching permanently clears personal markers and disables local tunnelling, SET and UNSET for every tunneler in the run. RETURN and the quickslot now lead only to the Deck 26 receiver, at no charge.

At any empty hatch, show the pod number, cat status and rescue count. Offer two choices and allow Back to dismiss.

- **Leave now** confirms departure in this pod. If anyone remains, show how many will be left behind before confirmation.
- **Return and save survivors** reserves this pod and starts the mission. If unpaired, point to the receiver. If the tunneler is missing, allow the hero to go and find it. Explain that they must bring it back to link it before sending anyone.

## Rescue loop

Use the five existing Survivor NPCs, one per chapter. RegularLevel.survivorDepth already selects their decks from the run seed. The proposed roster excludes traders, quest characters, visitors and the cat. The cat travels with the hero in its carrier.

1. Show five entries in the journal with deck number and status. Reveal the deck, leaving the player to locate the NPC. Keep skipped decks on the list even after the Deck 1 shortcut.
2. Travel back from Deck 26 towards Deck 1. Check that reverse travel can generate skipped decks, handle uncleared bosses and return to the bay. Verify that every selected deck actually places its survivor. Provide a fallback placement on a reachable safe tile if normal placement fails.
3. Talking to a survivor during the mission offers **Send to pod bay** or **Leave for now**. Require a paired receiver and the tunneler in hand or inventory. Proposed cost is one charge per survivor, powered by the receiver for the long-distance leg. Show the cost and explain missing requirements. Cancelled or failed transfers leave the NPC and charge untouched.
4. On success, play the transfer effect, mark the survivor safe, remove them from the deck without death or loot, and report the assigned pod and total. Fill unreserved pods in number order. Occupied hatches identify their passenger. Let the player switch their reservation to another empty pod.
5. Offer **Return to pod bay** from the mission journal at any point, including with an empty or lost tunneler. Reuse cross-deck return travel to a safe tile by the receiver. Respect locked encounters and explain when return is temporarily blocked. Returning never ends the run. Boarding still requires a deliberate choice.
6. After the fifth rescue, announce that all pods are ready and offer the same return. Allow continued exploration, including collecting the cat. Only confirmed launch ends the run.

If a survivor dies, show them as lost and keep the remaining rescues and launch available. Five successful transfers are required for the full rescue ending. Distinguish a missing spawn from a confirmed death. For older runs without death records, propose restoring a missing survivor once on their assigned deck. Never recreate a rescued passenger.

## Four endings

Use one skippable in-engine sequence for all four endings. Combine the actual hero, cat and survivor sprites with layered pixel-art illustrations. Give each outcome its own final shot, ranking caption and permanent badge.

| Rescued | Cat aboard | Closing shot | Proposed achievement |
| --- | --- | --- | --- |
| 0–4 | No | Hero steps onto the shore alone | First Footprints |
| 0–4 | Yes | Cat jumps down beside the hero | Nine Lives |
| 5 | No | Five survivors join the hero on the shore | All Hands |
| 5 | Yes | The cat leads the whole crew up the beach | No One Left Behind |

Proposed partial rescue rule — rescued passengers launch safely even if the hero leaves early. Show their pods peeling away towards a separate landing site and credit the exact number saved. Reserve the reunion and full rescue badges for all five. Award exactly one ending badge per launch. Collecting all four takes separate runs.

## Ending storyboard

Aim for about 25 seconds from confirmed launch to the closing shot. Let movement, music and sound carry the story. Keep any captions short and render them separately from the artwork.

| Time | Presentation | Action |
| --- | --- | --- |
| 0–4 s | In-game sprites | The selected hatch seals under flashing bay lights. The clamps release with a heavy clunk and the pod detaches. |
| 4–9 s | Exterior illustration | The pod clears the damaged station. Move the pod and exhaust across a slowly drifting starfield. Bring in one additional pod per rescued survivor. |
| 9–13 s | Illustrated cockpit with sprites | Show the player's class at the controls. If carried, the cat climbs onto the dashboard and watches the station recede. |
| 13–19 s | Illustrated descent with animated pods | Clouds part over an Earthlike world with oceans and a green shoreline. With one to four rescues, show the other pods peeling away. With five, keep the formation together through landing. |
| 19–25 s | Illustrated beach with sprites | The hatch opens. Play the closing action from the outcome table, then hold on the final composition with the sound of waves. |

Reuse the cockpit and beach backgrounds across all classes. Keep moving objects on separate transparent layers and use the existing engine for fades, sprite animation and sound. Frame the action so the hero, cat and companion pods remain visible in portrait and landscape.

## Implementation order

- [x] Build the bay in LastLevel. Route hatch and receiver interactions through the existing hero interaction system. Keep the level arrival coordinate usable for travel. Remove the new-run EscapePodOverride drop and prevent accidental travel beyond Deck 26.
- [x] Pair the receiver without spending charge and retire personal markers on confirmation. Store the reserved pod (zero until the mission starts) and five survivor outcomes in the run save. Derive occupancy from saved assignments. Reset on new runs.
- [ ] Add the hatch option to reserve a pod and start the mission. Reconcile deck saves against the roster after interrupted transfers so retries cannot duplicate passengers or spend twice.
- [ ] Add Survivor dialogue and Portal Tunneler checks, journal progress and return travel. Leave ordinary dialogue, unpaired tunnelling and unrelated Y rescue travel intact.
- [ ] Replace the pickup-driven EscapePodScene flow for new runs. Audit Statistics.amuletObtained effects on respawns, music and bones. Keep the Deck 1 shortcut from becoming a second victory trigger. Retire the five sign-based RescueCradle and core-stabilisation route for new runs, subject to review. Preserve the old route for saves already carrying the override or with cradle progress. Upgrade untouched saved bays without leaving a loose override. Keep legacy ranking and item aliases readable.
- [ ] Resolve the ending once at confirmed launch using rescued count and StationCat.isCarried(). Record victory, class credit, ending badge and ranking before save deletion. Pass the result to the movie. Preserve existing happy-ending credit even when skipped. Avoid awarding anything on pairing, boarding, cancellation or rescue alone.
- [ ] Start with the exterior launch illustration. Check its palette, scale and silhouette against the game sprites on a phone before producing the cockpit, descent and beach art.
- [ ] Build the solo escape sequence first using existing scene and animation code. Add the cat, partial rescue flyaway and full crew reunion as variations driven by the recorded launch result.

## Acceptance checks

- [ ] Check all six hatches, receiver, bridge access and dry floor on new and restored bays. Verify small-screen taps, occupied pods and changing reservation.
- [ ] Test no tunneler, unpaired, depleted, dropped, recovered and recharged states. Check that cancellation preserves markers, pairing clears them and reloading keeps RETURN locked to Deck 26. Test normal and shortcut runs with ordinary starting inventory.
- [ ] Reload before and after each transfer, after returning and after a death. Check lost survivors, missing placements, repeat interactions, full inventory, locked travel and early departure with one and four rescued.
- [ ] Test all four outcomes with and without skipping the movie. Verify the cat at launch, passenger count, badge persistence, ranking, single victory and save cleanup. Check a legacy override save and a partially completed cradle run.
- [ ] Check each playable class in the cockpit and on the beach in both orientations. Count companion pods for zero, one, four and five rescues. Skip during launch, descent and the final shot and confirm the sequence exits cleanly to rankings without lingering audio.
