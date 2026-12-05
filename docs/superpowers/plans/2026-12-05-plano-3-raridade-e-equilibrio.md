# Plano 3 — Raridade e equilíbrio

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

Estado: **aprovado pelo dono em 2026-12-05** (números da Tarefa 1 e Brasita de deepslate).

**Goal:** Levar a raridade dos 6 minérios até a meta do spec (seção 6: "44 blocos em algumas horas no bioma certo"), aplicar as decisões do dono sobre o teste no jogo e fechar os itens "minor (deferred)" dos Planos 1 e 2 que ainda existem no código.

**Architecture:** A geração continua em JSON (`data/tradeoff_ores/worldgen/*`) e em `ModOreFeatures`. Este plano muda números de geração (`count`, faixa de altura, alvos) e acrescenta um bloco: a Brasita de deepslate (decisão do dono). Um levantamento automático (`OreSurveyGameTest`, já nesta branch) mede blocos por chunk com a geração real do Overworld, sem cliente gráfico, e confere cada mudança. As decisões do dono mudam dois comportamentos pequenos: a linha da picareta de ferro da Brasita e o embalo da Celerita com a picareta da Brasita. O resto são testes que faltam e correções pequenas.

**Tech Stack:** igual aos Planos 1 e 2 — Java 25, Fabric Loader 0.20.1 + Fabric API 0.155.3+26.1.2, Loom 1.15.5, nomes oficiais da Mojang, JUnit 5, Fabric GameTest API, datagen da Fabric API.

**Spec:** `docs/superpowers/specs/2026-12-03-mod-minerios-design.md` (seções 6, 11, 12, 13). Leia também `.superpowers/plano-1-ledger.md` e `.superpowers/plano-2-ledger.md`.

## Global Constraints

- Tudo dos Planos 1 e 2 continua valendo (pesos, força da base, custo em 100%, lingotes por peça, permissões das ferramentas de área, ids dos modificadores, nada de mudança no design).
- **Não mudar o design:** números de benefício e custo do spec, novos minérios, tamanho da veia (spec 6: "veias de 1 a 3 blocos", hoje `size` 3). Isso é do dono.
- Números de geração (frequência e faixa de altura) são do construtor (spec 12); o dono aprovou a tabela da Tarefa 1. Outros blocos novos são mudança de design: parar e perguntar.
- Sem cliente gráfico para medir: usar `OreSurveyGameTest` (comando abaixo). Não abrir `runClient` no Mac do dono.
- Toda classe nova de gametest entra à mão em `src/gametest/resources/fabric.mod.json`.
- Commits sem linhas de atribuição. Branch `feature/plano-3-raridade`, a partir de `develop`. Sem push e sem merge até o dono pedir.
- Nunca alterar `textures/item/overlay/celerita_hoe.png`. Se rodar `tools/gen_textures.py`, executar `git checkout` nesse arquivo.
- Comando do levantamento (uma seed por execução, porque o nível extra não solta memória):
  `./gradlew runGameTest -PoreSurvey -PoreSurveySeeds=<seed> -PgametestFilter="tradeoff_ores_test:ore_survey_*"`.
  As seeds padrão estão em `OreSurveyGameTest.FULL_SEEDS`. O resumo fica em `build/run/gameTest/ore-survey.md` e junta todos os CSV da pasta. Apague os CSV antigos antes de medir uma geração nova.

## Review Focus

