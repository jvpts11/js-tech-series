---
section: computers
order: 53
icon: jsc:wan_gateway
shows: [jsc:wan_gateway]
covers_family: jsc:wan_gateways
---
# Computadores Gateway WAN

O Computador Gateway WAN junta dois lugares longe demais um do outro para um cabo comum. Fica um em cada ponta de uma linha de longa distância, e é por eles que a sua rede chega até outra base, ou trabalha com a rede de um amigo.

É um computador como qualquer outro: leva placa-mãe, processadores, memória, fonte e discos, e roda um sistema. O que faz dele um gateway são as Placas de Interface WAN e o programa que roda nele, o Nouvell BorderLink.

> [!DEFINE] Computador Gateway WAN
> O computador que fica em cada ponta de uma linha de longa distância, com uma porta de linha para cada Placa de Interface WAN.

> [!DEFINE] Placa de Interface WAN
> A placa que faz funcionar uma porta de um Computador Gateway WAN, para a linha de longa distância da era dela e das mais antigas.

> [!DEFINE] Nouvell BorderLink
> O serviço do próprio Computador Gateway WAN, que cuida das linhas de longa distância e diz o que cada outra ponta pode fazer aqui.

## Como juntar dois lugares

Você precisa de tudo isto duas vezes, uma em cada ponta:

1. Coloque um gateway em cada lugar, dê a ele as peças e a energia ([](jsc:power_supplies)), e ligue ele ao backbone da rede dali.
2. Coloque em cada um uma Placa de Interface WAN para a mesma linha ({{table}}).
3. Encaixe um Módulo de E/S e um Módulo de Console em cada um, para ver e usar ele ([](jsc:mainframe_modules)), e instale um sistema, e depois o Nouvell BorderLink ([](jsc:installing), [](jsc:programs)). Ele é um programa da era Vintage: o disquete aparece nas construções abandonadas dessa era, e um Programador também pode vender ([](jsc:abandoned_buildings), [](jsc:computer_villagers)).
4. Passe o cabo de longa distância de uma porta de um gateway até uma porta do outro ([](jsc:data_cables)).
5. Abra o BorderLink em qualquer um dos dois. A porta mostra ATIVA, e a luz em cima dela fica verde.

Table: As linhas de longa distância

| Era | Linha | A placa dela | Quanto leva | Até onde vai |
| --- | --- | --- | --- | --- |
| Vintage | Linha Telefônica | Placa de Modem | 1 item por tick | 2.000 cabos |
| Legacy | Linha Dedicada | Placa T1 | 8 itens por tick | 5.000 cabos |
| Transition | Linha T3 | Placa T3 | 24 itens por tick | 7.500 cabos |
| Standard | Cabo VLDC | Placa VLDC | 64 itens por tick | 10.000 cabos |
| Advanced | Cabo de Fibra Escura | Placa de Transporte Óptico | 256 itens por tick | 20.000 cabos |

A porta e a placa aceitam a linha da era delas e todas as mais antigas, então quem escolhe a linha é o gateway mais antigo dos dois. A Exa tem uma linha própria, o Cabo de Fibra de Núcleo Oco, e as portas dela aceitam esse cabo, só que não há placa para ele: um gateway da Exa usa as placas e as linhas das eras anteriores. Já a placa que é só dela, a Interdimensional Communication Interface, faz outra coisa: chega até outra dimensão ([](jsc:interdimensional_links)).

## Como colocar

O gateway é um bloco mais largo que um Mainframe: quatro blocos de largura, dois de altura e dois de profundidade. Olhando de frente, coloque ele no chão, na fileira da frente, no segundo lugar a partir da esquerda. Se os 4 por 2 por 2 blocos estiverem livres, o gabinete se forma. Se não estiverem, o item continua na sua mão, e umas partículas marcam os lugares ocupados.

Há um gateway para cada era: o Computador Gateway WAN (Standard), o Vintage, o Legacy, o Transition, o Advanced e o Exa. Cada um usa uma placa-mãe MTX da era dele, como um Mainframe, e o da Exa fica no gabinete do Mainframe IMB Exa. A {{table}} mostra o que cabe num gateway.

```table
{"caption": "O que cabe num gateway", "rows": [[{"words": "Placa-mãe"}, {"literal": "1 MTX"}], [{"words": "Processadores"}, {"words": "até 4"}], [{"words": "Memória"}, {"words": "até 8"}], [{"words": "Placas de expansão"}, {"words": "até 6, sendo até 4 Placas de Interface WAN"}], [{"words": "Discos"}, {"words": "até 4"}], [{"words": "Fonte de alimentação"}, {"literal": "1"}]]}
```

