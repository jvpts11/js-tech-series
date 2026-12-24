# Interface

Where every part of the interface lives. There are two places:

- **The assembly window**, which opens when the computer's block is used: the parts and the machine's physical state.
- **The monitor**, where the operating system runs ([Operating systems](operating-systems.md)): the firmware, the
  desktop and its programs, or MC-NET's full screen. Everything the network shows and does lives here, in **programs**:
  the Network Interactor, the Network Manager, each system's Task Manager, the Craft Planner, the Crafting Manager, the
  Storage Insights, the ISMS, Remote Control ([Programs](programs.md)).

On MC-NET the screen is the Interactor itself, with a rail of **headers** that changes with the machine: Local, Storage,
Network, Craft (if the network has Crafting Computers), Patterns (if the machine can learn patterns), Ops, Tasks and
Upkeep (only on the Mainframe), Processes and Console (always).

## The local computer

**The assembly window** (every computer): the parts, the draw and the power (DRAW / POWER), the name (changed here, not
on an anvil), the state (ONLINE, OFFLINE, CONFLICT, READY, STANDBY), the power button and automatic start (AUTO). On the
Mainframe also failover (FAIL ON/OFF) and the queues. On the Crafting Computer, each card's memory (x/y).

**The Local header** (in the Interactor): blocks with the capacity (items per tick), the queues and the memory buffer;
bars for processors, memory, graphics cards and disks (installed / slots) and for storage used / capacity; a "The
network" panel with the state (JOINED, TWO ORCHESTRATORS, NOT ON ONE), how many servers, computers and Subframes, what
is stored and the room, and the Operations under way.

**The Storage header:** the public/private sliders per disk (Personal Computer, [Storage](storage.md)).

## The network: the Network Interactor

The **Network Interactor** is the "Network" program of every desktop and MC-NET's full screen. Its tabs are Status,
Local, Network, Crafting, Ops and Favourites.

- A grid of the whole network's items, navigable by keyboard; multiple selection (Ctrl, Shift); double-click opens.
- Filters by mod and by category; favourites (a star).
- **Request:** an amount and a **priority** (LOW to HIGH).
- **Deposit:** the window shows the player's real inventory (real slots); shift-click inserts; handing over by hand
  follows the single rule ([Storage](storage.md)).
- **An item's details:** where it is stored (server by server), the recipes that make it (MADE BY) and what uses it
  (USED IN); the chosen recipe is remembered; what is missing shows in red.
- A status bar with the network's storage gauge.
- The window changes shape by its handles; Print prints the list ([Peripherals](peripherals.md)).

The terminal's Network header shows the same grid with a detail panel, the same answer the prompt gives. `interac` is
the Interactor on the command line, full screen with F keys.

## Crafting

**The Craft header:** the catalogue on the left; what is running and what just finished on the right.

**The craft dialog:** the amount in steps, the plan, the estimate in seconds (or "no estimate"), the Craft and Partial
buttons (Partial amber only when it helps, [Autocrafting](autocrafting.md)) and the priority; an item with several
recipes shows them side by side.

**The Craft Planner** (a program) shows the whole plan before crafting ([Autocrafting](autocrafting.md)).

## Operations

**The Ops header:** the log of the network's recent Operations, with the provenance panel (who asked, from where). An
Operation's **detail** shows its SubOperations and sources (SOURCES), its stages (STAGES), "waited X, ran Y" and its
priority. An Operation under way can be **cancelled** (also `cancel <id>` at the prompt).

## Programs and the local Task Manager

Programs are real software installed on disk ([Programs](programs.md)), run by the system. Every desktop has the **Task
Manager** of its style (Frames 95's close program box, Frames XP's tabs, Frames 11's rail, the Linux desktops' System
Monitor), opened from the panel's menu. All of them read the same memory ledger ([Hardware](hardware.md)), the disks,
the processor, the video memory and the link, and end programs and Σ# processes (End Task). The **System Monitor** shows
the parts and bars of use. The **Processes header** is the task manager of the current machine (the engine's service,
the jobs, Start, Stop, Restart). Settings > Programs lists the installed programs.

