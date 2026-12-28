<img src="src/main/resources/assets/ripe-yet/icon.png" width="96" align="right" alt="">

# Ripe Yet?

Look at a crop, beehive, composter or cake and see how far along it is.

![Screenshot](docs/screenshot.png)

## What it does

- Growth of crops, stems, nether wart, cocoa, berries, torchflowers and pitcher plants, with a small bar that turns green when it is ripe.
- Honey in beehives, compost in composters, water, lava and snow in cauldrons.
- Slices left on a cake, charges in a respawn anchor, hatching turtle and sniffer eggs, how wet a dried ghast is.
- Says when farmland is dry, and shows the strength of redstone dust.
- Nothing on screen when there is nothing to tell.

## Keys

| Key | What it does |
|---|---|
| not set | Switch the display on or off |

Every key can be changed in Options > Controls.

## Good to know

- Client side only. It reads the same block states your game already draws, so it works on any server.
- No settings to learn. If you do not like it for a while, give the switch a key.
- English and Turkish.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the jar from [Releases](https://github.com/wKerem-tech/ripe-yet/releases) in your `mods` folder.

## Build

`./gradlew build` needs Java 25 for Gradle and Java 21 for the mod, and puts the jar in `build/libs`. `./gradlew runClientGameTest` starts the real game and plays through the mod; the same test runs on every push.

## License

[MIT](LICENSE). The code was written with [Claude Code](https://claude.com/claude-code).
