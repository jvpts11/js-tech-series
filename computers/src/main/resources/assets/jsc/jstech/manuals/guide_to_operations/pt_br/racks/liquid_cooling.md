---
section: racks
order: 60
icon: jsc:cooling_tower_fan
covers: [jsc:cooling_tower_basin, jsc:cooling_tower_louvre, jsc:cooling_tower_fill, jsc:cooling_tower_fan, jsc:cooling_tower_terminal, jsc:chiller_evaporator, jsc:chiller_condenser, jsc:chiller_compressor, jsc:chiller_terminal, jsc:cdu, jsc:dry_cooler_coil, jsc:dry_cooler_fan, jsc:dry_cooler_header, jsc:dry_cooler_terminal]
---
# Resfriamento líquido

Um Rack de Supercomputador que esquenta mais do que o ar consegue tirar é resfriado com água. Dois líquidos circulam pelos canos: **Água Fria**, indo para o que ela resfria, e **Água Quente**, voltando. Um milibalde por segundo leva um quilowatt.

> [!DEFINE] Circuito
> Um anel de cano por onde a mesma água dá a volta: sai fria, volta quente, é resfriada de novo.

Um rack tira 1.000 W pelo ar, mais as suas Unidades de Refrigeração e Painéis de Ventilação. Com água fria chegando nele, ele tira até **8.000 W a mais**, e um rack cheio de Nós de Supercomputador roda na velocidade máxima.

1. Monte um **Chiller** e uma **Torre de Resfriamento** com o kit da cadeia e as peças de cada um, como a página de cada máquina num visualizador de receitas mostra, e coloque um **CDU** ao lado dos racks. Alimente cada um com energia: o Chiller e a torre pelas suas Entradas de Energia, o CDU embaixo, atrás à esquerda.
2. Ligue o **circuito dos racks**: a saída COLD do CDU, no teto na frente à esquerda olhando a frente dele, até a entrada no topo de cada rack (o bloco de cima atrás à direita), e a saída de cada rack (o bloco de cima na frente à esquerda) de volta à entrada HOT do CDU, atrás à esquerda no teto. Um CDU alimenta até oito racks.
3. Ligue o **circuito do CDU**: a saída COLD na ponta da caixa de água do Chiller até a entrada COLD do CDU, na frente à direita do teto, e a saída HOT do CDU, atrás à direita, de volta à entrada HOT do Chiller.
4. Ligue o **circuito da torre**: a saída HOT na parte de trás da caixa de água do Chiller até a entrada HOT da torre, do lado esquerdo dela; a saída COLD da torre, do lado direito, de volta à entrada COLD na frente da caixa de água do Chiller.
5. Ligue **água** comum na entrada FILL da torre: ela evapora um milibalde para cada dez que resfria.
6. Para encher os circuitos no começo, ligue água comum em qualquer entrada COLD: ela conta como Água Fria.

A {{table}} mostra o que cada máquina faz na carga máxima.

Table: O que cada máquina faz na carga máxima

| Máquina | Resfria | Gasta |
| --- | --- | --- |
| Rack de Supercomputador | até 8 mB/s, +8.000 W no orçamento | água fria |
| CDU | até 64 mB/s, oito racks | até 1,5 kW, e 64 mB/s da água fria do Chiller |
| Chiller | até 120 mB/s, 120 kW | 30 kW, e 150 mB/s da água fria da torre |
| Torre de Resfriamento | até 200 mB/s, 200 kW | até 2 kW, e 20 mB/s de água comum |
| Dry Cooler | até 100 mB/s, 100 kW, até onde o ar deixa | até 3 kW, e nenhuma água |

O **Dry Cooler** esfria a água quente só com ar, como muitas vezes se esfria a água de um tanque de imersão ou de um Módulo de Refrigeração ([](jsc:immersion_tank)): a Água Quente entra e a Água Fria sai. Ele esfria tanto quanto o ar em volta deixa: todos os seus 100 mB por segundo num bioma frio, cerca de metade a 17 °C, e um décimo num deserto ou no Nether.

