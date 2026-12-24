---
section: psg_chain_machines
order: 1
icon: jsc:vintage_electronics_workbench
---
# Your bench and your first machine

## The bench

The Vintage Electronics Workbench is where you make the electronic parts of the Vintage by hand: put the ingredients in its nine trays, in any order, and the part is made in its time, as a furnace makes its smelt. It draws 40 W through the socket on its back ([](jsc:psg_power)). Make it at a crafting table:

```recipes
type: minecraft:crafting
making: jsc:vintage_electronics_workbench
```

## How a machine is built

Every machine of the chain is a multiblock: a shape of its own blocks, built in the world, that forms into one machine.

1. Make its blocks: the casings and the entries at a crafting table, its working blocks at a crafting table or at your bench. Its own terminal takes a Machine Terminal, made at your bench, and one of its working blocks, together at a crafting table.
2. Place a Structure Projector and choose the machine on its screen: the blocks still missing show as ghosts where they go ([](jscore:structure_projector)).
3. Place the blocks where the ghosts stand, by hand, or let a Multiblock Builder place them from your inventory, aimed at the projector ([](jscore:multiblock_builder)).
4. Place the terminal last. The machine forms, and its screen opens from the terminal.
5. Join its Power Entry to your energy, and feed its entries: items, liquids and gases each have their own. A band of green takes in, orange gives out, and yellow is energy.

```recipes
type: minecraft:crafting
making: jscore:structure_projector
```

```recipes
type: minecraft:crafting
making: jscore:multiblock_builder
```

## The Crusher

Your first machine. It crushes an ore into two crushed ores, and some ores now and then give the dust of a second metal on the way: gallium from aluminium, indium and germanium from zinc, hafnium from zirconium, sulfur from zinc and lead. A furnace smelts the crushed ores of the first metals into ingots.

Everything in it comes from a furnace and your bench. Smelt raw zinc and raw manganese in the furnace, make a Machine Terminal and the Electric Motors of its drives at the bench, and the rest at a crafting table. {{table}} shows what to make.

Table: The blocks of a Crusher

| Block | How many |
| --- | --- |
| Machine Casing | 20 for the machine, 4 more for its drives and its roll |
| Crusher Drive | 2 for the machine, 1 more for its terminal |
| Crusher Roll | 1 |
| Item Inlet, Item Outlet, Power Entry | 1 of each |
| Crusher Terminal | 1 |

That is about 110 iron ingots, 24 zinc ingots, 18 copper ingots, 4 manganese ingots, a little redstone and a block of glass.

```multiblock
id: jsc:chain/crusher
caption: The Crusher, built
height: 160
```

To see it work, bring it 2,000 W, open its window from the terminal and put an ore in: two crushed ores come out every 8 seconds.

> [!SEE] jsc:building_chain_machines, jsc:ore_and_metal_machines, jsc:electronics_workbench
