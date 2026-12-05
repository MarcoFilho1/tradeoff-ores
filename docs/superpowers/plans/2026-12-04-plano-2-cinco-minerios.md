# Plano 2 — Os outros 5 minérios

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Acrescentar Brasita, Vitalita, Pluminita, Zefirita e Umbrita sobre a base do Plano 1, cada um do bloco no mundo até a armadura, o benefício do conjunto, as 5 ferramentas, a dica e o visual.

**Architecture:** O Plano 1 já calcula e aplica tudo o que é atributo a partir de `OreProfiles`. Este plano acrescenta: (1) dados dos 5 perfis; (2) "efeitos especiais" de armadura que não são atributos (exaustão, detecção), com a mesma regra de peso e base; (3) um estado por jogador no servidor que guarda esses valores e o conjunto ativo, lido por mixins pequenos; (4) comportamentos de ferramenta por minério, no padrão de `CeleritaToolBehaviors`, com os números escalados pela base em uma classe pura `ToolNumbers`.

**Tech Stack:** igual ao Plano 1 — Java 25, Fabric Loader 0.20.1 + Fabric API 0.155.3+26.1.2, Loom 1.15.5, nomes oficiais da Mojang, JUnit 5, Fabric GameTest API, datagen da Fabric API.

**Spec:** `docs/superpowers/specs/2026-12-03-mod-minerios-design.md`. Leia também `.superpowers/plano-1-ledger.md` (decisões e lições do Plano 1) antes da Tarefa 1.

## Global Constraints

- Tudo do Plano 1 continua valendo: pesos 0,35/0,30/0,20/0,15; força da base ferro 0,5 · diamante 0,8 · netherite 1,0; **a base muda só o benefício, o custo fica em 100%**; lingotes por peça; fusão só em ferro/diamante/netherite e nas 5 ferramentas.
- Nomes en_us: Brasite, Vitalite, Pluminite, Zephyrite, Umbrite. Cores e pedras: spec seção 5.
- Lógica no servidor; só visual e dicas no cliente. Usar atributo do jogo sempre que existir; mixin só quando não existir atributo nem evento.
- Toda ferramenta que age em mais de um bloco respeita `mayInteract`, `mayUseItemAt` e a proteção do spawn, para nos blocos inquebráveis e age em um bloco só quando o jogador está agachado (lição do Plano 1).
- Benefícios que não são números escalam pela base como decidido na Tarefa de cada ferramenta (spec seção 12).
- Modificadores do mod são temporários (não salvos), com ids `tradeoff_ores:armor/…`, `tool/…`, `set/…`.
- Commits sem linhas de atribuição. Branch `feature/plano-2-cinco-minerios`, criada a partir de `develop`.
- Toda classe nova de gametest entra à mão em `src/gametest/resources/fabric.mod.json` (lição do Plano 1).
- Texturas: 16×16, geradas por `tools/gen_textures.py`. Faixa de ferramenta sem linha escura que pareça buraco (lição da enxada da Celerita).

## Review Focus

1. **Vida extra que some ao trocar de item:** jogador com Vitalita e 28 de vida troca o item da mão. Esperado: continua com 28. Hoje `recompute` tira e põe todos os modificadores, e tirar `max_health` corta a vida. Teste na Tarefa 4.
2. **Tirar a armadura de Vitalita com vida cheia:** vida 28, tira o peitoral. Esperado: a vida cai para o novo máximo e o jogador não morre. Teste na Tarefa 4.
3. **Picareta 3×3 e colheita 3×3 em área protegida ou em blocos que não são pedra:** esperado: só pedra quebra; baú, minério, bedrock e blocos de outro jogador ficam. Teste na Tarefa 7.
4. **Golpes que não são corpo a corpo:** flecha do jogador que segura a espada de Umbrita ou de Pluminita. Esperado: dano normal. Teste na Tarefa 9.
5. **Silêncio da Umbrita só onde deve:** sensor de sculk perto do jogador com o conjunto de Umbrita. Esperado: passos não ativam o sensor, mas abrir um baú ou colocar um bloco ainda ativa. Teste na Tarefa 6.

---

### Task 1: Conteúdo dos 5 minérios

**Files:**
- Modify: `registry/ModBlocks.java`, `registry/ModItems.java`, `worldgen/ModOreFeatures.java`, datagen em `src/client/java/.../datagen/*` (trocar o filtro "tem perfil" por "todos os minérios")
- Modify: `tools/gen_textures.py` (novos `STONES` e entradas em `ORES`)
- Create: texturas `textures/block/<id>_ore.png`, `textures/item/{raw_<id>,<id>_fragment,<id>_ingot}.png`
- Modify: `src/gametest/java/.../gametest/CeleritaOreGameTest.java` → renomear para `OreBlocksGameTest.java` (todos os minérios)

