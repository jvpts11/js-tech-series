---
section: hardware
order: 18
icon: jsc:motherboard_atx_standard_lga1150
covers_family: jsc:motherboards
---
# Motherboards

The motherboard is the board every other part sits on, like the skeleton of a real computer. It decides which processor, memory and cards the computer can take, and which case takes it. So it is the first part you choose and the first you put in: until it is in place, the slots of the other parts stay closed ([](jsc:assembly_screen)).

Hover a board and its tooltip tells you the rest. It names the board's form factor, its firmware, its socket, its memory slots and the kinds of memory it takes, its expansion slots and their bus, whether it drives a screen by itself, whether it has sound of its own, and its era.

> [!DEFINE] Form factor
> The size and mounting standard of a board. It decides which cases take the board.

{{table}} shows the lines of the tooltip.

```table
{"caption": "The lines of the tooltip", "heads": ["Line", "What it tells you"], "rows": [[{"literal": "<form factor> form factor"}, {"words": "The size of the board, which decides which case takes it."}], [{"literal": "Firmware: <kind>"}, {"words": "The firmware on the board, its era's: a text BIOS, a blue BIOS or a UEFI ([](jsc:firmware)). A board that says none has nothing on it yet."}], [{"literal": "<n>x <socket>  |  <n> RAM (<kinds>)  |  <n>x <bus>"}, {"words": "The processor slots and their socket. The memory slots and the kinds of memory it takes. The expansion slots, and the bus of the first of them."}], [{"literal": "Its slots take <bus> cards too"}, {"words": "Some of the expansion slots are of an older bus."}], [{"literal": "Has a screen output of its own, for its console"}, {"words": "A server board drives a monitor by itself, so a server built on it needs no graphics card and keeps its expansion slots for other cards. Every other board but an all-in-one's says it has none: a monitor on it needs a graphics card, or a processor with graphics."}], [{"literal": "On-board audio"}, {"words": "Boards from the Transition on have sound of their own."}], [{"literal": "Seats parts of its own era only"}, {"words": "The processor, the memory and the sound card have to be of the board's era. Other cards go by their bus."}]]}
```

## A board and its case

Each computer takes only some boards, and only boards of its own era. {{table}} shows which ones.

Table: The boards each computer takes

| Computer | Era | Boards it takes |
| --- | --- | --- |
| Personal Computer | Vintage | Baby-AT and AT |
| Personal Computer | Legacy and later | ATX only |
| Workstation Computer | Every era | EATX, with one socket or two |
| Crafting Computer | Vintage | Baby-AT and AT |
| Crafting Computer | Legacy and later | ATX only |
| Cluster Management Computer | Vintage | Baby-AT and AT |
| Cluster Management Computer | Legacy and later | ATX and EATX |
| Server, of a rack or a Floor Server | Every era | EEB and EATX |
| Mainframe | Every era | MTX only |
| WAN Gateway Computer | Every era | MTX only |
| Mining Computer | Transition and later | MNG only |

Hold a board of another era or form factor over the slot, and the window says "This case takes only a board of its own size and era".

A cheaper board may have fewer memory slots or expansion slots than the case has room for. The window then shows only the slots the board has.

## Where a board comes from

You assemble a motherboard at the Electronics Workbench of its era, on the jig of its form factor, which the bench never uses up ([](jsc:electronics_workbench)). A board made this way has no firmware on it: a computer built on it turns its fans and nothing more. Before you use it, a Preinstaller has to write its firmware ([](jsc:computer_making_machines)).

If you have no Preinstaller yet, use a board that already has its firmware: the IT Technician sells them ([](jsc:computer_villagers)), and the computers and cartons of abandoned buildings hold them ([](jsc:abandoned_buildings)).

## The expansion slots

The expansion slots run on a bus. The buses, from the oldest to the newest, are ISA, PCI, AGP 2x, AGP 4x, AGP 8x, and PCI-e 1.0 to 8.0; Sun's Vintage boards have SBus, a bus of their own. A card needs a slot of its bus's family ([the bus family](jsc:build_refusals)).

Many boards have slots of two families, as the real ones did. The Vintage's Baby-AT board has ISA slots alone, its AT boards have them beside PCI ones, and the best of them has an AGP slot for the graphics card too. The Legacy's desk boards have one AGP or PCI-e slot for the graphics card, and PCI slots for the rest. The Transition's keep a PCI slot beside their PCI-e ones, and so do a few of the server boards.

Each PCI-e slot also has a width and the lanes it is wired with, as its chipset laid it out: the long slot first, an x1 slot between two long ones so two thick cards fit, and on a board made for two graphics cards the two long slots sharing their lanes ([Expansion cards](jsc:expansion_cards)).

## The makers' own boards

Sun's, Prophet's and Pakard's boards take only their houses' processors, SPARC or Itanic. The boards of their workstations are each made for one machine ([](jsc:workstation_computers)): some also go in a server or a gateway of the same house, and none in any other case. The Sun-4c's and the SPARKstation 5's have their processor soldered on. The boards of their Mainframes go only in those Mainframes ([](jsc:mainframes)). Quince's logic boards, too, go each in one machine of Quince's alone ([](jsc:quince_computers)). Every one of these boards is assembled on a jig of its own.

## If something goes wrong

> [!PROBLEM] It does not go into the case.
> The case takes only some form factors, and only boards of its own era. Check {{table:-1}}.

> [!PROBLEM] The computer switches on, its fans turn, and nothing more happens.
> Its board has no firmware: the window says NO FIRMWARE. A Preinstaller writes it ([](jsc:computer_making_machines)).

> [!PROBLEM] A part sits in the window but does nothing.
> You changed the board for one with fewer slots. Take the part out, or use a board with more slots of that kind.

> [!PROBLEM] A card does not go into a server.
> A server takes only graphics cards and storage cards, in the slots that both its board and its case have. A small server has only one or two, of which a graphics card takes one. Build the server on a server board, which has a screen output of its own, and its slots stay free for storage cards.

> [!SEE] jsc:eras, jsc:processors, jsc:memory
