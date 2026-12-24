---
section: fab
order: 43
icon: jsc:hybrid_bonder_bond_head
covers: [jsc:hybrid_bonder_bond_head, jsc:hybrid_bonder_plasma_chamber, jsc:hybrid_bonder_anneal_oven, jsc:hybrid_bonder_terminal, jsc:fibre_draw_tower_draw_furnace, jsc:fibre_draw_tower_diameter_gauge, jsc:fibre_draw_tower_coater, jsc:fibre_draw_tower_capstan, jsc:fibre_draw_tower_winder, jsc:fibre_draw_tower_terminal, jsc:hbm4_stack, jsc:pim_stack, jsc:co_packaged_optic, jsc:silica_capillary, jsc:hollow_core_preform, jsc:hollow_core_fibre]
---
# As máquinas que só a Exa tem

Quase tudo da Exa é feito nas mesmas máquinas das outras eras: os wafers na fábrica de chips, as placas e as telas nas máquinas delas, o titânio no Reator Químico ([](jsc:ore_and_metal_machines)). Só duas coisas pedem máquina própria, porque nenhuma mais antiga consegue fazer: dies grudados um no outro sem solda, e fibra oca por dentro.

```table
{"caption": "O tamanho de cada máquina, o tempo da etapa e o consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Unidora Híbrida"}, {"words": "3 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Torre de Estiramento de Fibra"}, {"words": "2 × 6 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 5000, "unit": "W"}]]}
```

## A Unidora Híbrida

> [!DEFINE] União híbrida
> Juntar dois dies cara a cara, cobre com cobre, sem solda nenhuma. Os contatos são tão pequenos e tão próximos que os dois funcionam como um chip só.

Leve os dies, e o que vai com eles, até a Entrada de Itens. A Unidora Híbrida limpa as faces na câmara de plasma, coloca um die em cima do outro com a cabeça de união e assa os dois no forno de recozimento, até o cobre de um crescer para dentro do cobre do outro.

É ela que faz os processadores da Exa, porque os núcleos deles vêm espalhados em vários dies. Cada um leva os chips de processador, da Linha de Encapsulamento, um chip controlador, uma chapa de titânio, uma folha de níquel, uma pepita de ouro e o soquete dele. Ela também faz três peças que o resto da era usa: a pilha HBM4, dos aceleradores dos Racks de IA; a pilha PIM, que é memória que faz contas; e a óptica co-encapsulada, dos cabos de fibra da Exa.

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

A torre tem seis blocos de altura porque a fibra é puxada de cima para baixo, a partir de uma barra de vidro que derrete lá no topo. O forno amolece a barra, o medidor confere a grossura do fio, dois revestidores cobrem ele, e o cabrestante e o bobinador recolhem tudo embaixo. É nela que você faz a fibra do Cabo de Fibra de Núcleo Oco, em três passos:

1. O vidro vira capilares de sílica, tubinhos finos como um fio de cabelo: 4 vidros dão 16.
2. Os 16 capilares, empilhados com mais vidro, viram uma pré-forma de núcleo oco.
3. A pré-forma vira 32 fibras de núcleo oco, com uma camada de epóxi. Enquanto isso, 100 mB de hélio, da Entrada de Gás, mantêm o forno limpo.

Uma Unidade de Separação de Ar dá 1 mB de hélio a cada 10 segundos, então esses 100 mB levam uns 17 minutos. Comece cedo, ou construa várias ([](jsc:chemistry_machines)).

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

Já a fibra óptica comum, da Standard, continua saindo da Polidora Óptica ([](jsc:board_machines)).

## Se algo der errado

> [!PROBLEM] A torre faz os capilares, mas não faz a fibra de núcleo oco.
> O último passo precisa de hélio, que a Unidade de Separação de Ar dá bem aos poucos ([](jsc:chemistry_machines)). Leve ele até a Entrada de Gás, que fica no topo da torre.

> [!PROBLEM] A Unidora Híbrida não aceita um chip de processador.
> Cada processador usa uma classe só do chip dele. O visualizador de receitas diz qual ([](jsc:chip_factory_machines)).

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines, jsc:lithography_stations
