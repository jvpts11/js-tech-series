---
section: fab
order: 34
icon: jsc:vintage_electronics_workbench
shows: [jsc:vintage_electronics_workbench, jsc:legacy_electronics_workbench, jsc:transition_electronics_workbench, jsc:standard_electronics_workbench, jsc:advanced_electronics_workbench, jsc:exa_electronics_workbench]
---
# The Fab, from the ore to a computer

The Fab is everything that turns what you dig into the parts of a computer: your Electronics Workbench, and the machines of the chain, each a multiblock you build first ([](jsc:building_chain_machines)). You do not need all of it at once. A bench makes the parts of its era by hand, and each machine you add makes more of them, or makes what a bench cannot.

> [!DEFINE] Fab
> A factory that makes chips and the parts round them, as the chip makers call their plants.

You can have a computer before you have a Fab. The abandoned buildings hold parts and whole machines, and an IT Technician, a villager, sells parts for emeralds ([](jsc:abandoned_buildings), [](jsc:computer_villagers)). The Fab is how you make the part you want, as many times as you want it.

## The order you use it in

1. Crush, grind and smelt the ore, then roll and draw the metal ([](jsc:ore_and_metal_machines)). That page also says where each ore lies.
2. Run the chemistry: the liquids and gases the later machines ask for ([](jsc:chemistry_machines)).
3. Grow the silicon and saw it into wafers ([](jsc:silicon_machines)).
4. Make the chips, one pass to each wafer: a Lithography Station exposes it ([](jsc:lithography_stations)), and the chip factory's machines do the rest ([](jsc:chip_factory_machines)).
5. Make the boards, the parts beside the chips, the glass and the screens ([](jsc:board_machines)).
6. Assemble the parts at your Electronics Workbench ([](jsc:electronics_workbench)), or let an Electronics Assembly Line assemble them on its own ([](jsc:electronics_assembly_lines)).
7. For the Exa, bond the dies and draw the hollow-core fibre in its own two machines ([](jsc:exa_machines)).
8. With the Preinstaller, write the firmware of the motherboards you made, since none starts anything without it, and put whole computers together with the Prebuilder ([](jsc:computer_making_machines)).

The chain's own parts, made on the way, are listed with the era each first appears in and the machine that makes it ([](jsc:chain_parts)). Books are printed off the chain, at the Large Scale Printer ([](jsc:large_scale_printer)).

## What you need first

You need energy. The benches and every machine but the Coke Oven run on it, and this mod has no generator: it comes from J's Industrial, or from any mod that makes FE, by cable ([](jscore:fe_energy)). The first bench draws 40 W, and the first machine 2,000 W.

## Your first steps

You start with one bench and a furnace. At a crafting table, make the Vintage Electronics Workbench from oak planks, iron ingots, a copper ingot, a glass pane and a crafting table. Place it, and bring a cable with energy to its back.

```recipes
type: minecraft:crafting
making: jsc:vintage_electronics_workbench
```

The Vintage bench makes the parts your first machines are built round, the cabinet of every machine's terminal and the electric motor among them, and it makes the bench of the next era. That bench takes the Vintage bench itself, steel plates and parts that come from the chain, so you climb the eras one bench at a time ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:legacy_electronics_workbench
```

Your first machine, the Crusher, needs only what a furnace and the Vintage bench give you ([](jsc:building_chain_machines)).

## Switching the chain off

A server can switch the mod's own chain off with `survival.own_chain` in `jscomputers-server.toml`; it is on by default. Off, the recipes of the chain's machines, from the ore to the chip, are not loaded, and the chain's ores are not laid in chunks made afterwards, so the ores already in the world stay. The parts then come from J's Industrial's chain where it is installed, or you find them in the abandoned buildings and buy them from villagers only ([](jsc:abandoned_buildings), [](jsc:computer_villagers)).

## If something goes wrong

> [!PROBLEM] A machine you built does not start.
> It is a multiblock: check that every block of its shape is in place, and that it gets its energy ([](jsc:building_chain_machines)).

> [!PROBLEM] A recipe asks for something no machine of yours makes.
> It comes from an earlier step of the chain. Follow the steps above back to the machine that makes it, or look it up in your recipe viewer ([](jsc:jei_and_emi)).

> [!PROBLEM] The machines stand, but none of them makes anything, and the recipe viewer shows nothing of theirs.
> The server has the chain switched off, as the section above says.

> [!SEE] jsc:electronics_workbench, jsc:building_chain_machines, jsc:achievements_fab
