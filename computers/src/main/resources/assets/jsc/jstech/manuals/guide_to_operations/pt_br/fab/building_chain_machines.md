---
section: fab
order: 37
icon: jsc:machine_terminal
covers_family: jsc:building_chain_machines
---
# Construindo uma máquina da cadeia

As máquinas da cadeia fazem em quantidade o que a bancada faz à mão, uma peça por vez, e também o que ela não consegue fazer. São elas que britam e fundem o minério, laminam o metal, fazem a química, cultivam o silício, fazem os chips e prensam as placas e as telas. Cada uma é um multibloco: você constrói ela bloco por bloco, num formato que é só dela.

Toda máquina é feita de quatro tipos de bloco:

- A carcaça, que é escolhida pelo tipo de trabalho. São cinco: a Carcaça de Máquina, para as máquinas mecânicas; a Carcaça Refratária, para o que esquenta; a Carcaça Revestida, para o que corrói; a Carcaça de Vácuo, para vácuo e gases; e a Carcaça de Sala Limpa, para as Estações de Litografia.
- Os blocos de trabalho, que fazem a máquina ser o que ela é, como os rolos do Britador e a teia de fios da Serra de Wafers.
- As entradas e saídas, por onde as coisas passam.
- O terminal dela, que comanda tudo: o Britador tem o Terminal do Britador, o Gravador a Plasma tem o Terminal do Gravador a Plasma, e assim por diante.

> [!DEFINE] Terminal de Máquina
> O armário de controle que vira o terminal de cada máquina. Numa crafting table, junte o Terminal de Máquina com um bloco de trabalho da máquina que você quer e sai o terminal dela. Com uma Câmara de Gravação, por exemplo, sai o Terminal do Gravador a Plasma.

## As entradas e saídas

Para saber qual é qual, olhe a abertura do bloco, que tem o formato do que passa por ela, e as luzes em volta: verde é entrada, vermelho é saída, e âmbar é uma porta para cabo.

Table: As entradas e saídas de uma máquina

| Bloco | Como é a abertura | O que passa |
| --- | --- | --- |
| Entrada de Itens, Saída de Itens | ripas escuras | itens |
| Entrada de Líquido, Saída de Líquido | uma boca azul pela metade | líquidos |
| Entrada de Gás, Saída de Gás | uma tampa cheia de furinhos | gases |
| Entrada de Energia | um anel quadrado dourado | energia |
| Porta Periférica | pinos dourados | o [cabo periférico](jsc:peripheral_cables) do computador que trabalha com a máquina, no caso das Estações de Litografia, da Injetora e da Impressora de Grande Escala |
| Porta de Dados | contatos dourados numa fenda | a rede, para uma máquina que participa dela por conta própria, como o [computador quântico](jsc:quantum_computer) |

Para ver uma imagem de cada uma, o que levar até ela e como passar um gás de uma máquina para outra, leia [](jscore:ports).

Cada máquina tem a sua quantidade de cada tipo. A energia não está nesta tabela porque todas, menos o Forno de Coque, têm uma Entrada de Energia só.

```table
source: jsc:machine_ports
caption: O que entra e o que sai de cada máquina
heads: Máquina | Itens | Líquidos | Gases
```

## Construindo

Para construir uma máquina, você deve:

1. Ver o formato dela na página da máquina, ou usar um [Projetor de Estruturas](jscore:structure_projector), que mostra o formato no lugar antes de você começar.
2. Colocar cada bloco no lugar dele, com o terminal daquela máquina no lugar do terminal, virado para o lado que vai ser a frente.
3. Esperar um instante. O terminal confere o formato em volta dele assim que é colocado, e de novo sempre que um bloco muda.
4. Levar energia até a Entrada de Energia, e o que ela processa até as outras entradas.

Quando a máquina se forma, ela passa a ser desenhada como uma coisa só: a carcaça e os blocos de trabalho viram o modelo dela, as entradas e saídas viram as portas desse modelo, e o giroflex gira enquanto ela trabalha. Dá até para ver no que ela está trabalhando, porque ela aparece com as cores do que entra e do que sai.

