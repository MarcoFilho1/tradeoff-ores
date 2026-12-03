# Tradeoff Ores

A vanilla-style Fabric mod for Minecraft Java 26.1.2. Each ore gives armor and tools an effect with a benefit and a cost. You fuse the ore onto existing gear at the smithing table.

Status: test build 0.1.0 (Plan 1). Only one ore exists: **Celerita** (Celerite, theme: haste). The other five ores (Brasita, Vitalita, Pluminita, Zefirita, Umbrita) come in Plan 2. The full design is in `docs/superpowers/specs/2026-12-03-mod-minerios-design.md`.

## What Celerita does

- Ore: deepslate/tuff veins below Y 0. Needs a diamond pickaxe. Drops raw celerita. Smelt it to a fragment, then craft 4 fragments into 1 ingot.
- Fusion: put iron, diamond or netherite armor or a tool with ingots at the smithing table. No smithing template is needed.
- Armor: faster block breaking, slower movement. The full set adds mining momentum (+4% per block, up to +20%).
- Tools: pickaxe, axe, shovel, hoe and sword each get a benefit and a cost. Iron gives 50% of the benefit, diamond 80%, netherite 100%. The cost is always 100%.
- Plates: fused gear shows amber plates. Tooltips show every number.

## Install

1. Install Fabric Loader 0.20.1 or newer for Minecraft 26.1.2.
2. Install Fabric API for 26.1.2.
3. Put `tradeoff-ores-0.1.0.jar` in the `mods` folder.

Use a new, separate instance and a new test world. Do not use your main world.

## How to test

See [docs/teste-no-jogo.md](docs/teste-no-jogo.md) (Portuguese).

## Builder decisions

- No smithing template is needed. Version 26.1.2 allows smithing without a template.
- The fusion spends ingots per piece (chestplate 4, leggings 3, helmet 2, boots 2, pickaxe 3, axe 3, sword 2, hoe 2, shovel 1).
- The base changes only the benefit. The cost stays at 100%.
- Fusing the same ore again spends ingots again.
- Axe: fells only logs of the same block, going upward, at most 4/6/8 logs (iron/diamond/netherite) including the cut log. It works only if the logs touch natural leaves. Crouching disables it. Known limit: cutting a wall log that touches a trunk diagonally can still fell that tree.
- Shovel: also breaks the block above, if the shovel is the correct tool for it.
- Hoe: a line of 3 (iron) or 3x3 (diamond, netherite). Each tilled block costs durability x3.
- The pickaxe (x2) and hoe (x3) factors also apply to the durability lost per hit on a mob (4 and 6, against 2 in vanilla). They do not change attack damage.
- Mining momentum counts only blocks with hardness above 0.
- Armor plates have no drop shadow (cutout render type). The owner may decide on this.
- The vanilla item definitions (`assets/minecraft/items`) are overridden for the 15 fusable tools.
- License: provisional, All Rights Reserved.
- Worldgen is untuned: veins of up to 3 blocks, 2 per chunk, Y -64 to 0, in deepslate and tuff.

## Development

You need any JDK to start Gradle. Gradle downloads JDK 25 by itself (see `gradle/gradle-daemon-jvm.properties`).

```
./gradlew build              # jar in build/libs
./gradlew test               # unit tests
./gradlew runGameTest        # server game tests
./gradlew runClientGameTest  # client game tests with screenshots
./gradlew runDatagen         # regenerate data
./gradlew runClient -Piris   # dev client with Iris and Sodium
```
