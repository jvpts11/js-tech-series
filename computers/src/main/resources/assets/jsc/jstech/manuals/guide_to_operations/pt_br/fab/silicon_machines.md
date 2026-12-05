---
section: fab
order: 40
icon: jsc:crystal_puller_hot_zone
covers: [jsc:siemens_reactor_base_plate, jsc:siemens_reactor_bell, jsc:crystal_puller_hot_zone, jsc:crystal_puller_pull_chamber, jsc:wafer_saw_wire_web, jsc:wafer_saw_wire_spool, jsc:siemens_reactor_terminal, jsc:crystal_puller_terminal, jsc:wafer_saw_terminal]
---
# Silício

Do silício da areia aos wafers em que todo chip é feito, estas máquinas ficam de pé e altas onde você tiver espaço.

O Reator Siemens transforma silício metalúrgico, com cloreto de hidrogênio e hidrogênio, em polissilício sob a sua campânula. O Puxador de Cristais cresce um lingote monocristalino a partir de polissilício e um dopante, e os cristais de arseneto de gálio, fosfeto de alumínio, gálio e índio, nitreto de gálio e fluoreto de cálcio, o nitreto com o nitrogênio da sua entrada de gás. A Serra de Wafers corta um lingote monocristalino em wafers, polidos e planos.

```table
{"caption": "O tamanho de cada máquina, a sua etapa e o seu consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Reator Siemens"}, {"words": "2 × 3 × 2"}, {"amount": 60, "unit": "s"}, {"amount": 5000, "unit": "W"}], [{"words": "Puxador de Cristais"}, {"words": "2 × 3 × 2"}, {"amount": 120, "unit": "s"}, {"amount": 6000, "unit": "W"}], [{"words": "Serra de Wafers"}, {"words": "2 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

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

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines
