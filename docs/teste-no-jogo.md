# Roteiro de teste no jogo

Este roteiro tem duas partes. As seções 9 a 13 cobrem os outros cinco minérios. A seção 14 traz as perguntas ao dono. A parte A é para o dono do projeto. A parte B é para o construtor (comandos de desenvolvimento).

ATENÇÃO: use só um mundo de teste novo. Nunca use o mundo principal. O mod é uma versão de teste e pode corromper ou perder dados do mundo.

## Parte A: teste do dono

### Preparação

1. Crie uma instância nova e separada do Fabric para o Minecraft 26.1.2. Não use a instância principal.
2. Instale Fabric Loader 0.20.1 ou mais novo e o Fabric API para 26.1.2.
3. Copie `tradeoff-ores-0.3.2.jar` para a pasta `mods` da instância nova.
4. Abra o jogo e crie um mundo novo no modo criativo.
5. Se você usa outros mods, teste primeiro só com este mod. Depois adicione os outros, um de cada vez.

### 1. Minério da Celerita

1. Mude para o modo sobrevivência e vá para baixo de Y 0. Se precisar, use `/tp @s ~ -30 ~`.
2. Explore cavernas e anote a hora de início.
3. Procure blocos de tufo ou deepslate com cristais âmbar. As veias têm de 1 a 3 blocos.
4. Para confirmar que a geração funciona, cave um buraco de 1 bloco no deepslate ou no tufo e fique com os pés dentro dele (a veia só troca deepslate ou tufo; no ar nada acontece). Execute `/place feature tradeoff_ores:ore_celerita ~ ~ ~`. Confirme que aparece minério.
5. Para achar veias naturais, explore cavernas abaixo de Y 0 no modo espectador. O comando `/locate` não acha veias.
6. Anote quantos blocos de minério você achou por hora de exploração.
7. Quebre um bloco com picareta de diamante. Confirme que cai 1 celerita bruta.
8. Se você usar picareta de ferro, confirme que o bloco não solta nada.
9. Funda a celerita bruta no forno. Confirme que sai 1 fragmento de celerita.
10. Combine 4 fragmentos na bancada. Confirme que sai 1 lingote.
11. Confirme que os nomes aparecem em português e em inglês.
12. Passe o mouse sobre o bruto, o fragmento e o lingote. Confirme a dica cinza de próximo passo em cada um.

Nota: a frequência das veias foi medida (veias de 1 a 3 blocos, 18 tentativas por chunk, de Y −64 a 0). A estimativa é cerca de 4 horas de mineração em galerias para 44 blocos. Diga se achou minério demais ou de menos.

### 2. Fusão de cada peça e cada ferramenta

Use o modo criativo para pegar as peças base e os lingotes. Abra a aba **Tradeoff Ores** do inventário criativo. Ela tem os blocos, os brutos, os fragmentos, os lingotes e as 162 peças já fundidas. Os lingotes também ficam na aba Ingredientes, depois do lingote de netherite.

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

### 9. Brasita (Força)

ATENÇÃO: use só o mundo de teste. Os comandos abaixo mudam o seu inventário, o seu modo de jogo e os blocos do mundo.

Achar o minério
1. A Brasita aparece em qualquer bioma do mundo comum, então `/locate biome` não ajuda. Vá para as cavernas entre Y −64 e 64. Use `/locate biome minecraft:dripstone_caves` ou `/locate biome minecraft:lush_caves` só para chegar a cavernas grandes.
2. Procure cavernas com lava entre Y −64 e 64, sobretudo os lagos de lava abaixo de Y −54. A Brasita aparece só a até 5 blocos de lava. Na pedra ela é o Minério de brasita. Na deepslate ela é o Minério de brasita de ardosiabissal (bloco novo, dureza 4,5, mesmo bruto). São 48 tentativas por chunk, e a estimativa é cerca de 3 horas perto de lava para 44 blocos. Diga se achou de menos.
3. Anote a hora de início. Conte quantos blocos de minério você acha por hora de exploração.
4. Se não achar minério, cave um buraco de 1 bloco e fique com os pés dentro de um bloco de pedra (ou granito, diorito, andesito) ou de deepslate. A veia troca pedra por Minério de brasita e deepslate por Minério de brasita de ardosiabissal; no ar nada acontece. Execute `/place feature tradeoff_ores:ore_brasita ~ ~ ~`. Confirme que aparece minério. O `/place feature` não testa a regra da lava: a veia nasce mesmo longe dela. O comando `/locate` não acha veias.
5. Quebre um bloco com picareta de diamante. Confirme que cai 1 brasita bruta. Com picareta de ferro, confirme que não cai nada. Repita com o Minério de brasita de ardosiabissal: ele também solta 1 brasita bruta, e o Toque de Seda solta o próprio bloco. Confirme que a picareta da Brasita não quebra nenhum dos dois blocos na área 3×3.
6. Confira o bloco de deepslate: procure Minério de brasita de ardosiabissal na deepslate perto de lava, abaixo de Y 0. Quebre com picareta de diamante e confirme 1 brasita bruta. Quebre com Toque de Seda e confirme que cai o próprio bloco.
7. Funda a brasita bruta no forno. Confirme que sai 1 fragmento. Combine 4 fragmentos na bancada. Confirme que sai 1 lingote.

