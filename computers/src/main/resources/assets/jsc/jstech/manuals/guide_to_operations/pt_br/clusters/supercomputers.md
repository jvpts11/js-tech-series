---
section: clusters
order: 62
shows: [jsc:supercomputer_rack, jsc:supercomputer_node]
---
# Supercomputadores

Um supercomputador é um monte de computadores trabalhando como se fossem um só. Os computadores dele são os Nós de Supercomputador, que ficam dentro de Racks de Supercomputador. Um cabo de malha liga todos os racks a uma única Interface HBW, e é só por ela que a máquina inteira se liga à sua rede ([](jsc:hbw_interface)).

Ele serve para duas coisas. A primeira é o autocrafting: com um Integra Phi nos nós dele, ele põe todos os Computadores de Crafting da rede no mesmo craft, e ainda pode passar partes de um craft grande para as redes federadas com a sua ([](jsc:autocrafting)). A segunda são os trabalhos pesados: previsão do tempo, imagens de prospecção, consultas gigantes e o LINPACK ([](jsc:slurry)).

Os racks, os nós e as interfaces existem nas eras Standard, Advanced e Exa. Já os cabos de malha são o Cabo InfiniBand (Transition), o Cabo de Alta Computação (Standard), o Cabo OSFP (Advanced) e o Cabo Photonic Link (Exa).

```scene
{"balloons": [{"detail": "Um computador completo de duas unidades de rack, com um coprocessador dele.", "number": 1, "part": {"box": [6, 4, 13, 16, 14, 16], "x": 13, "y": 2, "z": 16}, "text": "Nó de Supercomputador"}, {"number": 2, "part": {"x": 14, "y": 1, "z": 16}, "text": "Rack de Supercomputador"}, {"detail": "Ele liga cada rack do supercomputador à interface.", "number": 3, "part": {"x": 12, "y": 2, "z": 14}, "text": "Cabo de Alta Computação"}, {"detail": "O único ponto onde o supercomputador se liga à rede.", "number": 4, "part": {"x": 16, "y": 0, "z": 14}, "text": "Interface HBW"}, {"number": 5, "part": {"x": 17, "y": 0, "z": 14}, "text": "Cabo de backbone"}, {"number": 6, "part": {"x": 18, "y": 0, "z": 14}, "text": "Um roteador da rede"}], "blocks": [{"data": "{Units:[B;6b,0b,6b,0b,6b,0b,6b,0b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:1b}", "state": "jsc:supercomputer_rack[facing=south]", "x": 14, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 14, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 13, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 13, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 14, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 14, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 13, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 13, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 14, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 14, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 13, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 13, "y": 2, "z": 15}, {"data": "{Units:[B;6b,0b,6b,0b,6b,0b,6b,0b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:1b}", "state": "jsc:supercomputer_rack[facing=south]", "x": 11, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 11, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 10, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 10, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 11, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 11, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 10, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 10, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 11, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 11, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 10, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 10, "y": 2, "z": 15}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,2088,0,0,0,0]}", "state": "jscore:cable", "x": 10, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,2104,0,0,0,0]}", "state": "jscore:cable", "x": 11, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,48,0,0,0,0]}", "state": "jscore:cable", "x": 12, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,2104,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,2104,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,17,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,3,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 1, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,8226,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 14}, {"state": "jsc:hbw_interface", "x": 16, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,12336,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 17, "y": 0, "z": 14}, {"state": "jsc:standard_router", "x": 18, "y": 0, "z": 14}], "caption": "Um supercomputador: dois Racks de Supercomputador cheios de nós, ligados por Cabo de Alta Computação à Interface HBW, que se liga à rede. Arraste para ver os cabos atrás dos racks.", "height": 130, "view": {"zoom": 1.35}}
```

## O que você vai precisar

Um rack com um nó só já é um supercomputador. A {{table}} mostra tudo o que entra nele.

Table: As partes do menor supercomputador

| Parte | Para que serve |
| --- | --- |
| Uma rede com o Mainframe ligado | É nela que o supercomputador entra ([](jsc:first_network)). |
| Interface HBW | O único ponto onde o supercomputador se liga à rede. Ela não gasta energia. |
| Cabo de backbone | Liga a interface à sua rede, direto no Mainframe ou por um roteador. |
| Rack de Supercomputador | Guarda até quatro nós, e divide com eles a energia e o resfriamento. |
| Cabo de Alta Computação | A malha: liga cada rack do supercomputador à interface. |
| Nó de Supercomputador | Um computador completo, com duas unidades de rack de altura. Ele roda um sistema, programas e os trabalhos do supercomputador. |
| Integra Phi | O coprocessador do nó, que dá à rede os crafts em paralelo. Um nó sem ele ainda faz os trabalhos. |
| Monitor e uma unidade, como a Dock Station | O monitor mostra o nó, e a unidade lê a mídia de onde você instala o sistema dele. Os dois ficam encostados no rack. |
| KVM Switch | Só para racks com dois nós ou mais: ele escolhe qual nó o monitor mostra ([](jsc:kvm_switch)). |
| CDU e Dry Cooler | Só quando o rack fizer mais calor do que o ar tira ([](jsc:liquid_cooling)). |