**Interfaces:**
- Produces: `ModBlocks.oreBlock(OreType)`, `ModItems.raw/fragment/ingot(OreType)` válidos para os 6 minérios; tag `tradeoff_ores:ingots/<id>`; receita `fusion_<id>` para os 6; `OreType.blockProps(): OreBlockProps` com `record OreBlockProps(float hardness, float resistance, String soundId)`.

Decisões:

| Minério | Dureza / resistência | Som | Pedra da textura |
|---|---|---|---|
| Brasita | 3,0 / 3,0 | `stone` | `stone` |
| Vitalita | 3,0 / 3,0 | `stone` | `mossy` (pedra com manchas de musgo) |
| Pluminita | 3,0 / 3,0 | `dripstone_block` | `dripstone` |
| Zefirita | 3,0 / 3,0 | `calcite` | `calcite` |
| Umbrita | 4,5 / 3,0 | `deepslate` | `deepslate` (já existe) |

- Celerita continua 4,5 / 3,0, som de tufo. Paletas e emblemas: spec seção 5 e 10.2.
- Fusão sem perfil (nenhum caso depois da Tarefa 3) não dá efeito; entre a Tarefa 1 e a 3 isso é esperado.

- [ ] **Step 1: Criar a branch** `feature/plano-2-cinco-minerios` a partir de `develop`.
- [ ] **Step 2: Escrever `OreBlocksGameTest`** com um teste gerado por minério (`@GameTest` por método ou fábrica de testes): picareta de diamante → 1 `raw_<id>`; picareta de ferro → nada; Toque de seda → o bloco.
- [ ] **Step 3: Rodar** `./gradlew runGameTest`. Esperado: FAIL nos 5 novos.
- [ ] **Step 4: Implementar** os registros para todos os `OreType`, `blockProps`, os providers e as texturas (`python3 tools/gen_textures.py`).
- [ ] **Step 5: Rodar** `./gradlew runDatagen test runGameTest`. Esperado: PASS; `src/main/generated` tem modelos, saque, receitas e nomes dos 6.
- [ ] **Step 6: Commit** `feat: blocos, itens e receitas dos outros 5 minérios`.

---

### Task 2: Geração no mundo

**Files:**
- Create: `data/tradeoff_ores/worldgen/{configured_feature,placed_feature}/ore_<id>.json` para os 5
- Create: `worldgen/NearFluidPlacement.java` (modificador de colocação `tradeoff_ores:near_fluid`)
- Modify: `worldgen/ModOreFeatures.java` (seletor de bioma por minério)
- Test: `src/gametest/java/.../gametest/OreGenGameTest.java`

**Interfaces:**
- Produces: `NearFluidPlacement(TagKey<Fluid> fluid, int radius)` com codec `{"fluid": "#minecraft:lava", "radius": 5}`; `ModOreFeatures.biomes(OreType): Predicate<BiomeSelectionContext>`.

Decisões (pontos de partida; o ajuste fino é no teste do dono, meta do spec seção 6):

| Minério | Biomas | Alvo | Altura | Tentativas por chunk |
|---|---|---|---|---|
| Brasita | `foundInOverworld` | `#minecraft:stone_ore_replaceables` | Y 0 a 64 | 24, com `near_fluid` lava raio 5 |
| Vitalita | `minecraft:lush_caves` | `#minecraft:stone_ore_replaceables` | Y −64 a 64 | 4 |
| Pluminita | `minecraft:dripstone_caves` | pedra e `minecraft:dripstone_block` | Y −64 a 64 | 4 |
| Zefirita | `jagged_peaks`, `frozen_peaks`, `stony_peaks` | pedra e `minecraft:calcite` | Y 100 a 256 | 6 |
| Umbrita | `minecraft:deep_dark` | `#minecraft:deepslate_ore_replaceables` | Y −64 a −20 | 4 |

- Todos: `minecraft:ore` tamanho 3, `discard_chance_on_air_exposure` 0, `in_square`, `biome`.
- `near_fluid` passa a posição adiante só se existe o fluido da tag em um cubo de raio `radius` em volta dela.

- [ ] **Step 1: Escrever `OreGenGameTest`**: `nearFluidComLava` (lava a 3 blocos → o modificador devolve a posição); `nearFluidSemLava` (→ nada); `featuresColocamMinerio` (para cada minério, `/place feature tradeoff_ores:ore_<id>` sobre um bloco do alvo dele → aparece pelo menos 1 bloco do minério; para a Brasita, com lava ao lado).
- [ ] **Step 2: Rodar** `./gradlew runGameTest`. Esperado: FAIL.
- [ ] **Step 3: Implementar** o modificador (registro do `PlacementModifierType`), os JSON e os seletores.
- [ ] **Step 4: Rodar** `./gradlew runGameTest`. Esperado: PASS.
- [ ] **Step 5: Commit** `feat: geração dos 5 minérios nos seus biomas`.

---

