# Roteiro de teste no jogo

Este roteiro tem duas partes. A parte A é para o dono do projeto. A parte B é para o construtor (comandos de desenvolvimento).

ATENÇÃO: use só um mundo de teste novo. Nunca use o mundo principal. O mod é uma versão de teste e pode corromper ou perder dados do mundo.

## Parte A: teste do dono

### Preparação

1. Crie uma instância nova e separada do Fabric para o Minecraft 26.1.2. Não use a instância principal.
2. Instale Fabric Loader 0.20.1 ou mais novo e o Fabric API para 26.1.2.
3. Copie `tradeoff-ores-0.1.0.jar` para a pasta `mods` da instância nova.
4. Abra o jogo e crie um mundo novo no modo criativo.
5. Se você usa outros mods, teste primeiro só com este mod. Depois adicione os outros, um de cada vez.

### 1. Minério da Celerita

1. Mude para o modo sobrevivência e vá para baixo de Y 0. Se precisar, use `/tp @s ~ -30 ~`.
2. Explore cavernas e anote a hora de início.
3. Procure blocos de tufo ou deepslate com cristais âmbar. As veias têm de 1 a 3 blocos.
4. Para confirmar que a geração funciona, fique em cima de deepslate e execute `/place feature tradeoff_ores:ore_celerita ~ ~ ~`. Confirme que aparece minério.
5. Para achar veias naturais, explore cavernas abaixo de Y 0 no modo espectador. O comando `/locate` não acha veias.
6. Anote quantos blocos de minério você achou por hora de exploração.
7. Quebre um bloco com picareta de diamante. Confirme que cai 1 celerita bruta.
8. Se você usar picareta de ferro, confirme que o bloco não solta nada.
9. Funda a celerita bruta no forno. Confirme que sai 1 fragmento de celerita.
10. Combine 4 fragmentos na bancada. Confirme que sai 1 lingote.
11. Confirme que os nomes aparecem em português e em inglês.

Nota: a frequência das veias não foi ajustada (veias de 1 a 3 blocos, 2 veias por parte do mundo, de Y −64 a 0). Diga se achou minério demais ou de menos.

### 2. Fusão de cada peça e cada ferramenta

Use o modo criativo para pegar as peças base e os lingotes. Se o item não aparecer na aba de criativo, use `/give @s tradeoff_ores:celerita_ingot 64`.

Lingotes por peça: peitoral 4, calça 3, capacete 2, botas 2, picareta 3, machado 3, espada 2, enxada 2, pá 1.

Para cada base (ferro, depois diamante, depois netherite), faça:

1. Ponha a peça na mesa de ferraria, no primeiro espaço.
2. Ponha os lingotes de celerita no segundo espaço. Não ponha molde. Esta versão não precisa de molde.
3. Se a ferraria não mostrar o resultado, confirme que você pôs lingotes suficientes para aquela peça.
4. Pegue o resultado. Confirme que a peça mantém a proteção, a durabilidade e os encantamentos.
5. Confirme que a quantidade de lingotes gasta é a da lista acima.
6. Repita para as 4 peças de armadura, a picareta, o machado, a pá, a enxada e a espada.

Depois confirme estes casos:

1. Funda de novo uma peça que já tem celerita. Confirme que a ferraria gasta os lingotes outra vez.
2. Melhore uma peça de diamante fundida para netherite pela receita normal. Confirme que a peça mantém a celerita e passa para 100%.
3. Funda um item que o mod não aceita (por exemplo, um arco). Confirme que a ferraria não dá resultado.

### 3. Dicas dos itens

1. Passe o mouse sobre um peitoral de netherite fundido.
2. Confirme as linhas: "Celerita" em âmbar, "Força da base: 100%", "+28% de velocidade de mineração" em verde, "−7% de velocidade de movimento" em vermelho e o benefício do conjunto em cinza.
3. Vista as 4 peças fundidas. Confirme que a linha do conjunto fica dourada.
4. Passe o mouse sobre uma picareta de ferro fundida. Confirme "Força da base: 50%", "+20% de velocidade de mineração" em verde e "Gasta ×2 de durabilidade" em vermelho.
5. Em Opções > Idioma, troque para English (US). Confirme os mesmos textos em inglês ("Base strength", "mining speed", "Full set: mining momentum (+4% per block, up to +20%)").

### 4. Conferir os números com comandos

1. Sem nenhuma peça vestida, execute `/attribute @s minecraft:block_break_speed get` e `/attribute @s minecraft:movement_speed get`. Anote os dois valores.
2. Vista uma peça fundida de cada vez.
3. Execute os dois comandos de novo.
4. Compare com a dica. Exemplo, só para o peitoral de netherite: block_break_speed 1,28 e movement_speed igual a 93% do valor anotado. Peças de ferro, peças de diamante e o conjunto completo dão outros números (o conjunto completo dá 80% da velocidade base). Use sempre o número da dica da peça.
5. Repita com peças de ferro (50%) e de diamante (80%). O benefício muda com a base. O custo de movimento fica igual.
6. Se um número não bater com a dica, anote a peça, a base, o valor da dica e o valor do comando.
7. Tire a peça e confirme que os valores voltam ao padrão.
8. Mude para o modo sobrevivência, morra com o peitoral no inventário e renasça. Vista o peitoral e confirme os mesmos valores, sem velocidade acumulada.

### 5. Embalo de mineração

