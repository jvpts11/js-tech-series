---
section: clusters
order: 61
icon: jsc:cluster_management_computer
shows: [jsc:cluster_management_computer]
covers_family: jsc:cluster_management_computers
---
# Cluster Management Computers

When you have one rack, you walk up to each server. When you have ten, you will not want to. The Cluster Management Computer installs systems and programs on the machines of your racks, and switches their bays on and off, all from one desk.

> [!DEFINE] Cluster
> A group of machines that one computer manages as one set.

```scene
{"balloons": [{"number": 1, "part": {"x": 18, "y": 0, "z": 18}, "text": "Cluster Management Computer", "detail": "It installs systems and programs on the machines of the racks, and switches their bays."}, {"number": 2, "part": {"x": 16, "y": 0, "z": 16}, "text": "Server Router", "detail": "The manager reaches each section of racks through it."}, {"number": 3, "part": {"x": 11, "y": 1, "z": 16}, "text": "A section of racks it manages"}, {"number": 4, "part": {"x": 21, "y": 1, "z": 16}, "text": "A section of racks it manages"}, {"number": 5, "part": {"x": 16, "y": 1, "z": 12}, "text": "A section of racks it manages"}, {"number": 6, "part": {"x": 16, "y": 0, "z": 18}, "text": "Your network's router"}], "blocks": [{"state": "jsc:server_router[facing=south]", "x": 16, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,3084,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 17}, {"state": "jsc:standard_router", "x": 16, "y": 0, "z": 18}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 16}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=west]", "x": 11, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 0, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=false,front=true,compute=false]", "x": 11, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=false,front=false,compute=false]", "x": 12, "y": 1, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 11, "y": 2, "z": 15}, {"state": "jsc:server_rack_part[facing=west,top=true,front=false,compute=false]", "x": 12, "y": 2, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 17, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,48,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 18, "y": 0, "z": 16}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 19, "y": 0, "z": 16}, {"data": "{Units:[B;1b,10b,0b,4b,0b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=east]", "x": 21, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 0, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=false,front=true,compute=false]", "x": 21, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=false,front=false,compute=false]", "x": 20, "y": 1, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 16}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 21, "y": 2, "z": 17}, {"state": "jsc:server_rack_part[facing=east,top=true,front=false,compute=false]", "x": 20, "y": 2, "z": 17}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,2060,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,1036,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 14}, {"data": "{Units:[B;1b,1b,1b,1b,1b,1b,12b,11b],DisplayEra:3,BayPowerOff:0,ServicePanelOff:0b}", "state": "jsc:server_rack[facing=north]", "x": 16, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 0, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 0, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 16, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 16, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=false,front=true,compute=false]", "x": 17, "y": 1, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=false,front=false,compute=false]", "x": 17, "y": 1, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 16, "y": 2, "z": 13}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 12}, {"state": "jsc:server_rack_part[facing=north,top=true,front=false,compute=false]", "x": 17, "y": 2, "z": 13}, {"x": 17, "y": 0, "z": 18, "state": "jscore:cable", "data": "{Wires:[{cable:\"jsc:cx4_cable\"}],Links:[I;0,12336,0,0,0,0,0,0,0]}"}, {"x": 18, "y": 0, "z": 18, "state": "jsc:cluster_management_computer[facing=east,optical=false]"}], "caption": "A Cluster Management Computer on the network a Server Router's datacenter hangs from: it manages the racks behind each of the router's faces. Drag it to look at each section.", "height": 130, "view": {"zoom": 1.35}}
```

Every era has its own, and from the Standard to the Exa it comes in a plain, a High Performance and an Aesthetic case. Build it as you would a Personal Computer ([](jsc:personal_computers)), and give it a Cluster Interface Card. Without one, it is an ordinary computer ([](jsc:expansion_cards)). With one, it is the manager of its cluster: each card reaches a different set of machines, and installs on a set number of them at once.

## What you need

- The computer itself, assembled, with a system on it. The Cluster Manager's window needs a system with a desktop, on Frames XP or newer. On any other system, the cluster command does the same work ([](jsc:cluster_command)).
- A Cluster Interface Card ({{table}}).
- A monitor, a keyboard and a mouse on it, as on any computer ([](jsc:turning_on)).
- A drive joined to it, and the installation discs of what you want to install ([](jsc:drives)).
- Clusters for it to find: Server Racks behind a Server Router ([](jsc:datacenters)), or a supercomputer ([](jsc:supercomputers)).

> [!DEFINE] Datacenter
> The Server Racks that one Server Router runs, grouped into sections behind its faces.

Table: Cluster Interface Cards

| Card | Era | Reaches | Nodes at once |
| --- | --- | --- | --- |
| Serial Console Card | Vintage | Server Racks | 1 |
| Management NIC | Legacy | Server Racks and Supercomputer Racks | 2 |
| Fabric Host Adapter | Standard | Every rack type | 4 |
| Fabric DPU | Advanced | Every rack type | 8 |

The card decides what the manager reaches, not the era of the computer. Every rack type means the AI Racks too ([](jsc:ai_racks)). One card is all the computer uses: a second Cluster Interface Card is refused with "The machine already has a cluster interface card".

