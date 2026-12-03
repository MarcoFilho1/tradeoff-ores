# Plano 1 — Base do mod e Celerita completa

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** (Plano 1 de 2; o Plano 2 acrescenta os outros 5 minérios sobre esta base.) Construir a base do mod (cálculo dos efeitos, fusão, aplicação dos efeitos, visual das placas) e o primeiro minério completo, a Celerita, do bloco no mundo até a armadura e as 5 ferramentas.

**Architecture:** O cálculo dos efeitos fica em Java puro, sem classes do jogo, para ter testes rápidos. A peça fundida guarda só um componente de dados (`Fusion`, com o minério). A força vem da base do item (ferro, diamante ou netherite). Um aplicador no servidor recalcula os modificadores de atributo do jogador sempre que o equipamento muda. Por isso, misturar peças, morrer e transformar diamante em netherite funcionam sem código especial.

**Tech Stack:** Java 25, Fabric Loader + Fabric API para Minecraft 26.1.2, Loom 1.15 (plugin `net.fabricmc.fabric-loom`), Gradle 9.4, nomes oficiais da Mojang (o jogo não é ofuscado desde a 26.1), JUnit 5, Fabric GameTest API, Fabric Data Generation API.

**Spec:** `docs/superpowers/specs/2026-12-03-mod-minerios-design.md` (cópia em doc: https://claude.ai/artifact/3XwsUCS4PvucabAry2WZUu)

## Global Constraints

- Minecraft Java **26.1.2**, Fabric. As versões exatas do Loader, da Fabric API e do Loom vêm de https://fabricmc.net/develop para 26.1.2.
- Identificador do mod: **`tradeoff_ores`**, nome "Tradeoff Ores". **Antes da Tarefa 1, confirme o nome final com o dono.** O identificador fica gravado nos mundos.
- Pacote Java: `io.github.marcofilho1.tradeoffores`.
- O mod roda em servidor dedicado. Toda a lógica dos efeitos fica no servidor. Só o visual e as dicas ficam no cliente.
- Idiomas: `pt_br` e `en_us`. Nomes en_us dos minérios: Celerite, Brasite, Vitalite, Pluminite, Zephyrite, Umbrite.
- Pesos das peças: peitoral 0,35 · calça 0,30 · capacete 0,20 · botas 0,15.
- Força da base: ferro 0,5 · diamante 0,8 · netherite 1,0. **A base muda só o benefício. O custo fica sempre em 100%.**
- Lingotes por fusão: peitoral 4 · calça 3 · capacete 2 · botas 2 · picareta 3 · machado 3 · espada 2 · enxada 2 · pá 1.
- Fusão aceita só itens de ferro, diamante e netherite, e só as 5 ferramentas (picareta, machado, pá, enxada, espada).
- Minério: picareta de diamante ou melhor; veias de 1 a 3 blocos; 1 fragmento bruto por bloco; Fortuna como nos minérios brutos; Toque de seda dá o bloco; fragmento bruto → forno/alto-forno → fragmento; 4 fragmentos → 1 lingote.
- Usar atributos do jogo sempre que existir um; mixins só quando não existir atributo nem evento.
- As placas aparecem por cima do enfeite de armadura do jogo (ordem: base, enfeite, placa) e funcionam com o Iris.
- Commits sem linhas de atribuição (regra do dono). Trabalho na branch `feature/plano-1-celerita`, criada a partir de `develop`.

## Review Focus

1. **Modificadores que sobram:** o jogador tira a peça, morre, renasce ou sai e volta ao servidor. Esperado: nenhum modificador do mod fica no jogador, e nenhum se repete. Teste na Tarefa 5.
2. **Machado derrubando construções:** o jogador corta um tronco de uma parede de casa. Esperado: o machado só derruba a árvore quando os troncos tocam folhas naturais (`persistent=false`). Teste na Tarefa 8.
3. **Inquebrável e durabilidade dobrada:** o encantamento Inquebrável anula um dano. Esperado: o multiplicador da Celerita não transforma 0 em dano. Teste na Tarefa 8.
4. **Quantidade de lingotes na fusão:** a mesa tem menos lingotes que o pedido, ou mais. Esperado: sem resultado com menos; com mais, a mesa gasta exatamente a quantidade pedida. Teste na Tarefa 4.
5. **Embalo com blocos instantâneos:** o jogador quebra grama ou flores para encher o embalo. Esperado: só blocos com dureza maior que 0 contam. Teste na Tarefa 6.

---

### Task 1: Projeto Fabric, repositório e testes

**Files:**
- Create: `settings.gradle`, `build.gradle`, `gradle.properties`, `gradle/wrapper/*`, `.gitignore`
- Create: `src/main/resources/fabric.mod.json`, `src/main/resources/tradeoff_ores.mixins.json`, `src/client/resources/tradeoff_ores.client.mixins.json`
- Create: `src/main/java/io/github/marcofilho1/tradeoffores/TradeoffOres.java` (entrada `main`)
- Create: `src/client/java/io/github/marcofilho1/tradeoffores/client/TradeoffOresClient.java` (entrada `client`)
- Create: `src/main/java/io/github/marcofilho1/tradeoffores/datagen/TradeoffOresDataGenerator.java` (entrada `fabric-datagen`)
- Create: `src/gametest/java/io/github/marcofilho1/tradeoffores/gametest/SmokeGameTest.java`
- Test: `src/test/java/io/github/marcofilho1/tradeoffores/SmokeTest.java`

**Interfaces:**
- Produces: `TradeoffOres.MOD_ID = "tradeoff_ores"`; `TradeoffOres.id(String path): Identifier`.

- [ ] **Step 1: Confirmar com o dono o nome e o identificador do mod.** Se o dono escolher outro nome, troque `tradeoff_ores`, "Tradeoff Ores" e o pacote em todo este plano antes de seguir.
- [ ] **Step 2: Criar o repositório.** `git init` em `~/Desktop/things/mod-minerios`, primeiro commit com `docs/` e `.gitignore` (ignorar `.superpowers/`, `build/`, `run/`, `.gradle/`) na `main`; criar `develop` e a branch `feature/plano-1-celerita`.
- [ ] **Step 3: Criar o projeto Gradle** com o plugin `net.fabricmc.fabric-loom` 1.15, Gradle 9.4, Java 25, fontes separadas `main`/`client` (`splitEnvironmentSourceSets`), a Fabric API inteira, `fabric-loader-junit` para os testes, a fonte `gametest` com o Fabric GameTest API e o datagen da Fabric API. Versões de https://fabricmc.net/develop para 26.1.2.
- [ ] **Step 4: Escrever `SmokeTest`** com `assertEquals("tradeoff_ores", TradeoffOres.MOD_ID)` e `assertEquals("tradeoff_ores:x", TradeoffOres.id("x").toString())`.
- [ ] **Step 5: Rodar** `./gradlew test`. Esperado: FAIL (classe não existe).
- [ ] **Step 6: Implementar** `TradeoffOres` com `MOD_ID` e `id(String)`.
- [ ] **Step 7: Rodar** `./gradlew test build`. Esperado: BUILD SUCCESSFUL.
- [ ] **Step 8: Rodar** `./gradlew runGameTest` com um `SmokeGameTest` vazio que só chama `helper.succeed()`. Esperado: todos os testes do jogo passam.
- [ ] **Step 9: Commit** `chore: projeto Fabric 26.1.2 com testes e gametests`.

---

### Task 2: Modelo e cálculo dos efeitos (Java puro)

**Files:**
- Create: `src/main/java/io/github/marcofilho1/tradeoffores/core/OreType.java`
- Create: `.../core/BaseTier.java`, `.../core/ArmorPiece.java`, `.../core/ToolKind.java`
- Create: `.../core/AttrSpec.java`, `.../core/AttrOp.java`, `.../core/OreProfile.java`, `.../core/OreProfiles.java`
- Create: `.../core/EffectMath.java`
- Test: `src/test/java/io/github/marcofilho1/tradeoffores/core/EffectMathTest.java`

**Interfaces:**
- Produces:
  - `enum OreType { CELERITA, BRASITA, VITALITA, PLUMINITA, ZEFIRITA, UMBRITA; String id() }` (id em minúsculas, igual ao nome pt_br sem acento).
  - `enum BaseTier { IRON(0.5), DIAMOND(0.8), NETHERITE(1.0); double strength() }`
  - `enum ArmorPiece { CHEST(0.35, 4), LEGS(0.30, 3), HEAD(0.20, 2), FEET(0.15, 2); double weight(); int ingots() }`
  - `enum ToolKind { PICKAXE(3), AXE(3), SHOVEL(1), HOE(2), SWORD(2); int ingots() }`
  - `enum AttrOp { ADD_VALUE, ADD_MULTIPLIED_BASE, ADD_MULTIPLIED_TOTAL }` (espelha `AttributeModifier.Operation`).
  - `record AttrSpec(String attributeId, double amount, AttrOp op)` — `attributeId` sem namespace, por exemplo `"block_break_speed"`.
  - `record OreProfile(List<AttrSpec> armorBenefitCap, List<AttrSpec> armorCostCap, Map<ToolKind, List<AttrSpec>> toolBenefit, Map<ToolKind, List<AttrSpec>> toolCost, Map<ToolKind, Double> toolDurabilityMultiplier)` — multiplicador ausente = 1,0.
  - `final class OreProfiles { static Optional<OreProfile> of(OreType) }` — neste plano só a Celerita tem perfil; as outras devolvem `Optional.empty()`.
  - `record WornPiece(ArmorPiece piece, OreType ore, BaseTier tier)`
  - `final class EffectMath`:
    - `static Map<AttrKey, Double> armorModifiers(List<WornPiece> worn)` — soma por atributo e operação.
    - `static Map<AttrKey, Double> toolModifiers(ToolKind kind, OreType ore, BaseTier tier)`
    - `static Optional<OreType> fullSet(List<WornPiece> worn)` — só com as 4 peças do mesmo minério.
  - `record AttrKey(String attributeId, AttrOp op)`

Perfil da Celerita (valores do spec):
- Armadura, benefício (teto): `block_break_speed` +0,80 `ADD_MULTIPLIED_BASE`.
- Armadura, custo (teto): `movement_speed` −0,20 `ADD_MULTIPLIED_TOTAL`.
- Picareta, benefício: `block_break_speed` +0,40 `ADD_MULTIPLIED_BASE`. Custo: `toolDurabilityMultiplier` PICKAXE = 2,0 (aplicado na Tarefa 8).
- Enxada, custo: `toolDurabilityMultiplier` HOE = 3,0.
- Pá, custo: `block_break_speed` −0,20 `ADD_MULTIPLIED_BASE`.
- Espada, benefício: `attack_speed` +0,20 `ADD_MULTIPLIED_TOTAL`. Custo: `attack_damage` −1 `ADD_VALUE`.
- Machado e enxada: sem atributos (comportamento na Tarefa 8).

Regra: benefício = teto × peso × força da base; custo = teto × peso. Nas ferramentas: benefício = valor × força da base; custo = valor.

- [ ] **Step 1: Escrever os testes**

```java
@Test void peitoralNetheriteCelerita() {
  var m = EffectMath.armorModifiers(List.of(new WornPiece(ArmorPiece.CHEST, OreType.CELERITA, BaseTier.NETHERITE)));
  assertEquals(0.28, m.get(new AttrKey("block_break_speed", AttrOp.ADD_MULTIPLIED_BASE)), 1e-9);
  assertEquals(-0.07, m.get(new AttrKey("movement_speed", AttrOp.ADD_MULTIPLIED_TOTAL)), 1e-9);
}
@Test void conjuntoDiamanteCelerita() { /* 4 peças DIAMOND: benefício 0.64, custo -0.20; fullSet == Optional.of(CELERITA) */ }
@Test void custoNaoDependeDaBase() { /* peitoral IRON: benefício 0.14, custo -0.07 */ }
@Test void tresPecasNaoFormamConjunto() { /* sem FEET: fullSet vazio */ }
@Test void misturaDeMinerios() { /* 3 Celerita + 1 peça de minério sem perfil: soma só as 3, fullSet vazio */ }
@Test void espadaNetherite() { /* toolModifiers(SWORD, CELERITA, NETHERITE): attack_speed +0.20 TOTAL, attack_damage -1 ADD_VALUE */ }
@Test void espadaFerroSoMudaBeneficio() { /* IRON: attack_speed +0.10, attack_damage -1 */ }
```

- [ ] **Step 2: Rodar** `./gradlew test --tests '*EffectMathTest*'`. Esperado: FAIL (classes não existem).
- [ ] **Step 3: Implementar** os tipos e `EffectMath` com as assinaturas acima. Sem classes do jogo neste pacote.
- [ ] **Step 4: Rodar** o mesmo comando. Esperado: PASS.
- [ ] **Step 5: Commit** `feat: cálculo dos efeitos por peça, base e conjunto`.

---

### Task 3: Bloco, itens, receitas e geração da Celerita

**Files:**
- Create: `src/main/java/io/github/marcofilho1/tradeoffores/registry/ModBlocks.java`, `.../registry/ModItems.java`, `.../registry/ModTags.java`
- Create: `.../worldgen/ModOreFeatures.java`
- Create: `src/main/resources/data/tradeoff_ores/worldgen/configured_feature/ore_celerita.json`, `.../placed_feature/ore_celerita.json`
- Create: `.../datagen/ModModelProvider.java`, `ModLootProvider.java`, `ModRecipeProvider.java`, `ModBlockTagProvider.java`, `ModLangProvider.java` (pt_br e en_us)
- Create: `tools/gen_textures.py` e `src/main/resources/assets/tradeoff_ores/textures/{block,item}/*.png` (geradas)
- Test: `src/gametest/java/.../gametest/CeleritaOreGameTest.java`

**Interfaces:**
- Consumes: `TradeoffOres.id`, `OreType`.
- Produces: `ModBlocks.oreBlock(OreType): Block`; `ModItems.raw(OreType)`, `ModItems.fragment(OreType)`, `ModItems.ingot(OreType): Item`; tag de itens `tradeoff_ores:ingots/<id>`; registro só para os tipos com perfil (`OreProfiles.of(ore).isPresent()`), para que o Plano 2 só acrescente dados.

Decisões:
- Bloco `celerita_ore`: dureza 4,5, resistência 3,0 (como o minério de diamante em deepslate), som de tufo, `requiresCorrectToolForDrops`; tags `minecraft:mineable/pickaxe` e `minecraft:needs_diamond_tool`.
- Itens: `raw_celerita`, `celerita_fragment`, `celerita_ingot`.
- Saque: fragmento bruto com Fortuna no padrão de minério do jogo (`createOreDrop`); Toque de seda dá o bloco.
- Receitas: forno e alto-forno `raw_celerita` → `celerita_fragment` (XP 1,0; 200/100 ticks); sem forma 4 `celerita_fragment` → 1 `celerita_ingot`.
- Geração: `minecraft:ore`, tamanho 3, alvo `#minecraft:deepslate_ore_replaceables` (deepslate e tufo), `discard_chance_on_air_exposure` 0; colocação `count` 2, `in_square`, altura uniforme Y −64 a 0, `biome`. Adicionar com `BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES, key)`. O ajuste fino fica para o teste com o dono.
- Texturas: `tools/gen_textures.py` (Python 3, só biblioteca padrão + `zlib` para escrever PNG) gera as texturas 16×16 a partir das paletas do spec, com o mesmo algoritmo dos rascunhos aprovados em `.superpowers/brainstorm/*/content/minerios-e-armaduras.html` (`drawStone`, `drawOre`, `drawIngot`). Fragmento bruto e fragmento usam o mesmo estilo com formas menores.

- [ ] **Step 1: Escrever os gametests**: `minerioComPicaretaDeDiamanteDaFragmento` (quebra o bloco com picareta de diamante → 1 `raw_celerita` no chão); `minerioComPicaretaDeFerroNaoDaNada` (→ nenhum item); `toqueDeSedaDaOBloco`.
- [ ] **Step 2: Rodar** `./gradlew runGameTest`. Esperado: FAIL (bloco não existe).
- [ ] **Step 3: Implementar** os registros, as features e os providers de datagen; gerar as texturas com `python3 tools/gen_textures.py`.
- [ ] **Step 4: Rodar** `./gradlew runDatagen runGameTest`. Esperado: PASS, e os arquivos gerados aparecem em `src/main/generated`.
- [ ] **Step 5: Conferir no jogo** com `./gradlew runClient`, mundo novo, `/locate feature tradeoff_ores:ore_celerita` ou exploração abaixo de Y 0: o bloco aparece no deepslate com a textura de tufo e cristais âmbar.
- [ ] **Step 6: Commit** `feat: minério, itens, receitas e geração da Celerita`.

---

### Task 4: Componente de fusão e receita na mesa de ferraria

**Files:**
- Create: `src/main/java/.../fusion/Fusion.java` (record + codecs), `.../fusion/ModComponents.java`
- Create: `.../fusion/FusionTargets.java` (de item para `ArmorPiece`/`ToolKind` e `BaseTier`)
- Create: `.../fusion/FusionSmithingRecipe.java`, `.../fusion/ModRecipes.java`
- Create: `src/main/java/.../mixin/SmithingMenuMixin.java`
- Create: `data/tradeoff_ores/recipe/fusion_celerita.json` (pelo datagen)
- Test: `src/test/java/.../fusion/FusionTargetsTest.java`, `src/gametest/java/.../gametest/FusionGameTest.java`

**Interfaces:**
- Consumes: `ModItems.ingot(OreType)`, `ArmorPiece`, `ToolKind`, `BaseTier`.
- Produces:
  - `record Fusion(OreType ore)`; componente `tradeoff_ores:fusion` (persistente e sincronizado com o cliente).
  - `FusionTargets.tier(Item): Optional<BaseTier>`; `FusionTargets.armorPiece(Item): Optional<ArmorPiece>`; `FusionTargets.toolKind(Item): Optional<ToolKind>`; `FusionTargets.ingotsFor(Item): OptionalInt`.
  - `FusionSmithingRecipe`: entrada = item de ferro/diamante/netherite aceito + lingote do minério; saída = cópia da entrada com `Fusion(ore)` (substitui uma fusão anterior).

Decisões:
- O reconhecimento usa os itens do jogo: `iron_/diamond_/netherite_` + `helmet/chestplate/leggings/boots/pickaxe/axe/shovel/hoe/sword`. Lanças, maça e o resto ficam de fora.
- Molde: abra a classe `SmithingRecipe` da 26.1.2. Se `templateIngredient()` devolve `Optional`, a receita não tem molde. Se não devolve, crie o item `fusion_template` (receita: 1 diamante no centro e 8 fragmentos de qualquer minério do mod ao redor; a fusão não gasta o molde) e registre essa decisão no README.
- Gasto de lingotes: o `SmithingMenuMixin` troca o gasto de 1 item do slot de adição por `FusionTargets.ingotsFor(base)` quando a receita é uma `FusionSmithingRecipe`. Com menos lingotes que o pedido, a receita não dá resultado.
- Transformar diamante em netherite com a receita do jogo já copia os componentes; o `Fusion` vai junto. Não precisa de código: o gametest só confirma.

- [ ] **Step 1: Escrever `FusionTargetsTest`**: `diamond_chestplate` → `CHEST`, `DIAMOND`, 4 lingotes; `iron_shovel` → `SHOVEL`, `IRON`, 1; `golden_helmet` → vazio; `netherite_hoe` → `HOE`, `NETHERITE`, 2; `mace` → vazio.
- [ ] **Step 2: Escrever `FusionGameTest`**: `fusaoGastaQuatroLingotes` (peitoral de diamante + 6 lingotes → resultado com `Fusion(CELERITA)`, sobram 2); `fusaoSemLingotesSuficientes` (peitoral + 3 lingotes → sem resultado); `fusaoMantemEncantamentos` (peitoral com Proteção IV → resultado com Proteção IV); `fusaoNovaSubstitui` (peça já fundida recebe outra fusão → só a nova fica); `netheriteMantemFusao` (peitoral de diamante fundido + receita de netherite → peitoral de netherite com `Fusion(CELERITA)`).
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL.
- [ ] **Step 4: Implementar** componente, `FusionTargets`, receita, serializador e mixin.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Commit** `feat: fusão de minério na mesa de ferraria`.

---

### Task 5: Aplicação dos efeitos no jogador

**Files:**
- Create: `src/main/java/.../effects/EquipmentEffects.java`
- Create: `.../effects/AttributeIds.java` (de `AttrSpec.attributeId` para `Holder<Attribute>`)
- Modify: `TradeoffOres.java` (registrar eventos)
- Test: `src/gametest/java/.../gametest/EquipmentEffectsGameTest.java`

**Interfaces:**
- Consumes: `EffectMath.armorModifiers`, `EffectMath.toolModifiers`, `EffectMath.fullSet`, `FusionTargets`, componente `Fusion`.
- Produces:
  - `EquipmentEffects.recompute(ServerPlayer player): void` — remove todos os modificadores do mod e aplica os novos.
  - `EquipmentEffects.activeFullSet(ServerPlayer player): Optional<OreType>` (usado pela Tarefa 6 e pela dica).
  - Ids dos modificadores: `tradeoff_ores:armor/<atributo>/<op>` e `tradeoff_ores:tool/<atributo>/<op>`, todos temporários (não salvos).

Decisões:
- Recalcular em: `ServerEntityEvents.EQUIPMENT_CHANGE` (jogador), `ServerPlayerEvents.AFTER_RESPAWN`, `ServerPlayConnectionEvents.JOIN`.
- Efeitos de ferramenta só valem na **mão principal**.
- Antes de aplicar, remover todo modificador cujo id começa com `tradeoff_ores:` em cada atributo usado pelos perfis.

- [ ] **Step 1: Escrever os gametests**: `peitoralAplicaVelocidadeDeCavar` (peitoral de netherite com Celerita → `block_break_speed` do jogador = 1,28 e `movement_speed` multiplicado por 0,93); `tirarPecaRemoveModificadores` (equipa e tira → valores voltam ao padrão); `trocarDuasVezesNaoRepete` (equipa, tira, equipa → mesmo valor da primeira vez); `ferramentaNaMaoSecundariaNaoVale` (espada de Celerita na mão secundária → `attack_speed` padrão); `espadaNaMaoPrincipal` (espada de netherite com Celerita → `attack_speed` ×1,20 e −1 de dano).
- [ ] **Step 2: Rodar** `./gradlew runGameTest`. Esperado: FAIL.
- [ ] **Step 3: Implementar** `EquipmentEffects` e o registro dos eventos.
- [ ] **Step 4: Rodar** `./gradlew runGameTest`. Esperado: PASS.
- [ ] **Step 5: Conferir no jogo** que morrer e renascer com a armadura no inventário e voltar a vestir não deixa a velocidade errada (`/attribute @s minecraft:movement_speed get`).
- [ ] **Step 6: Commit** `feat: aplica os efeitos de armadura e ferramenta no jogador`.

---

### Task 6: Benefício do conjunto da Celerita — embalo de mineração

**Files:**
- Create: `src/main/java/.../core/MomentumTracker.java` (Java puro)
- Create: `.../effects/MiningMomentum.java` (eventos e modificador)
- Test: `src/test/java/.../core/MomentumTrackerTest.java`, `src/gametest/java/.../gametest/MomentumGameTest.java`

**Interfaces:**
- Consumes: `EquipmentEffects.activeFullSet`.
- Produces: `final class MomentumTracker { void onBreak(long tick); double bonus(long tick); }` com `STEP = 0.04`, `MAX = 0.20`, `TIMEOUT_TICKS = 60`.

Decisões:
- Cada bloco quebrado com dureza maior que 0, com o conjunto completo de Celerita, soma +0,04 até +0,20. Depois de 60 ticks (3 s) sem quebrar, o bônus volta a 0.
- O bônus é um modificador temporário `tradeoff_ores:set/celerita_momentum` em `block_break_speed`, `ADD_MULTIPLIED_BASE`.
- Eventos: `PlayerBlockBreakEvents.AFTER` e `ServerTickEvents.END_SERVER_TICK` (para tirar o bônus no tempo certo). Um rastreador por jogador, apagado quando o jogador sai.

- [ ] **Step 1: Escrever `MomentumTrackerTest`**: 1 quebra → 0,04; 5 quebras → 0,20; 7 quebras → 0,20; quebra no tick 0 e consulta no tick 61 → 0; quebras nos ticks 0, 50, 100 → 0,12 (cada uma dentro de 60 ticks da anterior).
- [ ] **Step 2: Escrever `MomentumGameTest`**: `semConjuntoNaoHaEmbalo`; `comConjuntoSobeAteVinte` (quebra 6 blocos de pedra → modificador = 0,20); `gramaNaoConta` (quebra 5 blocos de grama baixa → sem modificador).
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL.
- [ ] **Step 4: Implementar** `MomentumTracker` e `MiningMomentum`.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Commit** `feat: embalo de mineração do conjunto da Celerita`.

---

### Task 7: Dicas dos itens (tooltip)

**Files:**
- Create: `src/client/java/.../client/FusionTooltip.java`
- Modify: `.../datagen/ModLangProvider.java` (chaves das dicas)
- Test: `src/test/java/.../core/EffectTextTest.java` e `src/main/java/.../core/EffectText.java`

**Interfaces:**
- Consumes: `EffectMath`, `OreProfiles`, `FusionTargets`, componente `Fusion`.
- Produces: `EffectText.lines(OreType ore, BaseTier tier, Optional<ArmorPiece> piece, Optional<ToolKind> tool): List<EffectLine>` com `record EffectLine(String translationKey, double value, boolean benefit)`.

Decisões:
- A dica mostra: nome do minério na cor dele; "Força da base: 80%"; uma linha verde por benefício e uma vermelha por custo, com o valor desta peça; nas armaduras, o benefício exclusivo do conjunto em cinza, ou em dourado quando o jogador veste o conjunto completo (o cliente confere o próprio equipamento).
- Números: porcentagens com uma casa decimal no máximo ("+28%", "−7%"); dano em pontos ("−1 de dano").
- Registrar com `ItemTooltipCallback.EVENT`.

- [ ] **Step 1: Escrever `EffectTextTest`**: peitoral netherite Celerita → linhas `{benefício block_break_speed 0.28, custo movement_speed -0.07}`; picareta ferro Celerita → `{benefício block_break_speed 0.20, custo durabilidade x2}`.
- [ ] **Step 2: Rodar** `./gradlew test --tests '*EffectTextTest*'`. Esperado: FAIL.
- [ ] **Step 3: Implementar** `EffectText`, as chaves de idioma pt_br/en_us e `FusionTooltip`.
- [ ] **Step 4: Rodar** `./gradlew test`. Esperado: PASS.
- [ ] **Step 5: Conferir no jogo** as dicas de um peitoral e de uma picareta fundidos, em pt_br e en_us.
- [ ] **Step 6: Commit** `feat: dicas com benefício, custo e força da base`.

---

### Task 8: Comportamentos das ferramentas da Celerita

**Files:**
- Create: `src/main/java/.../core/TreeFeller.java`, `.../core/AreaShape.java`, `.../core/DurabilityScaling.java` (Java puro)
- Create: `.../tools/CeleritaToolBehaviors.java`
- Create: `src/main/java/.../mixin/ItemStackDamageMixin.java`, `.../mixin/HoeItemMixin.java`
- Test: `src/test/java/.../core/TreeFellerTest.java`, `AreaShapeTest.java`, `DurabilityScalingTest.java`; `src/gametest/java/.../gametest/CeleritaToolsGameTest.java`

**Interfaces:**
- Consumes: componente `Fusion`, `FusionTargets`, `BaseTier`.
- Produces:
  - `TreeFeller.collect(Pos start, Predicate<Pos> isLog, Predicate<Pos> isNaturalLeaf, int max): List<Pos>` — busca nos 26 vizinhos; devolve lista vazia se nenhum tronco encontrado toca uma folha natural; `record Pos(int x, int y, int z)`.
  - `TreeFeller.maxLogs(BaseTier): int` → ferro 4, diamante 6, netherite 8.
  - `AreaShape.hoeArea(BaseTier, Pos center, Direction2D facing): List<Pos>` → ferro: linha de 3 (centro e os dois lados); diamante e netherite: 3×3.
  - `DurabilityScaling.scale(int damage, double multiplier, DoubleSupplier random): int` — 0 continua 0; parte fracionária sorteada (1,5 × 1 = 1 ou 2).
  - `DurabilityScaling.multiplier(OreType ore, ToolKind kind): double` — lê `OreProfile.toolDurabilityMultiplier` (Tarefa 2).

Decisões (o spec deixou para o construtor; base 50/80/100% em efeitos que não são números):
- Machado: derruba até 4/6/8 troncos ligados, só se tocam folha natural. Gasta 1 de durabilidade por tronco extra e 0,1 de exaustão por tronco extra.
- Pá: quebra também o bloco de cima, se a pá é a ferramenta certa para ele e se ele não é inquebrável. Vale em todas as bases.
- Enxada: área de arar pela base (acima). Durabilidade ×3 por uso.
- Picareta: durabilidade ×2.
- O multiplicador entra **depois** do Inquebrável (o mixin muda o dano que sobrou).
- Agachado (Shift), o machado, a pá e a enxada agem só em um bloco, como no jogo.

- [ ] **Step 1: Escrever os testes puros**: `TreeFellerTest` (árvore de 5 troncos com folhas → 5 posições; 10 troncos e máximo 8 → 8; parede de 6 troncos sem folhas → vazia; folhas colocadas pelo jogador `persistent` → vazia); `AreaShapeTest` (ferro → 3 posições na linha perpendicular ao olhar; diamante → 9); `DurabilityScalingTest` (`scale(0, 2.0, …)` = 0; `scale(1, 2.0, …)` = 2; `scale(1, 1.5, () -> 0.4)` = 2; `scale(1, 1.5, () -> 0.6)` = 1).
- [ ] **Step 2: Escrever `CeleritaToolsGameTest`**: `machadoDerrubaArvore` (árvore de carvalho gerada, machado de netherite → todos os troncos até 8 quebrados); `machadoNaoDerrubaParede`; `paQuebraDoisBlocos` (terra sobre terra → 2 itens); `enxadaDiamanteAra3x3`; `picaretaGastaDobrado` (1 bloco de pedra → −2 de durabilidade); `inquebravelAnulaSemMultiplicar` (picareta com Inquebrável III e dano anulado → durabilidade igual).
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL.
- [ ] **Step 4: Implementar** os helpers puros, `CeleritaToolBehaviors` (com `PlayerBlockBreakEvents.AFTER` para machado e pá) e os mixins.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Commit** `feat: comportamentos das ferramentas da Celerita`.

---

### Task 9: Visual das placas na armadura e das ferramentas fundidas

**Files:**
- Modify: `tools/gen_textures.py` (camada das placas e sobreposição das ferramentas)
- Create: `src/main/resources/assets/tradeoff_ores/textures/entity/equipment/humanoid/plates_celerita.png`, `.../humanoid_leggings/plates_celerita.png`
- Create: `src/main/resources/assets/tradeoff_ores/textures/item/overlay/celerita_{pickaxe,axe,shovel,hoe,sword}.png`
- Create: `src/client/java/.../client/render/OrePlateLayer.java`, `src/client/java/.../mixin/client/EquipmentLayerRendererMixin.java`
- Create: `src/client/java/.../client/render/FusedOreProperty.java` (propriedade de seleção para os modelos de item)
- Create: `src/main/resources/assets/minecraft/items/{iron,diamond,netherite}_{pickaxe,axe,shovel,hoe,sword}.json` (pelo datagen)

**Interfaces:**
- Consumes: componente `Fusion`.
- Produces: textura da placa por minério no formato da camada de armadura do jogo (64×32), desenhada a partir de `PLACAS` em `.superpowers/brainstorm/*/content/estilos-v8.html`.

Decisões:
- Placas: o mixin chama `OrePlateLayer` logo depois do desenho do enfeite do jogo, com o mesmo tipo de render da armadura (cortado), para o Iris tratar a camada como armadura comum. Ordem: base, enfeite, placa.
- Ferramentas: a definição do modelo de cada ferramenta do jogo vira uma seleção pela propriedade `tradeoff_ores:fused_ore`; sem fusão, o modelo do jogo; com fusão, o modelo do jogo + a camada `overlay/<minério>_<ferramenta>`. Confirme o nome da interface de propriedade de seleção na 26.1.2 (`SelectItemModelProperty`) antes de escrever.
- Desenho das ferramentas: uma placa pequena de 2 a 4 pixels na cabeça da ferramenta, com a paleta do minério e a mesma sombra das placas. O dono aprova a imagem antes do commit.

- [ ] **Step 1: Gerar as texturas** com `python3 tools/gen_textures.py` e mostrar ao dono as imagens das placas e das 5 ferramentas da Celerita sobre ferro, diamante e netherite. Esperado: o dono aprova ou pede ajustes.
- [ ] **Step 2: Implementar** a camada, o mixin, a propriedade e as definições de modelo.
- [ ] **Step 3: Conferir no jogo** (`./gradlew runClient`): conjunto de diamante com Celerita mostra as placas; com um enfeite do jogo também, a placa fica por cima; com o Iris e um shader comum instalados na pasta de mods de desenvolvimento, as placas continuam visíveis; ferramentas fundidas mostram a placa e as não fundidas ficam iguais ao jogo.
- [ ] **Step 4: Rodar** `./gradlew build runGameTest`. Esperado: PASS (nenhum teste anterior quebra).
- [ ] **Step 5: Commit** `feat: placas na armadura e nas ferramentas fundidas`.

---

### Task 10: Pacote para o teste do dono

**Files:**
- Create: `README.md` (en) e `README.pt-BR.md`: o que o mod faz, instalação, como testar, decisões tomadas pelo construtor.
- Create: `docs/teste-no-jogo.md`: roteiro do teste manual.

- [ ] **Step 1: Escrever o roteiro** em `docs/teste-no-jogo.md`: criar uma instância Fabric 26.1.2 separada; mundo novo; achar Celerita abaixo de Y 0; anotar quantos blocos por hora de exploração; fundir cada peça e cada ferramenta em ferro, diamante e netherite; conferir cada número da dica com `/attribute`; testar o embalo; testar com o Iris ligado; **ATENÇÃO:** usar só um mundo de teste, nunca o mundo principal.
- [ ] **Step 2: Rodar** `./gradlew build` e conferir que `build/libs/tradeoff_ores-<versão>.jar` existe.
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 4: Commit** `docs: README e roteiro de teste no jogo`.
- [ ] **Step 5: Avisar o dono** que o jar está pronto para o teste e pedir a foto da pasta `mods` da instância dele, para conferir conflitos.