Programs take no capacity from Operations: they weigh on memory and on the processor's instruction budget
([Σ and Σ#](sigma.md)).

## The whole network: the Network Manager

The **Network Manager** (by JSC) is the program of the network's control room, and only runs on the Mainframe. Seven
tabs:

- **Devices:** every machine on the network, with the LINK column (the cable line and the speed of its link, the square
  of an Optical Network Card, "no link" with the reason).
- **Processes:** the live Operations and the craft slots x/y; changing the priority and cancelling.
- **Hardware:** the orchestration capacity, the parallel queues, the memory buffer, the network's storage, how many
  Mainframes, servers, Subframes, supercomputers, Crafting Computers, Personal Computers and Cluster Managers, the fibre
  links, the backbone and the slowest link.
- **Map:** the network's topology, draggable and zoomable, every link drawn by its cable line.
- **Log** and **Stats** (below).
- **Services:** the network engine and the network's software (Subframes, the Automation Engine, a Mirror Server
  on any of its computers).

On the Mainframe's terminal, the **Tasks** header does the same (Processes, Hardware, Devices) and **Upkeep** has the
index's upkeep (ANALYZE, VACUUM, REINDEX, DROP) with its health view ([Operations](operations.md)). To use another
machine from afar: the Remote Control program and `ssh` ([Servers and racks](servers-and-racks.md)).

Who sees other players' Operations and every machine's hardware, and who cancels, will be decided in the directory
([Security](security.md)); without it, everything is allowed.

### The log

The Network Manager's Log tab is the feed of **Operations**, the most recent first; each opens its detail; Print sends
the table to the computer's printer. The Crafting Log records the craft events (COMPLETED, PARTIAL, FAILED, DRAINING).

### The statistics

The Network Manager's Stats tab covers the **last hour**, per Operation type: Operations per hour, average wait, average
run and failures (also the `stats` command). It also shows the **peak** of simultaneous Operations of the last game day
(`Mainframe.PeakToday` in Σ#).

The **Storage Insights** (a Vaultis program) is the storage dashboard: the totals, the biggest types in bars (with
search and favourites), the types under a threshold, how full each server is, and each type's detail (where it is, what
makes it, which buses filter it).

The Map is drawn as the network: a dark grid in the theme's tone; machines as icons by kind with a ring for their
state (up, busy, down, off, NAME CONFLICT in red); each hanging by its cable from what it is plugged through (the
Mainframe, an optical router, the datacenter section its rack is in); cables by family, with dots moving with each
machine's traffic, green to red by its load; two layouts, Hierarchy and Floor plan; datacenter sections and routers as
groups that open; federated networks as clouds past the gateways; a side panel with a search, the picked machine's
address, state, load, memory and link, and the legend; a minimap, Fit and the zoom. The Index view keeps its own
drawing. On a holographic monitor the Map is drawn as a volume ([Peripherals](peripherals.md)). Its Addressing tab has
the DNS page and the Addresses page ([The Internet of the world](internet.md)).

## Power, heat, graphs, the event log and the statistics

- **The Local header shows the draw** (the parts' watts and the energy taken from the grid, [Power](power.md)), the
  machine's temperature ([Temperature](temperature.md)) and the machine's **id**, which tells it apart from machines
  with the same name (each machine's detail in the Network Manager shows it too).
- **Graphs:** the Task Manager and the System Monitor show the **processor's use**, the share of the instruction credits
  per tick ([Σ and Σ#](sigma.md)) that programs spend, in a graph like a real system's performance tab, and the
  **energy**: the Task Manager's Power page on Frames XP, 7, 10 and 11, the System Monitor's Power and Temperature pages
  on the others, where KDE's and GNOME's task managers have no Power page. A graphics card's temperature is not shown.
  On Frames XP and 7 a click on the status bar changes the period, and every window counts in the game's time.
- **The shopping list:** the Craft Planner's Print prints the plan, with what is missing highlighted. The **history** of
  crafts is the Operations log, filtered by CRAFT in the Network Manager; the log keeps 256 entries.
- **The network's event log** in the Log tab, with levels INFO, WARN and ERROR per machine, filters by level, machine
  and period, Print, and export to a file on a disk ([Operations](operations.md)). It opens on the last day.
- **Longer statistics:**
  - windows of the last hour, the last game day and the last 7 game days, kept as counters per interval (O(1));
  - each server's **uptime** (the time since its last boot), in the Devices tab, in days alone from 100 days on;
  - **the network's graph:** the use of the orchestration capacity over the last 2 hours. Each machine's processor graph
    is in the Task Manager.
- **Mining:** the Mining Panel program and the Crypto Wallet ([Teracoin](teracoin.md)).
- **Portable devices** have no tabs: they run their mobile system and its apps; the network app is a simpler Network
  Interactor ([Wireless](wireless.md)). The **notifications** are in [Wireless](wireless.md) too.

## Where items are, and the task managers

- **The Network Interactor and the Operations list** show where each item is, by database, table and server, the
  Advanced mode picking them, and each Operation's statement ([Databases](databases.md)).
- **The task managers full**, as each system's real ones: each system's background crowd of processes as data, a
  table per system and distribution (Ubuntu's systemd, kernel threads, journald, udevd, logind, NetworkManager, snapd,
  gdm, gnome-shell, pipewire; Gentoo's init with OpenRC; the BSDs' devd, syslogd and pflogd; Frames' System Idle
  Process, smss, csrss, services, lsass, many svchost, explorer and, from 7, dwm, with framesinit.exe and frameslogon.exe
  for the kernel's own; the Quince's launchd, kernel_task, WindowServer and Dock), about 150 to 250 processes on a
  Linux desktop with its kernel threads, the lists paged and their cap of 64 rows gone. A process's processor time and
  memory move with what it does (the network daemon with the traffic, the I/O threads with the disk, the display
  server with the windows, the sound server with the audio, cron each minute, the IQL engine with the Operations), the
  rest near zero with short bursts; Linux's cache and buffers and Frames' standby memory. The graphics chip's use is
  real (mining becomes a process with its processor and graphics share; Frames 10 and 11 show the GPU's engines: 3D,
  Copy, Video Decode, Compute). More columns (disk, network, GPU, power), Frames 10 and 11's Details (PID, state, user),
  Startup and Users, the process tree, priority and nice that really change the scheduler's share, and `top`, `htop`
  and `pstree` in the terminal; header dividers on every column, faint lines between the Details' rows. Worked out
  only while a task manager is open. Killing a background process has its consequence where it has a role:
  NetworkManager down is no network, explorer killed is no taskbar, csrss killed is a blue screen, and on Linux
  systemd restarts a killed service by itself; the ones there for flavour do nothing special.
- **Every program's workload**, CPU, memory, video memory, graphics, disk and network, shown in the task managers
  ([Programs](programs.md)).

## To build

- **A graphics card's temperature**, when graphics cards have one.
