---
section: fab
order: 37
icon: jsc:machine_terminal
covers_family: jsc:building_chain_machines
---
# Building a chain machine

What a bench makes by hand, one part at a time, the chain's machines make in numbers: they crush and smelt the ore, roll and draw the metal, run the chemistry, grow the silicon, make the chips and press the boards and screens. Each machine is a multiblock you build block by block in the shape that is its own.

A machine is built of four kinds of block:

- Its casing, one of five by the work it stands: the Machine Casing for the mechanical machines, the Refractory Casing for heat, the Lined Casing for what corrodes, the Vacuum Casing for vacuum and gases, and the Clean Room Casing for the Lithography Stations.
- Its working blocks, which make it what it is: a Crusher's rolls, a Wafer Saw's wire web.
- Its entries, where things go in and come out.
- Its own terminal, which runs it: the Plasma Etcher Terminal for the Plasma Etcher, the Crusher Terminal for the Crusher.

> [!DEFINE] Machine Terminal
> The control cabinet every machine's terminal is made of. At a crafting table, the Machine Terminal and one working block of a machine make that machine's own terminal: the Machine Terminal and an Etch Chamber make the Plasma Etcher Terminal.

## The entries

You tell the entries apart by their opening, which has the shape of what goes through it, and by the lamps round it: green lamps take in, red ones give out, amber ones are a port for a cable.

Table: The entries of a machine

| Entry | Its opening | What goes through |
| --- | --- | --- |
| Item Inlet, Item Outlet | dark slats | items |
| Liquid Inlet, Liquid Outlet | a mouth half full of blue | liquids |
| Gas Inlet, Gas Outlet | a cap full of holes | gases |
| Power Entry | a square gold ring | energy |
| Peripheral Port | gold pins | the [peripheral cable](jsc:peripheral_cables) of a computer that works the machine: a Lithography Station's, an Injection Moulder's or a Large Scale Printer's |
| Data Port | gold contacts in a slot | the network, for a machine that is on it by itself, as the [quantum computer](jsc:quantum_computer) is |

A picture of each, with what to bring to it and how to take a gas from one machine to another, is in [](jscore:ports).

How many of each a machine has is its own. The energy is not in this table, since every machine but the Coke Oven has one Power Entry.

```table
source: jsc:machine_ports
caption: What each machine takes in and gives out
heads: Machine | Items | Liquids | Gases
```

## Building it

1. See the shape on the machine's own page, or have a [Structure Projector](jscore:structure_projector) show it in place before you build it.
2. Build every block at its place, with the machine's own terminal at the terminal's, facing the way you want the machine's front.
3. Wait a moment. The terminal looks for its machine's shape standing whole round it when you place it and whenever a block of the shape changes.
4. Bring energy to its Power Entry, and what it works on to its inlets.

Formed, the machine is drawn as one: its casing and its working blocks merge into its model, its entries become the ports of that model, and its beacon turns while it works. It shows what it is working on, with the colours of what goes in and what comes out.

## Working it

Use the terminal, or any block that merged into the machine, to open its window, with its slots, its tanks and the energy it holds. You can lay things in the slots by hand. To feed it with nobody there, bring things to its inlets and take them from its outlets with whatever moves them:

- Items: a hopper, a pipe, the network's buses, or a [Crafting Interface](jsc:crafting_interfaces), which runs the machine for the network's autocrafting.
- Liquids and gases: J's Core's pipes ([](jscore:basic_pipes)), or another mod's. The machine pushes what it makes into the pipe by itself.
- A liquid by hand: a full bucket used on a Liquid Inlet empties into it, and an empty bucket used on it takes back a liquid you put in by mistake.

{{table}} shows what the small screen in its window says.

Table: What the machine's screen says

| Screen | What it means |
| --- | --- |
| RUNNING | It works. |
| NO INPUT | It waits: what is in its inlets makes nothing it knows, or not enough of it is there. |
| OUT FULL | Its outlets have no room for what it makes. |
| NO POWER | No energy reaches it. |
| UNBUILT | Its shape does not stand whole. |
| OFF | Its own switch is off. |
| REDSTONE | Its redstone setting holds it. |

Every machine but the Coke Oven draws its energy through its Power Entry, and only while it works. The Coke Oven burns part of its own coal, as a real one does. A machine's page gives its draw in watts, and 20 W are 1 FE a tick, so the Crusher's 2,000 W are 100 FE a tick. One Insulated Copper Cable carries 10,000 W ([](jscore:insulated_copper_cable)). In a world whose owner turned J's Energy on, the line has to be of low voltage: a higher one burns the machine ([](jscore:fe_converters)). On a server set to let its computers run free of energy, the machines run free too.

The window's Upgrades tab holds the machine's [upgrades](jscore:upgrades): two in a Vintage machine, or in one that serves every era, three in a Legacy or Transition machine, and four from the Standard on. The Prebuilder, the Preinstaller and the Large Scale Printer take none.

## Making the blocks

A crafting table makes most blocks of a machine out of ingots, plates and glass: the casings, the entries, the mechanical working blocks and the terminal. The electronic ones, such as a laser, a placement head or the Peripheral Port, are assembled at an Electronics Workbench. Every casing is made four at a time.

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
5. Build every block of the shape below, with the Crusher Terminal at the terminal's place, and bring energy to the Power Entry.
6. Open it and put raw iron in its slot. The screen says RUNNING, and 8 seconds later 2 Crushed Iron come out.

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

## Which machine next

You may build the machines in any order their blocks let you. {{table}} is one that works, since each needs only what a furnace, the Vintage bench and the ones before it give.

Table: The machines after the Crusher

| Machine | What you get from it | What its blocks ask for |
| --- | --- | --- |
| Coke Oven | coke, which steel takes, and coal tar | bricks and iron |
| Induction Furnace | steel, stainless steel, and the metals a furnace does not melt | copper, tin and bricks |
| Rolling Mill, Wire Drawer | plates and foils; rods and wire | nickel for the one, diamonds for the other |
| Grinder | the dusts | iron |
| Electrolytic Cell, Chemical Reactor | the chemistry, and aluminium | lead, copper and glass |

With these standing, the rest of the chain is made of what they give ([](jsc:ore_and_metal_machines), [](jsc:chemistry_machines)).

## If something goes wrong

> [!PROBLEM] The machine's screen says UNBUILT.
> A block is missing, out of its place, or another stands where the shape wants its own: hold the shape against a Structure Projector's, from the machine's front. A shape built the other way round, as in a mirror, does not form either.

> [!PROBLEM] The machine stands formed but does nothing.
> Read its screen: the table in the section on working it says what each word means. No energy reaches its Power Entry, what is in its inlets makes nothing it knows, or its outlets are full.

> [!PROBLEM] Under its status the machine says "Power at the BACK: no port there. Use the TOP port."
> A cable, pipe or machine meets the machine on a face where its model draws no port, and a line meets a port only where one is drawn. Move the line to the face the message names. The message goes once the line is moved.

> [!PROBLEM] The machine works, but slowly.
> It draws more than its line brings. Lay it a second line, or feed fewer machines from the one.

> [!PROBLEM] Breaking one block took the machine apart.
> Every block of the shape holds it together: put the block back and the terminal forms it again. Breaking the terminal gives it back to you, still that machine's terminal.

> [!SEE] jsc:ore_and_metal_machines, jsc:lithography_stations