1. **Celerita e Brasita no levantamento:** `BiomeSelectors.foundInOverworld()` só pega os biomas que o Overworld do servidor pode gerar. No servidor de gametest o Overworld é plano (só planície). Por isso o levantamento mede esses dois minérios em chunks de planície. Esperado: num mundo normal, eles nascem em todo o Overworld com a mesma densidade. Se um revisor achar uma diferença, ela vem daqui.
2. **Custo da geração da Brasita:** cada tentativa do `near_fluid` olha até 1331 blocos (raio 5). Esperado: com a proposta (48 tentativas), o custo fica no máximo 2× o de hoje (24 tentativas). Raio 8 custa 3,7× por tentativa; não usar raio 8 com muitas tentativas.
3. **Picareta de ferro da Brasita olhando para cima ou para baixo:** a linha segue o olhar horizontal (eixo x ou z). Esperado: olhando para o norte ou o sul, a linha fica no eixo x; olhando para o leste ou o oeste, no eixo z (mesma regra da enxada, `AreaShape.hoeArea`).
4. **Embalo da Celerita:** os blocos extras da picareta da Brasita não contam. Os blocos extras do machado e da pá da Celerita continuam contando.

---

## Medição de raridade (feita nesta branch)

Código: `src/gametest/java/.../gametest/OreSurvey.java` e `OreSurveyGameTest.java`. O teste cria, ao lado do mundo plano do gametest, um Overworld normal com seed escolhida, gera os chunks até o fim e conta os blocos de cada minério. O teste curto (`levantamentoPequeno`) roda sempre em `runGameTest`, com seed fixa: confere que cada minério fica na sua faixa de altura, que a busca acha os 4 biomas e que os chunks têm diamante (prova de que a etapa de minérios rodou). O levantamento completo só roda com `-PoreSurvey`.

Regras da medição:
- 6 seeds: 20261205, 1, 424242, −7380155, 8675309, 31415926. Busca em 128×128 chunks em volta de (0, 0) por seed.
- Chunk válido: pelo menos 25% das amostras de bioma da faixa de altura do minério ficam no bioma dele. Até 60 chunks por minério por seed (Zefirita: até 200, porque o bioma é raro).
- "Blocos por chunk todo no bioma" = soma dos blocos ÷ soma das frações de bioma (normaliza chunks parciais).
- A medição repete o mesmo resultado em duas execuções (geração determinística por seed; o CSV da seed 1 saiu idêntico).
- Os testes do levantamento rodam num ambiente de teste próprio (`tradeoff_ores_test:survey`), numa leva separada. Na mesma leva dos outros testes, a geração de chunks atrasava a luz e `enxadaCresceNoEscuro` falhava cerca de 1 vez em 2 ("luz 15").

Resultado (`build/run/gameTest/ore-survey.md`, 2026-12-05):

| Minério | Chunks medidos | Blocos/chunk (média) | Chunks com 0 | Expostos (face no ar ou fluido) | Blocos por chunk todo no bioma | Chunks do bioma na busca |
|---|---|---|---|---|---|---|
| Celerita | 360 | 0,59 | 59% | 2% | 0,75 | (todo o Overworld) |
| Brasita | 360 | 0,02 | 99% | 17% | 0,02 | (todo o Overworld) |
| Vitalita | 300 | 0,21 | 83% | 8% | 0,51 | 9,0% |
| Pluminita | 360 | 0,36 | 73% | 8% | 0,78 | 9,0% |
| Zefirita | 293 | 0,42 | 73% | 2% | 0,55 | 0,38% |
| Umbrita | 300 | 0,88 | 48% | 0% | 1,43 | 9,0% |

Referências medidas na mesma execução:
- Diamante do jogo (pedra e deepslate): **24,3 blocos por chunk** (360 chunks comuns).
- Uma tentativa de veia em deepslate maciça coloca, em média: tamanho 3 → **0,403 bloco**; 4 → 1,63; 5 → 3,47; 6 → 4,07; 8 → 5,77 (400 tentativas com semente fixa por tamanho). Com tamanho 3, 6 em cada 10 tentativas não colocam nada. Isso explica a raridade de hoje.
- Filtro de lava da Brasita (posições sorteadas que são rocha-alvo com lava num cubo de raio r):

