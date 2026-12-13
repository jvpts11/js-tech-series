---
section: psg_chain_machines
order: 3
icon: jsc:memory_chip_vintage
---
# Silicon and chips

A chip is a wafer of silicon with its circuit printed on it layer by layer, cut and packaged. You grow the silicon first, then you write the masks it is printed through, then you print the chip.

## The silicon

1. The Induction Furnace makes metallurgical silicon from sand and coke.
2. The Siemens Reactor makes it into polysilicon rods, with hydrogen chloride and hydrogen.
3. The Crystal Puller grows a boule from the rods and a dopant: phosphorus or boron dust.
4. The Wafer Saw cuts the boule into wafers.

## The masks

Every chip is printed through its mask. The Optical Polisher makes a mask plate of cultured quartz, and the Deposition Chamber lays chromium on it: a Mask Blank. Put the blank in the Vintage Lithography Station's mask slot, open its Masks tab, pick the chip and press Write: the station writes the mask by photo-reduction from the drawings it keeps. In the Vintage no computer is needed for it.

## The chip

1. The Vintage Lithography Station exposes each layer of the wafer through its mask, with photoresist. Its mercury lamp's arc tube is made on the Display Line, of quartz and tungsten.
2. The Plasma Etcher etches it, with hydrofluoric acid.
3. The Ion Implanter dopes it.
4. The Deposition Chamber lays its aluminium.
5. The Packaging Line cuts the finished wafer into dies and packages each in ceramic.

A wafer gives chips of several classes, as real chips are sorted by how fast they run: each part asks for its class, and the plain chips go into boards.

```multiblock
id: jsc:chain/lithography_vintage
caption: The Vintage Lithography Station, built
height: 160
```

> [!SEE] jsc:silicon_machines, jsc:lithography_stations, jsc:chip_factory_machines