### Task 3: Perfis dos 5 minérios e efeitos especiais (Java puro)

**Files:**
- Create: `core/SpecialSpec.java`
- Modify: `core/OreProfile.java`, `core/OreProfiles.java`, `core/EffectMath.java`
- Test: `src/test/java/.../core/EffectMathTest.java`, `.../core/OreProfilesTest.java`

**Interfaces:**
- Produces:
  - `record SpecialSpec(String key, double cap)`; chaves `"exhaustion"` e `"detection"` (constantes em `SpecialSpec`).
  - `OreProfile` ganha `List<SpecialSpec> armorSpecialBenefitCap, List<SpecialSpec> armorSpecialCostCap` (depois de `armorCostCap`).
  - `EffectMath.armorSpecials(List<WornPiece>): Map<String, Double>` — mesma regra: benefício × peso × força; custo × peso.
  - `OreProfiles.of(ore)` presente para os 6.

Perfis (valores do spec 8.2 e 9; `TOTAL` = `ADD_MULTIPLIED_TOTAL`, `BASE` = `ADD_MULTIPLIED_BASE`, `ADD` = `ADD_VALUE`):

| Minério | Armadura: benefício (teto) | Armadura: custo (teto) |
|---|---|---|
| Brasita | `attack_damage` +5 ADD | `attack_speed` −0,25 TOTAL |
| Vitalita | `max_health` +8 ADD | especial `exhaustion` 0,5 |
| Pluminita | `jump_strength` +0,2 ADD (Salto II); `safe_fall_distance` +4 ADD | `armor` −0,25 TOTAL |
| Zefirita | `movement_speed` +0,30 TOTAL | `max_health` −4 ADD |
| Umbrita | especial `detection` 0,5 | `attack_damage` −0,20 TOTAL |

| Minério | Ferramenta: benefício (× força) | Ferramenta: custo | Durabilidade |
|---|---|---|---|
| Brasita | pá `attack_knockback` +0,5 ADD; espada `attack_damage` +3 ADD | picareta `block_break_speed` −0,40 BASE; machado `attack_speed` −0,15 TOTAL; pá `block_break_speed` −0,20 BASE; espada `attack_speed` −0,20 TOTAL | — |
| Vitalita | — | picareta −0,15 BASE; machado −0,10 BASE; pá −0,10 BASE (todos `block_break_speed`); espada `attack_damage` −0,15 TOTAL | — |
| Pluminita | enxada `block_interaction_range` +1 ADD | machado `attack_damage` −0,10 TOTAL | picareta 1,5; enxada 2,0 |
| Zefirita | picareta `block_interaction_range` +1; machado `attack_knockback` +1,0; pá `movement_speed` +0,15 TOTAL; enxada `block_interaction_range` +2; espada `entity_interaction_range` +1 (ADD, salvo indicado) | picareta e pá `block_break_speed` −0,15 BASE; machado `attack_damage` −0,10 TOTAL; espada `attack_damage` −2 ADD | enxada 2,0 |
| Umbrita | — | picareta −0,15 BASE; pá −0,10 BASE (`block_break_speed`); machado `attack_speed` −0,15 TOTAL | enxada 2,0 |

- `attack_knockback` +0,5 na pá da Brasita é ponto de partida para "empurra 2 blocos"; a Tarefa 7 confere no jogo.
- Celerita ganha listas especiais vazias; nenhum valor dela muda.

- [ ] **Step 1: Escrever os testes**:

```java
@Test void peitoralNetheriteBrasita() { // attack_damage +1.75 ADD, attack_speed -0.0875 TOTAL
  var m = EffectMath.armorModifiers(List.of(new WornPiece(ArmorPiece.CHEST, OreType.BRASITA, BaseTier.NETHERITE)));
  assertEquals(1.75, m.get(new AttrKey("attack_damage", AttrOp.ADD_VALUE)), 1e-9);
  assertEquals(-0.0875, m.get(new AttrKey("attack_speed", AttrOp.ADD_MULTIPLIED_TOTAL)), 1e-9);
}
@Test void conjuntoFerroVitalita() { /* 4 peças IRON: max_health +4.0; armorSpecials exhaustion 0.5 (custo não escala) */ }
@Test void pluminitaDuasLinhas() { /* calça DIAMOND: jump_strength 0.048, safe_fall_distance 0.96, armor -0.075 */ }
@Test void vitalitaMaisZefiritaSomam() { /* peitoral Vitalita NETHERITE + calça Zefirita NETHERITE: max_health 2.8 - 1.2 = 1.6 */ }
@Test void umbritaDeteccao() { /* capacete DIAMOND: armorSpecials detection 0.08 */ }
@Test void espadaZefiritaFerro() { /* toolModifiers: entity_interaction_range +0.5, attack_damage -2 */ }
@Test void todosOsMineriosTemPerfil() { /* OreProfiles.of(o).isPresent() para os 6 */ }
```

