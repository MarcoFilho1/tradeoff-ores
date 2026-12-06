# Mod de minérios com troca — documento de design

Data: 2026-12-03
Estado: aprovado em 2026-12-03

## 1. Intenção

Um mod para Minecraft Java no estilo "vanilla+": ele parece parte do jogo e não muda o jogo de forma extrema.

O mod adiciona 6 minérios raros. Cada minério dá efeitos às armaduras e às ferramentas por meio de uma fusão na mesa de ferraria. Cada efeito tem um **benefício** e um **custo**. O jogador escolhe o equipamento de acordo com a tarefa, e nenhum equipamento fica melhor que os outros em tudo.

O dono do projeto joga com Fabric e vai testar o mod no próprio mundo, junto com os mods que já usa.

## 2. Objetivos, não objetivos e antiobjetivos

**Objetivos**
- 6 minérios, cada um com um tema e um estilo de jogo próprio.
- Armaduras com efeito por peça, pesos diferentes por peça e um benefício exclusivo do conjunto completo.
- Ferramentas com um benefício e um custo diferentes para cada tipo de ferramenta.
- Progressão depois do diamante.
- Visual no estilo do jogo (texturas 16×16, mesma densidade de pixels).

**Não objetivos (fora desta versão)**
- Os outros mods da lista de ideias: ônix (escudo), cristal de eco, luneta com marcador e encantamentos novos. Cada um vira um projeto separado depois.
- Versão para NeoForge.
- Blocos decorativos e blocos de armazenamento dos minérios.
- Tela de configuração.

**Antiobjetivos (falhas, mesmo se o código funcionar)**
- Um equipamento que é melhor em tudo e torna os outros inúteis.
- Efeitos acima dos níveis que o jogo já usa, de forma que o jogo perca o equilíbrio.
- Visual extravagante ou poluído. O dono rejeitou desenhos cheios demais e também faixas retas simples demais.
- Minérios fáceis demais: 5 minérios não podem dar um conjunto completo.

## 3. Restrições

- **Loader:** Fabric (com Fabric API).
- **Versão do jogo:** Minecraft Java **26.1.2** (o dono vai confirmar no launcher). Java 25.
- O mod precisa funcionar em servidor dedicado. A lógica dos efeitos roda no servidor.
- Idiomas: `pt_br` e `en_us`.
- **Nome do mod:** em inglês. O nome final ainda está aberto e precisa ser escolhido antes do primeiro código, porque o identificador fica gravado nos mundos. Proposta padrão: **Tradeoff Ores** (`tradeoff_ores`).
- **Compatibilidade obrigatória:** o dono usa **Iris com shaders**. As placas das armaduras precisam aparecer com o Iris ligado. O construtor testa com o Iris e um shader comum.
- **Teste:** o dono vai testar em um **mundo novo**. Não é preciso gerar minérios em partes antigas do mundo.
- Usar os **atributos** do jogo sempre que existir um atributo para o efeito (por exemplo `movement_speed`, `attack_speed`, `attack_damage`, `max_health`, `jump_strength`, `safe_fall_distance`, `fall_damage_multiplier`, `block_break_speed`, `knockback_resistance`, `armor`, `block_interaction_range`, `entity_interaction_range`). Só usar mixins quando não existir atributo ou evento.

## 4. Abordagens consideradas

| Abordagem | Troca | Decisão |
|---|---|---|
| NeoForge | Mais ganchos prontos (eventos de visibilidade, velocidade para cavar). É a escolha comum para mods de conteúdo. | Recusada: o dono joga com Fabric e quer testar junto com os mods dele. |
| **Fabric** | Leve, popular no vanilla+. Algumas partes precisam de mixins. | **Escolhida.** A maioria dos efeitos usa atributos do jogo, que funcionam igual nos dois loaders. |
| Multiloader (os dois) | Alcança todos os jogadores, mas o projeto fica quase duas vezes maior. | Recusada nesta versão. O código deve ficar organizado para permitir isso depois. |

Para a forma de fabricar, também houve duas opções:

| Opção | Decisão |
|---|---|
| A. Receita normal (5 lingotes = capacete etc.) | Recusada: precisaria de uma proteção própria e não permite o peso da base. |
| **B. Fusão na mesa de ferraria** sobre uma peça existente | **Escolhida.** Usa a mecânica da netherite e permite que a base mude a força do efeito. |

## 5. Os 6 minérios

