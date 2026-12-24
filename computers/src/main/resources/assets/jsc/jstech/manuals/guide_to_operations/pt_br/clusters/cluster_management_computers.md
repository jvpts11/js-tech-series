---
section: clusters
order: 61
icon: jsc:cluster_management_computer
shows: [jsc:cluster_management_computer]
covers_family: jsc:cluster_management_computers
---
# Computadores de Gerenciamento de Cluster

Com um rack só, você vai até cada servidor e pronto. Com dez, ninguém quer fazer isso. O Computador de Gerenciamento de Cluster instala sistemas e programas nas máquinas dos seus racks e liga e desliga as baias delas, tudo de uma mesa só.

> [!DEFINE] Cluster
> Um grupo de máquinas que um computador gerencia como se fosse um conjunto só.

```scene
{"balloons": [{"number": 1, "part": {"x": 18, "y": 0, "z": 18}, "text": "Computador de Gerenciamento de Cluster", "detail": "Ele instala sistemas e programas nas máquinas dos racks, e liga e desliga as baias delas."}, {"number": 2, "part": {"x": 16, "y": 0, "z": 16}, "text": "Roteador de Servidores", "detail": "É por ele que o gerenciador alcança cada seção de racks."}, {"number": 3, "part": {"x": 11, "y": 1, "z": 16}, "text": "Uma seção de racks que ele gerencia"}, {"number": 4, "part": {"x": 21, "y": 1, "z": 16}, "text": "Uma seção de racks que ele gerencia"}, {"number": 5, "part": {"x": 16, "y": 1, "z": 12}, "text": "Uma seção de racks que ele gerencia"}, {"number": 6, "part": {"x": 16, "y": 0, "z": 18}, "text": "O roteador da sua rede"}], "blocks": [{"state": "jsc:server_router[facing=south]", "x": 16, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,3084,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 17}, {"state": "jsc:standard_router", "x": 16, "y": 0, "z": 18}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 16}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=west]", "x": 11, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 17, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 18, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 19, "y": 0, "z": 16}, {"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=east]", "x": 21, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 17}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,2060,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,1036,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 14}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=north]", "x": 16, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 16, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 13}, {"x": 17, "y": 0, "z": 18, "state": "jscore:cable", "data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,12336,0,0,0,0,0,0,0]}"}, {"x": 18, "y": 0, "z": 18, "state": "jsc:cluster_management_computer[facing=east,optical=false]"}], "caption": "Um Computador de Gerenciamento de Cluster na mesma rede de um datacenter: ele gerencia os racks de cada face do Roteador de Servidores. Arraste para ver cada seção.", "height": 130, "view": {"zoom": 1.35}}
```

Cada era tem o seu, e da Standard à Exa ele vem em três gabinetes: o comum, o High Performance e o Aesthetic. Você monta ele como um Computador Pessoal ([](jsc:personal_computers)), e coloca uma Placa de Interface de Cluster. Sem ela, ele é um computador comum ([](jsc:expansion_cards)). Com ela, vira o gerenciador do cluster: cada placa alcança certos tipos de máquina, e instala num tanto delas ao mesmo tempo.

## O que você vai precisar

- O computador montado e com um sistema. A janela do Gerenciador de Cluster precisa de um sistema com área de trabalho e, se for o Frames, do XP em diante. Em qualquer outro sistema, o comando cluster faz o mesmo trabalho ([](jsc:cluster_command)).
- Uma Placa de Interface de Cluster ({{table}}).
- Um monitor, um teclado e um mouse nele, como em qualquer computador ([](jsc:turning_on)).
- Uma unidade ligada nele, e os discos de instalação do que você quer instalar ([](jsc:drives)).
- Clusters para ele encontrar: Racks de Servidores atrás de um Roteador de Servidores ([](jsc:datacenters)), ou um supercomputador ([](jsc:supercomputers)).

> [!DEFINE] Datacenter
> Os Racks de Servidores que um Roteador de Servidores gerencia, separados em seções, uma em cada face dele.

Table: Placas de Interface de Cluster

| Placa | Era | Alcança | Nós ao mesmo tempo |
| --- | --- | --- | --- |
| Placa de Console Serial | Vintage | Racks de Servidores | 1 |
| Placa de Gerenciamento | Legacy | Racks de Servidores e Racks de Supercomputador | 2 |
| Adaptador de Malha | Standard | Todo tipo de rack | 4 |
| Fabric DPU | Advanced | Todo tipo de rack | 8 |

Quem decide o que o gerenciador alcança é a placa, e não a era do computador. "Todo tipo de rack" inclui os Racks de IA ([](jsc:ai_racks)). O computador usa uma placa só: se você tentar colocar uma segunda, ele recusa com "A máquina já tem uma placa de interface de cluster".

## Os cabos dele

O cabo de dados vai atrás. Ele aceita a linha de acesso, que leva a um roteador, ou o backbone direto, sempre até o cabo da era dele ([](jsc:data_cables)). O backbone de cobre entra direto, já a fibra só se liga nele enquanto houver uma Placa de Rede Óptica num dos slots. O da Exa já tem essa porta na placa-mãe e não precisa de placa nenhuma.

Todas as faces aceitam um Cabo Periférico da era dele ou de uma anterior, para as unidades onde vão os discos de instalação ([](jsc:peripheral_cables)). Ele gasta energia e precisa de refrigeração como um Computador Pessoal ([](jsc:cooling)).