| Variante | Posições que passam |
|---|---|
| Hoje: pedra, Y 0..64, raio 5 | 0,53% |
| Deepslate, Y −64..−1, raio 5 | 4,19% |
| Pedra, Y 0..64, raio 8 | 1,37% |
| Pedra e deepslate, Y −64..64, raio 5 | 2,39% |

### Estimativa de horas para 44 blocos

Suposições:
- O jogador procura com mineração em galerias (picareta de diamante ou melhor com Eficiência, galerias a cada 3 blocos) e vê cerca de **25 000 blocos de rocha por hora**. Calibração: com esse ritmo, a densidade medida do diamante (24,3 por chunk em Y −64..16) dá cerca de 30 diamantes por hora, perto do que jogadores relatam.
- Quase nenhum minério do mod fica à vista (0% a 17% expostos). Explorar cavernas sem cavar quase não acha minério; a estimativa usa mineração em galerias.
- Sem Fortuna (spec 13). O tempo para achar o bioma fica fora da conta.
- Dois modelos dão um intervalo:
  - **Medido:** densidade = blocos por chunk todo no bioma ÷ (256 × altura da faixa). Conta como volume buscado também o ar, a argila e o musgo do bioma. Dá o limite alto de horas.
  - **Rocha:** densidade = `count` × 0,403 ÷ (256 × altura da faixa), só na rocha que o minério substitui. Dá o limite baixo de horas.
  - A coluna "horas" usa a média geométrica dos dois.

| Minério | Hoje: `count`, faixa | Blocos/h (medido – rocha) | Horas para 44 (medido – rocha) | Horas (média) |
|---|---|---|---|---|
| Celerita | 2, Y −64..0 | 1,1 – 1,2 | 39 – 36 | **37** |
| Brasita | 24, Y 0..64, lava raio 5 | ver nota | ≥ 8 perto de lava; ~1500 cavando às cegas | **muito rara** |
| Vitalita | 4, Y −64..64 | 0,4 – 1,2 | 114 – 36 | **64** |
| Pluminita | 4, Y −64..64 | 0,6 – 1,2 | 75 – 36 | **52** |
| Zefirita | 6, Y 100..256 | 0,3 – 1,5 | 129 – 29 | **61** |
| Umbrita | 4, Y −64..−20 | 3,1 – 3,5 | 14 – 13 | **13** |

Nota da Brasita: as tentativas que passam do filtro de lava já dão uma densidade boa perto da lava (cerca de 14 blocos por hora se o jogador só cavasse rocha a até 5 blocos de lava). O problema é a lava: em Y 0..64, só 0,53% da rocha fica perto de lava. Na medição, 99% dos chunks não têm Brasita (7 blocos em 360 chunks).

Comparação: hoje a Umbrita é 3 a 5 vezes mais fácil que os outros. Celerita, Pluminita, Vitalita e Zefirita levam dezenas de horas. A Brasita quase não existe. Nenhum minério chega a "algumas horas".

Outros pontos medidos:
- A Zefirita tem o bioma mais raro: só 0,38% dos chunks da busca são picos, e 2 das 6 seeds não têm picos em 2048 × 2048 blocos em volta do spawn.
- O desvio é alto (muitos chunks com 0). Isso é normal com veias pequenas.

---

### Task 1: Ajuste de raridade

**Aprovado pelo dono em 2026-12-05.** Meta: cerca de 4 horas de mineração em galerias no lugar certo para 44 blocos. O tamanho da veia continua 3.

