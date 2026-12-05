---
section: fab
order: 40
icon: jsc:crystal_puller_hot_zone
covers: [jsc:siemens_reactor_base_plate, jsc:siemens_reactor_bell, jsc:crystal_puller_hot_zone, jsc:crystal_puller_pull_chamber, jsc:wafer_saw_wire_web, jsc:wafer_saw_wire_spool, jsc:siemens_reactor_terminal, jsc:crystal_puller_terminal, jsc:wafer_saw_terminal]
---
# Silicon

From the silicon of sand to the wafers every chip is made on, these machines stand up tall where you have the room.

The Siemens Reactor turns metallurgical silicon, with hydrogen chloride and hydrogen, into polysilicon under its bell. The Crystal Puller grows a boule from polysilicon and a dopant, and the crystals of gallium arsenide, aluminium gallium indium phosphide, gallium nitride and calcium fluoride, the nitride with the nitrogen of its gas inlet. The Wafer Saw cuts a boule into wafers, polished flat.

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Draw"], "rows": [[{"words": "Siemens Reactor"}, {"words": "2 × 3 × 2"}, {"amount": 60, "unit": "s"}, {"amount": 5000, "unit": "W"}], [{"words": "Crystal Puller"}, {"words": "2 × 3 × 2"}, {"amount": 120, "unit": "s"}, {"amount": 6000, "unit": "W"}], [{"words": "Wafer Saw"}, {"words": "2 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/siemens_reactor
caption: The Siemens Reactor, built
height: 160
```

```recipes
type: jsc:siemens_reactor
```

```multiblock
id: jsc:chain/crystal_puller
caption: The Crystal Puller, built
height: 160
```

```recipes
type: jsc:crystal_puller
```

```multiblock
id: jsc:chain/wafer_saw
caption: The Wafer Saw, built
height: 160
```

```recipes
type: jsc:wafer_saw
```

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines
