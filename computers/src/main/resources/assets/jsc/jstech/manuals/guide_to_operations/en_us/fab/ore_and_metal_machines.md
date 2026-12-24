---
section: fab
order: 38
icon: jsc:crusher_roll
covers: [jsc:crusher_drive, jsc:crusher_roll, jsc:grinder_drum, jsc:grinder_drive, jsc:induction_furnace_coil, jsc:induction_furnace_capacitor_bank, jsc:electrolytic_cell_cell_stack, jsc:rolling_mill_roller_table, jsc:rolling_mill_mill_housing, jsc:rolling_mill_work_roll, jsc:wire_drawer_capstan, jsc:crusher_terminal, jsc:grinder_terminal, jsc:induction_furnace_terminal, jsc:electrolytic_cell_terminal, jsc:rolling_mill_terminal, jsc:wire_drawer_terminal]
---
# Ore and metals

These machines take the ore you dig and make the metal you build with. Build the Crusher first ([](jsc:building_chain_machines)).

- The Crusher breaks ore, the block or its raw form, into crushed ore between its toothed rolls: two for each. Now and then it also gives the dust of a rarer metal found with it.
- The Grinder grinds ingots and fluorspar crystals into dust, and logs into wood pulp.
- The Induction Furnace melts dusts and crushed ores into ingots, and metals together into alloys: 2 iron ingots and 1 coke make 2 steel ingots, and iron, chromium and nickel make stainless steel. It also melts sand and coke into metallurgical silicon, and coke and calcite into calcium carbide.
- The Electrolytic Cell splits water into hydrogen and oxygen, with a caustic soda dust in it that is never used up. It splits salt in water into chlorine, hydrogen and caustic soda, refines copper, makes aluminium from alumina and coke, and charges batteries.
- The Rolling Mill rolls an ingot into plate, the plate into sheet and the sheet into foil, one step at a time. It makes paper of wood pulp too.
- The Wire Drawer draws an ingot into rod and the rod into wire, and into the fine bonding wire of the chips.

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

The chain's ores lie in the Overworld, and the later the era of a metal, the deeper and the rarer it is. In a world as it comes they lie scattered in small knots, as the game's own ores do. A world's owner can have them lie in veins instead, great bodies of one ore a long way apart ([](jscore:veins)). The heights in {{table}} hold for both; the spacing and the size are a vein's.

Each ore lies in the stone and the deepslate, except the ones of the last two rows, which lie in the deepslate only. Tin is not in this table: it is the series' own, and lies in every world.

Table: The chain's ores

| Ores | Their middle lies | A vein every | Across, up and down |
| --- | --- | --- | --- |
| Lead, zinc, nickel, aluminium, tantalum, chromium, manganese, mercury | from y 0 to 80 | 12 chunks | 18 blocks, 6 |
| Fluorspar, in its five rocks | from y -32 to 80, down to the tuff, one of its rocks | 12 chunks | 18 blocks, 6 |
| Cobalt, silver, lithium | from y -16 to 40 | 16 chunks | 18 blocks, 6 |
| Zirconium, tungsten, molybdenum, ruthenium | from y -64 to 0, in the deepslate only | 24 chunks | 18 blocks, 6 |
| Ilmenite, magnesium | from y -64 to 0, in the deepslate only | 32 chunks | 18 blocks, 6 |

## From the ore to the metal

For your first ingots you need no machine: raw tin, lead, zinc, silver, nickel, cobalt and manganese melt in the game's furnace and blast furnace, one ingot for each. With a Crusher, one ore gives twice as much. {{table}} shows the way of each ore.

Table: The way of each ore

| Ore | After the Crusher |
| --- | --- |
| Iron, copper, gold, tin, lead, zinc, silver, nickel, cobalt, manganese | a furnace melts the crushed ore into an ingot |
| Chromium, tantalum, tungsten, molybdenum, ruthenium, magnesium | the Induction Furnace melts the crushed ore into an ingot |
| Aluminium | the Chemical Reactor makes alumina of it with caustic soda, and the Electrolytic Cell the ingot, with coke |
| Zirconium | the Induction Furnace refines 4 of the crushed ore to 1 hafnium dust, and melts that into the ingot |
| Mercury | the Induction Furnace gives 100 mB of liquid mercury from each |
| Lithium | the Chemical Reactor makes lithium hydroxide of it, for batteries |
| Fluorspar | nothing more: the Crusher gives its dust at once |
| Ilmenite | the four steps of titanium, below |

{{table}} shows what the Crusher gives besides, by chance. Gallium, arsenic, sulfur, indium and germanium come from nowhere else in the chain.

Table: What the Crusher gives besides

| You crush | It may also give | How often |
| --- | --- | --- |
| Aluminium | Gallium Dust | 25% |
| Copper, gold | Arsenic Dust | 15% |
| Lead | Sulfur Dust | 50% |
| Zinc | Sulfur Dust | 50% |
| Zinc | Indium Dust | 15% |
| Zinc | Germanium Dust | 10% |
| Zirconium | Hafnium Dust | 25% |
| Fluorspar | Fluorspar Crystal | 10% |
| Nickel | Ruthenium Dust | 5% |

Ruthenium goes into the wiring of every Advanced and Exa wafer, so the little that nickel ore gives does not keep a chip factory going: dig ruthenium's own ore.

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

## If something goes wrong

> [!PROBLEM] The furnace does not melt a raw ore.
> It melts only the metals of the first row of the table above. Crush the others, and follow their way.

> [!PROBLEM] The Electrolytic Cell stops though it has salt and water.
> One of its gases has nowhere to go: chlorine and hydrogen come out together, and the cell waits while either is full. Pipe both away, or let out the one you do not want with a Gas Vent ([](jscore:gas_vent)).

> [!PROBLEM] The Electrolytic Cell has water and makes no hydrogen.
> Splitting plain water asks for a caustic soda dust in one of its slots. Make the first from salt, in the same cell.

> [!SEE] jsc:building_chain_machines, jsc:chemistry_machines
