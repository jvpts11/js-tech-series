---
section: computers
order: 50
icon: jsc:russet_128k
covers_family: jsc:quince_computers
---
# Quince's computers

Quince makes its own computers, from the Russet 128K of the Vintage to the coloured qRusset of the Advanced. Each is a Personal Computer in every way but its case: you install a system on it, run programs and reach the network from it ([](jsc:personal_computers)). Quince's Pro machines, the Russet Power G4 and the two Russet Pros, are Workstation Computers, each in its own case on its own logic board ([](jsc:workstation_computers)).

```scene
{"blocks": [{"state": "jsc:russet_128k[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "The Russet 128K, Quince's first all-in-one. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

{{table}} shows the machines of each era, and the systems Quince made for them.

Table: Quince's computers by era

| Era | All-in-ones | Towers and the Studio | Systems |
| --- | --- | --- | --- |
| Vintage | Russet 128K | None | Quince System |
| Legacy | qRusset G3, in six flavours | Russet Power G4 | Quince OS 9, Quince OS X |
| Transition | qRusset (White) | Russet Pro (Transition) | Quince OS X |
| Standard | qRusset (Slim) | Russet Pro (Standard) | Quince OS X |
| Advanced | qRusset, in seven colours | Russet Studio | quinceOS |

A Quince machine comes with no system, as every computer does. No Quince has a bay for a drive, so to install one you join a drive to it and put the system's medium in ([](jsc:drives), [](jsc:installing)).

## Its parts

Quince's hardware is closed. Each machine takes only its own Quince Logic Board, and that board goes in no other case. The memory, the disks and the cards are the common ones. The Russet Pros take the Quince Heat Sink of their era over the processor.

An all-in-one carries its screen in its own block. Its glass shows what the machine shows, as a monitor does: use the glass to sit down at it, and use the case anywhere else to open its parts. Its sound comes from its own case.

The towers need a monitor, and Quince makes one for each era from the Legacy on: the tube in clear graphite plastic, then the aluminium-framed flat panel, the black glass to its rim, and the hairline bezel. Each is a monitor of its era in every way, and flat ones join into one big screen only with others of their own kind.

## Its cables and its button

The all-in-ones and the Studio take their cables only from behind, and their power button is behind them too. A tower takes cables as a Personal Computer does, its power button is on its front, and sneaking as you use it takes its left side off.

Switch a Quince machine on while you sneak, and it stops at its start-up choices before it starts: Open Firmware's prompt on the Legacy (type quince-boot to go on, or shut-down to switch it off), the Startup Manager on the Transition and the Standard, and the Startup Options on the Advanced. Pick a disk with the arrow keys and press Enter. The Russet 128K has no choices.

## Its other machines

Quince also makes three Crafting Computers, in the cases of the Russet Pro (Transition), the Russet Pro (Standard) and the Russet Studio ([](jsc:crafting_computers)). Make one of the machine, empty, and its era's Crafting Card. Each takes its own Quince Logic Board, the machine's board with four slots for the Crafting Cards: make it of the machine's board and the PCIe x16 Slots it lacks, on that board's jig.

From the Transition on, Quince makes a WAN Gateway Computer too, the gateway in its brushed aluminium ([](jsc:wan_gateways)). It takes Quince's Logic Board for the Mainframe of its era, as the Quince Mainframe does ([](jsc:mainframes)), and runs Quince's systems.

## How to make it

Each machine and its logic board are made at the bench of its era ([](jsc:electronics_workbench)). Here is the first of them, and the recipe viewer shows the others.

```recipes
type: jsc:vintage_electronics
making: jsc:russet_128k
```

A machine sold in several colours is made in its first, and you dye it, empty, at a crafting table for the others: the qRusset G3 is made in Bondi Blue, and the coloured qRusset in blue.

## If something goes wrong

> [!PROBLEM] A motherboard will not go in.
> A Quince machine takes only its own Quince Logic Board.

> [!PROBLEM] The screen shows the Sad Quince.
> The parts do not make a computer: the line under it says what is missing, such as a processor or memory. Switch the machine off and put the part in.

> [!PROBLEM] The machine stays at the Startup Manager.
> You switched it on while you sneaked. Pick a disk and press Enter.

> [!PROBLEM] You cannot find its power button.
> On an all-in-one and on the Studio it is behind, near the cables.

> [!SEE] jsc:personal_computers, jsc:firmware
