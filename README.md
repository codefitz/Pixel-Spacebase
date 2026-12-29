<h1 align="center">
  <img src="core/src/main/assets/title.png" width="640" alt="Pixel Spacebase — Forward Through the Void" />
</h1>

**Pixel Spacebase** is a turn-based sci-fi roguelike for Android. There's one working escape pod left on the station. Fight your way through the decks to find the override and you can launch straight away. Or you can take it back into the station, reopen the sealed rescue cradles and see how many people you can get out.

And yes, you can take the cat.

<p align="center">
  <img src="core/src/main/assets/escape_station.png" width="46%" alt="The damaged spacebase with fires burning along its outer ring" />
  <img src="core/src/main/assets/escape_cockpit.png" width="46%" alt="The view from the escape pod cockpit" />
</p>

**Playable alpha.** Expect changes to the artwork, equipment and balance. Saves may not carry over between versions.

## Choose your crew member

<p align="center">
  <img src="core/src/main/assets/avatars.png" width="384" alt="Commander, DM-3000, Shapeshifter and Captain" />
</p>

* **Commander** — Fit a rechargeable forcefield to your armour and transfer it when you find a better suit.
* **DM-3000** — Punch through enemies or fire rockets from your forearm. You can do without oxygen, but you'll need batteries.
* **Shapeshifter** — Use stealth to slip past enemies and wear light armour to make the most of your dodge.
* **Captain** — Start with an upgradeable Hunter Disc and put your strength to use with ranged weapons.

## Life on the station

The decks change size and layout on each run. You'll work your way through Maintenance, Security and Engineering, then find out just how dangerous a holodeck can be.

A maintenance hoverpod can get you through vacuum and absorb a beating, but you can only fire blasters or its built-in cutting laser from inside. Spend your salvaged parts on repairs or risk the pod exploding around you.

Mind the gaps on Deck 1. If you land in the garbage compactor, you've got ten turns to get out.

## How it started

I started Pixel Spacebase as a hobby project to learn Java and have a go at making my own spin on [Pixel Dungeon](https://github.com/watabou/pixel-dungeon) by Watabou. I wanted decks of different sizes and got thoroughly stuck trying to make that work in the original game. Evan Debenham had already reworked level generation in [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon), so I forked v4.3 to keep the original top-down look.

Thanks to vibe coding, Pixel Spacebase has become its own thing. It's now a game where you can repair yourself by standing in a puddle, provided you're the robot.

Massive credit to Watabou and Evan. I stand on the shoulders of tiny pixel giants.

## Development notes

See the [development plan](PLAN.md) for ongoing work and playtesting, or browse the release notes for [v1.0.6](docs/PLAN_v1.0.6_ARCHIVE.md), [v1.0.5](docs/PLAN_v1.0.5_ARCHIVE.md) and [v1.0.4](docs/PLAN_v1.0.4_ARCHIVE.md). The [v1.0.6 asset archive](art/archive/v1.0.6-unused-assets/README.md) preserves unused artwork outside the APK.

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
  health bar while enabled. Damage and effects apply normally, and lethal
  damage restores full health. The toggle lasts until switched off or the app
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