O gerenciador encontra os clusters pela rede: cada supercomputador pela Interface HBW dele ([](jsc:hbw_interface)), e cada seção de um datacenter pelo Roteador de Servidores dela ([](jsc:server_router)). Por isso os seus racks precisam estar numa face de um Roteador de Servidores, ou na malha de um supercomputador, na mesma rede do computador. Racks ligados direto no backbone, sem um Roteador de Servidores no meio, não formam seção, e o gerenciador não mostra eles.

## Cuidando do seu cluster

1. Coloque uma Placa de Interface de Cluster no computador, instale um sistema nele e ligue ([](jsc:installing)).
2. Ligue a traseira dele à sua rede, num ponto de onde ele alcance os seus Roteadores de Servidores e as suas Interfaces HBW.
3. Ligue uma unidade nele com um Cabo Periférico, e coloque nela o disco do sistema ou o do programa ([](jsc:drives)).
4. Instale o Gerenciador de Cluster, que só roda neste computador ([](jsc:programs)), e abra ele ([](jsc:cluster_manager)). Se preferir, digite cluster no prompt ([](jsc:cluster_command)).
5. Escolha um cluster e aperte SISTEMA EM TODOS ou PROGRAMA EM TODOS. Acompanhe o trabalho na janela, ou digite cluster status.

Quando o sistema termina de ser gravado, o nó reinicia já com ele. O trabalho acaba quando todos os nós da lista foram feitos ou pulados, e cada um que foi pulado diz por quê.

LIGAR TUDO e DESLIGAR TUDO ligam ou desligam todas as baias do cluster de uma vez. Cada nó também tem a baia dele, que mostra "Baia desligada" quando está desligada.

## Quanto tempo um trabalho leva

Um trabalho instala em vários nós ao mesmo tempo, quantos a placa permitir. Se ela estiver num slot mais antigo do que aquele para o qual foi feita, instala em menos nós por vez, mas sempre em pelo menos um.

Cada nó leva o tempo dele: 280 ticks a 2 GHz, que são 14 segundos. Um processador mais rápido termina antes, mas nunca em menos de 60 ticks (3 segundos) nem em mais de 1.200 (60 segundos).

## O que as mensagens querem dizer

A {{table}} diz o que fazer com cada mensagem, na janela ou no prompt.

Table: Mensagens do Gerenciador de Cluster

| Mensagem | O que significa | O que fazer |
| --- | --- | --- |
| baia desligada | A baia do nó está desligada. | Ligue a baia dele, ou use LIGAR TUDO. |
| já instalado | O nó já tem esse sistema ou programa. | Nada. |
| sem sistema | Para receber um programa, o nó precisa antes de um sistema. | Instale um sistema nele primeiro ([](jsc:installing)). |
| antigo demais para o programa | A era do nó é mais antiga do que o programa aceita. | Use um nó de uma era mais nova. |
| não atende aos requisitos do programa | Falta no nó alguma coisa que o programa pede. | Use um nó que tenha o que ele pede. |
| esse sistema se instala manualmente pelo próprio shell | O gerenciador não consegue instalar esse sistema. | Instale ele à mão nesse nó ([](jsc:installing)). |
| esse disco não traz nada para instalar | O disco não tem sistema nem programa. | Coloque um disco que tenha. |
| nenhum disco de sistema em um leitor vinculado | Nenhuma unidade ligada nele tem um disco de sistema. | Coloque um disco de sistema numa unidade ligada por cabo. |
| nenhum disco de programa em um leitor vinculado | Nenhuma unidade ligada nele tem um disco de programa. | Coloque um disco de programa numa unidade ligada por cabo. |
| um job já está em execução | Só roda um trabalho por vez. | Espere ele terminar, ou cancele. |
| esta placa não alcança esse cluster | A placa não chega até esse cluster. | Use uma placa da tabela de cima que chegue. |
| nenhuma placa de interface de cluster | O computador está sem a placa. | Coloque uma Placa de Interface de Cluster nele. |
| mudou durante a gravação | O nó mudou no meio do trabalho. | Rode o trabalho de novo. |
| nenhum nó nesse cluster | Os racks do cluster não têm servidor nem nó. | Coloque servidores ou nós neles ([](jsc:server_racks)). |
| o sistema é feito para outro processador | O processador do nó não roda esse sistema. | Use um disco de sistema feito para o processador dele ([](jsc:eras)). |
| rack ausente | O rack de um nó, ou o nó, não estava mais lá na vez dele. | Coloque de volta e rode o trabalho de novo. |

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_cluster_management_computer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_cluster_management_computer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_cluster_management_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:cluster_management_computer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_cluster_management_computer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_cluster_management_computer
```

## Se algo der errado

> [!PROBLEM] O Gerenciador de Cluster não alcança nenhuma máquina.
> O computador está sem a Placa de Interface de Cluster, ou a placa dele não alcança essas máquinas. A {{table:-2}} diz o que cada uma alcança.

> [!PROBLEM] O gerenciador diz "É necessária uma Placa de Interface de Cluster."
> Coloque uma Placa de Interface de Cluster no computador.

> [!PROBLEM] O Gerenciador de Cluster não mostra nenhum dos seus Racks de Servidores.
> Eles não estão em nenhum Roteador de Servidores, ou estão num de outra rede. Coloque um Roteador de Servidores entre a rede e os racks, na mesma rede do computador ([](jsc:datacenters)).

> [!PROBLEM] O Gerenciador de Cluster não instala no computador.
> Ele precisa de um sistema com área de trabalho e, no Frames, do XP em diante. Nos outros, use o comando cluster.

> [!PROBLEM] Uma segunda Placa de Interface de Cluster não entra.
> O computador já tem uma, e só usa uma.

> [!SEE] jsc:expansion_cards, jsc:datacenters, jsc:cluster_manager, jsc:cluster_installs