## Its cables

Its data cable goes on its back. It takes the access line, which leads to a router, or the backbone directly, either up to the cable of its own era ([](jsc:data_cables)). The copper backbone goes straight in, but fibre joins it only while an Optical Network Card sits in one of its card slots. An Exa computer has that port on its board and needs no card.

Every face takes a Peripheral Cable of its era or an earlier one, for the drives that hold your install discs ([](jsc:peripheral_cables)). It draws energy and needs cooling as a Personal Computer does ([](jsc:cooling)).

The manager finds its clusters over your network: each supercomputer by its HBW Interface ([](jsc:hbw_interface)), and each section of a datacenter by its Server Router ([](jsc:server_router)). So your racks must stand behind a face of a Server Router, or on a supercomputer's fabric, on the same network as the computer. Racks joined straight to the backbone, with no Server Router between, form no section, and the manager does not list them.

## Running your cluster

1. Put a Cluster Interface Card in the computer, give it a system, and switch it on ([](jsc:installing)).
2. Join its back to your network, where it reaches your Server Routers and HBW Interfaces.
3. Link a drive to it with a Peripheral Cable, and put the system disc or the program disc in that drive ([](jsc:drives)).
4. Install the Cluster Manager program, which runs only on this computer ([](jsc:programs)), and open it ([](jsc:cluster_manager)). You can also type cluster at its prompt instead ([](jsc:cluster_command)).
5. Pick a cluster, and press SYSTEM ALL or PROGRAM ALL. Follow the job in the window, or type cluster status.

When a system is written, the node restarts into it. The job is over when every node of the list is done or skipped, and each one skipped says why.

ALL ON and ALL OFF switch every bay of the cluster at once. Each node also has its own bay, which reads "Bay off" when it is switched off.

## How long a job takes

A job installs on several nodes at once, as the card allows. A card that sits in an older slot than it was made for installs on fewer nodes at once, but never on fewer than one.

Each node takes its own install time: 280 ticks at 2 GHz, which is 14 seconds. A faster processor takes less time, but never under 60 ticks, which is 3 seconds, or over 1,200 ticks, which is 60 seconds.

## What the messages mean

{{table}} says what to do about each message, in the window or at the prompt.

Table: Messages of the Cluster Manager

| Message | What it means | Fix |
| --- | --- | --- |
| bay off | The node's bay is switched off. | Switch its bay on, or use ALL ON. |
| already installed | The node already has that system or program. | Nothing to do. |
| no system | A program needs a system on the node first. | Install a system on the node first ([](jsc:installing)). |
| too old for the program | The node's era is older than the program allows. | Use a node of a newer era. |
| does not meet the program's requirements | The node lacks what the program asks for. | Use a node that meets them. |
| that system installs by hand from its own shell | The manager cannot install this system. | Install it on that node by hand ([](jsc:installing)). |
| that disc carries nothing to install | The disc holds no system or program. | Put in a disc that holds one. |
| no system disc in a linked reader | No linked reader holds a system disc. | Put a system disc in a reader linked by cable. |
| no program disc in a linked reader | No linked reader holds a program disc. | Put a program disc in a reader linked by cable. |
| a job is already running | Only one job runs at a time. | Wait for it to finish, or cancel it. |
| this card does not reach that cluster | The card's reach stops short of that cluster. | Use a card from the table above that reaches it. |
| no cluster interface card | The computer has no card. | Put a Cluster Interface Card in the computer. |
| changed while writing | The node changed during the job. | Run the job again. |
| no nodes in that cluster | The cluster has no server or node in its racks. | Mount servers or nodes in its racks ([](jsc:server_racks)). |
| the system is built for another processor | The node's processor cannot run that system. | Use a system disc made for the node's processor ([](jsc:eras)). |
| missing rack | A node's rack, or the node in it, was gone when its turn came. | Put it back, and run the job again. |

## How to make it

The bench of each era assembles its own version ([](jsc:electronics_workbench)). Here is the recipe of each era, oldest first.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_cluster_management_computer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_cluster_management_computer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_cluster_management_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:cluster_management_computer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_cluster_management_computer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_cluster_management_computer
```

## If something goes wrong

> [!PROBLEM] The Cluster Manager reaches no machine.
> The computer has no Cluster Interface Card, or the card does not reach the machines. {{table:-2}} says what each card reaches.

> [!PROBLEM] The manager says "A Cluster Interface Card is required."
> Put a Cluster Interface Card in the computer.

> [!PROBLEM] The Cluster Manager lists none of your Server Racks.
> They stand behind no Server Router, or behind one on another network. Put a Server Router between your network and the racks, on the computer's own network ([](jsc:datacenters)).

> [!PROBLEM] The Cluster Manager will not install on the computer.
> It wants a system with a desktop, and on Frames, XP or newer. On the others, use the cluster command.

> [!PROBLEM] A second Cluster Interface Card will not go in.
> The computer already has one, and one is all it uses.

> [!SEE] jsc:expansion_cards, jsc:datacenters, jsc:cluster_manager, jsc:cluster_installs
