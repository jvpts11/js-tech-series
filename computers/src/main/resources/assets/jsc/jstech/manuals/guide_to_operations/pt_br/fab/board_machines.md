---
section: fab
order: 43
icon: jsc:laminator_hot_platen
covers: [jsc:laminator_hot_platen, jsc:laminator_press_crown, jsc:board_etcher_etchant_sump, jsc:board_etcher_spray_tunnel, jsc:ceramic_kiln_kiln_car, jsc:ceramic_kiln_kiln_chamber, jsc:coil_winder_supply_spool, jsc:coil_winder_winding_head, jsc:optical_polisher_polishing_lap, jsc:optical_polisher_draw_tower, jsc:display_line_fill_chamber, jsc:display_line_test_stand, jsc:display_line_gantry, jsc:board_etcher_terminal, jsc:ceramic_kiln_terminal, jsc:coil_winder_terminal, jsc:display_line_terminal, jsc:laminator_terminal, jsc:optical_polisher_terminal, jsc:injection_moulder_clamp, jsc:injection_moulder_injection_unit, jsc:injection_moulder_terminal]
---
# Placas, peças, vidro e telas

O que fica em volta dos chips é feito aqui: você obtém as placas em que eles se assentam, as peças ao lado deles, o vidro e as telas.

A Injetora molda plástico num molde de aço: a sua Unidade de Fechamento fecha o molde, a sua Unidade de Injeção injeta o plástico derretido, e a peça sai na esteira. O plástico e o molde entram pela direita, as peças saem pela esquerda, e o computador na Porta Periférica atrás da torre corta os seus moldes de um Bloco de Molde Virgem.

A Prensa de Laminados prensa papel ou fibra de vidro com resina, revestidos de folha de cobre, e o Gravador de Placas grava o laminado revestido nas trilhas de uma placa com o seu cloreto férrico, através da fotoferramenta da sua era, um filme que a impressora de um computador imprime, que o trabalho empresta ao gravador e nunca gasta. O Forno Cerâmico queima encapsulamentos de alumina, capacitores cerâmicos e ferrites, com a porta fechada enquanto queima. A Bobinadeira enrola fio em bobinas, motores e cabeças magnéticas.

A Polidora Óptica pole quartzo em placas de máscara, vidro e fluoreto de cálcio em lentes e policarbonato em discos virgens, e estira fibra de vidro e fibra óptica na sua torre. A Linha de Telas faz as telas: tubos com o seu fósforo, telas planas com óxido de índio e estanho, e painéis de LED, recebendo cristal líquido e mercúrio pelas suas duas entradas de líquido.

```table
{"caption": "O tamanho de cada máquina, a sua etapa e o seu consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Prensa de Laminados"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Gravador de Placas"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Forno Cerâmico"}, {"words": "2 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Bobinadeira"}, {"words": "3 × 2 × 1"}, {"amount": 4, "unit": "s"}, {"amount": 500, "unit": "W"}], [{"words": "Polidora Óptica"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1000, "unit": "W"}], [{"words": "Linha de Telas"}, {"words": "3 × 3 × 2"}, {"amount": 30, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Injetora"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/injection_moulder
caption: A Injetora, montada
height: 160
```

```recipes
type: jsc:injection_moulder
making: jsc:body_power_atx24
```

```multiblock
id: jsc:chain/laminator
caption: A Prensa de Laminados, montada
height: 160
```

```recipes
type: jsc:laminator
```

```multiblock
id: jsc:chain/board_etcher
caption: O Gravador de Placas, montado
height: 160
```

```recipes
type: jsc:board_etcher
```

```multiblock
id: jsc:chain/ceramic_kiln
caption: O Forno Cerâmico, montado
height: 160
```

```recipes
type: jsc:ceramic_kiln
```

```multiblock
id: jsc:chain/coil_winder
caption: A Bobinadeira, montada
height: 160
```

```recipes
type: jsc:coil_winder
```

```multiblock
id: jsc:chain/optical_polisher
caption: A Polidora Óptica, montada
height: 160
```

```recipes
type: jsc:optical_polisher
```

```multiblock
id: jsc:chain/display_line
caption: A Linha de Telas, montada
height: 160
```

```recipes
type: jsc:display_line
```

## Gabaritos, corpos, estruturas, molduras e capas

A Injetora faz mais do que peças de plástico. Toda placa-mãe é montada no gabarito do seu formato, "Gabarito de Placa (ATX)": um para AT, Baby-AT, ATX, EATX, EEB, MTX e MNG, e um para cada placa lógica Quince. Um gabarito é uma ferramenta de aço cortada num Bloco de Molde Virgem na injetora, listada na lista Gabaritos do programa de Litografia, e nunca se gasta: um trabalho o empresta à montagem e o pega de volta ([](jsc:mould_cutting)).

Do mesmo jeito, cada soquete, slot e conector tem o seu próprio corpo de plástico, cada ventilador a sua própria estrutura, todo gabinete, monitor, mainframe e rack a sua própria moldura, e todo cabo a sua própria capa, que a injetora extruda pela matriz de extrusão do próprio cabo, cortada num Bloco de Molde Virgem como um molde. Cada um é moldado do plástico que a peça levava antes, no seu próprio molde, então corte o molde primeiro.

> [!SEE] jsc:building_chain_machines, jsc:electronics_assembly_lines
