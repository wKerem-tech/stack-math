<img src="src/main/resources/assets/stack-math/icon.png" width="96" align="right" alt="">

# Stack Math

A calculator in the chat that thinks in stacks and shulker boxes.

![Screenshot](docs/screenshot.png)

## What it does

- `/calc 12*64+5` answers 773 and says it is 12 stacks + 5.
- Write `s` for a stack, `b` for a shulker box and `c` for a large chest: `/calc 3s+12`, `/calc 2b/9`.
- Brackets, powers, decimals and `k` for a thousand: `/calc (3+4)*2^3`, `/calc 10k/4`.
- `/calc 200 of 16` counts in stacks of 16, for ender pearls and signs.
- Click the answer to copy it. `ans` is the last answer: `/calc ans*2`.

## Good to know

- Client side only: the server never sees what you calculate.
- A stack is 64, a shulker box is 27 stacks and a large chest is 54 stacks.
- English and Turkish.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the jar from [Releases](https://github.com/wKerem-tech/stack-math/releases) in your `mods` folder.

## Build

`./gradlew build` needs Java 25 for Gradle and Java 21 for the mod, and puts the jar in `build/libs`. `./gradlew runClientGameTest` starts the real game and plays through the mod; the same test runs on every push.

## License

[MIT](LICENSE). The code was written with [Claude Code](https://claude.com/claude-code).