Não economize nos processadores: o que passa por tick é o menor entre o que a linha leva e o que os processadores do gateway dão conta.

O gateway entra na rede do lugar pelo backbone, por qualquer face, como um Mainframe, e só aceita fibra com uma Placa de Rede Óptica ([](jsc:expansion_cards)). Pela linha de longa distância ele nunca entra numa rede: essa linha vai para a outra ponta. A energia pode chegar por qualquer face de qualquer bloco do gabinete, com qualquer cabo que traga energia. Você usa o BorderLink no Módulo de Console, que encaixa do lado dele como num Mainframe, e os outros módulos somam discos, placas, memória e energia do mesmo jeito ([](jsc:mainframe_modules)). O gateway da Quince não aceita módulos: nele você encosta um monitor, ou liga um com o Cabo Periférico ([](jsc:monitors)).

As quatro portas de longa distância ficam atrás, uma no meio de cada bloco de baixo, numeradas de 1 a 4 da esquerda para a direita, para quem está atrás dele. O número está escrito em cima de cada porta, com uma luz do lado: verde com a linha ativa, vermelha com ela caída e apagada quando não há placa. A primeira Placa de Interface WAN faz funcionar a porta 1, a segunda, a porta 2, e assim por diante, então uma porta sem placa não faz nada.

A frente também mostra as linhas: há um módulo para cada placa, com o número da porta numa plaquinha em cima e as luzes descendo pela frente, e uma tampa lisa onde não há placa.

```scene
{"balloons": [{"detail": "Um para cada Placa de Interface WAN, com as luzes da linha na frente.", "number": 1, "part": {"box": [0, 6, 11, 13, 16, 13], "x": 18, "y": 0, "z": 16}, "text": "Módulos de linha"}, {"detail": "Clique nele para ligar ou desligar o gateway.", "number": 2, "part": {"box": [7, 3, 14, 9, 6, 16], "x": 16, "y": 0, "z": 16}, "text": "Botão de energia"}, {"detail": "Mostram que ele está rodando, que está numa rede e quando tem algum defeito.", "number": 3, "part": {"box": [0, 9, 14, 11, 11, 16], "x": 17, "y": 1, "z": 16}, "text": "Luzes de estado"}], "blocks": [{"data": "{VisualSystems:0,VisualFlags:15,Lines:37}", "state": "jsc:wan_gateway[facing=south,optical=false]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=1]", "x": 18, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=2]", "x": 17, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=3]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=4]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 15}], "caption": "Um Computador Gateway WAN Standard rodando, com três Placas de Interface WAN: duas linhas ativas e uma caída. Arraste para girar.", "height": 130}
```

O botão de energia fica na soleira, no meio do bloco que você colocou, e um clique nele liga ou desliga o gateway. Clicando em qualquer outro lugar do gabinete abre a tela de montagem, e agachado o clique abre ou fecha o painel de serviço. A {{table}} diz o que essa tela mostra.

Table: A tela de montagem

| Parte | O que mostra |
| --- | --- |
| CAPACIDADE (it/t) | Quantos itens por tick os processadores dão conta, somados. |
| LINHAS | Quantas linhas estão ativas, entre as portas com placa, como "2 / 3 ATIVAS". |
| REDE | VINCULADO quando ele está numa rede. |
| INÍCIO AUTO | Liga o gateway sozinho quando a montagem está completa. |
| Luzes de LINHAS 1 a 4 | A linha de cada porta: verde quando ativa, vermelha quando caída, apagada sem placa. |
| PWR, DISCO e REDE | Três luzes: energia, disco e rede. |

Quando você quebra um gateway, ele volta como item, e as peças que estavam nele caem no chão.

## O que uma linha faz

Isso depende de onde estão os Mainframes. Com um Mainframe de um lado só, a linha estende a rede dele até o outro lugar: os computadores, racks e cabos de lá entram nela, como se um cabo comum ligasse tudo. Com um Mainframe de cada lado, as duas redes se federam: elas continuam sendo duas, cada uma com o seu armazenamento, e uma trabalha com a outra até onde a outra deixar.

> [!DEFINE] Extensão
> Uma linha de longa distância com um Mainframe de um lado só: a rede passa por ela e chega até o outro lugar.

> [!DEFINE] Federação
> Uma linha de longa distância com um Mainframe de cada lado: as redes continuam sendo duas, e trabalham juntas até onde cada uma permite.

