# Storage

Where the network keeps things: each computer's local storage, the network's storage, the buses that join it to the
world, chemicals, and what happens when storage gets corrupted. The disks themselves are in
[Storage devices](storage-devices.md).

## Local storage

Every computer has local storage: the disks installed in it and its **storage slots** (the computer's own shelf of
items, [Computers](computers.md)).

Items requested with a SELECT arrive in the local storage of the computer that asked, not in the player's own inventory;
the player takes them from there. The same path serves an INSERT by hand: handing things over follows a single rule
(below). The network doesn't care about distance, only about the path and its cables.

- **Servers:** their storage is always public. There is no privacy slider. Every disk of a server (the ones in its rack
  bays) shows in the network's index and can be reached by Operations.
- **Personal Computer:** a slider per disk sets what part is public and what part private (in thousandths). A new disk
  starts all private. The private part doesn't show in the index and can't be reached by other players' Operations or by
  automation. The public part joins the index **read only**: the network reads from it, as the last resort of a SELECT,
  but never writes to it. Which items are public is chosen when the slider is set: what the network takes of them is
  gone from that part, nothing private moves up into the room it leaves, and only what the owner puts in fills it again.
- **The other computers** (Mainframe, Crafting Computer, Cluster Management Computer) have no slider: their disks hold
  their system, their network engine and their programs, and are not part of the network's storage.

**A mirror on Linux.** `mdadm` joins two disks of a Linux machine in a RAID 1 array, at most four arrays a machine. What
it copies is **items** and nothing else: the two disks count as one, with the room of the smaller, and go on as one
whichever of them is lost. A system, its programs and its files stay on the disk they were written to, and a disk that
dies takes them with it. Making an array, or adding a disk to one, brings together what the two hold, and is refused
when it doesn't fit on the smaller. A disk pulled out leaves the items with the array, on its other disk, and comes out
with its files and none of them, so nothing is there twice; pulled while the other is still being rebuilt, it keeps
them. Put back, it is a new disk, to be added. Stopping an array leaves what it held on one of the disks.

The network's index lives in the Mainframe's memory (not on disks): it is volatile, rebuilt every time the Mainframe
starts ([Operations](operations.md)).

## The network's storage

