---
section: frames_machine_tools
order: 223
---
# The Task Manager

The Task Manager shows what the machine is running and what each thing uses: the windows open, the processes, the processor (CPU) and the memory, and the disks. You use it to end a program that will not close, and to find out what makes a machine slow.

```drawing jsc:desktop 97 The Task Manager on Frames 10, on its Processes page.
{"system":"jsc:frames_10","windows":[{"program":"jsc:task_manager","x":6,"y":6,"w":340,"h":210,"example":"machine"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

Open it from the taskbar ([](jsc:taskbar)): right-click the taskbar and choose Task Manager. From Frames XP on you can also press [[Ctrl]]+[[Shift]]+[[Esc]], whatever program has the focus. Frames 95 has no such key. The Task Manager is kept off the desktop and off the Start menu.

## Its look on each edition

Table: The Task Manager on each edition

| Edition | Look | Pages |
| --- | --- | --- |
| Frames 95 | A Close Program box, with two warnings | None: the box has no pages |
| Frames XP and Frames 7 | A window with a menu bar and a status bar | Applications, Processes, Performance, Networking and Power |
| Frames 10, Frames 11 and Frames 12 | A window with its pages down the side, and graphs | Processes, Performance, Details, Startup, Users, Memory, Services, Storage, Network, the graphics processor (GPU) and Power |

## Ending a program or a process

1. Click the row of the program or the process.
2. Press End Task, or the [[Delete]] key. In the process list of Frames XP and Frames 7 the button reads End Process.
3. Look at the list: the row is gone.

Ending a window closes that program, and what was not saved in it is lost. Ending a process stops the script or the service it names. End Task is grey while no such row is selected.

The list also holds the processes of the system itself. The system cannot run without some of them, so Frames asks first: "Do you want to end the system process", and its name. Press Cancel. If you tick "Abandon unsaved data and shut down." and press Shut down, the computer goes down at once.

On Frames XP and Frames 7, Switch To on the page Applications brings the window you selected to the front, and New Task starts a program.

## The process list

{{table}} shows what each edition tells of a process.

Table: Columns of the process list

| Page | Columns |
| --- | --- |
| Processes, on Frames XP and Frames 7 | Image Name, User name, CPU, and Mem Usage. Tick "Show processes from all users" to see the system's own too. |
| Processes, from Frames 10 on | Name, Status, CPU, Memory, Disk, Network, GPU and Power usage. The rows come in three groups: Apps, Background processes and Frames processes. |
| Details, from Frames 10 on | Name, PID, Status, User name, CPU, Memory and Description. |

The PID is the number of the process, which some commands ask for. A process that keeps one of the columns high is the one that slows the others down ([](jsc:process_lists)).

A right click on a process opens a menu. End process tree ends it with everything it started. Set priority gives it a bigger or a smaller share of the processor, from Realtime down to Low.

## Performance

The Performance page shows CPU Usage and Memory Usage as figures and as histories. The CPU Usage figure is how hard the whole machine worked over about the last second, so a craft or a transfer that works in short bursts still shows.

On Frames XP and Frames 7 the page also shows the PF Usage graph, which is the memory and the page file together ([](jsc:swap)), with In use, Page file and Limit under it. The status bar shows the Commit: what the programs have been promised, out of the limit.

From Frames 10 on, the Memory page goes further. It draws the memory in use and the committed memory, and lists In use, Available, Committed against its limit, and the Page file with its size and how much of it is used, or none. Under that comes a list headed In the page file: each program that has part of itself there, and how fast that part runs.

The GPU page, from Frames 10 on, shows the load of the graphics card, its four engines (3D, Copy, Video Decode and Compute), its video memory, and what uses it. Every window takes a little of that memory, a game or a program that draws takes more, and a model being served takes the most. A computer with no graphics says "This computer has no graphics."

## Networking and power

The Networking page says whether the machine is Connected or Not connected, and shows the link activity over the last minute. From Frames 10 on it is called Network.

The Power page shows what the machine's parts draw against its power supply's rating, what it takes from the line in watts and in FE a tick, its processor's temperature, and the energy it took from the line today. Each has its history over the last hour, the last day or the last 7 days of the game. On Frames XP and Frames 7, click the status bar to move to the next period. From Frames 10 on, pick it with the buttons on the page.

> [!DEFINE] Process
> One thing the machine is running: a program, a script or a service, or a part of the system.

The Task Manager does not show the Operations of a network. You watch those in the Network Manager ([](jsc:network_manager)). The eight states an Operation can be in are on their own page ([](jsc:operation_states)).

## If something goes wrong

> [!PROBLEM] End Task is grey.
> Click the row of a window or of a process before you press it.

> [!PROBLEM] The Close Program box says "Ending a program may lose unsaved work."
> Save your work in that program first, then end it.

> [!PROBLEM] The Close Program box says "Ending the system restarts the machine."
> Choose Cancel, unless you want the machine to restart.

> [!PROBLEM] You ended a process, and the computer went down.
> The system could not run without it. Switch the computer on again, and leave the Frames processes alone.

> [!PROBLEM] You look for a network job here and do not find it.
> Open the Network Manager ([](jsc:network_manager)).

> [!SEE] jsc:taskbar, jsc:network_manager, jsc:process_lists
