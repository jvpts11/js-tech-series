---
section: desktop_apps
order: 81
icon: jsc:monitor
---
# The System Monitor and the Task Manager

The System Monitor and the Task Manager show what the machine is doing. The first only reads: it shows the machine's parts, and how full its memory, its graphics and its storage are. The second lists what is running, and it lets you end a program. Both come with the desktop, so there is nothing to install.

## The System Monitor

The System Monitor is among the programs of the desktop. It reads the machine as it works, and it changes as the load changes. It is the place to look when a program says there is not enough memory, or before you buy a part.

{{table}} shows the parts of the System Monitor.

Table: Parts of the System Monitor

| Part | What it shows |
| --- | --- |
| Processor | The processor's name, its instruction set and its clock. |
| Memory | The megabytes held and the total, then the megabytes that are free, and the swap with what of it is used. Under it, what each program holds. |
| Graphics | The video memory in use and the load on the card. Without a card it says no GPU. |
| Storage | How many programs are installed, and each disk, with the system's disk marked (system). |
| Power and Temperature | What the parts draw and the line gives, and the processor's heat, each over a small graph of the period its menu picks. |

## The Task Manager

Right-click an empty part of the panel, the bar with the open windows, and open the Task Manager from its menu. It is not on the Start menu or the desktop. On Frames XP and newer, [[Ctrl]]+[[Shift]]+[[Esc]] opens it too. On a Quince it is Force Quit..., in the menu of the fruit. Each desktop has its own manager, so what you see depends on your system.

{{table}} shows the Task Manager by desktop.

Table: The Task Manager by desktop

| Desktop | Its manager |
| --- | --- |
| Frames 95 and the Quince systems | A small box with the open programs. On Frames 95 it is called Close Program. |
| Frames XP and Frames 7 | Five tabs, with a menu and a status bar. |
| Frames 10, 11 and 12 | A rail at the side, graphs and a wide table. |
| CDE | The Process Manager: a list with a menu, which reads the machine every few seconds. |
| Linux desktops | Each desktop's own system monitor, open on its processes. |

On Frames XP the tabs are Applications, Processes, Performance, Networking and Power. The Performance tab shows the use of the processor and the memory, as numbers and as a history, and the graphics card when there is one. The Networking tab shows whether the machine is Connected or Not connected, and the link activity over the last minute. The Power tab shows the draw, the line and the temperature with their histories ([](jsc:task_manager)).

The Performance tab of Frames XP also shows PF Usage, what the programs keep in the page file, and the status bar the Commit: what is promised, against the memory and the page file together. On Frames 10 and newer the Memory page shows the same, and each program with part of it in the page file, and how fast that part runs ([](jsc:swap)).

## The monitors of GNOME, Plasma, CDE and Quince OS X

These four systems each have a monitor of their own, which reads the machine and ends programs in one window. {{table}} says where things are in each.

Table: Each system's monitor

| System | What its window has |
| --- | --- |
| GNOME and Cinnamon: System Monitor | Processes, with a search box at the foot and End Process. Resources draws the processor, the memory with the swap, the network, and further down the graphics and the power. File Systems lists the disks and how full they are. |
| KDE Plasma: System Monitor | Overview, with the processor, the memory and the disk as dials and who uses the most. Applications and Processes list what runs. History, Cards and Network draw the rest. |
| CDE: Process Manager | One list, sorted by the column you click. Find keeps the rows with what you type, and Sampling sets every how many seconds it reads the machine. The menu Process ends the chosen one. |
| Quince OS X and quinceOS: Activity Monitor | A list with Quit Process, Inspect and Sample over it. Under the list are the CPU, the System Memory, the Disk Activity, the Network and the Energy. |

On CDE the Performance Meter reads the machine, and the Process Manager is beside it in the Applications of the Front Panel ([](jsc:cde_front_panel)).

## The buttons of the Task Manager

{{table}} shows the buttons of the Task Manager.

Table: Buttons of the Task Manager

| Button | What it does |
| --- | --- |
| `End Task` | Closes the selected window or program. |
| `End Process` | Ends the selected process, in the list of processes. |
| `Switch To` | Brings the selected window to the front. |

To close a program that will not close by itself:

1. Right-click the panel, and open the Task Manager.
2. Select the window or the program in the list.
3. If the program still lets you, save your work in it first.
4. Press End Task for a window, or End Process for a process.

The list of processes also holds the system's own. Frames asks before it ends one that it cannot run without, and warns you that the computer shuts down at once. Say no, unless a restart is what you want ([](jsc:process_lists)).

## If something goes wrong

> [!PROBLEM] End Task stays greyed out.
> Select a window or a program's row first.

> [!PROBLEM] You ended a process and the computer went down.
> The system needed it. Switch the computer on again, and next time end the program that is open, not the system's process.

> [!PROBLEM] A program ended, and your work in it is gone.
> Ending a program does not save. The box of Frames 95 warns of it: "Ending a program may lose unsaved work."

> [!SEE] jsc:programs, jsc:help_on_a_computer, jsc:swap
