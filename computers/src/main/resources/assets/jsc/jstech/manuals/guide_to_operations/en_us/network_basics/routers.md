---
section: network_basics
order: 99
icon: jsc:standard_router
shows: [jsc:standard_router, jsc:optical_router, jsc:standard_repeater, jsc:standard_hub]
covers_family: jsc:routers
---
# Routers and repeaters

A router is where the lines of a network meet. Each era has its own, and a router joins its era's access line to its backbone: your small computers on one side, the Mainframe and the racks on the other. It takes the cables of its own era and of every earlier one, on any of its six faces, and all of them become one network. A router extends a network; it never splits one. When your network must reach further, you add a router.

A repeater does one thing: it renews the range of a cable, so that a long run goes on. {{table}} says which block to use when.

Table: Which block for which job

| You want to | Use |
| --- | --- |
| Join small computers to the backbone | A router of their era, or of a newer one |
| Go on past the range of a cable | A repeater, or a router |
| Turn or branch the backbone's fibre | An optical router |
| Join an old cable to a newer one of the same line | A router or a repeater of the newer era |
| Give one computer more ports for its devices | A hub |

## Routers

Table: The routers

| Router | Era | What it takes |
| --- | --- | --- |
| Vintage Router | Vintage | The Vintage cables |
| Personal Router | Legacy | The Legacy cables, and the Vintage ones |
| Transition Router | Transition | The Transition cables, and the older ones |
| Standard Router | Standard | The Standard cables, and the older ones |
| Advanced Router | Advanced | The Advanced cables, and the older ones |
| Exa Router | Exa | The Exa cables, and the older ones |
| Optical Router | Standard | The backbone's fibre only |
| Advanced Optical Router | Advanced | The backbone's fibre only |
| Exa Optical Router | Exa | The backbone's fibre only |

Eras matter here. A port takes its own era's cable and every older one, never a newer one. Two eras of one line that touch do not join: they meet at a router of the newer era. So an old machine on a new network needs a router between them.

From the Standard on, the backbone's fibre runs only straight. An optical router takes only the backbone's fibre, from the Standard's era up to its own, and it is the block that turns and branches fibre.

## Repeaters

Every era has a repeater. Lay it in a run of cable, and the cable after it starts counting its range again, so the run can go on past its first range. A repeater takes every line of its era and of every earlier one, except the long distance line. It carries each line on its own and never joins one line to another; that is a router's work. Two eras of one line also meet at a repeater of the newer era, which carries the line on from the older cable to the newer one.

## Placing them

Routers and repeaters need no energy and have no screen. Place one like any block, then lay your cables against its faces: each of its six faces takes them ([](jsc:data_cables)).

```scene
{"balloons": [{"detail": "It joins the access line to the backbone.", "number": 1, "part": {"x": 0, "y": 0, "z": 0}, "text": "The Standard Router"}, {"detail": "It carries the backbone far, but only straight.", "number": 2, "part": {"x": 1, "y": 0, "z": 0}, "text": "The Fibre Optic Cable"}, {"detail": "Lay it in a long run to renew the range of the cable.", "number": 3, "part": {"x": 3, "y": 0, "z": 0}, "text": "The Standard Repeater"}, {"detail": "Turn and branch the fibre here.", "number": 4, "part": {"x": 6, "y": 0, "z": 0}, "text": "The Optical Router"}, {"detail": "The access cables of the far computers join it.", "number": 5, "part": {"x": 6, "y": 0, "z": 3}, "text": "The router at the far end"}], "blocks": [{"state": "jsc:standard_router", "x": 0, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 1, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 0}, {"state": "jsc:standard_repeater", "x": 3, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 5, "y": 0, "z": 0}, {"state": "jsc:optical_router", "x": 6, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,1036,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 6, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,2060,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 6, "y": 0, "z": 2}, {"state": "jsc:standard_router", "x": 6, "y": 0, "z": 3}], "caption": "Routers, a repeater and optical fibre carrying a network far. The fibre runs straight, so the Optical Router turns it. Drag it to see it from the other side.", "height": 120, "view": {"zoom": 1.35}}
```

## Hubs

Hubs are not data blocks. A hub belongs to the peripheral line: it takes one of its computer's device ports and offers ports of its own, so one computer can reach more devices. A hub does not carry the network ([](jsc:peripheral_cables)).

Table: The hubs

| Hub | Ports it offers |
| --- | --- |
| Vintage Hub | 2 ports |
| Legacy Hub | 4 ports |
| Transition Hub | 4 ports |
| Standard Hub | 7 ports |
| Advanced Hub | 7 ports |
| Exa Hub | 10 ports |

The Server Router is a different block, with its own page ([](jsc:server_router)).

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era's router, oldest first; the repeaters, the hubs and the optical routers are made at the same benches.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_router
```

```recipes
type: jsc:legacy_electronics
making: jsc:personal_router
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_router
```

```recipes
type: jsc:standard_electronics
making: jsc:standard_router
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_router
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_router
```

## If something goes wrong

> [!PROBLEM] An older machine will not join a newer network.
> Put a router of the newer era between them.

> [!PROBLEM] The far end is still off the network.
> A run on one side of the repeater is still longer than its range. Add a repeater inside it.

> [!PROBLEM] A cable does not join the router it touches.
> The cable is of a newer era than the router, or it is of a line a router does not take: routers take the access line and the backbone, and an optical router the backbone's fibre alone. Use a router of the cable's era.

> [!PROBLEM] The small computers do not reach the Mainframe through a repeater.
> A repeater keeps the access line and the backbone apart. Put a router where they meet.