O nó leva as mesmas peças que um servidor ([](jsc:assembly_screen)). Se você não sabe por onde começar, a {{table}} traz uma montagem que funciona em cada uma de duas eras.

Table: Um nó que funciona

| Peça | Nó de Supercomputador, da Standard | Nó de Supercomputador Advanced |
| --- | --- | --- |
| Placa-mãe | Placa de Servidor MF EEB-S (2x LGA 2011) | Placa de Servidor MF EEB-A (2x SP3) |
| Processador, um ou dois | Integra Servo 2620 | Velocion Epic 7251 |
| Memória | Stratix Layer DDR3-8192 | Stratix Layer DDR4-16384 |
| Fonte de alimentação | MF PowerGold 650G | MF PowerPlat 1200P |
| Coprocessador | Integra Phi 5100 | Integra Phi 9000 |

Uma placa-mãe EEB já mostra imagem no monitor sozinha. Já uma EATX precisa de uma placa de vídeo para isso, num slot ao lado do Phi.

> [!CAUTION] Uma placa-mãe feita na Bancada de Eletrônica sai sem firmware, e um nó montado com ela só gira as ventoinhas. Passe a placa por uma Pré-Instaladora antes ([](jsc:computer_making_machines)). As que você acha ou compra já vêm com o firmware.

## Montando, passo a passo

1. Coloque a Interface HBW e ligue ela ao Mainframe com um cabo de backbone. Serve qualquer um até a era dos dois. O mais fácil é o Cabo 10GBASE-CX4, da Transition: ele entra em todas as interfaces e, como é de cobre, não pede placa de fibra no Mainframe.
2. Coloque o Rack de Supercomputador, com espaço atrás dele, e passe um cabo de malha da interface até a traseira do rack. O Cabo de Alta Computação entra nos racks e nas interfaces das três eras.
3. Leve energia ao rack, com um cabo em qualquer face de qualquer bloco dele ([](jsc:power_supplies)).
4. Monte o nó: segure ele e clique com o botão direito no ar, que a Montagem de Servidor dele abre. Coloque as peças, e o Phi num dos slots de expansão.
5. Coloque o nó no rack: segure ele e clique na frente do rack. Depois abra o rack com a mão vazia, ponha um disco numa das baias do nó e veja se o botão PWR dele está ligado.
6. Encoste no rack, em qualquer lado, um monitor e uma unidade que leia a mídia do sistema, como a Dock Station ([](jsc:drives)). O rack não aceita Cabo Periférico, então os dois precisam estar colados nele. Ponha a mídia de instalação na unidade, sente no monitor e instale o sistema ([](jsc:installing)).
7. Confira: digite "ping" e o hostname do Mainframe no prompt do nó. Ele tem que responder.
8. Resfrie o rack com água quando ele tiver mais do que o ar aguenta. A página [Resfriamento líquido](jsc:liquid_cooling) explica tudo, do primeiro ao último bloco.

Deu certo quando você passa o mouse no nó, na janela do rack, e ele não reclama de nada. Se reclamar, a {{table}} diz o que fazer.

Table: O que um nó diz na janela do rack

| Ele diz | O que fazer |
| --- | --- |
| Incompleto - precisa de uma placa-mãe + fonte | Tire o nó e termine a montagem dele. |
| Baia desligada: aperte PWR para ligar | Aperte o botão PWR dele. |
| O cabo de alta computação dele não chega a nenhuma Interface HBW, então ele não está em rede nenhuma | Leve a malha da traseira do rack até a interface, com um tipo de cabo só. |
| A Interface HBW dele não está em rede nenhuma: ligue a interface ao backbone | Leve o backbone da interface até o Mainframe ou até um roteador. |
| Sem sistema: instale um no disco dele | Instale um sistema nele. Enquanto não tiver, ele não faz trabalho nenhum. |
| Instalando: um sistema está sendo gravado no disco dele | Espere terminar. |
| Sem Phi: sem coprocessador ele não soma crafts | Para os trabalhos, nada. Para os crafts, coloque um Phi nele. |
| Phi fraco: o coprocessador dele vale para menos slots do que o lugar dele, então não soma crafts | Use um Phi maior, ou passe o nó mais para cima no rack, ou para um rack mais perto da interface. |
| Inerte: passa do sexto nó, então não soma crafts | Nada: ele continua fazendo os trabalhos. |

