---
section: fab
order: 38
icon: jsc:crusher_roll
covers: [jsc:crusher_drive, jsc:crusher_roll, jsc:grinder_drum, jsc:grinder_drive, jsc:induction_furnace_coil, jsc:induction_furnace_capacitor_bank, jsc:electrolytic_cell_cell_stack, jsc:rolling_mill_roller_table, jsc:rolling_mill_mill_housing, jsc:rolling_mill_work_roll, jsc:wire_drawer_capstan, jsc:crusher_terminal, jsc:grinder_terminal, jsc:induction_furnace_terminal, jsc:electrolytic_cell_terminal, jsc:rolling_mill_terminal, jsc:wire_drawer_terminal]
---
# Minério e metais

Estas máquinas pegam o minério que você extrai e fazem o metal com que você constrói.

O Britador quebra o minério, o bloco ou a sua forma bruta, em minério britado entre os seus rolos dentados, e de vez em quando dá o pó de um metal mais raro que vem com ele. O Moedor mói lingotes, cristais e vidro em pó. O Forno de Indução funde pós em lingotes e ligas, areia e coque em silício metalúrgico, e coque e calcita em carbeto de cálcio.

A Célula Eletrolítica separa a água em hidrogênio e oxigênio e o sal em cloro, refina o cobre e faz alumínio a partir da alumina. O Laminador lamina um lingote em chapa, folha fina e lâmina, e a Trefiladora o trefila em vergalhão e fio, o fino fio de solda dos chips também.

```table
{"caption": "O tamanho de cada máquina, a sua etapa e o seu consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Britador"}, {"words": "3 × 3 × 3"}, {"amount": 8, "unit": "s"}, {"amount": 2000, "unit": "W"}], [{"words": "Moedor"}, {"words": "2 × 2 × 2"}, {"amount": 4, "unit": "s"}, {"amount": 1000, "unit": "W"}], [{"words": "Forno de Indução"}, {"words": "3 × 3 × 3"}, {"amount": 8, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Célula Eletrolítica"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Laminador"}, {"words": "3 × 2 × 2"}, {"amount": 4, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Trefiladora"}, {"words": "3 × 2 × 1"}, {"amount": 4, "unit": "s"}, {"amount": 1000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/crusher
caption: O Britador, montado
height: 160
```

```recipes
type: jsc:crusher
making: jscore:aluminium_crushed
```

```multiblock
id: jsc:chain/grinder
caption: O Moedor, montado
height: 160
```

```recipes
type: jsc:grinder
making: jscore:iron_dust
```

```multiblock
id: jsc:chain/induction_furnace
caption: O Forno de Indução, montado
height: 160
```

```recipes
type: jsc:induction_furnace
making: jscore:metallurgical_silicon_lump
```

```multiblock
id: jsc:chain/electrolytic_cell
caption: A Célula Eletrolítica, montada
height: 160
```

```recipes
type: jsc:electrolytic_cell
making: jscore:aluminium_ingot
```

```multiblock
id: jsc:chain/rolling_mill
caption: O Laminador, montado
height: 160
```

```recipes
type: jsc:rolling_mill
making: jscore:copper_plate
```

```multiblock
id: jsc:chain/wire_drawer
caption: A Trefiladora, montada
height: 160
```

```recipes
type: jsc:wire_drawer
```

## Onde ficam os minérios

Os minérios da cadeia ficam em veios no Overworld ([](jscore:veins)), e quanto mais nova a era de um metal, mais fundos e mais raros os seus veios. Cada minério fica na pedra e na ardósia profunda, exceto os das duas últimas linhas, que ficam só na ardósia profunda. O estanho não está nesta tabela: os veios dele são os da própria série, e o minério dele fica em todo mundo.

Table: Os minérios da cadeia

| Minérios | O meio fica | Um veio a cada | De largura, de altura |
| --- | --- | --- | --- |
| Chumbo, zinco, níquel, alumínio, tântalo, cromo, manganês, mercúrio | de y 0 a 80 | 12 chunks | 18 blocos, 6 |
| Fluorita, nas suas cinco rochas | de y -32 a 80, até o tufo, uma das suas rochas | 12 chunks | 18 blocos, 6 |
| Cobalto, prata, lítio | de y -16 a 40 | 16 chunks | 18 blocos, 6 |
| Zircônio, tungstênio, molibdênio, rutênio | de y -64 a 0, só na ardósia profunda | 24 chunks | 18 blocos, 6 |
| Ilmenita, magnésio | de y -64 a 0, só na ardósia profunda | 32 chunks | 18 blocos, 6 |

## Fundir, britar e refinar

O estanho, o chumbo, o zinco, a prata, o níquel, o cobalto e o manganês brutos, e os minérios deles, derretem num lingote na fornalha e no alto-forno do jogo, então o primeiro passo não precisa de máquina. Para o resto, brite o minério no Britador, moa-o se precisar do pó dele e funda-o no Forno de Indução.

O minério de rutênio fica em veios próprios na ardósia profunda, como os outros metais da Advanced. Brite-o no Britador e funda-o no Forno de Indução: ele dá o rutênio que a fiação de todo wafer Advanced leva, e que o pequeno subproduto do minério de níquel não dava conta de suprir.

O minério de zircônio britado se refina em háfnio no Forno de Indução: 4 minérios de zircônio britados dão 1 pó de háfnio.

## Titânio

A Exa é feita de titânio, e o titânio não derrete do seu minério. Ele é feito como o de verdade, pelo processo Kroll:

1. Brite ilmenita, o minério de titânio, no Britador.
2. No Reator Químico, 2 ilmenitas britadas e 1 coque sob cloro dão tetracloreto de titânio, um líquido. O ferro do minério vem junto como cloreto férrico, que o Gravador de Placas usa. Os dois saem pela única Saída de Líquido do reator, e um cano só tira dela o líquido que algo ligado a ele aceita.
3. No Reator Químico de novo, o tetracloreto e 2 lingotes de magnésio sob argônio deixam uma esponja de titânio.
4. Derreta a esponja num lingote no Forno de Indução e lamine-o como qualquer metal.

O magnésio derrete do seu próprio minério britado no Forno de Indução.

```recipes
type: jsc:chemical_reactor
making: jscore:titanium_sponge
```

> [!SEE] jsc:building_chain_machines, jsc:chemistry_machines
