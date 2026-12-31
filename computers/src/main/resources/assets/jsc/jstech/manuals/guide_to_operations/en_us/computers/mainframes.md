---
section: computers
order: 52
icon: jsc:mainframe
shows: [jsc:mainframe]
covers_family: jsc:mainframes
---
# Mainframes

The Mainframe is the computer that directs a network. It decides what the network does and in what order: every item you store, take out or have crafted goes through it. Without one, your computers and racks are only machines joined by a cable.

Every network has exactly one Mainframe, and only the Mainframe runs the Network Manager ([](jsc:network_manager)). Two Mainframes on one network are a conflict, so give each network its own.

> [!DEFINE] Mainframe
> The one computer of a network that runs the Network Manager and orchestrates the network's work.

There is one Mainframe for each era: the Mainframe (Standard), the Vintage, Legacy, Transition and Advanced Mainframes, and the IMB Exa Mainframe. Some makers have their own beside them ({{table:+3}}).

## Placing and joining it

A Mainframe is big: three blocks wide, two tall and two deep. Place a Mainframe block in the middle of the ground floor, on the front row. If the whole 3 by 2 by 2 space is clear, the cabinet forms. If not, the item stays in your hand, and particles outline the blocked spaces so you can see what is in the way.

Every block of the cabinet takes what the Mainframe needs, on any face. Then bring it up in this order:

1. Use the cabinet to open its assembly screen, and put its parts in: an MTX motherboard of its own era, a power supply, one processor at least with its cooler, memory, a disk and a graphics card.
2. Bring energy to it with any cable that carries energy ([](jsc:power_supplies)).
3. Give it a screen: dock an I/O Module and a Console Module on one of its sides, and use a peripheral cable on the Console Module ([](jsc:mainframe_modules)). The Quince Mainframe takes no modules, so a monitor goes against it, or on a peripheral cable ([](jsc:monitors)).
4. Press its power button, and install a system on one of its disks, such as MC-NET, as on any computer ([](jsc:installing), [](jsc:mc_net)). Until then the Mainframe takes no Operations: it refuses each one, and says why.
5. Join it to the routers and the racks with the backbone cable of its era, or of an older era ([](jsc:first_network)). It takes no access cable: run your computers' access cables to a router, and the backbone from the router to the Mainframe.

From the Standard on, the backbone is fibre, and the Mainframe takes fibre only while an Optical Network Card sits in one of its card slots ([](jsc:expansion_cards)).

A new Mainframe comes with an engine already, the Midsoft IQL Server, which plans the network's work ([](jsc:mainframe_services)). You know that all is well when the assembly screen reads ONLINE and LINKED, and the Network program of your computer shows what the network holds ([](jsc:network_interactor)).

## Its parts

{{table}} shows what a Mainframe holds.

```table
{"caption": "What a Mainframe holds", "rows": [[{"words": "Motherboard"}, {"literal": "1 MTX"}], [{"words": "Processors, each with its cooler"}, {"words": "up to 4"}], [{"words": "Memory"}, {"words": "up to 8"}], [{"words": "Expansion cards, graphics cards among them"}, {"words": "up to 6"}], [{"words": "Disks"}, {"words": "up to 4"}], [{"words": "Power supply"}, {"literal": "1"}], [{"words": "Storage slots"}, {"words": "up to 27"}]]}
```

Its disks hold its own system and programs: what the network stores goes on the disks of the servers ([](jsc:storage_servers)). When you need more room for disks, cards or memory than the cabinet has, dock modules on its sides ([](jsc:mainframe_modules)).

Its hardware sets how fast the network works. Its processors add up to its capacity, and the Subframes that work for it add to that ([](jsc:subframes)). Its memory sets a RAM buffer, counted in items: a Vintage memory module gives 1 to 16 items, an Advanced module 2,048 to 32,768 items, and the Exa's biggest 524,288 items. The Mainframe works at the lower of its capacity and its RAM buffer, so a small buffer holds back fast processors.

> [!DEFINE] Subframe
> A computer that lends its capacity and its queues to the Mainframe of its network.

> [!DEFINE] Capacity
> The items per tick that the Mainframe's processors can handle, added up.

