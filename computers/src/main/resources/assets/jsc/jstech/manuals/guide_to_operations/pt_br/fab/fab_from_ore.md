---
section: fab
order: 34
icon: jsc:vintage_electronics_workbench
shows: [jsc:vintage_electronics_workbench, jsc:legacy_electronics_workbench, jsc:transition_electronics_workbench, jsc:standard_electronics_workbench, jsc:advanced_electronics_workbench, jsc:exa_electronics_workbench]
---
# A Fab, do minério a um computador

A Fab é tudo o que transforma o que você cava nas peças de um computador: a sua Bancada de Eletrônica e as máquinas da cadeia, cada uma um multibloco que você constrói primeiro ([](jsc:building_chain_machines)). Você não precisa de tudo de uma vez. Uma bancada faz à mão as peças da era dela, e cada máquina que você acrescenta faz mais delas, ou faz o que uma bancada não consegue.

> [!DEFINE] Fab
> Uma fábrica que faz chips e as peças em volta deles, como os fabricantes de chips chamam as suas fábricas.

## A ordem em que você a usa

1. Triture, moa e funda o minério, e depois lamine e trefile o metal ([](jsc:ore_and_metal_machines)), que diz também onde fica cada minério.
2. Faça a química: os líquidos e os gases que as máquinas seguintes pedem ([](jsc:chemistry_machines)).
3. Cresça o silício e serre-o em wafers ([](jsc:silicon_machines)).
4. Faça os chips, uma passada por wafer: uma Estação de Litografia o expõe ([](jsc:lithography_stations)), e as máquinas da fábrica de chips fazem o resto ([](jsc:chip_factory_machines)).
5. Faça as placas, as peças ao lado dos chips, o vidro e as telas ([](jsc:board_machines)).
6. Monte as peças na sua Bancada de Eletrônica ([](jsc:electronics_workbench)), ou deixe uma Linha de Montagem Eletrônica montá-las sozinha ([](jsc:electronics_assembly_lines)).
7. Para a Exa, una os dies e estire a fibra de núcleo oco nas suas duas máquinas próprias ([](jsc:exa_machines)).
8. Monte computadores inteiros e grave o que eles rodam com a Pré-Montadora e a Pré-Instaladora ([](jsc:computer_making_machines)).

As peças da própria cadeia, feitas pelo caminho, estão listadas com a era em que cada uma aparece primeiro ([](jsc:chain_parts)). Os livros são impressos fora da cadeia, na Impressora de Grande Escala ([](jsc:large_scale_printer)).

## Seus primeiros passos

Você começa com uma bancada e uma fornalha. Numa mesa de trabalho, faça a Bancada de Eletrônica Vintage com tábuas de carvalho, lingotes de ferro, um lingote de cobre, um painel de vidro e uma mesa de trabalho, e coloque-a. Nada mais da cadeia é preciso para começar.

```recipes
type: minecraft:crafting
making: jsc:vintage_electronics_workbench
```

A bancada Vintage faz as peças em volta das quais as suas primeiras máquinas são construídas, o armário do terminal de toda máquina e o motor elétrico entre elas, e faz a bancada da era seguinte. Essa bancada leva a própria bancada Vintage, placas de aço e peças que vêm da cadeia, então você sobe as eras uma bancada de cada vez ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:legacy_electronics_workbench
```

A sua primeira máquina, o Britador, precisa só do que uma fornalha e a bancada Vintage dão a você ([](jsc:building_chain_machines)).

## Desligar a cadeia

Um servidor pode desligar a cadeia própria do mod com `survival.own_chain` em `jscomputers-server.toml`; ela vem ligada. Desligada, as receitas das máquinas da cadeia, do minério ao chip, não são carregadas, e os veios da cadeia não são postos nos chunks feitos depois, então os veios que já estão no mundo continuam lá. As peças passam a vir da cadeia do J's Industrial onde ele estiver instalado, ou você só as encontra nas construções abandonadas e as compra de aldeões ([](jsc:abandoned_buildings), [](jsc:computer_villagers)).

## Se algo der errado

> [!PROBLEM] Uma máquina que você construiu não liga.
> Ela é um multibloco: confira se cada bloco da forma dela está no lugar e se ela recebe a sua energia ([](jsc:building_chain_machines)).

> [!PROBLEM] Uma receita pede algo que nenhuma máquina sua faz.
> Isso vem de um passo anterior da cadeia. Siga os passos acima de volta até a máquina que o faz.

> [!SEE] jsc:electronics_workbench, jsc:building_chain_machines, jsc:achievements_fab