## Usando

Clique no terminal, ou em qualquer bloco que virou parte da máquina, para abrir a janela dela, com os slots, os tanques e a energia guardada. Você pode colocar as coisas nos slots à mão. Agora, para ela trabalhar sem ninguém por perto, leve as coisas até as entradas e tire o que sai pelas saídas com o que você preferir:

- Itens: funil, cano, os barramentos da rede ou uma [Interface de Crafting](jsc:crafting_interfaces), que faz a máquina trabalhar para o autocrafting da rede.
- Líquidos e gases: os canos do J's Core ([](jscore:basic_pipes)) ou os de outro mod. A máquina empurra sozinha para o cano o que ela faz.
- Líquido à mão: um balde cheio usado na Entrada de Líquido despeja ali dentro, e um balde vazio usado nela tira de volta um líquido que você colocou por engano.

A {{table}} explica o que a telinha da janela diz.

Table: O que a telinha da máquina diz

| Telinha | O que quer dizer |
| --- | --- |
| TRABALHA | Ela está trabalhando. |
| SEM INSUMO | Ela está esperando: o que está nas entradas não dá nenhuma receita que ela conheça, ou falta quantidade. |
| SAÍDA CHEIA | Não cabe mais nada nas saídas. |
| SEM ENERGIA | Não está chegando energia. |
| INCOMPL | O formato não está completo. |
| DESLIGADA | O interruptor dela está desligado. |
| REDSTONE | A configuração de redstone dela está segurando ela. |

Todas as máquinas, menos o Forno de Coque, puxam energia pela Entrada de Energia, e só enquanto trabalham. O Forno de Coque queima parte do próprio carvão, como um de verdade. A página de cada máquina diz o consumo em watts, e 20 W são 1 FE por tick, então os 2.000 W do Britador são 100 FE por tick. Um Cabo de Cobre Isolado aguenta 10.000 W ([](jscore:insulated_copper_cable)). Se o dono do mundo ligou a J's Energy, a linha tem que ser de baixa tensão, porque uma mais alta queima a máquina ([](jscore:fe_converters)). E num servidor de Minecraft que deixa os computadores funcionarem sem energia, as máquinas também funcionam de graça.

Na aba Melhorias da janela ficam as [melhorias](jscore:upgrades) da máquina. Cabem duas numa máquina Vintage, ou numa que serve para todas as eras, três numa Legacy ou Transition, e quatro da Standard em diante. A Pré-Montadora, a Pré-Instaladora e a Impressora de Grande Escala não aceitam nenhuma.

## Fazendo os blocos

Quase todos os blocos saem de uma crafting table, com lingotes, chapas e vidro: as carcaças, as entradas e saídas, os blocos de trabalho mecânicos e o terminal. Já os eletrônicos, como um laser, uma cabeça de inserção ou a Porta Periférica, você monta numa Bancada de Eletrônica. As carcaças saem sempre de quatro em quatro.

A {{table}} mostra as cinco carcaças.

Table: As cinco carcaças

| Carcaça | Para | Feita de |
| --- | --- | --- |
| Carcaça de Máquina | máquinas mecânicas | lingotes de ferro e de zinco |
| Carcaça Refratária | calor | tijolos e lingotes de ferro |
| Carcaça Revestida | o que corrói | vidro e lingotes de ferro |
| Carcaça de Vácuo | vácuo e gases | lingotes de cobre e chapas de aço inox |
| Carcaça de Sala Limpa | as Estações de Litografia | chapas de alumínio e fibra de vidro |

![O Terminal de Máquina](item:jsc:machine_terminal)

O Terminal de Máquina é feito na Bancada de Eletrônica Vintage ([](jsc:electronics_workbench)). Os blocos de trabalho e o terminal de cada máquina têm receitas próprias, que o visualizador de receitas mostra ao lado dela.

## Sua primeira máquina, o Britador

