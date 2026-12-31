---
section: racks
order: 60
icon: jsc:cooling_tower_fan
covers: [jsc:cooling_tower_basin, jsc:cooling_tower_louvre, jsc:cooling_tower_fill, jsc:cooling_tower_fan, jsc:cooling_tower_terminal, jsc:chiller_evaporator, jsc:chiller_condenser, jsc:chiller_compressor, jsc:chiller_terminal, jsc:cdu, jsc:dry_cooler_coil, jsc:dry_cooler_fan, jsc:dry_cooler_header, jsc:dry_cooler_terminal]
---
# Resfriamento líquido

Quando um Rack de Supercomputador ou um Rack de IA esquenta mais do que o ar dá conta, você esfria ele com água. É **água** comum mesmo, que você coloca com um **balde**: use um balde de água no CDU, em qualquer bloco dele, e ela vira a Água Fria do circuito. Não existe nenhum líquido especial para craftar.

São duas águas dando a volta pelos canos: a **Água Fria**, que vai até o rack, e a **Água Quente**, que volta dele. Cada milibalde por segundo leva um quilowatt de calor embora. E a água não é gasta, então você só enche um circuito uma vez.

> [!DEFINE] Circuito
> Um anel de canos por onde a mesma água fica dando a volta: sai fria, volta quente e é resfriada de novo.

> [!DEFINE] CDU
> A unidade de distribuição de refrigerante. As bombas dela fazem a água passar pelos racks, e o trocador de placas passa o calor deles para um segundo circuito, o da instalação, que joga o calor para fora.

## Quando um rack precisa disso

Só com o ar, um Rack de Supercomputador se livra de 1.000 W, mais o que uma Unidade de Refrigeração ou um Painel de Ventilação somar ([](jsc:rack_cooling_and_heat)). Então some os watts das peças que estão nos nós dele. Um nó com um processador e um Integra Phi 5100 faz uns 340 W na carga máxima: com dois desses o ar basta, já com três ou quatro o rack fica lento sem água. E com placas de vídeo grandes, um nó só já passa disso.

Com a Água Fria chegando, o rack tira até **8.000 W a mais**, e o Rack de IA também. Já o Rack de Servidores não aceita água, ele é resfriado só pelo ar ([](jsc:rack_equipment)).

> [!NOTE]
> O CDU desta página é um bloco do tamanho de um rack. A CDU de Rack é outra coisa: é uma unidade que você monta dentro de um Rack de IA, para que a água dele leve o dobro do calor ([](jsc:ai_racks)). Ela não traz água sozinha, então esse rack precisa do CDU desta página também.

## O que você vai precisar para um rack

A {{table}} é a lista completa. O CDU e os blocos do Dry Cooler são craftados na crafting table, e as receitas deles estão no fim desta página.

Table: A menor montagem, para um rack

| O quê | Quantos | Para que serve |
| --- | --- | --- |
| CDU | 1 | As bombas dele fazem a água dar a volta. Um dá conta de até oito racks. |
| Dry Cooler | 1 | Esfria a água com o ar de fora. Você monta ele com doze blocos. |
| Cano de Cobre | O bastante para o caminho | Leva a água ([](jscore:basic_pipes)). |
| Corante | Quatro cores | Mantém os quatro canos separados: vai um corante em cada bloco de cano. |
| Balde de água | 2 | Enche os dois circuitos, um balde em cada. |
| Energia, em baixa tensão ou FE | Até 1,5 kW para o CDU e 3 kW para o Dry Cooler | Move as bombas e os ventiladores ([](jscore:insulated_copper_cable)). |

![CDU](item:jsc:cdu)

As quatro portas do CDU ficam no teto dele, e o cano chega em cada uma por cima ({{table}}). O par da esquerda é dos racks e o da direita é da instalação, que aqui é o Dry Cooler.

O rack tem duas portas, também no teto: a Água Fria entra atrás, à direita, e a Água Quente sai na frente, à esquerda. Nesta página, esquerda e direita são sempre as suas, olhando para a frente da máquina.

Table: O teto do CDU, visto de cima, com a frente dele virada para você

