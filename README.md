<div align="center">

# ⛏️ Tradeoff Ores

**Six new ores for Minecraft. Each one gives a power and takes a price.**

![Minecraft Java 26.1.2](https://img.shields.io/badge/Minecraft_Java-26.1.2-3c8527)
![Fabric Loader 0.20.1+](https://img.shields.io/badge/Fabric_Loader-0.20.1%2B-dbd0b4)
![Test build 0.3.2](https://img.shields.io/badge/version-0.3.2_(test)-f0a020)
![MIT License](https://img.shields.io/badge/license-MIT-blue)

<img src="docs/img/armaduras-netherite.png" alt="Netherite armor fused with the six ores" width="900">

<sub>Celerite · Brasite · Vitalite · Pluminite · Zephyrite · Umbrite</sub>

[The ores](#the-six-ores) · [Crafting](#how-to-craft) · [Armor](#armor) · [Tools](#tools) · [Install](#install)

[Leia em português](README.pt-BR.md)

</div>

---

Tradeoff Ores is a vanilla-style Fabric mod. You fuse an ore onto your iron, diamond or netherite gear. The piece gains a benefit and a cost.

## The six ores

<div align="center">

<img src="docs/img/minerios.png" alt="The seven ore blocks" width="900">

<sub>Celerite · Brasite (stone) · Brasite (deepslate) · Vitalite · Pluminite · Zephyrite · Umbrite</sub>

</div>

Each ore appears only in its own place, in veins of up to 3 blocks. You need a diamond pickaxe or better.

| Ore | You gain | You pay | Where to find it | Full set |
|---|---|---|---|---|
| 🟠 **Celerite** (Haste) | +80% mining speed | -20% movement speed | Overworld, Y -64 to 0, deepslate and tuff | Mining momentum: +4% per block, up to +20% |
| 🔴 **Brasite** (Strength) | +5 melee damage | -25% attack speed | Overworld, Y -64 to 64, within 5 blocks of lava | 60% knockback resistance |
| 🩷 **Vitalite** (Life) | +4 hearts | Hunger drains 50% faster | Lush Caves, Y -64 to 64 | Regeneration I for 5 s below 4 hearts (2 min cooldown) |
| 🔵 **Pluminite** (Jump) | Jump like Jump Boost II and +4 blocks of safe fall | -25% armor | Dripstone Caves, Y -64 to 64 | Half fall damage; does not trample farmland |
| ⚪ **Zephyrite** (Wind) | +30% movement speed | -2 hearts | Jagged, Frozen and Stony Peaks, Y 100 to 256 | Sprinting costs no hunger |
| 🟣 **Umbrite** (Shadow) | Mobs notice you only from closer (up to -50%) | -20% melee damage | Deep Dark, Y -64 to -20 | The Warden and sculk sensors do not notice your steps |

<sub>Values are the total for 4 netherite pieces.</sub>

## How to craft

<table>
<tr>
<th width="33%">1. Furnace</th>
<th width="33%">2. Crafting table</th>
<th width="33%">3. Smithing table</th>
</tr>
<tr>
<td><img src="docs/img/en/furnace.png" alt="The furnace turns raw ore into a fragment" width="260"></td>
<td><img src="docs/img/en/crafting.png" alt="Four fragments make an ingot" width="260"></td>
<td><img src="docs/img/en/smithing.png" alt="Netherite chestplate with Celerite ingots" width="260"></td>
</tr>
<tr>
<td>Smelt the raw ore. You get <b>fragments</b>.</td>
<td>Combine 4 fragments. You get <b>1 ingot</b>.</td>
<td>Add the piece and the ingots. <b>No template needed.</b></td>
</tr>
</table>

Ingots per piece:

| Chestplate | Leggings | Helmet | Boots | Pickaxe | Axe | Sword | Hoe | Shovel |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| 4 | 3 | 2 | 2 | 3 | 3 | 2 | 2 | 1 |

## Armor

The piece keeps its protection, durability and enchantments. The colored plates show the ore.

<div align="center">

**Diamond base**

<img src="docs/img/armaduras-diamante.png" alt="Fused diamond armor" width="800">

**Iron base**

<img src="docs/img/armaduras-ferro.png" alt="Fused iron armor" width="800">

</div>

The item tooltip shows the exact numbers:

<div align="center">

<img src="docs/img/en/tooltip.png" alt="Tooltip of a netherite chestplate with Celerite" width="620">

</div>

- **Benefit** = cap x piece weight x base strength.
- **Cost** = cap x piece weight. The cost never changes with the base.
- **Piece weight:** chestplate 35%, leggings 30%, helmet 20%, boots 15%.
- **Base strength:** iron 50%, diamond 80%, netherite 100%.

## Tools

<details>
<summary><b>See the effect of every tool (30 combinations)</b></summary>

Iron gives 50% of the benefit, diamond 80% and netherite 100%. The cost is always 100%.

| Ore | Pickaxe | Axe | Shovel | Hoe | Sword |
|---|---|---|---|---|---|
| Celerita | +40% mining speed / durability x2 | Fells a tree (up to 4/6/8 logs) / hunger and 1 durability per log | Breaks the block above too / -20% mining speed | Tills a line of 3 (iron) or 3x3 / durability x3 | +20% attack speed / -1 damage |
| Brasita | Breaks stone in a line of 3 (iron) or 3x3 / -40% mining speed | Shield stays disabled longer (1 + strength times) / -15% attack speed | Hit knockback +1.0 / -20% mining speed | Harvests ripe crops in the area, no replant / hunger | +3 damage / -20% attack speed |
| Vitalita | Breaking an ore heals up to half a heart (10 s cooldown) / -15% mining speed | Extra apple from oak leaves / -10% mining speed | Extra wheat seed and oak sapling from grass / -10% mining speed | Nearby crops may grow a stage when you till / hunger | Heals 15% x strength of damage dealt (15% is the netherite value) / -15% damage |
| Pluminita | Mines in the air with a smaller slowdown (netherite: none; iron divides by about 2.24, diamond by about 1.38, instead of 5) / durability x1.5 | Same, for logs / -10% damage | Shift + right click launches you up (about 1.25 blocks; 60/strength ticks cooldown) / 2 durability per use | +1 block interaction range / durability x2 | +50% damage while falling / -15% damage on the ground |
| Zefirita | +1 block mining reach / -15% mining speed | +1.0 knockback / -10% damage | +15% movement speed while held / -15% mining speed | +2 blocks interaction range / durability x2 | +1 block attack reach / -2 damage |
| Umbrita | Block-break vibrations are silenced by chance / -15% mining speed | Blinds the target (40 ticks x strength) / -15% attack speed | Same silence as the pickaxe / -10% mining speed | Crops near you grow in the dark (radius 4 x strength) / durability x2 | Double damage from behind (x(1 + strength)) / -25% damage from the front |

Fusion works as in Plan 1: iron, diamond or netherite gear plus ingots at the smithing table. The ingot count per piece is in "Builder decisions".

</details>

## Install

1. Install Fabric Loader 0.20.1 or newer for Minecraft 26.1.2.
2. Install Fabric API for 26.1.2.
3. Put `tradeoff-ores-0.3.2.jar` in the `mods` folder.

Use a new, separate instance and a new test world. Do not use your main world.

## More details

<details>
<summary><b>Rules players should know</b></summary>

- In creative mode, the **Tradeoff Ores** tab has every ore block, raw ore, fragment and ingot, plus all 162 fused pieces (6 ores × iron, diamond and netherite × 9 pieces). The items also sit in the game tabs: ingots, fragments and raw ores after the netherite ingot (Ingredients), ore blocks after deepslate diamond ore (Natural Blocks).
- Raw ores, fragments and ingots show a gray next-step hint in the tooltip: smelt the raw ore, combine 4 fragments into an ingot, fuse the ingot at the smithing table.
- Crouching makes area tools act on one block only (no area). These are: Celerita axe, shovel and hoe; Brasita pickaxe and hoe; Vitalita hoe.
- Area tools respect protection (spawn protection and similar rules).
- The Brasita pickaxe breaks only stone of `#minecraft:base_stone_overworld`. Other blocks in the area stay.
- The iron Brasita pickaxe, on the top or bottom face, breaks a line of 3 across your horizontal facing, from left to right: facing north or south gives the x axis, facing east or west gives the z axis (same rule as the hoe).
- Mining momentum does not count the extra blocks of the Brasita pickaxe, only the block you break. It still counts the extra blocks of the Celerita axe and shovel.
- The extra drops of Vitalita tools (apples, seeds, saplings) ignore Fortune and Silk Touch.
- Umbrita silences only steps, falls, swimming and splashes (armor set) and block-break vibrations by chance (pickaxe and shovel). The sound still plays.
- The Vitalita hoe costs hunger only when a crop it can grow is near and you may change that spot. With no young crop nearby, or only crops in protected areas, it costs no hunger.
- The sweep attack of a sword uses normal damage. Only the main target gets the ore multiplier.
- The Brasita shovel gives attack_knockback 1.0 at full strength.

</details>

<details>
<summary><b>How to test</b></summary>

See [docs/teste-no-jogo.md](docs/teste-no-jogo.md) (Portuguese).

</details>

<details>
<summary><b>Builder decisions</b></summary>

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
- License: MIT (see LICENSE).
- Worldgen was measured with a survey test: about 3 to 4 hours of branch mining in the right place per 44 blocks of ore (veins of up to 3 blocks). Survey results: Celerita 4.1 h, Brasita 3.1 h, Vitalita 3.9 h, Pluminita 3.7 h, Zefirita 4.0 h, Umbrita 4.1 h. The peaks of Zefirita are a rare biome, so finding them takes extra travel. Attempts per chunk: Celerita 18 (Y -64 to 0), Brasita 48 (Y -64 to 64, only near lava; stone gives Brasite ore and deepslate gives Deepslate brasite ore), Vitalita 64 (Y -64 to 64), Pluminita 52 (Y -64 to 64), Zefirita 92 (Y 100 to 256), Umbrita 13 (Y -64 to -20). Most attempts miss: they fall outside the biome rock, in air or in water.

</details>

<details>
<summary><b>Development</b></summary>

You need any JDK to start Gradle. Gradle downloads JDK 25 by itself (see `gradle/gradle-daemon-jvm.properties`).

```
./gradlew build              # jar in build/libs
./gradlew test               # unit tests
./gradlew runGameTest        # server game tests
./gradlew runClientGameTest  # client game tests with screenshots
./gradlew runDatagen         # regenerate data
./gradlew runGameTest -PoreSurvey -PoreSurveySeeds=<seed> -PgametestFilter="tradeoff_ores_test:ore_survey_*"  # rarity survey, one seed per run
./gradlew runClient -Piris   # dev client with Iris and Sodium
```

Developer note: `python3 tools/gen_textures.py` rewrites `src/main/resources/assets/tradeoff_ores/textures/item/overlay/celerita_hoe.png` with the same pixels but different bytes. Run `git checkout` on that file afterwards. Never commit a changed version of it.

</details>

The full design is in [docs/superpowers/specs](docs/superpowers/specs/2026-12-03-mod-minerios-design.md). License [MIT](LICENSE).
