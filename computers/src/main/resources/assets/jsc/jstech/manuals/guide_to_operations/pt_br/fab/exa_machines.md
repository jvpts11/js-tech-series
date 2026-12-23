---
section: fab
order: 43
icon: jsc:hybrid_bonder_bond_head
covers: [jsc:hybrid_bonder_bond_head, jsc:hybrid_bonder_plasma_chamber, jsc:hybrid_bonder_anneal_oven, jsc:hybrid_bonder_terminal, jsc:fibre_draw_tower_draw_furnace, jsc:fibre_draw_tower_diameter_gauge, jsc:fibre_draw_tower_coater, jsc:fibre_draw_tower_capstan, jsc:fibre_draw_tower_winder, jsc:fibre_draw_tower_terminal, jsc:hbm4_stack, jsc:pim_stack, jsc:co_packaged_optic, jsc:silica_capillary, jsc:hollow_core_preform, jsc:hollow_core_fibre]
---
# As máquinas próprias da Exa

Quase tudo da Exa é feito onde são feitas as eras anteriores: os wafers na fábrica de chips, as placas e as telas nas mesmas linhas, o titânio no Reator Químico ([](jsc:ore_and_metal_machines)). Duas coisas pedem uma máquina própria, porque nenhuma mais antiga as faz: dies unidos sem solda entre eles, e fibra com o coração oco.

```table
{"caption": "O tamanho de cada máquina, a sua etapa e o seu consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Unidora Híbrida"}, {"words": "3 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Torre de Estiramento de Fibra"}, {"words": "2 × 6 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 5000, "unit": "W"}]]}
```

## A Unidora Híbrida

> [!DEFINE] União híbrida
> Juntar dois dies face a face, cobre com cobre, sem solda. Os contatos são tão pequenos e tão próximos que os dois trabalham como um chip só.

Leve os dies e o que vai com eles à sua Entrada de Itens. A Unidora Híbrida limpa as faces deles na câmara de plasma, põe um die sobre o outro sob a cabeça de união e assa o par no forno de recozimento, até o cobre de um crescer para dentro do cobre do outro. Ela faz os processadores da Exa, cujos núcleos vêm em vários dies, e três peças com que o resto da era é construído: a pilha HBM4 dos aceleradores dos Racks de IA, a pilha PIM de memória que calcula e a óptica co-encapsulada dos cabos de fibra da Exa.

```multiblock
id: jsc:chain/hybrid_bonder
caption: A Unidora Híbrida, montada
height: 160
```

```recipes
type: jsc:hybrid_bonder
making: jsc:hbm4_stack
```

```recipes
type: jsc:hybrid_bonder
making: jsc:pim_stack
```

```recipes
type: jsc:hybrid_bonder
making: jsc:co_packaged_optic
```

## A Torre de Estiramento de Fibra

A torre tem seis blocos de altura, porque a fibra é puxada para baixo a partir de uma barra de vidro que derrete no topo. O forno amolece a barra, o medidor mede o fio, dois revestidores o cobrem, e o cabrestante e o bobinador o recolhem no pé. Você faz nela a fibra do Cabo de Fibra de Núcleo Oco, em três passos:

1. Vidro, estirado em capilares de sílica, tubos finos como um fio de cabelo.
2. Dezesseis capilares empilhados em vidro, estirados numa pré-forma de núcleo oco.
3. A pré-forma, estirada em fibra de núcleo oco com uma camada de epóxi, enquanto o hélio da Entrada de Gás mantém o forno limpo.

```multiblock
id: jsc:chain/fibre_draw_tower
caption: A Torre de Estiramento de Fibra, montada
height: 180
```

```recipes
type: jsc:fibre_draw_tower
making: jsc:silica_capillary
```

```recipes
type: jsc:fibre_draw_tower
making: jsc:hollow_core_preform
```

```recipes
type: jsc:fibre_draw_tower
making: jsc:hollow_core_fibre
```

A fibra óptica comum do Standard continua vindo da Polidora Óptica ([](jsc:board_machines)).

## Se algo der errado

> [!PROBLEM] A torre estira capilares mas nenhuma fibra de núcleo oco.
> O último passo leva hélio. A Unidade de Separação de Ar o dá, um pouco de cada vez ([](jsc:chemistry_machines)): leve-o até a Entrada de Gás no topo da torre.

> [!PROBLEM] A Unidora Híbrida não aceita um chip de processador.
> Cada processador leva uma classe do seu chip. O visualizador de receitas diz qual ([](jsc:chip_factory_machines)).

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines, jsc:lithography_stations
