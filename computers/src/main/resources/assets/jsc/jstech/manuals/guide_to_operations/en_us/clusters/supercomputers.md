---
section: clusters
order: 62
shows: [jsc:supercomputer_rack, jsc:supercomputer_node]
---
# Supercomputers

A supercomputer is many computers that work as one. Its computers are Supercomputer Nodes, which sit in Supercomputer Racks. A fabric cable ties every rack to one HBW Interface, the one point where the whole machine meets your network ([](jsc:hbw_interface)).

It does two things for you. With an Integra Phi in its nodes, it puts every Crafting Computer of your network to work on the same craft, and can give parts of a big one to the networks yours is federated with ([](jsc:autocrafting)). And it works through the heavy jobs: weather forecasts, survey images, big queries and LINPACK ([](jsc:slurry)).

The racks, the nodes and the interfaces come in the Standard, the Advanced and the Exa. The fabric cables are the InfiniBand Cable (Transition), the High Compute Cable (Standard), the OSFP Cable (Advanced) and the Photonic Link Cable (Exa).

```scene
{"balloons": [{"detail": "A full computer of two rack units, with its own co-processor.", "number": 1, "part": {"box": [6, 4, 13, 16, 14, 16], "x": 13, "y": 2, "z": 16}, "text": "Supercomputer Node"}, {"number": 2, "part": {"x": 14, "y": 1, "z": 16}, "text": "Supercomputer Rack"}, {"detail": "It ties every rack of the supercomputer to the interface.", "number": 3, "part": {"x": 12, "y": 2, "z": 14}, "text": "High Compute Cable"}, {"detail": "The one point where the supercomputer meets the network.", "number": 4, "part": {"x": 16, "y": 0, "z": 14}, "text": "HBW Interface"}, {"number": 5, "part": {"x": 17, "y": 0, "z": 14}, "text": "Backbone cable"}, {"number": 6, "part": {"x": 18, "y": 0, "z": 14}, "text": "A router of the network"}], "blocks": [{"data": "{Units:[B;6b,0b,6b,0b,6b,0b,6b,0b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:1b}", "state": "jsc:supercomputer_rack[facing=south]", "x": 14, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 14, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 13, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 13, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 14, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 14, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 13, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 13, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 14, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 14, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 13, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 13, "y": 2, "z": 15}, {"data": "{Units:[B;6b,0b,6b,0b,6b,0b,6b,0b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:1b}", "state": "jsc:supercomputer_rack[facing=south]", "x": 11, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 11, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 10, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 10, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 11, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 11, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=false,front=true,compute=true]", "x": 10, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=false,front=false,compute=true]", "x": 10, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 11, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 11, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 10, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=south,top=true,front=false,compute=true]", "x": 10, "y": 2, "z": 15}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,2088,0,0,0,0]}", "state": "jscore:cable", "x": 10, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,2104,0,0,0,0]}", "state": "jscore:cable", "x": 11, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,48,0,0,0,0]}", "state": "jscore:cable", "x": 12, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,2104,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,2104,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,17,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 2, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,3,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 1, "z": 14}, {"data": "{Wires:[{cable:\"jsc:hpc_cable\"}],Links:[I;0,0,0,0,8226,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 14}, {"state": "jsc:hbw_interface", "x": 16, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,12336,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 17, "y": 0, "z": 14}, {"state": "jsc:standard_router", "x": 18, "y": 0, "z": 14}], "caption": "A supercomputer: two Supercomputer Racks of nodes, joined by High Compute Cable to the HBW Interface, which meets the network. Drag it to see the cables behind the racks.", "height": 130, "view": {"zoom": 1.35}}
```

## What you need

One rack with one node is a supercomputer already ({{table}}).

Table: The parts of the smallest supercomputer

