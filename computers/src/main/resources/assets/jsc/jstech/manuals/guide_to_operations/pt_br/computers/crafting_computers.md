---
section: computers
order: 51
icon: jsc:crafting_computer
shows: [jsc:crafting_computer]
covers_family: jsc:crafting_computers
---
# Computadores de Crafting

O Computador de Crafting é um computador que serve para craftar coisas para a rede. Ele roda as receitas da crafting table sozinho, e comanda as máquinas que fazem o resto por meio de [Interfaces de Crafting](jsc:crafting_interfaces).

Ele só crafta com uma Placa de Crafting dentro: sem uma, ele não realiza nenhum craft. A placa define quantas Interfaces de Crafting ele comanda, e guarda os [padrões](jsc:patterns) de crafting table na própria memória, então eles se mudam com a placa ([](jsc:crafting_cards)).

Para montar, basta montar ele como se fosse um computador pessoal normal, mas ele leva um componente extra, a placa de crafting: sem ela, nenhum crafting irá funcionar ([](jsc:personal_computers)). Como no Computador Pessoal, cada era tem o seu, e da era Standard à era Exa ele vem num gabinete simples, num de Alto Desempenho e num Estético.

```scene
{"blocks": [{"state": "jsc:crafting_computer[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Um Computador de Crafting. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

Ele aceita os mesmos tipos de peça que o Computador Pessoal. A {{table}} mostra o que um Computador de Crafting tem.

```table
{"caption": "O que um Computador de Crafting tem", "rows": [[{"words": "Placa-mãe"}, {"literal": "1"}], [{"words": "Processadores"}, {"literal": "1"}], [{"words": "Memória"}, {"literal": "4"}], [{"words": "Placas de expansão, contando a Placa de Crafting"}, {"literal": "4"}], [{"words": "Discos"}, {"literal": "2"}], [{"words": "Fonte de alimentação"}, {"literal": "1"}], [{"words": "Baias de unidades"}, {"words": "até 2, conforme a era"}]]}
```

Como dito anteriormente, a placa de crafting é essencial para o computador de crafting: sem ela, não é possível craftar nada. Ela guarda craftings para crafting table em uma pequena memória ROM e comanda as interfaces de crafting conectadas ao computador de crafting. A era da Placa de Crafting importa nesta conta toda, ela define quantas Interfaces de Crafting ele consegue utilizar, e quantos padrões a memória dele guarda:

Table: Placas de Crafting por era

| Era | Interfaces de Crafting | Padrões na placa |
| --- | --- | --- |
| Vintage | 2 | 2 |
| Legacy | 4 | 4 |
| Transition | 5 | 5 |
| Standard | 6 | 6 |
| Advanced | 8 | 8 |

Várias placas no mesmo computador somam, então duas placas da era Standard comandam 12 interfaces e guardam 12 padrões. A velocidade delas também soma, e ela faz diferença: as peças de uma era nova dão bastante trabalho para o computador que crafta elas, ou que comanda as máquinas que fazem elas ([](jsc:crafting_cards)). Para começar, um Computador de Crafting basta. Já uma rede que faz muita coisa da própria era pede vários.

A Quince faz os seus próprios computadores de crafting, nos gabinetes dos Russet Pro e do Russet Studio. Cada um aceita só a sua própria Placa Lógica Quince, e não tem baias de unidades ([](jsc:quince_computers)).

## Os programas que ele precisa ter

Para utilizar o computador de crafting, após ter uma placa de crafting instalada e um sistema operacional com janelas instalado, o computador de crafting precisa de dois programas, o Gerenciador de Crafting e o Estúdio de Patterns, ambos da Autodeck, que podem ser encontrados em estruturas no mundo. Eles vêm em CD: procure nos baús das construções abandonadas da era Legacy ([](jsc:abandoned_buildings)), ou compre de um aldeão Programador ([](jsc:computer_villagers)). Estes dois programas são cruciais para gravar craftings, mover eles para placas de crafting, gerenciar interfaces de crafting e muito mais, veja mais detalhadamente na seção dedicada de cada um ([](jsc:crafting_manager), [](jsc:pattern_studio)).

O sistema com janelas pode ser o Frames XP ou mais novo, ou uma área de trabalho de Linux, FreeBSD ou UNIX ([](jsc:the_systems)). O Gerenciador de Crafting só instala num Computador de Crafting, já o Estúdio de Patterns roda em qualquer computador, então dá para escrever os padrões no seu PC e levar eles prontos.

## Como colocar e conectar

A montagem dele funciona como a de um computador pessoal normal ([](jsc:personal_computers)). Depois, para usar ele, você deve:

1. Levar energia a qualquer face dele, com qualquer cabo que traga energia ([](jsc:power_supplies)).
2. Ligar um monitor a ele com um Cabo Periférico, ou encostar o monitor bem nele ([](jsc:monitors)).
3. Ligar o cabo de acesso da era dele, ou de uma era mais antiga, na traseira dele, e levar esse cabo até um roteador, para que ele fique na rede de um Mainframe ([](jsc:first_network)). Ou então ter uma placa wireless compatível com ele e conectar ele por wi-fi à rede ([](jsc:wireless)).
4. Colocar uma Placa de Crafting em um dos slots de expansão dele ([](jsc:crafting_cards)).
5. Passar o Cabo de Crafting de qualquer face dele até as Interfaces de Crafting das suas máquinas ([](jsc:crafting_interfaces)).
6. Instalar um sistema com janelas e os dois programas ([](jsc:installing), [](jsc:programs)).
7. Abrir o Gerenciador de Crafting no monitor e carregar os padrões ([](jsc:crafting_manager)).

Deu certo quando a aba Interfaces do Gerenciador de Crafting mostra as suas máquinas, e um pedido de crafting feito na rede começa a andar ([](jsc:asking_for_a_craft)).

O Computador de Crafting da Quince no gabinete do Russet Studio só aceita os cabos periféricos por trás, e o botão de energia dele também fica atrás; os dos gabinetes dos Russet Pro aceitam cabos como este ([](jsc:quince_computers)).

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). A receita leva um Computador Pessoal da mesma era, vazio, e uma Placa de Crafting. Essa placa é gasta na receita, então faça mais uma para colocar dentro dele. Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_crafting_computer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_crafting_computer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_crafting_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:crafting_computer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_crafting_computer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_crafting_computer
```

## Se algo der errado

> [!PROBLEM] Ele não crafta nada.
> Ele não tem uma Placa de Crafting, ou ele está desligado. Coloque uma placa nele, ligue ele, e certifique-se de que ele possui todos os programas necessários.

> [!PROBLEM] Um padrão de crafting table sumiu.
> Ele fica na placa. Foi junto com a placa para outro computador, então coloque a placa de volta.

> [!PROBLEM] Ele comanda menos máquinas do que as que você ligou a ele.
> O número de Interfaces de Crafting que cada placa comanda depende da era dela (a {{table:-1}}). Coloque outra placa, ou uma placa de uma era mais nova: as placas de um computador se somam ([](jsc:crafting_cards)).

> [!PROBLEM] Ele não está na rede, embora o cabo encoste nele.
> Ele só aceita a rede na traseira, pelo cabo de acesso da era dele ou de uma mais antiga. Leve esse cabo até um roteador ([](jsc:routers)).

> [!PROBLEM] O Gerenciador de Crafting não instala.
> Ele só instala num Computador de Crafting, e num sistema com janelas do Frames XP em diante. O MC-DOS e o Frames 95 não servem ([](jsc:the_systems)).

> [!SEE] jsc:autocrafting