| Fileira | Esquerda | Direita |
| --- | --- | --- |
| De trás | Dos racks: a Água Quente entra | Para a instalação: a Água Quente sai |
| Da frente | Para os racks: a Água Fria sai | Da instalação: a Água Fria entra |

## Montando, passo a passo

1. Coloque o **CDU** perto do rack, virado para o mesmo lado que ele. Qualquer lugar serve, mas o mais fácil é este: o rack à esquerda do CDU, com dois blocos de distância entre eles, e um bloco mais perto de você do que o CDU.
2. Monte o **Dry Cooler** onde tiver espaço, bloco a bloco, como mostra a {{table}}. Quando você colocar o último, eles se juntam numa máquina só.
3. Leve energia ao CDU, por trás do bloco de baixo à esquerda, e ao Dry Cooler, na Entrada de Energia dele, que fica embaixo do terminal.
4. Passe o cano frio dos racks, de cima da porta da frente à esquerda do CDU até em cima da porta de trás à direita do rack. No lugar mais fácil, são quatro canos em linha reta.
5. Passe o cano quente dos racks, de cima da porta da frente à esquerda do rack até em cima da porta de trás à esquerda do CDU. No lugar mais fácil, são sete canos: um em cima da porta, mais dois para trás e quatro de lado, até o CDU.
6. Passe os dois canos da instalação. Um vai de cima da porta de trás à direita do CDU até a Entrada de Líquido do Dry Cooler, e o outro volta da Saída de Líquido do Dry Cooler até em cima da porta da frente à direita do CDU.
7. **Pinte os quatro canos, cada um de uma cor só dele.** Use um corante em cada bloco de cano que encosta em outro dos quatro. As portas do CDU ficam coladas uma na outra, e um cano sem cor se liga a qualquer cano do lado, seja qual for a cor dele, então os quatro virariam um só.
8. Use um balde de água no CDU, duas vezes. O primeiro enche o circuito dos racks, e o segundo o da instalação. A linha em cima da sua hotbar diz qual circuito recebeu a água e quanto tem em cada um, como em "Posto no circuito dos racks. Racks: 1000 mB, instalação: 0 mB".

Table: O Dry Cooler, bloco a bloco, com a frente dele virada para você

| Camada e fileira | Esquerda | Meio | Direita |
| --- | --- | --- | --- |
| Embaixo, na frente | Saída de Líquido (Água Fria) | Serpentina do Dry Cooler | Entrada de Energia |
| Embaixo, atrás | Entrada de Líquido (Água Quente) | Serpentina do Dry Cooler | Serpentina do Dry Cooler |
| Em cima, na frente | Coletor do Dry Cooler | Ventilador do Dry Cooler | Terminal do Dry Cooler |
| Em cima, atrás | Coletor do Dry Cooler | Ventilador do Dry Cooler | Ventilador do Dry Cooler |

Deu certo quando a janela do CDU diz "Em repouso: os racks não mandam água quente de volta". Isso quer dizer que por enquanto o ar basta para o rack, então a água fica esperando. Dê trabalho aos nós ([](jsc:slurry)): quando o rack fizer mais calor do que o ar tira, o CDU passa a dizer quanto está movendo, como em "4 mB/s, 4 kW", e uma **gota** azul aparece na janela do rack.

Para cada rack que você somar ao mesmo CDU, até oito, ligue as duas portas dele nos mesmos dois canos e coloque mais um balde.

> [!NOTE]
> Depois dos dois primeiros, cada balde vai para o circuito que tiver menos água no CDU, que guarda até quatro baldes de cada. No criativo o balde continua cheio. Quando não cabe um balde inteiro, ele fica como está e a linha avisa.

## Onde o balde de água funciona

A {{table}} mostra o que aceita um balde de água. Um cano de água comum funciona nos mesmos lugares, na porta COLD.

Table: O que um balde de água enche

