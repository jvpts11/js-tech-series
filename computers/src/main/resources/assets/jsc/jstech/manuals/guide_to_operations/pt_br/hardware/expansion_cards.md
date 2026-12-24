---
section: hardware
order: 29
icon: jsc:furnace_card
covers_family: jsc:expansion_cards
---
# Placas de expansão

Além da placa de vídeo e da de som, os slots de expansão aceitam placas que ensinam um trabalho novo ao computador: craftar, falar por fibra óptica, cuidar dos seus racks, manter os chunks carregados. Cada placa entra num slot da própria família de barramento ([família de barramento](jsc:build_refusals)), e você monta todas elas na Bancada de Eletrônica da era delas ([](jsc:electronics_workbench)).

Algumas só servem num tipo de computador. A {{table}} mostra onde vai cada uma.

Table: Onde vai cada placa

| Placa | Vai em | Leia mais |
| --- | --- | --- |
| Placa do Workshop | Um Computador Pessoal | [](jsc:workshop) |
| Modem | Um Computador Pessoal | [](jsc:dial_up) |
| Placa Wi-Fi | Um Computador Pessoal, de Crafting ou de Gerenciamento de Cluster | [](jsc:wireless) |
| Placa de Crafting | Um Computador de Crafting, o único que usa ela | [](jsc:crafting_cards) |
| Placa de Interface de Cluster | Um Computador de Gerenciamento de Cluster | [](jsc:cluster_management_computers) |
| Placa de Interface WAN | Um Computador Gateway WAN | [](jsc:wan_gateways) |
| Placa de Rede Óptica | Um Mainframe, um Computador Gateway WAN ou um Computador de Gerenciamento de Cluster | [](jsc:data_cables) |
| Placa de armazenamento | Um servidor | [](jsc:raid_arrays) |
| Coprocessador Integra Phi | Um nó de supercomputador | [](jsc:supercomputers) |
| Placa de processador neural | Um Servidor de IA, ou um computador com slot x16 | [](jsc:ai_racks) |
| Placa de Ancoragem de Rede | Qualquer computador, menos um servidor | Esta página |

## Os slots e as larguras deles

Um slot PCI Express tem uma largura, que é o comprimento do conector: x1, x4, x8 ou x16. Uma placa entra num slot da largura dela ou num mais largo, nunca num mais estreito. As de vídeo são x16; as controladoras RAID, as de Interface de Cluster e as WAN são x8; o cache de leitura é x4, e as de rede também, da Transition em diante; quase todas as outras são x1. A tela de montagem desenha cada slot no tamanho certo, com a largura escrita ao lado, na placa-mãe.

> [!DEFINE] Linha (PCI Express)
> Um dos caminhos por onde um slot PCI Express leva dados. Quanto mais linhas o slot tem ligadas, mais rápido a placa nele consegue rodar.

Só que um slot pode ter menos linhas do que a largura sugere. Um slot longo, x16, ligado com só quatro linhas, aceita uma placa de vídeo, mas ela roda como se estivesse num slot dois tamanhos menor. Nas placas em que a velocidade importa, cada vez que as linhas caem pela metade, e cada geração que o slot é mais antigo, corta metade do que restava, mas nunca sobra menos de um oitavo. Nas outras (uma placa de som, uma do Workshop), nada disso faz diferença.

Numa placa-mãe feita para duas placas de vídeo, os dois primeiros slots longos dividem as dezesseis linhas do primeiro: com uma placa só, ela roda em x16; com duas, cada uma roda em x8. Já os slots x1 de uma placa-mãe de mineração aceitam uma placa de vídeo em cima de um riser ([](jsc:mining)). Para saber como é um slot PCI Express vazio, passe o mouse nele na tela de montagem: a dica diz a largura, quantas linhas ele tem e com quem divide.

## Placas de processador neural

A TPX da Doodle, a Trainium da Amazone e a Maia da Midsoft são placas com um processador neural, feito para as contas de matriz do trabalho de IA. Elas vão num slot longo x16 ou na baseboard de um Servidor de IA, não acendem monitor nenhum e consomem bastante, até 1.600 W. As primeiras, a TPX 7, a Trainium 3 e a Maia 200, são da Advanced, e as outras são da Exa. Quem mostra quantos trilhões de operações por segundo os processadores neurais de um computador fazem é o Neural Manager ([](jsc:neural_manager)).

A Tallas HX1, da Exa, é diferente: ela tem um modelo de IA gravado no próprio chip, e só roda esse modelo ([](jsc:tallas_hx1)).

## Placas do Workshop

A Placa de Crafting Table, a Placa de Fornalha, a Placa de Encantamento e a Placa de Bigorna dão, cada uma, uma função ao programa Workshop. Elas só entram num Computador Pessoal, da Legacy em diante, e cada uma consome 15 W.

Só a placa não basta: você também precisa do programa Workshop, que não vem com nenhum sistema. Instale ele pelo CD, ou pelo Mirror num desktop Linux ([](jsc:workshop)). A fornalha não gasta combustível e o encantamento não gasta lápis-lazúli, porque quem paga o trabalho é a energia do computador.

