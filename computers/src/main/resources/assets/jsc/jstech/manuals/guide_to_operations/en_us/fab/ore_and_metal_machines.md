---
section: fab
order: 38
icon: jsc:crusher_roll
covers: [jsc:crusher_drive, jsc:crusher_roll, jsc:grinder_drum, jsc:grinder_drive, jsc:induction_furnace_coil, jsc:induction_furnace_capacitor_bank, jsc:electrolytic_cell_cell_stack, jsc:rolling_mill_roller_table, jsc:rolling_mill_mill_housing, jsc:rolling_mill_work_roll, jsc:wire_drawer_capstan, jsc:crusher_terminal, jsc:grinder_terminal, jsc:induction_furnace_terminal, jsc:electrolytic_cell_terminal, jsc:rolling_mill_terminal, jsc:wire_drawer_terminal]
---
# Ore and metals

These machines take the ore you dig and make the metal you build with.

The Crusher breaks ore, the block or its raw form, into crushed ore between its toothed rolls, and now and then gives the dust of a rarer metal found with it. The Grinder grinds ingots, crystals and glass into dust. The Induction Furnace melts dusts into ingots and alloys, sand and coke into metallurgical silicon, and coke and calcite into calcium carbide.

The Electrolytic Cell splits water into hydrogen and oxygen and salt into chlorine, refines copper and makes aluminium from alumina. The Rolling Mill rolls an ingot into plate, sheet and foil, and the Wire Drawer draws it into rod and wire, the fine bonding wire too.

```table
{"caption": "Each machine's size, its step and its draw", "heads": ["Machine", "Size", "Step", "Draw"], "rows": [[{"words": "Crusher"}, {"words": "3 × 3 × 3"}, {"amount": 8, "unit": "s"}, {"amount": 2000, "unit": "W"}], [{"words": "Grinder"}, {"words": "2 × 2 × 2"}, {"amount": 4, "unit": "s"}, {"amount": 1000, "unit": "W"}], [{"words": "Induction Furnace"}, {"words": "3 × 3 × 3"}, {"amount": 8, "unit": "s"}, {"amount": 4000, "unit": "W"}], [{"words": "Electrolytic Cell"}, {"words": "3 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 3000, "unit": "W"}], [{"words": "Rolling Mill"}, {"words": "3 × 2 × 2"}, {"amount": 4, "unit": "s"}, {"amount": 1500, "unit": "W"}], [{"words": "Wire Drawer"}, {"words": "3 × 2 × 1"}, {"amount": 4, "unit": "s"}, {"amount": 1000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/crusher
caption: The Crusher, built
height: 160
```

```recipes
type: jsc:crusher
making: jscore:aluminium_crushed
```

```multiblock
id: jsc:chain/grinder
caption: The Grinder, built
height: 160
```

```recipes
type: jsc:grinder
making: jscore:iron_dust
```

```multiblock
id: jsc:chain/induction_furnace
caption: The Induction Furnace, built
height: 160
```

```recipes
type: jsc:induction_furnace
making: jscore:metallurgical_silicon_lump
```

```multiblock
id: jsc:chain/electrolytic_cell
caption: The Electrolytic Cell, built
height: 160
```

```recipes
type: jsc:electrolytic_cell
making: jscore:aluminium_ingot
```

```multiblock
id: jsc:chain/rolling_mill
caption: The Rolling Mill, built
height: 160
```

```recipes
type: jsc:rolling_mill
making: jscore:copper_plate
```

```multiblock
id: jsc:chain/wire_drawer
caption: The Wire Drawer, built
height: 160
```

```recipes
type: jsc:wire_drawer
```

## Where the ores lie

The chain's ores lie in veins in the Overworld ([](jscore:veins)), and the later the era of a metal, the deeper and the rarer its veins. Each ore lies in the stone and the deepslate, except the ones of the last two rows, which lie in the deepslate only. Tin is not in this table: its veins are the series' own, and its ore lies in every world.

Table: The chain's ores

| Ores | Their middle lies | A vein every | Across, up and down |
| --- | --- | --- | --- |
| Lead, zinc, nickel, aluminium, tantalum, chromium, manganese, mercury | from y 0 to 80 | 12 chunks | 18 blocks, 6 |
| Fluorspar, in its five rocks | from y -32 to 80, down to the tuff, one of its rocks | 12 chunks | 18 blocks, 6 |
| Cobalt, silver, lithium | from y -16 to 40 | 16 chunks | 18 blocks, 6 |
| Zirconium, tungsten, molybdenum, ruthenium | from y -64 to 0, in the deepslate only | 24 chunks | 18 blocks, 6 |
| Ilmenite, magnesium | from y -64 to 0, in the deepslate only | 32 chunks | 18 blocks, 6 |

## Smelting, crushing and refining

Raw tin, lead, zinc, silver, nickel, cobalt and manganese, and their ores, melt into an ingot in the game's furnace and blast furnace, so the first step needs no machine. For the rest, crush the ore in the Crusher, grind it if you need its dust, and melt it in the Induction Furnace.

Ruthenium ore lies in veins of its own in the deepslate, as the Advanced's other metals do. Crush it in the Crusher and melt it in the Induction Furnace: it gives the ruthenium that every Advanced wafer's wiring takes, which the small by-product of nickel ore could not keep up with.

Crushed zirconium ore refines to hafnium in the Induction Furnace: 4 crushed zirconium ores make 1 hafnium dust.

## Titanium

The Exa is built of titanium, and titanium does not melt out of its ore. It is made as the real one is, by the Kroll process:

1. Crush ilmenite, the titanium ore, in the Crusher.
2. In the Chemical Reactor, 2 crushed ilmenite and 1 coke under chlorine give titanium tetrachloride, a liquid. The ore's iron comes with it as ferric chloride, which the Board Etcher uses. Both leave by the reactor's one Liquid Outlet, and a pipe takes from it only a liquid that something on the pipe accepts.
3. In the Chemical Reactor again, the tetrachloride and 2 magnesium ingots under argon leave a titanium sponge.
4. Melt the sponge into an ingot in the Induction Furnace, and roll it as any metal.

Magnesium melts out of its own crushed ore in the Induction Furnace.

```recipes
type: jsc:chemical_reactor
making: jscore:titanium_sponge
```

> [!SEE] jsc:building_chain_machines, jsc:chemistry_machines