| Onde você usa | O que ele enche |
| --- | --- |
| CDU, em qualquer bloco | O circuito dos racks primeiro, depois o da instalação |
| Rack de Supercomputador ou Rack de IA, em qualquer bloco | A entrada COLD do próprio rack, no teto, atrás à direita, onde cabe um balde |
| Tanque de Imersão, em qualquer bloco | A água fria dele, e não o fluido onde os servidores ficam ([](jsc:immersion_tank)) |
| Módulo de Refrigeração de um Mainframe, em qualquer bloco | A entrada COLD dele ([](jsc:mainframe_modules)) |
| Computador quântico, na Entrada de Líquido | A água fria que leva o calor dele ([](jsc:quantum_computer)) |
| Chiller, na Entrada de Líquido COLD | O circuito da torre |
| Torre de Resfriamento, na Entrada de Líquido FILL | A água que ela evapora |

## A instalação completa

O Dry Cooler esfria só o quanto o ar em volta dele deixa: num bioma frio, todos os 100 mB por segundo dele, a 17 °C uma metade, e no deserto ou no Nether um décimo. Então, para uma sala cheia de racks ou para um lugar quente, troque ele por um Chiller e uma Torre de Resfriamento, que funcionam em qualquer clima, com um terceiro circuito entre os dois. A {{table}} diz para onde vai cada cano.

Table: As portas do Chiller e da Torre de Resfriamento, com a frente virada para você

| Porta | Onde fica | Onde ela liga |
| --- | --- | --- |
| Chiller, saída COLD | Ponta esquerda, embaixo, na frente | Na porta da frente à direita do CDU |
| Chiller, entrada HOT | Ponta esquerda, embaixo, atrás | Na porta de trás à direita do CDU |
| Chiller, entrada COLD | Ponta esquerda, em cima, na frente | Na saída COLD da torre |
| Chiller, saída HOT | Ponta esquerda, em cima, atrás | Na entrada HOT da torre |
| Chiller, Entrada de Energia | Ponta direita, embaixo do terminal | Na energia |
| Torre de Resfriamento, entrada HOT | Lado esquerdo, terceira camada, na frente | Na saída HOT do Chiller |
| Torre de Resfriamento, entrada FILL | Lado esquerdo, terceira camada, atrás | Em água comum |
| Torre de Resfriamento, saída COLD | Lado direito, terceira camada, no meio | Na entrada COLD do Chiller |
| Torre de Resfriamento, Entrada de Energia | Atrás, terceira camada, no meio | Na energia |

1. Monte um **Chiller** e uma **Torre de Resfriamento**, e coloque um **CDU** para cada oito racks. Leve energia a cada um.
2. Ligue o **circuito dos racks** como você faria com um rack só: da porta da frente à esquerda do CDU até a porta de trás à direita no teto de cada rack, e da porta da frente à esquerda no teto de cada rack de volta à porta de trás à esquerda do CDU.
3. Ligue o **circuito da instalação** entre o CDU e as duas portas de baixo do Chiller.
4. Ligue o **circuito da torre** entre as duas portas de cima do Chiller e a torre.
5. Leve **água** comum até a entrada FILL da torre, e não deixe ela faltar: a torre evapora um milibalde a cada dez que resfria.
6. Pinte os canos onde dois deles se encostam, como no caso de um rack só.
7. Encha os circuitos: no CDU, um balde para cada rack e dois para a instalação, e mais dois na entrada COLD do Chiller.

A {{table}} mostra o que cada máquina faz na carga máxima.

Table: O que cada máquina faz na carga máxima

| Máquina | Quanto resfria | O que gasta |
| --- | --- | --- |
| Rack de Supercomputador ou Rack de IA | até 8 mB/s, +8.000 W no orçamento dele | água fria |
| Rack de IA com uma CDU de Rack | até 16 mB/s, +16.000 W no orçamento dele | água fria |
| CDU | até 64 mB/s, oito racks | até 1,5 kW, e 64 mB/s da água fria da instalação |
| Chiller | até 120 mB/s, 120 kW | 30 kW, e 150 mB/s da água fria da torre |
| Torre de Resfriamento | até 200 mB/s, 200 kW | até 2 kW, e 20 mB/s de água comum |
| Dry Cooler | até 100 mB/s, 100 kW, até onde o ar deixa | até 3 kW, e nenhuma água |

