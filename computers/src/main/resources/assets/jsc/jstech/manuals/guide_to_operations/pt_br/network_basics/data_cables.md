---
section: network_basics
order: 97
icon: jsc:ethernet_cable
shows: [jsc:ethernet_cable, jsc:gigabit_cable, jsc:fibre_cable]
covers_family: jsc:data_cables
---
# Cabos de dados

Os cabos de dados são a própria rede: o que eles ligarem a um Mainframe passa a estar na rede dele. Eles se dividem em linhas, cada uma com uma função, e cada linha tem um cabo para cada era em que existe:

```table
{"caption": "As linhas", "rows": [[{"words": "Acesso"}, {"words": "Leva os computadores pequenos até um roteador"}], [{"words": "Backbone"}, {"words": "Junta os roteadores, o Mainframe e os racks"}], [{"words": "Longa distância"}, {"words": "Junta duas redes, de gateway a gateway"}], [{"words": "Alta computação"}, {"words": "Leva os nós de um supercomputador até a Interface HBW dele"}], [{"words": "Crafting"}, {"words": "Leva um Computador de Crafting até as peças que alimentam as máquinas dele"}]]}
```

Como cada era tem os seus cabos, aqui vai o nome de todos:

Table: O cabo de cada linha, por era

| Era | Acesso | Backbone | Longa distância | Alta computação |
| --- | --- | --- | --- | --- |
| Vintage | Cabo Coaxial Fino | Cabo Coaxial Grosso | Linha Telefônica | nenhum |
| Legacy | Cabo Ethernet | Cabo HBW | Linha Dedicada | nenhum |
| Transition | Cabo Cat 5e | Cabo 10GBASE-CX4 | Linha T3 | Cabo InfiniBand |
| Standard | Cabo Gigabit Ethernet | Cabo de Fibra Óptica | Cabo VLDC | Cabo de Alta Computação |
| Advanced | Cabo Cat 6a | Cabo de Fibra OM5 | Cabo de Fibra Escura | Cabo OSFP |
| Exa | Cabo Cat 8 | Cabo de Fibra CPO | Cabo de Fibra de Núcleo Oco | Cabo Photonic Link |

A exceção é a linha de crafting: ela tem um cabo só, o Cabo de Crafting, que serve para todas as eras.

Para a primeira rede, você só precisa de dois: o de acesso e o de backbone, da mesma era ([](jsc:first_network)). Os outros ficam para quando você tiver duas redes para juntar ([](jsc:wan_gateways)), um supercomputador ([](jsc:supercomputers)) ou um Computador de Crafting ([](jsc:crafting_interfaces)).

A {{table}} mostra até onde cada linha chega:

```table
source: jsc:line_reach
caption: Até onde vai um trecho de cada linha, em cabos
heads: Linha | Vintage | Legacy | Transition | Standard | Advanced | Exa
```

Repare que o Cat 8, da Exa, chega menos longe que o Cat 6a, da Advanced. É assim na vida real também: o Cat 8 de verdade vai até 30 metros, e o Cat 6a até 100. Essa é a única linha em que o cabo mais novo tem alcance menor.

E esta é a velocidade de cada uma:

```table
source: jsc:line_speed
caption: Quantos itens por tick cada linha move
heads: Linha | Vintage | Legacy | Transition | Standard | Advanced | Exa
```

Velocidade e alcance contam, os dois. Um trecho mais longo que o alcance não leva nada, então tudo o que só está ligado por ele fica fora da rede. Para não errar, passe o mouse em cima do cabo no inventário: a dica diz até onde um trecho dele chega e o que faz o alcance começar de novo.

Na hora de passar o cabo, conte os blocos do trecho e compare com o alcance. Cada repetidor ou roteador no caminho zera essa conta.

Duas linhas têm uma regra só delas. A partir da Standard, o backbone é de fibra, e a fibra só anda em linha reta: para fazer uma curva, você precisa de um roteador óptico ([](jsc:routers)). Já a linha de longa distância liga exatamente duas pontas e não divide o bloco com nenhum outro cabo.

A fibra também é exigente com as máquinas. Em um Mainframe, um Computador de Gerenciamento de Cluster ou um Computador Gateway WAN, ela só entra se a máquina tiver uma Placa de Rede Óptica ([](jsc:expansion_cards)). Em um Rack de Servidores, só entra por uma Interface de Fibra Óptica montada nele ([](jsc:rack_equipment)). As placas-mãe da Exa já vêm com a porta óptica, então uma máquina com uma delas aceita a fibra sem placa nenhuma.

## Passando um cabo

