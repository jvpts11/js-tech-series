---
section: racks
order: 55
shows: [jsc:server, jsc:compute_server]
---
# Server types

Each server is a chassis of its own kind. The chassis sets its height, its drive bays, and how many processors and expansion slots it has. When you pick a server, this table tells you what you get. Every server and server case is in the creative tabs of J's Computers, and in survival you make each one at the bench of its era, as the recipes below show.

Every era has three: a 1U server, a 2U Storage Server with the most drive bays and a 2U Compute Server with the most processors. A newer era's has more of what it is built for. A server still runs only as many processors as its board has sockets.

{{table}} shows the servers.

```table
source: jsc:servers
caption: Servers
heads: Server | Height | Drive bays | Processors | Expansion slots | Era
```

A server fits a rack of its own era or a newer one. A Vintage Server seats in a Standard Server Rack, but a Standard server never seats in a Vintage rack. Supercomputer Nodes go in a Supercomputer Rack, and the Advanced Supercomputer Node goes in an Advanced Supercomputer Rack.

A server's expansion slots take its cards, the storage cards among them: a RAID controller that joins its drives into one volume and a read cache that answers them faster ([](jsc:raid_arrays)).

Each rack unit has five front slots. A machine fills the slots of its rows in order with its drive bays, and the rest are blocked. When a slot is blocked, the screen says why, with one of two fixed messages.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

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

## If something goes wrong

> [!PROBLEM] A slot is blocked: "Blocked - no unit in this row cables these slots".
> Mount a unit in that row that cables those slots, or pick a chassis that fits the row.

> [!PROBLEM] A slot is blocked: "Blocked - the chassis does not cable this slot".
> Use a chassis with more drive bays.

> [!SEE] jsc:server_racks, jsc:rack_drive_bays
