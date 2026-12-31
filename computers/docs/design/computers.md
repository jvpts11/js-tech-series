# Computers

Every kind of computer in J's Computers, what each one is for, and how the Mainframe is backed up.

## What every computer has in common

- Every computer exists in every era with parts (Vintage, Legacy, Transition, Standard, Advanced), with the era in its
  name: Vintage Personal Computer, Legacy Mainframe. Its case only takes a motherboard of its own era ([Eras](eras.md)).
- A computer's block is its **case**. Using it opens the assembly window: the parts, turning it on and off, and its
  name, which is changed there and not on an anvil. Using it while crouching opens the case at the side and shows the
  parts installed, each with its own model. Everything else happens on a **monitor** linked to the computer
  ([Peripherals](peripherals.md)): the firmware, the system and the programs.
- To run, a computer needs a motherboard, a power supply, at least one processor and at least one memory module. To show
  an image, it needs a graphics card (or a processor with graphics on the die) and a monitor. To do anything useful, it
  needs a disk with an operating system ([Operating systems](operating-systems.md)).
- The motherboard offers slots, and the case counts at most its own ([Hardware](hardware.md)):

| Computer | Motherboards it takes | Processors | Memory | Cards | Disks | Storage slots |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| Personal Computer | Baby-AT or AT (Vintage), ATX (Legacy), ATX or EATX (later) | 1 | 4 | 4 | 2 | 18 |
| Crafting Computer | Baby-AT or AT (Vintage), ATX (later) | 1 | 4 | 4 | 2 | |
| Cluster Management Computer | Baby-AT or AT (Vintage), ATX or EATX (later) | 1 | 4 | 4 | 2 | 18 |
| Mainframe | MTX | 4 | 8 | 6 | 4 | 27 |
| Server (in a rack) | EEB or EATX | 4 | 8 | 6 | the rack's bays | |

The **storage slots** are the computer's own shelf of items, where what it takes from the network arrives
([Storage](storage.md)). Most server chassis count fewer parts than the motherboard offers
([Servers and racks](servers-and-racks.md)).

## The computers

### Personal Computer

The player's own desk: their programs and their way into the network. It is where manual Operations come from. Its disks
are local storage, with a slider per disk for what is public and what is private ([Storage](storage.md)). It takes
monitors and peripherals through the peripheral cable, and joins the network on the Access line, through a router, never
on the backbone ([The network](network.md)). Its exclusive parts are the personal-use cards (the Workshop,
[Peripherals](peripherals.md)).

Its cases: a beige AT minitower (Vintage), an ATX tower (Legacy), a mid tower (Transition), and in the Standard and the
Advanced three cases, the neutral one, "High Performance" and "Aesthetic", which differ in looks and, once temperature
comes, in the heat they take away ([Temperature](temperature.md)).

### Workstation Computer

Always called by that full name, never just "Workstation". A Personal Computer built for heavier work: the PC's role
(its monitor and keyboard, the player's way into the network, a desktop system) with a workstation's capacity, two
processors side by side in one row, each with its four memory modules, seven expansion slots and four disks. It takes
the workstation's EATX boards, with one socket or two, which the Personal Computer gives up ([Hardware](hardware.md));
the Vintage's has a board of its own for two Pentium Pros. There is one in every era, from the Vintage to the Exa, each
one sober tower of its era, with the bays its front draws. Sun's machines (the SPARKstations 1, 5 and 20 and the Ultras
1 and 60 of the Vintage, the Blade 1000 of the Legacy) and Pakard's zx6000 are Workstation Computers with closed
hardware: each takes only its own board, which goes in no other case, and the SPARKstation 1's and 5's carry their
processor soldered on. Quince's Pro machines (the Russet Power G4 and the two Russet Pros) are Workstation Computers
too, each in its own case on its own logic board ([Quince](quince.md)).

### Notebook

The portable computer, each one a model after a real one, 95 of them, from the Kompakt Portable of 1983 to the Formwork
and the Exa's ([New parts](new-parts.md)), by real date: the first portables and laptops in the Vintage (the Kompakt
Portable, the first ThinkPack and PowerQ Book), the Centrino years in the Legacy, the netbooks (the Eeh PC) and the
first ultrathin (the Russet Air) in the Transition, the ultrabooks, the touch 2-in-1s and the first Chromobooks in the
Standard, the gaming notebooks and the ones with a neural processor in the Advanced, the extrapolated ones in the Exa.

