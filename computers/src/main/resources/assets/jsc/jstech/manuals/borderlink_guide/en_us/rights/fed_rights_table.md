---
section: fed_rights_parts
order: 605
---
# What a port lets through

Each port decides what the network at its far end may do here. You set the rights at this gateway, for the port the far network comes in by: so the network whose items they are always decides. A new port lets the far side see, and nothing more.

{{table}} shows the rights of a port.

Table: The rights of a port

| In the window | At the prompt | What the far network may do here |
| --- | --- | --- |
| See our items | `see` | Read what this network holds, without moving anything. |
| Take items | `take` | Take items out of this network's storage. |
| Send items | `send` | Send items into this network's storage. |
| Craft here | `craft` | Have items crafted here, which then stay here. |
| Fill its orders | `fill` | Fill its orders from this network's stock, for what they lack. |
| Craft for its orders | `craftfor` | Have things crafted here for its orders, for what no network holds. |
| Store its overflow | `store` | Keep its overflow here, what it has no room for. |
| Call our servers | `call` | Reach this network's servers from its programs: their websites, their remote desktops, the Cluster Manager's groups. |

Port on switches the whole port: a port off carries nothing.

Rights go one way. To let two networks take from each other, turn take on at both gateways. Give away what you would not mind losing: a network that may take may take everything, and a friend's network has other friends on it.

> [!SEE] jsc:fed_relay, jsc:fed_orders_across
