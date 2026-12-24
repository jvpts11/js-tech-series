---
section: network
order: 2
icon: minecraft:redstone
---
# The network

## What it is

The network is computers joined by data cables around one large computer, the Mainframe. Each network has exactly one Mainframe that runs it, and every machine on it belongs to that network.

## What it is for

A network stores items as data on its disks, gives them back when asked, moves them between machines and crafts for you. The machines of J's Industrial join it too, through an [Industrial Controller Computer](jsindustrial:industrial_controller_computer).

> [!DEFINE] Operation
> A request the network carries out: store this, give me that, craft this. Every one waits in a queue on the Mainframe until it is done.

## How to get it

It comes with J's Computers. {{table}} says what the smallest network that is of use to you takes.

Table: The parts of a network

| Part | What it does |
| --- | --- |
| A Mainframe, with a system installed | Runs the network |
| A Server Rack, with a server and disks | Holds your items |
| A Personal Computer, with a system and a monitor | Is where you put items in and ask for them back |
| A router | Joins your computer to the Mainframe's cable |
| Data cables | Join them all |

All of them but the router and the cables need energy.

## How to use it

1. Build the Mainframe, give it its parts and energy, and install a system on it.
2. Lay the backbone cable from it to the back of a Server Rack with servers and disks, where the items are kept, and to a router.
3. Lay the access cable from the router to the back of your Personal Computer.
4. At the computer, open the Network program and put an item in. Ask for it back, and if it comes, the network works.

The Guide to Operations builds it with you, step by step ([your first network](jsc:first_network)).

## What can go wrong

> [!PROBLEM] Two Mainframes, and nothing works.
> One Mainframe runs a network. Split the cables, so that each Mainframe has a network of its own, or give the second the role of a Subframe, which helps the first ([its page](jsc:subframes)).

> [!PROBLEM] The Mainframe is on, but nothing is stored.
> It has no system installed, so it holds every request, or no server of the network has a disk.

> [!PROBLEM] Your computer is not on the network.
> A Personal Computer joins through a router, by the access cable at its back. The backbone cable does not go into it.