A linha fica ativa enquanto os gateways das duas pontas rodam o Nouvell BorderLink, as duas portas estão ligadas e as duas placas aceitam aquela linha. Um trem que leva um gateway também federa a rede dele com a da estação enquanto está parado na plataforma, e se separa quando parte.

## O BorderLink

O Nouvell BorderLink é o serviço do próprio gateway, com uma versão para cada era. Sem ele, nenhuma linha funciona. Numa área de trabalho ele é uma janela; no MC-NET ele ocupa a tela inteira, com Portas, Log e Console na lateral; e no prompt o comando borderlink faz as mesmas coisas ([](jsc:fed_borderlink_command)).

Ele lista as quatro portas: qual é a linha, qual é o gateway da outra ponta, o que a linha faz e se ela está ativa. Escolha uma porta para ver o que a outra ponta pode fazer aqui, se a porta retransmite para outras redes e se ela está ligada. Aperte Aplicar para mandar as mudanças para o gateway.

```drawing jsc:desktop 97 A janela do BorderLink num gateway Standard.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:borderlink","x":6,"y":6,"w":330,"h":200,"example":"ports"}],"zoom":1.5}
```

É cada porta que decide o que a rede da outra ponta pode fazer aqui. Uma porta nova só deixa a outra rede ver, e mais nada. Retransmitir deixa as redes que estão atrás da outra ponta passarem por esta, até três linhas de distância. O resto são direitos, e você define cada um neste gateway, na porta por onde a outra rede chega. A {{table}} mostra quais são.

Table: O que uma porta deixa a outra rede fazer aqui

| Direito | A palavra dele no prompt | O que ele permite |
| --- | --- | --- |
| Ver os nossos itens | `see` | Ver o que esta rede guarda, sem mexer em nada. |
| Pegar itens | `take` | Tirar itens do armazenamento desta rede. |
| Enviar itens | `send` (ou `receive`) | Mandar itens para o armazenamento desta rede. |
| Craftar aqui | `craft` | Mandar craftar itens aqui, e eles ficam aqui mesmo. |
| Abastecer as encomendas dela | `fill` | Completar as encomendas dela com o estoque desta rede, no que faltar. |
| Craftar para as encomendas dela | `craftfor` | Mandar craftar aqui o que as encomendas dela pedem e nenhuma rede tem. |
| Guardar o excedente dela | `store` | Guardar aqui o que não coube lá. |
| Chamar nossos servidores | `call` | Usar os servidores desta rede nos programas dela, como os sites e as áreas de trabalho remotas. |

Os direitos valem num sentido só: para as duas redes pegarem itens uma da outra, ligue o take nos dois gateways. No prompt do gateway, você liga um com `borderlink port 2 fill on`, ou desliga com `off` no lugar de `on`: o número da porta, a palavra do direito, e por fim on ou off. `borderlink port 2` sozinho mostra o que aquela porta permite.

## Como usar uma rede federada

A rede federada aparece na aba Federated do programa Rede, numa visão só dela ([](jsc:network_interactor)). Ali você traz itens dela para o seu computador, solta um pack na grade para mandar para lá, e pede para ela craftar alguma coisa, que fica guardada lá. Tudo isso atravessa a linha como uma Operação, na velocidade da linha mais lenta do caminho, e a aba Operations diz em que pé está.

Quando você manda algo e a outra rede não tem espaço para tudo, só sai do seu armazenamento o que cabe lá, e ela avisa. Se não couber nada, nada sai, e a Operação falha dizendo que o armazenamento da outra rede está cheio.

A IQL também manda coisas da sua rede para a outra. `MOVE ALL TO NETWORK 'MainNetwork'` manda tudo, `MOVE ALL iron_ingot TO NETWORK 'MainNetwork'` manda tudo de um item, e `MOVE 64 iron_ingot TO NETWORK 'MainNetwork'` manda só aquela quantidade. O nome da rede é o que aparece na aba Federated. Cada item vai como uma Operação separada, que só tira os itens do armazenamento quando começa a atravessar e devolve o que não couber do outro lado.

Se a linha cair no meio do caminho, os itens que estavam atravessando se perdem, quando o servidor está configurado para perder itens quando a rede se divide. Quando não está, a Operação espera a linha voltar. E, se os chunks da outra ponta não estão carregados, a Operação também espera por eles.

## Encomendas pela linha

Três direitos funcionam sozinhos, sem ninguém pedir: Abastecer as encomendas dela, Craftar para as encomendas dela e Guardar o excedente dela. Eles fazem diferença quando uma encomenda, como um craft, precisa de mais do que a rede tem.

