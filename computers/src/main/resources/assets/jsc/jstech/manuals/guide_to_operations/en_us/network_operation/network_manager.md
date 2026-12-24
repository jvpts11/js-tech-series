---
section: network_operation
order: 104
icon: jsc:monitor
---
# The Network Manager

The Network Manager is the control room of the network: it shows every machine on it, what the network is doing, and what went wrong. It is a desktop program, and only the Mainframe runs it: you open it on the Mainframe, and no other computer can.

You do not install it. It comes with Frames from XP on, with the desktops of Linux (KDE Plasma, GNOME and Cinnamon), with CDE, and with Quince OS X and the systems after it. MC-NET and the other systems with no desktop do not have it. Give the Mainframe one of those that do, and click the Network Manager's icon on the monitor joined to the Mainframe's graphics card ([](jsc:monitors)).

Over the tabs stands the network's line: its name, its id, and how many nodes it has. Rename... gives the network a name, which the Network Interactor, BorderLink and the Wi-Fi go by; typing net name "a name" at the Mainframe's prompt does the same ([](jsc:network_identity)).

{{table}} shows the nine tabs. When the window is too narrow for all of them, the arrows at the end of the strip bring the others in.

Table: The nine tabs

| Tab | What it shows |
| --- | --- |
| Devices | Every node the network knows, with its type, its link, whether it is online or offline, and how long it has been up. |
| Addressing | The addresses and hostnames of the computers ([](jsc:addresses)), the names and domains ([](jsc:names_and_domains)), the ports open to other networks ([](jsc:ports_and_forwarding)) and the certificates ([](jsc:web_and_certificates)). |
| Processes | The Operations in flight, one line each. A click opens one: its stages, its priority, which you can change, and the buttons Close and Cancel. |
| Hardware | The orchestration capacity, the parallel queues, the RAM buffer and the network storage; how many computers of each kind there are, the nodes of your supercomputers among them; and the links, with the slowest one in use. |
| Map | The network drawn: its machines as icons in rings for their state, the cables by family with their traffic, as a Hierarchy or a Floor plan. |
| Log | Two views along its top. Operations: the Operations logged, filtered by kind, by who asked and by period. Events: what happened to every machine on the network, newest first. |
| Stats | How many Operations of each kind settled in the last hour, day or 7 days, how long they waited and ran, the day's peak, and the capacity used. |
| Services | The engines and services of the Mainframe, and the steps to replace an engine ([](jsc:mainframe_services)). |
| Wireless | The network's Wi-Fi, its name, its password and whether it asks for it, and every access point of the network ([](jsc:wireless)). |

```drawing jsc:desktop 97 The Network Manager on its Wireless tab.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network_manager","x":6,"y":6,"w":360,"h":220,"example":"wireless"}],"zoom":1.25}
```

## When a machine has no link

A node that lost its link stands out in the Devices tab, and the line under the list says why: its run of cable is longer than the cable reaches, by how much, or its fibre bends, and at which block. For a computer on Wi-Fi, the same line says which end sets the speed. It is the first place to look when a machine is missing ([](jsc:data_cables)).

## The Map

The Map draws each machine as an icon of its kind in a ring for its state: green up, amber busy, red down, grey off, and a red ring for a NAME CONFLICT. Each hangs by its cable from what it is plugged through: the Mainframe, an optical router or the datacenter section its rack is in. The cables keep their family's colour, and dots run along them with the machine's traffic, green to red as it gets busier.

Hierarchy lays the network out as a tree from the Mainframe; Floor plan puts each machine where it stands in the world, seen from above. Datacenter sections and routers are groups: click one to open it and click again to close it. Federated networks stand as clouds past their WAN gateways. Drag to pan, turn the wheel to zoom, and press Fit to see the whole network; the minimap in the corner shows where you are.

Click a machine to read it in the side panel: its address, its state, its processor's load, its memory and its link. With a pair of AR glasses on you, Lead my AR glasses here, under them, has the glasses show you the way to the machine ([](jsc:ar_glasses)). The search box dims every machine whose name does not match. The legend under it lists the cables in use and the traffic's colours, and the line along the foot counts the machines and the groups closed. A Holographic Monitor shows the Map as a volume, and a machine part by part.

Press Index over the Map to see how the network's index lies on its frames, when Subframes lend it their memory. Each frame shows the run of letters of the kinds of items it holds and how many rows, and each link from the Mainframe the hop a lookup pays over it, in milliseconds of the world. Click a frame to read its part at the right: its rows, its memory, the cores it adds, its link and the share of the lookups that land on it. A frame on the slowest cable is named in amber ([](jsc:databases_weight)).

## The network's events

The Log tab's Events view is the network's event log, apart from its Operations. Each line has the time, a level, the machine and what happened.

Table: The levels of the event log

| Level | What it means |
| --- | --- |
| `INFO` | Something that happened, such as a machine switched on or off. |
| `WARN` | Something to look at, such as a world event expected or under way. |
| `ERROR` | Something that went wrong, such as two Mainframes on one network, or a machine that lost its power. |

Three lists over it filter what it shows: the level, the machine (or the network itself) and how far back, from the last hour to everything it keeps. Print sends what it shows to the computer's printer. Export writes it to a text file on a disk of the Mainframe, one event a line.

The network keeps its last seven days, and at most 2,000 events. Older ones make way for new ones.

## The Operations and the statistics

The Processes tab lists the work the network is doing right now. Each Operation has its own priority and its own record of how much it has moved ([](jsc:what_operations_are)).

The Log tab's Operations view lists the Operations the Mainframe logged, with the time each settled, its id, what it was, its status and who asked for it. Three lists over it filter what it shows: the kind (with CRAFT, it is the history of your crafts), who asked, and how far back. Print sends what it shows to the computer's printer.

The Stats tab covers the period you pick: the last hour, the last day or the last 7 days of the game. Each kind of Operation has its count per hour, how long it waited and ran on average, and how many failed. Under the table are the most Operations that ran at once today, with the time of day, and a graph of the orchestration capacity used over the last 2 hours. The Devices tab gives each machine's uptime in days and hours of the game.

> [!DEFINE] Node
> Any block the network knows: a Mainframe, a server, a Subframe or a computer.

> [!DEFINE] Service
> A program installed on a server, or on the Mainframe, that gives the machine its job. You choose the services of each machine.

## If something goes wrong

> [!PROBLEM] The Network Manager is not in your programs.
> It runs only on the Mainframe. Open the Mainframe, not a Personal Computer. If the Mainframe has no desktop, give it a system with one, such as Frames XP or a Linux with a desktop.

> [!PROBLEM] The Mainframe runs Frames 95, and the Network Manager is not there.
> It needs Frames XP or newer. Install a newer Frames, or a Linux with a desktop, on the Mainframe ([](jsc:installing)).

> [!PROBLEM] A node shows as offline in the Devices tab.
> Switch the node on, and check that its cable run reaches the Mainframe ([](jsc:data_cables)).

> [!SEE] jsc:network_identity, jsc:mainframe_services, jsc:addresses, jsc:cancelling_and_the_log
