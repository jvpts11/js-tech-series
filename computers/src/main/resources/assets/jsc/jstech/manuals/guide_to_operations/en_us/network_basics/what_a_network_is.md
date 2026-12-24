---
section: network_basics
order: 94
icon: jsc:mainframe
---
# What a network is here

A network is every computer and device joined by data cable to one Mainframe, its brain ([](jsc:mainframes)). It keeps your items as data on its servers' disks ([](jsc:items_as_data)), gives them back when you ask, and crafts what you need ([](jsc:how_autocrafting_works)). Every one of those is an Operation, a job the network does ([](jsc:what_operations_are)).

J's Computers has no channels and no subnetworks at all. A network here works much like a real computer network.

## What a network is made of

You need five things for one that is of use to you:

Table: The parts of a network

| Part | What it does |
| --- | --- |
| A Mainframe | Runs the network. Each network has exactly one, and it needs a system installed on it. |
| Servers in a Server Rack | Hold your items, on the disks in their bays ([](jsc:server_racks)). |
| A computer for you | Is where you put items in and ask for them back, at its monitor ([](jsc:personal_computers)). |
| A router | Joins your small computers to the Mainframe's cable ([](jsc:routers)). |
| Data cables | Join them all ([](jsc:data_cables)). |

The cables come in lines, by the job they do. The access line joins the small computers to a router, and the backbone joins the routers, the Mainframe and the racks. The long distance line joins two networks, gateway to gateway, and the high compute line joins a supercomputer's nodes. You lay the line the job asks for, and you never count what a cable holds.

What a cable does have is a speed and a range: how many items per tick an Operation crossing it can move, and how many cables a run can be before a router or a repeater renews it. So a network built with the right cables in the right places is a fast network.

A cable is not the only way in. From the Legacy era on, a small computer can join by Wi-Fi ([](jsc:wireless)), and a phone in your pocket carries the network with you ([](jsc:portables)). And two networks, each with its Mainframe, can work together through their gateways ([](jsc:wan_gateways)).

Ready to build one? The next pages say which blocks count as members, then build the smallest network step by step ([](jsc:first_network)).

> [!DEFINE] Network
> Every computer and device joined by data cable to one Mainframe, which runs the network.

> [!DEFINE] Data cable
> A cable that carries the data of a network, in one of the lines of the data cables.

> [!DEFINE] Router
> A block with six faces that joins the access line of an era to its backbone, and extends the network it is part of.

> [!DEFINE] Repeater
> A block laid in a run of cable that renews the run's range, and carries each line on.

> [!DEFINE] Speed
> The most items per tick that an Operation crossing a cable can move.

> [!DEFINE] Range
> How many cables a run can be before a router or a repeater renews it. A run longer than its range carries nothing.
