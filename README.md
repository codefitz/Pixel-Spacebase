Pixel Spacebase
===============

**Alpha status:** Pixel Spacebase is currently alpha software. Core systems, balance, artwork, naming, and save compatibility are still changing while the game is converted from its Pixel Dungeon roots into a spacebase escape roguelike.

This is a fork of Shattered Pixel Dungeon v4.3, based on Pixel Dungeon. I'm new to coding in a statically typed language like Java - this is primarily a hobby/learning project but I hope it might grow into a nice spin on the endless PD forks.

* Original by Watabou: https://github.com/watabou/pixel-dungeon
* Shattered by Evan D: https://github.com/00-Evan/shattered-pixel-dungeon

I started out with the original build of PD but ran into unending complications with the random level size generation. Since I decided that I wanted this to be a core feature (but also wanted to get on with my game changes), I opted for Shattered, but I'm not keen on the newer perspective, so forked the previous version with the original graphics.

Still, massive credit to Evan for reworking level generation - I stand on the shoulders of tiny pixel giants.

## Current Art

Here is a small selection of current in-game art: the orbital backdrop, the powered-down holodeck, and some of the station's characters.

<table>
  <tr>
    <td align="center" bgcolor="#080b16"><img src="core/src/main/assets/spacebase_planet.png" width="180" alt="Planet backdrop" /><br />Planet backdrop</td>
    <td align="center" bgcolor="#080b16"><img src="core/src/main/assets/spacebase_starfield.png" width="180" alt="Starfield backdrop" /><br />Starfield</td>
    <td align="center" bgcolor="#080b16"><img src="core/src/main/assets/holodeck_tiles_powered_down.png" width="180" alt="Powered-down holodeck floor" /><br />Powered-down holodeck</td>
  </tr>
  <tr>
    <td align="center" bgcolor="#080b16"><img src="core/src/main/assets/captain.png" width="180" alt="Captain character sprite sheet" /><br />Captain</td>
    <td align="center" bgcolor="#080b16"><img src="core/src/main/assets/holodeck_legionary.png" width="180" alt="Holodeck legionary sprite sheet" /><br />Holodeck legionary</td>
    <td align="center" bgcolor="#080b16"><img src="core/src/main/assets/station_cat.png" width="180" alt="Station cat sprite sheet" /><br />Station cat</td>
  </tr>
</table>

Unused packaged assets are preserved in [the v1.0.6 asset archive](art/archive/v1.0.6-unused-assets/README.md), with original paths, checksums and audit notes. The archive is kept outside the APK's asset folders.

## What's Different?

The aim is to convert Pixel Dungeon into a fully fledged Spacebase Exploration/Escape RPG. The project is playable as an alpha, but expect unfinished content, rough edges, and ongoing balance changes.

### Major Changes:

* 4 new characters
* Smoother gameplay
* Item tweaks
* Level size generation completely random
* Workshop generation

### Changes in progress:

* Reskin/Names of all textures and sprites
* Game tweaks
* Bug fixing
* Cached auto-aim pathfinding to reduce lag

### Changes planned:

The [v1.0.6 release record](docs/PLAN_v1.0.6_ARCHIVE.md) tracks release preparation for Android version 1.0.6 (10006). Open work continues in the [v1.0.7 plan](PLAN.md). Earlier plans are preserved in the [v1.0.5 archive](docs/PLAN_v1.0.5_ARCHIVE.md) and [v1.0.4 archive](docs/PLAN_v1.0.4_ARCHIVE.md). Current work is sorted into:

* Release Stability and Bug Fixes - release shrinking and reported gameplay issues, addressed first.
* Equipment and Companions - Hoverpod interactions and cat behaviour.
* Rooms and Artwork - pad interiors, Holodeck walls, jetpack access and sprite mappings.
* Y Encounters and Narrative - one-time punishment and rare rescue refusal.
* Decisions and Features to Scope - boss replacement, blind enemy, art overhaul and detector icon assignment.
* Carried-over In-game Verification - implemented changes awaiting gameplay and visual acceptance.
* Longer-term Backlog - future paid features and code cleanup.
* Release Preparation - compatibility, testing, versioning and release packaging.

When adding new work, put rough ideas in Decisions first. Once the direction is chosen, move the item into the relevant work category and keep implementation batches small enough to test and rebuild quickly.

## Development Setup

Run `scripts/setup.sh` to install the Android SDK and NDK and create the required `local.properties` file. The script assumes a Debian-based system with `apt` available.

## Building and Installing on Android

### Updating a sideloaded alpha

Open the new APK on the same Android profile and choose **Update**. The published v1.0.6 and v1.0.7 alpha r2 share a signing key. The withdrawn first v1.0.7 alpha used a different key and cannot update directly to r2. Uninstalling or clearing storage deletes local saves.

### Building an alpha

Keep the Studio keystore outside the repository at `~/.android/pixel-spacebase.keystore` or set `PIXEL_ALPHA_KEYSTORE` to its path. Keep an encrypted backup. Gradle checks the signing certificate and signs release builds with this key. Without a configured keystore, Gradle can still produce unsigned builds for development.

Increase the manifest version code above the last published build and run `./scripts/build-alpha.sh`. The script requires the Studio key, verifies the signed APK and checks the standard package ID and minimum version code (10010). Distribute `core/build/outputs/apk/release/Pixel-Spacebase-alpha-<code>.apk`.

### Development builds

Debug builds use the separate `.dev` app ID and saves.

For local playtesting, create an empty `.developer-tools` file at the repository root
(`touch .developer-tools`). Sync Gradle and rebuild debug. Delete the file and rebuild
to return to ordinary debug. Release builds always exclude the tools. Keep the
opted-in APK private because anyone running it can use the controls. Both debug
builds share the same saves, including items already granted.

- On character selection, tap **DEV** and choose **Loadout OFF** to select one of
  three presets. Add items, choose quantities or upgrade levels where supported,
  and tap **Save**. The active preset adds to class gear on each new run.
  Choose **Off** to keep the presets without applying them.
- Toggle **God Mode** from **DEV** or the in-game menu. **GOD** appears on the
  health bar while enabled. The toggle lasts until switched off or the app
  process exits. It also pauses the compactor walls.

1. Build the debug APK using:
   ```bash
   ./gradlew :core:assembleDebug
   ```
   The APK will be written to `core/build/outputs/apk/debug/core-debug.apk`.
2. Enable **Developer Options** and **USB debugging** on your device and connect it via USB.
3. Install the APK with `adb`:
   ```bash
   adb install -r core/build/outputs/apk/debug/core-debug.apk
   ```
   Alternatively, copy the APK to your phone and open it to sideload (allow "install unknown apps" when prompted).
4. You can also run `./gradlew :core:installDebug` to build and install in one step if a device is connected.

To execute the unit tests locally run:

```bash
./gradlew test
```

### macOS

macOS users can run `scripts/setup-macos.sh` instead. It uses Homebrew to
install OpenJDK 17 and downloads the Android SDK and NDK to
`$HOME/android-sdk`. After running the script, build the project with:

```bash
./gradlew build
```

To install the debug build on an emulator or connected device, run:

```bash
./gradlew installDebug
```

## Possible Improvements

* Update the Gradle wrapper or Android Gradle plugin so that the project builds without manual configuration.
* Provide signing instructions for release builds and additional platform setup notes.
