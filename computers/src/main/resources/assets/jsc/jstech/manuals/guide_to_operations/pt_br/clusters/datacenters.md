---
section: clusters
order: 64
---
# Datacenters

Quando você tem muitos Racks de Servidores, vale a pena juntar eles num datacenter. Quem faz isso é um Roteador de Servidores, que separa os racks em seções ([](jsc:server_router)).

Mas você precisa de um? Para guardar itens, não: racks ligados direto no backbone já fazem isso sozinhos. Você precisa dele para dividir os itens novos entre os servidores de um grupo ([](jsc:load_balancing)), para dar um nome a cada grupo e acompanhar como ele está, e para instalar sistemas e programas em todos os servidores dele de uma mesa só ([](jsc:cluster_manager)).

Uma seção são os racks que uma face de saída do Roteador de Servidores alcança, sem passar de volta pelo roteador. A face que liga o roteador à rede é o uplink. Ela é sempre a da frente, a que fica virada para você quando você coloca ele, e tem a etiqueta IN. De cada roteador saem até cinco seções, uma para cada uma das outras faces.

> [!DEFINE] Uplink
> A face de um Roteador de Servidores que liga ele à rede.

> [!DEFINE] Seção do datacenter
> Os Racks de Servidores que uma face de saída de um Roteador de Servidores alcança.

```scene
{"balloons": [{"detail": "Cada uma das outras faces dele leva a uma seção de racks.", "number": 1, "part": {"x": 16, "y": 0, "z": 16}, "text": "Roteador de Servidores"}, {"detail": "A face que liga o roteador à rede.", "number": 2, "part": {"x": 16, "y": 0, "z": 17}, "text": "Uplink"}, {"number": 3, "part": {"x": 11, "y": 1, "z": 16}, "text": "Uma seção de racks"}, {"number": 4, "part": {"x": 21, "y": 1, "z": 16}, "text": "Uma seção de racks"}, {"number": 5, "part": {"x": 16, "y": 1, "z": 12}, "text": "Uma seção de racks"}, {"number": 6, "part": {"x": 18, "y": 0, "z": 16}, "text": "Cabo de dados"}, {"number": 7, "part": {"x": 16, "y": 0, "z": 18}, "text": "A rede"}], "blocks": [{"state": "jsc:server_router[facing=south]", "x": 16, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,3084,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 17}, {"state": "jsc:standard_router", "x": 16, "y": 0, "z": 18}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 16}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=west]", "x": 11, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 17, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 18, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 19, "y": 0, "z": 16}, {"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=east]", "x": 21, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 17}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,2060,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,1036,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 14}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=north]", "x": 16, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 16, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 13}], "caption": "Um datacenter: um Roteador de Servidores com uma seção de racks em cada uma de três faces, e na quarta o uplink para a rede. Arraste para ver cada seção.", "height": 130, "view": {"zoom": 1.35}}
```

## Como montar um

1. Comece com uma rede com o Mainframe ligado e com racks que já tenham servidores ([](jsc:server_racks)).
2. Coloque um Roteador de Servidores entre a rede e os racks, com a frente para o cabo da rede, e ligue essa face à rede.
3. Ligue a traseira dos racks de uma seção em outra face dele, com um trecho só de cabo de backbone que encoste em cada um.
4. Faça o mesmo com outra face para cada outra seção.
5. Abra o roteador, que ele lista as seções. Ali você dá um nome ao roteador, e no Gerenciador de Cluster dá um nome a cada seção.

O uplink nunca tem seção, e uma face cujo cabo volta para o Mainframe também não: os racks que estiverem ali continuam na rede, mas em seção nenhuma. E um Rack de Supercomputador nunca entra numa seção, porque ele é do supercomputador dele ([](jsc:supercomputers)).

O rótulo de uma seção mostra os racks (R) e os servidores (S) dela. Enquanto você não muda, o nome dela é o do roteador e o número que está na etiqueta da face, de DC1 a DC5, como em Roteador · DC2.

## Quantos racks cabem

Um Roteador de Servidores tem um orçamento só para todas as seções dele, e quem define é a era: 4 Racks de Servidores no da Legacy, 8 no da Transition, 16 no da Standard, 32 no da Advanced e 64 no da Exa, contados seção por seção. Os que passam disso contam como não gerenciados, e a contagem do roteador fica vermelha. A Vintage não tem Roteador de Servidores, então os racks dela se ligam direto no backbone.

Usar mais faces não aumenta o orçamento. Para gerenciar mais racks, use um segundo Roteador de Servidores, que tem o próprio orçamento, ou um de uma era mais nova.

## Se algo der errado

> [!PROBLEM] A contagem de racks aparece em vermelho.
> O roteador já gerencia tantos racks quanto a era dele permite. Use um segundo Roteador de Servidores para os outros, ou um de uma era mais nova.

> [!PROBLEM] Uma seção tem racks não gerenciados.
> Tire racks desse roteador, ou passe alguns para um segundo Roteador de Servidores ([](jsc:server_router)).

> [!PROBLEM] Os racks de uma face do roteador não formam seção.
> Essa face é a da frente, o uplink dele, ou o cabo dela volta para o Mainframe. Ligue esses racks em outra face, com um cabo que não chegue no Mainframe.

> [!PROBLEM] Falta um rack na seção.
> A traseira dele não encosta no cabo da seção, ou o cabo é de fibra e o rack não tem uma Interface de Fibra Óptica ([](jsc:rack_equipment)).

> [!SEE] jsc:server_router, jsc:load_balancing, jsc:cluster_manager
