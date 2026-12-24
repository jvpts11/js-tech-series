---
section: fab
order: 43
icon: jsc:laminator_hot_platen
covers: [jsc:laminator_hot_platen, jsc:laminator_press_crown, jsc:board_etcher_etchant_sump, jsc:board_etcher_spray_tunnel, jsc:ceramic_kiln_kiln_car, jsc:ceramic_kiln_kiln_chamber, jsc:coil_winder_supply_spool, jsc:coil_winder_winding_head, jsc:optical_polisher_polishing_lap, jsc:optical_polisher_draw_tower, jsc:display_line_fill_chamber, jsc:display_line_test_stand, jsc:display_line_gantry, jsc:board_etcher_terminal, jsc:ceramic_kiln_terminal, jsc:coil_winder_terminal, jsc:display_line_terminal, jsc:laminator_terminal, jsc:optical_polisher_terminal, jsc:injection_moulder_clamp, jsc:injection_moulder_injection_unit, jsc:injection_moulder_terminal]
---
# Placas, peças, vidro e telas

Chip sozinho não faz nada: ele precisa de uma placa embaixo e de um monte de peças em volta. É isso que você faz aqui, junto com o vidro e as telas. São sete máquinas dividindo o trabalho.

## Como uma placa é feita

1. A Prensa de Laminados prensa papel com resina fenólica, ou fibra de vidro com resina epóxi, e cobre tudo com folha de cobre. O primeiro é o laminado FR-2, da Vintage, e o segundo é o FR-4, de todas as eras depois dela.
2. O Gravador de Placas grava as trilhas no laminado com 250 mB de cloreto férrico, usando a fotoferramenta da era, que é um filme com o desenho das trilhas. Ela fica emprestada para a máquina e nunca se gasta. A da Vintage você faz na bancada, com um Filme Virgem, e as outras saem da impressora de um computador ([](jsc:film_printing)).
3. Na Bancada de Eletrônica, os chips controladores, um oscilador, capacitores e indutores transformam a placa gravada numa placa montada, que é a base das peças de um computador ([](jsc:electronics_workbench)).

A placa da Vintage e a da Legacy levam 1 laminado, a da Transition leva 2, a da Standard leva 3, e a da Advanced e a da Exa levam 4.

## O que as outras máquinas fazem

- O Forno Cerâmico faz os encapsulamentos de cerâmica dos chips, os capacitores cerâmicos e de tântalo e os ferrites. A porta fica fechada enquanto ele queima.
- A Bobinadeira enrola fio e faz bobinas, indutores, transformadores, motores e cabeças magnéticas.
- A Polidora Óptica transforma quartzo em placas de máscara, vidro e fluoreto de cálcio em lentes, e policarbonato em discos virgens. A torre dela ainda puxa fibra de vidro e fibra óptica.
- A Linha de Telas faz as telas: as de tubo, com fósforo, as planas, com óxido de índio e estanho, e os painéis de LED. Ela recebe cristal líquido e mercúrio, cada um numa entrada, e também faz as lâmpadas que iluminam as primeiras telas planas.
- A Injetora molda plástico dentro de um molde de aço: a Unidade de Fechamento fecha o molde, a Unidade de Injeção empurra o plástico derretido para dentro, e a peça cai na esteira. Antes ela precisa do molde ([](jsc:mould_cutting)), e do plástico, uma chapa fina de PVC ou de policarbonato, que vem do Reator Químico ([](jsc:chemistry_machines)).

```table
{"caption": "O tamanho de cada máquina, o tempo da etapa e o consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Prensa de Laminados"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Gravador de Placas"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Forno Cerâmico"}, {"words": "2 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Bobinadeira"}, {"words": "3 × 2 × 1"}, {"amount": 4, "unit": "s"}, {"amount": 500, "unit": "W"}], [{"words": "Polidora Óptica"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1000, "unit": "W"}], [{"words": "Linha de Telas"}, {"words": "3 × 3 × 2"}, {"amount": 30, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Injetora"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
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

A Injetora não faz só peças de plástico. Toda placa-mãe é montada em cima do gabarito do formato dela, como o "Suporte de Placa (ATX)". Existe um para cada formato, AT, Baby-AT, ATX, EATX, EEB, MTX e MNG, um só para as placas EATX de dois soquetes, e um para cada placa da Quince, da Sun, da Prophet e da Pakard. O gabarito é uma ferramenta de aço, cortada na Injetora a partir de um Bloco de Molde Virgem, e aparece na lista Gabaritos do programa de Litografia. Ele nunca se gasta: é só emprestado enquanto a placa está sendo montada ([](jsc:mould_cutting)).

Com o plástico é parecido. Cada soquete, slot e conector tem o corpo dele, a ventoinha de cada era tem a estrutura dela, cada gabinete, monitor, mainframe e rack tem a moldura dele, e cada cabo tem a capa dele, que sai por uma matriz de extrusão, também cortada num Bloco de Molde Virgem. Como cada peça usa o próprio molde, corte o molde primeiro.

## Se algo der errado

> [!PROBLEM] O Gravador de Placas tem laminado e não faz nada.
> Ele precisa da fotoferramenta da era daquela placa no segundo slot, do cloreto férrico no tanque, e da quantidade certa de laminados para a era.

> [!PROBLEM] A Injetora tem plástico e não faz nada.
> Não tem molde no slot de molde, ou o molde é de uma peça que leva o outro plástico. O visualizador de receitas mostra o plástico de cada peça.

> [!SEE] jsc:building_chain_machines, jsc:electronics_assembly_lines
