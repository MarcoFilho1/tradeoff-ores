# Tradeoff Ores

Um mod Fabric no estilo do jogo, para Minecraft Java 26.1.2. Cada minério dá um efeito à armadura e às ferramentas, com um benefício e um custo. O jogador funde o minério em um equipamento na mesa de ferraria.

Estado: versão de teste 0.1.0 (Plano 1). Só um minério existe: **Celerita** (tema: pressa). Os outros cinco minérios (Brasita, Vitalita, Pluminita, Zefirita, Umbrita) vêm no Plano 2. O design completo está em `docs/superpowers/specs/2026-12-03-mod-minerios-design.md`.

## O que a Celerita faz

- Minério: veias no deepslate e no tufo abaixo de Y 0. Pede picareta de diamante. Solta celerita bruta. Funda no forno para ter um fragmento e combine 4 fragmentos em 1 lingote.
- Fusão: ponha uma armadura ou ferramenta de ferro, diamante ou netherite com lingotes na mesa de ferraria. Não precisa de molde.
- Armadura: cava mais rápido e anda mais devagar. O conjunto completo dá o embalo de mineração (+4% por bloco, até +20%).
- Ferramentas: picareta, machado, pá, enxada e espada ganham um benefício e um custo. O ferro dá 50% do benefício, o diamante 80% e a netherite 100%. O custo é sempre 100%.
- Placas: o equipamento fundido mostra placas âmbar. As dicas mostram cada número.

## Instalação

1. Instale o Fabric Loader 0.20.1 ou mais novo para o Minecraft 26.1.2.
2. Instale o Fabric API para 26.1.2.
3. Ponha `tradeoff-ores-0.1.0.jar` na pasta `mods`.

Use uma instância nova e separada e um mundo de teste novo. Não use o mundo principal.

## Como testar

Veja [docs/teste-no-jogo.md](docs/teste-no-jogo.md).

## Decisões do construtor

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
- Licença provisória: todos os direitos reservados.
- A geração do mundo não foi ajustada: veias de até 3 blocos, 2 por parte do mundo, Y −64 a 0, no deepslate e no tufo.

## Desenvolvimento

Você precisa de qualquer JDK para iniciar o Gradle. O Gradle baixa o JDK 25 sozinho (veja `gradle/gradle-daemon-jvm.properties`).

```
./gradlew build              # jar em build/libs
./gradlew test               # testes unitários
./gradlew runGameTest        # testes de jogo no servidor
./gradlew runClientGameTest  # testes de jogo no cliente, com capturas
./gradlew runDatagen         # gera os dados de novo
./gradlew runClient -Piris   # cliente de desenvolvimento com Iris e Sodium
```
