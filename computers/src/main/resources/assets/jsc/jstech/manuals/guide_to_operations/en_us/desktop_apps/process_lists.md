---
section: desktop_apps
order: 89
icon: jsc:monitor
---
# Processes and what programs ask

A process is one thing the computer is running right now. Every system lists its own processes: the system's, the ones in the background, and a process for each window you opened. Each has its share of the processors, its memory, its disk and its network. You look at the list to find out what makes a computer slow, and to end what does not close.

Each program asks its own share. A game keeps the graphics chip busy, a studio the disk, a miner the graphics chip's Compute engine. A machine with too little for what is open slows every window down. A few professional programs, such as the lithography designer and AutodeckCAD, ask two processor cores before they install.

## Where to see them

The Task Manager of Frames 10 and newer groups the processes into apps, background processes and Frames processes, with their power use. Click one, and End task ends it. Right-click one for more: End process tree ends it with what it started, and Set priority changes its share. Its Performance pages show the graphics chip's 3D, Copy, Video Decode and Compute engines, the disk's active and response time, and the memory cached. The other desktops have a manager of their own ([](jsc:system_monitor_and_task_manager)).

At a Unix prompt you type a command:

Table: Commands for processes

| Command | What it does | Where it is |
| --- | --- | --- |
| `htop` | Prints a meter for each processor core, then the processes as a tree. | Linux and the BSDs |
| `pstree` | Prints the tree alone. | Linux |
| `renice 10 -p 812` | Changes the priority of process 812. A lower number gives it a bigger share, from -20 to 19. | Every Unix system |
| `killall name` | Ends every process of that name. | Linux and the BSDs |
| `top -S` | Shows the system's own processes too. | FreeBSD |
| `rc-status` | Shows the services and whether each has started. | Gentoo |

The desk reference explains these and the rest of them ([](jsc:process_tools)).

## If something goes wrong

> [!PROBLEM] Every window is slow.
> What is open asks more than the processors give: close a program, or use a machine with more cores.

> [!PROBLEM] The computer goes down when you end a process.
> It was one the system cannot run without. Frames asks before it ends such a process: press Cancel, and leave the system's own processes alone.

> [!PROBLEM] The install says a program needs 2 processor cores.
> Its computer has one. Install it on a computer with more cores, or with two processors ([](jsc:workstation_computers)).

> [!SEE] jsc:programs
