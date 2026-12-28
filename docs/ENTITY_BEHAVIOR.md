# Pixel Spacebase Entity and Item Behavior Catalogue

This catalogue summarizes the current player-facing behavior of NPCs, enemies, bosses, and item families. Class names are noted only where inherited internals still remain.

## Playable Hero Classes

| Class | Current role and behavior |
| --- | --- |
| Commander | Starts with forcefield-oriented armor identity. Food restores some HP. Healing tech is identified from the beginning. |
| Shapeshifter | Starts with stealth/cloak identity. Better at detecting hidden doors and floor lighting. Can go longer without food. Mapping tech is identified from the beginning. |
| DM-3000 | Robot class with rocket launcher identity. Can retrofit blasters into the launcher. Does not suffer biological hunger, has a permanent utility light, and drains batteries to recharge blasters. It extracts water from a serving of food to repair up to 5 HP without restoring hunger or recharging equipment. Medigel cannot heal it, but a container can collect droplets and spend one charge to extinguish fires. Upgrade tech is identified from the beginning. Currently locked until the floor 15 boss is defeated. |
| Captain | Missile/ranged-weapon class. Starts with hunter disc identity. Can sense nearby enemies. Mind Vision tech is identified from the beginning. Available from the start. |

## NPCs and Quest Characters

| Entity | Current behavior |
| --- | --- |
| Chief Engineer Leonard | Mid-game survivor/engineer. Offers a repair/reforge-style quest involving parts or protection. Rewards item improvement support. |
| Hologram Distress Call | Princess Pixel of Yendor projection. Gives one of several optional hunt quests: evolved xenomorph, Dark Lord of Yendor, or armored maintenance crawler. Rewards the player after completion. |
| Quartermaster | Requests a specific material or quest item, then offers blaster rewards. Reinforces the station reclamation/resistance theme. |
| Workbench | Crafts equipment, ordnance and blasters from parts. The Plasmid Vending Machine dispenses plasmids, the Mods Station builds upgrades and modules, and the Kitchenette sells food and cooks raw alien meat. The Recycle Bin recovers parts using the MakerBot interaction. |
| Station Cat | Waits in place whenever it arrives on a new level, including after a level transition, until the player touches it to make it follow. A following cat stays with the player and may bat exactly one module, equippable module, or tech upgrade in each regular room while the player remains there. It ignores food and ordinary loot, so players can choose whether the cat accepts the added risk. |
| Y | Optional meta/anomaly quest NPC. Addresses the player directly, references game systems, asks the player to recover hologram emitters from the Holodeck Monarch's hard-light retainers, and trades them for a reward. Also appears as a brief floor 10 interlude after the Sleeper is defeated, then vanishes once the hero moves. |
| Y Trader | Follow-up/trader variant of Y. Acknowledges survival with the same game-aware tone. |
| Rescue Y | After twenty turns in a sealed fall room, Y throws the hero to a random position on an ordinary gameplay deck, including unexplored higher decks. Boss decks and the ending deck are excluded; the secret workshop still requires its normal unlock. Nearby enemies are not screened out. A separate, invulnerable Y waits somewhere on the entrance-connected floor of the destination. Find him and ask to return, or decline and keep exploring. He returns the hero to the entrance of the deck they last fell from, not the sealed room. The return ticket and Y's position survive saving, leaving, and revisiting the destination. Another fall replaces the remembered origin. Old saves without an origin use the adjacent upper deck as a fallback. Skipped decks generate on demand during later travel. |
| Queen Xenomorph | Nonstandard xenomorph personality/encounter. Implied cause of excessive xenomorph breeding on Pixel Spacebase. |
| Weak Clone | Temporary allied clone created by tech. Distracts and attacks enemies but is fragile. |
| Containment Echo | Joke/summoned neutral creature from flock-style effects. |

## Bosses

Chasm falls onto boss decks land in the sealed doorless room and start the usual
twenty-turn Y rescue countdown. A missing room is created in unused wall/space
terrain before arrival, including saved layouts changed by boss phases and the
final boss deck, which otherwise omits this room during generation. Deliberate Y
boss detours still enter the encounter through their dedicated arena landing.

