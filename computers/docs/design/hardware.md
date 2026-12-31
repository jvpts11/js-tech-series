# Hardware

Processors, memory, graphics cards and motherboards: what each part is, and what it gives the computer it goes into.
Every part of every era, with its numbers, is in [the catalogue](catalogue.md), generated from the code. Disks are in
[Storage devices](storage-devices.md) and power supplies in [Power](power.md).

## Processors

A processor has an era, an instruction set, a socket, a number of cores, a clock, a power draw (TDP) and a **design**:
the microarchitecture its cores are built on (Haswell, K8, Way 3), with the codename of the chip itself (Devil's Canyon,
Conroe). A design can give each core two threads (SMT), and a hybrid chip has, next to its performance cores,
**efficiency cores** with a design and a clock of their own. Three processors carry graphics on the die (below).

### Capacity

How many items a processor handles per tick:

```
capacity = 40 × (P cores × GHz × efficiency × thread factor + E cores × E GHz × E efficiency)
```

- The thread factor is 1.2 with two threads per core (SMT), and 1 without.
- It is rounded to the nearest whole item, and is never below 1.
- A computer's capacity is the sum of every processor on its motherboard.
- The 40 is a constant of the code; the balance is tuned through the efficiency table.

A design's **efficiency** is the work one of its cores does per gigahertz, measured against the P6 design of the late
90s (1.0). It is what stops an old chip at a high clock from overtaking a better one that came later:

| Design | Efficiency |
| --- | ---: |
| 486 | 0.45 |
| P5, K5 | 0.6 |
| NetBurst | 0.7 |
| K6 | 0.75 |
| P6 | 1.0 |
| K7 | 1.1 |
| K8 | 1.3 |
| Bulldozer, Piledriver | 1.35 |
| K10 | 1.5 |
| Centro | 1.6 |
| Nehalem, Westmere | 2.0 |
| Gracemont (efficiency cores) | 2.3 |
| Sandy Bridge, Ivy Bridge | 2.4 |
| Haswell | 2.7 |
| Way 1, Way 1+ | 2.7 |
| Skylake-SP, Cascade Lake | 2.8 |
| Skylake, Kaby Lake, Coffee Lake, Comet Lake | 2.9 |
| Skymont (efficiency cores) | 2.9 |
| Way 2 | 3.1 |
| Ice Lake-SP, Cooper Lake | 3.1 |
| Sapphire Rapids, Emerald Rapids | 3.4 |
| Way 3 | 3.5 |
| Alder Lake, Raptor Lake | 3.6 |
| Way 4 | 3.8 |
| Arrow Lake | 3.9 |
| Way 5 | 4.1 |

Two examples:

- **Integra Centro c7 4790K:** 4 cores at 4.0 GHz on Haswell, with SMT: 40 × 4 × 4.0 × 2.7 × 1.2 = 2,073.6, so 2,074
  items per tick.
- **Integra Centro c5 13600K:** 6 performance cores at 3.5 GHz on Raptor Lake, with SMT, and 8 efficiency cores at 2.6
  GHz on Gracemont: 40 × (6 × 3.5 × 3.6 × 1.2 + 8 × 2.6 × 2.3) = 5,542.4, so 5,542 items per tick.

Across the eras, capacity goes from 1 (an Integra 486SX at 25 MHz) to 43,776 (a Velocion Threadkiller 7995WX, 96 cores).

What capacity is for depends on the computer:

- On a **Mainframe**, its processors' capacity is how many items the network handles at once ([Computers](computers.md),
  [Operations](operations.md)).
- On a **server**, it is how fast the server sends out what it stores ([Servers and racks](servers-and-racks.md)).
- On a **Crafting Computer**, its crafting speed is its capacity times the factors of its Crafting Cards
  ([Autocrafting](autocrafting.md)).
