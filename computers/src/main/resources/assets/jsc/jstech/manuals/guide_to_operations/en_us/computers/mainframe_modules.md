---
section: computers
order: 52
icon: jsc:mainframe_module_connector
shows: [jsc:mainframe_module_connector]
covers_family: jsc:mainframe_modules
---
# Mainframe modules

A Mainframe grows sideways. When its cabinet has no room left for disks, cards or memory, you dock a module beside it: a cabinet of its own that adds what it holds to the Mainframe ([](jsc:mainframes)). Each side of a Mainframe has a module port behind a blanking cover, and takes up to four modules, each one chained on the outer side of the one before.

> [!DEFINE] Module port
> The connector on the side of a Mainframe's cabinet that a module plugs into. Its cover comes off when the first module docks on that side.

{{table}} shows what each module is for.

Table: The eight modules

| Module | What it does |
| --- | --- |
| I/O Module | Optical drives, hot-swap bays and USB ports used as on a PC, and the peripheral port the console cable starts from. The Mainframe's system reads its discs and sticks as its own drives. |
| Console Module | A screen and a keyboard for the Mainframe: sit at it to use the Mainframe. It needs a console cable to an I/O Module beside it, and a free video output of the Mainframe. |
| Storage Module | Six drive bays: the Mainframe uses their drives as its own. |
| Card Expansion Module | Seven card slots behind the board's switch: the cards count with the Mainframe's, through the switch. |
| Power Module | A UPS for the Mainframe: 2.7 MJ and 3 kW, or 5.4 MJ and 6 kW on lithium in the Advanced and the Exa. It takes energy at the back of its back blocks. |
| Tape Library Module | Ten tapes of its era for the Backup Service, a library numbered after the network's racks'. |
| Cooling Module | The Advanced's and the Exa's: a coolant distribution unit. Cold water comes in on the roof of its front block and leaves hot on the roof of its back block, and the Mainframe sheds that much more heat. A bucket of water fills it. |
| Memory Expansion Module | Sixteen modules of its era: the Mainframe's index of items has more memory. |

## Docking one

A module docks only on a Mainframe of its own style: a Vintage module on a Vintage Mainframe, a Starflare module on a Starflare. No module is made in the style of the Quince Mainframe, so that one takes none. A module is a block wide, two tall and two deep.

1. Stand in front of the Mainframe, and place the module against its side, facing the same way as the Mainframe. When that side has modules already, place it beside the last one.
2. Look at the covers: when they come off, the module is docked, and the Mainframe uses what you put in it.
3. Put parts in with your hand ({{table}}).

A module that docks on nothing, or on another style's Mainframe, keeps its covers shut and does nothing.

Everything is done on the module in the world. Only the Cooling Module has a window of its own.

The front of a module tells you how it stands. Its green lamp is lit while the Mainframe runs. The Power Module shows where the power comes from, how much of what it can carry the Mainframe draws, and how full its battery is: on two needles in the Vintage, on rows of lights in the Legacy, on a display after that. The Cooling Module shows the heat it is carrying, and its amber lamp is lit while it rests with the Mainframe running. The Tape Library Module shows how many tapes are in and whether its drive is busy. The screen of the Console Module is dark while the Mainframe is off, or while no console cable joins it.

Table: Putting parts in a module

| You want to | Do this |
| --- | --- |
| Put in a disk, a card, a memory module or a tape | Use the module with it in your hand. It goes in the first free place. |
| Take the last part out | Sneak and use the module with an empty hand. |
| Reach the cards of a Card Expansion Module | Sneak and use it with an empty hand to take its cover off, and again to put it back. With the cover off, an empty hand takes the last card out. |
| Join a Console Module to the I/O Module beside it | Use a peripheral cable on it. The cable is spent, and becomes the short console cable. |

> [!NOTE] Break a module, and it comes back as an item, with the parts it held beside it.

## Cooling a Mainframe with water

The Cooling Module takes a Mainframe's heat into water: up to 16 kW, a millibucket a second for each kilowatt the Mainframe draws. The liquid is plain **water**, and a **bucket** puts it in. Its connections are on its roof and at its back ({{table}}).

Table: The Cooling Module's connections

| Connection | Where |
| --- | --- |
| COLD: Cold Water, or plain water, goes in | The roof of its front block |
| HOT: Hot Water comes out | The roof of its back block |
| Energy, low voltage, up to 500 W | The back of its bottom back block |

1. Dock the Cooling Module on an Advanced or an Exa Mainframe, and bring energy to its back.
2. Build a Dry Cooler near it. No CDU is needed: the module is one.
3. Pipe the module's HOT port to the Dry Cooler's Liquid Inlet, and the Dry Cooler's Liquid Outlet back to the module's COLD port. The two ports stand side by side, so dye the two pipes different colours where they touch.
4. Use a bucket of water on the module, on any of its blocks. The line over your hotbar says how much it holds: 2,000 mB at most, two buckets.

Use the module with an empty hand to open its window: its two waters, its energy and whether it works. It works while the Mainframe runs, and waits while it is off. The ports, the pipes and the Dry Cooler are the same as a rack's, which [](jsc:liquid_cooling) tells in full.

## How to make one

A module is made at the bench of its Mainframe's era ([](jsc:electronics_workbench)), around the Module Cabinet of its style, and every Module Cabinet holds one Mainframe Module Connector. Here are the connector, the Standard's cabinet and the module made of it.

```recipes
type: jsc:vintage_electronics
making: jsc:mainframe_module_connector
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_module_cabinet
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_storage_module
```

## If something goes wrong

> [!PROBLEM] The module does nothing and its covers stay shut.
> It is docked on nothing. Check that it stands against the Mainframe's side, or the last module of that side, facing the same way, and that the Mainframe is of the same style.

> [!PROBLEM] A side takes no more modules.
> Four modules is the most on one side. Use the other side.

> [!PROBLEM] The game says "That part does not fit this Mainframe."
> A module takes what its Mainframe takes: the memory its board takes, and disks and cards of its era or an older one.

> [!PROBLEM] The Console Module shows no picture.
> Its console cable is missing, or the Mainframe has no free video output for it. Use a peripheral cable on it, and put a graphics card in the Mainframe ([](jsc:mainframes)).

> [!PROBLEM] The Cooling Module does nothing.
> It waits while the Mainframe is off. With the Mainframe on, it has no water, or its Hot Water has nowhere to go: use a bucket of water on it, and check the pipe from its HOT port to the Dry Cooler.

> [!SEE] jsc:mainframes, jsc:liquid_cooling
