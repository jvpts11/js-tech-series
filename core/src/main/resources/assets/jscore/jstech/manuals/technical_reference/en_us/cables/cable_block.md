---
section: cables
order: 2
icon: minecraft:string
---
# The cable block

## What it is

One block that every mod of the series lays its cables in. Each kind of cable runs in a lane of its own, so cables of different mods share a block without touching.

![Insulated Copper Cable](item:jscore:insulated_copper_cable)

## What it is for

Running energy, data and the computers' peripheral cables through the same space, each kept to its own line. Torches, levers, buttons, pressure plates and the pieces cut with the Saw go into the same block too ([](jscore:saw)).

## How to get it

The block has no item of its own: you get it by laying a cable. J's Core has the Insulated Copper Cable, for energy, and the pipes, both crafted at the Crafting Table ([](jscore:insulated_copper_cable), [](jscore:basic_pipes)). J's Computers has the [data cables](jsc:data_cables), the [peripheral cables](jsc:peripheral_cables) and the [crafting cable](jsc:crafting_interfaces). J's Industrial has the [Industrial Control Cable](jsindustrial:industrial_control_cable) and the [Research Link Cable](jsindustrial:research_groups).

A cable's tooltip says what it is for and how far one run of it reaches.

## How to use it

1. Use a cable on a block to lay it there, as you place any block. Two cables of one kind side by side join by themselves.
2. To lay a whole run, hold the click and look further along: the run is outlined, white where it can be laid and red where something is in the way. Let go, and it is laid, up to 64 blocks at once, taking the cables from your hand.
3. Use a cable of another kind on the same block, and it takes its own lane. Sneak to lay it in the next block instead.
4. Use a dye on a wire to colour it, one dye a wire. Two wires of one kind and of different colours do not join, so two lines run side by side. A wire of no colour joins them all.
5. Hit the block to take out the wire you point at: it comes back as its item, and the other wires stay.
6. Use the Basic Wrench near the end of a wire to set how it meets the block beside it ([](jscore:basic_wrench)), and the Saw to cover a cable with a facade ([](jscore:saw)).

## What can go wrong

> [!PROBLEM] Two cables side by side do not join.
> Only two cables of the same kind and of colours that agree join. An energy cable never joins a data cable, even in one block, and a red wire never joins a blue one. An end set to Off with the wrench does not join either.

> [!PROBLEM] A pipe will not go into a block that holds a cable.
> A pipe and a cable never share a block, though pipes share with pipes and cables with cables. Lay the pipe in the next block.

> [!PROBLEM] The run stopped halfway.
> The line above the hotbar says where and why: something was in the way, the place is protected, the place is not loaded, or no cable was left in your hand.

> [!SEE] jscore:network_probe
