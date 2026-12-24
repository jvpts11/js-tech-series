---
section: par_machines_parts
order: 600
---
# Nodes and speed

A supercomputer is many servers that work as one: Supercomputer Racks tied by a fabric cable, meeting the network at one HBW Interface. Each server in it is a node. Your network gives it the jobs that would take one computer forever, and it shares each among its nodes.

> [!DEFINE] Node
> One of the servers of a supercomputer: a full computer of its own, two rack units tall, with a system on its disk.

The smallest one is a single node in a single rack, on a network whose Mainframe runs. You need the HBW Interface and a backbone cable to join it to the network, the Supercomputer Rack, the High Compute Cable from the interface to the rack's back, and a Supercomputer Node with its parts and its system. The Guide to Operations builds one step by step ([](jsc:supercomputers)).

A node's speed comes from its processors (their cores, their clock and how much each cycle does) and its graphics cards. A node that is down, or that you have not set up yet, adds nothing.

> [!DEFINE] Rpeak
> The most the machine could do in theory: each node's processors and graphics cards at full speed, added up.

> [!DEFINE] Rmax
> What it really reaches, as LINPACK measures it: about 0.7 of its Rpeak.

The machine's name is the one its HBW Interface was given; without one it is SC- and its number.

> [!PROBLEM] My supercomputer is slower than its nodes promise.
> A node with no system, or switched off, adds nothing, and one in a hot rack slows down. Point at each in the rack's window: it says what ails it. Cool the rack with water once it holds several ([](jsc:liquid_cooling)).

> [!SEE] jsc:supercomputers, jsc:hbw_interface
