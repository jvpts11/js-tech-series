---
section: psg_computer_first
order: 1
icon: jsc:vintage_personal_computer
---
# The parts

Every part is made at your Vintage bench, from what the chain gives you. {{table}} is the shopping list of the simplest computer that runs.

Table: A first computer

| Part | Made of, besides the chain's metals |
| --- | --- |
| Vintage Personal Computer, the case | steel plates, an etched board, its moulded bezel |
| MF Baby-AT I Motherboard | a populated board, Socket 3, the SIMM and ISA slots, the IDE header, the AT power connector; assembled on its Board Jig (Baby-AT) |
| Integra 486SX, the processor | a processor chip of its class, its Socket 3 |
| Stratix Layer SIMM-4, the memory | eight memory chips of their class, an etched board |
| MF PowerBasic 200, the power supply | a transformer, inductors, capacitors, a controller chip, a case fan |
| Vaultis Trench HDD 20M, the disk | a platter, a magnetic head, an electric motor, a controller chip |
| VGA-256, the graphics card | a graphics chip, a memory chip, capacitors, inductors, an etched board |
| Mono I Monitor | a tube screen from the Display Line, an etched board, its moulded bezel |
| Floppy Drive | an electric motor, a magnetic head, an etched board, its moulded bezel |

A Stock Cooler (Vintage) over the processor keeps it cool. Join the Floppy Drive and the monitor to the case with Vintage Peripheral Cables, or stand them against it.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_personal_computer
```

```recipes
type: jsc:vintage_electronics
making: jsc:motherboard_babyat_vintage
```

```recipes
type: jsc:vintage_electronics
making: jsc:cpu_integra_486sx
```

> [!DEFINE] Populated board
> An etched board with its chips, oscillator, capacitors and inductors soldered on: the heart of a motherboard.

Parts of other makes and models fit the same case. What must match is the processor's socket and the memory's kind with the board, and the supply's watts with what the parts draw: the pages of the processors and the motherboards say which goes with which.

> [!SEE] jsc:psg_assemble, jsc:motherboards, jsc:processors
