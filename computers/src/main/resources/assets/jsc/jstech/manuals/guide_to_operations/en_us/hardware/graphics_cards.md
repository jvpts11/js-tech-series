---
section: hardware
order: 21
icon: jsc:gpu_vertex_gtx_970
covers_family: jsc:graphics_cards
---
# Graphics cards

The graphics card draws the picture: it lights the monitors and draws the windows on them. A computer with no graphics card has nothing to show, unless its processor has graphics built in or its board is a server's, which drives one monitor by itself ([](jsc:motherboards)).

Put a card in one of the board's expansion slots, its long one on a PCI Express board, and join a monitor to the computer ([](jsc:monitors)). The bigger cards draw hundreds of watts, so check that the power supply gives enough ([](jsc:power_supplies)). You make a card at the Electronics Workbench of its era ([](jsc:electronics_workbench)).

A card has a memory of its own, the video memory (VRAM). Every monitor uses some of it, a bigger monitor more, and every window that draws a picture of its own uses some too.

> [!DEFINE] Video memory (VRAM)
> The graphics card's own memory. Monitors and the windows that draw pictures use it.

A processor with graphics built in has no video memory of its own. It takes a quarter of the computer's RAM for its picture, up to 1,792 MB. A computer with a graphics card of its own does not share its RAM this way.

In a Mainframe, each card adds one parallel queue: a line of work the Mainframe runs at the same time as the others. A Mainframe with three cards runs four queues, one from its processors and one for each card ([States, priorities and queues](jsc:states_and_queues)).

A card's queue never runs faster than the processors of the Mainframe. A card whose queue runs slower than that is shown in amber, in the tooltip of the QUEUES readout.

Cards go in the board's expansion slots ([Expansion cards](jsc:expansion_cards)). A card in an older slot, or in a slot wired with fewer lanes than the card is wide, runs slower than its tooltip says. {{table}} shows how much of its speed it keeps; each halving of its lanes takes half of what is left, and a card never keeps less than an eighth.

Table: A card in an older slot

| Slot compared with the card | Speed the card keeps |
| --- | --- |
| The same generation or newer | All of it |
| One generation older | Half |
| Two generations older | A quarter |
| Three or more generations older | An eighth, which is the least it keeps |

The same share cuts the video memory the computer counts for the card, and the card's queue.

There are 143 cards, from the VGA-256 to the Exa's Envya Vertex RTX 11090. Hover a card and its tooltip shows you its cores, its video memory, its power, and the slot it was made for.

## A server's card

The slots of most server boards are x8, too short for an ordinary graphics card. Three small cards are made for them, with an edge that short: the Sun XVR-300 in the Transition, the Velocion FlarePro 2270 in the Standard and the Velocion FlarePro WX 2100 in the Advanced. They light the screens of a graphical system and do little else, on 35 W at the most. A server you work only at a prompt needs none.

## The three makers

From the Advanced on, three makers sell graphics cards: Envya its Vertex, Velocion its Radiance, and Integra, the newest, its **Arco**. An Arco gives less than the biggest cards of its years, but it has much video memory for its price and matrix units for models in every one. {{table}} shows its lines.

Table: Integra's Arcos

| Line | Cards | What it is for |
| --- | --- | --- |
| Desk | A310 to A770, B570 and B580; in the Exa, C580 to F770 | A computer's picture and its queue |
| Workstation | Pro A40, A60, B50, B60 and B70 | More video memory and fewer watts, under a copper heatsink: a Pro B50 has 16 GB on 70 W |
| Edge | A580E and A750E | Twice the video memory of the desk's and no fan of its own, for a machine that never stops |

## Two or more cards as one

Two to four cards of the same chip can be linked to run as one:

1. Put the cards in the board's long slots.
2. Set their bridge in the bridge seat, the dotted outline the assembly screen draws over the cards once two of them are in. Some cards need none, as {{table:+2}} shows.
3. Read the GRAPHICS row of the front panel: it shows the link and its gain once they link, or else the lanes each card runs at.

Cards joined by a bridge make one queue, and those that link with no bridge keep a queue each. Either way they count as one card in every score.

{{table}} shows how much linked cards do.

Table: Linked cards