| Boss | Floor | Current behavior |
| --- | --- | --- |
| Feral Shapeshifter | 5 | Shapeshifter crew colleague destabilized by repeated emergency shifts. Signals attack buildup, enrages, and thanks the player when restored/defeated. Unlocks Shapeshifter progression. |
| Masked Prisoner | 10 | Mobile assassin boss. Uses floor lighting systems, deception, repositioning, and precise attacks. Represents security containment failure. |
| DM-300 | 15 | Heavy station defense/construction platform with an emotionally unstable command module. Detects unauthorized personnel, babbles about protection and anger, repairs itself, and drops the boss key. Unlocks DM-3000 class progression. |
| Holodeck Monarch | 20 | Rogue hard-light training sim. Summons hologram retainers, parries, and speaks as a corrupted monarch program. |
| Breach Child | 25 | Final boss, suspended in a breach across the evacuation spine. Each surviving angel halves the Child's incoming damage. Adjacent hits can push the attacker back. The Verdigris Angel uses acid and regenerates in coolant, and the Cinder Angel attacks at range and ignites nearby tiles. Once seen, the Child sheds one Breach Mote every five turns if there is room and fewer than two are alive. |

## Standard Enemies

| Enemy | Current behavior |
| --- | --- |
| Reactor grub | Command scavenger. Wounded grubs head for the nearest reachable inactive vent and escape when they reach it. |
| Breach mote | Fragile flying shard in the final fight. It chases a target, deals a small hit, and dissipates. Any surviving motes also dissipate when the Child dies. |
| Xenomorph | Early hostile creature. Also spawned by alien egg infection. Current lore: imported pet species breeding violently due to a queen. |
| Albino | Rare xenomorph variant. Stronger/special mutation of the base xenomorph. |
| Tough Xeno | Tougher xenomorph variant with stench/ooze flavor. |
| Outer Colony Scout | Fast light raider from the outer colonies. |
| Dark Lord of Yendor | Miniboss/quest enemy. Uses toxin and incendiary flechettes. |
| Psionese Bounty Hunter | Fires lightning at range. Ignores heroes in Hunter armour until provoked. |
| Outer Colony Shock Trooper | Large heavy raider with a combat rig that becomes more dangerous when wounded. |
| Shielded Shock Trooper | Shock trooper variant with added defensive behavior. |
| Maintenance Crawler | Early station maintenance crawler enemy. Drops parts instead of meat. |
| Armored Crawler | Shield-claw crawler. Blocks frontal attacks unless surprised. Drops a larger parts bundle instead of meat. |
| Replicator Swarm | Alien microform swarm with movement and combat behavior around passable spaces. |
| Ruptured Crew Suit | Corrupted emergency suit/servo enemy that ruptures into shrapnel when damaged enough. |
| Jawar | Steals an item and attempts to escape. |
| Jawar Scavenger | Rare Jawar variant with enhanced stealing threat. |
| Bith Acolyte | Security adept with a force-pull rig; pulls or pressures the player in combat. |
| Siphon Drone | Flying medical-drain drone that replenishes health when attacking. |
| Facehugger | Uses adhesive biofilament and direct latching behavior. Successful latches infect the hero like an alien egg; if the infection runs its course it spawns a tougher xenomorph. |
| Plasma Anomaly (`Elemental`) | Former fire elemental. Reactor/containment leak enemy with special damage flavor. |
| Plasma Spark (`Newborn Elemental`) | Quest-related discharge source for a faulty core module ejected by the restart sequence. |
| Jeda Knight | Fast late-mid disciplined melee enemy. |
| Jeda Master (`Senior`) | Rare Jeda Knight variant with stronger strikes and brief paralysis. Shares the uncovered-head, cream-robed Knight artwork, with a green energy blade. |
| Signal Leech | Armoured molten alien bug. Uses a line-of-sight orange plasma projectile at range (12–17 direct damage, then Burning on a surviving unprotected target), bites in melee, and is immune to Burning, fire and plasma. Loader/hoverpod protections and the active Frontier forcefield use existing plasma damage rules. Spit does not create permanent floor pools. Previous stats and gene-mod loot remain unchanged. |
| War Machine | Heavy corridor-suppression machine from command-sector defense systems. |
| Signal Siren | Floating jellyfish-like intrusion organism. Keeps its blink approach, melee stats and loot; replaces Hypnotise with a one-in-three chance after a successful hit to teleport a surviving hero to a different unoccupied tile within the hero's current room. Plasma and chasm tiles are eligible, with normal landing hazards and flight protections. No displacement outside rooms or on non-room-based maps. The following station cat can still scare it away once. Old saved Sirens become flying. |
| Observer Horror (`Eye`) | Sci-fi horror ranged enemy with a charged focused beam. |
| Skitter Cannon (`Scorpio`) | Late containment predator with long-range crippling projectiles. |
| Acid-spitter Cannon | Rare skitter-cannon variant with acid blood and corrosive spines. |
| Old War Bot | Old combat machine with useful weapon/guardian flavor. |
| Drone | Allied or controller-based mobile unit. Now attacks hostile targets and clears mines, not the hero. |
| Turret | Station defensive turret. Automated, terminal/security themed. |
| Coolant Phantom (`WaterThing`) | Invisible or water-bound threat in flooded/coolant areas. |
| Bio-Charge Heart (`RotHeart`) | Station/organic hazard core tied to bio-charge mine structures. |
| Bio-Charge Tendril (`RotLasher`) | Immobile defensive organic hazard that attacks adjacent targets. |
| Confused Shapeshifter | Special shapeshifter-related entity affected by the same identity collapse; can replace defeated enemies and become a static restored character. |

