---
section: energy
order: 8
icon: minecraft:redstone
covers_family: jscore:portable_energy_interfaces
---
# Portable Energy Interfaces

## What it is

Two blocks that pass energy to something that moves: the Portable JE Interface and the Portable FE Interface. They exist only with Create installed.

> [!DEFINE] Contraption
> Blocks that a bearing, a piston, a pulley or a train of Create carries off and sets down again.

## What it is for

Charging the batteries of a contraption when it stops, or bringing home the energy a generator made aboard. They do for energy what Create's own portable interfaces do for things and liquids.

## How to get it

Each is crafted of copper, iron, Create's andesite casing and an [Insulated Copper Cable](jscore:insulated_copper_cable), and the one for FE of redstone too. With J's Computers installed they take its copper wire and its electric motor instead. The recipe viewer shows which.

## How to use it

1. Put one on the ground and one on the contraption, so that their faces look at each other when the contraption stops, one or two blocks apart. Two of a kind dock: their faces come out and meet.
2. Join each to its own side by its back. The one for J's Energy needs a cable there, even when the battery is one block away. The one for FE takes a cable, or the battery or machine itself against its back.
3. Leave them alone, and the one that stands gives to the one that is carried. To change that, click one with an empty hand: it then always gives, always takes, or goes back to deciding by itself.
4. With the mod Jade installed, look at one to read whether it is docked and how much passes. Without it, the faces that came out and met say that they are.

Table: What each carries

| Block | The most it passes |
| --- | --- |
| Portable FE Interface | 100,000 FE a tick |
| Portable JE Interface | As much as an [FE Converter](jscore:fe_converters) of its class |

A Portable JE Interface takes the voltage class of the line at its back, and wears that class's colour. Two of different classes do not dock.

## What can go wrong

> [!PROBLEM] They face each other and do not dock.
> They are more than two blocks apart, one does not look straight at the other, one is for FE and the other for J's Energy, or their lines are of different classes.

> [!PROBLEM] They dock and nothing passes.
> Both are set to give, or both to take: click one with an empty hand until it says it decides by itself. Or a battery of J's Energy stands right against an interface: put a cable between them.

> [!SEE] jscore:create_and_sable, jscore:fe_converters
