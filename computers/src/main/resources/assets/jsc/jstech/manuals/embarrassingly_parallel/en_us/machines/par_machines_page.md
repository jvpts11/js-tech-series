---
section: par_machines_parts
order: 600
---
# Nodes and speed

A supercomputer is many servers that work as one: Supercomputer Racks tied by a fabric cable, meeting the network at one HBW Interface. Each server is a node.

> [!DEFINE] Rpeak
> The most the machine could do in theory: each node's processors and graphics cards at full speed, added up.

> [!DEFINE] Rmax
> What it really reaches, as LINPACK measures it: about 0.7 of its Rpeak.

A node's speed comes from its processors (their cores, their clock and how much each cycle does) and its graphics cards. A node that is down, or that you have not set up yet, adds nothing.

The machine's name is the one its HBW Interface was given; without one it is SC- and its number.
