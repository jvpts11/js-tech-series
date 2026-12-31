---
section: network_operation
order: 104
icon: jsc:monitor
---
# The Network Manager

The Network Manager is the control room of the network: it shows every machine on it, what the network is doing, and what wants your attention. Only the Mainframe runs it, so you open it on the Mainframe, and no other computer can.

You do not install it. It comes with every system that has a desktop: Frames from 95 on, Linux with a desktop, CDE and the Quince systems. MC-NET has none. Give the Mainframe one of the others, and click the Network Manager's icon on the monitor joined to the Mainframe's graphics card ([](jsc:monitors)).

```drawing jsc:desktop 97 The Network Manager on its Wireless page.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network_manager","x":6,"y":6,"w":360,"h":220,"example":"wireless"}],"zoom":1.25}
```

## Its pages

The pages stand down the side of the window, in three groups. Each system draws them its own way: a tree on Frames 95, a blue panel on XP, a list on the newer ones. {{table}} says what each one is for.

Table: The ten pages

| Page | What you do there |
| --- | --- |
| Overview | See in one look whether the network works well. |
| Devices | Find a machine, see how it is doing, and fix its address. |
| Map | See how the machines are joined, and what goes through each cable. |
| Operations | Watch the work under way, change its priority or cancel it. |
| Log | Read what happened, to the machines and to your items. |
| Stats | Count the Operations of the last hour, day or 7 days. |
| Services | Start, stop and replace the engine and the network's services ([](jsc:mainframe_services)). |
| Hardware | See everything your machines add up to, and how much of it is in use. |
| Addressing | Give computers names, open ports and set up certificates ([](jsc:addresses)). |
| Wireless | Set the Wi-Fi's name and password, and see who is on it ([](jsc:wireless)). |

## Overview

The window opens here. The first line says how the network is: that it is working well, or that it wants a hand and how many things there are to look at. Those things are listed under To look at: a machine that is down, a server nearly full, a certificate about to run out, two machines of the same name. Click one to go where you put it right.

Four gauges show how much of the network is in use: Orchestration, Storage, Traffic and Power. The graph is the traffic of the last hour, with crafting and files apart. Under it are the Operations running now and the machines with the most work.

Rename gives the network another name. Typing net name "a name" at the Mainframe's prompt does the same ([](jsc:network_identity)).

## Devices

Every machine is here, by kind, those that are up and those that are down. Up and Down over the list keep only one of the two, and Find a machine looks for a name.

Click a machine to see the rest beside it: its system, its place in the world, its address, its processor and its memory. Fix IP keeps its address the same for good, and Connect opens its screen from here ([](jsc:remote_access)).

A machine with no link says why: its cable is longer than the cable reaches, and by how much, or its fibre bends, and at which block. It is the first place to look when a machine is missing ([](jsc:data_cables)).

## The Map

Each machine is a small picture of itself, joined by the line of its cable. A mark on it says when it is busy, when it is down, and when two computers answer to one name. Drag to move about, turn the wheel to come closer, and press Fit to see everything. There are three ways to look at it.

Hierarchy puts the Mainframe in the middle and the others round it, in stacks by kind. Click a stack to open it. Federated networks stand past the gateway that leads to them.

Floor plan puts each machine where it stands in the world, seen from above.

Index shows what the network knows of its items, as one long shelf from the first letter to the last. When Subframes lend their memory, the shelf is cut between them and the Mainframe, and each part says how full it is and how long a lookup waits on it. If one of them is slow, the page says why and what would help ([](jsc:databases_weight)).

With a pair of AR glasses on you, pick a machine and press Lead my AR glasses here: the glasses show you the way to it ([](jsc:ar_glasses)). On a Holographic Monitor the Map stands in the air, and a machine can be seen part by part.

## Operations

Each line is one Operation: how far it is, how long is left and who asked for it. Waiting, Failed and Done today over the list show the others.

Click one to open it. There you change its priority or cancel it ([](jsc:cancelling_and_the_log)). Under the list are the queues: the Mainframe's processor and each of its graphics cards take one Operation at a time ([](jsc:states_and_queues)).

## The log

The log keeps two kinds of line, together: what happened to the machines, and the Operations that ended. Everything, Operations and Trouble over the list choose which you see, and Find in the log looks for a word. Click a long line to read it whole.

Table: The levels of an event

| Level | What it means |
| --- | --- |
| `INFO` | Something that happened, such as a machine switched on. |
| `WARN` | Something to look at, such as a storm on its way. |
| `ERROR` | Something that went wrong, such as a machine that lost its power. |

Print sends the page to the computer's printer, and Save as.. writes it in a file. The network keeps its last seven days, and at most 2,000 events.

## Hardware and Stats

Hardware adds your machines up: the orchestration, the memory for moving items, the storage, the crafts it can run at once and the slowest link in use.

Stats covers the last hour, the last day or the last 7 days of the game. For each kind of Operation it says how many ended, how long they waited and ran on average, and how many failed. Beside it are the items most asked for and the hour when the most Operations ran at once.

> [!DEFINE] Node
> Any block the network knows: a Mainframe, a server, a Subframe or a computer.

> [!DEFINE] Service
> A program installed on a server, or on the Mainframe, that gives the machine its job. You choose the services of each machine.

## If something goes wrong

> [!PROBLEM] The Network Manager is not in your programs.
> It runs only on the Mainframe. Open the Mainframe, not a Personal Computer. If the Mainframe has no desktop, give it a system with one, such as Frames XP or a Linux with a desktop ([](jsc:installing)).

> [!PROBLEM] A machine is Down in Devices.
> Switch it on, and check that its cable reaches the Mainframe ([](jsc:data_cables)).

> [!PROBLEM] The Map says a Subframe is slow.
> It is on a slower cable than the others, so every lookup on its part waits for the way there and back. Join it with fibre, or give its memory to a machine that is nearer.

> [!SEE] jsc:network_identity, jsc:mainframe_services, jsc:addresses, jsc:cancelling_and_the_log
