# Conveyors

How items move without J's Computers: belts, their parts, pneumatic tubes and bulk storage.

J's Industrial moves items **by pushing**: whoever has an item sends it somewhere. It never knows what is stored
elsewhere, never fetches an item on request and never crafts on its own. That is J's Computers' work: its network keeps
an index of everything stored, brings what is asked for and runs autocrafting ([Computers](computers.md)). With both
mods installed, each keeps its job.

## What exists today

- J's Core has the kits: conveyors of any kind, and a **pneumatic post** of stations with an address on a line of
  tubes, pushing by their routes, each capsule taking its trip's time and kept with the world on its way.
- J's Industrial's pneumatic post keeps its rules on it: capsule tubes of their own line, a capsule of up to 4 stacks
  a second from each station, about 20 blocks a second, routing by filter, and each capsule shot by compressed air,
  without which the stations stop.
- The belts, their parts, the stations and the tubes themselves, with their looks and recipes, are still to be built:
  items move today through vanilla hoppers and other mods' pipes.

## To build

### Belts

Belts move items in sight, one lane per belt. Each block draws energy, its motors' share.

| Belt | Tier | Flow | Draw per block | In real life |
| --- | --- | --- | --- | --- |
| Rubber Belt Conveyor | T1 | 1 item a tick | 100 W | Thomas Robins' rubber belt for mines, 1891 |
| Aluminium Belt Conveyor | T2 | 4 | 300 W | |
| Steel Cord Belt Conveyor | T3 | 16 | 800 W | the steel cord belts of the 1950s |
| Aramid Belt Conveyor | T4 | 64 | 2 kW | belts reinforced with aramid ([Chemistry](chemistry.md)) |

- When the way out is blocked, items **back up**, as on a real belt.
- Players and mobs standing on a belt are carried along.
- A belt is laid **piece by piece**, a block a piece, its surface at 6/16 of a block; a slope is a stair of four steps.
  The Rubber Belt Conveyor is black rubber with cleats, in graphite channels on feet. Each belt piece, and the
  elevator's head, has a small low-voltage power entry.
- A belt keeps its items as **compressed queues**, not as entities, so thousands of items on belts weigh nothing on the
  server's ticks.

### Parts

| Block | Tier | What it does |
| --- | --- | --- |
| Splitter | T1 | one belt into front, left and right, in turn |
| Merger | T1 | two belts into one |
| Pusher | T1 | pushes from the belt into the inventory beside it; the wrench turns its side |
| Puller | T1 | pulls from the inventory beside it onto the belt; the wrench turns its side |
| Bucket Elevator | T1 | lifts or lowers items straight, 1 to 16 blocks, by the way it is fed (at the foot it lifts, at the head it lowers), as the grain elevators of the 1880s; its buckets show in a window |
| Photoelectric Sensor | T2 | gives a redstone pulse for each item that passes: it counts and detects |
| Filter Splitter | T2 | turns aside one chosen item |
| RFID Sorter | T4 | sorts by tag instead of item by item |

### Pneumatic tubes

Belts carry a lot over a short way; **pneumatic tubes** carry less, far. Capsules are shot through tubes by compressed
air, as Paris' pneumatic post (1866) and the tubes of department stores and hospitals did.

- **Stations have an address.** The **Pneumatic Station** (T2) is a big block, one wide and two high, with no energy:
  items in on the left, out on the right, the tube on any face, the air on the back. Its address runs from 0001 to
  9999 (0000 is none), one station per address on a run (a second one shows a fault). A sending station takes items
  (from a Puller, a machine, a belt) and sends them in a **capsule** to a receiving station, which unloads into an
  inventory or onto a belt; a comparator reads its outlet. The **Capsule Tube** is a square clear tube with brass
  collars; its junctions are diverters.
- **Routing by filter**, pushing only: iron goes to station 3, coal to station 7, everything else to station 1. A
  station has eight routes, each by one of J's Core's filters (exact, fuzzy, tag, mod), and one for everything else;
  a route to 0000 keeps the capsule in. A capsule with nowhere to go returns to its sender.
- **Capsules are physical.** A capsule carries up to 4 stacks, a station sends one a second, and the trip takes time by
  distance, about 20 blocks a second.
- The air comes from the **Compressed Air Line** ([Machines](machines.md)), 100 mB a send, a station's port holding
  ten sends; without air, the stations wait.
- Capsule tubes are their own line of J's Core's cable block.
- With J's Computers installed, the network can tell a station to send a capsule, through the Industrial Controller
  Computer ([Computers](computers.md)). The asking, the index and the crafting stay J's Computers'.

### Bulk storage

For whoever plays without J's Computers:

- the **Silo** (T1, a multiblock of variable size) holds one item by the thousand, as grain and cement silos;
- the **Crate** (T1) holds 32 stacks of one item, with no screen: use it to put in or take out, and the items show
  inside.

Robot arms, guided vehicles and forklifts belong to J's Robotics and J's Transport.