| Cards linked | Power of one card |
| --- | --- |
| 2 | 1.8 times |
| 3 | 2.4 times |
| 4 | 2.8 times |

Each maker links its cards its own way, and each way has its bridge. {{table}} shows them. Not every card links: one that does says so on its tooltip, as in "Links with other cards: SLX".

Table: The links and their bridges

| Link | Cards | Bridge |
| --- | --- | --- |
| SLI | Tridex's Voodoo GFX, two at most | Tridex SLI Cable, a ribbon: each card draws every other line |
| SLX | Envya's Vertex cards, the 6600 GT to the GTX 1080 Ti, up to four | SLX Bridge, 2-way, 3-way or 4-way; the GTX 1080 and 1080 Ti link two at most, on the SLX HB Bridge (on an older SLX Bridge they give 1.5 times one card, not 1.8) |
| CrossWire | Atrion's and Velocion's Radiance cards of one family, the X800 XT to the HD 7970, two at most | CrossWire Bridge |
| CrossWire, bridgeless | the R9 290X, the R9 Fury X, the RX 480, the RX 580 and the RX Vega 64, up to four | none: they link through their slots |
| EVLink | Envya's Tessera compute cards, two at most | EVLink Bridge |

Linked cards share the picture's memory. Over SLI, SLX and CrossWire every card keeps a copy, so the group has the video memory of its smallest card; over EVLink the cards pool it, so the group has all of it.

Every linked card needs eight lanes or more. A board made for two cards wires its second long slot with eight lanes and shares its first slot's lanes with it, so both run at x8 once both hold a card ([Motherboards](jsc:motherboards)). The Advanced's desk boards wire theirs with four, so cards do not link on them: use a workstation's board. The bridge's tooltip says how many cards it links, and the bridge seat says why a pair does not link: two different chips, too few lanes, a bridge of another maker's link, or a bridge where none is wanted.

## Compute cards

Compute cards (Envya's Tessera and Velocion's Radiance MI) have no outputs: they light no monitor, so a computer with only compute cards needs graphics of its own to show a picture. They give their power to the Mainframe's queues and to AI work ([](jsc:ai_racks)), and their tooltip says they light no monitor.

## Video memory for the monitors

A monitor is counted in blocks of its big screen. Its video memory cost is its number of blocks, times the cost of one block in its era.

{{table}} shows the video memory one block of a monitor takes.

Table: Video memory for one block of a monitor

| Era | Video memory for one block |
| --- | --- |
| Vintage | 64 KB (monochrome) or 256 KB (16 colours) |
| Legacy | 4 MB |
| Transition | 16 MB |
| Standard | 64 MB |
| Advanced | 256 MB |
| Exa | 1 GB |
| Singularity | 4 GB |

A big screen of the Standard, 3 blocks wide and 2 high, takes 6 times 64 MB: 384 MB.

A window that draws a picture costs a quarter of a colour block of its era, or a whole block while it is maximised. Only graphical programs take that memory, and a minimised window takes none.

## If something goes wrong

> [!PROBLEM] The monitor stays dark while the computer is off.
> Switch the computer on. Monitors light only while the computer runs.

> [!PROBLEM] The monitor says "The computer has no video output: install a graphics card".
> No graphics card is in the computer, and its processor has no graphics; or it has only compute cards. Put in a card, or use a processor with graphics built in.

> [!PROBLEM] The monitor says "Not enough video memory: this monitor needs <a>, and <b> are free".
> Use a card with more video memory, or fewer or smaller monitors.

> [!PROBLEM] A card does less than its tooltip says.
> It sits in an older slot, or in one wired with fewer lanes than it is wide. Move it to a newer slot, or to one wired with all its lanes.

> [!PROBLEM] The computer no longer starts since the card went in.
> The parts draw more than the power supply gives: the DRAW readout is red. Use a supply with more watts ([](jsc:power_supplies)).

> [!PROBLEM] Two cards do not link.
> Hold the bridge over its seat: it says why. The cards must be of one chip, or of one family for CrossWire, each in a slot with eight lanes or more, with their maker's bridge, or with none from the R9 290X on.

> [!SEE] jsc:monitors, jsc:expansion_cards, jsc:states_and_queues