## Placas de Interface de Cluster

São quatro as placas que permitem a um Computador de Gerenciamento de Cluster cuidar das máquinas dos seus racks: a Placa de Console Serial, a Placa de Gerenciamento, o Adaptador de Malha e a Fabric DPU. Quanto mais nova, mais longe ela alcança. Cada computador desses aceita uma só ([Computadores de Gerenciamento de Cluster](jsc:cluster_management_computers)).

Table: As Placas de Interface de Cluster

| Placa | Era e barramento | O que alcança | Instala em |
| --- | --- | --- | --- |
| Placa de Console Serial | Vintage, PCI | Os servidores de rack dos datacenters | 1 nó por vez |
| Placa de Gerenciamento | Legacy, PCI-e 1.0 | Datacenters e supercomputadores | 2 nós por vez |
| Adaptador de Malha | Standard, PCI-e 3.0 | Tudo, em qualquer tipo de rack | 4 nós por vez |
| Fabric DPU | Advanced, PCI-e 4.0 | Tudo, em qualquer tipo de rack | 8 nós por vez |

> [!DEFINE] Alcance
> Os tipos de máquina com que uma placa consegue falar, desde os servidores de rack de um datacenter até qualquer tipo de rack.

A última coluna diz em quantos nós uma instalação grava ao mesmo tempo. Num slot mais antigo esse número cai, mas nunca fica abaixo de um.

## Placa de Rede Óptica

É uma placa de rede com porta de fibra. Um Mainframe, um Computador Gateway WAN ou um Computador de Gerenciamento de Cluster precisa de uma para entrar no backbone de fibra, que é o backbone da Standard em diante ([Cabos de dados](jsc:data_cables)). Com ela no lugar, a porta de fibra do computador aparece como conectada. Um servidor não aceita essa placa: um rack entra na fibra por uma Interface de Fibra Óptica ([](jsc:rack_equipment)). Ela é da Standard, usa PCI-e 3.0 e consome 15 W.

## Coprocessadores Integra Phi

Os quatro coprocessadores Integra Phi dão mais poder de computação aos nós de um supercomputador. Só um nó de supercomputador aceita um, e um só por nó. Os outros servidores de rack recusam ([](jsc:supercomputers)).

Eles estão na {{table}}.

Table: Os coprocessadores Integra Phi

| Coprocessador | Núcleos e clock | Consumo | Slots de supercomputador |
| --- | --- | --- | --- |
| Coprocessador Integra Phi 5100 | 60 núcleos a 1,05 GHz | 225 W | 1 a 2 |
| Coprocessador Integra Phi 7120 | 61 núcleos a 1,24 GHz | 250 W | 1 a 3 |
| Coprocessador Integra Phi 7290 | 72 núcleos a 1,50 GHz | 270 W | 1 a 4 |
| Coprocessador Integra Phi 9000 | 96 núcleos a 1,80 GHz | 300 W | 1 a 6 |

A última coluna é a faixa de slots de supercomputador em que ele serve, como a dica diz: "Slots de supercomputador 1-2", por exemplo.

## Placas de Crafting

As Placas de Crafting são o que faz um Computador de Crafting craftar. São seis, da Vintage à Advanced, e a parte de autocrafting explica cada uma ([Placas de Crafting](jsc:crafting_cards)).

```table
{"caption": "As Placas de Crafting", "heads": ["Era", "Barramento", "Consumo"], "rows": [[{"words": "Vintage"}, {"words": "ISA"}, {"amount": 10, "unit": "W"}], [{"words": "Legacy"}, {"words": "PCI"}, {"amount": 25, "unit": "W"}], [{"words": "Transition"}, {"words": "PCI-e 1.0"}, {"amount": 75, "unit": "W"}], [{"words": "Transition"}, {"words": "PCI-e 2.0"}, {"amount": 100, "unit": "W"}], [{"words": "Standard"}, {"words": "PCI-e 3.0"}, {"amount": 110, "unit": "W"}], [{"words": "Advanced"}, {"words": "PCI-e 4.0"}, {"amount": 125, "unit": "W"}]]}
```

## Placas de armazenamento

A Vaultis faz, para o slot de cada era, uma controladora RAID e um cache de leitura. Num servidor, a controladora junta os discos dele num volume só, e o cache faz as leituras responderem mais rápido. Em qualquer outro computador, elas ocupam o slot e não fazem nada ([modos RAID](jsc:raid_arrays)).

## Placas de Ancoragem de Rede

O jogo para tudo o que está num chunk descarregado, então um computador longe de você deixa de trabalhar. A Placa de Ancoragem de Rede resolve isso: enquanto o computador dela está ligado, ela mantém carregados os chunks em volta, e as máquinas dali continuam funcionando com você longe. Ela entra em qualquer computador, menos num servidor.

A {{table}} mostra as Placas de Ancoragem de Rede.