| ID | Nome pt_br | Nome en_us | Tema | Cor | Onde aparece | Pedra da textura |
|---|---|---|---|---|---|---|
| `celerita` | Celerita | Celerite | Pressa | Âmbar | Cavernas profundas, camada de deepslate | Tufo |
| `brasita` | Brasita | Brasite | Força | Vermelho | Perto de lava, nas cavernas | Pedra |
| `vitalita` | Vitalita | Vitalite | Vida | Rosa com verde | Bioma cavernas exuberantes | Pedra com musgo |
| `pluminita` | Pluminita | Pluminite | Salto | Azul-claro | Bioma cavernas de gotejamento | Bloco de espeleotema |
| `zefirita` | Zefirita | Zephyrite | Vento | Branco com turquesa | Picos de montanha (altitude alta) | Calcita |
| `umbrita` | Umbrita | Umbrite | Sombra | Roxo-escuro | Bioma Deep Dark | Deepslate |

Paletas de referência (escuro, médio, claro, brilho), usadas nos rascunhos:
- Celerita `#7a4100 #d98c10 #ffc23d #fff1a8`
- Brasita `#5e0b0b #b0231b #ec4a30 #ffb08a`
- Vitalita `#8a2350 #e05f97 #f59cc0 #ffe0ec` (verde das folhas `#24521f #3f8f3a #6cc45a`)
- Pluminita `#24527d #5aa6e0 #a8dcff #ffffff`
- Zefirita `#0b3f3c #e4f7f4 #ffffff #7fe6da`
- Umbrita `#1a0a30 #4b1c80 #8a4fd6 #e2c8ff`

## 6. Mineração, raridade e itens

- O bloco de minério precisa de uma **picareta de diamante ou melhor** (tag `needs_diamond_tool`).
- O minério aparece **só no seu bioma ou lugar**, em veias de **1 a 3 blocos**, isolado (sem mistura com outros minérios).
- O bloco dá **1 fragmento bruto**. Fortuna funciona como nos minérios brutos do jogo. Toque de seda dá o bloco.
- No forno ou no alto-forno, o fragmento bruto vira **1 fragmento**.
- **4 fragmentos = 1 lingote** (receita sem forma).
- **Meta de raridade para ajustar nos testes:** um conjunto completo de armadura pede 44 minérios. Isso deve levar algumas horas de exploração no bioma certo. O construtor ajusta a frequência das veias até chegar perto dessa meta.

## 7. Fusão na mesa de ferraria

- Entrada: uma peça de armadura ou uma ferramenta de **ferro, diamante ou netherite** + lingotes de um minério.
- Saída: a mesma peça, com a mesma proteção, durabilidade e encantamentos, e o efeito do minério.
- Lingotes por peça:

| Peça | Lingotes |
|---|---|
| Peitoral | 4 |
| Calça | 3 |
| Capacete | 2 |
| Botas | 2 |
| Picareta, machado | 3 |
| Espada, enxada | 2 |
| Pá | 1 |

- **Força do efeito pela base** (vale para armaduras e ferramentas):

| Base | Força do benefício |
|---|---|
| Ferro | 50% |
| Diamante | 80% |
| Netherite | 100% |

- **A base muda só o benefício. O custo fica sempre em 100%.**
- Cada peça tem **um único minério**. Uma nova fusão com outro minério substitui o anterior, e o jogador perde os lingotes antigos.
- Se o jogador transforma uma peça de diamante com fusão em netherite (receita normal do jogo), a peça mantém o minério e passa para 100%.

## 8. Armaduras

### 8.1 Regra de cálculo

Para cada peça vestida:
- **benefício da peça = teto do benefício × peso da peça × força da base**
- **custo da peça = teto do custo × peso da peça**

| Peça | Peso |
|---|---|
| Peitoral | 35% |
| Calça | 30% |
| Capacete | 20% |
| Botas | 15% |

- O jogador pode misturar peças de minérios diferentes. Cada minério soma só as peças dele.
- **Conjunto completo:** com as 4 peças do mesmo minério (qualquer base), o jogador recebe o benefício exclusivo da tabela abaixo. O benefício exclusivo não depende da base.

Exemplo: peitoral de netherite com Celerita = +28% para cavar (80% × 35% × 100%) e −7% de movimento (20% × 35%).

### 8.2 Tetos (4 peças, base de 100%)

