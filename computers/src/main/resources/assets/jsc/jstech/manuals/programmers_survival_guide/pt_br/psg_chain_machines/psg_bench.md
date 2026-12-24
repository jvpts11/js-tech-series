---
section: psg_chain_machines
order: 1
icon: jsc:vintage_electronics_workbench
---
# A sua bancada e a sua primeira máquina

## A bancada

É na Bancada de Eletrônica Vintage que você faz, à mão, as peças eletrônicas da era Vintage. Você coloca os ingredientes nas nove bandejas dela, em qualquer ordem, e a peça vai ficando pronta sozinha, como numa fornalha. Ela gasta 40 W, que entram pelo soquete de trás ([](jsc:psg_power)). A bancada em si é feita numa crafting table:

```recipes
type: minecraft:crafting
making: jsc:vintage_electronics_workbench
```

## Como uma máquina é montada

Toda máquina da cadeia é um multibloco: você junta os blocos dela no mundo, no formato certo, e eles viram uma máquina só.

1. Faça os blocos. As carcaças e as entradas saem da crafting table, e os blocos de trabalho saem da crafting table ou da sua bancada. Já o terminal próprio da máquina leva um Terminal de Máquina, feito na bancada, e um dos blocos de trabalho dela, juntos numa crafting table.
2. Coloque um Projetor de Estruturas e escolha a máquina na tela dele: os blocos que faltam aparecem como fantasmas, no lugar de cada um ([](jscore:structure_projector)).
3. Coloque os blocos em cima dos fantasmas, à mão, ou aponte um Construtor de Multiblocos para o projetor e deixe ele colocar tudo, tirando do seu inventário ([](jscore:multiblock_builder)).
4. Deixe o terminal por último. Aí a máquina se forma, e é por ele que você abre a tela dela.
5. Ligue a Entrada de Energia dela na sua energia e alimente as outras entradas: itens, líquidos e gases têm cada um a sua. A faixa verde é por onde as coisas entram, a laranja é por onde saem e a amarela é a da energia.

```recipes
type: minecraft:crafting
making: jscore:structure_projector
```

```recipes
type: minecraft:crafting
making: jscore:multiblock_builder
```

## O Britador

Esta é a sua primeira máquina. Ele tritura um minério e devolve dois minérios britados, então cada bloco rende o dobro. De vez em quando, alguns minérios soltam também o pó de um segundo metal: gálio no alumínio, índio e germânio no zinco, háfnio no zircônio, e enxofre no zinco e no chumbo. Depois, uma fornalha derrete os minérios britados dos primeiros metais em lingotes.

Tudo que vai nele sai de uma fornalha e da sua bancada. Derreta zinco e manganês brutos na fornalha, faça na bancada um Terminal de Máquina e os Motores Elétricos dos acionamentos, e o resto na crafting table. A {{table}} mostra o que você precisa fazer.

Table: Os blocos de um Britador

| Bloco | Quantos |
| --- | --- |
| Carcaça de Máquina | 20 para a máquina, mais 4 para os acionamentos e o rolo |
| Acionamento do Britador | 2 para a máquina, mais 1 para o terminal |
| Rolo do Britador | 1 |
| Entrada de Itens, Saída de Itens, Entrada de Energia | 1 de cada |
| Terminal do Britador | 1 |

No total, são cerca de 110 lingotes de ferro, 24 de zinco, 18 de cobre, 4 de manganês, um pouco de redstone e um bloco de vidro.

```multiblock
id: jsc:chain/crusher
caption: O Britador, montado
height: 160
```

Para ver ele funcionar, leve 2.000 W até ele, abra a janela pelo terminal e coloque um minério: saem dois minérios britados a cada 8 segundos.

> [!SEE] jsc:building_chain_machines, jsc:ore_and_metal_machines, jsc:electronics_workbench