**Files:**
- Modify: `src/main/resources/data/tradeoff_ores/worldgen/placed_feature/ore_*.json` (`count`, faixa de altura)
- Modify: `src/main/resources/data/tradeoff_ores/worldgen/configured_feature/ore_brasita.json` (dois alvos)
- Modify: `registry/ModBlocks.java`, `registry/ModItems.java` (bloco novo da Brasita de deepslate e o item do bloco)
- Modify: datagen em `src/client/java/.../datagen/*` (saque, tags `mineable/pickaxe` e `needs_diamond_tool`, modelo do bloco e do item, idioma `pt_br` e `en_us`)
- Modify: `tools/gen_textures.py`; Create: `textures/block/deepslate_brasita_ore.png` (só depois da aprovação da prévia)
- Modify: `src/gametest/java/.../gametest/OreBlocksGameTest.java`, `.../gametest/OreSurvey.java` (`BANDS` igual à geração nova; a contagem da Brasita soma os dois blocos)
- Create: `src/gametest/java/.../gametest/OreGenNumbersGameTest.java`
- Modify: `README.md`, `README.pt-BR.md` (linha "Worldgen is untuned"), `docs/teste-no-jogo.md`

**Números aprovados:**

| Minério | Hoje | Novo | Motivo | Horas estimadas (medido – rocha) |
|---|---|---|---|---|
| Celerita | 2, Y −64..0 | **18**, Y −64..0 | ×9 para sair de ~37 h para ~4 h; a faixa já é toda deepslate | 4,3 – 4,0 |
| Brasita | 24, Y 0..64, pedra, raio 5 | **48, Y −64..64, pedra e deepslate, lava raio 5** | Lava fica 4,5× mais comum na faixa (2,39% contra 0,53%), sobretudo nos lagos de lava abaixo de Y −54. A densidade perto da lava continua igual (dobra `count` e dobra a faixa). Custo da geração: 2× o de hoje | ~3 h perto de lava |
| Vitalita | 4, Y −64..64 | **64**, Y −64..64 | ×16: o bioma tem muita argila, musgo, água e ar, então só cerca de 1/3 das tentativas acham pedra | 7 – 2,3 |
| Pluminita | 4, Y −64..64 | **52**, Y −64..64 | ×13; metade das tentativas cai fora de pedra e espeleotema | 5,8 – 2,8 |
| Zefirita | 6, Y 100..256 | **92**, Y 100..256 | ×15; boa parte da faixa é ar acima da montanha | 8,4 – 1,9 |
| Umbrita | 4, Y −64..−20 | **13**, Y −64..−20 | ×3,3; a faixa é estreita e toda deepslate | 4,3 – 3,9 |

**Brasita de deepslate (decisão do dono, 2026-12-05).** Na deepslate nasce um bloco novo, como o ferro de deepslate do jogo:

| Campo | Valor |
|---|---|
| id | `tradeoff_ores:deepslate_brasita_ore` (e o item do bloco) |
| Nome `en_us` | `Deepslate brasite ore` (mesmo padrão de `Brasite ore`) |
| Nome `pt_br` | `Minério de brasita de ardosiabissal` (o jogo usa "Minério de Ferro de Ardosiabissal"; o mod usa minúsculas, como em "Minério de brasita") |
| Dureza / resistência | 4,5 / 3,0 |
| Som | `deepslate` |
| Ferramenta | picareta de diamante ou melhor (`needs_diamond_tool`, `mineable/pickaxe`) |
| Saque | 1 `raw_brasita`; Fortuna como os brutos do jogo; Toque de seda dá o próprio bloco |
| Textura | cor e cristais da Brasita sobre a pedra `deepslate` do `gen_textures.py` |
| Geração | a feature `ore_brasita` tem dois alvos, como o jogo: `#minecraft:stone_ore_replaceables` → `brasita_ore`; `#minecraft:deepslate_ore_replaceables` → `deepslate_brasita_ore` |

- O bloco novo conta como Brasita em tudo que lê o minério do bloco (por exemplo, a picareta da Brasita trata minério como "não é pedra"; conferir que a regra vale para os dois blocos).
- **PARADA:** a textura do bloco novo precisa da aprovação do dono. Gerar a prévia (PNG ampliado, ao lado da Brasita de pedra e do ferro de deepslate do jogo) em `.superpowers/previas-plano-3/`, não fazer commit da textura e esperar. O resto da tarefa pode seguir; o commit da textura entra depois da aprovação.