| Minério | Benefício (teto) | Custo (teto) | Benefício exclusivo do conjunto |
|---|---|---|---|
| Celerita | +80% de velocidade para cavar (= Pressa IV) | −20% de velocidade de movimento | Embalo de mineração: cada bloco quebrado em seguida dá +4% para cavar, até +20%; o bônus some depois de 3 s sem cavar |
| Brasita | +5 de dano corpo a corpo | −25% de velocidade de ataque | 60% menos recuo (resistência a repulsão 60%) |
| Vitalita | +4 corações (+8 de vida máxima) | A fome cai 50% mais rápido (exaustão ×1,5) | Com vida abaixo de 4 corações, recebe Regeneração I por 5 s; recarga de 2 min |
| Pluminita | Pulo como Salto II e +4 blocos de queda sem dano | −25% de proteção total da armadura | Dano de queda pela metade e não pisoteia terra arada |
| Zefirita | +30% de velocidade de movimento | −2 corações de vida máxima (−4) | Correr não gasta fome |
| Umbrita | Os mobs percebem o jogador de mais perto (como a cabeça de mob do jogo, até −50% da distância de detecção) | −20% de dano corpo a corpo | O Warden e os sensores de sculk não percebem os passos do jogador |

Observação: o custo da Pluminita reduz a proteção da própria armadura vestida. O custo da Zefirita reduz a vida máxima. Se o jogador usa Vitalita e Zefirita juntas, os valores se somam.

## 9. Ferramentas

A ferramenta recebe a fusão como a armadura. A base muda só o benefício (50/80/100%). O custo fica em 100%.

**Celerita (Pressa)**
| Ferramenta | Benefício | Custo |
|---|---|---|
| Picareta | Cava 40% mais rápido | Perde durabilidade 2× mais rápido |
| Machado | Derruba a árvore inteira (até 8 troncos ligados) | Gasta 1 de durabilidade por tronco e gasta fome |
| Pá | Cava 2 blocos de uma vez (o bloco e o de cima) | Cava 20% mais devagar |
| Enxada | Ara uma área 3×3 | Perde durabilidade 3× mais rápido |
| Espada | Ataca 20% mais rápido | −1 de dano |

**Brasita (Força)**
| Ferramenta | Benefício | Custo |
|---|---|---|
| Picareta | Quebra pedra em área 3×3 | Cava 40% mais devagar |
| Machado | Desliga o escudo do inimigo pelo dobro do tempo | Ataca 15% mais devagar |
| Pá | O golpe empurra o mob 2 blocos | Cava 20% mais devagar |
| Enxada | Colhe as plantações maduras em 3×3 | Não replanta e gasta fome |
| Espada | +3 de dano | Ataca 20% mais devagar |

**Vitalita (Vida)**
| Ferramenta | Benefício | Custo |
|---|---|---|
| Picareta | Quebrar minério cura meio coração (no máximo 1 vez a cada 10 s) | Cava 15% mais devagar |
| Machado | As folhas dão maçãs 3× mais vezes | Corta 10% mais devagar |
| Pá | A grama cavada dá sementes e mudas mais vezes | Cava 10% mais devagar |
| Enxada | As plantações ao redor crescem um pouco quando o jogador ara | Gasta fome |
| Espada | Cura 15% do dano causado | −15% de dano |

**Pluminita (Salto)**
| Ferramenta | Benefício | Custo |
|---|---|---|
| Picareta | Cava no ar sem a lentidão do jogo (hoje 5×) | Perde durabilidade 1,5× mais rápido |
| Machado | Corta no ar sem a lentidão do jogo | −10% de dano |
| Pá | Shift + clique com o botão direito joga o jogador 1 bloco para cima (recarga de 3 s) | Gasta 2 de durabilidade por uso |
| Enxada | +1 bloco de alcance para arar | Perde durabilidade 2× mais rápido |
| Espada | +50% de dano em golpes durante a queda | −15% de dano no chão |

**Zefirita (Vento)**
| Ferramenta | Benefício | Custo |
|---|---|---|
| Picareta | +1 bloco de alcance para cavar | Cava 15% mais devagar |
| Machado | O golpe empurra o alvo para longe | −10% de dano |
| Pá | +15% de velocidade de movimento enquanto o jogador segura a pá | Cava 15% mais devagar |
| Enxada | +2 blocos de alcance para arar | Perde durabilidade 2× mais rápido |
| Espada | +1 bloco de alcance | −2 de dano |

**Umbrita (Sombra)**
| Ferramenta | Benefício | Custo |
|---|---|---|
| Picareta | Quebrar blocos não faz barulho (o sculk não percebe) | Cava 15% mais devagar |
| Machado | O golpe deixa o alvo cego por 2 s | Ataca 15% mais devagar |
| Pá | Cavar não faz barulho | Cava 10% mais devagar |
| Enxada | As plantações ao redor crescem mesmo no escuro | Perde durabilidade 2× mais rápido |
| Espada | Dano dobrado em golpes pelas costas | −25% de dano de frente |

Como a base afeta benefícios que não são números contínuos (por exemplo "ara 3×3" ou "derruba a árvore"): ver seção 12, decisão do construtor.

## 10. Visual