Fundir e conferir os números
1. Pegue lingotes com `/give @s tradeoff_ores:brasita_ingot 64` e peças base no modo criativo.
2. Funda as 4 peças de armadura e as 5 ferramentas na mesa de ferraria (ferro, depois diamante, depois netherite).
3. Passe o mouse sobre cada peça. Confirme "Força da base" (50%, 80%, 100%) e que o custo fica em 100%.
4. Se a dica citar um atributo, execute `/attribute @s minecraft:<atributo> get` sem a peça e com a peça. Compare com a dica. Se não bater, anote a peça, a base, o valor da dica e o valor do comando.

Conjunto
1. Vista as 4 peças. Confirme +5 de dano e −25% de velocidade de ataque no teto (com netherite).
2. Confirme com `/attribute @s minecraft:knockback_resistance get` que o conjunto completo dá 0,6.
3. Bata em um mob com o conjunto e sem ele. Confirme que a repulsão recebida cai.

Ferramentas
1. Picareta: quebre pedra. Confirme linha de 3 (ferro) ou 3×3 (diamante, netherite). Confirme que só a pedra quebra e que terra e minérios ficam. Agache e confirme que quebra só 1 bloco. Cave para baixo com a de ferro e confirme que a linha de 3 fica atravessada ao seu olhar, da esquerda para a direita (norte ou sul: eixo x; leste ou oeste: eixo z).
2. Machado: ataque um mob com escudo (zumbi com escudo ou outro jogador). Confirme que o escudo fica desligado por mais tempo que com um machado comum.
3. Pá: bata em um mob. Confirme a repulsão maior. Confirme com `/attribute @s minecraft:attack_knockback get` o valor 1,0 (netherite).
4. Enxada: use em plantações maduras. Confirme que ela colhe a área e não replanta. Confirme que a fome cai um pouco.
5. Espada: confirme +3 de dano e ataque 20% mais lento.

### 10. Vitalita (Vida)

ATENÇÃO: use só o mundo de teste. Os comandos abaixo mudam o seu inventário, o seu modo de jogo e os blocos do mundo.

Achar o minério
1. Execute `/locate biome minecraft:lush_caves` e vá até o bioma. Se o comando não achar o bioma, crie um mundo novo ou explore mais longe.
2. Procure minério no teto e nas paredes das cavernas exuberantes. São 64 tentativas por chunk (Y −64 a 64), e a estimativa é cerca de 4 horas para 44 blocos.
3. Anote a hora de início. Conte quantos blocos de minério você acha por hora de exploração.
4. Se não achar minério, cave um buraco de 1 bloco e fique com os pés dentro de um bloco de pedra (ou granito, diorito, andesito). A veia só troca o bloco de destino (pedra, granito, diorito ou andesito); no ar nada acontece. Execute `/place feature tradeoff_ores:ore_vitalita ~ ~ ~`. Confirme que aparece minério. O comando `/locate` não acha veias.
5. Quebre um bloco com picareta de diamante. Confirme que cai 1 vitalita bruta. Com picareta de ferro, confirme que não cai nada.
6. Funda a vitalita bruta no forno. Confirme que sai 1 fragmento. Combine 4 fragmentos na bancada. Confirme que sai 1 lingote.

