---
section: isms_studio
order: 401
---
# The IQL Server Management Studio

The IQL Server Management Studio (ISMS) is the program where you write IQL, run it, and read what the network answers. A prompt takes one statement at a time and shows a few columns; the studio keeps whole scripts, shows every column in a grid, and lists what the network holds in a tree. Use it when you want to query the network by hand, and often.

> [!DEFINE] Script
> The statements in one query tab. The statements are separated by semicolons and run one at a time.

## What it needs

1. A computer on the network, with a system with windows: Frames XP or newer, a Linux, a BSD, a UNIX or a Quince desktop ([](jsc:the_systems)). It has to be of the Legacy era or newer, with 128 MB of memory for the studio.
2. The Midsoft IQL Server running on the network's Mainframe, in its version 2000 or newer ([](jsc:midsoft_iql_server)). The Mainframe of a Vintage network runs version 4.2, which the studio does not know, and one of the Exa does not take that engine at all.
3. The program itself. It is made by Midsoft and comes on a DVD: look in the chests of abandoned buildings of the Standard era ([](jsc:abandoned_buildings)), or buy it from a Programmer ([](jsc:computer_villagers)). Install it like any program ([](jsc:programs)).

Open it from its desktop icon: typing a command at the prompt does not open it. The console answers "Open the ISMS from its desktop icon." It is ready when the tree at its left shows the network's name and the toolbar shows master, the database you begin in.

## Its look in each era

The studio's look follows the era of your computer. Every look has the same functions. Only the appearance and a few names change.

Table: Look by era

| Era | Look |
| --- | --- |
| Legacy | The 2000 look. The name in the window is "IQL Query Analyzer", and it numbers no lines. |
| Transition | The 2008 look. |
| Standard | The 2012 look. |
| Advanced and every era after it | The 2022 look. |

## The parts of the window

```drawing jsc:desktop 97 The Studio on Frames 10: the Object Explorer on the left, a query window on the right.
{"system":"jsc:frames_10","windows":[{"program":"jsc:isms","x":10,"y":6,"w":360,"h":226}],"zoom":1.3}
```

{{table}} shows the parts of the window.

Table: Part of the window

| Part | What it holds |
| --- | --- |
| Menu bar | The menus File, Edit, View, Query, Tools, Window and Help. |
| Toolbar | New Query, Open and Save; the picker of the database your statements run in; then Execute, Cancel, Parse, Plan, and where the results go: Grid, Text or File. |
| Object Explorer | The tree of the network ([](jsc:studio_explorer)). |
| Query tabs | One tab for each query. Each tab holds a script and its results ([](jsc:studio_queries)). |
| Status bar | How the last run went, the network, the engine and its version, the computer, the rows read and the time the run took. |

The Object Explorer Details, the Activity Monitor ([](jsc:studio_activity)), the Template Explorer and the IQL Reference ([](jsc:studio_templates)) open beside the queries. The Profiler opens in its own window ([](jsc:profiler)).

## Settings and the start

The studio keeps its settings in the file isms.cfg at the top of the computer's disk. When it starts, it opens an empty query tab, unless you turn off "Open a new query when the studio starts" in Tools > Options.

## If something goes wrong

> [!PROBLEM] The studio says "No compatible Midsoft IQL Server was found on this network."
> Put a Mainframe that runs the Midsoft IQL Server, version 2000 or newer, on this network ([](jsc:midsoft_iql_server)).

> [!PROBLEM] The studio says "<computer> runs <engine>. Use the tools of that engine, or ask whoever runs the Mainframe to switch it in the Network Manager."
> Use the tools of the engine that runs, or switch the engine in the Network Manager ([](jsc:engine_services)).

> [!PROBLEM] The studio says "<computer> has no Midsoft IQL Server installed."
> Install the engine from the Network Services of the Network Manager ([](jsc:network_manager)).

> [!PROBLEM] The studio says "Not connected", and nothing runs.
> The Mainframe is off, or the engine was changed while the studio was open. Turn the Mainframe on, or start the Midsoft IQL Server again, then pick Refresh Object Explorer in the View menu.

> [!SEE] jsc:what_iql_is, jsc:first_queries