The network's storage is the servers' disks (in the racks' bays), the public part of Personal Computers (read only) and
the inventories the External Storage Buses face. Each is a place with its own **effective wait**: its disk's
([Storage devices](storage-devices.md)), cut by the bay's Cache Card and by the server's Predictive Cache
([Servers and racks](servers-and-racks.md)), and its server's memory wait ([Hardware](hardware.md)).

The volume a server's system runs from is never the network's to fill whole: the network leaves what the system, its
page file and its files take, and 5% of the volume beyond that, as ext4 keeps 5% of a volume for root, so that the
server can always install a program, write a log or save a file. A volume with no system on it is lent whole. What a
system's volume already held past that share when the rule came stays there, readable and never moved: only new
storage is turned away (*changed 2026-12-26*).

**A server needs a system to take anything new**: with none, a computer has nothing that says how and where a thing is
kept. What its disks hold already is read and taken out as before, so an old world loses nothing, and the network says
why when no server of it has a system (*changed 2026-12-27*).

**A material is one item**, whichever mod a copy of it came from: where the Core's unification keeps one item for
several, the network keeps that one too. A copy put in is stored, counted, listed and handed out as the item kept, a
disk that held both holds the sum, and a query by either name finds it.

### Where the network reads and writes first

- **Reading** (SELECT and the like): the Mainframe serves first from the place with the **shortest effective wait** and,
  on a tie, from the one with the **most** of that item. The public part of a Personal Computer only comes in as the
  last resort.
- **Writing** (INSERT and the like): by **storage priority** (the network's is 0; an External Storage Bus from the
  Standard on can be set above or below it), then to the fastest and emptiest. Inside a datacenter section, the
  section's balancing mode decides ([Servers and racks](servers-and-racks.md)). The network never writes to the public
  part of a Personal Computer.

## Buses

Buses are **ports** of the network: thin parts mounted on the faces of a data cable (Access or Backbone; never High
compute, long distance or peripheral), one per face, facing the block next to it. What passes through them is the
network's Operations, logged. Every bus is a **named** device of the network (a unique name), reached by IQL
(`SET BUS 'name' ...`), by Σ# (`bus("name")`) and by the Automation Manager.

Its window, in its era's skin, has three tabs: what is set up (Configure), what it did and what it held and why
(Activity), and the IQL and Σ# lines that set it up the same way (Software). A value set by a program carries the
program's mark. A bus is turned on and off, and works all the time or only with a redstone signal.

- **Import Bus:** brings items from the inventory it faces into the network (INSERT), with an internal buffer it flushes
  in batches: when the batch fills, every 20 ticks, or when the item type changes. The batch size is the "max" set up
  (or the speed × 20). This cuts the index's updates a great deal on busy sources: a quarry at 3 items per tick gives
  about one flush every 21 ticks instead of one INSERT per item. If the network is full, the bus holds on and keeps
  gathering.
- **Export Bus:** sends items from the network to the inventory it faces (DELETE), with a filter, an amount to keep at
  the destination and a maximum.

When several buses compete for the network, priority decides, taking turns.

What each era can do (never faster than its cable carries):

| Era | Speed | What can be set up |
| --- | --- | --- |
| Vintage | 1 item per tick | nothing: one type at a time, no filter |
| Legacy | 8 | a filter (5 items, only-these or all-but), keep and max |
| Transition | 16 | a filter, and keep and max **per item** on the list |
| Standard | 32 | a filter, keep and max, **priority** and **conditions** (stock under N of an item or a #tag, time of day, after another bus finishes) |
| Advanced | 64 | the Standard's, plus filtering by **tag** and loose (fuzzy) matching |
| Exa | 128 | the Advanced's |

**External Storage Bus:** it moves nothing on its own: the network uses the inventory it faces (a vanilla chest, other
mods' machine inventories) as storage of its own, which shows in the index as if it were a server. It is **ten times**
slower than a server (10 times a hard disk's wait). The privacy slider doesn't apply: everything that goes through an
External Storage Bus is public. An item counts as 4 MB inside it. By era: the Vintage one shows everything; the Legacy
and Transition ones show what their filter lets through and choose the access (read and write, read only, write only);
the Standard one adds storage priority; the Advanced one, tags and loose matching.

There is no Message Bus and no Redstone Bus face: the Redstone Interface is a peripheral
([Peripherals](peripherals.md)), and messages come from programs.

## Chemicals, the third kind of data

A storage key has a kind: ITEM, one of the states of matter below, or CHEMICAL. A chemical (the gases and substances of
mods like Mekanism) is known by its registry id and weighs like a fluid, in mB (1,000 mB = one item). The bridge to the
mod that defines them (in J's Core) only exists when that mod is present; without it, nothing in the mod mentions
chemicals, not even the tooltips. Buses, disks, terminal and Operations treat every kind the same way. The terminal and
the desktop draw a fluid with its texture and a chemical with a colour swatch, with the amount in mB.

## Handing things over by hand

Putting things in and taking them out by hand follows **one rule** on **every** route (terminal and desktop, the network
tab and the local tab):

- a left click or a shift-click with a stack on the cursor stores the **item** as it is; a full bucket goes in as a
  bucket;
- a right click on the grid with a full container on the cursor hands over what it holds (one container per click) and
  gives it back empty to the cursor;
- a right click on a fluid or chemical input with an empty container fills it from there. A bucket only fills with a
  whole 1,000 mB; an item tank takes what fits.

Any new route for handing a stack to a computer follows this rule.

## Corruption

Corruption never happens in normal play. It only comes from exceptional events: a **network conflict** ([The
network](network.md)), a **thermal trip** (each disk of the machine that shut down has a 25% chance of having 5% of what
it holds corrupted, estimates, [Temperature](temperature.md)) and, with security, **viruses** and **hacking**
([Security](security.md)).

- A share of the stored items (10% in a conflict, an estimate, on both networks, once a conflict) becomes
  **corrupted**, marked inside the volume. The damage is a share of what the disk holds.
  Corrupted items leave the index and can't be requested; the Storage Insights and This PC show how much of each disk is
  corrupted. They don't vanish at once: they wait for the Defrag.
- It can also hit a disk's **system files**; a system missing files may not start
  ([Operating systems](operating-systems.md)).
- Heavy corruption (over 50%) damages the disk itself: **bad sectors**, a field of the volume that reduces its capacity
  by what goes over 50% (a disk 70% corrupted loses 20% of its capacity); over 90% the disk dies.
- The private part of a Personal Computer is never affected.

**The Defrag** is the classic defragmenter, a program every computer comes with: `DEFRAG` on MC-DOS and MC-NET, the Disk
Defragmenter on Frames (Optimize Drives on Frames 10 and 11), and `fsck` on Linux, FreeBSD and UNIX, which is what
repairs a disk on those systems. It runs on the computer and tries every corrupted item once a pass, with a chance by
disk kind (estimates):

- a hard disk recovers 95%;
- an SSD recovers while the damage is under 70% (a base chance of 70%, minus 10 points for every 10% more damage);
- an NVMe disk while it is under 50% (a base chance of 60%, minus 15 points for every 10%).

What isn't recovered is lost. Every pass also repairs a quarter of the bad sectors left. With luck, almost everything
comes back. A pass takes 3 game minutes on a hard disk, 1 on an SSD and 30 seconds on NVMe, with a progress bar in the
system's style (on Frames 95, the grid of coloured blocks); the machine keeps working, but that disk's wait doubles
while it runs. A system that won't start is fixed by taking the disk to a Dock Station on another computer and running
the Defrag there, or by installing it again.

On every system the Defrag shows corrupted items in yellow and bad sectors in black, on its map or its bars, and ends
a pass saying what it recovered and what was lost.

**Settings:** in `[item_loss]` ([Power](power.md)), the `corruption` key turns all corruption off, and
`network_conflict` only the corruption that comes from a conflict.

## Every state of matter

J's Core splits matter into its states: items, liquids, gases, plasmas, supercritical fluids, slurries and exotic
matter. The storage key follows: its kinds are ITEM, LIQUID, GAS, PLASMA, SUPERCRITICAL, SLURRY and EXOTIC, as J's
Core declares them, and every one weighs as fluids always have, 1,000 mB to an item. The code's key for liquids stays
FLUID, so saved worlds keep theirs; a player sees Liquid. CHEMICAL stays only
for what has no state in J's Core (Mekanism's infusion types and pigments); Mekanism's gases and slurries come in
through the bridge as GAS and SLURRY. Buses, disks, the terminal and Operations treat every kind the same way, and the
terminal shows each with its picture: a liquid's texture, a gas's or a plasma's colour swatch. The category filters
list them by state: Items, Liquids, Gases, Plasmas, Supercritical, Slurries and Exotic matter, with Chemicals for
Mekanism's.

## As databases

- **The network's storage as databases**: master and the player's databases, item tables, their files on the servers'
  disks and their weight in memory ([Databases](databases.md)).

## To build

- **Viruses and hacking**, the corruption security brings ([Security](security.md)).