Fundir e conferir os números
1. Pegue lingotes com `/give @s tradeoff_ores:vitalita_ingot 64` e peças base no modo criativo.
2. Funda as 4 peças de armadura e as 5 ferramentas na mesa de ferraria (ferro, depois diamante, depois netherite).
3. Passe o mouse sobre cada peça. Confirme "Força da base" (50%, 80%, 100%) e que o custo fica em 100%.
4. Se a dica citar um atributo, execute `/attribute @s minecraft:<atributo> get` sem a peça e com a peça. Compare com a dica. Se não bater, anote a peça, a base, o valor da dica e o valor do comando.

Conjunto
1. Vista as 4 peças. Confirme com `/attribute @s minecraft:max_health get` que a vida máxima sobe até 28.
2. Corra por um tempo. Confirme que a fome cai mais rápido.
3. Com vida abaixo de 4 corações, confirme Regeneração I por 5 s. Confirme que a recarga é de 2 minutos.
4. Morra e renasça com a armadura vestida. Confirme que a vida não fica errada.

Ferramentas
1. Picareta: quebre minérios. Confirme que cura até meio coração, no máximo a cada 10 s.
2. Machado: corte folhas de carvalho. Confirme que caem mais maçãs. Teste com Fortuna e Toque de Seda: os extras ignoram os dois.
3. Pá: cave grama. Confirme sementes de trigo e mudas extras.
4. Enxada: ara perto de plantações novas. Confirme que elas crescem um estágio às vezes e que a fome cai. Agache e confirme que não cresce nada.
5. Enxada: ara longe de plantações. Confirme que a fome não cai.
6. Espada: bata em um mob com vida baixa. Confirme que você cura 15% do dano.

### 11. Pluminita (Salto)

ATENÇÃO: use só o mundo de teste. Os comandos abaixo mudam o seu inventário, o seu modo de jogo e os blocos do mundo.

Achar o minério
1. Execute `/locate biome minecraft:dripstone_caves` e vá até o bioma. Se o comando não achar o bioma, crie um mundo novo ou explore mais longe.
2. Procure minério nas paredes e nos blocos de espeleotema. São 52 tentativas por chunk (Y −64 a 64), e a estimativa é cerca de 4 horas para 44 blocos. Diga se achou de menos.
3. Anote a hora de início. Conte quantos blocos de minério você acha por hora de exploração.
4. Se não achar minério, cave um buraco de 1 bloco e fique com os pés dentro de um bloco de pedra ou de dripstone. A veia só troca o bloco de destino (pedra, granito, diorito, andesito ou dripstone); no ar nada acontece. Execute `/place feature tradeoff_ores:ore_pluminita ~ ~ ~`. Confirme que aparece minério. O comando `/locate` não acha veias.
5. Quebre um bloco com picareta de diamante. Confirme que cai 1 pluminita bruta. Com picareta de ferro, confirme que não cai nada.
6. Funda a pluminita bruta no forno. Confirme que sai 1 fragmento. Combine 4 fragmentos na bancada. Confirme que sai 1 lingote.

Fundir e conferir os números
1. Pegue lingotes com `/give @s tradeoff_ores:pluminita_ingot 64` e peças base no modo criativo.
2. Funda as 4 peças de armadura e as 5 ferramentas na mesa de ferraria (ferro, depois diamante, depois netherite).
3. Passe o mouse sobre cada peça. Confirme "Força da base" (50%, 80%, 100%) e que o custo fica em 100%.
4. Se a dica citar um atributo, execute `/attribute @s minecraft:<atributo> get` sem a peça e com a peça. Compare com a dica. Se não bater, anote a peça, a base, o valor da dica e o valor do comando.

Conjunto
1. Vista as 4 peças. Confirme que o pulo fica mais alto (como Salto II).
2. Caia de 8 blocos. Confirme que o dano é menor (+4 blocos sem dano e metade do dano).
3. Confirme que a armadura protege 25% menos. Compare com `/attribute @s minecraft:armor get`.
4. Pule sobre terra arada. Confirme que ela não vira terra.