**The Chromobooks**, eight of the 95 from the Standard to the Exa, are the small and mostly cheap ones made for
Doodle's ChromoOS ([Operating systems](operating-systems.md)): Doodle's Chromobook Pixel and Pixelbooks, and the plain
ones of Pakard, Tokiba, Dwell and Legendo. They are notebooks as the others are, everything in them soldered. Like every
computer they come with no system, and take any that runs on their processor.

- **An item and a block at once.** Used in the hand, pointing at no block, it opens its lid and is held up as the
  tablet is, its desktop at a monitor's size and the top rows of its keys at the window's foot; sneaking, the lid
  closes and it sleeps, its windows kept. Used on a block, sneaking or not, it is set down there with its lid open, its
  screen live in the world as a PC's monitor, and using it opens the same picture. Picked up, it is the same machine
  and runs on in the hand, everything open kept. Asleep it leaves its network, so the network never counts on a
  notebook carried out of its reach, and joins it again when it wakes.
- **Its parts.** Its mobile processor and graphics are soldered to its own board; the old ones swap their memory
  (SO-DIMMs, which only a notebook's board takes) and their disk, the modern ones solder the memory too and only their
  M.2 disk swaps, and a soldered disk is a disk the system sees like any other. Its window, sneaking with the lid
  closed, shows the underside with the cover off: the soldered parts drawn on the board with no seat (their tooltip
  says they came with the notebook), a seat for each part that swaps (and a Wi-Fi card's on the ones that took one),
  its battery's seat, the BATTERY readout, the LID OPEN switch and the BATT lamp. Formwork's is the modular notebook,
  every part swappable in an era where the rest is soldered, and its four expansion bays take its cards, each a port
  on its side.
- **Its power and its heat.** A battery is a seat on every notebook and wears by cycles; its life rises by era, from an
  hour or two in the Vintage to fifteen and more in the Advanced, and it charges from its charger or a dock
  ([Power](power.md)). Its cooling is built in and small, made for the processor and the graphics soldered under it:
  a notebook at rest stays cool, lid closed it cools as a machine switched off does, and one worked flat out heats and
  slows down, a gaming notebook fast ([Temperature](temperature.md)).
- **Its network.** It joins the network over the wireless, carried or not, or through the network port at its back on
  a desk, as a PC does; a dock joins power, the network and external monitors at once ([Peripherals](peripherals.md)).

### Mainframe

The central orchestrator of the network. There is **exactly one** per network. It keeps the network's index in its
memory and runs the network engine ([Operations](operations.md)). Its processors give the network its capacity, and each
graphics card one more parallel queue ([Hardware](hardware.md)). Its disks hold its system, its engine and its programs,
not the network's storage. It joins the network on the backbone.

It is a 3×2×2 big block, placed whole, drawn as **one** model by its origin block, with running, network and fault
lights and a service panel that comes off. It has no operator panel: it is read on a monitor. It has a failover switch
(below).

With the panel off it is as a technician finds it, and so is a WAN Gateway: the player's own parts on the board, a cage
with a numbered cover over each free slot, a plate that names each place, a label with each disk's size and one with the
supply's watts, and the cables from what gives to what takes, each there only with both its ends. The Vintage's and the
Legacy's have their age's ribbon and loose leads, and a maker's cabinet its maker's colours. All of it is drawn only
while the panel is off.

There are **nine**: the five eras' and three makers' own, Sun's **Starflare** (after the Starfire, in the Vintage),
Pakard's **Hyperdome** (after the Superdome, Legacy) and **Hyperdome 2** (Transition), and IMB's **Exa Mainframe**.
Each takes a board of four sockets ([Hardware](hardware.md)); a maker's Mainframe takes the boards of its own line, from
its era on, as the real cabinets took their later cells (the Hyperdome its sx1000 and the later sx2000), and no other
maker's.

**Its modules.** Each side of a Mainframe has a module port behind a blanking cover, and a module, a block of its own,
1 wide, 2 tall and 2 deep, docks on it: placed against the side, facing the same way, or against the last module of
that side, up to **four** on each side (an estimate), each chained on the outer side of the one before. A module docks
only on a Mainframe of its own style, so each of the eight is drawn and made in each style (about seventy blocks); one
docked on nothing keeps its covers shut and does nothing, and the cabinet's cover comes off on a side with modules.
Parts go in by hand or in the module's window, and what they hold counts in the Mainframe's build as its own.

By hand, the modules of parts open **bay by bay**, on their fronts: a click pulls a disk's sled out, or a drawer of
memory, or swings the card module's cover open on its numbered slots; with it open, a click with the part puts it in
that bay, a sneaking empty hand takes it out, and a click with an empty hand shuts it. The bay under the crosshair is
outlined by itself, as every button and port of a front is. The sled of the disk the Mainframe runs from stays in: its
lamp blinks and the player is told why. Away from the bays, a part goes in the first free place, and an empty hand while
sneaking takes the last one out.

An empty hand on the rest of a module opens its **window**, in its era's skin; on the I/O Module, where the look lands
on none of its parts, and never on the Console, where it sits the player down. The window shows the module as it is
inside, its parts in their places to put in and take out, five facts of it, and what it has to say: what is wrong and what to do
about it. Under them is **the row**, the Mainframe in the middle and the modules each side of it, each opening its own
window and the M the Mainframe's, for as far as the player's hand reaches past it. The cards go in and out only with
the cover off, a disc only with its tray out, and the tape at work stays in its drive. The I/O Module's **Start from
it** slides the tray in and restarts the Mainframe from the system there. A module docked on nothing says so, and gives
back what it holds.

- **I/O**: the era's drive bays with their trays and eject buttons, the USB ports and the peripheral port, each
  clickable as on a PC; the Mainframe's system reads its discs and sticks as its own drives.
- **Console**: a monitor over a keyboard drawer, showing the Mainframe's screen. It needs the **console cable**, a
  short jumper only between it and an I/O Module beside it, put in by using a peripheral cable on it (the cable is
  spent), and a free video output of the Mainframe's; without either it says "No signal". Two give two monitors.
- **Storage**: six disk bays, of its era or older, the Mainframe's own after the cabinet's four.
- **Card Expansion**: seven card slots behind a PCI Express switch, at the back, its cover off for the cards to go in;
  its cards seat in slots of the board's newest bus, past the board's own, and count with the Mainframe's.
- **Power**: a UPS for the Mainframe, **2.7 MJ and 3 kW**, or **5.4 MJ and 6 kW** on lithium in the Advanced and the
  Exa (estimates), taking energy at the back of its back blocks ([Power](power.md)).
- **Tape Library**: ten tapes of its era for the Backup Service, a library numbered after the network's racks'
  ([Programs](programs.md)); the Vintage's and the Starflare's with two turning reels.
- **Cooling** (Advanced and Exa only): a coolant distribution unit, the facility's water in and out on its roof, which
  carries up to 16 kW of the Mainframe's heat away ([Temperature](temperature.md)).
- **Memory Expansion**: four drawers of four banks, sixteen memory modules of its style's era; their memory is counted
  as the Mainframe's index memory and shown.

A module is built from its style's Module Cabinet, whose front is that Mainframe's own bezel, and the Mainframe Module
Connector.

The **WAN Gateway Computer** takes the same modules at its sides, those of its era's style, since its cabinet is a
Mainframe's.

A Mainframe's screen is its Console Module. No new monitor is plugged straight into a cabinet whose sides take modules,
nor into a WAN Gateway's or a Subframe's; one plugged there before stays until it is taken away, and
`hardware.monitors_on_cabinets` lets them back. Quince's Mainframes and Gateways, which take no modules, keep their
monitors.

### Crafting Computer

It drives the network's crafts with its Crafting Cards: bench recipes live in the cards' memory, machine recipes in the
Crafting Interfaces ([Autocrafting](autocrafting.md)). Without a supercomputer, it runs one whole craft at a time, with
its steps in parallel up to the cards' threads. Its cases are the Personal Computer's, and Quince makes three of its
own, in the cases of the Russet Pros and the Russet Studio, each on its own logic board ([Quince](quince.md)).

### Server

A general-purpose **rack computer**: it installs a real system, runs services ([Programs](programs.md)) and gives the
network its public storage. There are three chassis (Server, Storage Server and Compute Server), and a Server per era.
The Server item keeps the hardware, without disks: disks live in the rack's bays. A server doesn't work outside a rack.
It is reached through a monitor, a KVM, ssh or Remote Control. Everything about servers and racks is in
[Servers and racks](servers-and-racks.md).

### Floor Server

A real Server standing on the floor, with no rack, for small networks and the early game. It holds one server of its
own, which joins the network at the Floor Server, runs every service a rack server runs and keeps the network's items
on the drives in the hot-swap bays of its front. It is a big block placed whole, 2 wide, 1 tall and 2 deep, lying on
the floor with its top cover off and the server's own parts in view: the board lying with its processors under their
heat sinks, the memory and the cards on it, behind a wall of five numbered fans, and at the side its supplies with their
watts on them, one up to the Legacy and a pair, which its one supply stands for, after it. One per era: Sun's
Enterprise 450 in the Vintage, a generic one in each era after, and Pakard's Integrum rx4640 and rx3600 in the Legacy and the
Transition; the generic ones take the rack servers' boards, Sun's and Pakard's only their own. Broken, it comes back
whole, its server and drives inside ([Servers and racks](servers-and-racks.md)).

### Supercomputer

It lets many crafts run at once. It is the set of Supercomputer Racks (Standard and Advanced) with their Supercomputer
Nodes, joined by the High compute line to **one** HBW Interface. Its exclusive parts are the Phi coprocessors
([Servers and racks](servers-and-racks.md), [Autocrafting](autocrafting.md)).

### Cluster Management Computer

It installs systems on the machines in the racks and watches over them, through the Cluster Manager program. Without a
Cluster Interface Card it is an ordinary computer. Its cases are the Personal Computer's
([Servers and racks](servers-and-racks.md)).

## The Subframe

A Subframe is a computer of its own, made to help the Mainframe of its network: a cabinet one block wide, two tall and
two deep, one for each era, the size of a Mainframe's module. It runs a Mainframe's software on a server's hardware:

- a server's motherboard of its own era (EEB or EATX), so up to two processors where a Mainframe has four, with the
  memory and the expansion cards that board takes;
- four disks, and a cooler over each processor;
- a power supply, and room for a **second one** that stands by. When the first fails, or is pulled out while the machine
  runs, the second takes its place at once and nothing goes dark;
- the Mainframe's **modules** at both its sides, up to four a side, those of its era's style;
- the Mainframe's cables, on any of its faces: the backbone, the peripheral cables, and the fibre with an Optical
  Network Card.

Its parts are behind its door. A click on the front opens the door; with it open, a click on what is behind it opens the
assembly window, and one on the name plate over it shuts it. A click on any other side opens the window at once, and the
door stands open for as long as somebody is at it. A sneaking hand opens or shuts the door from any side. It has no
power button outside: it is switched on in its window.

**It never contests a network.** It lends from the moment it is put down, so it can be wired to a network that is up,
with nothing to set first. Alone, with no Mainframe, it lays down no network. It runs one only while its Mainframe is
gone (below), and gives it back to the first Mainframe that comes, its own or another. Nobody gives it another part by
hand, neither in the Services tab nor at the prompt, and it has no failover switch.

What a Subframe gives the network:

1. It lends the orchestrating Mainframe part of its capacity: its capacity times the **Subframe factor** (0.6 by
   default).
2. Its graphics cards lend their parallel queues of Operations too, at their own speeds ([Hardware](hardware.md)).
3. It only works for a Mainframe running the **same** network engine as itself ([Operations](operations.md)): a Subframe
   with another engine lends neither capacity nor queues.
4. Without an orchestrating Mainframe, it sits idle and gives nothing.
5. The Services tab of the Network Manager lists the Subframes and marks the ones that get no work ("takes no work").

The network's total capacity:

```
total capacity = capacity of the Mainframe + Σ (capacity of each Subframe × factor)
```

The factor stands for the cost of coordinating the Mainframe and its Subframes. Cutting a Subframe's share on purpose
makes building more Subframes better than building one huge one. The factor is a key in `jstech-balance.toml`
(`balance.subframe_efficiency_factor`), kept within its range. There is no limit to how many Subframes a network has;
what each one costs is the limit.

A Mainframe always uses an MTX motherboard, and an MTX board has 4 processor sockets in every era: Socket 8 (Vintage),
Socket 940 (Legacy), Socket F (Transition), LGA 2011 (Standard), and SP3, SP5, LGA 3647 and LGA 4189 (Advanced).
Workstation processors (sTR4, sTR5, LGA 2066) don't go in a Mainframe: they belong to EATX boards. A Mainframe grows
sideways, through Subframes, not up, through bigger boards.

For example, a Mainframe on an MTX-A board (4 SP5 sockets) and 3 Subframes on EEB-A boards (2 SP5 sockets), every socket
holding a Velocion Epic 9654 (96 cores at 2.4 GHz, Way 4, with SMT):

```
one processor:      40 × 96 × 2.4 × 3.8 × 1.2 = 42,025 items per tick
the Mainframe:      4 × 42,025                 = 168,100
each Subframe:      2 × 42,025 × 0.6           = 50,430
three Subframes:    3 × 50,430                 = 151,290
in total:           168,100 + 151,290          = 319,390 items per tick
```

A Subframe keeps no copy of the network's index while it is a Subframe.

## Failover

Every Mainframe has a **failover** switch in its assembly window. In failover, the Mainframe is **passive** on its
owner's network: it watches for an owner running on its stretch of the network. With no owner for 60 ticks (the count is
saved and survives a reload), the passive Mainframe with the lowest position takes over the **same** network and becomes
active. A Mainframe in failover never causes a conflict on its own.

- A passive Mainframe runs no dispatch and no Operations, and spends nothing waiting.
- The Operations of the owner that died are discarded; nothing resumes from a checkpoint.
- If the active Mainframe is destroyed and the passive one takes over, the network keeps working. The player can build a
  new passive Mainframe afterwards.
- Turning failover on in a Mainframe gives up the network it owned.

What happens when two Mainframes meet, and to a network whose Mainframe is gone, is in [The network](network.md).

## Quince's computers

The third family's machines: its Personal Computers in every era, the all-in-ones among them with their screen in
their own block and no monitor, its qServe in the racks and the **Quince Mainframe** from the Transition on, running
Quince OS X Server, in the Mainframe's cabinet ([Quince](quince.md)).

## Portables, the Mining Computer and the WAN Gateway Computer

- **The PDA, the Smartphone and the Tablet**, portable devices with mobile systems, joined to the network over Wi-Fi:
  the PDA from the Legacy on, the Smartphone from the Transition on, the Tablet from the Standard on
  ([Wireless](wireless.md)).
- **The Mining Computer**, the mining rig: a computer with no case, an open frame holding a motherboard and several
  graphics cards on risers, from the Transition on. Managing a fleet of rigs is software, not a computer
  ([Teracoin](teracoin.md)).
- **The WAN Gateway Computer**, a computer 4 blocks wide, 2 tall and 2 deep in the Mainframe's cabinet, that links
  distant places over the long-distance line with its WAN Interface Cards. It joins the backbone on any face, as a
  Personal Computer's node does ([The network](network.md)).

## A computer as one item

Breaking a computer that is one block (the Personal Computer, the Crafting Computer, the Cluster Management Computer,
the small computers) gives the whole computer, with its parts inside, as a rack server does; parts come out by opening
the case. The Prebuilder makes computers as that same item, and its motherboard needs firmware from the Preinstaller
before the computer can start: a board with none powers its fans and nothing else ([Survival](survival.md)).

## The inside of a case

With its side off, a small computer's case shows what is in it, each part in its seat and saying what it is, as a real
one's sticker does: the watts on a supply, the name on a graphics card's side, how much a disk holds, the memory's
kind; and the board has its tracks, its brass posts and its words.

The drives have homes of their own. The **disks** stand in a steel cage at the foot of the front, a tray each: a hard
disk shows its label, a 2.5-inch disk comes in its adapter with the same label on its front, and a tray with nothing in
it keeps its numbered cover. From the Advanced on that cage is behind a window in the supply's cover. The **bays** at the
top of the front have a frame of rails and posts round them, screwed in the old cases and with tool-less latches from the
Transition on; the optical drive or the hot-swap bay in one shows its body, what it is and how fast it reads, and an
empty one is seen through.

The supply's and the data's **cables** run by themselves from the supply and the board to the parts that are in, and one
goes in or out with its part; they take no slot and no item. The drives' go down the gap between the supply and the backs
of the drives, coloured wires and folded grey ribbons to the Legacy, sleeved wires and thin red data cables after. The
Mainframe, the WAN Gateway Computer and the rack servers show no cables.

## A Mainframe as a Subframe

A Mainframe can lend too, its four processors with it. The role comes from the software: the network engine of a
Mainframe ([Operations](operations.md)) runs in one of two roles, **orchestrator** or **Subframe**, chosen in the
Services tab of that machine's Network Manager or at the prompt (`iqlengine role subframe`); the other engines take the
role in the Services tab or through `iqlengine role`. A Mainframe whose engine runs as a Subframe:

- doesn't count for network conflicts and doesn't start the network's index, which only the orchestrator has;
- lends capacity and queues to the orchestrator, if both run the same engine;
- goes back to orchestrating when the player changes the role; if the network already has an active orchestrator, that
  is a network conflict.

The failover switch stays as it is.

## A Subframe taking the orchestrator's place

When the orchestrator falls (no owner on the stretch for 60 ticks, as with failover), a Subframe takes the network over
as its Mainframe. Only the orchestrator's role fails over this way:

- a Mainframe in failover takes over first, if there is one; without one, a Subframe, first one running the same engine,
  then one running another engine, the one with the lowest position in each case;
- **the network's engine becomes the engine of the Subframe that took over**. A Subframe with another engine is thus a
  reserve: while the orchestrator runs, it lends nothing; when the orchestrator falls, the network carries on, with its
  engine;
- the other Subframes lend to the new orchestrator if they run its engine;
- what belongs to an engine (IQL's views and procedures, Prophet's states, Nextgre's rules) stays with the engine that
  had it, and the programs that need an engine say so ([Programs](programs.md));
- the fallen orchestrator's Operations are discarded, as in failover: nothing resumes from a checkpoint, and each is
  logged as DISCARDED with what it had left ([Operations](operations.md)).

When the fallen Mainframe comes back, what happens depends on who took its place. A Subframe gives the network back to it
at once, the same network with the same name, and lends again; the log says so. A Mainframe that was lending keeps it,
and the one that came back goes on as its Subframe. Neither is a conflict.

The computers J's Space adds when both mods are installed (Mission Control, Satellite Control, Space Research, Flight
Control and Aerospace Design) belong to J's Space ([The series](series.md)).

## The index, and a network with no Mainframe

Two computers are told on the pages of their own systems:

| Computer | What it is | Designed in |
| --- | --- | --- |
| AI Server | A server built for AI, with a GPU baseboard that pools its cards' video memory, in the AI Rack. | [Artificial intelligence](ai.md) |
| Quantum computer | The QPU, a multiblock the Mainframe dispatches to. | [Quantum computing](quantum.md) |

- **The Memory Expansion Module's memory in the index**: the memory its modules hold enlarges the
  network's index ([Databases](databases.md)), of the machine's real date: core planes in the Vintage,
  SIMMs in the Legacy, SDRAM in the Starflare, DDR in the Hyperdome, FB-DIMMs in the Transition, DDR3 in the
  Hyperdome 2, DDR4 RDIMMs in the Standard, DDR5 in the Advanced, CXL drives in the Exa.
- **The Subframes split the index**: each takes a part of it, by item kind, and an Operation whose item lies in another
  frame's part pays a hop over the data cable, shorter on a faster cable, its latency shown in the Network Manager
  ([Databases](databases.md)).
- **A network without its Mainframe is gone.** When a network loses its Mainframe and no Subframe or standby can take
  its place, the network disappears: its NetworkUuid, its name (free again), its DNS zone and its `<name>.com`, its
  federation links. A new Mainframe makes a new network; the servers keep their files, and the engine attaches the
  databases it finds in them when they join, so the items are not lost ([Databases](databases.md)).

## To build

Each is designed with its own system, and like everything in J's Computers, each exists per era.

| Computer | What it is | Designed in |
| --- | --- | --- |
| Security Control Computer | Not a block: the role of the server that runs the network's directory service. | [Security](security.md) |
| Simulation Node | A node of the cosmological simulator's cluster, with the Singularity's hardware. | [The cosmological simulator](simulator.md) |
