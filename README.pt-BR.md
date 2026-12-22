<div align="center">

# ⛏️ Tradeoff Ores

**Seis minérios novos para o Minecraft. Cada um dá um poder e cobra um preço.**

![Minecraft Java 26.1.2](https://img.shields.io/badge/Minecraft_Java-26.1.2-3c8527)
![Fabric Loader 0.20.1+](https://img.shields.io/badge/Fabric_Loader-0.20.1%2B-dbd0b4)
![Versão 0.3.2 de teste](https://img.shields.io/badge/vers%C3%A3o-0.3.2_(teste)-f0a020)
![Licença MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-blue)

<img src="docs/img/armaduras-netherite.png" alt="Armaduras de netherite fundidas com os seis minérios" width="900">

<sub>Celerita · Brasita · Vitalita · Pluminita · Zefirita · Umbrita</sub>

[Os minérios](#os-seis-minérios) · [Como fabricar](#como-fabricar) · [Armaduras](#armaduras) · [Ferramentas](#ferramentas) · [Instalação](#instalação)

[Read in English](README.md)

</div>

---

Tradeoff Ores é um mod Fabric no estilo do jogo. Você funde um minério no seu equipamento de ferro, diamante ou netherite. A peça ganha um benefício e um custo.

## Os seis minérios

<div align="center">

<img src="docs/img/minerios.png" alt="Os sete blocos de minério" width="900">

<sub>Celerita · Brasita (pedra) · Brasita (ardósia abissal) · Vitalita · Pluminita · Zefirita · Umbrita</sub>

</div>

Cada minério aparece só no seu lugar, em veias de até 3 blocos. Você precisa de uma picareta de diamante ou melhor.

| Minério | Você ganha | Você paga | Onde achar | Conjunto completo |
|---|---|---|---|---|
| 🟠 **Celerita** (Pressa) | +80% de velocidade de mineração | −20% de velocidade de movimento | Mundo comum, Y −64 a 0, deepslate e tufo | Embalo de mineração: +4% por bloco, até +20% |
| 🔴 **Brasita** (Força) | +5 de dano corpo a corpo | −25% de velocidade de ataque | Mundo comum, Y −64 a 64, até 5 blocos de lava | 60% de resistência a repulsão |
| 🩷 **Vitalita** (Vida) | +4 corações | A fome cai 50% mais rápido | Cavernas exuberantes, Y −64 a 64 | Regeneração I por 5 s com menos de 4 corações (recarga de 2 min) |
| 🔵 **Pluminita** (Salto) | Pulo como Salto II e +4 blocos de queda sem dano | −25% de proteção da armadura | Cavernas de espeleotemas, Y −64 a 64 | Metade do dano de queda; não pisoteia terra arada |
| ⚪ **Zefirita** (Vento) | +30% de velocidade de movimento | −2 corações | Picos das montanhas, Y 100 a 256 | Correr não gasta fome |
| 🟣 **Umbrita** (Sombra) | Os mobs percebem você só de mais perto (até −50%) | −20% de dano corpo a corpo | Deep Dark, Y −64 a −20 | O Warden e os sensores de sculk não percebem seus passos |

<sub>Os valores são o total das 4 peças de netherite.</sub>

## Como fabricar

<table>
<tr>
<th width="33%">1. Fornalha</th>
<th width="33%">2. Bancada de trabalho</th>
<th width="33%">3. Bancada de ferraria</th>
</tr>
<tr>
<td><img src="docs/img/fornalha.png" alt="Fornalha transforma o bruto em fragmento" width="260"></td>
<td><img src="docs/img/bancada.png" alt="Quatro fragmentos formam um lingote" width="260"></td>
<td><img src="docs/img/ferraria.png" alt="Peitoral de netherite com lingotes de Celerita" width="260"></td>
</tr>
<tr>
<td>Funda o minério bruto. Saem <b>fragmentos</b>.</td>
<td>Junte 4 fragmentos. Sai <b>1 lingote</b>.</td>
<td>Ponha a peça e os lingotes. <b>Não precisa de molde.</b></td>
</tr>
</table>

Lingotes por peça:

| Peitoral | Calça | Capacete | Botas | Picareta | Machado | Espada | Enxada | Pá |
|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| 4 | 3 | 2 | 2 | 3 | 3 | 2 | 2 | 1 |

## Armaduras

A peça mantém a proteção, a durabilidade e os encantamentos. As placas coloridas mostram o minério.

<div align="center">

**Base de diamante**

<img src="docs/img/armaduras-diamante.png" alt="Armaduras de diamante fundidas" width="800">

**Base de ferro**

<img src="docs/img/armaduras-ferro.png" alt="Armaduras de ferro fundidas" width="800">

</div>

A dica do item mostra os números exatos:

<div align="center">

<img src="docs/img/dica.png" alt="Dica de um peitoral de netherite com Celerita" width="620">

</div>

- **Benefício** = teto × peso da peça × força da base.
- **Custo** = teto × peso da peça. O custo nunca muda com a base.
- **Peso da peça:** peitoral 35%, calça 30%, capacete 20%, botas 15%.
- **Força da base:** ferro 50%, diamante 80%, netherite 100%.

## Ferramentas

<details>
<summary><b>Ver o efeito de cada ferramenta (30 combinações)</b></summary>

O ferro dá 50% do benefício, o diamante 80% e a netherite 100%. O custo é sempre 100%.

| Minério | Picareta | Machado | Pá | Enxada | Espada |
|---|---|---|---|---|---|
| Celerita | +40% de velocidade / durabilidade ×2 | Derruba a árvore (até 4/6/8 troncos) / fome e 1 de durabilidade por tronco | Quebra também o bloco de cima / −20% de velocidade | Ara linha de 3 (ferro) ou 3×3 / durabilidade ×3 | +20% de velocidade de ataque / −1 de dano |
| Brasita | Quebra pedra em linha de 3 (ferro) ou 3×3 / −40% de velocidade | O escudo fica desligado por mais tempo (1 + força vezes) / −15% de velocidade de ataque | Repulsão do golpe +1,0 / −20% de velocidade | Colhe as plantações maduras da área, sem replantar / fome | +3 de dano / −20% de velocidade de ataque |
| Vitalita | Quebrar minério cura até meio coração (recarga de 10 s) / −15% de velocidade | Maçã extra nas folhas de carvalho / −10% de velocidade | Semente de trigo e muda de carvalho extras na grama / −10% de velocidade | As plantações perto podem crescer um estágio ao arar / fome | Cura 15% × força do dano causado (15% é o valor da netherite) / −15% de dano |
| Pluminita | Cava no ar com lentidão menor (netherite: nenhuma; ferro divide por cerca de 2,24 e diamante por cerca de 1,38, em vez de 5) / durabilidade ×1,5 | O mesmo, para troncos / −10% de dano | Shift + clique direito joga você para cima (cerca de 1,25 bloco; recarga de 60/força ticks) / 2 de durabilidade por uso | +1 bloco de alcance / durabilidade ×2 | +50% de dano durante a queda / −15% de dano no chão |
| Zefirita | +1 bloco de alcance para cavar / −15% de velocidade | +1,0 de repulsão / −10% de dano | +15% de velocidade de movimento com a pá na mão / −15% de velocidade | +2 blocos de alcance / durabilidade ×2 | +1 bloco de alcance de ataque / −2 de dano |
| Umbrita | As vibrações de quebrar bloco somem por sorteio / −15% de velocidade | Dá Cegueira ao alvo (40 ticks × força) / −15% de velocidade de ataque | O mesmo silêncio da picareta / −10% de velocidade | As plantações perto crescem no escuro (raio 4 × força) / durabilidade ×2 | Dano dobrado pelas costas (×(1 + força)) / −25% de dano de frente |

A fusão funciona como no Plano 1: equipamento de ferro, diamante ou netherite mais lingotes na mesa de ferraria. A quantidade de lingotes por peça está em "Decisões do construtor".

</details>

## Instalação

1. Instale o Fabric Loader 0.20.1 ou mais novo para o Minecraft 26.1.2.
2. Instale o Fabric API para 26.1.2.
3. Ponha `tradeoff-ores-0.3.2.jar` na pasta `mods`.

> [!WARNING]
> Esta é uma versão de teste e pode corromper um mundo. Use uma instância separada e um mundo novo.

## Mais detalhes

<details>
<summary><b>Regras que o jogador deve saber</b></summary>

- No modo criativo, a aba **Tradeoff Ores** tem todos os blocos de minério, brutos, fragmentos e lingotes, e as 162 peças já fundidas (6 minérios × ferro, diamante e netherite × 9 peças). Os itens também estão nas abas do jogo: lingotes, fragmentos e brutos depois do lingote de netherite (Ingredientes), blocos de minério depois do minério de diamante de ardósia abissal (Blocos naturais).
- Os brutos, os fragmentos e os lingotes mostram uma dica cinza de próximo passo: colocar o bruto na fornalha, juntar 4 fragmentos em 1 lingote, fundir o lingote na bancada de ferraria.
- Agachar faz as ferramentas de área agirem em um bloco só (sem área). São elas: machado, pá e enxada da Celerita; picareta e enxada da Brasita; enxada da Vitalita.
- As ferramentas de área respeitam a proteção (proteção do spawn e regras parecidas).
- A picareta da Brasita quebra só pedra de `#minecraft:base_stone_overworld`. Os outros blocos da área ficam.
- A picareta de ferro da Brasita, na face de cima ou de baixo, quebra uma linha de 3 atravessada ao seu olhar, da esquerda para a direita. Olhando para o norte ou o sul, a linha fica no eixo x. Olhando para o leste ou o oeste, ela fica no eixo z. A regra é igual à da enxada.
- O embalo de mineração não conta os blocos extras da picareta da Brasita. Ele conta só o bloco que você quebra. Ele continua contando os blocos extras do machado e da pá da Celerita.
- Os itens extras das ferramentas da Vitalita (maçãs, sementes, mudas) ignoram Fortuna e Toque de Seda.
- A Umbrita silencia só passos, quedas, nado e respingos (conjunto) e as vibrações de quebrar bloco por sorteio (ferramentas). O som continua a tocar.
- A enxada da Vitalita só gasta fome quando há perto uma plantação que ela pode fazer crescer, num lugar que você pode alterar. Sem plantação nova perto, ou só com plantações em área protegida, ela não gasta fome.
- O golpe em área da espada usa o dano normal. Só o alvo principal recebe o multiplicador do minério.
- A pá da Brasita dá attack_knockback 1,0 na força máxima.

</details>

<details>
<summary><b>Como testar</b></summary>

Veja [docs/teste-no-jogo.md](docs/teste-no-jogo.md).

</details>

<details>
<summary><b>Desenvolvimento</b></summary>

Você precisa de qualquer JDK para iniciar o Gradle. O Gradle baixa o JDK 25 sozinho (veja `gradle/gradle-daemon-jvm.properties`).

```
./gradlew build              # jar em build/libs
./gradlew test               # testes unitários
./gradlew runGameTest        # testes de jogo no servidor
./gradlew runClientGameTest  # testes de jogo no cliente, com capturas
./gradlew runDatagen         # gera os dados de novo
./gradlew runGameTest -PoreSurvey -PoreSurveySeeds=<seed> -PgametestFilter="tradeoff_ores_test:ore_survey_*"  # levantamento de raridade, uma seed por execução
./gradlew runClient -Piris   # cliente de desenvolvimento com Iris e Sodium
```

Nota para quem desenvolve: `python3 tools/gen_textures.py` reescreve `src/main/resources/assets/tradeoff_ores/textures/item/overlay/celerita_hoe.png` com os mesmos pixels e bytes diferentes. Depois, execute `git checkout` nesse arquivo. Nunca faça commit de uma versão alterada dele.

</details>

<details>
<summary><b>Decisões do construtor</b></summary>

- Não precisa de molde de ferraria. A versão 26.1.2 permite ferraria sem molde.
- A fusão gasta lingotes por peça (peitoral 4, calça 3, capacete 2, botas 2, picareta 3, machado 3, espada 2, enxada 2, pá 1).
- A base muda só o benefício. O custo fica em 100%.
- Uma nova fusão com o mesmo minério gasta lingotes de novo.
- Machado: derruba só troncos do mesmo bloco, para cima, no máximo 4/6/8 troncos (ferro/diamante/netherite), contando o tronco cortado. Só funciona se os troncos tocam folhas naturais. Agachar desliga o efeito. Limite conhecido: cortar um tronco de parede que toca um tronco de árvore na diagonal ainda pode derrubar essa árvore.
- Pá: quebra também o bloco de cima, se a pá for a ferramenta certa para ele.
- Enxada: linha de 3 blocos (ferro) ou 3×3 (diamante e netherite). Cada bloco arado gasta durabilidade ×3.
- Os fatores da picareta (×2) e da enxada (×3) valem também para a durabilidade gasta por golpe em um mob (4 e 6, contra 2 no jogo comum). Eles não mudam o dano de ataque.
- O embalo de mineração conta só blocos com dureza maior que 0.
- As placas da armadura não têm sombra (renderização cutout). O dono pode decidir sobre isso.
- As definições de item do jogo (`assets/minecraft/items`) são substituídas para as 15 ferramentas que aceitam fusão.
- Licença: MIT (veja o arquivo LICENSE).
- A geração do mundo foi medida por um teste de levantamento: cerca de 3 a 4 horas de mineração em galerias, no lugar certo, para cada 44 blocos de minério (veias de até 3 blocos). Resultados: Celerita 4,1 h, Brasita 3,1 h, Vitalita 3,9 h, Pluminita 3,7 h, Zefirita 4,0 h, Umbrita 4,1 h. Os picos da Zefirita são um bioma raro, então achá-los pede viagem extra. Tentativas por chunk: Celerita 18 (Y −64 a 0), Brasita 48 (Y −64 a 64, só perto de lava; a pedra dá o Minério de brasita e a deepslate dá o Minério de brasita de ardosiabissal), Vitalita 64 (Y −64 a 64), Pluminita 52 (Y −64 a 64), Zefirita 92 (Y 100 a 256), Umbrita 13 (Y −64 a −20). Muitas tentativas falham: caem fora da rocha do bioma, no ar ou na água.

</details>

O design completo está em [docs/superpowers/specs](docs/superpowers/specs/2026-12-03-mod-minerios-design.md). Licença [MIT](LICENSE).