O cabo é colocado como um bloco: clique em uma face, e ele ocupa o bloco ao lado dela. Se você clicar em um bloco de cabos que ainda tenha lugar, o cabo entra nesse mesmo bloco, como mais um fio. Para começar um bloco novo mesmo assim, clique agachado. Ao quebrar um bloco de cabos, só sai o fio que você está olhando, que volta para você, e o bloco só some quando sai o último ([](jscore:cable_block)). Para mudar como um fio se liga ao bloco do lado, use a Chave Inglesa Básica ([](jscore:basic_wrench)).

Se o trecho for longo, não precisa colocar um por um. Depois do primeiro cabo, continue segurando o botão e olhe na direção em que o trecho deve ir: um contorno mostra o caminho, branco onde o cabo cabe e vermelho onde há algo na frente. Quando você solta o botão, os cabos que estão na sua mão são colocados ao longo dele. A linha acima da hotbar diz quantos foram colocados e, se parou no meio, onde e por quê.

Um cabo de dados só se liga a uma máquina pelas faces que aceitam a linha dele:

Table: Onde cada máquina recebe o cabo de dados

| Máquina | Faces | Linhas |
| --- | --- | --- |
| Roteador | As seis | Acesso e backbone |
| Roteador Óptico | As seis | A fibra do backbone |
| Repetidor | As seis | Todas, menos a de longa distância |
| Access Point Sem Fio | A face em que está preso ou, na mesa, a parte de trás | Acesso |
| Mainframe | Qualquer face dos blocos dele | Backbone |
| Rack de Servidores | A parte de trás | Backbone |
| Computador Pessoal | A parte de trás | Acesso |
| Computador de Crafting | A parte de trás | Acesso e crafting |
| Computador de Gerenciamento de Cluster | A parte de trás | Acesso e backbone |
| Computador Gateway WAN | Qualquer face dos blocos dele | Backbone e longa distância |

Dois deles separam as linhas por face. O Computador de Crafting aceita a linha de crafting em qualquer face, e o Computador Gateway WAN só aceita a de longa distância nas quatro portas de trás.

É por isso que um computador pequeno nunca se liga direto no Mainframe: ele vai até um roteador, e o roteador vai até o backbone. Lembre também que uma máquina aceita os cabos da era dela e das mais antigas, nunca os de uma era mais nova.

## Como fazer

Cada era faz os seus cabos na bancada dela ([](jsc:electronics_workbench)). Aqui está a receita do cabo de acesso de cada era, da mais antiga à mais nova. Os das outras linhas também saem da bancada da era deles. O Técnico de TI também vende cabos de rede, de oito em oito ([](jsc:computer_villagers)).

```recipes
type: jsc:vintage_electronics
making: jsc:thin_coax_cable
```

```recipes
type: jsc:legacy_electronics
making: jsc:ethernet_cable
```

```recipes
type: jsc:transition_electronics
making: jsc:cat5e_cable
```

```recipes
type: jsc:standard_electronics
making: jsc:gigabit_cable
```

```recipes
type: jsc:advanced_electronics
making: jsc:cat6a_cable
```

```recipes
type: jsc:exa_electronics
making: jsc:cat8_cable
```

## Se algo der errado

> [!PROBLEM] A fibra não faz a curva.
> A partir da Standard, a fibra só anda em linha reta. Coloque um roteador óptico no ponto da curva.

> [!PROBLEM] Depois de um certo ponto, o trecho não leva mais nada.
> Ele passou do alcance do cabo. Coloque um repetidor ou um roteador no meio, para a conta começar de novo ([](jsc:routers)).

> [!PROBLEM] O cabo encosta na máquina, mas não se liga a ela.
> Aquela face não aceita a linha dele. O computador só recebe a linha de acesso por trás, o Rack de Servidores só recebe o backbone por trás, e o Mainframe só aceita backbone. Quando a máquina tem um lado certo para aquele cabo, a linha acima da hotbar diz qual é. Leve o cabo até ele, ou passe por um roteador.

> [!PROBLEM] Dois cabos da mesma linha se encostam, mas a rede não passa de um para o outro.
> Ou eles são de eras diferentes, ou estão tingidos de cores diferentes. Duas eras só se encontram em um roteador ou repetidor da mais nova ([](jsc:routers)), e dois cabos de cores diferentes não se ligam quando se encostam ([](jsc:data_cable_colours)).

> [!PROBLEM] Você não consegue descobrir onde a rede para.
> No Mainframe, a aba Dispositivos do Gerenciador de Rede diz por que uma máquina está sem ligação: o trecho é longo demais, ou a fibra dobra, e em que lugar ([](jsc:network_manager)).

> [!PROBLEM] O cabo entra no bloco de cabos em que você clicou, e não no bloco ao lado.
> Aquele bloco ainda tinha lugar, então o cabo entrou nele como mais um fio. Clique agachado para começar um bloco novo.
