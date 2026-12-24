---
section: bus_windows
order: 130
---
# What a bus did

The ACTIVITY tab of a bus's window is the log of that one bus ([](jsc:bus_window)). Look here first when a bus does not do what you want. Each line is a move the bus made, or a time it held back, with the reason. The bus keeps the latest 16 lines, newest first, and shows 8 at a time, so you scroll to see the rest.

Each move is an Operation ([](jsc:what_operations_are)). The terminal and the Network Manager list the same log, so you can read these moves in the Network Manager ([](jsc:network_manager)).

A line shows the hour of the game's day, the item with its amount after an x, the reason under them, and a status on the right.

{{table}} shows each status:

Table: Status

| Status | What it means |
| --- | --- |
| `COMPLETED` | The whole move went through. |
| `COMPLETED_PARTIAL` | Part of the move went through. An Import Bus holds the rest and sends it again; what an Export Bus could not send stays in the network. |
| `WAITING` | The bus held back, because of its KEEP or because a condition did not hold. |
| `RESOURCE_LOCKED` | The bus could not go on: there was no room for the items, or the block is on land somebody else claimed. |

The reason says why, in one of these lines:

Table: Reason

| Reason | What it means |
| --- | --- |
| into the network | An Import Bus moved items into the network. |
| into the chest | An Export Bus moved items into the chest. |
| the chest keeps 16 | The KEEP of the bus is 16. An Export Bus has filled the chest up to it, or an Import Bus has taken all there is above it. |
| the network is full | An Import Bus found no room in the network. |
| the chest is full | An Export Bus found the chest full. |
| a condition holds it | A condition did not hold, so the bus waited. |
| it is on claimed land | The block the bus faces is on land claimed by somebody who does not let it in. |

A hold that repeats updates the time of the newest line, instead of adding a line. The items an Import Bus could not hand over are not lost: they wait in the bus until the network has room, and they drop beside the cable if you take the bus off.

## If something goes wrong

> [!PROBLEM] The log says "Nothing moved yet."
> The bus has not moved an item yet, and nothing it waits for is written down either. Check what the bus needs before it moves ([](jsc:buses)), and what its filter lets through ([](jsc:bus_filters_and_tags)).

> [!PROBLEM] The status says RESOURCE_LOCKED.
> The network or the chest has no room. Free space in the chest, or add storage to the network ([](jsc:storage)).

> [!PROBLEM] The reason says "a condition holds it".
> A condition did not hold. Read the conditions of the bus in CONFIGURE ([](jsc:bus_conditions)).

> [!PROBLEM] The reason says "it is on claimed land".
> The land belongs to another player or team. Ask them to let you use blocks there, or place the bus and the chest on the same land.

> [!SEE] jsc:bus_window, jsc:bus_conditions
