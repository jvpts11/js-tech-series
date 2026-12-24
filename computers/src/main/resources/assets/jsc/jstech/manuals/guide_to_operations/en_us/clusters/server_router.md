---
section: clusters
order: 65
icon: jsc:server_router
shows: [jsc:server_router]
covers_family: jsc:server_router
---
# Server Router

The Server Router is how you organise a datacenter. It groups Server Racks into sections, one for each of its faces besides its input ([](jsc:datacenters)). Each section then works as one: new items are shared out among its servers, and the Cluster Manager installs on all of them at once.

Each era from the Legacy on has its own, and its faces take the data cables of its era and of every earlier one ([](jsc:data_cables)). It needs no energy.

```scene
{"blocks": [{"state": "jsc:server_router[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A Server Router. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

## Its faces

Placed, its input face turns toward you: that is where the network comes in, and it carries the green IN tag. Each of its five other faces is one datacenter section's, tagged in blue ({{table}}). Every face carries the series' data port, its lamps pointing in on the input and out on the sections.

Table: The faces, as you stand before the input

| Tag | Face |
| --- | --- |
| IN | The front, toward you: the network. |
| DC1 | On your left |
| DC2 | The back |
| DC3 | On your right |
| DC4 | The top |
| DC5 | The bottom |

A cable on the IN face never makes a section, and a section is never joined to the network through its DC face.

## Setting it up

1. Place it with its front toward the cable your network comes from, and join its IN face to the network, on the Mainframe's backbone or through a router.
2. Lay a backbone cable from a DC face past the backs of the racks you want in that section. Each rack's back has to touch the cable. From the Standard on, a fibre cable also needs a Fibre Optic Interface in each rack ([](jsc:rack_equipment)).
3. Use another DC face for each other section.
4. Open the router. Under SECTIONS it lists each one by its tag, with its racks and its servers.

## Its window

{{table}} shows the Server Router's window. Its era is written in the corner.

Table: The Server Router's window

| Part | What it shows |
| --- | --- |
| NAME | The router's name. Click the field and type to rename it; a section's default name starts with it. |
| INPUT | The way its IN face looks, or none while the router is on no network. |
| RACKS | The racks it manages, against its era's budget, in red when it goes over. |
| SECTIONS | Each section by its face's tag, DC1 to DC5, its racks and servers, as 2R · 6S, and its balancing mode. |

Click a section's mode to move that section to the next mode ([](jsc:load_balancing)). With no section at all, the window says "No datacenter sections".

A Server Router manages a number of Server Racks in all, across sections, which its era sets ({{table}}). It takes the nearest ones first. Racks past the budget are in no section and count as unmanaged, and the router shows its rack count in red. They still keep items, as racks with no router do.

Table: The racks each router manages

| Server Router of the | Racks, in all its sections |
| --- | --- |
| Legacy | 4 |
| Transition | 8 |
| Standard | 16 |
| Advanced | 32 |
| Exa | 64 |

The Cluster Manager runs each section as one machine, as far as its card reaches ([](jsc:cluster_management_computers)).

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_server_router
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_server_router
```

```recipes
type: jsc:standard_electronics
making: jsc:server_router
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_server_router
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_server_router
```

## If something goes wrong

> [!PROBLEM] The rack count shows in red.
> More racks sit on the router than its era manages. Move some to a second Server Router, which has its own budget, or use a router of a newer era.

> [!PROBLEM] INPUT reads none.
> The router is on no network. Join its IN face to your network with data cable.

> [!PROBLEM] The window says "No datacenter sections".
> No DC face reaches a Server Rack, or each DC face's cable leads back to the Mainframe. Join your racks to another face ([](jsc:datacenters)).

> [!PROBLEM] The racks are on the face where the network comes in.
> The router was placed the other way round. Break it and place it again, standing on the side of the network's cable.

> [!SEE] jsc:datacenters, jsc:load_balancing, jsc:cluster_manager