Observações:
- Tentativas fora do bioma param no filtro `minecraft:biome` e custam pouco. As contagens altas da Vitalita, Pluminita e Zefirita não pesam na geração.
- Com Fortuna III, as horas caem para cerca de metade (spec 13).

- [x] **Step 1: Aprovação do dono** da tabela e da Brasita de deepslate (2026-12-05).
- [ ] **Step 2: Escrever os testes**:
  - `OreBlocksGameTest`: a Brasita de deepslate com picareta de diamante → 1 `raw_brasita`; com picareta de ferro → nada; com Toque de seda → o bloco; dureza 4,5.
  - `OreGenNumbersGameTest`: para cada minério, ler o `PlacedFeature` do registro e conferir `count`, `min_inclusive` e `max_inclusive` iguais à tabela; para a Brasita, conferir que a lista de colocação tem `NearFluidPlacement` com lava e raio 5 (fecha o item "teste de lava da Brasita é inerte" do Plano 2), e que a feature configurada tem os dois alvos certos. Conferir também que `ModOreFeatures.biomes` põe cada placed feature na lista de features de um bioma certo e não põe num bioma errado (Vitalita em `lush_caves` e não em `desert`; Zefirita em `stony_peaks` e não em `desert`; etc.). Atenção: no servidor de gametest o Overworld é plano, então `foundInOverworld` (Celerita, Brasita) só pega planície; o teste desses dois usa `plains`.
  - `OreGenGameTest`: a feature da Brasita coloca `deepslate_brasita_ore` num bloco de deepslate com lava ao lado.