## Core Item Systems

| Item family | Current behavior |
| --- | --- |
| Food | Restores hunger for biological classes. Class-specific effects apply: Commander heals, DM-3000 extracts water for up to 5 HP of chassis repair per serving, without hunger relief, blaster recharge or other eating effects; batteries supply its power, Shapeshifter/Captain get normal hunger value. Emergency auto-eat now triggers at 25% HP or below for non-DM-3000 heroes if valid food is in the backpack. |
| Alien Egg / Dead Alien Bug (`AlienPod`) | Internal class remains `AlienPod` for the dropped bug. The alien egg device uses the alien pod/egg item icon, plants as an egg mine, briefly fades to black and shows the infection dialog when triggered by the hero, then drops a raw bug. Raw bug cannot be eaten. Can be combined in the Fabricator into xeno-booster/gene-mod outcomes; crafted xeno boosters use the Plasmid Kit icon. |
| Gene Mods (`Plasmid`) | Former potion-like system. Single-use biological/tech effects such as healing, strength, invisibility, toxic payloads, security override, cryogenics, and other enhancements. Unknown gene mods start as sealed capsules in the main backpack; opening one reveals and immediately consumes it. Known future pickups sort into the Plasmid Kit unless they are offensive grenades. Regen Gene Mod cures alien egg infection. |
| Tech (`Upgrade`) | Former scroll-like system. Single-use technology effects such as identify, mapping, upgrade, recharging, teleport, cloning, panic, repair, and other utility effects. Unknown tech starts as sealed caches in the main backpack; opening one reveals and immediately runs it. Known future pickups sort into Utility unless they are offensive upgrades. |
| Blasters | Rechargeable ranged weapons with charge counts. Each blaster has a distinct projectile/effect and can be used by DM-3000 launcher mechanics. A Shapeshifter can hold a blaster to fire it. The side button shows the active weapon large and the alternative small. Switching costs one turn. Greyed-out blaster quickslots throw the stowed blaster, which lands as an ordinary item for pickup. |
| Floor lighting | Unpowered floor lighting activates when any non-flying character stands on it; it still uses normal press handling for traps and mines. Spent trap/floor-lighting tiles become inactive, stay off permanently, and remain visible as spent powered plates. |
| Inter-deck pads | Non-Maintenance entrance terrain uses an orange circular pad for the previous deck; exits use blue for the next deck. The transparent ring sits over the current floor artwork. Locked exits remain dimmed until the existing keycard requirement is met. Clicking an active travel pad runs a short hero beam, coloured photon loading transition and arrival reconstruction without spending extra turns. Maintenance decks retain ladder tiles and ordinary fading. Rescue visit exits retain their return-to-origin behavior. All changes are presentation only and apply when saved floors are reopened. |
| Projectile pathing | Missiles and thrown items can cross unpowered floor lighting even though it still blocks sight until activated. |
| Weapons | Melee and missile weapons with tiers, upgrades, malfunctions, and enhancements. |
| Utility Torch | Permanent tier-1 melee weapon that must be equipped before it can be switched on. Each activation consumes one torch charge and applies the existing light effect. Torch batteries refill the torch and can appear in workshops, on dark levels, and as occasional station supplies. |
| Armor | Defensive equipment with strength requirements, upgrades, malfunctions, and enhancements. Space suits and hunter suits protect biological heroes on exposed bridge walks outside the station and from harmful gas. The Hunter Suit adds one ranged attack-skill point, shows green silhouettes for enemies and NPCs through fog while floor lights are off without revealing terrain or changing targeting sight, and toggles unlimited jetpack flight while worn. Removing it or powering down over a chasm triggers a fall. A uniform makes unprovoked machine mobs ignore the wearer; each machine remembers if attacked across saves. With no armor, the hero moves 50% faster and has 25% greater dodge, without faster attacks. The Hoverpod has a switchable integrated torch with normal torch range, including in Y's dark maze. Use its equipment action or worn-pod quickslot; it costs one turn to switch, needs no batteries, saves its setting and switches off on removal/destruction. It absorbs landed hits and avoids non-explosive traps; its visible integrity starts at 15 hits, and it is destroyed in an explosion when depleted. Explosions bypass its protection. The Repair Blaster restores its integrity, and combining two Hoverpods at Leonard's workstation restores and increases maximum integrity by one. |
| Modules | Ring-like equipment that modifies combat or utility stats. Can malfunction. |
| Equippable Modules | Unique charge/progression items with special mechanics, such as stealth, gravity control, time manipulation, alien DNA, recycling, and frontier-tech shield behavior. |
| Workshops | Ordinary workshop stock is random per floor and stays on that floor. Special support items such as backpack-modifier containers and Time Folder batteries carry forward within the same area if left in the workshop. Player-dropped normal heaps inside the workshop room carry forward into reusable workshop storage chests instead of being left behind on the old floor. Generated workshop rooms paint a fixed interior template with dedicated crafting and recycling stations, space for quantum storage, and an upgrade bench for merging two compatible upgradeable items. Every workshop offers at least one spacesuit-type armor item. |
| Containers | Inventory sub-containers: backpack for general items, Ordnance for mines/grenades/offensive one-use effects, Utility for support tech, Plasmids for gene mods and stims, and blaster holster for blasters. |
| Mines / Devices | Placeable or environmental charges. Can be triggered from floors, fabricated, combined, or cleared by drones. |
| Parts | Currency/material used in workshops and Maker-Bot/recycling flows. |
| Keys | Floor/depth access control for locked doors, chests, and boss exits. Security Block floors also place a reusable max-security override keycard in the entrance room; it opens normal locked detention doors on that floor without being consumed. |
| Medigel Droplet | Small healing resource from station emergency systems. Can fill a medigel container. |
| Medigel Container | Rare equipable storage for medigel droplets. HEAL consumes all stored gel for its existing healing effect. EXTINGUISH uses one charge to remove burning and fire beneath the hero, without healing; it spends nothing when the hero is not burning. Only one container can be equipped at a time; a full container has stronger restorative/stabilizing utility and can explode if combined with a battery on the floor. |
| Emergency decontamination station | Reusable blue safety fixture placed near the entrance on Command decks, including restored saves. Use from an adjacent cell to wash off acid and burning in one turn. Ordinary flooring under the hero becomes safe rinse water, distinguished from Command plasma in appearance, inspection and saved state. Doors, stairs and vents remain intact. Stations do not heal or refill medigel. |
| Escape Pod Override | Command override needed to access sealed evacuation systems. It can launch the final pod immediately, or justify returning to reopen sealed rescue cradles for survivors. |