| Part | What it is for |
| --- | --- |
| A network with its Mainframe running | What the supercomputer joins ([](jsc:first_network)). |
| HBW Interface | The one point where the supercomputer meets the network. It needs no energy. |
| Backbone cable | Joins the interface to your network, straight to the Mainframe or through a router. |
| Supercomputer Rack | Holds up to four nodes, and shares with them its energy and its cooling. |
| High compute cable | The fabric: it ties every rack of the supercomputer to the interface. |
| Supercomputer Node | A full computer of two rack units. It runs a system, programs and the supercomputer's jobs. |
| Integra Phi | The co-processor in the node, which gives the network parallel crafts. A node without one still works the jobs. |
| Monitor and a drive, such as the Dock Station | The monitor shows the node, and the drive reads the medium you install its system from. Both stand right against the rack. |
| KVM Switch | Only for a rack with two nodes or more: it picks the one the monitor shows ([](jsc:kvm_switch)). |
| CDU and Dry Cooler | Only once the rack makes more heat than its air takes away ([](jsc:liquid_cooling)). |

A node is built out of the same parts as a server ([](jsc:assembly_screen)). {{table}} gives a build that works in each of two eras.

Table: A node that works

| Part | Supercomputer Node, Standard | Advanced Supercomputer Node |
| --- | --- | --- |
| Board | MF EEB-S Server Board (2x LGA 2011) | MF EEB-A Server Board (2x SP3) |
| Processor, one or two | Integra Servo 2620 | Velocion Epic 7251 |
| Memory | Stratix Layer DDR3-8192 | Stratix Layer DDR4-16384 |
| Power supply | MF PowerGold 650G | MF PowerPlat 1200P |
| Co-processor | Integra Phi 5100 | Integra Phi 9000 |

An EEB board shows a picture on a monitor by itself. An EATX board needs a graphics card for that, in a slot beside the Phi.

> [!CAUTION] A board you made at a bench has no firmware on it, and a node built on one only turns its fans. Put it through a Preinstaller first ([](jsc:computer_making_machines)). A board you find or buy has its firmware already.

## Building it, step by step

1. Place the HBW Interface, and join it to the Mainframe with backbone cable. Any backbone cable up to the era of both will do. The 10GBASE-CX4 Cable of the Transition is the easiest: it fits every interface, and as it is copper it needs no fibre card in the Mainframe.
2. Place the Supercomputer Rack, with room behind it, and lay high compute cable from the interface to the rack's back. The High Compute Cable fits the racks and the interfaces of all three eras.
3. Bring energy to the rack, with a cable on any face of any of its blocks ([](jsc:power_supplies)).
4. Build the node: hold it and right-click the air, and its Server Assembly opens. Put its parts in, the Phi in one of the expansion slots.
5. Mount the node: hold it and click the front of the rack. Then open the rack with an empty hand, put a disk in one of the node's bays, and see that its PWR button is on.
6. Stand a monitor right against the rack, on any side, and beside it a drive that reads the system's medium, such as the Dock Station ([](jsc:drives)). The rack takes no Peripheral Cable, so both have to touch it. Put the install medium in the drive, sit down at the monitor and install the system ([](jsc:installing)).
7. Check it: type "ping" and the Mainframe's hostname at the node's prompt. It answers.
8. Cool the rack with water once it holds more than its air can take, as [Liquid cooling](jsc:liquid_cooling) tells you from the first block to the last.

You have done it right when you point at the node in the rack's window and it complains of nothing. {{table}} lists what it says otherwise.

Table: What a node says in the rack's window

| It says | What to do |
| --- | --- |
| Incomplete - needs a board + PSU | Take the node out and finish its build. |
| Bay off: press PWR to switch it on | Press its PWR button. |
| Its high compute cable reaches no HBW Interface, so it is on no network | Bring the fabric from the rack's back to the interface, all of one kind of cable. |
| Its HBW Interface is on no network: join the interface to the backbone | Bring the backbone from the interface to the Mainframe or a router. |
| No system: install one on its disk | Install a system on it. Until then it works no job. |
| Installing: a system is being written to its disk | Wait. |
| No Phi: with no co-processor it adds no crafts | Nothing, for jobs alone. For crafts, put a Phi in it. |
| Phi low: its co-processor is rated for fewer slots than its place, so it adds no crafts | Use a bigger Phi, or move the node higher in its rack, or to a rack nearer the interface. |
| Inert: past the sixth node, so it adds no crafts | Nothing: it still works the jobs. |