The processors run one queue, and each graphics card runs one more. The queues do not share capacity. A weak card can hold its queue down, and the assembly screen then says "A card's queue runs at most at the CPU's speed, and no faster than the card".

## Its assembly screen and its button

A click on the cabinet opens its assembly screen ([](jsc:assembly_screen)). {{table}} says what it shows of the Mainframe.

Table: The assembly screen

| Part | What it shows |
| --- | --- |
| CAPACITY (it/t) | The items per tick its processors can handle, added up. |
| QUEUES | The queues of its processors and graphics cards. |
| RAM BUFFER (it) | The items its memory can buffer, added up over the modules. |
| AUTO START | Turns the Mainframe on by itself when its build stands. |
| FAILOVER | Switches the Mainframe between owner and standby. |
| PWR, DISK and NET | Three lamps: power, disk and network. |
| STANDBY | This Mainframe waits as a standby. |
| CONFLICT | Two owners share one segment of the network. |

Its power button sits on the sill, the ledge at the bottom of the front, in the middle. A click on it switches the Mainframe on or off, whatever you hold. A click anywhere else on the cabinet opens its assembly screen. Sneak-click the cabinet with an empty hand to open or close the service panel. Its processors, memory and cards are seen only through that opening.

```scene
{"balloons": [{"detail": "Their capacity adds up to the speed of the network.", "number": 1, "part": {"box": [4, 6, 5, 16, 8, 11], "x": 15, "y": 1, "z": 16}, "text": "Processors"}, {"detail": "Its size sets the RAM buffer.", "number": 2, "part": {"box": [4, 1, 5, 15, 5, 11], "x": 15, "y": 1, "z": 16}, "text": "Memory"}, {"detail": "Each card runs one more queue.", "number": 3, "part": {"box": [4, 11, 5, 12, 16, 11], "x": 15, "y": 0, "z": 16}, "text": "Graphics cards"}, {"number": 4, "part": {"box": [4, 6, 5, 11, 11, 11], "x": 15, "y": 0, "z": 16}, "text": "Power supply"}, {"number": 5, "part": {"box": [0, 7, 4, 12, 14, 11], "x": 17, "y": 0, "z": 16}, "text": "Disks"}, {"detail": "Click it to switch the Mainframe on or off.", "number": 6, "part": {"box": [7, 3, 14, 9, 6, 16], "x": 16, "y": 0, "z": 16}, "text": "Power button"}, {"detail": "They show that it runs, that it is on a network, and when it has a fault.", "number": 7, "part": {"box": [0, 9, 14, 11, 11, 16], "x": 17, "y": 1, "z": 16}, "text": "Status lamps"}], "blocks": [{"data": "{VisualHardware:3695079,VisualSystems:0,VisualFlags:15}", "state": "jsc:mainframe[facing=south,optical=false]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 17, "y": 0, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=true,era=3,optical=false]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 17, "y": 0, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=true,era=3,optical=false]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 17, "y": 1, "z": 16}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 15, "y": 1, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=true,era=3,optical=false]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:mainframe_part[facing=south,core=false,era=3,optical=false]", "x": 17, "y": 1, "z": 15}], "caption": "A Standard Mainframe, running, with its service panel off so that its parts show. Drag it to turn it.", "height": 130}
```

AUTO START keeps the Mainframe ready. With it on and a valid build, the Mainframe starts at once, as a cold start that runs its self-test. If a change breaks the build, the Mainframe turns off. When the build stands again, it turns on by itself.

## Owner and standby

With the [FAILOVER](jsc:failover) switch off, the Mainframe is an owner: it takes the network segment it stands on, or lays down a network of its own. With FAILOVER on, it is a standby: when an owner is on its network, it attaches to that network and does not run it.

> [!DEFINE] Owner
> The Mainframe that runs its network, with FAILOVER off.

> [!DEFINE] Standby
> A Mainframe that waits on a network an owner runs, ready to take it over.

A standby takes over a network that has no owner. After 3 seconds, which is 60 ticks, one standby runs the network itself. The countdown is saved with the world, so reloading does not restart it. If two owners sit on one segment of a network, the network goes into conflict, and the screen shows CONFLICT.

