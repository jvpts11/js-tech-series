---
section: editions
order: 234
---
# The Itanic editions

Beside the editions of the desk, Midsoft made three of Frames for the Itanic processor, and for it alone. You need one of them when your computer is built on an Itanic, such as the Pakard zx6000 workstation ([](jsc:workstation_computers)), because the desk editions do not install there. Each runs the programs of the desk edition it grew from. The 64-Bit Edition looks like Frames XP too, and the two servers have a dress of their own.

{{table}} sets them side by side.

Table: The Itanic editions

| Edition | Minimum era | Install medium | Desktop | On the disk | Memory held |
| --- | --- | --- | --- | --- | --- |
| Frames XP 64-Bit Edition | Legacy | CD | Frames XP's | 2,048 MB | 256 MB |
| Frames Server 2003 | Legacy | CD | Grey, with the classic windows and Start menu | 4,096 MB | 256 MB |
| Frames Server 2008 | Transition | DVD | Dark, with the glass of Frames 7 | 16,384 MB | 1,024 MB |

Take the 64-Bit Edition for a workstation with little disk, and one of the servers for a rack. A program that asks for Frames XP or newer runs on all three.

## Getting one and installing it

1. Buy the medium from a Programmer: an Apprentice sells the first two, a Journeyman the third ([](jsc:computer_villagers)). The abandoned buildings do not have them.
2. Put it in its drive, and start the computer from it ([](jsc:boot_menu)).
3. Follow the installer. The first two have the pages of Frames XP ([](jsc:frames_setup_95_xp)), and Server 2008 those of Frames 7 ([](jsc:frames_setup_7_10_11)).
4. When it says "Setup is finished.", take the medium out and restart.

The Itanic speaks a language of its own, IA-64, and the programs of Frames are made for x86. It runs them all the same, but slower: at 15 percent of their speed on the first Itanics, and at half from the later Itanic 2 on ([](jsc:processors)). These editions have no system sounds, so they start in silence.

> [!DEFINE] Frames XP 64-Bit Edition
> Frames XP for the Itanic, from the Legacy era: 2,048 MB on the disk and 256 MB of memory.

> [!DEFINE] Frames Server 2003
> Frames for servers with Itanics, from the Legacy era: 4,096 MB on the disk and 256 MB of memory.

> [!DEFINE] Frames Server 2008
> Frames for servers with Itanics, from the Transition era: 16,384 MB on the disk and 1,024 MB of memory.

## The roles of a server

A role is something the computer does for the others of the network. You do not switch a role on: the computer has it once the program that does the work is on it. {{table}} shows what gives it one.

Table: What gives a computer a role

| What is on it | The role |
| --- | --- |
| A database engine, such as IQL Server | Database Server |
| A Mirror Server | Mirror Server |
| A folder shared with the network | File Server |
| The Messenger Service | Messenger Server |
| A program of yours put in as a service with `sc` | Web Server when it answers on a port, Application Server when it does not |
| Another program that serves the network, such as a shop or a pool | A role of its own |

> [!DEFINE] Role
> What a server does for the other computers of the network, such as keeping a database or sharing files.

## Manage Your Server, on Server 2003

Server 2003 opens a window at each start: "Manage Your Server". It lists the roles this computer has, each with a line on how it stands, such as how many databases an engine keeps, and a link that opens the program behind it.

1. To give the server a new role, click "Add or remove a role". The Command Prompt opens with the search for the server programs of the Mirror written in it ([](jsc:software_verbs)).
2. Install one of them, or share a folder ([](jsc:file_explorer)).
3. Open the window again: the new role is on the list.

At the right stand links to Services, the Settings, the name of the computer, the firewall, the Help and the Task Manager. Tick "Don't show this page when I log on" if you do not want the window at each start. It is still in the Start menu, by its name.

> [!DEFINE] Manage Your Server
> The window Frames Server 2003 opens on, with the roles of the server and the programs that look after them.

## Initial Configuration Tasks, on Server 2008

Server 2008 opens on "Initial Configuration Tasks" instead: a list of what a new server still needs, each line with how it is set now. A click on a line opens the place where you change it.

Table: The three parts of the list

| Part | What it holds |
| --- | --- |
| Say what this computer is | The day and the hour, the network and its address, and the computer's name. |
| Keep it up to date | Whether updates are on, and the Mirror they come from. |
| Make it do something | The roles it has, Remote Desktop and the firewall. |

"Do not show this window at logon" keeps it from coming back, and "Close" puts it away.

> [!DEFINE] Initial Configuration Tasks
> The window Frames Server 2008 opens on: what a new server still needs, beside how it is set now.

## If something goes wrong

> [!PROBLEM] The installer says "Frames Server 2003 is built for IA-64 processors; this machine's processor is x86."
> This computer has no Itanic. Install a desk edition on it instead ([](jsc:editions_compared)).

> [!PROBLEM] The installer of Frames XP says it is built for x86 processors, and that this machine's is IA-64.
> The computer has an Itanic. Use one of the three editions of this page.

> [!PROBLEM] Manage Your Server says "This server has been given no role yet."
> Nothing on this computer serves the network. Install a program that does, or share a folder.

> [!SEE] jsc:editions_compared, jsc:workstation_computers, jsc:processors