- [ ] **Step 2: Rodar** `./gradlew test --tests '*EffectMathTest*' --tests '*OreProfilesTest*'`. Esperado: FAIL.
- [ ] **Step 3: Implementar** `SpecialSpec`, os campos novos, `armorSpecials` e os 5 perfis.
- [ ] **Step 4: Rodar** `./gradlew test`. Esperado: PASS (os testes do Plano 1 continuam passando).
- [ ] **Step 5: Commit** `feat: perfis dos 5 minérios e efeitos especiais de armadura`.

---

### Task 4: Aplicação sem perder vida e efeitos especiais da armadura

**Files:**
- Create: `effects/PlayerEffectState.java`
- Create: `mixin/PlayerExhaustionMixin.java`, `mixin/LivingEntityVisibilityMixin.java`
- Modify: `effects/EquipmentEffects.java`, `effects/AttributeIds.java` (atributos novos), `TradeoffOres.java`, `tradeoff_ores.mixins.json`
- Test: `src/gametest/java/.../gametest/OreEffectsGameTest.java`

**Interfaces:**
- Consumes: `EffectMath.armorModifiers`, `EffectMath.armorSpecials`, `EffectMath.fullSet`.
- Produces:
  - `PlayerEffectState.special(Player, String key): double` (0 sem efeito) e `PlayerEffectState.fullSet(Player): Optional<OreType>` — lidos por mixins e pelas Tarefas 5 a 10; preenchidos em `EquipmentEffects.recompute`; apagados em `ServerPlayConnectionEvents.DISCONNECT` e `ServerLifecycleEvents.SERVER_STOPPED`. Guardar por `UUID`, nunca o `ServerPlayer`.
  - `EquipmentEffects.recompute` passa a **comparar**: remove só os modificadores do mod que não estão no novo conjunto e usa `addOrUpdateTransientModifier` para os outros.

Decisões:
- Exaustão: `Player.causeFoodExhaustion(float)` multiplica por `1 + special(player, "exhaustion")`.
- Detecção: `LivingEntity.getVisibilityPercent(Entity looker)` multiplica por `1 − special(target, "detection")` quando o alvo é jogador e quem olha é `Mob`.

- [ ] **Step 1: Escrever os gametests**: `vidaExtraNaoSomeAoTrocarItem` (conjunto Vitalita netherite, vida 28, troca o item da mão principal → vida 28); `tirarPeitoralVitalitaCortaVida` (vida 28, tira o peitoral → vida = novo máximo, jogador vivo); `zefiritaTiraDoisCoracoes` (conjunto netherite → max_health 16); `vitalitaGastaFomeMaisRapido` (conjunto ferro, `causeFoodExhaustion(4)` → exaustão 6); `umbritaReduzVisibilidade` (conjunto netherite, zumbi olhando → `getVisibilityPercent` = 0,5); `pluminitaPulaMaisAlto` (conjunto netherite → `jump_strength` 0,62, `safe_fall_distance` 7, armadura ×0,75); `alcanceZefirita` (enxada netherite na mão → `block_interaction_range` +2; na mão secundária → padrão).
- [ ] **Step 2: Rodar** `./gradlew runGameTest`. Esperado: FAIL.
- [ ] **Step 3: Implementar** o estado, o `recompute` por comparação e os dois mixins.
- [ ] **Step 4: Rodar** `./gradlew test runGameTest`. Esperado: PASS, incluindo os testes do Plano 1.
- [ ] **Step 5: Commit** `feat: efeitos especiais de armadura e troca de equipamento sem perder vida`.

---

### Task 5: Conjuntos da Brasita, da Vitalita e da Pluminita

**Files:**
- Create: `core/CooldownTracker.java` (puro), `effects/SetPerks.java`
- Create: `mixin/FarmBlockMixin.java`
- Modify: `effects/EquipmentEffects.java` (chama `SetPerks.apply`), `tradeoff_ores.mixins.json`
- Test: `src/test/java/.../core/CooldownTrackerTest.java`, `src/gametest/java/.../gametest/SetPerksGameTest.java`

**Interfaces:**
- Consumes: `PlayerEffectState.fullSet`.
- Produces: `final class CooldownTracker { CooldownTracker(long ticks); boolean tryUse(long now); }`; `SetPerks.apply(ServerPlayer, Optional<OreType>)` — tira os modificadores `set/` (menos o embalo da Celerita, que continua com `MiningMomentum`) e põe os do conjunto atual.

Decisões:
- Brasita: `knockback_resistance` +0,6 ADD, id `set/brasita_knockback`.
- Vitalita: a cada 10 ticks, se a vida < 8 e `CooldownTracker(2400)` permite, dá Regeneração I por 100 ticks. Um rastreador por jogador em `PlayerEffectState`.
- Pluminita: `fall_damage_multiplier` −0,5 TOTAL, id `set/pluminita_fall`; `FarmBlock.fallOn` não vira terra quando quem cai tem o conjunto de Pluminita.