O Britador só pede o que uma fornalha e a bancada Vintage já fazem. O zinco e o manganês brutos viram lingote na fornalha comum do jogo ([](jsc:ore_and_metal_machines)). Com eles na mão, você deve:

1. Fazer um Terminal de Máquina e um Motor Elétrico na bancada Vintage.
2. Craftar as Carcaças de Máquina, uma Entrada de Energia, uma Entrada de Itens e uma Saída de Itens numa crafting table.
3. Craftar o Acionamento do Britador com uma Carcaça de Máquina, um Motor Elétrico e blocos de ferro, e o Rolo do Britador com uma Carcaça de Máquina, lingotes de ferro e lingotes de manganês.
4. Juntar o Terminal de Máquina com um Acionamento do Britador, que dá o Terminal do Britador.
5. Construir o formato abaixo, com o Terminal do Britador no lugar do terminal, e levar energia até a Entrada de Energia.
6. Abrir a janela e colocar ferro bruto no slot. A telinha diz TRABALHA, e 8 segundos depois saem 2 Minérios Britados de Ferro.

```multiblock
id: jsc:chain/crusher
caption: O Britador, montado
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:machine_casing
```

```recipes
type: minecraft:crafting
making: jsc:crusher_drive
```

```recipes
type: minecraft:crafting
making: jsc:crusher_roll
```

```recipes
type: minecraft:crafting
making: jsc:power_entry
```

```recipes
type: minecraft:crafting
making: jsc:item_inlet
```

```recipes
type: minecraft:crafting
making: jsc:crusher_terminal
```

## E depois do Britador?

A ordem é livre, desde que você tenha os blocos. A {{table}} mostra uma que funciona, porque cada máquina só pede o que a fornalha, a bancada Vintage e as anteriores já fazem.

Table: As máquinas depois do Britador

| Máquina | O que ela dá a você | O que os blocos dela pedem |
| --- | --- | --- |
| Forno de Coque | coque, que o aço leva, e alcatrão de hulha | tijolos e ferro |
| Forno de Indução | aço, aço inox e os metais que a fornalha não derrete | cobre, estanho e tijolos |
| Laminador, Trefiladora | chapas e folhas; hastes e fios | níquel no primeiro, diamantes na segunda |
| Moedor | os pós | ferro |
| Célula Eletrolítica, Reator Químico | a química, e o alumínio | chumbo, cobre e vidro |

Com essas de pé, o resto da cadeia é construído com o que elas fazem ([](jsc:ore_and_metal_machines), [](jsc:chemistry_machines)).

## Se algo der errado

> [!PROBLEM] A telinha da máquina diz INCOMPL.
> Falta um bloco, ou um está fora do lugar, ou tem outro bloco onde deveria estar o dela. Compare com o que o Projetor de Estruturas mostra, sempre a partir da frente da máquina. Um formato construído ao contrário, como num espelho, também não se forma.

> [!PROBLEM] A máquina está formada, mas não faz nada.
> Leia a telinha: a tabela da seção sobre o uso diz o que cada palavra quer dizer. Ou não está chegando energia, ou o que está nas entradas não dá nenhuma receita dela, ou as saídas estão cheias.

> [!PROBLEM] Embaixo do estado, a máquina diz "Energia na TRASEIRA: não há porta ali. Use a porta da PARTE DE CIMA."
> Um cabo, um cano ou outra máquina está encostado num lado em que o modelo não tem porta desenhada, e só dá para ligar onde existe uma. Leve a linha até o lado que a mensagem diz. O aviso some assim que você fizer isso.

> [!PROBLEM] A máquina trabalha, só que devagar.
> Ela gasta mais do que a linha traz. Passe uma segunda linha até ela, ou ligue menos máquinas na mesma.

> [!PROBLEM] Quebrei um bloco e a máquina se desfez.
> Todos os blocos seguram o formato. Coloque o bloco de volta e o terminal forma a máquina de novo. E se você quebrar o terminal, ele volta para a sua mão como o terminal daquela mesma máquina.

> [!SEE] jsc:ore_and_metal_machines, jsc:lithography_stations
