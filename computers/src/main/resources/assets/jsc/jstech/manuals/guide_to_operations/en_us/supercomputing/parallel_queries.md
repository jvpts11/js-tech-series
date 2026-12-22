---
section: supercomputing
order: 70
icon: jsc:supercomputer_rack
---
# Big queries on the supercomputer

An IQL query that scans a million rows or more runs as a job on the network's supercomputer, split across up to 32 nodes: a massively parallel plan, MPP. Your prompt waits for it and says how long it takes; on a network without a supercomputer the machine works it out alone, which takes much longer.

A query reads at most 100,000 rows on a machine that works it out alone, and up to a million where a supercomputer of the network is ready to take it, so a single large table reaches the parallel plan as well as many tables together.

EXPLAIN shows the plan: on which machine, over how many nodes, and how long here against the Mainframe alone.

> [!SEE] jsc:slurry
