---
section: fab
order: 41
icon: jsc:ion_implanter_analyzer_magnet
covers: [jsc:plasma_etcher_etch_chamber, jsc:ion_implanter_end_station, jsc:ion_implanter_analyzer_magnet, jsc:deposition_chamber_sputter_chamber, jsc:packaging_line_mould_press, jsc:packaging_line_wire_bonder, jsc:plasma_etcher_terminal, jsc:ion_implanter_terminal, jsc:deposition_chamber_terminal, jsc:packaging_line_terminal]
---
# The chip factory

A chip is made in one pass on its wafer, each step a recipe that turns one wafer into the next: a Lithography Station exposes it through the chip's mask ([](jsc:lithography_stations)), and you take it through these machines for the rest.

The Plasma Etcher etches the exposed wafer, with hydrofluoric acid up to the Legacy and a chlorine plasma with argon after. The Ion Implanter dopes it with a phosphorus or a boron dust. The Deposition Chamber lays its wiring on, which finishes it, and lays the magnetic layer of platters and floppy film, the chromium of a mask blank the gold electrodes of oscillator crystals, and the junctions of a [quantum computer](jsc:quantum_computer)'s qubits, aluminium evaporated in a breath of oxygen from its Gas Inlet. The Packaging Line cuts a finished wafer into its dies and packages each: in ceramic in the Vintage, in epoxy with pins later, on solder balls from the Transition.

A newer era's chip is more work in the same time, so the Plasma Etcher, the Ion Implanter and the Deposition Chamber draw more for its wafer: twice their base draw for a Vintage chip's, three times for a Legacy's, four for a Transition's, six for a Standard's and eight for an Advanced's or an Exa's. A wafer of light takes their base draw.

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Base draw"], "rows": [[{"words": "Plasma Etcher"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Ion Implanter"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Deposition Chamber"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Packaging Line"}, {"words": "3 × 2 × 2"}, {"amount": 20, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/plasma_etcher
caption: The Plasma Etcher, built
height: 160
```

```multiblock
id: jsc:chain/ion_implanter
caption: The Ion Implanter, built
height: 160
```

```multiblock
id: jsc:chain/deposition_chamber
caption: The Deposition Chamber, built
height: 160
```

```multiblock
id: jsc:chain/packaging_line
caption: The Packaging Line, built
height: 160
```

## One chip, step by step

Follow a Vintage memory chip through the chain: a silicon wafer is exposed at the Vintage Lithography Station, then etched, doped, wired and packaged.

```recipes
type: jsc:vintage_lithography
making: jsc:exposed_wafer_memory_vintage
```

```recipes
type: jsc:plasma_etcher
making: jsc:etched_wafer_memory_vintage
```

```recipes
type: jsc:ion_implanter
making: jsc:doped_wafer_memory_vintage
```

```recipes
type: jsc:deposition_chamber
making: jsc:finished_wafer_memory_vintage
```

```recipes
type: jsc:packaging_line
making: jsc:memory_chip_vintage
```

## Chip classes

The Packaging Line also tests the dies of a finished wafer and sorts them into a row of seven bins under its window: the plain chips and classes A to F, as a fab grades its dies. A wafer gives as many plain chips as before, and as many again of each class its chip has, from 2 to 6 classes, so no model costs more wafers.

Each model of a family takes its own class of the chip that makes it: the die for a processor or a graphics card, the memory for a disk or a module, the controller for the rest. So the lot of a bigger model never makes a smaller one: fed an NVMe 8T's nine memory chips, the Advanced Electronics line once made a 4T. A model that fits no other keeps the plain chip, and a plain chip goes to every part that only needs the chip.

A classed chip says its class in its name, "Memory Chip (Advanced, Class A)", and in its tooltip, and carries a dot of paint on its package's corner in its class's colour. The recipe viewer lists the classes apart, and its Packaging Line pages show the bins.

The Exa's processors, stacks and optics are not packaged here: their dies are bonded copper to copper in the Hybrid Bonder ([](jsc:exa_machines)).

> [!SEE] jsc:building_chain_machines, jsc:lithography_stations, jsc:exa_machines
