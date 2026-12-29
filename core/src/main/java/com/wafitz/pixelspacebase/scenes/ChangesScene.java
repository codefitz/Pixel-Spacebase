/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015  Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2016 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.wafitz.pixelspacebase.scenes;

import com.wafitz.pixelspacebase.Chrome;
import com.wafitz.pixelspacebase.PixelSpacebase;
import com.wafitz.pixelspacebase.messages.Messages;
import com.wafitz.pixelspacebase.ui.ExitButton;
import com.wafitz.pixelspacebase.ui.RenderedTextMultiline;
import com.wafitz.pixelspacebase.ui.ScriptPane;
import com.wafitz.pixelspacebase.ui.Starfield;
import com.wafitz.pixelspacebase.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.RenderedText;
import com.watabou.noosa.ui.Component;

public class ChangesScene extends PixelScene {

    private static final String TXT_Update =
            "_v1.0.7:_\n" +
                    "_-_ Choose whether to launch the escape pod or return to the station to evacuate survivors. New endings, badges and crew records reflect who made it out.\n" +
                    "_-_ Face the Captain in a new boss encounter and unlock the Captain as a playable hero.\n" +
                    "_-_ The security boss can now send you to detention. Escape the block and recover your confiscated gear.\n" +
                    "_-_ Explore optional asteroids, EVA lockers and detached wings with guarded loot. Watch for vacuum spreading through open doorways.\n" +
                    "_-_ Your first fall from Deck 1 drops you into the Deck 0 garbage compactor. You have ten turns to break out through the vent.\n" +
                    "_-_ The Hull Listener tracks vibrations. Move clear of its marked strikes.\n" +
                    "_-_ Y's rescue journeys now have a turn limit. Repeatedly zapping Y brings escalating consequences.\n" +
                    "_-_ Specialised workshop stations handle plasmids, mods, food and salvage. Leonard can merge different melee weapons or blasters.\n" +
                    "_-_ Tap an enemy to fire a held blaster. The Phase Rifle uses a battery when loaded, so you can still fire your last shot.\n" +
                    "_-_ The Gravity Gun can grab items and throw enemies. Freezing an enemy sets it up for thermal shock.\n" +
                    "_-_ Hoverpods can mount a blaster and absorb explosions. Quick actions let you repair the pod or use its cutting laser.\n" +
                    "_-_ Shapeshifters can wield blasters and retain upgrades when mirroring melee weapons. The Hunter's trap scanner now outlines the maze.\n" +
                    "_-_ Added more quickslots and shortcuts for suit abilities and supplies. Medigel droplets now collect in a canister in your backpack.\n" +
                    "\n" +
            "_v1.0.6:_\n" +
                    "_-_ Expanded Y's rescues with an alien colony, a boss detour, a dark maze and a rare Pixel Dungeon visit. The colony offers a shop, a doctor and item identification.\n" +
                    "_-_ The first charged hit on Y sends you to the dark maze. The first stranded-room rescue is guaranteed, but a later rescue can be refused.\n" +
                    "_-_ DM3000 runs on utility batteries until it equips a powercell. It can extract water from food for repairs and use Medigel to clear acid and fire.\n" +
                    "_-_ DM3000 and Shapeshifter resist egg and facehugger infection. MELT protects blasters and integrated launchers and produces ammunition based on melee weapon tier.\n" +
                    "_-_ Shapeshifters can study a melee weapon to mirror its combat properties. Throwable items can be quickslotted, and special items retain their own actions.\n" +
                    "_-_ Workshop benches offer a crafting catalog that unlocks as you reach deeper decks. Quantum storage fixes preserve transferred items.\n" +
                    "_-_ Hoverpods have a built-in torch. Flying heroes can deliberately activate the tile beneath them. Hunter scanners use green life signs, blue item outlines and red trap outlines.\n" +
                    "_-_ Non-Maintenance decks use colour-coded teleport pads. Portal Tunnelers can clear saved return markers. Deck 12 can generate an optional flight-only annex.\n" +
                    "_-_ Hostile enemies can target a following cat, and a surviving cat can wait for you on your return from the prison boss.\n" +
                    "_-_ Added Command decontamination stations, door warnings for Repair Blasters, plasma clearing for the Freeze Blaster and directional flamethrower fire.\n" +
                    "_-_ Opening an unknown cache applies its effect immediately. Revealed grenades sort into ordnance. Added the Phase Cutter and Repulsor Baton as replacements for the Spade and Drill.\n" +
                    "_-_ Refreshed armour, vehicle, injector and station artwork, including powered-down Holodeck walls and exposed exterior bridges. Removed Habitat sprinklers.\n" +
                    "_-_ Fixed skipped boss decks, sealed-room fall landings, Holodeck arena lockouts, hull fog and escape pod ending text. The HUD and profile show current HP.\n" +
                    "\n" +
            "_v1.0.4:_\n" +
                    "_-_ Added a floating station backdrop with sparse stars, a large orbiting planet and revealed hull edges; removed stray exterior walls.\n" +
                    "_-_ Station cats wait until touched on each deck, bat one suitable item per room, eat raw meat when injured and scare away Signal Sirens.\n" +
                    "_-_ Torches toggle from quickslots and show battery charge; added a battery-powered Wormhole Generator.\n" +
                    "_-_ Drone controllers can be rendered for parts, releasing active drones as enemies; friendly drones swap places with the hero.\n" +
                    "_-_ Reworked the holodeck quest with Roman patrols, emitter drops, Caesar and Roman summons, and a persistent black/yellow shutdown state.\n" +
                    "_-_ Y's holodeck workshop unlocks only when enough emitters are collected before the boss; restored visible transport rooms, terminals and disabled obstacles.\n" +
                    "_-_ Hunter suits gain red signatures in darkness, a ranged accuracy bonus, gas protection and switchable unlimited flight.\n" +
                    "_-_ Added Hunter item and trap scanner modules with blue item and red trap pings through fog; upgraded class armor retains Hunter tracking, flight and life support.\n" +
                    "_-_ Hoverpods absorb hits and non-explosive traps, display integrity, and can be repaired or reinforced by combining pods.\n" +
                    "_-_ Heavy Loaders equip an integrated arm and smash obstacles; revised suit vacuum/gas protection, uniform robot behaviour and unarmored movement/dodge bonuses.\n" +
                    "_-_ Added a rare all-gear upgrade item; Repair Blasters can lock doors as well as open them.\n" +
                    "_-_ Command decks now contain hazardous plasma that burns loose items; added traversal protections, cryo clearing, rupturable flooring and a Plasma Stabiliser.\n" +
                    "_-_ Added sealed fall chambers and Y's stranded-player rescue and return route, with safe non-boss rescue destinations and saved return tickets.\n" +
                    "_-_ Added exterior jump platforms except on the first deck; retired paired chasm/locked reward rooms and removed the final boss sealed room.\n" +
                    "_-_ Unified workshop storage into one marked quantum chest with two-way transfers; fixed cross-chapter persistence and duplicate delivery.\n" +
                    "_-_ Added Habitat transporter rooms and changing rooms with showers, steam and localized water; corrected water rendering without covering floors or doors.\n" +
                    "_-_ Shapeshifters consume thrown blasters to discharge lethal room-wide energy beams; fixed lingering dead-enemy animations.\n" +
                    "_-_ The first boss remains the Shapeshifter until that hero is unlocked, then becomes the Alien Queen; its hidden-room eggs replace chests.\n" +
                    "_-_ Hunter Discs can be found and used by Shapeshifters; Darksabers and Brightsabers can be reforged into an Eclipse Saber.\n" +
                    "_-_ Reworked Signal Leech plasma spit, flying Signal Siren room teleports, and survivor placement and appearance.\n" +
                    "_-_ Refreshed Hunter, Loader, Hoverpod, predator, psion, ruptured suit, swarm, facehugger, Roman and item artwork; standardized asset filenames.\n" +
                    "_-_ Refreshed station tiles, Maintenance lamp flicker, Engineering panels and Habitat rooms; renamed the late-game area Command.\n" +
                    "_-_ Added optional Now Playing announcements and updated suit descriptions, hero reactions and quest presentation.\n" +
                    "_-_ Fixed popup/tab alignment, text overflow, checkbox graphics, missing item/action labels and menu version display.\n" +
                    "_-_ Fixed boss fall landings, Y return travel, achievement/ranking crashes and level-transition generation failures.\n" +
                    "\n" +
            "_v1.0.3:_\n" +
                    "_-_ Added a pet carrier and a station cat rescue route that can change the escape pod ending.\n" +
                    "_-_ Added a core stabilization ending after reopening the station's rescue cradles.\n" +
                    "_-_ Reworked DM3000 equipment, power, healing, lighting, and Jawar encounters.\n" +
                    "_-_ Reworked the Chief Engineer's drone-parts mission, tool, and reward choices.\n" +
                    "_-_ Gave Y's encounters and the Security boss arena a new alien-planet presentation.\n" +
                    "_-_ Improved the health and shield display, story panels, and terrain-feature rendering.\n" +
                    "_-_ Updated floor panels, exposed cabling, traps, breakers, and terrain changes after stepping or searching.\n" +
                    "_-_ Enlarged sprite and tile artwork, adjusted default zoom, and preserved zoom settings.\n" +
                    "_-_ Refreshed enemy, NPC, tile, and soundtrack assets across the station.\n" +
                    "_-_ Fixed save-write handling and level spawn searches, and improved Android build reliability.\n" +
                    "_-_ Renamed internal enemies, NPCs, and Maintenance levels to match the spacebase story while keeping old saves loadable.\n" +
                    "\n" +
            "_v1.0.2:_\n" +
                    "_-_ Added the alien egg blackout and recovery message sequence.\n" +
                    "_-_ Made facehugger infection consume the attacker and made alien emergence more dangerous.\n" +
                    "_-_ Made exposed bridge sections require spacesuit protection, with DM-3000 and Shapeshifter exceptions.\n" +
                    "_-_ Changed vacuum warnings from log text to a popup and stopped internal coolant bridges from triggering them.\n" +
                    "_-_ Added sealed capsules/caches for unrevealed gene mods and tech before their visible markers are exposed.\n" +
                    "_-_ Reworked torches into permanent equipable utility weapons with rechargeable battery cells.\n" +
                    "_-_ Added grenade-style icons for offensive gene mods and fixed a missing tenacity module name.\n" +
                    "_-_ Made workshop backpack extensions appear in a fixed ownership-based progression.\n" +
                    "_-_ Prevented workshop trimming from removing required backpack extensions and spacesuits.\n" +
                    "_-_ Rebalanced makerbot workshops so stock unlocks by area while early shops stay mostly essential.\n" +
                    "_-_ Renamed the tech library container to Mods and refreshed its icons.\n" +
                    "_-_ Renamed gene mods to Plasmids, field tech to upgrades, and swapped the related container icons.\n" +
                    "_-_ Renamed the plantable alien egg item to Black Goo and gave it new art.\n" +
                    "_-_ Re-skinned the quartermaster lazer quest room as a holodeck containment program.\n" +
                    "_-_ Preserved unopened chest contents when lower-level warp effects move heaps between floors.\n" +
                    "_-_ Fixed weak-floor falling so pit rooms are generated below the floor being left.\n" +
                    "_-_ Fixed falling vents so they always send the hero to the level below.\n" +
                    "_-_ Added three optional Y encounters to the MaskedPrisoner maze interlude.\n" +
                    "_-_ Let Y rebalance the MaskedPrisoner arena if all three maze encounters are found.\n" +
                    "_-_ Re-skinned MaskedPrisoner's arena floor as an alien planet surface.\n" +
                    "_-_ Reworked Shapeshifter healing so medical items heal less while water slowly restores health.\n" +
                    "_-_ Replaced medical garden rooms with one-cell healing tank booths.\n" +
                    "_-_ Strengthened the Dark Lord of Yendor quest and victory text.\n" +
                    "_-_ Reworked chain-themed text and pull visuals toward force-themed effects.\n" +
                    "_-_ Renamed stimulants to Stims and refreshed related pickup behavior.\n" +
                    "_-_ Tightened dialogue box presentation and replaced missing item/action text.\n" +
                    "_-_ Fixed lingering target indicators and Guardian Floor Lighting crashes.\n" +
                    "\n" +
            "_v1.0.1:_\n" +
                    "_-_ Added rescue cradle mechanics tied to the escape pod override.\n" +
                    "_-_ Expanded workshop storage handling and delivery between levels.\n" +
                    "_-_ Refreshed deck text, NPC dialogue, item descriptions, and enemy naming for the spacebase theme.\n" +
                    "_-_ Updated tiles, sprites, audio, and atmosphere videos across the station.\n" +
                    "_-_ Fixed repair blaster behavior and WaveBlaster trajectory handling.\n" +
                    "\n" +
            "_v1.0.0:_\n" +
                    "_-_ Rebased visible versioning for Pixel Spacebase.\n" +
                    "_-_ Replaced the title screen soundtrack with the new intro theme.\n" +
                    "_-_ Updated title, HUD, popup, and badge presentation toward a spacebase visual identity.\n" +
                    "_-_ Updated About screen credits for Pixel Spacebase, Shattered Pixel Dungeon v0.4.3, and Pixel Dungeon.\n" +
                    "\n" +
                    "_Historic conversion work:_\n" +
                    "_-_ Converted the package and game identity from Shattered Pixel Dungeon to Pixel Spacebase.\n" +
                    "_-_ Added Commander, DM3000, Shapeshifter, and Captain player classes.\n" +
                    "_-_ Reworked items toward parts, modules, tech, blasters, spacesuits, and gene mods.\n" +
                    "_-_ Added spacebase enemies, NPCs, terminals, vents, mines, and level text.\n" +
                    "_-_ Modernized the Android Gradle build so the project builds on current SDK tooling.\n" +
                    "\n";