Ferramentas
1. Picareta e machado: pule e cave no ar. Confirme que a lentidão some (netherite) ou diminui (ferro, diamante).
2. Pá: com Shift + clique direito, no ar ou em um bloco, confirme o lançamento (cerca de 1,25 bloco), o gasto de 2 de durabilidade e a recarga.
3. Enxada: confirme +1 bloco de alcance para arar.
4. Espada: bata durante a queda. Confirme +50% de dano. No chão, o dano cai 15%.

### 12. Zefirita (Vento)

ATENÇÃO: use só o mundo de teste. Os comandos abaixo mudam o seu inventário, o seu modo de jogo e os blocos do mundo.

Achar o minério
1. Execute `/locate biome minecraft:jagged_peaks` e vá até o bioma. Se o comando não achar o bioma, crie um mundo novo ou explore mais longe.
2. Suba acima de Y 100. São 92 tentativas por chunk (Y 100 a 256), e a estimativa é cerca de 4 horas para 44 blocos, sem contar a viagem. Os picos são um bioma raro. A Zefirita aparece em pedra e calcita dos picos (`minecraft:jagged_peaks`, `minecraft:frozen_peaks` e `minecraft:stony_peaks`).
3. Anote a hora de início. Conte quantos blocos de minério você acha por hora de exploração.
4. Se não achar minério, cave um buraco de 1 bloco e fique com os pés dentro de um bloco de pedra ou de calcita. A veia só troca o bloco de destino (pedra, granito, diorito, andesito ou calcita); no ar nada acontece. Execute `/place feature tradeoff_ores:ore_zefirita ~ ~ ~`. Confirme que aparece minério. O comando `/locate` não acha veias.
5. Quebre um bloco com picareta de diamante. Confirme que cai 1 zefirita bruta. Com picareta de ferro, confirme que não cai nada.
6. Funda a zefirita bruta no forno. Confirme que sai 1 fragmento. Combine 4 fragmentos na bancada. Confirme que sai 1 lingote.

Fundir e conferir os números
1. Pegue lingotes com `/give @s tradeoff_ores:zefirita_ingot 64` e peças base no modo criativo.
2. Funda as 4 peças de armadura e as 5 ferramentas na mesa de ferraria (ferro, depois diamante, depois netherite).
3. Passe o mouse sobre cada peça. Confirme "Força da base" (50%, 80%, 100%) e que o custo fica em 100%.
4. Se a dica citar um atributo, execute `/attribute @s minecraft:<atributo> get` sem a peça e com a peça. Compare com a dica. Se não bater, anote a peça, a base, o valor da dica e o valor do comando.

Conjunto
1. Vista as 4 peças. Confirme +30% de velocidade e −4 de vida máxima.
2. Corra por um tempo. Confirme que a fome não cai por correr. Pule enquanto corre. Confirme que o pulo ainda gasta fome.

Ferramentas
1. Picareta: confirme +1 bloco de alcance para cavar.
2. Machado: bata em um mob. Confirme a repulsão maior.
3. Pá: confirme +15% de velocidade com a pá na mão.
4. Enxada: confirme +2 blocos de alcance para arar.
5. Espada: confirme +1 bloco de alcance de ataque e −2 de dano.

### 13. Umbrita (Sombra)

ATENÇÃO: use só o mundo de teste. Os comandos abaixo mudam o seu inventário, o seu modo de jogo e os blocos do mundo.

Achar o minério
1. Execute `/locate biome minecraft:deep_dark` e vá até o bioma. Se o comando não achar o bioma, crie um mundo novo ou explore mais longe.
2. Procure minério no Deep Dark, abaixo de Y −20. São 13 tentativas por chunk (Y −64 a −20), e a estimativa é cerca de 4 horas para 44 blocos. Cuidado com o Warden.
3. Anote a hora de início. Conte quantos blocos de minério você acha por hora de exploração.
4. Se não achar minério, cave um buraco de 1 bloco e fique com os pés dentro de um bloco de deepslate ou de tufo. A veia só troca o bloco de destino (deepslate ou tufo); no ar nada acontece. Execute `/place feature tradeoff_ores:ore_umbrita ~ ~ ~`. Confirme que aparece minério. O comando `/locate` não acha veias.
5. Quebre um bloco com picareta de diamante. Confirme que cai 1 umbrita bruta. Com picareta de ferro, confirme que não cai nada.
6. Funda a umbrita bruta no forno. Confirme que sai 1 fragmento. Combine 4 fragmentos na bancada. Confirme que sai 1 lingote.

