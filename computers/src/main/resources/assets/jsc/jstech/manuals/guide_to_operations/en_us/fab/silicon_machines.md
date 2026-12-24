---
section: fab
order: 40
icon: jsc:crystal_puller_hot_zone
covers: [jsc:siemens_reactor_base_plate, jsc:siemens_reactor_bell, jsc:crystal_puller_hot_zone, jsc:crystal_puller_pull_chamber, jsc:wafer_saw_wire_web, jsc:wafer_saw_wire_spool, jsc:siemens_reactor_terminal, jsc:crystal_puller_terminal, jsc:wafer_saw_terminal]
---
# Silicon

Every chip is made on a wafer, a thin round slice of a crystal. These three machines take you from sand to the wafers, and they stand tall, so give them room above.

> [!DEFINE] Wafer
> A thin, polished slice of a crystal of silicon. Many chips are made on it side by side, and cut apart at the end.

1. Melt sand and coke into metallurgical silicon in the Induction Furnace ([](jsc:ore_and_metal_machines)).
2. The Siemens Reactor turns it, with 1,000 mB of hydrogen chloride and 500 mB of hydrogen, into a polysilicon rod under its bell.
3. The Crystal Puller grows a boule, one great crystal, from 4 polysilicon rods and a dopant: a boron dust or a phosphorus dust.
4. The Wafer Saw cuts a boule into 8 wafers, polished flat.

> [!DEFINE] Boule
> A single crystal pulled out of the melt, as wide as the wafers cut from it.

The reactor's two gases have an inlet each: the pipe marking on the port says which is which. The hydrogen comes from water in the Electrolytic Cell, and the Chemical Reactor makes the hydrogen chloride of it and chlorine ([](jsc:chemistry_machines)). Boron comes with the salt the Chemical Reactor boils out of water, 1 time in 16 batches, and phosphorus from bone meal.

The Crystal Puller grows the other crystals of the chain too: gallium arsenide, aluminium gallium indium phosphide and gallium nitride, for lasers and LEDs, and calcium fluoride for the lenses of the ArF Lithography Station. Only gallium nitride takes the nitrogen of its gas inlet.

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Draw"], "rows": [[{"words": "Siemens Reactor"}, {"words": "2 × 3 × 2"}, {"amount": 60, "unit": "s"}, {"amount": 5000, "unit": "W"}], [{"words": "Crystal Puller"}, {"words": "2 × 3 × 2"}, {"amount": 120, "unit": "s"}, {"amount": 6000, "unit": "W"}], [{"words": "Wafer Saw"}, {"words": "2 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

Four rods for a boule are four minutes of one Siemens Reactor, so two of them keep one Crystal Puller busy.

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

With the wafers in hand, go on to the chips: first a mask and a Lithography Station, then the chip factory ([](jsc:lithography_stations), [](jsc:chip_factory_machines)).

> [!SEE] jsc:building_chain_machines, jsc:chip_factory_machines