- [ ] **Step 1: Escrever `CooldownTrackerTest`**: primeiro uso → true; de novo no tick 100 com recarga 2400 → false; no tick 2400 → true.
- [ ] **Step 2: Escrever `SetPerksGameTest`**: `brasitaResisteRecuo` (conjunto → `knockback_resistance` 0,6; tira uma peça → 0); `vitalitaRegeneraAbaixoDeQuatroCoracoes` (vida 6 → Regeneração I; vida 6 de novo 5 s depois → sem efeito novo); `pluminitaQuedaPelaMetade` (`fall_damage_multiplier` 0,5); `pluminitaNaoPisoteiaTerraArada` (cai de 3 blocos em terra arada → continua terra arada); `semConjuntoPisoteia`.
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL.
- [ ] **Step 4: Implementar** `CooldownTracker`, `SetPerks` e o mixin.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Commit** `feat: benefícios de conjunto da Brasita, Vitalita e Pluminita`.

---

### Task 6: Conjuntos da Zefirita e da Umbrita

**Files:**
- Create: `mixin/PlayerSprintExhaustionMixin.java` (ou um alvo a mais no `PlayerExhaustionMixin`), `mixin/StepVibrationMixin.java`
- Modify: `tradeoff_ores.mixins.json`
- Test: `src/gametest/java/.../gametest/SetPerksGameTest.java`

**Interfaces:**
- Consumes: `PlayerEffectState.fullSet`.

Decisões:
- Zefirita: a exaustão de correr (o ramo de corrida de `Player.checkMovementStatistics`) vira 0 com o conjunto. Pular correndo continua gastando.
- Umbrita: com o conjunto, o jogador não emite os eventos de jogo `STEP`, `HIT_GROUND`, `SWIM` e `SPLASH`. Todos os outros eventos continuam (abrir baú, colocar bloco, atacar).

- [ ] **Step 1: Escrever os gametests**: `zefiritaCorrerNaoGastaFome` (corre 20 blocos com o conjunto → exaustão 0); `zefiritaSemConjuntoGasta`; `umbritaPassosNaoAtivamSensor` (anda 5 blocos perto de um sensor de sculk → sensor sem sinal); `umbritaBauAindaAtiva` (abre um baú perto do sensor → sinal); `semConjuntoPassosAtivam`.
- [ ] **Step 2: Rodar** `./gradlew runGameTest`. Esperado: FAIL.
- [ ] **Step 3: Implementar** os dois mixins.
- [ ] **Step 4: Rodar** `./gradlew runGameTest`. Esperado: PASS.
- [ ] **Step 5: Commit** `feat: benefícios de conjunto da Zefirita e Umbrita`.

---

### Task 7: Ferramentas da Brasita

**Files:**
- Create: `core/ToolNumbers.java` (puro), `tools/AreaBreaking.java` (extraído de `CeleritaToolBehaviors`: checagens de permissão e quebra de blocos extras), `tools/BrasitaToolBehaviors.java`, `mixin/ShieldDisableMixin.java`
- Modify: `core/AreaShape.java`, `tools/CeleritaToolBehaviors.java` (usa `AreaBreaking`), `tradeoff_ores.mixins.json`
- Test: `src/test/java/.../core/ToolNumbersTest.java`, `.../core/AreaShapeTest.java`, `src/gametest/java/.../gametest/BrasitaToolsGameTest.java`

**Interfaces:**
- Produces:
  - `AreaShape.faceArea(BaseTier, Pos center, Face face): List<Pos>` — ferro: linha de 3 no plano da face (horizontal); diamante e netherite: 3×3 no plano da face. `enum Face { UP, DOWN, NORTH, SOUTH, EAST, WEST }`.
  - `AreaBreaking.breakExtra(ServerPlayer, ServerLevel, ItemStack tool, List<BlockPos>, Predicate<BlockState>)` — usado pelas Tarefas 7 a 10.
  - `ToolNumbers.shieldDisableMultiplier(BaseTier)` = 1 + força (1,5 / 1,8 / 2,0).

Decisões:
- Picareta: depois de quebrar um bloco de `#minecraft:base_stone_overworld`, quebra os outros blocos da área que também são dessa tag. A face vem do raio de mira do jogador.
- Enxada: quebrar uma plantação madura (`CropBlock` na idade máxima) colhe as maduras da área de `AreaShape.hoeArea`; 0,1 de exaustão por planta extra; não replanta.
- Machado: o tempo em que o escudo do alvo fica desligado é multiplicado por `shieldDisableMultiplier`. Confirme na 26.1.2 onde o jogo lê esse tempo (componente de arma) antes do mixin.
- Pá: o empurrão vem do atributo da Tarefa 3. Se o gametest mostrar menos de 1,5 ou mais de 3 blocos, ajuste o valor no perfil e registre no ledger.

