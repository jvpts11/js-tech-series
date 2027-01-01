---
section: fab
order: 41
icon: jsc:ion_implanter_analyzer_magnet
covers: [jsc:plasma_etcher_etch_chamber, jsc:ion_implanter_end_station, jsc:ion_implanter_analyzer_magnet, jsc:deposition_chamber_sputter_chamber, jsc:packaging_line_mould_press, jsc:packaging_line_wire_bonder, jsc:plasma_etcher_terminal, jsc:ion_implanter_terminal, jsc:deposition_chamber_terminal, jsc:packaging_line_terminal]
---
# The chip factory

A chip is made in one pass on its wafer, each step a recipe that turns one wafer into the next: a Lithography Station exposes it through the chip's mask ([](jsc:lithography_stations)), and you take it through these four machines for the rest.

1. The Plasma Etcher etches the exposed wafer.
2. The Ion Implanter dopes it with a phosphorus or a boron dust.
3. The Deposition Chamber lays its wiring on, which finishes it.
4. The Packaging Line cuts the finished wafer into its dies, the bare chips, and packages each: in ceramic in the Vintage, in epoxy with pins in the Legacy, on solder balls from the Transition.

The Deposition Chamber has other work besides: the magnetic layer of platters and floppy film, the chromium of a mask blank, the gold electrodes of oscillator crystals, and the junctions of a [quantum computer](jsc:quantum_computer)'s qubits, aluminium evaporated in a breath of oxygen from its Gas Inlet.

{{table}} shows what the wafers of each era take on the way.

Table: What a wafer takes, by era

| Era | Plasma Etcher | Deposition Chamber | Packaging Line |
| --- | --- | --- | --- |
| Vintage | hydrofluoric acid | aluminium | ceramic packages, aluminium bonding wire |
| Legacy | hydrofluoric acid | aluminium | copper foil, gold bonding wire, epoxy resin |
| Transition | chlorine and argon | refined copper | lead-free solder, epoxy resin |
| Standard | chlorine and argon | copper, tungsten, hafnium | lead-free solder, epoxy resin |
| Advanced, Exa | chlorine and argon | cobalt, ruthenium | lead-free solder, epoxy resin |

A newer era's chip is more work in the same time, so the Plasma Etcher, the Ion Implanter and the Deposition Chamber draw more for its wafer: twice their base draw for a Vintage chip's, three times for a Legacy's, four for a Transition's, six for a Standard's and eight for an Advanced's or an Exa's. A wafer of light, of laser diodes or LEDs, takes their base draw. Eight times an Ion Implanter's base is 32,000 W, more than one Insulated Copper Cable carries, so give the later machines several lines or a stronger cable ([](jscore:insulated_copper_cable)).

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

The Packaging Line also tests the dies of a finished wafer and sorts them into the seven slots under OUT on its screen: the plain chips in the first, and classes A to F in the six below it, as a fab grades its dies. Hold the mouse over an empty one to read its class. A wafer gives 8 plain chips of memory or of a controller, or 4 of a processor or a graphics card, and as many again of each class its chip has. A chip has from 2 to 6 classes, or none when only one model is made of it.

Each model of a family takes its own class of the chip that makes it: the die for a processor or a graphics card, the memory for a disk or a module, the controller for the rest. So the chips you lay out for a bigger model never make a smaller one by mistake. A model that fits no other keeps the plain chip, and a plain chip goes to every part that only needs the chip.

A classed chip says its class in its name, "Memory Chip (Advanced, Class A)", and in its tooltip, and carries a dot of paint on its package's corner in its class's colour. The recipe viewer lists the classes apart, and its Packaging Line pages show which slot each goes to.

The Exa's processors go one step further. Their dies come out of the Packaging Line as every other's do, and then the Hybrid Bonder bonds them copper to copper into a processor, where an older era's is assembled at the bench ([](jsc:exa_machines)).

## If something goes wrong

> [!PROBLEM] The Packaging Line stops with a finished wafer in it.
> A bin is full, and it packages a wafer only when all of its dies have room. Take the chips out of every bin, the classes you do not use too: a chest or the network can hold them.

> [!PROBLEM] A recipe refuses my chip.
> It asks for a class of it, or for the chip of another era or microarchitecture. The chip's name says all three.

> [!SEE] jsc:building_chain_machines, jsc:lithography_stations, jsc:exa_machines