## Notable Blasters

| Blaster | Current behavior |
| --- | --- |
| Missile Blaster | Basic reliable ranged damage with multiple charges. |
| Lazer Gun | Light/damage beam that can blind, reveal/mapping-adjacent features, and damage hard-light, corrupted, or unstable targets harder. |
| Wave Blaster | Blast projectile that damages and pushes enemies away from the detonation point. |
| Disintegrator | Piercing beam that damages multiple targets and burns through terrain. |
| Flamethrower | Cone fire attack, consuming charge for area damage. |
| Freezethrower | Cold damage and chill/freeze behavior. |
| Shock Blaster | Electrical arc/bounce damage, stronger around water but risky at close range. |
| Dominator | Attempts to permanently dominate enemies; stronger against weakened targets and ineffective against bosses. |
| Bio-Siphon Blaster (`VampiricBlaster`) | Former vampiric/hypnotise blaster. Now steals life from hostile living targets, healing the hero from actual HP removed. Still transfers hero life into allies or support effects, and disrupts unliving or projected targets without healing. |
| Venom Blaster | Creates venom/toxic gas cloud at target area. |
| Repair Blaster (`EMP`) | Internal class remains `EMP`. Repair beam fixes compatible terrain, forces locks with an open-or-jam roll, repairs allied machines, and damages hostile machine enemies. Unlocked doors become locked or jammed. Before a working beam reaches any door, a popup warns that the hero could become trapped without fire, explosives or another escape option. Cancel shot spends no charge or turn; Fire anyway proceeds normally and never ends the run automatically. This is a preventative warning, not a definitive escape assessment. |
| Malfunctioning Blaster | Chaotic blaster that can randomly produce many effects, including harmful ones. |

