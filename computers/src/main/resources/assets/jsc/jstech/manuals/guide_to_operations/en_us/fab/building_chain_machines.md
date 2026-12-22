---
section: fab
order: 37
icon: jsc:machine_terminal
covers_family: jsc:building_chain_machines
---
# Building a chain machine

What a bench makes by hand, one part at a time, the chain's machines make in numbers: they crush and smelt the ore, roll and draw the metal, run the chemistry, grow the silicon, make the chips and press the boards and screens. Each machine is a multiblock you build block by block in the shape that is its own.

A machine is built of four kinds of block. Its casing, one of five by the work it stands: the Machine Casing for the mechanical machines, the Refractory Casing for heat, the Lined Casing for what corrodes, the Vacuum Casing for vacuum and gases, and the Clean Room Casing for the Lithography Stations. Its working blocks, which make it what it is: a Crusher's rolls, a Wafer Saw's wire web. Its entries, where things go in and come out. And its own terminal, which runs it: the Plasma Etcher Terminal for the Plasma Etcher, the Crusher Terminal for the Crusher.

> [!DEFINE] Machine Terminal
> The control cabinet every machine's terminal is made of. At a crafting table, the Machine Terminal and one working block of a machine make that machine's own terminal: the Machine Terminal and an Etch Chamber make the Plasma Etcher Terminal.

You tell the entries apart by their connector and their band: green takes in, orange gives out, yellow is energy, and the cyan Peripheral Port links a Lithography Station to its computer. The Data Port, in the network cables' blue, puts a machine on the network by itself; the [quantum computer](jsc:quantum_computer) has one. The Item Inlet and Item Outlet take and give items, the Liquid Inlet and Liquid Outlet liquids, the Gas Inlet and Gas Outlet gases, and the Power Entry takes energy.

Build every block at its place, with the machine's own terminal at the terminal's, facing the way you want the machine's front. A [Structure Projector](jscore:structure_projector) shows you the shape before you build it. The terminal looks for its machine's shape standing whole round it a moment after you place it and whenever a block of the shape changes, and its window says the machine is not formed while none stands.

Formed, the machine is drawn as one: its casing and its working blocks merge into its model, its entries draw nothing of their own, and its beacon turns while it works. It shows what it is working on, with the colours of what goes in and what comes out.

Use the terminal to open the machine's window, with its slots, its tanks and the energy it holds. Things go in through its inlets and come out through its outlets, from and to whatever moves them: a hopper, a pipe, the network's buses or a [Crafting Interface](jsc:crafting_interfaces), which runs it for the network's autocrafting.

The window's Upgrades tab holds the machine's [upgrades](jscore:upgrades): two in a Vintage machine, or in one that serves every era, three in a Legacy or Transition machine, and four from the Standard on.

Every machine but the Coke Oven draws its energy at low voltage through its Power Entry, and only while it works. The Coke Oven burns part of its own coal, as a real one does. On a server set to let its computers run free of energy, the machines run free too.

## Making the blocks

A crafting table makes the blocks of a machine's shape out of ingots, plates and glass: the casings, the entries, the working blocks and the terminal. Every casing is made four at a time.

{{table}} shows the five casings.

Table: The five casings

| Casing | For | Made from |
| --- | --- | --- |
| Machine Casing | mechanical machines | iron ingots and zinc ingots |
| Refractory Casing | heat | bricks and iron ingots |
| Lined Casing | what corrodes | glass and iron ingots |
| Vacuum Casing | vacuum and gases | copper ingots and stainless steel plates |
| Clean Room Casing | the Lithography Stations | aluminium plates and glass fibre |

![The Machine Terminal](item:jsc:machine_terminal)

The Machine Terminal itself is made at the Vintage Electronics Workbench ([](jsc:electronics_workbench)). Each machine's working blocks and its terminal have recipes of their own, which the recipe viewer shows beside the machine.

## Your first machine, the Crusher

The Crusher needs only what a furnace and the Vintage bench give you. Raw zinc and raw manganese melt into ingots in the game's furnace ([](jsc:ore_and_metal_machines)).

1. At the Vintage bench, make a Machine Terminal and an Electric Motor.
2. At a crafting table, make Machine Casing, a Power Entry, an Item Inlet and an Item Outlet.
3. Make the Crusher Drive from a Machine Casing, an Electric Motor and iron blocks, and the Crusher Roll from a Machine Casing, iron ingots and manganese ingots.
4. Put the Machine Terminal and a Crusher Drive together: they make the Crusher Terminal.
5. Build every block of the shape below, with the Crusher Terminal at the terminal's place, and bring low-voltage energy to the Power Entry.

```multiblock
id: jsc:chain/crusher
caption: The Crusher, built
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:machine_casing
```

```recipes
type: minecraft:crafting
making: jsc:crusher_drive
```

```recipes
type: minecraft:crafting
making: jsc:crusher_roll
```

```recipes
type: minecraft:crafting
making: jsc:power_entry
```

```recipes
type: minecraft:crafting
making: jsc:item_inlet
```

```recipes
type: minecraft:crafting
making: jsc:crusher_terminal
```

## If something goes wrong

> [!PROBLEM] The machine's window says it is not formed.
> A block is missing, out of its place, or another stands where the shape wants its own: hold the shape against a Structure Projector's, from the machine's front.

> [!PROBLEM] The machine stands formed but does nothing.
> No energy reaches its Power Entry, what is in its inlets makes nothing it knows, or its outlets are full.

> [!PROBLEM] Under its status the machine says "Power at the BACK: no port there. Use the TOP port."
> A cable, pipe or machine meets the machine on a face where its model draws no port, and a line meets a port only where one is drawn. Move the line to the face the message names. The message goes once the line is moved.

> [!PROBLEM] Breaking one block took the machine apart.
> Every block of the shape holds it together: put the block back and the terminal forms it again. Breaking the terminal gives it back to you, still that machine's terminal.

> [!SEE] jsc:ore_and_metal_machines, jsc:lithography_stations
