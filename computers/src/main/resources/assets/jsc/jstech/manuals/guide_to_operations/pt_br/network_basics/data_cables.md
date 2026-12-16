---
section: network_basics
order: 97
icon: jsc:ethernet_cable
shows: [jsc:ethernet_cable, jsc:gigabit_cable, jsc:fibre_cable]
covers_family: jsc:data_cables
---
# Cabos de dados

Os cabos de dados são a própria rede. Eles vêm em linhas conforme a função que cumprem, e cada linha tem um cabo para cada era em que existe:

```table
{"caption": "As linhas", "rows": [[{"words": "Acesso"}, {"words": "Computadores pequenos até um roteador"}], [{"words": "Backbone"}, {"words": "Roteadores, o Mainframe e os racks"}], [{"words": "Longa distância"}, {"words": "Duas redes, gateway a gateway"}], [{"words": "Alta computação"}, {"words": "Os nós de um supercomputador até a sua Interface HBW"}], [{"words": "Fabricação"}, {"words": "Um Computador de Fabricação até as peças que alimentam as suas máquinas"}]]}
```

Cada linha tem um cabo próprio em cada era:

Table: O cabo de cada linha, por era

| Era | Acesso | Backbone | Longa distância | Alta computação |
| --- | --- | --- | --- | --- |
| Vintage | Cabo Coaxial Fino | Cabo Coaxial Grosso | Linha Telefônica | nenhum |
| Legacy | Cabo Ethernet | Cabo HBW | Linha Dedicada | nenhum |
| Transition | Cabo Cat 5e | Cabo 10GBASE-CX4 | Linha T3 | Cabo InfiniBand |
| Standard | Cabo Gigabit Ethernet | Cabo de Fibra Óptica | Cabo VLDC | Cabo de Alta Computação |
| Advanced | Cabo Cat 6a | Cabo de Fibra OM5 | Cabo de Fibra Escura | Cabo OSFP |
| Exa | Cabo Cat 8 | Cabo de Fibra CPO | Cabo de Fibra de Núcleo Oco | Cabo Photonic Link |

A linha de fabricação tem um só cabo para todas as eras, o Cabo de Fabricação. É a única linha que não é dividida por era.

A {{table}} mostra até onde cada linha chega:

```table
source: jsc:line_reach
caption: Até onde um trecho de cada linha alcança, em cabos
heads: Linha | Vintage | Legacy | Transition | Standard | Advanced | Exa
```

O Cat 8 do Exa alcança menos que o Cat 6a do Advanced, como o Cat 8 de verdade alcança 30 metros contra os 100 metros do Cat 6a: é a única linha em que um cabo mais novo alcança menos.

Cada linha tem esta velocidade:

```table
source: jsc:line_speed
caption: Quantos itens por tick cada linha move
heads: Linha | Vintage | Legacy | Transition | Standard | Advanced | Exa
```

Todo cabo tem uma velocidade e um alcance, e os dois contam. Um trecho mais longo que o seu alcance não transporta nada, então tudo o que fica apenas além dele fica fora da rede. A dica de um cabo diz até onde um trecho dele alcança e o que começa um novo trecho.

Ao montar um trecho, conte-o pelo alcance do seu cabo, e conte os repetidores e roteadores que você colocar nele. Esses são os pontos onde o alcance recomeça.

Duas regras regem duas das linhas. A partir do Standard, a fibra do backbone só corre em linha reta, então ela faz a curva em um roteador óptico ([](jsc:routers)). E a linha de longa distância liga exatamente duas pontas e mantém o seu bloco sozinho.

A fibra também só entra em um Mainframe ou em um Computador de Gerenciamento de Cluster enquanto essa máquina tem uma Placa de Rede Óptica ([](jsc:expansion_cards)), e só entra em um Rack de Servidores por uma Interface de Fibra Óptica montada nele ([](jsc:rack_equipment)). Uma placa-mãe Exa traz a porta óptica nela mesma: um Mainframe, um Computador de Gerenciamento de Cluster ou um WAN Gateway com placa-mãe Exa aceita a fibra sem a placa.

## Passando um cabo

Você passa um cabo como coloca um bloco: use-o contra uma face, e ele ocupa o bloco ao lado dessa face. Usado em um bloco de cabos que tem lugar para ele, ele acrescenta o seu fio a esse bloco; agache enquanto o usa para começar um bloco novo mesmo assim. Quebrar um bloco de cabos tira só o fio que você está olhando e o devolve a você, e o bloco vai embora com o último fio ([](jscore:cable_block)). A Chave Inglesa Básica define como um fio encontra o bloco ao lado ([](jscore:basic_wrench)).

Um cabo de dados só se liga a uma máquina nas faces que aceitam a linha dele:

Table: Onde cada máquina recebe o seu cabo de dados

| Máquina | Faces | Linhas |
| --- | --- | --- |
| Roteador | As seis | Acesso e backbone |
| Roteador Óptico | As seis | A fibra do backbone |
| Repetidor | As seis | Todas as linhas menos a de longa distância |
| Mainframe | Qualquer face dos seus blocos | Backbone |
| Rack de Servidores | A parte de trás | Backbone |
| Computador Pessoal | A parte de trás | Acesso |
| Computador de Fabricação | A parte de trás para a linha de acesso, qualquer face para a linha de fabricação | Acesso e fabricação |

Assim, um computador pequeno nunca se liga direto no Mainframe: ele se liga a um roteador, e o roteador se liga ao backbone.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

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

## Se algo der errado

> [!PROBLEM] A fibra não faz a curva.
> A partir do Standard, a fibra só corre em linha reta. Faça a curva em um roteador óptico.

> [!PROBLEM] Um trecho não transporta nada além do seu alcance.
> O trecho é mais longo que o seu alcance. Adicione um repetidor ou um roteador nele, para que o cabo depois dele volte a contar o alcance ([](jsc:routers)).

> [!PROBLEM] Um cabo encosta em uma máquina mas não se liga a ela.
> Essa face não aceita a linha dele. Um computador só recebe a linha de acesso na parte de trás, um Rack de Servidores só recebe o backbone na parte de trás, e o Mainframe só aceita o backbone. Leve o cabo até uma face que o aceite, ou ligue a máquina por um roteador.

> [!PROBLEM] O seu cabo entra no bloco de cabos em que você clicou, e não no bloco ao lado.
> Usado em um bloco de cabos com lugar para ele, um cabo acrescenta ali o seu fio. Agache enquanto o passa para começar um bloco novo.
