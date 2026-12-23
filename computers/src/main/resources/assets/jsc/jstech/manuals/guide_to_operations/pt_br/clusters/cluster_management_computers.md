---
section: clusters
order: 61
icon: jsc:cluster_management_computer
shows: [jsc:cluster_management_computer]
covers_family: jsc:cluster_management_computers
---
# Computadores de Gerenciamento de Cluster

Quando você tem um rack, anda até cada servidor. Quando tem dez, não vai querer. O Computador de Gerenciamento de Cluster instala sistemas e programas nas máquinas dos seus racks, e liga e desliga as baias delas, tudo de uma mesa só.

> [!DEFINE] Cluster
> Um grupo de máquinas que um computador gerencia como um conjunto só.

```scene
{"balloons": [{"number": 1, "part": {"x": 18, "y": 0, "z": 18}, "text": "Computador de Gerenciamento de Cluster", "detail": "Ele instala sistemas e programas nas máquinas dos racks e alterna as baias delas."}, {"number": 2, "part": {"x": 16, "y": 0, "z": 16}, "text": "Roteador de Servidores", "detail": "O gerenciador alcança cada seção de racks por ele."}, {"number": 3, "part": {"x": 11, "y": 1, "z": 16}, "text": "Uma seção de racks que ele gerencia"}, {"number": 4, "part": {"x": 21, "y": 1, "z": 16}, "text": "Uma seção de racks que ele gerencia"}, {"number": 5, "part": {"x": 16, "y": 1, "z": 12}, "text": "Uma seção de racks que ele gerencia"}, {"number": 6, "part": {"x": 16, "y": 0, "z": 18}, "text": "O roteador da sua rede"}], "blocks": [{"state": "jsc:server_router[facing=north]", "x": 16, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,3084,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 17}, {"state": "jsc:standard_router", "x": 16, "y": 0, "z": 18}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 16}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=west]", "x": 11, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 17, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 18, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 19, "y": 0, "z": 16}, {"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=east]", "x": 21, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 17}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,2060,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,1036,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 14}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=north]", "x": 16, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 16, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 13}, {"x": 17, "y": 0, "z": 18, "state": "jscore:cable", "data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,12336,0,0,0,0,0,0,0]}"}, {"x": 18, "y": 0, "z": 18, "state": "jsc:cluster_management_computer[facing=east,optical=false]"}], "caption": "Um Computador de Gerenciamento de Cluster na rede de que pende o datacenter de um Roteador de Servidores: ele gerencia os racks atrás de cada face do roteador. Arraste para ver cada seção.", "height": 130, "view": {"zoom": 1.35}}
```

Cada era tem o seu, e do Standard à Exa ele vem num gabinete simples, num de Alto Desempenho e num Estético. Monte-o como montaria um Computador Pessoal ([](jsc:personal_computers)), e dê a ele uma Placa de Interface de Cluster. Sem uma, ele é um computador comum ([](jsc:expansion_cards)). Com uma, ele é o gerenciador do seu cluster: cada placa alcança um conjunto diferente de máquinas, e instala em um número fixo delas ao mesmo tempo.

O cabo de dados dele vai na parte de trás: a linha de acesso, que leva a um roteador, ou o backbone direto, os dois até o cabo da era dele ([](jsc:data_cables)). Do Standard em diante, o backbone é de fibra, e o computador só a aceita enquanto uma Placa de Rede Óptica estiver em um dos slots de placa dele. Todas as faces aceitam um Cabo Periférico da era dele ou de uma anterior, para as unidades que guardam os seus discos de instalação ([](jsc:peripheral_cables)). Ele consome energia e precisa de refrigeração como um Computador Pessoal ([](jsc:cooling)).

> [!DEFINE] Datacenter
> Os Racks de Servidores que um Roteador de Servidores gerencia, agrupados em seções atrás das suas faces.

Table: Placas de Interface de Cluster

| Placa | Era | Alcança | Nós ao mesmo tempo |
| --- | --- | --- | --- |
| Placa de Console Serial | Vintage | Racks de Servidores | 1 |
| NIC de Gerenciamento | Legacy | Racks de Servidores e Racks de Supercomputadores | 2 |
| Adaptador de Host Fabric | Standard | Todo tipo de rack | 4 |
| Fabric DPU | Advanced | Todo tipo de rack | 8 |

A placa decide o que o gerenciador alcança, não a era do computador. A Placa de Console Serial da era Vintage já alcança Racks de Servidores, e todas as placas os alcançam. Uma placa é tudo o que o computador usa: uma segunda Placa de Interface de Cluster é recusada com "A máquina já tem uma placa de interface de cluster".

O gerenciador encontra os clusters dele pela sua rede: cada supercomputador pela sua Interface HBW ([](jsc:hbw_interface)), e cada seção de um datacenter pelo seu Roteador de Servidores ([](jsc:server_router)). Por isso os seus racks precisam ficar atrás de uma face de um Roteador de Servidores, ou na malha de um supercomputador, na mesma rede do computador. Racks ligados direto ao backbone, sem um Roteador de Servidores no meio, não formam seção, e o gerenciador não os lista.