```table
{"caption": "As Placas de Ancoragem de Rede", "heads": ["Era", "Slot", "Mantém carregado", "Consumo"], "rows": [[{"words": "Vintage"}, {"words": "ISA"}, {"words": "O chunk do computador"}, {"amount": 5, "unit": "W"}], [{"words": "Legacy"}, {"words": "PCI"}, {"words": "O chunk do computador"}, {"amount": 8, "unit": "W"}], [{"words": "Transition"}, {"words": "PCI-e 2.0"}, {"words": "3 por 3 chunks"}, {"amount": 10, "unit": "W"}], [{"words": "Standard"}, {"words": "PCI-e 3.0"}, {"words": "3 por 3 chunks"}, {"amount": 12, "unit": "W"}], [{"words": "Advanced"}, {"words": "PCI-e 4.0"}, {"words": "5 por 5 chunks"}, {"amount": 15, "unit": "W"}], [{"words": "Exa"}, {"words": "PCI-e 5.0"}, {"words": "5 por 5 chunks"}, {"amount": 18, "unit": "W"}]]}
```

Os chunks ficam no nome de quem opera o computador, que é o último jogador que colocou ou usou ele. Se ninguém nunca mexeu nele, a placa não carrega nada.

Um servidor de Minecraft pode dar uma cota de chunks a cada jogador, mas isso vem desligado. Quem liga é o chunks_quota, em [world], no arquivo jstech-balance.toml. Com a cota ligada, cada jogador pode manter 25 chunks (ou o número que o servidor escolher), e a dica da placa mostra quantos você já usa. Se a cota encher, a placa mantém só o que couber, do mais perto para o mais longe, o painel do computador mostra "cota cheia" e o log da rede registra.

## Placas de Interface WAN

Cada Placa de Interface WAN cuida de uma porta de um Computador Gateway WAN, e só um gateway aceita ela ([Computadores Gateway WAN](jsc:wan_gateways)). As cinco primeiras usam a linha de longa distância da era delas, ou uma mais antiga, e um gateway leva quatro placas, uma por porta. A da Exa, a Interdimensional Communication Interface, não usa linha nenhuma: ela liga a porta, por endereço, a um gateway em outra dimensão ([](jsc:interdimensional_links)).

```table
{"caption": "As Placas de Interface WAN", "heads": ["Placa", "Era e barramento", "Linha", "Velocidade"], "rows": [[{"words": "Placa de Modem"}, {"words": "Vintage, ISA"}, {"words": "Linha Telefônica"}, {"amount": 1, "unit": "it/t"}], [{"words": "Placa T1"}, {"words": "Legacy, PCI"}, {"words": "Linha Dedicada"}, {"amount": 8, "unit": "it/t"}], [{"words": "Placa T3"}, {"words": "Transition, PCI-e 2.0"}, {"words": "Linha T3"}, {"amount": 24, "unit": "it/t"}], [{"words": "Placa VLDC"}, {"words": "Standard, PCI-e 3.0"}, {"words": "Cabo VLDC"}, {"amount": 64, "unit": "it/t"}], [{"words": "Placa de Transporte Óptico"}, {"words": "Advanced, PCI-e 4.0"}, {"words": "Cabo de Fibra Escura"}, {"amount": 256, "unit": "it/t"}], [{"words": "Interdimensional Communication Interface"}, {"words": "Exa, PCI-e 5.0"}, {"words": "Nenhuma: outra dimensão"}, {"amount": 512, "unit": "it/t"}]]}
```

Cuidado para não confundir: a Placa de Modem é do gateway. O modem que vai num Computador Pessoal, para discar para outra rede, é um Hayzes, que é outra placa ([](jsc:dial_up)).

## Se algo der errado

> [!PROBLEM] Uma placa não entra no slot.
> Segure a placa em cima dele, e a janela diz o motivo: o barramento é outro, o slot é estreito demais, ou aquele computador não aceita a placa ([](jsc:build_refusals)).

> [!PROBLEM] Uma placa do Workshop não entra num computador.
> Só um Computador Pessoal aceita essas placas. Coloque ela em um.

> [!PROBLEM] Uma segunda Placa de Interface de Cluster não entra.
> Um Computador de Gerenciamento de Cluster aceita uma só. Tire a outra.

> [!PROBLEM] A montagem diz que há placas PCI-e demais.
> Tire placas, ou use uma placa-mãe com mais slots PCI-e.

> [!PROBLEM] As máquinas em volta de um computador com uma Placa de Ancoragem de Rede param quando você vai embora.
> A placa só trabalha com o computador ligado e com alguém operando ele. Se o painel disser que a cota está cheia, ela mantém só o que couber, então libere chunks que você mantém em outro lugar.

> [!PROBLEM] Uma Placa de Interface WAN não entra num computador.
> Só um Computador Gateway WAN aceita, no máximo quatro.

> [!SEE] jsc:graphics_cards, jsc:sound_cards, jsc:build_refusals