- What a processor gives **programs** is a different budget, worked out from its cores and clock ([Σ and Σ#](sigma.md)).

**Variety.** Every era has several sockets, and on each, per brand, at least an entry-level model, a middle one and a
top one, plus the server and workstation lines where the era had them. Building a strong computer and a weak one in the
same era should feel different, and the player is never pushed to the most powerful processor: weaker options are the
right choice for computers with little to do.

### Sockets

A processor fits a motherboard when both name the same socket. A socket is an id (`namespace:path`), so a mod that
brings processors can bring the socket they sit in.

| Era | Sockets |
| --- | --- |
| Vintage | Socket 3, Socket 7, Socket 8, Slot 1 |
| Legacy | Socket 370, Socket A, Socket 478, LGA 775, Socket 754, Socket 939, Socket 604, Socket 940 |
| Transition | LGA 775, AM2, AM3, LGA 1156, LGA 1366, LGA 771, Socket F |
| Standard | LGA 1155, LGA 1150, LGA 2011, AM3+, FM2+, G34 |
| Advanced | AM4, AM5, LGA 1151, LGA 1200, LGA 1700, LGA 1851, LGA 2066, sTR4, sTR5, SP3, SP5, LGA 3647, LGA 4189, LGA 4677 |

### Instruction sets

The instruction set (ISA) is what a processor understands, and so which programs it runs. It is not the design: two
chips of the same instruction set can be built in very different ways.

| ISA | Word | Runs programs built for | Processors of |
| --- | --- | --- | --- |
| IA-16 | 16 bits | IA-16 | Vintage |
| x86 | 32 bits | x86 and IA-16 | Legacy |
| x86-64 | 64 bits | x86-64, x86 and IA-16 | Transition and later |

- A program runs on the ISA it was built for and on every newer one, never on an older one: a Vintage computer runs the
  programs of its time and nothing newer.
- A machine with processors of two ISAs is refused.
- A Σ program is built for IA-16 and a Σ# program for x86, so each runs on the oldest machine it can
  ([Σ and Σ#](sigma.md)). The compiler only moves a program up to a newer ISA if it uses an instruction the older one
  does not have. Today the 32-bit and 64-bit ISAs have the same instructions, and new instructions go into the 64-bit
  one only.
- The ISA does not follow the era: the mod's own processors line the two up, but a mod may bring a 64-bit processor of
  an early era, or the other way round, and may register ISAs of its own ([The API](api.md)).

### Graphics on the die

Three processors carry graphics on the die, like the Haswell desktop chips: the Integra Centro c5 4590, c5 4690K and c7
4790K, with Integra HD Graphics 4600 (20 units, up to 1,150, 1,200 and 1,250 MHz). A machine with one of them and no
graphics card lights a monitor through the motherboard's own video output, and the graphics use the system's memory: a
quarter of it, 1,792 MB at most. These graphics never run a desktop's effects. With a graphics card installed, the card
draws the screens.

### Enigmatic hardware

The hardware unlocked through J's Space's research system belongs to J's Space, and only exists when J's Space and J's
Computers are installed together ([The series](series.md)): an **Enigmatic processor** and an **Enigmatic
motherboard**, outside the ladder of eras and about the size of the Singularity era, unlocked at 60% of a team's
Enigmatic comprehension. J's Space registers them through the hardware registry ([The API](api.md)); J's
Computers has no rules of its own for them.

## Memory

In memory, **one item is 4 MB**, so the items a module holds are its gigabytes × 256. (On a disk an item costs something
else, by the disk's era: [Storage devices](storage-devices.md).)

Memory has two jobs:

1. **The buffer.** Items on their way into or out of the network wait in memory. A computer's buffer is the sum of its
   modules' buffers, and the Mainframe moves per tick at most what the buffer holds: it works at the smaller of its
   processors' capacity and its buffer. If the buffer is smaller than the capacity, the processors sit idle waiting for
   memory, so sizing memory for the processors installed is one of the basic hardware decisions of the mod. For example,
   an Advanced Mainframe with 4 Velocion Epic 9654 (42,025 items per tick each, 168,100 in total) needs at least 168,100
   items of buffer. With DDR5-131072 RDIMM modules (32,768 items each) that is 6 modules; the Mainframe counts 8, so its
   maximum is 8 × 32,768 = 262,144 items.
2. **Working memory.** Memory is also where the computer's own work lives. The operating system, the desktop, every
   service, every program running, every open window and every Σ# process takes megabytes, in a **memory ledger** per
   computer, kept on the server. A computer's total memory is the sum of its modules. What decides whether a program
   fits is the memory it *promises* to need beside what is already promised, and what a program promises grows with the
   era of the machine; one that doesn't fit is answered as the system does ([Operating systems](operating-systems.md)).
   The screens show what is really *held* at that moment, which is usually less. Every system's Task Manager and System
   Monitor read the same ledger ([Programs](programs.md), [Operating systems](operating-systems.md)). Graphics on the
   die take their memory from here.

Memory never stores items as storage. Fast reads of the most requested items are the job of the Predictive Cache and the
Cache Card ([Servers and racks](servers-and-racks.md)), which never lose an item, and a LOCK IN MEMORY keeps a hot copy
of the items it holds, each taking 4 MB of the machine's memory, while they stay on their disks
([Operations](operations.md)).

**Generations don't mix.** SIMM, EDO, SDRAM, DDR, DDR2, DDR3, DDR4 and DDR5 are all incompatible with each other. A
motherboard lists the generations it takes, and a module has to be on that list and of the board's era. Changing eras
means changing modules.

**Latency by generation.** Before a transfer starts, it waits for memory. A computer waits as long as its fastest module
does.

| Generation | Eras | Wait |
| --- | --- | --- |
| SIMM | Vintage | 5 ticks |
| EDO | Vintage | 4 ticks |
| SDRAM | Vintage, Legacy | 3 ticks |
| DDR | Legacy | 2 ticks |
| DDR2 | Legacy, Transition | 2 ticks |
| DDR3 | Transition, Standard | 1 tick |
| DDR4 | Advanced | 1 tick |
| DDR5 | Advanced | 0 |

A module's frequency doesn't enter the sums: the generation and its wait already stand for it. The DDR6 and HBM
generations exist in the code, with no modules, waiting for the Exa and Singularity hardware.

## Graphics cards

A graphics card has an era, the slot it was made for, a number of cores, a clock, video memory (VRAM), a power draw and
a design with its chip's codename (Kepler GK110, TeraScale RV770). What a card counted as a core changed over the years
(pipelines on the first ones, shaders later), and the designs that worked their shaders in groups of five (TeraScale and
TeraScale 2) are counted one group at a time.

What a graphics card does depends on the computer:

- **Every computer:** the video outputs monitors plug into, and the VRAM monitors and graphical windows use.
- **Mainframe and Subframe:** every card adds one more parallel, independent queue of Operations (below).
- **Server:** a transmission bonus of threads × 0.05 items per tick, added to the processors' capacity. It complements
  the processors and never dominates them: an Envya Vertex RTX 4090 has 65,536 threads, so +3,277 items per tick.

A card's threads are its cores × 4.

### Power

What a card can do, in the same items per tick as a processor's capacity:

```
power = units × GHz × efficiency
```

- Units are the cores, or the groups of five on TeraScale designs.
- It is rounded, and never below 1.
- Graphics designs' efficiencies are on the same scale as processors', so that the fastest card of an era does a little
  more than the fastest processor of it. The big swings follow what a card counted as a core (a 90s card listed one or
  two pipelines; a modern one, thousands of shaders). Tesla and Fermi count at their shader clock, double the rest of
  the chip.

| Design | Efficiency | Design | Efficiency |
| --- | ---: | --- | ---: |
| VGA | 10 | Tesla | 2.4 |
| Rendition | 60 | TeraScale (per group) | 6.5 |
| NV3 | 20 | Fermi | 1.8 |
| Rage | 40 | TeraScale 2 (per group) | 5.0 |
| Voodoo | 30 | GCN | 1.0 |
| Fahrenheit | 36 | Kepler | 1.0 |
| Celsius | 25 | Maxwell, Pascal | 1.35 |
| R100 | 50 | Volta | 1.6 |
| R200 | 25 | Turing | 1.85 |
| Kelvin | 30 | RDNA | 1.75 |
| R300 | 25 | Ampere, Ada Lovelace, Hopper, Blackwell | 1.35 |
| Rankine | 13 | RDNA 2, RDNA 3 | 2.0 |
| Curie | 23.5 | RDNA 4 | 2.1 |
| R400 | 19 | | |
| R500 | 22 | | |

For example, an Envya Vertex RTX 4090, 16,384 cores at 2,235 MHz on Ada Lovelace: 16,384 × 2.235 × 1.35 = 49,435.

### The Mainframe's queues

The Mainframe works one queue of Operations with its processors and one more per graphics card: a Mainframe with 3 cards
works 4 queues at once. The processors' queue runs at the processors' capacity. A card's queue runs at the **smaller**
of the processors' capacity and the card's power, cut further by its slot if the card is newer than the slot (below),
and never below 1. A strong card runs its queue at the processors' speed; a weak one runs it slower, and the Mainframe
shows it in amber. Queues do **not** share the capacity between them ([Operations](operations.md)). The practical limit
is how many cards the Mainframe counts (6) and how much power they draw.

### Video memory

A machine's VRAM is the sum of its cards' VRAM, each cut by its slot like its power. It is spent like memory:

- every **monitor** that is on holds the VRAM of one block of its era, times the blocks of its screen (a wall of several
  monitors counts them all): 64 KB for a one-colour Vintage tube, 256 KB for a sixteen-colour one, 4 MB Legacy, 16 MB
  Transition, 64 MB Standard, 256 MB Advanced;
- every **window that draws an image of its own** (a Σ# canvas, Paint) holds a quarter of a colour monitor block of the
  machine's era, or a whole block while it fills the screen.

Windows count first, then monitors in the order they were linked. A monitor that doesn't fit stays dark and says how
much it needs and how much is free. A server board (EEB) has a console output with its own memory for one monitor of its
era. A machine whose only graphics are on the processor's die uses the system's memory.

### Video outputs

A monitor takes one video output. A graphics card has 1 (Vintage), 2 (Legacy and Transition) or 4 (Standard and
Advanced), by the card's own era. A server board (EEB) adds its console output, and a processor with graphics on the die
gives the motherboard one output. There is no other limit on monitors.

### Slot bandwidth

Slots come in four families, and a card goes in a slot of its own family:

| Family | Generations, oldest to newest |
| --- | --- |
| ISA | ISA |
| PCI | PCI |
| AGP | AGP 2x, AGP 4x, AGP 8x |
| PCI Express | PCIe 1.0, 2.0, 3.0, 4.0, 5.0 (6.0 reserved) |

Along a family's generations, each has about twice the bandwidth of the one before. A card in a slot of its own
generation or newer runs in full. A card in an older slot works, held back by the slot: half the bandwidth one
generation behind, a quarter two behind, never less than an eighth. The cut applies to a graphics card's power on its
queue, never to its VRAM, which is on the card itself, and to how many machines a Cluster Interface Card installs on
at once ([Servers and racks](servers-and-racks.md)). The tooltip of a card held back by its slot says so.

### Desktop effects and the Experience Index

The desktops that drew their effects on the graphics card (Frames 7, Frames 10, Frames 11 and Cinnamon always; KDE
Plasma from the Transition on and GNOME from the Standard on) need a capable card; on a weaker one they run their
**basic look**. Capable means a graphics score of at least 3.0 on the **Experience Index**, the rating Frames 7 shows
for a machine:

- five scores from 1.0 to 7.9: processor, memory, desktop graphics, gaming graphics and main disk; the machine's **base
  score** is the lowest of the five;
- each score grows with the logarithm of what the part does, so doubling a part adds about one point;
- the graphics scores are capped by the card's VRAM: under 128 MB 2.9, under 256 MB 4.9, under 512 MB 5.9, under 1 GB
  6.9;
- graphics on the die never pass 2.9;
- the disk is worth 5.6 as a hard disk, 7.4 as an SSD and 7.9 as NVMe.

The Task Manager and the System Monitor show the graphics card's part (VRAM in use, load).

What a program draws keeps the card busy: a game, a player or a drawing program by its workload, a desktop put together
on the card by its windows in sight, and a player's own program by the strokes on its canvases, which hold video memory
as well. A workload is said against the middle card of the machine's era; a better card does it with less of itself and
an older one with more, and when everything drawn asks more than the card has, the games on it go slower in proportion.
The card's work draws watts and heats the machine beside the processors'. The task managers show each engine of it on its
own (3D, Compute, Copy, Video Decode), what each process takes, and what the disk and the line really move each way: the
machine's files, its programs starting, its downloads, its copies and the items the network's Operations carry.

### Compute cards

The compute cards (the Envya Tessera K40, V100, A100 and H100, and the MI300X) are datacenter GPUs. They belong to the
AI: they go on an AI Server's GPU baseboard, pool their VRAM, train and generate ([Artificial intelligence](ai.md)).
Mining is in [Teracoin](teracoin.md).

## Motherboards

- A motherboard has an era, a form factor, one kind of socket and a number of sockets, the memory generations it takes
  and its number of memory slots, its expansion slots, and its number of disk slots. Every board follows the real
  chipset of its socket: the memory and the graphics bus that chipset had.
- The form factor decides which case the board goes in ([Computers](computers.md)): Baby-AT and AT (Vintage computers),
  ATX (Personal Computer, Crafting Computer and Cluster Management Computer from the Legacy on), EATX (workstations:
  Cluster Management Computer from the Legacy on, Personal Computer from the Transition on, and servers), EEB (servers)
  and MTX (Mainframes).
- The board **offers** slots; the case **counts** at most its own: a Mainframe uses 4 processors, 8 memory modules, 6
  cards and 4 disks, even on an MTX board with 64 memory slots. A slot the board doesn't offer stays closed. A Mainframe
  grows sideways, through Subframes, not up, through bigger boards.
- Sockets belong to their family: a socket only takes the processors that use it (SP3 only Epic, AM4 only Sprint and
  Awayken, sTR5 only Threadkiller). They are not interchangeable.
- **Ports** follow the board's era, in three kinds, as on a real computer:
  - **device ports** on the board: 2 (Vintage), 4 (Legacy), 6 (Transition), 8 (Standard), 10 (Advanced), for printers,
    drives, hubs, Redstone Interfaces, Network Gateways and the rest;
  - **video outputs**: the graphics cards', an EEB board's console output, and a processor's with graphics on the die;
    they serve monitors;
  - **audio outputs**: the sound card's and, from the Transition on, the motherboard's own; each serves a pair of
    speakers. Ports are physical in the world, joined by the peripheral cable ([Peripherals](peripherals.md)).
- **Sound:** from the Transition on, boards have their own sound (the HD Audio of the late 2000s); before that, only the
  speaker in the case, unless there is a sound card ([Sound](sound.md)).

The number of device ports is how many peripherals (other than monitors and speakers) can be linked at once. A
peripheral right against the computer needs no cable. A player who needs more peripherals than ports uses a **hub** of
the era: it takes one device port and offers 2 (Vintage), 4 (Legacy and Transition) or 7 (Standard and Advanced); the
cable after a hub reaches as far again, and hubs hang from hubs. Monitors and speakers don't go through hubs.

The mining and simulation boards are designed with their systems ([Teracoin](teracoin.md),
[The cosmological simulator](simulator.md)).

### Quince's hardware

Quince's logic boards take only the processors of their era: the Motoroller 68000, the PowerQ G3 and G4, Integra in
the Transition and the Standard, and Quince's Q1 to Q3, on the 68k, PowerPC and ARM64 instruction sets, with
Champollion to run programs across a switch ([Quince](quince.md)).

### Cooling parts

Every processor on a board has a cooler slot, and each era has its coolers and case fans, with the tower and water
coolers of the Standard and the Advanced ([Temperature](temperature.md)).

### Workstations with two processors

Three EATX boards with two sockets, for the Standard and the Advanced, as the Legacy already has two:

| Board | Form factor | Socket | CPUs | Memory | Memory slots | Bus | Expansion slots | Disks |
| --- | --- | --- | ---: | --- | ---: | --- | ---: | ---: |
| MF EATX Standard WS Motherboard (2x LGA 2011) | EATX | LGA 2011 | 2 | DDR3 | 16 | PCIe 3.0 | 7 | 6 |
| MF EATX Advanced WS Motherboard (2x LGA 4677) | EATX | LGA 4677 | 2 | DDR5 | 16 | PCIe 5.0 | 7 | 6 |
| MF EATX Advanced WS Motherboard (2x SP5) | EATX | SP5 | 2 | DDR5 | 16 | PCIe 5.0 | 7 | 6 |

They go where EATX goes: the Workstation Computer, the Cluster Management Computer and the rack servers; never the
Personal Computer, which takes consumer ATX boards alone, nor the Crafting Computer. A two-socket EATX board makes the
Workstation Computer and the Cluster Management Computer count two processors and eight memory modules, as real
two-socket workstations do, and each processor takes its own cooler. Every two-socket EATX board, from the Vintage's for
two Pentium Pros to the Exa's, is drawn inside its case as the Workstation Computer lays its row: the first processor at
the back with its four modules in front of it, the second ahead of them with its own four, the expansion slots below the
row (a tower cooler leans over the first module of each bank, as in a real workstation). The catalogue lists them.

### Swap

Between memory and the disks sits swap: Linux, FreeBSD, OpenBSD and UNIX keep it on a partition of its own, Frames in a
file (`WIN386.SWP` on Frames 95, `pagefile.sys` from Frames XP on). MC-DOS and MC-NET have none.

- What a computer can promise is its memory plus its swap: a program that doesn't fit in the memory left goes partly to
  swap, and only when memory and swap are both spent does the system answer out of memory, its own way (the crash pages
  of Frames, the out-of-memory killer of the Unixes, [Operating systems](operating-systems.md)).
- What lives in swap runs slower, by the disk it is on: a program with part of itself in swap gets its share of the
  processor times 0.25 on a hard disk, 0.6 on an SSD and 0.9 on NVMe, for the part of it that is in swap. Estimates.
- The installers make it: on Linux and the BSDs a swap partition as big as the memory, on Frames a page file the system
  sizes itself (one and a half times the memory on Frames 95 and XP, as big as the memory from Frames 7 on). Swap
  weighs on the disk as files do ([Storage devices](storage-devices.md)).
- The Task Manager and the System Monitor show it: on Frames XP the PF Usage and the commit charge against its limit,
  on Frames 10 and 11 a Memory page with what is promised, and on the others the swap line; each shows the programs
  partly in swap and the speed they run at. At the prompt: `free`, `swapon` and `top` (with its SWAP column) on Linux,
  `swapinfo` and `sysctl` on FreeBSD; MC-DOS's `mem` has no swap to show.

## Slots, linked cards and the other platforms

- **Expansion slots in groups** on every motherboard: see [Eras](eras.md).
- **Compute cards without video outputs**, on the AI Server's GPU baseboard: see [Artificial intelligence](ai.md).
- **Slot widths.** Every slot has one of four physical widths (x1, x4, x8, x16), and a card goes in a slot at least as
  wide as it is. Each slot also has its electrical width (an x16 slot may be wired x8 or x4), and on consumer boards
  the pairs of slots that share lanes do as the real ones: a card in the second x16 slot drops the first from x16 to
  x8. Every kind of card has its real width: a 1 Gb network card x1, a 10 Gb one x4 or x8, a RAID card x8, an FPGA x8
  or x16, a graphics card and a Phi x16, a sound or Wi-Fi card x1. The cut stays relative: each step of lanes fewer
  counts as one generation behind (an x8 card in a slot wired x4 runs at half, in an x4 slot one generation older at a
  quarter), never below an eighth, and it applies to every card with a speed (graphics, network, RAID, Cache Card,
  Cluster Interface Card, WAN Interface). A graphics card goes in an x1 slot only through a riser, as on the mining
  boards. Left out on purpose: the chipset's own link shared by the x1 slots and M.2, lane bifurcation, and M.2 slots
  that switch SATA ports off. On a board in the assembly screen, each slot's electrical width is printed under its
  start (X16, X8, X4, X1), the gold of a long slot only along its wired part.
- **A server's graphics card.** Server boards have x8 slots and no longer one, and the systems with windows a server may
  run need a card for their screen. Three small cards with an x8 edge are made for them, as the real houses sold beside
  their servers: the **Sun XVR-300** (Transition, 128 MB, 24 W), the **Velocion FlarePro 2270** (Standard, 512 MB,
  15 W) and the **Velocion FlarePro WX 2100** (Advanced, 2 GB, 35 W). They light a screen and do little else.
- **Linked graphics cards**, by their real dates: 3dfx's SLI on the Voodoo2 (Tridex, Vintage); Envya's **SLX** (SLI,
  2004 to 2020); Atrion's, then Velocion's, **CrossWire** (CrossFire, 2005 to 2017, bridgeless over PCI Express from the
  R9 290 on); Envya's **EVLink** (NVLink: the Tessera datacenter cards and the RTX 2080, 2080 Ti and 3090). A linked
  group counts as one card: its power is the sum with real diminishing returns (two cards 1.8 times one, three 2.4,
  four 2.8), and it has one gaming graphics score. A group joined by a bridge takes one Mainframe queue instead of one
  per card; cards that link over the bus with no bridge (CrossWire from the R9 290 on) keep a queue each. SLX and
  CrossWire mirror the video memory (the group has its smallest card's), EVLink pools it (the sum: two linked 3090s
  load a model one cannot). So separate cards, and those linked with no bridge, give more parallel queues and bridged
  ones a stronger single queue, still capped by the processors. SLX and EVLink need the same chip, CrossWire the same
  family (a 7970 with a 7950); every card in a slot of at least x8 electrical; and a bridge item of the right size (2,
  3 or 4-way; Pascal's high-bandwidth bridge 2-way only), except bridgeless CrossWire. On the assembly screen a bridge
  goes on a dotted outline across the far edges of two cards that can link, with no seat of its own; with two graphics
  cards or more, a GRAPHICS row takes the place of NETWORK on the front panel ("x8 + x8", or the link's name and its
  gain, "SLX X2 1.8x").
- **SPARC**, Sun's platform, born, grown and gone as the real one: the SuperSPARK, SPARKstation and UltraSPARK I and II
  in the Vintage, the UltraSPARK III in the Legacy, the T1 and T2 "Niagara" in the Transition (8 cores, up to 64
  threads), Prophet's SPARC T4, T5 and M7 in the Standard and the M8 in the Advanced (2017, the last); no SPARC in the
  Exa. Its instruction set has its real name, **SPARC**, V8 (32 bits) then V9 (64 bits). SPARC programs do not run on
  x86, nor the other way round. The SPARC 25 and the microSPARC II are soldered on their boards; the SuperSPARK and
  UltraSPARK I to III are modules (MBus, UPA and Fireplane), standing or lying on their connector. Their many threads
  keep the 1.2 SMT factor, and their efficiency carries the multithreading gain.
- **The Itanic**, Integra's (the real Itanium's nickname, the ship that sank), from the Legacy (Merced 2001, McKinley
  2002, Madison 2003) to the Advanced (Kittson 2017, the last); none in the Exa, and never in a PC, only in Pakard's
  workstations and servers. Its instruction set keeps its name, **IA-64**. IA-64 programs do not run on x86, and x86
  programs do not run natively on an Itanic, but they DO run, very slowly, as the real hardware emulation did: at 0.15
  of the machine's capacity on the Merced and the McKinley, at 0.5 from the Madison on. Its efficiencies: Merced 0.9,
  McKinley 1.3, Madison 1.8, Montecito, Montvale and Tukwila 2.1, Poulson and Kittson 2.6.
- **The Mainframe-class machines** of these makers (Sun's Starfire, Pakard's Superdome) have tens of processors in
  reality; in the mod they take a board of four sockets, as every Mainframe's.
- **ARM beyond Quince**, in its real versions: ARMv8 (AArch64) and ARMv9
  (2021) from the Advanced: Quadcomm's Snapdrake in Frames notebooks, Envya's Grace (2023), Vera and Rosa (Exa) server
  processors, and Quince's own chips. An ARM
  program does not run on x86; an x86-64 program runs on ARM through a translator at a cost, as in reality: Quince's
  **Champollion 2** at 80%, Frames' **Refract** at 75%.
- **The Exa's processors** ([Eras](eras.md)): chiplets bonded on their base die ([Survival](survival.md)); a neural
  processor in every one ([Artificial intelligence](ai.md)), the servers' at half the desktops'; the low-power E cores
  of Intel's SoC tile counted with the E cores; processors of E cores only written as P cores of their design. The
  invented sockets (AM6 to AM8, sTR6 and sTR7, SP8 and SP9, the new LGAs) and the extrapolated codenames are in the
  [Catalogue](catalogue.md).
- **The Exa's memory**: DDR5 on its first boards (the non-binary 48 and 96 GB modules, RDIMMs to 512 GB, MRDIMMs),
  then DDR6, as CAMM2 modules on the PCs' boards (beside the socket) and as DIMMs on workstations and servers; DDR6-PIM
  modules, which compute ([Databases](databases.md)); CXL memory expanders, E3.S drives of memory; HBM4 stacks as the
  accelerators' memory.
- **The Exa's graphics and boards**: Envya's RTX 60 (Rubin, 2027) and on, the flagships four slots deep with their
  power connector at the card's back; compute and neural processor cards on cold plates (in look only: they need no
  liquid). Its boards connect from the back (no power or SATA headers on their edges), under a titanium cover with a
  cyan line; the servers' boards are DC-MHS ones, rows of MCIO connectors. The Exa's sizes of disks are in [Storage
  devices](storage-devices.md).
