---
section: iql_databases
order: 386
---
# What a database weighs

A database takes room on the servers' disks and in the Mainframe's memory, and moving items weighs on the disks, the cables and the processors. This page tells you where each of those shows.

## On the disks

Each data file grows in steps of 64 MB as its database grows, and the log grows with every change. The ISMS shows each database's files and what fills them in its Database Properties ([](jsc:studio_databases)).

The drives move items at their own speed: about 30 items a second for a hard disk, 125 for an SSD and 875 for an NVMe drive, each item weighing 4 MB as data. The server setting Drive speed scales those numbers for the whole world.

## In memory

The engine keeps every row of the catalog in the Mainframe's memory, 128 bytes a row, and every row of your tables too. When memory is short, part of that index waits on the disk, and the network's work slows by as much: htop on the Mainframe shows how much of the index is in memory and what waits ([](jsc:process_tools)). A Memory Expansion Module, a Subframe, or a federation gives the index more room.

## Over Subframes

Subframes lend their memory to the index. The kinds of items split from a to z among the frames, each frame a run of letters as large as the memory it lends. A lookup of a kind on another frame pays a hop on the data cable: a fibre or HBW cable is the shortest, an Ethernet cable the longest. The Network Manager's Map shows it in its Index view: each frame's part, its rows, and the hop of each link ([](jsc:network_manager)).

## When the power goes

A disk that loses its power while it writes may lose what it was writing: a power cut or a supply that fails can corrupt a file, as a thermal trip does. A journaled file system checks itself and recovers, a copy-on-write one needs nothing. A UPS, a second supply and backups on tape keep your databases from that.

> [!PROBLEM] The network's work is slow, and htop says memory is short.
> Add memory to the Mainframe, a Memory Expansion Module, or a Subframe.

> [!SEE] jsc:databases_master, jsc:near_data
