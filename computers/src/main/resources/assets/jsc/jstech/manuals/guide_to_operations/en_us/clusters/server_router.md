---
section: clusters
order: 65
icon: jsc:server_router
shows: [jsc:server_router]
covers_family: jsc:server_router
---
# Server Router

The Server Router is how you organise a datacenter. It groups Server Racks into sections, one for each of its faces besides the uplink ([](jsc:datacenters)). Each era from the Legacy on has its own, and its faces take the data cables of its era and of every earlier one ([](jsc:data_cables)).

Place it facing you: its back, the face away from you, is the uplink. The router needs no energy of its own.

1. Join its uplink face to the network.
2. Join a section of racks to each of its other faces.
3. Open it to see each section and its rack count.

A Server Router manages a number of Server Racks in all, across sections, which its era sets: 4 in the Legacy, 8 in the Transition, 16 in the Standard and 32 in the Advanced. Its window shows its era in the corner and its rack count against that budget. Racks past it are counted as unmanaged, and the router shows its rack count in red.

```scene
{"blocks": [{"state": "jsc:server_router[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "A Server Router. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

{{table}} shows the Server Router's window.

Table: The Server Router's window

| Part | What it shows |
| --- | --- |
| NAME | The router's name. Click the field and type to rename it; a section's default name starts with it. |
| INPUT | The face of its uplink, or none while the router is on no network. |
| RACKS | The racks it manages, against its era's budget, in red when it goes over. |
| SECTIONS | Each section's face, its racks and servers, as 2R · 6S, and its balancing mode. |

Click a section's mode to move that section to the next mode ([](jsc:load_balancing)). With no section at all, the window says "No datacenter sections".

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

## If something goes wrong

> [!PROBLEM] The rack count shows in red.
> More racks sit on the router than its era manages. Move some to a second Server Router, which has its own budget, or use a router of a newer era.

> [!PROBLEM] INPUT reads none.
> The router is on no network. Join its back to your network with data cable.

> [!PROBLEM] The window says "No datacenter sections".
> No face but the back reaches a Server Rack, or each face's cable leads back to the Mainframe. Join your racks to another face ([](jsc:datacenters)).

> [!SEE] jsc:datacenters, jsc:load_balancing