    @Override
    public void create() {
        super.create();

        int w = Camera.main.width;
        int h = Camera.main.height;

        RenderedText title = PixelScene.renderText(Messages.get(this, "title"), 9);
        title.hardlight(Window.TITLE_COLOR);
        title.x = (w - title.width()) / 2;
        title.y = 4;
        align(title);
        add(title);

        ExitButton btnExit = new ExitButton();
        btnExit.setPos(Camera.main.width - btnExit.width(), 0);
        add(btnExit);

        RenderedTextMultiline text = renderMultiline(TXT_Update, 6);

        NinePatch panel = Chrome.get(Chrome.Type.TOAST);

        int pw = 135 + panel.marginLeft() + panel.marginRight() - 2;
        int ph = h - 16;

        panel.size(pw, ph);
        panel.x = (w - pw) / 2f;
        panel.y = title.y + title.height();
        align(panel);
        add(panel);

        ScriptPane list = new ScriptPane(new Component());
        add(list);

        Component content = list.content();
        content.clear();

        text.maxWidth((int) panel.innerWidth());

        content.add(text);

        content.setSize(panel.innerWidth(), (int) Math.ceil(text.height()));

        list.setRect(
                panel.x + panel.marginLeft(),
                panel.y + panel.marginTop() - 1,
                panel.innerWidth(),
                panel.innerHeight() + 2);
        list.scriptTo(0, 0);

        Starfield starfield = new Starfield();
        starfield.setSize(Camera.main.width, Camera.main.height);
        addToBack(starfield);

        fadeIn();
    }

    @Override
    protected void onBackPressed() {
        PixelSpacebase.switchNoFade(TitleScene.class);
    }
}