O Dry Cooler também serve para um Tanque de Imersão ([](jsc:immersion_tank)) ou para o Módulo de Refrigeração de um Mainframe ([](jsc:mainframe_modules)), e nesses casos sem CDU no meio.

## O que as janelas dizem

Clique no CDU com a mão vazia para abrir a janela dele, com os tanques e a energia que ele tem guardada. Ele diz numa linha, na tela dele e quando você passa o mouse nas lâmpadas, o que está esperando ou o que está movendo. Passe o mouse num dos quatro visores para ler de que porta ele é e quanto tem ali.

A janela do rack mostra uma **gota** antes do estado enquanto a água o resfria: azul quando ele recebe tudo o que pede, âmbar quando falta água. E um rack mais quente do que o ar dá conta, sem receber água nenhuma, diz **SEM ÁGUA**. Passe o mouse na gota para ver quantos watts a água leva, a vazão e por onde a água entra.

O CDU e os racks listam as portas na dica do item deles. Com o Jade instalado, basta olhar para uma porta do CDU, de um rack ou de um Módulo de Refrigeração para saber qual ela é.

## As formas das máquinas

O Chiller, a Torre de Resfriamento e o Dry Cooler são máquinas da cadeia: você monta cada uma bloco a bloco, com o terminal dela no lugar do terminal, como explica [Montando uma máquina da cadeia](jsc:building_chain_machines). Um Projetor de Estruturas mostra a forma delas no próprio mundo ([](jscore:structure_projector)).

```multiblock
id: jsc:chain/dry_cooler
caption: O Dry Cooler, montado
height: 130
```

```multiblock
id: jsc:chain/chiller
caption: O Chiller, montado
height: 130
```

```multiblock
id: jsc:chain/cooling_tower
caption: A Torre de Resfriamento, montada
height: 160
```

A {{table}} mostra os blocos de cada máquina.

Table: Os blocos de cada máquina

| Máquina | Tamanho | Blocos |
| --- | --- | --- |
| Chiller | 3 de largura, 2 de profundidade, 2 de altura | 3 Carcaças de Máquina, um Evaporador do Chiller, um Condensador do Chiller, um Compressor do Chiller, 2 Entradas de Líquido, 2 Saídas de Líquido, uma Entrada de Energia e o Terminal do Chiller |
| Torre de Resfriamento | 3 de largura, 3 de profundidade, 4 de altura | 19 Carcaças de Máquina, uma Bacia da Torre de Resfriamento, 8 Venezianas da Torre de Resfriamento, 2 Enchimentos da Torre de Resfriamento, um Ventilador da Torre de Resfriamento, 2 Entradas de Líquido, uma Saída de Líquido, uma Entrada de Energia e o Terminal da Torre de Resfriamento |
| Dry Cooler | 3 de largura, 2 de profundidade, 2 de altura | 3 Serpentinas do Dry Cooler, 3 Ventoinhas do Dry Cooler, 2 Coletores do Dry Cooler, uma Entrada de Líquido, uma Saída de Líquido, uma Entrada de Energia e o Terminal do Dry Cooler |

O terminal do Chiller fica na ponta direita, no alto da frente, em cima da Entrada de Energia. Já a Torre de Resfriamento tem quatro camadas: embaixo, um anel de carcaças em volta da bacia; depois, um anel de venezianas em volta de um enchimento; na terceira, o terminal no meio da frente e as entradas e saídas em volta de um segundo enchimento; e em cima de tudo, um anel de carcaças em volta do ventilador.

O CDU é colocado inteiro, como um rack ([](jsc:server_racks)): o bloco que você coloca vira o canto de baixo da frente dele, à sua direita, com a frente virada para você, e dali ele ocupa dois blocos de largura, três de altura e dois de profundidade.

## Como fazer

O CDU e todos os blocos do Dry Cooler são craftados na crafting table. A Carcaça de Máquina e a Entrada de Energia são do kit que todas essas máquinas usam ([](jsc:building_chain_machines)). O Motor Elétrico e o Terminal de Máquina vêm da bancada da era Vintage ([](jsc:electronics_workbench)), e o aço e o alumínio vêm das máquinas que trabalham os metais ([](jsc:ore_and_metal_machines)). Os blocos próprios do Chiller e da Torre de Resfriamento também saem da crafting table: procure cada um num visualizador de receitas.