- [ ] **Step 1: Escrever os testes puros**: `faceArea(IRON, …, UP)` → 3 posições; `faceArea(NETHERITE, …, NORTH)` → 9 posições com o mesmo z; `shieldDisableMultiplier` 1,5 / 1,8 / 2,0.
- [ ] **Step 2: Escrever `BrasitaToolsGameTest`**: `picaretaQuebraPedra3x3` (parede de pedra, netherite → 9 blocos); `picaretaNaoQuebraMinerioNemBau` (área com 1 minério de ferro e 1 baú → os dois ficam); `picaretaAgachadoQuebraUm`; `picaretaRespeitaProtecao` (jogador sem permissão na área → só o bloco mirado); `enxadaColheMaduras3x3` (9 trigos, 1 verde → 8 colhidos, o verde fica); `machadoDesligaEscudoPorMaisTempo` (netherite → recarga do escudo do alvo = 2× a do machado comum); `paEmpurraCercaDeDoisBlocos` (zumbi empurrado entre 1,5 e 3 blocos).
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL.
- [ ] **Step 4: Implementar** `ToolNumbers`, `AreaShape.faceArea`, `AreaBreaking` (sem mudar o comportamento da Celerita), `BrasitaToolBehaviors` e o mixin.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS, incluindo `CeleritaToolsGameTest`.
- [ ] **Step 6: Commit** `feat: ferramentas da Brasita`.

---

### Task 8: Ferramentas da Vitalita

**Files:**
- Create: `tools/VitalitaToolBehaviors.java`
- Modify: `core/ToolNumbers.java`, `mixin/HoeItemMixin.java`
- Test: `ToolNumbersTest`, `src/gametest/java/.../gametest/VitalitaToolsGameTest.java`

**Interfaces:**
- Consumes: `CooldownTracker`, `PlayerEffectState`, `AreaShape.hoeArea`.
- Produces: em `ToolNumbers`: `oreHeal(BaseTier)` = 1,0 × força (vida); `extraAppleChance(BaseTier)` = 0,01 × força; `extraSeedChance(BaseTier)` = 0,10 × força; `extraSaplingChance(BaseTier)` = 0,03 × força; `growChance(BaseTier)` = 0,5 × força.

Decisões:
- Picareta: quebrar um bloco de `#c:ores` cura `oreHeal` com recarga de 200 ticks por jogador.
- Machado: quebrar folhas de carvalho ou carvalho-escuro sorteia uma maçã extra com `extraAppleChance` (o jogo dá 0,005; netherite fica 3×).
- Pá: cavar `grass_block` sorteia `wheat_seeds` com `extraSeedChance` e `oak_sapling` com `extraSaplingChance`.
- Enxada: ao arar, cada plantação (`BonemealableBlock` que não está madura) a até 2 blocos na horizontal e 1 na vertical cresce 1 estágio com `growChance`; 0,5 de exaustão por uso.
- Espada: depois do dano (`ServerLivingEntityEvents.AFTER_DAMAGE`), quem atacou corpo a corpo com a espada na mão principal cura 15% × força do dano causado.

- [ ] **Step 1: Escrever os testes puros** dos 5 números para ferro e netherite.
- [ ] **Step 2: Escrever `VitalitaToolsGameTest`**: `picaretaCuraNoMinerio` (vida 10, quebra minério de ferro → 11); `picaretaRecarga` (2 minérios seguidos → só 1 cura); `machadoMacasComSorteFixa` (sorteio forçado a 0 → 1 maçã extra; a 1 → nenhuma); `paSementes` (sorteio forçado → semente extra); `enxadaFazCrescer` (sorteio forçado → trigo vizinho sobe 1 estágio); `espadaCura` (causa 8 de dano com netherite → cura 1,2). Os sorteios usam um `DoubleSupplier` que o teste troca.
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL.
- [ ] **Step 4: Implementar** os comportamentos.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Commit** `feat: ferramentas da Vitalita`.

---

### Task 9: Ferramentas da Pluminita e regras de dano

**Files:**
- Create: `core/DamageRules.java` (puro), `mixin/PlayerAttackDamageMixin.java`, `mixin/PlayerDestroySpeedMixin.java`, `tools/PluminitaToolBehaviors.java`
- Modify: `core/ToolNumbers.java`, `tradeoff_ores.mixins.json`
- Test: `src/test/java/.../core/DamageRulesTest.java`, `ToolNumbersTest`, `src/gametest/java/.../gametest/PluminitaToolsGameTest.java`

**Interfaces:**
- Produces:
  - `record AttackContext(boolean airborne, boolean fromBehind)`; `DamageRules.multiplier(OreType, ToolKind, BaseTier, AttackContext): double` (1,0 quando não há regra). A Tarefa 10 acrescenta a Umbrita.
  - `ToolNumbers.airMiningDivisor(BaseTier)` = 5^(1 − força) (ferro ≈ 2,24; netherite 1); `ToolNumbers.launchCooldownTicks(BaseTier)` = arredondar(60 / força) (120 / 75 / 60).