- [ ] **Step 3: Rodar** `./gradlew runGameTest`. Esperado: FAIL nos testes novos.
- [ ] **Step 4: Implementar** o bloco novo (registro, datagen, textura provisória fora do commit), os JSON e `OreSurvey.BANDS`.
- [ ] **Step 5: Rodar** `./gradlew runDatagen test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Medir de novo**: apagar `build/run/gameTest/ore-survey-*.csv` e rodar o levantamento nas 6 seeds. Esperado: horas (média geométrica) entre 2 e 6 para cada minério. Se um minério ficar fora, ajustar o `count` dele em proporção e medir de novo (no máximo 2 rodadas; depois, levar ao dono).
- [ ] **Step 7: Atualizar** a linha de geração dos READMEs e a seção de cada minério em `docs/teste-no-jogo.md` com os números novos e o bloco novo.
- [ ] **Step 8: Commit** `feat: raridade dos 6 minérios perto da meta do spec` (sem a textura); depois da aprovação do dono, commit `feat: textura da Brasita de deepslate`.

---

### Task 2: Ajustes do teste no jogo do dono

Ligada às 6 perguntas de `docs/teste-no-jogo.md`, seção 14. Respostas do dono (via coordenador, 2026-12-05):

| Pergunta | Decisão | Trabalho |
|---|---|---|
| 1. Altura da pá da Pluminita | Boa. Sem mudança. | nenhum |
| 2. Linha fixa no eixo x da picareta de ferro da Brasita | **Corrigir:** para cima ou para baixo, a linha de 3 segue o olhar horizontal (eixo x ou z) | 2a |
| 3. Embalo conta blocos extras do machado e da pá da Celerita | Sem mudança (continua contando) | teste que fixa o comportamento, em 2b |
| 4. Enxada da Celerita ×3 por bloco | Sem mudança | nenhum |
| 5. Raridade de Brasita e Pluminita | O dono só joga quando o mod terminar; a medição decide | Task 1 |
| 6. Embalo conta os blocos extras da picareta 3×3 da Brasita | **Corrigir:** conta só o bloco principal | 2b |

**Files:**
- Modify: `core/AreaShape.java`, `tools/BrasitaToolBehaviors.java`, `effects/MiningMomentum.java`, `tools/AreaBreaking.java`
- Test: `src/test/java/.../core/AreaShapeTest.java`, `src/gametest/java/.../gametest/BrasitaToolsGameTest.java`, `.../gametest/MomentumGameTest.java`
- Modify: `README.md`, `README.pt-BR.md`, `docs/teste-no-jogo.md`

**Interfaces:**
- 2a: `AreaShape.faceArea(BaseTier tier, Pos center, Face face, Direction2D facing)`. Ferro, faces UP e DOWN: olhar NORTH ou SOUTH → linha no eixo x; EAST ou WEST → linha no eixo z (igual a `hoeArea`). Faces laterais e diamante/netherite: sem mudança.
- 2b: os blocos extras da picareta da Brasita não chamam o embalo. Sugestão: `AreaBreaking.runBusy(player, countsForMomentum, action)` ou uma marca só da Brasita que `MiningMomentum` lê no evento `PlayerBlockBreakEvents.AFTER`. O bloco principal (quebrado pelo jogador) continua contando.

- [ ] **Step 1: Escrever os testes puros** em `AreaShapeTest`: ferro, face UP, olhar EAST → `{centro, (0,0,−1), (0,0,1)}`; olhar NORTH → `{centro, (−1,0,0), (1,0,0)}`; face DOWN igual; face NORTH sem mudança; diamante UP → 3×3 sem mudança.
- [ ] **Step 2: Escrever os gametests**: `BrasitaToolsGameTest.picaretaDeFerroParaBaixoSegueOlhar` (piso de pedra, jogador olhando para baixo e virado para o leste → somem os 3 blocos no eixo z; os do eixo x ficam) e o caso virado para o norte; `MomentumGameTest.picaretaBrasitaContaSoOBlocoPrincipal` (conjunto da Celerita + picareta de netherite da Brasita, 1 golpe numa parede de pedra 3×3 → bônus +4%, não +20%); `MomentumGameTest.machadoCeleritaContaExtras` (fixa a decisão 3: árvore de 4 troncos com o machado da Celerita → bônus +16%).
- [ ] **Step 3: Rodar** `./gradlew test runGameTest`. Esperado: FAIL nos testes novos da picareta e do embalo da Brasita; PASS no teste do machado.
- [ ] **Step 4: Implementar** 2a e 2b.
- [ ] **Step 5: Rodar** `./gradlew test runGameTest`. Esperado: PASS.
- [ ] **Step 6: Atualizar os documentos**: READMEs (trocar "a linha não segue a direção do olhar" pela regra nova; dizer que o embalo não conta os blocos extras da picareta da Brasita); `docs/teste-no-jogo.md` seção 14: marcar as 6 perguntas como respondidas, com a decisão, e tirar as perguntas 2 e 6 da lista aberta.
- [ ] **Step 7: Commit** `fix: linha da picareta de ferro da Brasita segue o olhar; embalo sem os extras da Brasita`.

Mais ajustes do teste do dono entram aqui quando ele jogar a versão final.

---

### Task 3: Saída do datagen com ordem fixa

Item do Plano 2 (Task 11, minor deferred). Confirmado em 2026-12-05: o commit 26d926e reordena `data/minecraft/tags/block/mineable/pickaxe.json` e `needs_diamond_tool.json` sem mudança real. Os providers já percorrem `EnumMap` em ordem fixa; a troca de ordem vem de dentro do construtor de tags (ou dos modelos de item).

**Files:**
- Modify: `src/client/java/.../datagen/*` (onde a investigação mostrar)
- Create: `src/test/java/.../datagen/GeneratedOrderTest.java`

- [ ] **Step 1: Escrever `GeneratedOrderTest`** (JUnit, lê `src/main/generated`): em cada JSON de tag, a lista `values` está em ordem alfabética.
- [ ] **Step 2: Rodar** `./gradlew test`. Esperado: FAIL.
- [ ] **Step 3: Investigar** a origem (rodar `./gradlew runDatagen` duas vezes e comparar com `git diff`). Corrigir na origem; se não der, ordenar a saída num provider próprio.
- [ ] **Step 4: Rodar** `./gradlew runDatagen` duas vezes e `./gradlew test`. Esperado: PASS e nenhum `git diff` entre as duas execuções.
- [ ] **Step 5: Commit** `fix: datagen com saída em ordem fixa`.

---

### Task 4: Testes que faltam (sem mudar comportamento)

Itens "minor (deferred)" conferidos no código em 2026-12-05. Todos ainda valem.

| Item (ledger) | Situação no código | Teste novo |
|---|---|---|
| Plano 2 T10: sem teste de flecha e de golpe bloqueado no machado da Umbrita | `UmbritaToolBehaviors.blindFromAxe` tem as guardas `blocked` e `getDirectEntity() != player`; só existe `machadoCega` | `machadoFlechaNaoCega` (jogador com o machado na mão atira uma flecha → alvo sem cegueira); `machadoBloqueadoNaoCega` (alvo com escudo levantado → sem cegueira) |
| Plano 2 T9/T10: golpe de varrida sem multiplicador | `PlayerAttackDamageMixin` documenta que `doSweepAttack` usa o dano sem multiplicador e sem o "pelas costas" | `varridaSemMultiplicador` (espada da Umbrita, alvo secundário pelas costas → dano de varrida igual ao da espada comum com os mesmos atributos). Só fixa o comportamento; mudar é decisão do dono, e a pergunta entra na seção 14 |
| Plano 2 T7: sem teste da proteção do spawn | Só existe `picaretaRespeitaProtecao` com `mayBuild = false`. `AreaBreaking.mayActAt` chama `level.mayInteract`, mas o servidor de gametest não tem proteção do spawn | Mixin só de teste em `MinecraftServer.isUnderSpawnProtection`, ligado por um campo estático; `picaretaBrasitaRespeitaSpawn` e `enxadaCeleritaRespeitaSpawn` (blocos extras dentro da área protegida ficam) |
| Plano 2 T7: sem teste da borda (anel 5×5 em volta do 3×3) | Os testes só contam os 9 blocos da parede | `picaretaNaoPassaDoTresPorTres` (parede 5×5 de pedra → o anel de 16 blocos fica) |
| Plano 2 T2: sem teste dos seletores de bioma | Nenhum teste chama `ModOreFeatures.biomes` | coberto na Task 1, Step 2 |

**Files:**
- Modify: `src/gametest/java/.../gametest/UmbritaToolsGameTest.java`, `BrasitaToolsGameTest.java`, `CeleritaToolsGameTest.java`
- Create: `src/gametest/java/.../gametest/mixin/SpawnProtectionTestMixin.java` e o JSON de mixins do source set de gametest (registrar em `src/gametest/resources/fabric.mod.json`)

- [ ] **Step 1: Escrever os testes** da tabela.
- [ ] **Step 2: Rodar** `./gradlew runGameTest`. Esperado: PASS (o comportamento já existe). Se um teste falhar, o defeito é real: parar e levar ao coordenador antes de corrigir.
- [ ] **Step 3: Acrescentar** a pergunta da varrida à seção 14 de `docs/teste-no-jogo.md`.
- [ ] **Step 4: Commit** `test: flecha e bloqueio do machado da Umbrita, varrida, spawn e borda do 3×3`.

---

### Task 5: Correções pequenas

Itens conferidos no código em 2026-12-05.

| Item (ledger) | Situação no código | Correção | Teste |
|---|---|---|---|
| Plano 2 T8: a enxada da Vitalita gasta fome mesmo quando todos os blocos em volta estão protegidos | `VitalitaToolBehaviors` chama `causeFoodExhaustion(HOE_EXHAUSTION)` depois do laço, sempre | Gastar a fome só se pelo menos uma posição passou em `mayActAt` | gametest `enxadaProtegidaNaoGastaFome` (`mayBuild = false` → exaustão igual antes e depois) |
| Plano 1 T9: mixin das placas com `@At` em `ItemStack.get` sem `ordinal` | `EquipmentLayerRendererMixin` ainda usa `INVOKE ItemStack.get` sem ordinal | Mirar `GETSTATIC DataComponents.TRIM` (ou `ordinal` explícito) | `./gradlew runClientGameTest`: as capturas do `FusedVisualClientGameTest` continuam com placas |
| Plano 1 T9: cache `PRESENT` das placas não limpa ao recarregar recursos | `OrePlateLayer.PRESENT` é um `ConcurrentHashMap` sem limpeza | Limpar no recarregamento de recursos do cliente | JUnit numa classe pequena do cache, ou client gametest que recarrega os recursos e confere a placa |
| Plano 2 T11: teste de idioma lê caminho relativo | `EffectTextTest` usa `Path.of("src/main/generated/...")` | Ler o caminho a partir de uma propriedade do Gradle (`systemProperty "project.dir"`) ou do classpath | o próprio `EffectTextTest` |

- [ ] **Step 1: Escrever os testes** da tabela.
- [ ] **Step 2: Rodar** `./gradlew test runGameTest`. Esperado: FAIL no teste da fome da enxada.
- [ ] **Step 3: Implementar** as correções.
- [ ] **Step 4: Rodar** `./gradlew test runGameTest runClientGameTest`. Esperado: PASS. **CUIDADO:** `runClientGameTest` abre uma janela do jogo; rodar só no Mac de teste ou com o dono avisado.
- [ ] **Step 5: Commit** `fix: fome da enxada da Vitalita, alvo do mixin das placas, cache das placas, caminho do teste de idioma`.

---

### Task 6: Pacote para o teste final do dono

**Files:**
- Modify: `gradle.properties` (`mod_version=0.3.0`), `README.md`, `README.pt-BR.md`, `docs/teste-no-jogo.md`

- [ ] **Step 1: Atualizar** os READMEs e o roteiro: números de geração novos, regras novas da Task 2, perguntas abertas que sobraram.
- [ ] **Step 2: Rodar** `./gradlew build test runGameTest`. Esperado: PASS e `build/libs/tradeoff-ores-0.3.0.jar`.
- [ ] **Step 3: Rodar** `./gradlew --stop` e conferir que não ficou servidor nem jogo aberto.
- [ ] **Step 4: Commit** `docs: README e roteiro do Plano 3`.
- [ ] **Step 5: Avisar o dono** que o jar está pronto.

---

## Itens dos ledgers que ficam fora (já resolvidos ou sem valor agora)

- Plano 1 T6: `MiningMomentum` sem limpeza no `SERVER_STOPPED` e com modificador velho no respawn — resolvido (`SERVER_STOPPED` limpa `ENTRIES`; `AFTER_RESPAWN` chama `reset`).
- Plano 1 T8: blocos extras da enxada sem `mayUseItemAt` — resolvido (`AreaBreaking.mayActAt`).
- Plano 2 T9: pá da Pluminita com velocidade velha do servidor; giro do tridente com multiplicador — resolvidos (commit da4dd16 e `isAutoSpinAttack`).
- Plano 2 T12: `gen_textures.py` reescreve os bytes de `celerita_hoe.png` — já documentado nos READMEs.
- Plano 1 T4 e T7, Plano 2 T4: itens de previsão do cliente, "fusão do mesmo minério gasta lingotes" (decisão do dono), jogadores falsos sem desconexão nos testes, dourado do benefício do conjunto em peça não vestida — sem efeito no jogo do dono; ficam para depois da versão final.
- Plano 2 T10: Umbrita sem exclusão do modo criativo; só `CropBlock` cresce no escuro — comportamento aceitável; entra como pergunta ao dono só se ele notar.