### 10.1 Blocos e itens
- Cada bloco de minério usa a pedra do seu lugar (seção 5), com cristais na cor do minério. Os rascunhos aprovados estão em `.superpowers/brainstorm/*/content/minerios-e-armaduras.html`.
- Itens: fragmento bruto, fragmento e lingote para cada minério, em 16×16.

### 10.2 Armaduras: estilo C, "placas incrustadas" (aprovado)
- A armadura continua com a aparência da base (ferro, diamante ou netherite). O minério aparece **por cima**, como uma camada extra, parecida com os enfeites de armadura do jogo.
- **As placas do minério e os enfeites de armadura do jogo (armor trims) podem ficar juntos na mesma peça** (decisão do dono). Por isso, a placa do minério usa uma camada de desenho própria, e não o lugar do enfeite. Ordem das camadas: base, enfeite do jogo, placa do minério.
- O minério aparece em **poucas placas**:
  - capacete: uma faixa de testa arredondada com um brilho no centro, e placas nas laterais (bochechas);
  - peitoral: um escudo no centro do peito, com o símbolo do minério, e cantos nos ombros;
  - braços: ombreiras de 3 a 4 pixels de altura, com a borda de baixo arredondada;
  - calça: joelheiras ovais na frente e placas menores nas laterais;
  - botas: biqueira na frente e uma faixa na sola.
- Símbolos no escudo do peito: Celerita = seta para baixo, Brasita = brasa, Vitalita = coração, Pluminita = seta para cima, Zefirita = duas rajadas de vento, Umbrita = olho.
- Referência visual: `.superpowers/brainstorm/*/content/estilos-v8.html`, função `PLACAS`.
- Mesma densidade de pixels da armadura do jogo.

### 10.3 Ferramentas
- Mesma ideia das armaduras: a ferramenta continua com a aparência da base, e o minério aparece como uma placa ou pedra pequena na cabeça da ferramenta. O desenho exato fica com o construtor, com aprovação do dono antes da versão final (seção 12).

### 10.4 Informação para o jogador
- A dica do item (tooltip) mostra o minério, a força da base (50/80/100%), o benefício e o custo com números.
- Nas armaduras, a dica também mostra o benefício exclusivo do conjunto e se ele está ativo.
- O bruto, o fragmento e o lingote mostram uma dica cinza de próximo passo (versão 0.3.2). A dica fica em duas linhas de até cerca de 36 caracteres. Em uma linha só, ela passava da largura da janela de 854 px com escala de interface maior.

## 11. Ordem de construção (proposta)

1. Projeto Fabric para 26.1.2, com testes.
2. **Um minério completo** (sugestão: Celerita), do bloco no mundo até a armadura e as 5 ferramentas, para testar a regra no jogo.
3. Ajuste de valores com o dono, no mundo dele.
4. Os outros 5 minérios.
5. Ajuste final de raridade e de equilíbrio.

## 12. Decisões que ficam com o construtor

- Arquitetura do código e formato dos dados (componentes de item, receitas de ferraria personalizadas, mixins), dentro das restrições da seção 3.
- Como a mesa de ferraria consome vários lingotes de uma vez (a receita do jogo consome 1 item), e se a fusão precisa de um molde. Preferência: sem molde, se o jogo permitir.
- Como a força da base (50/80/100%) se aplica aos benefícios que não são números contínuos. Sugestão: escalar o tamanho ou a chance (por exemplo, o machado da Celerita derruba até 4/6/8 troncos; a enxada ara 3×3 só com 80% ou mais).
- Frequência exata das veias e faixas de altura, para chegar à meta de raridade.
- Detalhes das texturas finais e das ferramentas, dentro do estilo aprovado. O dono revê as texturas finais antes da versão final.
- Testes automáticos (cálculo dos efeitos, receitas) e testes no jogo.

## 13. Decisões que tomei e que o dono ainda pode revisar

- Nomes e cores dos minérios (propostos por mim; o dono não pediu mudança).
- A base muda só o benefício, também nas armaduras (o dono aprovou isso só nas ferramentas).
- O benefício exclusivo do conjunto vale com qualquer base.
- Uma nova fusão substitui o minério anterior.
- Fusão aceita ferro, diamante e netherite (não aceita ouro, couro nem cota de malha).
- Fusão só nas 5 ferramentas listadas (picareta, machado, pá, enxada, espada). Lanças, maça e outros itens ficam de fora nesta versão.
- A meta de raridade conta **blocos minerados sem Fortuna**: 44 blocos para um conjunto completo. Com Fortuna III, isso cai para cerca de 20 blocos, e mesmo assim 5 blocos nunca dão um conjunto completo.