Um job instala em vários nós ao mesmo tempo, conforme a placa permite. Uma placa que está em um slot mais antigo do que aquele para o qual foi feita instala em menos nós ao mesmo tempo, mas nunca em menos de um nó. Cada nó leva seu próprio tempo de instalação: 280 ticks a 2 GHz, que são 14 segundos. Um processador mais rápido leva menos tempo, mas nunca menos de 60 ticks, que são 3 segundos, nem mais de 1.200 ticks, que são 60 segundos. Quando um sistema é gravado, o nó reinicia nele.

LIGAR TUDO e DESLIGAR TUDO ligam ou desligam todas as baias do cluster de uma vez. Cada nó também tem sua própria baia, que mostra "Compartimento desligado" quando está desligada.

Um sistema ou um programa vem de um disco em um leitor que está vinculado ao gerenciador por cabo ([](jsc:drives)). O gerenciador procura um disco de sistema e um disco de programa nesses leitores vinculados.

## Operando o seu cluster

1. Coloque uma Placa de Interface de Cluster no computador, dê a ele um sistema e ligue-o ([](jsc:installing)).
2. Ligue a parte de trás dele à sua rede, onde ele alcança os seus Roteadores de Servidores e as suas Interfaces HBW.
3. Vincule uma unidade a ele com um Cabo Periférico, e coloque o disco de sistema ou o disco de programa nessa unidade ([](jsc:drives)).
4. Instale o programa Gerenciador de Cluster, que só roda neste computador ([](jsc:programs)), e abra-o ([](jsc:cluster_manager)). Você também pode digitar cluster no prompt dele ([](jsc:cluster_command)).
5. Escolha um cluster e pressione SISTEMA EM TODOS ou PROGRAMA EM TODOS. Acompanhe o job na janela, ou digite cluster status.

Table: Mensagens do Gerenciador de Cluster

| Mensagem | O que significa | Correção |
| --- | --- | --- |
| compartimento desligado | O compartimento do nó está desligado. | Ligue a baia dele, ou use LIGAR TUDO. |
| já instalado | O nó já tem esse sistema ou programa. | Nada a fazer. |
| sem sistema | Um programa precisa de um sistema no nó primeiro. | Instale um sistema no nó primeiro ([](jsc:installing)). |
| antigo demais para o programa | A era do nó é mais antiga do que o programa permite. | Use um nó de uma era mais nova. |
| não atende aos requisitos do programa | O nó não tem o que o programa pede. | Use um nó que atenda a eles. |
| esse sistema se instala manualmente pelo próprio shell | O gerenciador não consegue instalar esse sistema. | Instale-o nesse nó manualmente ([](jsc:installing)). |
| esse disco não traz nada para instalar | O disco não tem sistema nem programa. | Coloque um disco que tenha um. |
| nenhum disco de sistema em um leitor vinculado | Nenhum leitor vinculado tem um disco de sistema. | Coloque um disco de sistema em um leitor vinculado por cabo. |
| nenhum disco de programa em um leitor vinculado | Nenhum leitor vinculado tem um disco de programa. | Coloque um disco de programa em um leitor vinculado por cabo. |
| um job já está em execução | Só um job roda por vez. | Espere terminar, ou cancele-o. |
| esta placa não alcança esse cluster | O alcance da placa fica aquém desse cluster. | Use uma placa da tabela acima que o alcance. |
| nenhuma placa de interface de cluster | O computador não tem placa. | Coloque uma Placa de Interface de Cluster no computador. |
| mudou durante a gravação | O nó mudou durante o job. | Rode o job de novo. |
| nenhum nó nesse cluster | O cluster não tem servidor nem nó nos seus racks. | Monte servidores ou nós nos racks dele ([](jsc:server_racks)). |
| o sistema é feito para outro processador | O processador do nó não consegue rodar esse sistema. | Use um disco de sistema feito para o processador do nó ([](jsc:eras)). |
| rack ausente | O rack de um nó, ou o nó dentro dele, tinha sumido quando chegou a vez dele. | Coloque-o de volta e rode o job de novo. |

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
> O computador não tem Placa de Interface de Cluster, ou a placa não alcança as máquinas. A {{table:-2}} diz o que cada placa alcança.

> [!PROBLEM] O gerenciador diz "É necessária uma Placa de Interface de Cluster."
> Coloque uma Placa de Interface de Cluster no computador.

> [!PROBLEM] O Gerenciador de Cluster não lista nenhum dos seus Racks de Servidores.
> Eles não estão atrás de nenhum Roteador de Servidores, ou estão atrás de um em outra rede. Coloque um Roteador de Servidores entre a sua rede e os racks, na mesma rede do computador ([](jsc:datacenters)).

> [!PROBLEM] Uma segunda Placa de Interface de Cluster não entra.
> O computador já tem uma, e uma é tudo o que ele usa.

> [!SEE] jsc:expansion_cards, jsc:datacenters, jsc:cluster_manager