A janela do rack mostra uma **gota** antes do estado enquanto a água o resfria: azul quando ele recebe tudo o que pede, âmbar quando falta água. Passe o mouse sobre a gota para ver os watts que a água leva e a vazão.

## As formas das máquinas

O Chiller, a Torre de Resfriamento e o Dry Cooler são máquinas da cadeia: você monta cada uma bloco a bloco, com o terminal no lugar do terminal, como [Montando uma máquina da cadeia](jsc:building_chain_machines) explica, e um Projetor de Estruturas mostra as formas delas para você ([](jscore:structure_projector)).

A {{table}} mostra os blocos de cada máquina.

Table: Os blocos de cada máquina

| Máquina | Tamanho | Blocos |
| --- | --- | --- |
| Chiller | 3 de largura, 2 de profundidade, 2 de altura | 3 Carcaças de Máquina, um Evaporador do Chiller, um Condensador do Chiller, um Compressor do Chiller, 2 Entradas de Líquido, 2 Saídas de Líquido, uma Entrada de Energia e o Terminal do Chiller |
| Torre de Resfriamento | 3 de largura, 3 de profundidade, 4 de altura | 19 Carcaças de Máquina, uma Bacia da Torre de Resfriamento, 8 Venezianas da Torre de Resfriamento, 2 Enchimentos da Torre de Resfriamento, um Ventilador da Torre de Resfriamento, 2 Entradas de Líquido, uma Saída de Líquido, uma Entrada de Energia e o Terminal da Torre de Resfriamento |
| Dry Cooler | 3 de largura, 2 de profundidade, 2 de altura | 3 Serpentinas do Dry Cooler, 3 Ventiladores do Dry Cooler, 2 Coletores do Dry Cooler, uma Entrada de Líquido, uma Saída de Líquido, uma Entrada de Energia e o Terminal do Dry Cooler |

O terminal do Chiller fica numa ponta do alto da frente dele, sobre a Entrada de Energia. A Torre de Resfriamento se ergue em quatro camadas: embaixo, um anel de carcaça em volta da bacia; acima, um anel de venezianas em volta de um enchimento; depois, a camada com o terminal no meio da frente e as entradas e saídas em volta de um segundo enchimento; e em cima, um anel de carcaça em volta do ventilador.

O CDU é colocado inteiro, como um rack ([](jsc:server_racks)): o bloco que você coloca vira o canto de baixo da frente dele, à sua direita, com a frente virada para você, e ele cresce com dois blocos de largura, três de altura e dois de profundidade. Clique nele para abrir a janela dele, com os tanques e a energia que ele guarda.

## Se algo der errado

> [!PROBLEM] A gota está âmbar.
> O rack recebe menos água fria do que precisa. Veja se o CDU e o Chiller estão ligados e com energia, se a torre tem água na entrada FILL e se a saída do rack consegue escoar: uma saída cheia também para a água.

> [!PROBLEM] O Chiller está parado com água quente dentro.
> Ele não resfria nada sem a água fria da torre para levar o calor embora. Confira o circuito da torre e a água da FILL.

> [!PROBLEM] Um cano não se liga a um Rack de Servidores.
> Só um Rack de Supercomputador é resfriado com água. Resfrie um Rack de Servidores com Unidades de Refrigeração e Painéis de Ventilação ([](jsc:rack_equipment)).

> [!PROBLEM] O Chiller ou a Torre de Resfriamento não se forma.
> Falta um bloco ou um bloco está fora do lugar. Confira com a {{table:-1}}, ou com um Projetor de Estruturas, com o terminal no lugar dele ([](jsc:building_chain_machines)).

> [!SEE] jsc:rack_cooling_and_heat, jsc:server_racks
