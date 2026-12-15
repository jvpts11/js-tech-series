---
section: racks
order: 61
icon: jsc:floor_server
shows: [jsc:floor_server]
covers: [jsc:sun_enterprise_450, jsc:floor_server_legacy, jsc:floor_server_transition, jsc:floor_server, jsc:floor_server_advanced, jsc:floor_server_exa, jsc:pakard_integrum_rx4640, jsc:pakard_integrum_rx3600]
---
# Floor Servers

A Floor Server is a real server that stands on the floor, with no rack: the way into servers for a small network or early in a game. It holds one server, which does everything a rack server does: it joins the network, runs the services ([](jsc:server_racks)) and keeps the network's items on the drives in its bays.

> [!DEFINE] Floor Server
> A server in a case of its own, lying on the floor: two blocks wide, one tall and two deep, its top cover off so its board, memory, supplies and cards are in view.

```scene
{"blocks": [{"state": "jsc:floor_server[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "The Floor Server of the Standard, its top cover off. Drag it to turn it.", "height": 110, "view": {"pitch": 30.0, "yaw": -35.0, "zoom": 1.0}}
```

## Placing it

A Floor Server is placed whole, like a rack: it needs its four blocks of room on the floor, the one you place and the one to its left as you face it, and the two behind them. Where something is in the way, nothing is placed and the blocks in the way are outlined.

Its data cable goes in at its back, any of the blocks behind: the access or the backbone cable of its era or an earlier one. Its energy comes in on any of its blocks, as a rack's does.

## The server inside

The server is the Floor Server's own: it comes with it, empty, and never leaves it. Use the Floor Server to open its window:

- its front's bays, where the drives go, as in a rack's front ([](jsc:rack_drive_bays)); a RAID controller in the server makes them one array ([](jsc:raid_arrays));
- PWR, its power switch;
- ASSEMBLY, which opens the server's assembly, where its board, processors, memory, cards and supply go. It opens only with the server switched off: switch it off first;
- the server's card: its state, the disk it boots from, its system, its network and its array.

Every Floor Server's server takes two processors, eight memory modules and two cards. The generic ones take the rack servers' boards; Sun's and Pakard's take only their maker's own.

Table: The Floor Servers

| Floor Server | Era | Board | Drive bays |
| --- | --- | --- | --- |
| Sun Enterprise 450 | Vintage | Sun Gigaplane | 6 |
| Legacy Floor Server | Legacy | a server board | 6 |
| Pakard Integrum rx4640 | Legacy | Pakard zx1 | 8 |
| Transition Floor Server | Transition | a server board | 8 |
| Pakard Integrum rx3600 | Transition | Pakard zx2 | 8 |
| Floor Server | Standard | a server board | 12 |
| Advanced Floor Server | Advanced | a server board | 24 |
| Exa Floor Server | Exa | a server board | 16 |

Broken, a Floor Server is given back whole, its server and the drives in its bays inside it; placed again, it is the same server, with its name and its place on the network.

Make one of its case: ten steel plates, four aluminium plates, five of the era's case fans, two of its etched boards, six copper wires, two aluminium sheets and its own bezel. The server's board and parts go in afterwards, at ASSEMBLY.

## If something goes wrong

> [!PROBLEM] ASSEMBLY does not open.
> The server is running. Switch it off with PWR, then press ASSEMBLY.

> [!PROBLEM] The Floor Server will not go down.
> It needs its four blocks of room: the outlined blocks are in the way.

> [!PROBLEM] A motherboard will not go in.
> Sun's Enterprise 450 takes only the Gigaplane, the Integrum rx4640 only the zx1 and the rx3600 only the zx2; the generic Floor Servers take the rack servers' boards of their era or an earlier one.

> [!SEE] jsc:server_racks, jsc:rack_drive_bays, jsc:raid_arrays
