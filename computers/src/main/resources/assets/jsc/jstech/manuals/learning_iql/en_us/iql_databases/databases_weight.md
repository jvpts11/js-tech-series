---
section: iql_databases
order: 386
---
# What a database weighs

A database takes room on the servers' disks and in the Mainframe's memory, and moving items weighs on the disks, the cables and the processors. A small network never feels it. When a large one grows slow, this page tells you where each of those shows, and what to add.

## On the disks

Each data file grows in steps of 64 MB as its database grows, and the log grows with every change. The ISMS shows each database's files and what fills them in its Database Properties ([](jsc:studio_databases)).

The drives move items at their own speed: about 30 items a second for a hard disk, 125 for an SSD and 875 for an NVMe drive, each item weighing 4 MB as data. The server setting Drive speed scales those numbers for the whole world.

## In memory

The engine keeps every row of the catalog in the Mainframe's memory, 128 bytes a row, and every row of your tables too. A row is one kind of item on one server: 10,000 diamonds on a server are one row, and an enchanted pickaxe is another. So many different things weigh more than many of the same.

A quarter of the Mainframe's memory is for that index, and all of a Memory Expansion Module's. When memory is short, nothing breaks: part of that index waits on the disk, and the network's work slows by as much. On a Mainframe that runs Linux, htop shows how much of the index is in memory and what waits ([](jsc:process_tools)). A Memory Expansion Module ([](jsc:mainframe_modules)), a Subframe ([](jsc:subframes)), or a federation gives the index more room.

## Over Subframes

Subframes lend their memory to the index. The kinds of items split from a to z among the frames, each frame a run of letters as large as the memory it lends. A lookup of a kind on another frame pays a hop on the data cable: a fibre or HBW cable is the shortest, an Ethernet cable the longest. The Network Manager's Map shows it in its Index view: each frame's part, its rows, and the hop of each link ([](jsc:network_manager)).

## When the power goes

A disk that loses its power while it writes may lose what it was writing: a power cut or a supply that fails can corrupt a file, as a thermal trip does. A journaled file system checks itself and recovers, a copy-on-write one needs nothing. A UPS, a battery that takes over when the power fails ([](jsc:upses)), a second supply and backups on tape ([](jsc:backups)) keep your databases from that.

## If something goes wrong

> [!PROBLEM] The network's work is slow, and htop says memory is short.
> Add memory to the Mainframe, a Memory Expansion Module, or a Subframe.

> [!PROBLEM] The network's work is slow, and memory is not short.
> The disks are the likely wait. Move what you use most to faster drives, or spread it over more servers ([](jsc:storage_servers)).

> [!SEE] jsc:databases_master, jsc:near_data