Fundir e conferir os números
1. Pegue lingotes com `/give @s tradeoff_ores:umbrita_ingot 64` e peças base no modo criativo.
2. Funda as 4 peças de armadura e as 5 ferramentas na mesa de ferraria (ferro, depois diamante, depois netherite).
3. Passe o mouse sobre cada peça. Confirme "Força da base" (50%, 80%, 100%) e que o custo fica em 100%.
4. Se a dica citar um atributo, execute `/attribute @s minecraft:<atributo> get` sem a peça e com a peça. Compare com a dica. Se não bater, anote a peça, a base, o valor da dica e o valor do comando.

Conjunto
1. Vista as 4 peças. Confirme −20% de dano corpo a corpo.
2. Chegue perto de um mob. Confirme que ele percebe você só de mais perto.
3. Ande perto de um sensor de sculk. Confirme que ele não reage aos passos, a quedas e a nado. O som ainda toca.

Ferramentas
1. Picareta e pá: quebre blocos perto de um sensor de sculk. Confirme que algumas quebras não ativam o sensor. O som de quebrar sempre toca.
2. Machado: bata em um mob. Confirme Cegueira por 1 a 2 s.
3. Enxada: plante trigo em um lugar escuro. Confirme que ele cresce com a enxada na mão por perto.
4. Espada: bata pelas costas de um mob. Confirme o dano dobrado. De frente, o dano cai 25%.

### 14. Perguntas para o dono

O dono respondeu as perguntas 1 a 4 e 6 em 2026-12-05. A pergunta 5 espera o teste final.

Respondidas:

1. Pá da Pluminita: a altura é boa. Sem mudança.
2. Picareta de ferro da Brasita: corrigido. Para cima ou para baixo, a linha de 3 fica atravessada ao olhar horizontal, da esquerda para a direita (norte ou sul: eixo x; leste ou oeste: eixo z).
3. Embalo da Celerita: continua contando os blocos extras do machado e da pá. Sem mudança.
4. Enxada da Celerita: ×3 de durabilidade por bloco fica como está. Sem mudança.
5. Raridade dos 6 minérios: a medição do Plano 3 ajustou os valores. A resposta final vem do teste do dono (pergunta aberta 1).
6. Embalo e a picareta da Brasita: corrigido. O embalo conta só o bloco principal, não os blocos extras.

Perguntas ainda abertas:

1. Raridade dos 6 minérios: a estimativa é cerca de 4 horas de mineração em galerias para 44 blocos. Depois de jogar a versão final, diga se eles ficaram raros demais ou comuns demais. Diga quantos blocos você achou por hora.
2. Golpe em área da espada: o golpe em área da espada usa o dano normal. Ele não usa o multiplicador do minério e não usa o bônus de "pelas costas". Só o alvo principal recebe o multiplicador. Isso está certo para você?

## Parte B: comandos do construtor

1. Minério, efeitos e dicas: execute `./gradlew runClient` e siga as seções 1 a 6 e 9 a 13.
2. Capturas das placas: execute `./gradlew runClientGameTest`. O teste tira 5 capturas em `build/run/clientGameTest/screenshots`.
3. Confirme nas capturas: os conjuntos fundidos mostram placas âmbar no capacete, no peito, nos ombros, nos joelhos e nas botas.
4. Confirme que o conjunto de diamante comum fica igual ao do jogo.
5. Confirme que, no conjunto com enfeite (sentry de redstone), a placa fica por cima do enfeite.
6. Confirme que, na barra de itens, as ferramentas fundidas mostram a placa pequena e a picareta comum (último espaço) fica igual ao do jogo.
7. Para o Iris, execute `./gradlew runClient -Piris`. Esse comando adiciona Iris e Sodium à execução de desenvolvimento. O Iris trava dentro do teste de cliente, por isso a conferência com shader é manual.
8. Na primeira vez, feche o jogo e ponha o pacote de shader na pasta `run/shaderpacks`. Execute o comando de novo e siga a seção 7.
9. Para medir a raridade, execute `./gradlew runGameTest -PoreSurvey -PoreSurveySeeds=<seed> -PgametestFilter="tradeoff_ores_test:ore_survey_*"`. Use uma seed por execução.