## Aumentando o supercomputador

O Rack de Supercomputador é o mesmo gabinete do Rack de Servidores, com dois blocos de largura, três de altura e dois de profundidade, e você coloca o rack e monta os nós do mesmo jeito ([](jsc:server_racks)). Ele aceita nós da era dele ou de uma anterior, e nunca um servidor. Cada nó ocupa 2 das 8 unidades, então quatro nós enchem o rack.

Ele também aceita o KVM Switch, o Nobreak de Rack, a Unidade de Refrigeração e as outras unidades, só que com quatro nós não sobra lugar para elas. Por isso, se você vai usar um monitor, monte três nós e um KVM Switch. Para ter quatro nós por rack, instale os sistemas deles com um Computador de Gerenciamento de Cluster, que grava todos de uma mesa só ([](jsc:cluster_management_computers)).

Para somar outro rack, continue o mesmo cabo de malha até passar atrás dele. O que junta os racks é esse trecho de cabo encostando na traseira de cada um, porque a malha não atravessa um rack para chegar no próximo. A traseira aceita o cabo de malha da era do rack ou de uma anterior, e não aceita cabo de dados nenhum.

Um Nó de Supercomputador tem lugar para duas placas de expansão, o Phi e uma placa de vídeo. O da Advanced e o da Exa têm lugar para quatro, um Phi e três placas de vídeo. Cada nó leva um Phi só.

## Um nó é um computador da sua rede

Assim que a malha chega a uma Interface HBW que está numa rede, cada nó vira um computador dessa rede, como um servidor num Rack de Servidores. Você não precisa fazer mais nada.

- Ele tem endereço e hostname próprios ([](jsc:addresses)).
- Você acessa ele pelo nome, com ssh ou com o Controle Remoto, e ele compartilha as pastas dele ([](jsc:remote_access)).
- As ferramentas de rede encontram ele, os programas dele usam a rede, e o que acontece nele vai para o log da rede.
- O Gerenciador de Rede lista ele junto com o hardware, e o Mapa desenha ele embaixo do supercomputador ([](jsc:network_manager)).

Só que tem coisas que um nó não faz:

- Ele não guarda itens. Os discos são só dele, e não contam no armazenamento da rede.
- Ele não recebe Operações do Mainframe. O que ele faz é somar os crafts em paralelo do Phi dele e rodar os trabalhos que você manda ([](jsc:slurry)).
- Ele não entra na seção de nenhum Roteador de Servidores.

O nó sai da rede quando a malha dele é cortada, quando a baia dele é desligada ou quando a interface perde a rede. Quando volta, ele tem o mesmo endereço de antes.

## Os crafts dos nós

Sem supercomputador, cada Computador de Crafting pega um craft inteiro por vez, e só serve um que tenha a receita. Com um, o craft pede slots para o supercomputador, e todos os Computadores de Crafting ligados trabalham nele, um por slot. Basta a receita estar em um deles. Cada um pega uma etapa diferente, então as partes de uma coisa grande são feitas ao mesmo tempo, e quem fica sem trabalho ajuda os outros, inclusive a comandar as máquinas. Os detalhes do craft, na janela Rede, dizem qual computador está em qual etapa.

Ele também divide um craft grande com outras redes. Se a sua está federada com redes que craftam para as encomendas dela ([](jsc:wan_gateways)), o supercomputador manda para elas as partes que mais pesam, ou um pedaço de uma, até onde elas conseguem fazer com o próprio estoque. O que elas fazem volta pela linha enquanto a sua faz o resto. Cada parte enviada ocupa um slot, além dos slots dos seus próprios Computadores de Crafting, então um supercomputador com poucos slots faz tudo em casa. Um craft pequeno também fica em casa, porque mandar demoraria mais. E se uma rede parar no meio, a sua faz o que faltou. Quem dá esses slots são os Phis dos nós. Um nó só soma os slots dele quando o Phi serve para o lugar dele, ele está montado e a baia dele está ligada.

> [!DEFINE] Coprocessador
> Uma placa que dá processamento extra a um nó, como as da série Integra Phi.

A {{table}} mostra os coprocessadores Integra Phi.

Table: Coprocessadores Integra Phi

| Coprocessador | Slots em que serve | Núcleos | Consumo |
| --- | --- | --- | --- |
| Integra Phi 5100 | 1 a 2 | 60 núcleos a 1,05 GHz | 225 W |
| Integra Phi 7120 | 1 a 3 | 61 núcleos a 1,24 GHz | 250 W |
| Integra Phi 7290 | 1 a 4 | 72 núcleos a 1,5 GHz | 270 W |
| Integra Phi 9000 | 1 a 6 | 96 núcleos a 1,8 GHz | 300 W |