```recipes
type: minecraft:crafting
making: jsc:cdu
```

```recipes
type: minecraft:crafting
making: jsc:dry_cooler_coil
```

```recipes
type: minecraft:crafting
making: jsc:dry_cooler_fan
```

```recipes
type: minecraft:crafting
making: jsc:dry_cooler_header
```

```recipes
type: minecraft:crafting
making: jsc:dry_cooler_terminal
```

```recipes
type: minecraft:crafting
making: jsc:liquid_inlet
```

```recipes
type: minecraft:crafting
making: jsc:liquid_outlet
```

## Se algo der errado

> [!PROBLEM] O CDU diz "Sem energia: leve-a até embaixo, atrás à esquerda".
> Falta o cabo, ou ele encosta em outro bloco. Leve um cabo de baixa tensão até a parte de trás do bloco de baixo à esquerda.

> [!PROBLEM] O CDU diz "Sem água no circuito dos racks: use um balde de água".
> O circuito está vazio. Use um balde de água no CDU: o primeiro vai para os racks.

> [!PROBLEM] O CDU diz "Sem água fria da instalação: ligue um cano ou use um balde de água".
> O circuito da instalação está vazio, ou a água dele não volta fria. Use mais um balde no CDU. Se a linha aparecer de novo, veja se o Dry Cooler ou o Chiller está formado e com energia, e se a saída dele chega à porta da frente à direita do CDU.

> [!PROBLEM] O CDU diz "Em repouso: os racks não mandam água quente de volta".
> Enquanto os racks estão frios, isso é normal: o ar está bastando. Mas se a gota de um rack estiver âmbar, a água dele não está chegando ou não está voltando. Confira o cano que vai até o teto dele, atrás à direita, e o que sai do teto, na frente à esquerda, até a porta de trás à esquerda do CDU.

> [!PROBLEM] O CDU diz "Uma saída está cheia: ligue o cano dela".
> A água não tem para onde ir. Veja se a porta de trás à direita chega ao Dry Cooler ou ao Chiller, se essa máquina está trabalhando, e se a porta da frente à esquerda chega aos racks.

> [!PROBLEM] O rack diz SEM ÁGUA, ou a gota dele está âmbar.
> Ele recebe menos água fria do que precisa. Use um balde de água nele e depois veja o que o CDU diz: ou falta água no circuito, ou falta um dos canos.

> [!PROBLEM] As águas se misturam, ou dão a volta para o lado errado.
> Dois canos do CDU se encostam e se ligaram. Pinte cada um de uma cor só dele onde eles se encostam, os dois, ou deixe as pontas que se encostam em Desligada com uma Chave Inglesa Básica ([](jscore:basic_wrench)).

> [!PROBLEM] Está tudo funcionando, e mesmo assim o rack continua quente.
> O Dry Cooler está num lugar quente e esfria pouco, ou o rack faz mais calor do que a água dele leva. Monte um segundo Dry Cooler nos mesmos dois canos, ou um Chiller e uma Torre de Resfriamento no lugar dele.

> [!PROBLEM] O Chiller está parado com água quente dentro.
> Sem a água fria da torre para levar o calor embora, ele não resfria nada. Confira o circuito da torre e a água da entrada FILL.

> [!PROBLEM] O cano não se liga a um Rack de Servidores.
> O Rack de Servidores é resfriado só pelo ar. Use Unidades de Refrigeração e Painéis de Ventilação nele ([](jsc:rack_equipment)).

> [!PROBLEM] O Chiller, a Torre de Resfriamento ou o Dry Cooler não se forma.
> Falta um bloco, ou algum está fora do lugar. Confira com a {{table:-1}} ou com um Projetor de Estruturas, com o terminal no lugar dele ([](jsc:building_chain_machines)).

> [!SEE] jsc:rack_cooling_and_heat, jsc:supercomputers, jsc:immersion_tank, jsc:mainframe_modules