Decisões:
- `airborne` usa as mesmas condições do golpe crítico do jogo (caindo, fora do chão, sem escada, fora da água, sem cegueira, sem montaria).
- Espada da Pluminita: no ar × (1 + 0,5 × força); no chão × 0,85.
- O mixin de dano age só no golpe corpo a corpo do jogador (`Player.attack`) e só com a ferramenta fundida na mão principal.
- Picareta e machado: `Player.getDestroySpeed` troca a divisão por 5 fora do chão por `airMiningDivisor`.
- Pá: Shift + clique direito (no ar ou num bloco, e nesse caso sem fazer caminho) soma 0,42 à velocidade vertical, zera a distância de queda, gasta 2 de durabilidade e põe a pá em recarga (`ItemCooldowns`) por `launchCooldownTicks`.

- [ ] **Step 1: Escrever os testes puros**: `DamageRules` Pluminita espada netherite no ar → 1,5; ferro no ar → 1,25; no chão → 0,85; outra ferramenta → 1,0. `airMiningDivisor` netherite → 1,0; ferro → 5^0,5. `launchCooldownTicks` 120 / 75 / 60.
- [ ] **Step 2: Escrever `PluminitaToolsGameTest`**: `picaretaNoArCavaComoNoChao` (netherite no ar → mesma velocidade que no chão); `paLancaParaCima` (velocidade vertical > 0,4, durabilidade −2, recarga ativa); `paEmRecargaNaoLanca`; `espadaNoArDaMaisDano` (zumbi, golpe caindo → dano × 1,5 sobre a base); `flechaNaoMuda` (flecha do jogador com a espada na mão → dano normal); `picaretaGastaUmaVezEMeia` (média em 20 blocos entre 1,3 e 1,7 por bloco).
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL.
- [ ] **Step 4: Implementar** `DamageRules`, os mixins e a pá.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Commit** `feat: ferramentas da Pluminita e regras de dano`.

---

### Task 10: Ferramentas da Umbrita

**Files:**
- Create: `tools/UmbritaToolBehaviors.java`, `mixin/BlockDestroyGameEventMixin.java`, `mixin/CropBlockLightMixin.java`
- Modify: `core/DamageRules.java`, `core/ToolNumbers.java`, `tradeoff_ores.mixins.json`
- Test: `DamageRulesTest`, `ToolNumbersTest`, `src/gametest/java/.../gametest/UmbritaToolsGameTest.java`

**Interfaces:**
- Consumes: `DamageRules`, `AttackContext`, `PlayerAttackDamageMixin`.
- Produces: `ToolNumbers.silentChance(BaseTier)` = força; `ToolNumbers.blindTicks(BaseTier)` = arredondar(40 × força); `ToolNumbers.darkGrowthRadius(BaseTier)` = arredondar(4 × força) (2 / 3 / 4).

Decisões:
- Picareta e pá: ao quebrar um bloco, o evento `BLOCK_DESTROY` não sai com chance `silentChance`. O som continua para o jogador.
- Machado: o golpe dá Cegueira por `blindTicks`.
- Espada: `fromBehind` quando o ângulo entre o olhar do alvo e a direção do atacante passa de 90°. Pelas costas × (1 + força); de frente × 0,75.
- Enxada: uma plantação recebe o tique aleatório de crescimento mesmo com luz < 9 quando há um jogador a até `darkGrowthRadius` blocos com a enxada de Umbrita na mão principal.

- [ ] **Step 1: Escrever os testes puros**: `DamageRules` Umbrita espada netherite pelas costas → 2,0; ferro pelas costas → 1,5; de frente → 0,75. `silentChance`, `blindTicks` 20 / 32 / 40, `darkGrowthRadius` 2 / 3 / 4.
- [ ] **Step 2: Escrever `UmbritaToolsGameTest`**: `picaretaNetheriteNaoAtivaSensor`; `picaretaComumAtivaSensor`; `machadoCega`; `espadaPelasCostas` (dano × 2); `espadaDeFrente` (× 0,75); `enxadaCresceNoEscuro` (trigo no escuro com a enxada por perto → cresce em N tiques forçados; sem a enxada → não cresce).
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL.
- [ ] **Step 4: Implementar** os comportamentos e os mixins.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Commit** `feat: ferramentas da Umbrita`.

---

### Task 11: Dicas dos 5 minérios

**Files:**
- Modify: `core/EffectText.java`, `client/FusionTooltip.java`, `datagen/ModLangProvider.java`
- Test: `src/test/java/.../core/EffectTextTest.java`