Quando falta alguma coisa para uma encomenda, a rede completa com o estoque das redes federadas que deixam, na ordem das portas: a primeira porta é consultada primeiro. O que nenhuma delas tem é craftado na primeira que crafta para as encomendas dela e sabe fazer aquilo, e depois é trazido para cá. A encomenda começa na hora e vai esperando o que chega, e se uma rede cair ela falha e diz o motivo. Vale o mesmo para um CRAFT digitado no prompt ou escrito em IQL ([](jsc:iql_craft)) de algo que nada na sua rede faz.

Com um supercomputador, a sua rede nem espera faltar alguma coisa. Ela passa uma parte dos crafts grandes para as redes que craftam para as encomendas dela, e todas trabalham neles ao mesmo tempo ([](jsc:supercomputers)).

Quando a sua rede fica sem espaço nenhum para itens, o excedente vai para a primeira rede federada que aceita guardar e que tem lugar. O que também não couber lá volta, e não é passado para uma terceira.

Isso tudo atravessa a linha como as Operações FETCH, do que é trazido, e STORE, do que é guardado lá ([](jsc:operations_catalogue)). Cada uma aparece na aba Operations das duas redes, uma linha para cada busca e para cada craft feito do outro lado. Na sua rede, a linha de uma parte diz de qual craft ela é, como "parte do CRAFT a1b2c3".

## Os gateways dos fabricantes

Os fabricantes têm os gateways deles, cada um com a cara da marca e com a placa-mãe de servidor da marca naquela era, então ele roda o sistema da casa. De resto, funcionam como qualquer outro. A {{table}} mostra quais são.

Table: Os gateways dos fabricantes

| Gateway | Era | A placa-mãe dele |
| --- | --- | --- |
| Sun Netra T1 | Vintage | A placa UPA da Ultra 60 |
| Sun Netra 240 | Legacy | A placa do UltraSPARK IIIi |
| Sun Netra T2000 | Transition | A placa Niagara |
| Prophet Netra SPARC T4-1 | Standard | A placa SPARC T da Prophet |
| Prophet Netra SPARC S7-2 | Advanced | A placa SPARC M da Prophet |
| Pakard Integrum cx2600 | Legacy | A placa zx1 |
| Pakard Integrum cx2620 | Transition | A placa zx2 |
| Pakard Integrum cx2800 i2 | Standard | A placa Boxboro ou a i4 |
| Pakard Integrum cx2800 i6 | Advanced | A placa i6 |
| Computador Gateway WAN Quince | Transition, Standard e Advanced, um em cada | A Placa Lógica Quince do Mainframe da era dele |

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_wan_gateway
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_wan_gateway
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_wan_gateway
```

```recipes
type: jsc:standard_electronics
making: jsc:wan_gateway
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_wan_gateway
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_wan_gateway
```

## Se algo der errado

> [!PROBLEM] O gateway não se forma.
> Libere todo o espaço de 4 por 2 por 2 blocos e coloque de novo. As partículas mostram o que está no caminho.

> [!PROBLEM] Uma Placa de Interface WAN não entra num Mainframe nem num Computador Pessoal.
> Só um Computador Gateway WAN aceita essa placa.

> [!PROBLEM] A quinta Placa de Interface WAN não entra.
> São quatro portas, então são quatro placas. Use os outros slots para outro tipo de placa.

> [!PROBLEM] Uma linha não sai do vermelho.
> Veja se o gateway está ligado, se o cabo está na porta certa e se a placa é tão nova quanto a linha. Os dois gateways têm que estar rodando o BorderLink, com a porta ligada.

> [!PROBLEM] A linha está ativa, mas nenhuma rede vê os itens da outra.
> Elas só se federam com um Mainframe de cada lado. Se for esse o caso, veja no BorderLink do gateway de lá o que a porta dele deixa a sua rede fazer.

> [!PROBLEM] Um Mainframe do outro lado de uma extensão não dá conflito de rede.
> É assim mesmo: isso vira uma federação. Só dá conflito quando os dois Mainframes estão no mesmo lugar.

> [!PROBLEM] Falta item para uma encomenda, e ela não usa a outra rede.
> Quem decide é o gateway de lá. No BorderLink dele, ligue `fill` na porta para ele completar as encomendas com o estoque dele, e `craftfor` para ele craftar para elas.

> [!PROBLEM] O seu excedente não é guardado na outra rede.
> No BorderLink do gateway de lá, ligue `store` na porta. A outra rede também precisa ter espaço.

O Guia do Administrador do BorderLink explica tudo isso a fundo ([](jsc:fed_overview)).

> [!SEE] jsc:mainframes, jsc:expansion_cards, jsc:network_interactor, jsc:operations_catalogue
