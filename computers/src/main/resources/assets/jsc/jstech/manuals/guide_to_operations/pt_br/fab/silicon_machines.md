---
section: fab
order: 40
icon: jsc:crystal_puller_hot_zone
covers: [jsc:siemens_reactor_base_plate, jsc:siemens_reactor_bell, jsc:crystal_puller_hot_zone, jsc:crystal_puller_pull_chamber, jsc:wafer_saw_wire_web, jsc:wafer_saw_wire_spool, jsc:siemens_reactor_terminal, jsc:crystal_puller_terminal, jsc:wafer_saw_terminal]
---
# Silício

Todo chip é feito em cima de um wafer, que é uma fatia redonda e fina de um cristal. Estas três máquinas levam você da areia até os wafers. Elas são altas, então deixe espaço em cima.

> [!DEFINE] Wafer
> Uma fatia fina e polida de um cristal de silício. Vários chips são feitos lado a lado nela e separados só no fim.

1. No Forno de Indução, derreta areia com coque para fazer silício metalúrgico ([](jsc:ore_and_metal_machines)).
2. No Reator Siemens, esse silício vira uma haste de polissilício embaixo da campânula, com 1.000 mB de cloreto de hidrogênio e 500 mB de hidrogênio.
3. No Puxador de Cristais, 4 hastes de polissilício e um dopante, que pode ser pó de boro ou pó de fósforo, crescem até virar uma boule, um cristal único e enorme.
4. Na Serra de Wafers, cada boule é cortada em 8 wafers, já polidos.

> [!DEFINE] Boule
> Um cristal só, puxado do silício derretido, da mesma largura dos wafers que saem dele.

Cada um dos dois gases do reator tem a entrada dele, e a marca na porta diz qual é qual. O hidrogênio sai da água, na Célula Eletrolítica, e o Reator Químico junta ele com cloro para fazer o cloreto de hidrogênio ([](jsc:chemistry_machines)). Já o boro aparece 1 vez em cada 16 quando o Reator Químico faz sal com água, e o fósforo vem da farinha de osso.

O Puxador de Cristais também faz os outros cristais da cadeia: arseneto de gálio, fosfeto de alumínio, gálio e índio e nitreto de gálio, que viram lasers e LEDs, e fluoreto de cálcio, das lentes da Estação de Litografia ArF. Só o nitreto de gálio usa a entrada de gás, com nitrogênio.

```table
{"caption": "O tamanho de cada máquina, o tempo da etapa e o consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Reator Siemens"}, {"words": "2 × 3 × 2"}, {"amount": 60, "unit": "s"}, {"amount": 5000, "unit": "W"}], [{"words": "Puxador de Cristais"}, {"words": "2 × 3 × 2"}, {"amount": 120, "unit": "s"}, {"amount": 6000, "unit": "W"}], [{"words": "Serra de Wafers"}, {"words": "2 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

As quatro hastes de uma boule levam quatro minutos num Reator Siemens só, então dois deles mantêm um Puxador de Cristais ocupado o tempo todo.

```multiblock
id: jsc:chain/siemens_reactor
caption: O Reator Siemens, montado
height: 160
```

```recipes
type: jsc:siemens_reactor
```

```multiblock
id: jsc:chain/crystal_puller
caption: O Puxador de Cristais, montado
height: 160
```

```recipes
type: jsc:crystal_puller
```

```multiblock
id: jsc:chain/wafer_saw
caption: A Serra de Wafers, montada
height: 160
```

```recipes
type: jsc:wafer_saw
```

Com os wafers na mão, siga para os chips: primeiro uma máscara e uma Estação de Litografia, depois a fábrica de chips ([](jsc:lithography_stations), [](jsc:chip_factory_machines)).

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines
