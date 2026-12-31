# Servers and racks

Servers, the racks they live in, the units that share a rack with them, datacenters, the supercomputer and the computer
that manages them all.

The pieces, from the smallest to the largest:

- **Server Case:** an item, the empty case of a chassis. It is an ingredient: the case a server will be made from once
  there are recipes.
- **Server:** an item, a whole computer with a height in rack units (U) and a node id of its own. It only works inside a
  rack, installs an operating system like any computer, and is assembled by using it in hand.
- **Server Rack:** a 2×3×2 block, 8U high, with 5 hot-swap front slots per U. It takes servers of its type and of its
  era or older, and rack units, and joins the backbone. The Supercomputer Rack is the same idea for another type of
  machine.
- **Datacenter:** not a block, but every Server Rack reached through one output face of a Server Router.
- **Cluster Management Computer:** a real computer that installs systems on the machines in the racks and watches over
  them.

## Four ideas behind it

1. **Servers stay independent.** A datacenter is a view over its servers, not a merge of them: every server keeps its
   own id and its own state.
2. **One foundation, different machines.** The Server, the Supercomputer Node and the AI Server share the same
   engineering: a headless chassis measured in U, assembled as an item, that only works inside a rack, installs a system
   and runs services. But they are different items, with their own hardware, their own work and their own type of rack.
   One piece of code serves all three without turning them into one machine in the game.
3. **Hardware is capacity, software is role.** A chassis decides how many bays, sockets and cards a server has. What a
   server *is* (a database, a mirror, a message server) comes from the services installed on its system
   ([Programs](programs.md)), never from a dedicated block or item. New roles come as software, from the mod or from
   add-ons, without new items.
4. **The monitor rule holds in the datacenter.** Software is always used through a monitor, or remotely (below). The
   rack's window is only physical: bays, hot-swap, power. No console, terminal or desktop is ever drawn in it.

## Servers

### Chassis and eras

Every server has a height in rack units and budgets of its own (estimates, to be tuned in play):

| Server | Era | Height | Drives | Processors | Cards |
| --- | --- | --- | ---: | ---: | ---: |
| Vintage Server | Vintage | 1U | 1 | 1 | 1 |
| Legacy Server | Legacy | 1U | 3 | 2 | 2 |
| Transition Server | Transition | 1U | 5 | 2 | 2 |
| Server | Standard | 1U | 4 | 2 | the board's |
| Advanced Server | Advanced | 1U | 5 | 2 | the board's |
| Storage Server | Standard | 2U | 10 | 1 | 2 |
| Compute Server | Standard | 2U | 2 | 4 | the board's |
| Supercomputer Node | Standard | 2U | 2 | 2 | 2 |
| Advanced Supercomputer Node | Advanced | 2U | 3 | 2 | 4 |

"The board's" means as many as the motherboard offers, up to 6.

- The **Server** is the generalist: services and general server work.
- The **Storage Server** is where data is kept without worry: the most drives, 10. It has no performance
  bonus; its value is being bulky.
- The **Compute Server** is where heavy computing runs. Front slots beyond its budget are blocked by its cooling and its
  accelerators.

There are no hidden bonuses. The three rack computers differ like this:

| | Compute Server | Supercomputer Node | AI Server (to build) |
| --- | --- | --- | --- |
| Exclusive hardware | none: strong ordinary processors and graphics cards | Phi coprocessors | the GPU baseboard, compute cards and NPUs |
| Work | heavy services and general SubOperations | parallel crafting ([Autocrafting](autocrafting.md)) | training and generation ([Artificial intelligence](ai.md)) |
| Rack | Server Rack | Supercomputer Rack | AI Rack |

### Assembling a server

1. Hold the Server item and use it: the assembly window opens, the same as every other computer's.
2. The window has 1 EEB or EATX motherboard of the server's era; processors, memory and cards as the board offers and
   the chassis allows (the table above); and 1 power supply.
3. Its **own drive bays** stand at its front, past its wall of fans, five down each strip, as a real server's: as many
   as its chassis cables, up to five a rack unit (the drives in the table below). A drive put in here rides in the
   item and goes into the matching bay of whatever rack or immersion tank the server is mounted in; adding or removing
   storage never means taking the server apart, and the rack's bays take the drives as well.
4. The hardware is kept on the Server item, and the drives of its bays with it.

A server has no UPS slot: in a rack, the Rack UPS protects it from losing power ([Power](power.md)).

### A server in a rack

Outside a rack, a server does nothing: it is only the item with its hardware and its state, save the Floor Server's
own, which its Floor Server seats on the floor with no rack and which no rack takes ([Computers](computers.md)). Inside
one it is a full computer:

- It gets its **node id** the first time it goes into a rack. The id stays on the item and moves with the server between
  racks. Every server is a full member of the network.
- It receives and runs Operations, shows up in the network's management, and **boots** the system installed on the disk
  in its bay: every bay is a machine with its own POST, boot manager, installer, desktop and windows, and the bay's
  switch is its power ([Operating systems](operating-systems.md)). A system's installer is kept on the item.
- It installs a real system on its bay disk: MC-NET, any Linux, FreeBSD, or Frames. There are two ways, by taste:
  whoever wants to be a sysadmin from the ground up uses Linux and ssh; whoever wants the easy way uses Frames and
  Remote Control. MC-NET stays cheap and immediate to install, so nobody is locked out.
- Installed services and programs stay on the disk, as on any computer ([Programs](programs.md)). The server services
  are the Predictive Cache, the Load Balancer, the Integrity Monitor, the Messenger Service, KnotHub and the
  Soundfoundry Server.
- A monitor reads it through the EEB board's console output or through its graphics cards' outputs
  ([Hardware](hardware.md)).
- Servers don't stack: each one is unique, with its own id.

## The Server Rack

A 2 wide × 3 tall × 2 deep big block (12 blocks, placed whole), drawn as **one** model by its origin block. It holds
servers and rack units in bays measured in U, and it is the only place servers work, with the immersion tank (below).
There is a Server Rack per era (Vintage, Legacy, Transition, Standard, Advanced, Exa), and each takes servers of its
era or older: a chassis of a later era is refused.

- The rack carries the network without being a member of it: the servers inside are members, with their own ids, and the
  rack is only their physical container. It has no hardware of its own; every server has its own power supply,
  processors, memory and the rest.
- It is **8U** high. That is the block's shape, a constant, not a setting. Every chassis or unit takes its own height
  (1U or 2U), and the player arranges the rack freely within the 8U.
- **Front slots:** 5 hot-swap slots per U, which belong to the **rack** (they are positions on its front panel). A
  server that takes U 3 and 4 claims the slots of those rows, as its chassis allows; the rest are blocked, with the
  reason visible. A server's drives **go with it**: taken out, the drives of its bays go inside its item, their data
  with them (a drive keeps its data on itself), and its tooltip says how many; mounted again, in any rack or tank, they
  go back into its new bays in their order, and a drive whose bay is taken stays in the item, so nothing is lost. A
  machine replaced by another takes its drives the same way. A Drive Shelf's drives are the shelf's and stay. A broken
  rack drops its servers with their drives inside, and spills what is left in its front slots (a shelf's drives, the
  tapes, a pool's modules and cards).
- **Sound and light:** the fans spin while any bay is on; every server has its own noise, and the room its hum.
- **Heat:** a rack has a thermal budget its machines share ([Temperature](temperature.md)).

### Joining the network

- A rack only joins the **backbone** line of its era or older, never the Access or High compute lines. Backbone fibre
  (from the Standard on) goes in through a Fibre Optic Interface mounted in the rack, as far as that interface's era.
- The cable goes into the rack and reaches every server in it.
- Every server inside is a node of its own on the network, with its own id. The network's management lists them one by
  one; the rack is only a detail.
- A cable's speed is a limit **per Operation**, not a bandwidth that is shared out: every Operation goes at most at the
  speed of the slowest cable on its path ([The network](network.md)), and two Operations through the same cable each get
  its full speed. The limit is worked out when the network changes, never per tick.
- Empty slots don't affect the network.

### The rack's window

The window is only physical. A ruler of U on the left; every chassis takes its height; under each server's header, the
front slots of its rows.

```
+--------------------------------------------------------------+
| 1U | [KVM SWITCH · 1U]            1 monitor linked           |
+----+---------------------------------------------------------+
| 2U | [STORAGE SERVER · 2U] [PWR]   vault-01 · ONLINE · Debian|
| 3U |  [D][D][D][D][D]                                        |
|    |  [D][D][·][RAID][CACH]                                  |
+----+---------------------------------------------------------+
| 4U | [SERVER · 1U] [PWR]           web-01 · BOOTING · Ubuntu |
|    |  [D][D][·][CACH][x]                                     |
+----+---------------------------------------------------------+
| ...| (scrolls with the U)                                    |
+--------------------------------------------------------------+
|             the player's inventory and hotbar                |
+--------------------------------------------------------------+
```

- The number of **active** front slots follows the chassis in the bay. Slots beyond its budget show as **blocked**,
  always visible and always with the reason in the tooltip.
- The slots take drives (HDD, SSD, NVMe: [Storage devices](storage-devices.md)) only: the RAID Controller and the Cache Card
  (below) are expansion cards, which go on the server's own board.
- **Real hot-swap:** drives can go in and out with the server **on**, with honest physical consequences, the same as on
  any computer: pulling the system's disk ends the session and that server's services at once; pulling a data disk takes
  that storage off the network at once. The network's index goes **stale**, and the index health view lists the item
  types out of place with the action to take (`reindex`, or `vacuum` for fragmentation, [Operations](operations.md)).
- A **POWER** button per bay turns that bay's server on and off. There is no console button in the rack's window: access
  is below.
- Shift-clicking a server takes it out of the rack. The drives stay in their rows (they belong to the rack); the next
  chassis gets them.

Using the rack with an empty hand opens the window. Using it while holding a server puts the server in the first space
of U that fits; the server gets its id if this is its first time in a rack. A chassis of the wrong type or of a later
era is refused, with a message in the action bar.

## Reaching a server

A server is headless by nature, and software is **always** used through a monitor, or remotely. Every way in leads to
the **same** stack (POST, boot manager, terminal or desktop), with no logic written twice:

1. **A monitor and a peripheral cable, on a rack with a single computer:** the monitor linked to the rack shows that
   server's screen, as if it were a desktop computer. No extra hardware is needed.
2. **A monitor and a KVM Switch, on a rack with two or more computers:** monitor access then **needs** a KVM Switch (a
   1U rack unit). The channel (the bay) is chosen when entering the monitor, with no bar on every screen; the active
   channel is kept, and keys go to it. It is the KVM of real life: one monitor, many machines, because there is a
   switch. Without one, a monitor has no way to address the bays.
3. **ssh:** from **any** terminal on the network (a text console, the Command Prompt, a terminal window on a desktop),
   `ssh <hostname>` opens a remote shell on the server (the shell of its system's family). `exit` goes back to the local
   shell. The remote prompt makes clear where it comes from, with the machine's name. Until the security system is
   built, being on the same network is enough to log in ([Security](security.md)).
4. **Remote Control** (an installable program, [Programs](programs.md)): the **easy** way. A graphical program that
   lists the network's rack machines and puts the chosen one's session (POST, firmware, terminal or the whole desktop)
   on this monitor. Whoever doesn't want a command line runs everything from here.

## Storage cards

### The RAID Controller

A RAID Controller among a server's expansion cards joins the drives **of that bay** into an array. Its modes are set in the
controller's own window:

| Mode | Usable room | What it does in the game |
| --- | --- | --- |
| RAID 0 | the sum of the drives | Striping, 2 or more drives: +25% throughput for the bay's storage work. Losing or pulling **any** drive loses **everything** in the array (an honest risk). |
| RAID 1 | the smallest drive | A mirror, 2 or more drives: the array survives losing all but one drive. Putting one back starts an automatic **rebuild** (several ticks of work, a bar on the bay, lower performance while it runs). |
| RAID 5 | (n − 1) × the smallest drive | Parity, needs 3 or more drives: survives losing exactly one drive; rebuilds like RAID 1. |

- The array shows up on the network as **one** logical volume (one "disk" of the server).
- Formatting the array formats the whole logical volume.
- Pulling a member never duplicates items: the array is never read twice.
- Without a RAID Controller, a bay's drives are separate volumes, like any computer's disks.
- The numbers (+25%, rebuild times) are estimates.

A Storage Server with 10 drives and RAID 5 is the dream NAS; the player chooses between room, speed and resilience.

### The Cache Card

A read cache among the server's expansion cards: it cuts 25% off the effective latency of the reads served by that bay's drives (an
estimate). It adds up with the Predictive Cache service (−15%, [Programs](programs.md)), which is software and works on
top. It protects no data (the cache is volatile): turning the server off empties it.

## Rack units

Besides computers, a rack holds **units**: equipment measured in U that competes for the same room. The U is the rack's
currency: servers, storage, cooling, power, network and access all compete for the same 8U, and filling a rack is a real
puzzle of trade-offs.

| Unit | Height | What it does |
| --- | --- | --- |
| KVM Switch | 1U | Lets a monitor reach a rack with two or more computers. A rack with one computer doesn't need it. |
| Rack UPS | 1U | The UPS of the **whole** rack. |
| Cooling Unit | 1U | Active cooling: adds 1,500 W to the rack's thermal budget ([Temperature](temperature.md)). Dense racks of 2U Compute Servers need cooling or they throttle. |
| CXL Switch | 1U | The Exa's: joins the rack's servers to its CXL pools. No lending without it (below). |
| CXL Memory Pool | 2U | The Exa's: ten trays of DDR5 or DDR6 modules, lent to the rack's servers (below). |
| Accelerator Pool | 2U | The Exa's: eight sleds of graphics and compute cards, lent to the rack's servers (below). |

## Racks by type

Racks share the same foundation (8U, 5 slots per U, units, the KVM, the physical window), with their own structures and
looks. Each takes **only** its type of computer: putting in the wrong item is refused with a clear message in the action
bar. Rack units go in all of them but the immersion tank.

- **Server Rack** (one per era): Servers, Storage Servers, Compute Servers.
- **Supercomputer Rack** (Standard, Advanced and Exa): only Supercomputer Nodes. It only joins the High compute line (a
  Server Rack refuses High compute, and a Supercomputer Rack never hands a data network on), and takes no peripheral
  cable, so a monitor stands against it. Its nodes are computers of the network their HBW Interface is on (below).
- **The immersion tank** (the Exa's): servers alone, standing in a fluid (below).

## The Exa's racks

The Exa has its Server Rack and its Supercomputer Rack, in a titanium cabinet with graphite units, cyan light on the
front posts and the cornice, and lattice rear doors, and every unit in its Exa version: KVM, UPS and its battery
expansion, the cooling unit (4,000 W, its CDU), the 800G Fibre Optic Interface (it takes every fibre, the Exa's 800G
links too), the ORv3 power shelf as its PDU, the titanium vent panel and the LTO-10 tape library (30 TB a tape). Its
servers (estimates):

| Server | Height | Drives | Processors | Cards |
| --- | --- | ---: | ---: | ---: |
| Exa Server | 1U | 5 | 2 | the board's |
| Exa Storage Server | 2U | 10 | 1 | 2 |
| Exa Compute Server | 2U | 4 | 4 | the board's |
| Exa Supercomputer Node | 2U | 3 | 2 | 4 |

The real machines take more drives (the 1U server ten E3.S drives, the storage server twenty-two), but a server's
drives are its own bays and a rack row has five, so the Exa's are cut to the bays they cover.

### Lending over CXL

The Exa's racks lend memory and cards over CXL, as CXL 3 and 4 shared pools were in 2026 to 2028, through three units:
the **CXL Memory Pool** (2U, ten trays of DDR5 or DDR6 modules), the **Accelerator Pool** (2U, eight sleds of graphics
and compute cards) and the **CXL Switch** (1U, which joins the rack's servers and its pools; without it nothing is
lent). Lending stays within one rack.

- Once a second the rack works out who borrows what, each server in rack order. The **reserve** the player pinned for a
  server is lent first; then each server short of memory (its memory over nine tenths full) borrows modules until its
  own and the pooled hold what it uses with room to spare. A server keeps what it holds while it still needs it, so a
  loan does not jump from module to module, and what it no longer needs goes back.
- Pooled memory counts in full as capacity, but the work that lands in it runs at half speed (CXL's latency is about
  twice local memory's): it adds half its share to the server's buffer.
- Lent cards sit behind the switch, in seats past the board's own, and take the switch's slot cut
  ([Hardware](hardware.md)). Today cards are lent by the reserve alone: the AI's INFER, which will ask for them by
  demand, is still to build ([Artificial intelligence](ai.md)).
- The rack's window shows a pooled server's card: its own memory and the pooled one, the pooled cards, and its
  **RESERVE**, set there (a click for 64 GB more, shift for less; a right click for one more card, shift for one less).
  The pools' trays and sleds are drawn with a lamp each.
- A pool that goes down (its box taken out or its modules pulled) is like pulling the modules: a server left with less
  than it still needs weighs its memory again, the programs that no longer fit are closed, and the network's event log
  says what happened.

## The immersion tank

The immersion tank is the Exa's rack of its own kind: a big block lying on the floor, 3 long, 2 deep and 2 tall, placed
whole, its servers standing upright in a dielectric fluid in eight seats along its length, which are its rack rows (the
first at its ports' end). It seats the 1U, storage and compute servers and the qServes of every era, and nothing else:
no rack units. A server is set in from its window, or held and used on the roof over the seat wanted; it brings its
drives inside its item. A server in it stops its fans.

- Its fluid is poured in through its roof, by bucket or pipe: sixteen buckets, one fluid at a time, the single-phase
  oil or the two-phase fluid ([Temperature](temperature.md)). Its water goes in and out at its end clockwise of its
  front: Cold Water at the low port, Hot Water at the high one.
- Its window shows its servers standing in the fluid, their heat sinks glowing with their load, its state (off, online,
  slowed, tripped), HEAT (what its servers give off against what its water carries), LEVEL, the fluid's temperature,
  and HEAT OUT; a POWER button that switches every server off, or every one on when none runs; a PUMP switch; and a
  HEAT LINE switch, greyed until J's Industrial's HEAT line (to build).
- Its model shows the fluid by its kind, seen through and moving, as high as there is of it, with the servers' boards in
  it and their lamps working; in two-phase, bubbles rise off the chips of the servers that run and grow to the surface,
  the vapour lies over it, and drops run back down from the cold coil.

## Datacenters and the Server Router

A datacenter is **not** a block in the world. It comes out of the topology: **every** Server Rack reached through
**one** output face of a Server Router, without going back, forms **one** datacenter, the **section** of that face.

The **Server Router** is a routing block that makes sections of the network out of its output faces. It is a topology
element: not a member of the network, and it receives no Operations. It has no motherboard and no processor of its own:
it is pure routing, like a layer 2 switch.

- Its **front** face, turned toward the player who placed it and marked IN, is the **input**: cabled to the backbone
  that goes to the Mainframe. Every Operation that enters the Server Router comes in through that face.
- The other **5** faces are **outputs**, each a datacenter's, numbered as their tags read and its window shows them:
  **DC1** clockwise of the input, **DC2** its back, **DC3** counter-clockwise of it, **DC4** its top and **DC5** its
  bottom, each with the series' data port. Each defines a section; output faces with no cable do nothing.

```
                       [Mainframe]
                            |
                     (backbone cable)
                            |
                       [input face]
                       /     |     \
              face A     face B     face C       (output faces)
                 |          |          |
            [Rack 1]    [Rack 4]   [Rack 6]
            [Rack 2]    [Rack 5]   [Rack 7]
            [Rack 3]               [Rack 8]
           ----------  ----------  ----------
           datacenter  datacenter  datacenter
               A           B           C
```

- Server Racks on the same output face of one Server Router form one datacenter; racks on different faces form different
  datacenters, which don't interact on their own.
- A Server Rack joined to the network without going through a Server Router is a standalone rack and forms no datacenter
  (its servers show up in the network's management as usual).
- Supercomputer Racks never go into a section.
- The player names each section.
- A Server Router takes 8 Server Racks in all, adding up every section. Racks over that are "unmanaged", with a warning.

The Server Router's window shows, for each active output face, the datacenter's name and its **balancing** mode, and how
many racks and servers each section has. Balancing decides where each write goes: ROUND_ROBIN keeps a rotation cursor
per face and splits a deposit into equal parts; LEAST_LOADED chooses by free room; MANUAL leaves it to the player. A
section works out its totals as it runs: storage, processor capacity, memory and throughput. Sections and their servers
are seen in the Cluster Manager (below).

When something fails:

- One server failing: the other servers in the same rack or datacenter carry on.
- One rack failing: its servers go offline but keep their state. The other racks in the section carry on; the datacenter
  only loses that share of its capacity.
- The Server Router failing: **all** its sections come apart as an idea. The racks are standalone until the router is
  replaced. No data is lost, only the grouping.

## The supercomputer

A supercomputer is the set of **Supercomputer Racks** (Standard and Advanced), with their nodes inside, joined to each
other by the **High compute** line (InfiniBand in the Transition, High Compute in the Standard, OSFP in the Advanced:
[The network](network.md)) and to **one** HBW Interface (Standard and Advanced), its uplink to the network.

- A **Supercomputer Node** (2U) has 2 drives, 2 processors and 2 cards: a Phi and the graphics card the machine
  needs to be used. An **Advanced Supercomputer Node** (2U, with four sleds) has 3 drives, 2 processors and 4
  cards.
- A Supercomputer Rack only answers to the High compute line; its link light means "the fibre reaches an HBW Interface
  that has a network".
- **A node whose fabric reaches an HBW Interface that is on a network is a computer of that network**, as a server in a
  Server Rack is and as a real cluster's nodes are. It has an address and a hostname, it is found by name, it answers
  ssh, Remote Control, shares and the network tools, its programs reach the network, and its log goes to the network's.
  The Network Manager lists it with the hardware, and the Map hangs it from its supercomputer.
- What a node is not: a server that keeps the network's items (its disk is no room of the network's storage), a
  processor of Operations, or a member of a Server Router's section. The crafts of its Phi go to the network through the
  Interface, and its jobs through Slurry, as ever.
- A node leaves the network when the fabric, the Interface or the network goes, when its bay is switched off, and when
  it leaves the rack or the rack is broken or unloaded; joined again it has the address it had. A node past the sixth,
  or one with no Phi, is a computer of the network all the same: it only adds no crafts.
- The HBW Interface registers on the network whenever its uplink has a network, with or without a Phi, so a cluster
  without coprocessors shows up in the network's management with the reason ("NO PHI CARD"). An Interface has six
  coprocessor slots ([Autocrafting](autocrafting.md)); each node takes one, in the order the fibre reaches it (an
  Advanced node counts as one), and a node too many is "unslotted".
- A node is INCOMPLETE, BAY OFF, INSTALLING, NO PHI, PHI LOW, INERT, NO SYSTEM or ONLINE. The rack's own window says in
  a sentence, in the tooltip of the node's row, why it is not online, and says it too of a node whose high compute cable
  reaches no HBW Interface, or whose Interface is on no network.
- The Server Router leaves Supercomputer Racks out of its sections.

## The supercomputer at work

Everything a supercomputer does is a **job in Slurry's queue** (`sbatch`, `squeue`, `scancel` at a Linux prompt with
the slurry package; the Cluster Manager's Jobs tab): each job its kind (WEATHER, HPL, SEISMIC, IQL and TRAIN;
RESEARCH to come), its nodes and cards, its time. Jobs start in the order sent, a smaller job backfilling past one that does not
fit; LINPACK takes the whole machine. A job runs at its nodes' speed: each node's Rpeak (its processors' cores, clock
and work per cycle by microarchitecture, and its graphics cards' shaders) times 0.7, its Rmax, at the share of
its clock its rack's heat leaves it. A job works its nodes flat out, so their rack heats: without the Supercomputer
Rack's liquid cooling a hot rack slows them, and an overheated one switches them off until it cools. A job that is not
taken says why, the same at the prompt and in the windows: the nodes it needs and the nodes there are, a machine, a
survey, a model or a dataset that is not there, a dataset the model learned whole, or the same TRAIN in the queue.

- **Weather**: the program shows the world's weather days ahead with how sure each day is. The Core plans the weather
  cycle's draws ahead and redraws a part of what lies more than a day ahead each day, so a forecast is right and its
  sureness falls with the days. Reach: six hours alone, a day on a server, five days on 8 nodes, ten on 48. A network's
  forecast is kept and shown by every computer on it, run on its own every few minutes.
- **LINPACK and the TOP500**: an HPL job of three minutes measures the machine's Rmax and enters it on the server's
  TOP500 list, every supercomputer of the server, no others; the TOP500 ready-made site shows it, and Sigma#'s
  `Supercomputers.Top500()` reads it. First place is the advancement "Number One".
- **The Seismic Survey Station** (two blocks, after a vibroseis rig on its skid; its data port on the rear bulkhead;
  a name as every computer): its window picks the square (32 by 32 needs 4 nodes, 64 by 64 16, 128 by 128 48, 256 by
  256 an Exa supercomputer) and the supercomputer by its given name; 512 strikes write a survey file down to y -64,
  then the imaging comes layer by layer. An ore is one kind whatever rock it lies in. The **Seismic Viewer** opens a
  station by its name (federated by the call right): Volume (the ore bodies in 3D; the ground's outside and the unknown
  hatched while imaged), Slices (the world itself, blocks shrunk, from the side and from above, a depth slider and ore
  filters), Ores and Survey; views save to `.svw`; "Export map..." prints a **Seismic Map**, its picture in the hand and in a frame.
- **Big IQL queries** of a million rows or more run as a job split across up to 32 nodes, a massively parallel plan
  that EXPLAIN shows ([Databases](databases.md)). Where a supercomputer is ready a query reads up to a million rows,
  against the 100,000 a machine reads alone, so one large table reaches the parallel plan as well as many together.

## The Cluster Management Computer

A real computer, in five eras (Vintage to Advanced) and, in the Standard and the Advanced, in the Personal Computer's
three cases. It has a Personal Computer's slots (1 processor, 4 memory modules, 4 cards, 2 disks, 18 storage slots) and
joins the network as a Personal Computer, on the Access line, never on High compute. It needs **one** card of the
**Cluster Interface Card** family (one per machine; without it, it is an ordinary computer), whose reach adds up:

| Card | Era | Slot | Reach | Lanes | Draw |
| --- | --- | --- | --- | ---: | ---: |
| Serial Console Card | Vintage | PCI | datacenters | 1 | 10 W |
| Management NIC | Legacy | PCIe 1.0 | and supercomputers | 2 | 20 W |
| Fabric Host Adapter | Standard | PCIe 3.0 | everything (the AI too) | 4 | 35 W |
| Fabric DPU | Advanced | PCIe 4.0 | everything (the AI too) | 8 | 75 W |

The lanes are cut by the slot's bandwidth ([Hardware](hardware.md)), never below 1. Clusters come from the **network**
(supercomputers and router sections), not from the fibre.

The **Cluster Manager** program has the tabs **Inventory** (its groups: every machine, the supercomputers, the
datacenter sections with their nodes, map and queue as before, one with AI Racks marked "AI", and groups the player
makes of any servers, each taken with its admin password set by `passwd --admin`, a federated one by the call right;
a server that is not taken is told apart: no such server, or not its password), **Jobs** (Slurry, the newest first),
**Images** (the systems and programs of the network's Mirrors, own and federated: install on a group or a
cluster, update, remove; a system by network boot, a few at a time by the lanes; media still work), **Monitoring**
(processors, memory, video memory, disks, heat, watts, throttling), **Alerts** (heat, refused connections, disks,
installs, jobs over, calls, each by the name of its machine; a managed server's disk at 90% and at 98%; a kind turned
off is not shown, and the network's event log keeps them all) and **Research**; the shell command `cluster list|nodes|power|install|status|cancel` drives
the clusters. With J's Industrial installed, it gains a
**Research** tab: J's Industrial's Research Router groups its research centres (CRCs) on Research Link Cable, the
network sees each group as a cluster, and the tab shows each group's discovery, progress, queue and what each centre
adds; the Mainframe can send a discovery to a group or split a big one among groups.

- Installing on many machines at once is a timed job per node (280 ticks at 2 GHz, between 60 and 1,200), in parallel up
  to the number of lanes, with reasons for skipping a node (bay off, already installed, no system, requirements, era).
- The media come from the drives linked to the manager; writing a system ends with the node at its POST.
- Each node is reached as a machine of its own, with the **same** install requirements as a Personal Computer: a
  shortcut, never a loophole.
- A cluster works without a manager; the manager only makes it one machine to drive.
- Sections and supercomputers ("SC-1") are renamed in the program.
- What the AI tab shows is designed with the AI ([Artificial intelligence](ai.md)).

## Saved state

Items keep their state in data components, never in raw NBT:

- **Server:** its hardware (motherboard, up to 4 processors, 8 memory modules, 6 cards, power supply), its node id, its
  system's state (history, installed programs, settings and windows, like any computer) and its name.
- **Disk:** its volume id and a summary of its use ([Storage devices](storage-devices.md)); in an array, the mode and
  its members.
- **Server Rack** (a block entity): what is mounted in each U, the front slots (5 per U, the rack's), the KVM's active
  channel and the names. Whether a slot is blocked is **worked out** from the chassis in its row, never saved.

## Models

The Server Racks (six eras), the Supercomputer Racks, the immersion tank and the Mainframes (nine) are each **one**
model of the Core's model kit, drawn by the origin block, with every other block of the big block invisible (rack
2×3×2, immersion tank 3×2×2 lying, Mainframe 3×2×2). A big block is placed whole and is no multiblock: nothing in it is
built block by block.

- The rack shows every mounted unit at its U (counted from the top), and its fans spin while any bay is on.
- The Supercomputer Rack has a light bar and a service panel; its coolant inlet and outlet are on separate top blocks,
  for pipes to come.
- The Mainframe shows every processor, memory module, graphics card, disk and its power supply once they are installed,
  three lamps (running, network, fault) and a service panel per era. It has no operator panel: it is read on a linked
  monitor, like any computer.
- Modelling rules: no visible face shares a plane with another, the inside is a hollow shell, and items show the machine
  as it comes.

How racks are made is decided with how hardware is made ([Eras](eras.md)).

## The qServe, the Rack UPS and the rack units

- **The qServe,** Quince's 1U server, one per era from the Legacy to the Advanced, in the ordinary racks
  ([Quince](quince.md)).
- **The Rack UPS** protects the whole rack from a power loss, like a UPS ([Power](power.md)).
- **The rack units**, each with its system:

  | Unit | Height | What it does |
  | --- | --- | --- |
  | UPS Battery Expansion | 1U | Makes the Rack UPS last longer, 2.7 MJ more each. They stack. ([Power](power.md)) |
  | Vent Panel | 1U | Passive ventilation: adds 500 W to the thermal budget ([Temperature](temperature.md)), the cheap partner of the Cooling Unit. One for every era: it takes the colour of the rack it is in. |
  | PDU (Power Distribution Unit) | 1U | Measures the energy per bay and makes the bays' power programmable: `QUERY power` reads it, and `UPDATE power SET on = yes` or `no` (in a JOB too) turns servers on and off by rule. Real power automation. ([Power](power.md)) |
  | Drive Shelf (JBOD) | 2U | A shelf of drives only (10 front slots, no server): it extends the bays of the server **right above it** in the stack. With no server above, it does nothing. A Storage Server with shelves is the monster NAS of the late game. Its tooltip says "with 5U" where its own watts would be, as no bay drive draws energy yet. |
  | Tape Library | 2U | Cold storage for the Backup Service ([Programs](programs.md)): files, settings, system images and the network's items, on ten tapes. It takes only the tapes of its era and serves the network of the servers in its rack, and the backup's book of losses counts only the servers in racks. Huge and slow: a tape winds end to end in 60, 90, 90, 100 and 110 seconds by era (estimates) before it reads or writes. Nothing duplicates through it: restoring gives back only what the network lost. |

## The Server Router per era and the diagnostics

- **A Server Router per era**, like the ordinary routers, with the rack budget growing with the era (estimates): Legacy
  4, Transition 8, Standard 16, Advanced 32, Exa 64, and the eras after the Exa 64 too. The Vintage has no datacenter
  sections: its racks join the backbone directly.
- **Diagnostics per section**, in the Cluster Manager, the program that runs the sections as one machine, with the last
  hour's history as the Network Manager's Stats tab has: the **latency** (ticks from entering the router to the
  server's answer, averaged over the last minute, against the section's base), the **throughput** (items a second
  through the section, against its most) and the **alerts**: a server's disks over 90% full (WARN) or 98% (ERROR), a
  rack over its thermal budget, the section's router at its rack budget, the latency over twice the section's base
  (WARN). The alerts go into the network's event log ([Operations](operations.md)).
- A Network Anchor Card keeps its chunks loaded under the quota of the rack's operator, the last player to place or
  use it ([The network](network.md)).

## The AI Rack

- **The AI Rack** (Standard, Advanced and Exa), the third type of rack: only AI Servers and their units, with a much
  larger thermal budget ([Artificial intelligence](ai.md)). Each era's units are after its real machines: the AI
  Server (2U, the GPU server with its baseboard; DGX-1 in the Standard, DGX H100 in the Advanced, the liquid-cooled
  tray of 2027 in the Exa), the GPU Interconnect Switch (1U, its links lit green), the Coolant Distribution Unit (2U),
  the Power Shelf (1U) and the High Compute Switch (1U, the high compute line lit blue). Its cabinet has its posts lit
  in the era's accent, honeycomb sides, no roof fans, a cold ring behind and a warm one in front, and rear doors with
  the cold and warm manifolds. The Cerebrum CS-3 is an AI Rack unit three bays tall.
- **The Exa's AI Rack**, in the Exa's cabinet, with the AI Rack (above), and its lending over CXL as the other two
  Exa racks'.

## To build

- **The bay drives' own draw**, when bay drives draw energy: the Drive Shelf then shows its watts.
- **The Exa's qServe**, once Quince has a socketed Exa processor for it ([Quince](quince.md)).
- **Cards lent by demand**: an INFER asking for graphics borrows the Accelerator Pool's cards, as a server short of
  memory borrows modules today ([Artificial intelligence](ai.md)).
- **The supercomputer's use still to come**, with J's Industrial: research simulation, Slurry's RESEARCH jobs (below).
- **Research data, simulated.** With J's Industrial installed, the supercomputer makes simulated data for the
  Computational Research Computer's discoveries, never research points: crystal data (density functional theory),
  spectral and particle data (Monte Carlo), as files the CRC reads as its instruments' (marked `.sim`, in
  `/research/<discovery>/`), at most half of each kind a discovery asks for; sample and astronomical data stay
  measured only, and research points come only from the CRC's processors. The Cluster Manager's Research tab shows the
  Research Router's faces and their groups, and per discovery the data asked, measured and simulated.
