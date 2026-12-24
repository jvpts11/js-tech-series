---
section: clusters
order: 63
icon: jsc:hbw_interface
shows: [jsc:hbw_interface]
covers_family: jsc:hbw_interface
---
# HBW Interface

The HBW Interface is the door of a supercomputer. The racks of a supercomputer talk among themselves over a fabric cable of their own, and this block joins that fabric to your network's backbone. Without it, the racks are on no network and the network knows nothing of them ([](jsc:supercomputers)).

It comes in three eras, and each takes the cables of its own era and of the earlier ones ({{table}}).

Table: The newest cables each interface takes

| Interface | Fabric, to the racks | Backbone, to the network |
| --- | --- | --- |
| HBW Interface, Standard | High Compute Cable | Fibre Optic Cable |
| Advanced HBW Interface | OSFP Cable | OM5 Fibre Cable |
| Exa HBW Interface | Photonic Link Cable | CPO Fibre Cable |

```scene
{"blocks": [{"state": "jsc:hbw_interface", "x": 0, "y": 0, "z": 0}], "caption": "An HBW Interface. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

## Joining it

Every face of the interface takes both the backbone cable and the high compute cable, so use whichever faces suit your build. It needs no energy.

1. Place the interface between your network and the racks.
2. Join it to the backbone: a backbone cable straight to the Mainframe, or to a router that is on the network ([](jsc:data_cables)). The 10GBASE-CX4 Cable of the Transition is the easiest, since it fits all three interfaces, turns corners and needs no fibre card.
3. Lay high compute cable from the interface to the back of the first rack, and on past the back of each of the others.
4. Look at a node in its rack's window. When it no longer complains of its cable or of its interface, the join is good.

The interface has no window of its own. You watch your supercomputer, its slots and its nodes in the Cluster Manager ([](jsc:cluster_manager)), where it is called SC-1, SC-2 and so on until you give it a name.

## Which racks it counts

The interface follows the high compute cable from it, through up to 256 blocks of cable, and counts each Supercomputer Rack that touches that run at its back. Racks on any other run do not count.

The run has to be of one kind of cable. A run of another kind beside it is a run of its own, and its racks are not counted. A rack counts only when it takes the cable of the run, which is the cable of its own era or an earlier one: the Supercomputer Rack of the Standard takes the InfiniBand Cable and the High Compute Cable, but not the OSFP Cable. And each rack must touch the run itself, because the fabric does not pass through one rack to the next.

A rack belongs to one interface. A second interface on the same run adds nothing while the first one runs the racks. For a second supercomputer, lay a run of its own to racks of its own.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first, and then the recipes of the high compute cables.

```recipes
type: jsc:standard_electronics
making: jsc:hbw_interface
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_hbw_interface
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_hbw_interface
```

```recipes
type: jsc:transition_electronics
making: jsc:infiniband_cable
```

```recipes
type: jsc:standard_electronics
making: jsc:hpc_cable
```

```recipes
type: jsc:advanced_electronics
making: jsc:osfp_cable
```

```recipes
type: jsc:exa_electronics
making: jsc:photonic_link_cable
```

## If something goes wrong

> [!PROBLEM] The supercomputer is not seen.
> Its racks are not all on the high compute cable that reaches the interface. Join every rack to that same high compute run.

> [!PROBLEM] The nodes say that their HBW Interface is on no network.
> The backbone does not reach the interface. Follow it from the Mainframe, or from the router, to any face of the interface, and see that no cable on the way is of a later era than the interface.

> [!PROBLEM] A rack touches the run but is not counted.
> The rack is older than the cable: the Supercomputer Rack of the Standard does not take the OSFP Cable. Lay the run with a cable of the rack's era or an earlier one.

> [!PROBLEM] The network's log says "Another HBW Interface on the same racks runs their nodes: this one adds nothing".
> Two interfaces are on one run of high compute cable. Take one of them out, or give it a run and racks of its own.

> [!SEE] jsc:data_cables, jsc:supercomputers