If you break a Mainframe, it drops the Mainframe of its own era, and the items in its inventory spill out. If it was the last Mainframe of its network, the network ends; its storage and the servers' files stay, and a new Mainframe lays down a new network that finds them ([](jsc:network_identity)).

## The makers' Mainframes

Some Mainframes belong to a maker. Each works like any Mainframe, but has its own cabinet, its own assembly screen and its own bezel. {{table}} lists them.

Table: The makers' Mainframes

| Mainframe | Era | Boards it takes |
| --- | --- | --- |
| Sun Starflare | Vintage | the Sun Starflare System Board |
| Pakard Hyperdome | Legacy | the Pakard sx1000 and sx2000 Cell Boards |
| Pakard Hyperdome 2 | Transition | the Pakard Hyperdome 2, Hyperdome 2 i4 and Hyperdome 2 i6 Cell Boards |
| Quince Mainframe | Transition, Standard and Advanced, one each | the Quince Logic Board of its own ([](jsc:quince_computers)) |
| IMB Exa Mainframe | Exa | the Exa's MTX motherboards |

All of them but the IMB Exa Mainframe are closed hardware. Each takes only the boards of its own line, and no other Mainframe takes those boards. A Hyperdome also takes the later boards of its line: the Legacy Hyperdome takes the Transition's sx2000 cell, and the Hyperdome 2 takes the Standard's i4 cell and the Advanced's i6 cell. Processors and memory always go with the board's own era, so an sx2000 cell takes Transition processors and memory. The Starflare's UltraSPARK modules stand in their own connectors on the board, and the Quince Mainframe runs Quince's systems, Quince OS X Server among them.

A Hyperdome has no FAILOVER switch, because its standby is inside it. Its cabinet is split in two partitions, the left half of the board and the right. The second one stands by once it has a processor and memory of its own, and only then does the screen show it. When the system of the first goes down, the second brings the Mainframe back by itself after 5 seconds.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_mainframe
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_mainframe
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_mainframe
```

```recipes
type: jsc:standard_electronics
making: jsc:mainframe
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_mainframe
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_mainframe
```

The makers' Mainframes are made at their era's bench too, each with its own bezel of polycarbonate. The IMB Exa Mainframe is the Exa's, above, and the Quince Mainframe here is the Standard's.

```recipes
type: jsc:vintage_electronics
making: jsc:starflare_mainframe
```

```recipes
type: jsc:legacy_electronics
making: jsc:hyperdome_mainframe
```

```recipes
type: jsc:transition_electronics
making: jsc:hyperdome_2_mainframe
```

```recipes
type: jsc:standard_electronics
making: jsc:quince_mainframe_standard
```

## If something goes wrong

> [!PROBLEM] The Mainframe does not form.
> Clear the whole 3 by 2 by 2 space, then place it again. The blocked spaces show particles.

> [!PROBLEM] Every Operation stays queued.
> The Mainframe has no system. Install one on it ([](jsc:installing)).

> [!PROBLEM] The fibre does not join the Mainframe.
> Put an Optical Network Card in one of its card slots ([](jsc:expansion_cards)).

> [!PROBLEM] The screen shows CONFLICT.
> Two owners share one segment. Take one of them off the segment, or switch FAILOVER on for one.

> [!PROBLEM] The network is slow.
> Faster processors raise the capacity, and more graphics cards give more queues. Check the memory too: a small buffer holds the capacity back.

> [!PROBLEM] The chat reports a network conflict: two Mainframes share one network.
> Keep one Mainframe on each network, and separate the cables between them.

> [!PROBLEM] A computer's access cable does not join the Mainframe.
> The Mainframe takes only the backbone. Run the access cable to a router, and the backbone from the router to the Mainframe ([](jsc:routers)).

> [!PROBLEM] A Mainframe will not take a Sun or Pakard board.
> Those boards are closed hardware. Put each one in its own Mainframe: the Starflare System Board in the Sun Starflare, a Hyperdome cell in a Pakard Hyperdome or Hyperdome 2.

> [!PROBLEM] The Mainframe does not start when you click its power button.
> No energy reaches it, or its build is not whole. Bring a cable that carries energy to any block of the cabinet ([](jsc:power_supplies)), and check the assembly screen for what it lacks.

> [!SEE] jsc:states_and_queues, jsc:failover
