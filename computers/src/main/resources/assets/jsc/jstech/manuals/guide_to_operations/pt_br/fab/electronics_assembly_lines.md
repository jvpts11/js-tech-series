---
section: fab
order: 44
icon: jsc:assembly_vintage_placement_head
covers: [jsc:assembly_feeder_bank, jsc:assembly_wave_solder, jsc:assembly_vintage_placement_head, jsc:assembly_legacy_placement_head, jsc:assembly_transition_reflow_oven, jsc:assembly_transition_placement_head, jsc:assembly_standard_reflow_oven, jsc:assembly_standard_placement_head, jsc:assembly_advanced_reflow_oven, jsc:assembly_advanced_placement_head, jsc:assembly_vintage_terminal, jsc:assembly_legacy_terminal, jsc:assembly_transition_terminal, jsc:assembly_standard_terminal, jsc:assembly_advanced_terminal, jsc:assembly_exa_placement_head, jsc:assembly_exa_reflow_oven, jsc:assembly_robot_cell, jsc:assembly_exa_terminal]
---
# As Linhas de Montagem Eletrônica

Uma Linha de Montagem Eletrônica monta sozinha o que você monta à mão numa bancada ([](jsc:electronics_workbench)): as peças da sua era e de todas as eras anteriores, pelas mesmas receitas, no mesmo tempo e com o consumo da bancada da sua era.

A linha de cada era tem as máquinas do seu tempo: inserção axial e solda por onda na Vintage, inserção DIP e solda por onda na Legacy, um chip shooter e refusão na Transition, um pórtico e inspeção óptica na Standard, dois pórticos e inspeção por raio X na Advanced, e na Exa um forno de refusão sob nitrogênio e uma célula de robô na ponta, cujo braço leva cada peça até a bandeja. O Banco de Alimentadores e a Solda por Onda são os mesmos nas duas eras que os têm.

Ponha os ingredientes pela sua Entrada de Itens, em qualquer ordem, e tire as peças da sua Saída de Itens. Com uma Interface de Fabricação encostada na sua entrada, a fabricação automática da rede monta as suas peças enquanto você faz outra coisa.

A {{table}} mostra o tamanho de cada linha, a sua etapa e o seu consumo.

```table
{"caption": "O tamanho de cada linha, a sua etapa e o seu consumo", "heads": ["Linha", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Linha de Montagem Eletrônica Vintage"}, {"words": "3 × 2 × 2"}, {"words": "a da receita"}, {"amount": 40, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Legacy"}, {"words": "3 × 2 × 2"}, {"words": "a da receita"}, {"amount": 60, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Transition"}, {"words": "3 × 2 × 2"}, {"words": "a da receita"}, {"amount": 300, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Standard"}, {"words": "3 × 2 × 2"}, {"words": "a da receita"}, {"amount": 80, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Advanced"}, {"words": "3 × 2 × 2"}, {"words": "a da receita"}, {"amount": 120, "unit": "W"}], [{"words": "Linha de Montagem Eletrônica Exa"}, {"words": "3 × 2 × 2"}, {"words": "a da receita"}, {"amount": 180, "unit": "W"}]]}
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

Uma placa-mãe é montada no gabarito do seu formato. Um trabalho empresta o gabarito à linha e o pega de volta, e um gabarito nunca se gasta. Os corpos, as estruturas, as molduras e as capas que as peças pedem vêm da Injetora, e você corta os moldes dela num Bloco de Molde Virgem ([](jsc:board_machines), [](jsc:mould_cutting)).

> [!SEE] jsc:building_chain_machines, jsc:electronics_workbench, jsc:computer_making_machines
