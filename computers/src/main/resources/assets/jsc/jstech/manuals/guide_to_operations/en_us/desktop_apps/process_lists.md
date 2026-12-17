---
section: desktop_apps
order: 89
icon: jsc:monitor
---
# Processes and what programs ask

Every system lists its own processes: the system's, the ones in the background, and a process for each window you opened. Each has its share of the processors, its memory, its disk and its network.

Each program asks its own share. A game keeps the graphics chip busy, a studio the disk, a miner the graphics chip's Compute engine. A machine with too little for what is open slows every window down; a professional program, such as the lithography designer, asks two processor cores before it installs.

## Where to see them

- The Task Manager of Frames 10 and 11 groups the processes into apps, background processes and Frames processes, with their power use. End task ends one, End process tree ends it with what it started, Set priority changes its share. Its Performance pages show the graphics chip's 3D, Copy, Video Decode and Compute engines, the disk's active and response time, and the memory cached.
- At a Unix prompt, `htop` prints a meter for each processor core and the processes as a tree; `pstree` the tree alone; `renice` changes a process's priority; `killall` ends every process of a name. FreeBSD's `top -S` shows the system's own processes too, and Gentoo's `rc-status` its services.

> [!PROBLEM] Every window is slow.
> What is open asks more than the processors give: close a program, or use a machine with more cores.

> [!SEE] jsc:programs