## Growing it

A Supercomputer Rack is the same cabinet as a Server Rack, two blocks wide, three tall and two deep, and you place it and mount its nodes the same way ([](jsc:server_racks)). It takes nodes of its own era or an earlier one, never a server. A node takes 2 of the rack's 8 units, so four nodes fill it.

The rack takes the KVM Switch, the Rack UPS, the Cooling Unit and the other units too, but not beside four nodes. With one monitor, mount three nodes and a KVM Switch. For four nodes a rack, install their systems from a Cluster Management Computer, which writes them all from one desk ([](jsc:cluster_management_computers)).

To add a rack, lay the same run of high compute cable past its back. One run that touches every rack at its back ties them all, and nothing else does: the fabric does not go through a rack to the next. The rack's back takes the fabric cable of its era or an earlier one, and no data cable at all.

A Supercomputer Node has room for two expansion cards, its Phi and a graphics card. The Advanced and the Exa node have room for four, a Phi and three graphics cards. A node takes one Phi only.

## A node is a computer of your network

Once its fabric reaches an HBW Interface that is on a network, each node is a computer of that network, as a server in a Server Rack is. You do nothing else for it.

- It has an address and a hostname of its own ([](jsc:addresses)).
- You reach it by name with ssh and Remote Control, and it shares its folders ([](jsc:remote_access)).
- The network tools find it, its programs reach the network, and what happens on it goes to the network's log.
- The Network Manager lists it with the hardware, and its Map draws it under its supercomputer ([](jsc:network_manager)).

What a node does not do:

- It keeps no items. Its disks are its own, not room in the network's storage.
- It takes no Operations from the Mainframe. It adds the parallel crafts of its Phi, and works the jobs you send it ([](jsc:slurry)).
- It belongs to no section of a Server Router.

A node leaves the network when its fabric is cut, when its bay is switched off, or when its interface loses the network. Joined again, it has the address it had.

## The crafts of its nodes

Without a supercomputer, each Crafting Computer takes one whole craft at a time, and only one that holds the recipe. With one, a craft asks it for slots, and every Crafting Computer that is on works at it, one for each slot. The recipe needs to be in only one of them. Each takes a different step of the craft, so the parts of a big thing are made at the same time, and one that runs out of work helps the others, driving machines included. The craft's details in the Network window say which computer is on which step.

It also shares a big craft with other networks. When yours is federated with networks that craft for its orders ([](jsc:wan_gateways)), the supercomputer sends them the parts that weigh the most, or a share of one, as much as they can make from their own storage. What they make comes back over the line while yours makes the rest. Each part sent takes a slot, beside the ones of your own Crafting Computers, so a supercomputer with few slots keeps everything at home. A small craft stays home too, as sending it would take longer. And if a network stops halfway, yours makes what was missing. The slots come from the Phis in the nodes. A node adds its slots only when its Phi fits its place, it is assembled, and its bay is on.

> [!DEFINE] Co-processor
> A card that adds extra processing to a node, such as the Integra Phi series.

{{table}} shows the Integra Phi co-processors.

Table: Integra Phi co-processors

| Co-processor | Slots it fits | Cores | Power draw |
| --- | --- | --- | --- |
| Integra Phi 5100 | 1 to 2 | 60 cores at 1.05 GHz | 225 W |
| Integra Phi 7120 | 1 to 3 | 61 cores at 1.24 GHz | 250 W |
| Integra Phi 7290 | 1 to 4 | 72 cores at 1.5 GHz | 270 W |
| Integra Phi 9000 | 1 to 6 | 96 cores at 1.8 GHz | 300 W |

