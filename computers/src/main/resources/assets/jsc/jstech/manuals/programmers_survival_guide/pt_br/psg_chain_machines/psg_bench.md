---
section: psg_chain_machines
order: 1
icon: jsc:vintage_electronics_workbench
---
# A sua bancada e a sua primeira máquina

## A bancada

A Bancada de Eletrônica Vintage é onde você faz à mão as peças eletrônicas da Vintage: ponha os ingredientes nas suas nove bandejas, em qualquer ordem, e a peça fica pronta no seu tempo, como uma fornalha faz o que derrete. Ela gasta 40 W pelo soquete de trás ([](jsc:psg_power)). Faça-a numa mesa de trabalho:

```recipes
type: minecraft:crafting
making: jsc:vintage_electronics_workbench
```

## Como uma máquina é construída

Cada máquina da cadeia é um multibloco: uma forma feita dos seus próprios blocos, construída no mundo, que se forma numa só máquina.

1. Faça os seus blocos: as carcaças e as entradas numa mesa de trabalho, os seus blocos de trabalho numa mesa de trabalho ou na sua bancada, o seu terminal na sua bancada.
2. Ponha um Projetor de Estruturas e escolha a máquina na tela dele: os blocos que ainda faltam aparecem como fantasmas onde vão ([](jscore:structure_projector)).
3. Ponha os blocos onde estão os fantasmas, à mão, ou deixe um Construtor de Multiblocos pô-los a partir do seu inventário, apontado para o projetor ([](jscore:multiblock_builder)).
4. Ponha o terminal por último. A máquina se forma, e a tela dela abre pelo terminal.
5. Ligue a sua Entrada de Energia à sua energia, e alimente as suas entradas: itens, líquidos e gases têm cada um as suas.

```recipes
type: minecraft:crafting
making: jscore:structure_projector
```

```recipes
type: minecraft:crafting
making: jscore:multiblock_builder
```

## O Britador

A sua primeira máquina. Ele tritura um minério em dois minérios triturados, e alguns minérios dão um segundo metal no caminho: gálio do alumínio, índio e germânio do zinco, háfnio do zircônio, enxofre do zinco e do chumbo. Uma fornalha derrete os minérios triturados em lingotes. Os seus rolos são de manganês, os seus acionamentos giram com motores elétricos feitos na sua bancada, e as suas carcaças levam zinco e ferro.

```multiblock
id: jsc:chain/crusher
caption: O Britador, montado
height: 160
```

> [!SEE] jsc:building_chain_machines, jsc:ore_and_metal_machines, jsc:electronics_workbench
