---
section: hardware
order: 21
icon: jsc:gpu_vertex_gtx_970
covers_family: jsc:graphics_cards
---
# Graphics cards

The graphics card draws the picture: it lights the monitors and draws the windows on them. A computer with no graphics card has nothing to show, unless its processor has graphics built in.

A card has a memory of its own, the video memory (VRAM). Every monitor uses some of it, a bigger monitor more, and every window that draws a picture of its own uses some too.

> [!DEFINE] Video memory (VRAM)
> The graphics card's own memory. Monitors and the windows that draw pictures use it.

A processor with graphics built in has no video memory of its own. It takes a quarter of the computer's RAM for its picture, up to 1,792 MB. A computer with a graphics card of its own does not share its RAM this way.

In a Mainframe, each card adds one parallel queue: a line of work the Mainframe runs at the same time as the others. A Mainframe with three cards runs four queues, one from its processors and one for each card ([States, priorities and queues](jsc:states_and_queues)).

A card's queue never runs faster than the processors of the Mainframe. A card whose queue runs slower than that is shown in amber.

Cards go in the board's expansion slots ([Expansion cards](jsc:expansion_cards)). A card in an older slot, or in a slot wired with fewer lanes than the card is wide, runs slower than its tooltip says. The table shows how much of its speed it keeps; each halving of its lanes takes half of what is left, and a card never keeps less than an eighth.

{{table}} shows a card in an older slot.

Table: A card in an older slot

| Slot compared with the card | Speed the card keeps |
| --- | --- |
| The same generation or newer | All of it |
| One generation older | Half |
| Two generations older | A quarter |
| Three or more generations older | An eighth, which is the least it keeps |

The same share cuts the video memory the computer counts for the card, and the card's queue.

There are 116 cards, from the VGA-256 to the Exa's Envya Vertex RTX 11090. Hover a card and its tooltip shows you its cores, its video memory and its power.

## Two or more cards as one

Two to four cards of the same chip can be linked to run as one. Put them in the board's long slots, then set their bridge in the bridge seat, the dotted outline the assembly screen draws over the cards once two of them are in. Linked cards make one queue and count as one card in every score.

{{table}} shows how much linked cards do.

Table: Linked cards

| Cards linked | Power of one card |
| --- | --- |
| 2 | 1.8 times |
| 3 | 2.4 times |
| 4 | 2.8 times |

Each maker links its cards its own way, and each way has its bridge. {{table}} shows them.

Table: The links and their bridges

| Link | Cards | Bridge |
| --- | --- | --- |
| SLI | Tridex's Voodoo GFX, two at most | Tridex SLI Cable, a ribbon: each card draws every other line |
| SLX | Envya's Vertex cards, the 6600 GT to the GTX 1080 Ti | SLX Bridge, 2-way, 3-way or 4-way; the GTX 1080 and 1080 Ti link two at most, on the SLX HB Bridge |
| CrossWire | Atrion's and Velocion's Radiance cards of one family, the X800 XT to the HD 7970 | CrossWire Bridge |
| CrossWire, bridgeless | the R9 290X, the R9 Fury X, the RX 480, the RX 580 and the RX Vega 64 | none: they link through their slots |
| EVLink | Envya's Tessera compute cards | EVLink Bridge |

Linked cards share the picture's memory. Over SLI, SLX and CrossWire every card keeps a copy, so the group has the video memory of its smallest card; over EVLink the cards pool it, so the group has all of it.

Every linked card needs eight lanes or more. A board made for two cards wires its second long slot with eight lanes and shares its first slot's lanes with it, so both run at x8 once both hold a card ([Motherboards](jsc:motherboards)). The bridge's tooltip says how many cards it links, and the bridge seat says why a pair does not link: two different chips, too few lanes, a bridge of another maker's link, or a bridge where none is wanted. The front panel's GRAPHICS row shows the link and its gain, or the lanes each card runs at.

## Compute cards

Compute cards (Envya's Tessera and Velocion's Radiance MI) have no outputs: they light no monitor, so a computer with only compute cards needs graphics of its own to show a picture. They give their power to the Mainframe's queues, and their tooltip says they light no monitor.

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

A window that draws a picture costs a quarter of a colour block of its era, or a whole block while it is maximised. Only graphical programs take that memory, and a minimised window takes none.

## If something goes wrong

> [!PROBLEM] The monitor stays dark while the computer is off.
> Switch the computer on. Monitors light only while the computer runs.

> [!PROBLEM] The monitor stays dark.
> No graphics card is in the computer, and its processor has no graphics. Put in a card, or use a processor with graphics built in.

> [!PROBLEM] The monitor says "Not enough video memory: this monitor needs <a>, and <b> are free".
> Use a card with more video memory, or fewer or smaller monitors.

> [!PROBLEM] A card does less than its tooltip says.
> It sits in an older slot, or in one wired with fewer lanes than it is wide. Move it to a newer slot, or to one wired with all its lanes.

> [!PROBLEM] Two cards do not link.
> Hover the bridge seat: it says why. The cards must be of one chip, each in a slot with eight lanes or more, with their maker's bridge, or with none from the R9 290 on.

> [!SEE] jsc:monitors, jsc:expansion_cards, jsc:states_and_queues
