---
section: racks
order: 55
shows: [jsc:server, jsc:compute_server]
---
# Server types

Each server is a chassis of its own kind. The chassis sets its height, its drive bays, and how many processors and expansion slots it has room for. The parts inside are yours to choose.

Every era has three, and you pick by what the server is for:

- The server, one rack unit tall, does a bit of everything: some disks, one or two processors. It is the one to start with.
- The Storage Server, two units tall, has the most drive bays of its era. Use it to hold items.
- The Compute Server, two units tall, takes the most processors of its era. Use it for heavy programs and services.

A newer era's has more of what it is built for. {{table}} shows them all, with the other makers' servers and the ones that go in racks of their own.

```table
source: jsc:servers
caption: Servers
heads: Server | Height | Drive bays | Processors | Expansion slots | Era
```

The table gives the most a chassis takes. The board you put in it has the last word: a server runs only as many processors as its board has sockets, and "no limit" means as many cards as the board has slots.

> [!DEFINE] Chassis
> The case of a server, which says how tall it is, what fits inside it, and which kind of rack takes it.

A server fits a rack of its own era or a newer one. A Vintage Server seats in a Standard Server Rack, but a Standard server never seats in a Vintage rack. Some go only in a rack of their own kind: the Supercomputer Nodes in a Supercomputer Rack of their era or a later one ([](jsc:supercomputers)), and the AI Servers in an AI Rack ([](jsc:ai_racks)). A Floor Server's server never leaves its Floor Server ([](jsc:floor_servers)).

A server's expansion slots take a graphics card and the storage cards: a RAID controller that joins its drives into one volume, and a read cache that answers them faster ([](jsc:raid_arrays)). A server needs no network card, since the rack brings it the network. A graphics card is only a must when the board has no picture of its own: an EEB board drives a monitor by itself, an EATX board does not.

Each rack unit has five front slots. A machine fills the slots of its rows in order with its drive bays, and the rest are blocked. Hold a disk over a blocked slot, and the screen says why.

## How to make it

You make a server in two steps at the bench of its era ([](jsc:electronics_workbench)): first its case, then the server out of the case, with fans and rails. Here is the server of each era, oldest first. The Storage Servers and the Compute Servers are made in the same way, each out of its own case.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_server
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_server
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_server
```

```recipes
type: jsc:standard_electronics
making: jsc:server
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_server
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_server
```

A server comes out empty. Put its parts in with it in your hand, as [Server racks and servers](jsc:server_racks) tells you.

## If something goes wrong

> [!PROBLEM] A slot is blocked: "Blocked - no unit in this row cables these slots".
> Mount a unit in that row that cables those slots, or pick a chassis that fits the row.

> [!PROBLEM] A slot is blocked: "Blocked - the chassis does not cable this slot".
> Use a chassis with more drive bays.

> [!PROBLEM] A second processor does not go in.
> The board has one socket, or the chassis has room for one. Use a board with more sockets of the server's own era, or a Compute Server.

> [!SEE] jsc:server_racks, jsc:rack_drive_bays, jsc:floor_servers
