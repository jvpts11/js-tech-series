---
section: editions
order: 229
---
# Frames XP

Frames XP is the second edition. It keeps the Legacy era, so a Legacy computer runs it, but it asks for far more room: its footprint is 1,536 MB, which is 96 items on a Legacy disk. In return it runs most of the programs that refuse Frames 95, because they ask for Frames XP or newer.

You find its CD in a chest of the abandoned buildings of the Legacy ([](jsc:abandoned_buildings)), or buy it from an Apprentice Programmer ([](jsc:computer_villagers)).

Frames XP is preemptive. The system takes the processor from a program when that program's turn is over, so one program does not hold the processor from the others.

> [!DEFINE] Preemptive multitasking
> A way of running programs in which the system takes the processor from a program when its turn is over.

Its look is the Luna look: a taskbar along the bottom of the screen and a Start menu in two columns.

```table
{"caption": "Frames XP at a glance", "rows": [[{"words": "Minimum era"}, {"words": "Legacy"}], [{"words": "Install medium"}, {"words": "CD, in the CD Drive"}], [{"words": "Footprint"}, {"amount": 1536, "unit": "MB"}], [{"words": "RAM held"}, {"amount": 128, "unit": "MB"}], [{"words": "Version line"}, {"words": "Frames NT 5.1"}]]}
```

```drawing jsc:desktop 97 Frames XP, with Solitaire open.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:solitaire","x":60,"y":20,"w":240,"h":170}]}
```

## Installing Frames XP

1. Put the Frames XP CD in the CD Drive, and start the computer from it. If the computer does not start from it, open the Boot Menu ([](jsc:boot_menu)).
2. On the page "The following list shows the existing partitions and unpartitioned space on this computer.", choose a partition or the free space, and press [[Enter]].
3. On the page "Setup will install Frames XP on partition", choose how to format it. The first row will do.
4. Wait on the copying page, which says "Please wait while Setup copies files to the disk."
5. Give the computer a name on the page "Computer Name", where the side panel shows "Collecting information".
6. Wait while the side panel shows "Installing Frames" and then "Finalizing installation".
7. When it says "Setup is finished.", take the CD out and restart the computer.

The copy happens in two stages: the first before the name, and the second after it. The installer changes shape between them, from a blue text screen to a window with a side panel. Each page is explained in [](jsc:frames_setup_95_xp).

## What is its own

Its file window has a menu bar, a toolbar and an address bar with a Go button, and the blue task pane down its left. My Computer lists the drives, folders can be shown as Tiles, and System Tasks in the pane leads to System Properties, which has seven tabs ([](jsc:file_explorer), [](jsc:system_properties)).

Frames XP calls its help program Help and Support. Its window is the Help and Support Center, with one pane called "Technical Reference". Its browser is Internet Expedition.

Its Task Manager has five tabs: Applications, Processes, Performance, Networking and Power, with a menu bar and a status bar ([](jsc:task_manager)). Its Device Manager is a console window: the views are in the View menu, and a right-click opens its actions.

It is the first edition with Remote Desktop, which opens the desktop of another computer in a window ([](jsc:remote_desktop)).

The visual effects settings are in Performance Options, which you reach from System in the Settings. The page has four presets and four checks ([](jsc:effects)).

On a new computer, Frames XP greets you with a balloon notice, a small pop-up from the taskbar area, instead of a window. It plays "Frames XP chimes" when it starts and "Frames XP error" when something goes wrong.

Its splash screen is black, with the logo above the middle and three blocks in a trough.

## If something goes wrong

> [!PROBLEM] The installer says "Frames XP needs Legacy era hardware or newer; this machine is Vintage era."
> A Vintage computer cannot run Frames XP. Use a Legacy computer or newer ([](jsc:eras)).

> [!PROBLEM] The installer says "There is not room for Frames XP here."
> Use a partition or a disk with 1,536 MB free, which is 96 items of a Legacy disk ([](jsc:disks)).

> [!PROBLEM] The computer starts, but slowly.
> It has about as much memory as the system keeps for itself, 128 MB. Add a memory module ([](jsc:frames_memory)).

> [!SEE] jsc:frames_95, jsc:frames_7