## Notable Artifacts and Utility Items

| Item | Current behavior |
| --- | --- |
| Alien DNA | Risk/reward self-modification artifact. Repeated use damages or can kill the hero, but grants enhanced lifeforce progression. |
| Stealth Module | Cloak/camouflage artifact. Grants invisibility until cancelled, charge expires, or the player attacks/uses obvious actions. |
| HoloPad | Hologram/companion-flavored artifact with holobattery progression and quest flavor. |
| Gravity Gun | Grabs loose items or holds an enemy for a second click in the same turn. Throws deal damage equal to distance plus gun level. Open space kills the target. Wall grappling moves the hero. |
| Time Folder | Stasis and time-freeze utility. Can make the hero invulnerable while time passes or allow actions while time is frozen. |
| Portable Maker / Portal Tunneler | Stores a coordinate and returns/relocates using spacetime tunneling behavior. |
| Matter Recycler (`PortableRender`) | One-time compact reclamation rig for breaking selected items into parts. |
| YendorTech Shield | Absorbs mine charges/devices to improve protection; Yendor-compatible tech artifact. |
| Buggy Compiler | Bug-themed artifact that consumes tech upgrades for unusual utility and dependency flavor. |
| Tech Toolkit | Item-improvement/crafting support artifact. |
| Survival Module | Survival-oriented artifact tied to hunger/food/resource behavior. |
| Impact Gauntlet | Former Knuckleduster. Fast melee weapon presented as a powered maintenance impact tool. |
| Training Manual | Player-facing text presents subclass selection as synchronizing with an advanced combat protocol. |

## Quest and Special Items

| Item | Current behavior |
| --- | --- |
| Screwdriver | Leonard quest tool for harvesting parts from exposed components. |
| Core Stabilizer (`CeremonialCandle`) | Former ceremonial candle. Used with the restart marker to focus energy for a damaged core restart. |
| Faulty Core Module (`Embers`) | Quartermaster quest material recovered from the failed core restart sequence. |
| Ore Cutter (`Pickaxe`) | Heavy industrial cutter quest item, also usable as a weapon. |
| Containment Ash (`CorpseDust`) | Sealed hostile residue quest item with residual anomaly flavor. |
| Bio-Charge Core / Rotberry Mine Charge | Organic/device quest ingredient tied to the Quartermaster and Fabricator systems. |
| Hunter Disc | Captain starter/ranged identity weapon. |
| Hologram Emitter | Drops from the Holodeck Monarch's hard-light retainers after Y gives the objective, and can be traded back to Y for the quest reward. |
| Darts / Hunter's Dart | Missile-weapon family still earmarked for stronger sci-fi naming/art in earlier conversion work. |
| Bomb | Explosive utility item. |
| Mobile Turret | Deployable/mobile weapon concept, now intended as station tech rather than fantasy tech. |

## Environmental Interactables

| Interactable | Current behavior |
| --- | --- |
| Floor Lighting | Former vents/traps. Hidden or visible station floor systems that trigger gas, fire, lightning, teleport, alarm, summoning, disintegration, pitfall, and other effects. Behavior is still inherited from the vent system. |
| Fabricator | Former alchemy/crafting terminal. Combines Dead Alien Bugs, mine charges, and gene mod/tech inputs into useful outputs. |
| Workshop | Former shop. Present every level; stock refreshes at area starts and persists within an area. |
| Terminal / Powered-Off Terminal | Former wells. Used for mapping/transmutation/healing-style interactions depending on subclass or original well logic. |
| Chasm / Reactor Shaft | Fall/vacuum hazard. Can kill or drop the player to lower depths. |
| Escape Pod / Blocked Airlock | End/escape-facing environment text. Currently blocked until end-game conditions. |