**Interfaces:**
- Consumes: `OreProfiles`, `SpecialSpec`, `ToolNumbers`, `DamageRules`.
- Produces: `EffectText.lines` cobre especiais e comportamentos dos 6 minérios; `EffectText.format` passa a depender da operação: `ADD_MULTIPLIED_*` → porcentagem; `ADD_VALUE` → número com sinal, e `max_health` em corações (valor ÷ 2).

Decisões:
- Linhas novas por tipo de valor: alcance "+1 bloco de alcance"; pulo "+0.2 de força do pulo"; queda "+4 blocos de queda sem dano"; vida "+4 corações"; especiais "+50% de exaustão" e "−50% de distância de detecção"; comportamentos com o número da base (por exemplo "Escudo do alvo desligado por 1.8× o tempo", "Recarga de 3.8 s"). Números com ponto, como no Plano 1.
- Uma chave de benefício de conjunto por minério (`tradeoff_ores.tooltip.set.<id>`), pt_br e en_us, com o texto do spec 8.2.

- [ ] **Step 1: Escrever os testes**: peitoral netherite Vitalita → `{benefício max_health 2.8 (formatado "+1.4 corações"), custo exhaustion 0.175}`; picareta diamante Brasita → `{benefício área 3×3, custo block_break_speed -0.40}`; espada ferro Umbrita → `{benefício costas 1.5, custo frente 0.75}`; capacete diamante Umbrita → linha `detection` 0.08; `format` de `attack_damage` −0,15 TOTAL → "−15%".
- [ ] **Step 2: Rodar** `./gradlew test --tests '*EffectTextTest*'`. Esperado: FAIL.
- [ ] **Step 3: Implementar** as linhas, o formato e as chaves de idioma.
- [ ] **Step 4: Rodar** `./gradlew runDatagen test`. Esperado: PASS.
- [ ] **Step 5: Commit** `feat: dicas dos 5 minérios`.

---

### Task 12: Placas e faixas das ferramentas

**Files:**
- Modify: `tools/gen_textures.py`
- Create: `textures/entity/equipment/{humanoid,humanoid_leggings}/plates_<id>.png` e `textures/item/overlay/<id>_{pickaxe,axe,shovel,hoe,sword}.png` para os 5
- Modify: datagen de modelos (casos novos em `assets/minecraft/items/*.json`)
- Modify: `src/gametest/java/.../gametest/FusedVisualClientGameTest.java` (capturas dos 6)

**Interfaces:**
- Consumes: propriedade `tradeoff_ores:fused_ore` e `OrePlateLayer` do Plano 1 (já genéricos por minério).

Decisões:
- Emblemas do escudo do peito (spec 10.2): Brasita brasa, Vitalita coração, Pluminita seta para cima, Zefirita duas rajadas, Umbrita olho; mesmo tamanho do emblema da Celerita.
- Faixa da enxada: no encontro da cabeça com o cabo, 2×2, sem a linha escura (igual à `celerita_hoe.png` corrigida).

- [ ] **Step 1: Ajustar `gen_textures.py`** para gerar a faixa da enxada no lugar novo. Rodar o script e conferir que `celerita_hoe.png` sai igual pixel a pixel à versão do commit f906c62.
- [ ] **Step 2: Gerar as texturas dos 5** e uma prévia com as placas sobre ferro, diamante e netherite e as 25 ferramentas, em `.superpowers/previas-plano-2/`.
- [ ] **Step 3: Mostrar as prévias ao dono.** Esperado: o dono aprova ou pede ajustes. Não seguir sem aprovação.
- [ ] **Step 4: Implementar** os casos de modelo e as capturas do client gametest.
- [ ] **Step 5: Rodar** `./gradlew runDatagen build runGameTest runClientGameTest`. Esperado: PASS e capturas com placas visíveis para os 6.
- [ ] **Step 6: Commit** `feat: placas e faixas dos 5 minérios`.

---

### Task 13: Pacote para o teste do dono

**Files:**
- Modify: `README.md`, `README.pt-BR.md`, `docs/teste-no-jogo.md`

- [ ] **Step 1: Atualizar os READMEs** com os 6 minérios, onde cada um aparece e as decisões de escala pela base desta fase.
- [ ] **Step 2: Acrescentar ao roteiro** uma seção por minério: achar o minério (com `/locate biome` para o bioma certo), anotar blocos por hora, fundir, conferir a dica com `/attribute`, testar o conjunto e as 5 ferramentas. **ATENÇÃO:** usar só o mundo de teste.
- [ ] **Step 3: Rodar** `./gradlew build test runGameTest`. Esperado: PASS e `build/libs/tradeoff-ores-0.2.0.jar` (subir `mod_version` para 0.2.0).
- [ ] **Step 4: Commit** `docs: README e roteiro do Plano 2`.
- [ ] **Step 5: Avisar o dono** que o jar está pronto e que o teste no jogo pode ser feito por ele ou por mim no Mac de teste.
