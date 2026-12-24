---
section: fab
order: 44
icon: jsc:assembly_vintage_placement_head
covers: [jsc:assembly_feeder_bank, jsc:assembly_wave_solder, jsc:assembly_vintage_placement_head, jsc:assembly_legacy_placement_head, jsc:assembly_transition_reflow_oven, jsc:assembly_transition_placement_head, jsc:assembly_standard_reflow_oven, jsc:assembly_standard_placement_head, jsc:assembly_advanced_reflow_oven, jsc:assembly_advanced_placement_head, jsc:assembly_vintage_terminal, jsc:assembly_legacy_terminal, jsc:assembly_transition_terminal, jsc:assembly_standard_terminal, jsc:assembly_advanced_terminal, jsc:assembly_exa_placement_head, jsc:assembly_exa_reflow_oven, jsc:assembly_robot_cell, jsc:assembly_exa_terminal]
---
# As Linhas de Montagem Eletrônica

Uma Linha de Montagem Eletrônica monta sozinha o que você montaria à mão na bancada ([](jsc:electronics_workbench)): as peças da era dela e de todas as anteriores, com as mesmas receitas, no mesmo tempo e gastando o mesmo que a bancada daquela era. Como a bancada é só sua e não aceita nada pelos lados, é com esta máquina que o autocrafting da rede monta peças.

A linha de cada era usa as máquinas da época dela: inserção axial e solda por onda na Vintage, inserção DIP e solda por onda na Legacy, um chip shooter e refusão na Transition, um pórtico e inspeção óptica na Standard, dois pórticos e inspeção por raio X na Advanced. Na Exa, o forno de refusão trabalha com nitrogênio, e no fim da linha tem uma célula de robô, com um braço que coloca cada peça na bandeja. O Banco de Alimentadores é igual em todas, e a Vintage e a Legacy usam a mesma Solda por Onda.

## Usando uma

Para usar uma linha, você deve:

1. Construir a linha e levar energia até a Entrada de Energia ([](jsc:building_chain_machines)).
2. Colocar os ingredientes de uma peça pela Entrada de Itens, em qualquer ordem. Igual na bancada, ela só monta quando os slots têm os ingredientes daquela peça e mais nada.
3. Tirar as peças prontas pela Saída de Itens.

Com uma Interface de Crafting encostada na entrada e um Barramento de Recepção de Crafting na saída, a rede faz tudo isso no seu lugar, uma peça atrás da outra, enquanto você cuida de outra coisa ([](jsc:crafting_interfaces)). E, ao contrário da bancada, a linha aceita melhorias: com motores, ela fica mais rápida ([](jscore:upgrades)).

A {{table}} mostra o tamanho de cada linha, o tempo da etapa e o consumo.

```table
{"caption": "O tamanho de cada linha, o tempo da etapa e o consumo", "heads": ["Linha", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Linha de Montagem Eletrônica Vintage"}, {"words": "3 × 2 × 2"}, {"words": "o da receita"}, {"amount": 40, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Legacy"}, {"words": "3 × 2 × 2"}, {"words": "o da receita"}, {"amount": 60, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Transition"}, {"words": "3 × 2 × 2"}, {"words": "o da receita"}, {"amount": 300, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Standard"}, {"words": "3 × 2 × 2"}, {"words": "o da receita"}, {"amount": 80, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Advanced"}, {"words": "3 × 2 × 2"}, {"words": "o da receita"}, {"amount": 120, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Exa"}, {"words": "3 × 2 × 2"}, {"words": "o da receita"}, {"amount": 180, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/assembly_vintage
caption: A Linha de Montagem Eletrônica Vintage, montada
height: 160
```

```multiblock
id: jsc:chain/assembly_legacy
caption: A Linha de Montagem Eletrônica Legacy, montada
height: 160
```

```multiblock
id: jsc:chain/assembly_transition
caption: A Linha de Montagem Eletrônica Transition, montada
height: 160
```

```multiblock
id: jsc:chain/assembly_standard
caption: A Linha de Montagem Eletrônica Standard, montada
height: 160
```

```multiblock
id: jsc:chain/assembly_advanced
caption: A Linha de Montagem Eletrônica Advanced, montada
height: 160
```

```multiblock
id: jsc:chain/assembly_exa
caption: A Linha de Montagem Eletrônica Exa, montada
height: 160
```

Uma placa-mãe é montada em cima do gabarito dela, que é só emprestado para a linha e nunca se gasta. Os corpos, as estruturas, as molduras e as capas que as peças pedem vêm da Injetora, e os moldes dela você corta num Bloco de Molde Virgem ([](jsc:board_machines), [](jsc:mould_cutting)). E, igual na bancada, a placa-mãe sai da linha sem firmware: quem grava é a Pré-Instaladora ([](jsc:computer_making_machines)).

## Se algo der errado

> [!PROBLEM] A linha tem todos os ingredientes e não começa.
> Tem mais alguma coisa nos slots, ou a peça é de uma era mais nova que a linha. Tire dos slots tudo que a peça não leva.

> [!SEE] jsc:building_chain_machines, jsc:electronics_workbench, jsc:computer_making_machines