A dica de um Phi diz em que slots ele serve, como em "Slots de supercomputador 1-2" no Integra Phi 5100. Os nós são contados por todos os racks do trecho, de cima para baixo em cada um, e os seis primeiros são os slots, numerados de 1 a 6. A interface conta os racks na ordem em que encontra eles pelo cabo, o mais perto primeiro.

O slot 1 dá 8 crafts de uma vez, o slot 2 dá 16, e cada um depois dele dá o dobro do anterior, até os 256 do slot 6. Os seis juntos dão 504 crafts de uma vez, e nos slots 5 e 6 só o Integra Phi 9000 serve. Um supercomputador não passa de seis slots, então, se você quiser mais crafts, monte um segundo, com a própria Interface HBW dele. E enquanto um trabalho está usando um nó, o slot desse nó não dá crafts.

O MAPA DO CLUSTER, no Gerenciador de Cluster, mostra cada slot e o estado dele ([](jsc:cluster_manager)).

Table: O que um slot mostra

| O slot mostra | O que significa |
| --- | --- |
| SEM PLACA PHI | O nó não tem Phi. |
| PHI FRACO | O Phi só serve para os slots antes deste. |
| BAIA DESLIGADA | A baia do nó está desligada, ou o nó ainda não é um computador completo. |
| EM TRABALHO | Um trabalho do Slurry está usando o nó. O slot volta a dar crafts quando o trabalho termina ([](jsc:slurry)). |
| SEM NÓ | Não tem nó nesse slot. |

Ali o supercomputador aparece ONLINE quando a interface dele está numa rede e pelo menos um slot dá crafts. Sem nenhum Phi ele aparece OFFLINE, mas faz os trabalhos do mesmo jeito.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova: primeiro o rack, depois o nó dele, e por fim o coprocessador.

```recipes
type: jsc:standard_electronics
making: jsc:supercomputer_rack
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_supercomputer_rack
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_supercomputer_rack
```

```recipes
type: jsc:standard_electronics
making: jsc:supercomputer_node
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_supercomputer_node
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_supercomputer_node
```

```recipes
type: jsc:standard_electronics
making: jsc:phi_5100
```

## Se algo der errado

> [!PROBLEM] O nó diz que não está em rede nenhuma.
> Passe o mouse no nó, na janela do rack, que ele diz o que falta. "O cabo de alta computação dele não chega a nenhuma Interface HBW" quer dizer que o cabo que sai da traseira do rack não termina numa interface, ou que ele mistura dois tipos de cabo. "A Interface HBW dele não está em rede nenhuma" quer dizer que o backbone não liga a interface ao Mainframe.

> [!PROBLEM] O cabo do meu monitor ou da minha unidade não se liga ao rack.
> O Rack de Supercomputador não aceita Cabo Periférico. Encoste o monitor e a unidade no rack.

> [!PROBLEM] O monitor diz que o rack contém vários computadores.
> Monte um KVM Switch no rack, numa unidade livre, e escolha o nó na barra dele ([](jsc:kvm_switch)).

> [!PROBLEM] O nó está ligado, mas o monitor diz que a placa-mãe dele não tem firmware.
> A placa saiu em branco da Bancada de Eletrônica. Passe ela, ou o nó inteiro, por uma Pré-Instaladora ([](jsc:computer_making_machines)). Ela também grava um sistema num disco solto, para você pôr na baia do nó.

> [!PROBLEM] Uma baia não liga.
> O rack não tem energia para o nó, ou ainda está quente demais depois de um desligamento térmico. Leve energia a qualquer bloco dele, ou espere ele esfriar ([](jsc:rack_cooling_and_heat)).

> [!PROBLEM] Os nós ficam lentos quando trabalham.
> O rack está mais quente do que o ar dá conta. Leve água até ele ([](jsc:liquid_cooling)).

> [!PROBLEM] O supercomputador não está ONLINE.
> Confira os slots: pelo menos um precisa ter um nó montado, com um Phi que sirva ali e com a baia ligada.

> [!PROBLEM] Um slot mostra PHI FRACO.
> Use um Phi que sirva para um slot tão alto.

> [!PROBLEM] Um nó depois do sexto não soma nada.
> Para os crafts só contam os seis primeiros nós, na ordem dos racks, de cima para baixo. Então coloque primeiro os que você quer usar. Os outros continuam fazendo os trabalhos.

> [!PROBLEM] Um Rack de Supercomputador não se liga ao backbone.
> Ele só aceita o cabo de malha. Ligue o rack a uma Interface HBW com esse cabo, e a interface ao backbone ([](jsc:hbw_interface)).

> [!SEE] jsc:server_racks, jsc:hbw_interface, jsc:liquid_cooling, jsc:slurry, jsc:cluster_manager