Use o modo sobrevivência. No modo criativo a durabilidade não cai.

1. Vista as 4 peças de celerita (de qualquer base). Se você não vestir as 4, o embalo não existe.
2. Quebre blocos de pedra em fila, um depois do outro.
3. Confirme que a mineração fica mais rápida a cada bloco. O bônus é de +4% por bloco, até +20%.
4. Pare de cavar por mais de 3 segundos. Confirme que o bônus some.
5. Quebre blocos que quebram na hora (por exemplo, grama alta ou tocha). Confirme que eles não contam para o embalo.
6. Tire uma peça. Confirme que o embalo para.

### 6. Comportamento de cada ferramenta

Use o modo sobrevivência, porque no modo criativo a durabilidade não cai. Teste cada ferramenta nas três bases quando possível.

Picareta
1. Quebre pedra. Confirme que cava mais rápido (+20% ferro, +32% diamante, +40% netherite).
2. Confirme que a durabilidade cai 2× mais rápido que a de uma picareta comum.
3. Bata em um mob. Confirme que cada golpe gasta 4 de durabilidade (no jogo comum são 2 por golpe, vezes 2).

Machado
1. Plante uma árvore de carvalho e corte o tronco por baixo, em pé. Confirme que o machado derruba os troncos acima, até 4 (ferro), 6 (diamante) ou 8 (netherite), contando o tronco cortado.
2. Confirme que só cai a árvore se os troncos tocam folhas naturais.
3. Confirme que cada tronco gasta durabilidade.
4. Agache e corte um tronco. Confirme que cai só 1 tronco.
5. Corte um tronco de uma casa feita por você (parede de troncos sem folhas). Confirme que a parede não cai.
6. Corte um tronco da parede que toca um tronco de árvore na diagonal. Limite conhecido: neste caso a árvore ainda pode cair. Se isso acontecer, anote e agache para evitar.
7. Confirme que o machado derruba só troncos do mesmo bloco, e só para cima. Galhos laterais ficam.

Pá
1. Cave um bloco de terra que tem outro bloco de terra em cima. Confirme que o bloco de cima também quebra, porque a pá é a ferramenta certa para ele.
2. Cave um bloco de terra que tem um bloco de pedra em cima. Confirme que a pedra não quebra, porque a pá não é a ferramenta certa para ela.
3. Confirme que a pá cava 20% mais devagar (veja a dica).

Enxada
1. Use a enxada de ferro em grama. Confirme que ela ara uma linha de 3 blocos.
2. Use a enxada de diamante ou de netherite. Confirme que ela ara uma área de 3×3.
3. Confirme que cada bloco arado gasta durabilidade ×3.
4. Bata em um mob. Confirme que cada golpe gasta 6 de durabilidade (no jogo comum são 2 por golpe, vezes 3).

Espada
1. Bata em um mob. Confirme que a espada ataca mais rápido e dá 1 de dano a menos, como a dica diz.

### 7. Iris e shader

1. Instale Iris e Sodium para 26.1.2 na instância de teste.
2. Baixe o pacote de shader Complementary Reimagined e ponha na pasta `shaderpacks`.
3. Abra o jogo e escolha o pacote em Opções > Vídeo > Pacotes de shader.
4. Crie um mundo novo no modo criativo.
5. Vista um conjunto de diamante fundido com celerita. Confirme que as placas âmbar aparecem em cada peça, com a mesma luz da armadura.
6. Segure uma ferramenta fundida em primeira pessoa. Confirme que a placa pequena aparece.
7. Entre na água com a armadura e com a ferramenta na mão. Confirme que as placas continuam visíveis.
8. Jogue uma ferramenta fundida no chão. Confirme que a placa aparece no item solto.
9. Desligue o shader e repita os passos 5 a 8.
10. Se algo ficar invisível ou com cor errada, anote o shader e a peça.

Nota: as placas da armadura não têm sombra própria (elas usam renderização cutout). O dono decide se quer mudar isso.

### 8. O que anotar

1. Quantos blocos de celerita você achou por hora.
2. Qualquer número que não bateu com a dica.
3. Qualquer erro, travamento ou item que sumiu.
4. Conflitos com outros mods. Envie uma foto da pasta `mods`.
5. Sua opinião sobre as placas (cor, tamanho, sombra).

## Parte B: comandos do construtor

1. Minério, efeitos e dicas: execute `./gradlew runClient` e siga as seções 1 a 6.
2. Capturas das placas: execute `./gradlew runClientGameTest`. O teste tira 5 capturas em `build/run/clientGameTest/screenshots`.
3. Confirme nas capturas: os conjuntos fundidos mostram placas âmbar no capacete, no peito, nos ombros, nos joelhos e nas botas.
4. Confirme que o conjunto de diamante comum fica igual ao do jogo.
5. Confirme que, no conjunto com enfeite (sentry de redstone), a placa fica por cima do enfeite.
6. Confirme que, na barra de itens, as ferramentas fundidas mostram a placa pequena e a picareta comum (último espaço) fica igual ao do jogo.
7. Para o Iris, execute `./gradlew runClient -Piris`. Esse comando adiciona Iris e Sodium à execução de desenvolvimento. O Iris trava dentro do teste de cliente, por isso a conferência com shader é manual.
8. Na primeira vez, feche o jogo e ponha o pacote de shader na pasta `run/shaderpacks`. Execute o comando de novo e siga a seção 7.