A Phi's tooltip gives its slots as "Supercomputer slots 1-2" for the Integra Phi 5100. The nodes are counted across the racks on the run, from the top down in each, and the first six are the rated slots, numbered 1 to 6. The interface takes the racks in the order it finds them along the cable, the nearest first.

Slot 1 gives 8 crafts at a time, slot 2 gives 16 crafts, and each one after it twice as many, up to 256 in slot 6. Together the six slots give 504 crafts at a time, and slots 5 and 6 take only the Integra Phi 9000. A supercomputer has no more than six, so for more crafts you build a second one, with its own HBW Interface. While a job holds a node, the node's slot gives no crafts.

The CLUSTER MAP of the Cluster Manager shows each slot and its state ([](jsc:cluster_manager)).

Table: What a slot shows

| Slot shows | What it means |
| --- | --- |
| NO PHI CARD | The node holds no Phi. |
| RATING LOW | The Phi is rated only for the slots before this one. |
| BAY OFF | The node's bay is switched off, or the node is not a whole computer yet. |
| IN A JOB | A Slurry job holds the node: the slot gives its crafts again when the job is over ([](jsc:slurry)). |
| NO NODE | No node sits in that slot. |

There the supercomputer is ONLINE when its interface is on a network and at least one slot gives crafts. A supercomputer without a single Phi reads OFFLINE, and works its jobs all the same.

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first: the rack, then its node, then the co-processor.

```recipes
type: jsc:standard_electronics
making: jsc:supercomputer_rack
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_supercomputer_rack
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_supercomputer_rack
```

```recipes
type: jsc:standard_electronics
making: jsc:supercomputer_node
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_supercomputer_node
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_supercomputer_node
```

```recipes
type: jsc:standard_electronics
making: jsc:phi_5100
```

## If something goes wrong

> [!PROBLEM] The node says it is on no network.
> Point at the node in its rack's window: it tells you what is missing. "Its high compute cable reaches no HBW Interface" means that the run from the rack's back does not end at an interface, or that it is made of two kinds of cable. "Its HBW Interface is on no network" means that the backbone does not join the interface to the Mainframe.

> [!PROBLEM] The cable of my monitor or my drive does not join the rack.
> A Supercomputer Rack takes no Peripheral Cable. Stand the monitor and the drive right against the rack.

> [!PROBLEM] The monitor says that the rack holds several computers.
> Mount a KVM Switch in the rack, in a free unit, and pick the node on its bar ([](jsc:kvm_switch)).

> [!PROBLEM] The node is on, but the monitor says that its motherboard has no firmware.
> The board came blank from a bench. Put it, or the whole node, through a Preinstaller ([](jsc:computer_making_machines)). It can also write a system on a loose disk, for the node's bay.

> [!PROBLEM] A bay does not switch on.
> The rack has no energy for the node, or it is still too hot from a trip. Bring energy to any of its blocks, or wait until it has cooled ([](jsc:rack_cooling_and_heat)).

> [!PROBLEM] The nodes slow down when they work.
> The rack is hotter than its air takes away. Bring it water ([](jsc:liquid_cooling)).

> [!PROBLEM] The supercomputer is not ONLINE.
> Check the slots: at least one needs a node with a Phi that fits, assembled, and with its bay on.

> [!PROBLEM] A slot says RATING LOW.
> Use a Phi whose rated slots reach that far.

> [!PROBLEM] A node past six adds nothing.
> Only the first six nodes count for the crafts, in rack order from the top. Put the ones you want first. The others still work the jobs.

> [!PROBLEM] A Supercomputer Rack will not join the backbone.
> It takes only the high compute cable. Join it to an HBW Interface with that cable, and the interface to the backbone ([](jsc:hbw_interface)).

> [!SEE] jsc:server_racks, jsc:hbw_interface, jsc:liquid_cooling, jsc:slurry, jsc:cluster_manager
