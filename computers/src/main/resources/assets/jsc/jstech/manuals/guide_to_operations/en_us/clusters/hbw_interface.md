---
section: clusters
order: 63
icon: jsc:hbw_interface
shows: [jsc:hbw_interface]
covers_family: jsc:hbw_interface
---
# HBW Interface

A supercomputer is not one block. It is every Supercomputer Rack tied together by a fabric cable, and you meet it at the HBW Interface, the one point where it meets the rest of the network through the backbone.

The Standard has one, the Advanced another that takes the OSFP cable, and the Exa another that takes the Photonic Link Cable.

The interface looks along the high compute cable from it, through up to 256 cable steps, and counts each Supercomputer Rack on that run. Racks on any other run do not count.

1. Join the supercomputer racks to the interface with high compute cable.
2. Join the interface to the network's backbone.

Every face of the interface takes both the backbone cable and the high compute cable, up to the cable of its own era, so use whichever faces suit your build. The run of high compute cable must be of one kind of cable: a run of another kind beside it is a run of its own, and its racks are not counted. A Supercomputer Rack counts when it touches the run, so it needs no cable of its own to the interface.

A rack counts only when it takes the cable of that run, which is the cable of its own era or an earlier one: the Supercomputer Rack of the Standard takes the InfiniBand Cable and the High Compute Cable, but not the OSFP Cable. Each rack must touch the run itself, because the fabric does not pass through one rack to the next.

The interface has no window of its own and needs no energy of its own. You watch your supercomputer, its slots and its nodes in the Cluster Manager ([](jsc:cluster_manager)).

```scene
{"blocks": [{"state": "jsc:hbw_interface", "x": 0, "y": 0, "z": 0}], "caption": "An HBW Interface. Drag it to turn it.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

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

## If something goes wrong

> [!PROBLEM] The supercomputer is not seen.
> Its racks are not all on the high compute cable that reaches the interface. Join every rack to that same high compute run.

> [!PROBLEM] A rack touches the run but is not counted.
> The rack is older than the cable: the Supercomputer Rack of the Standard does not take the OSFP Cable. Lay the run with a cable of the rack's era or an earlier one.

> [!SEE] jsc:data_cables, jsc:supercomputers
