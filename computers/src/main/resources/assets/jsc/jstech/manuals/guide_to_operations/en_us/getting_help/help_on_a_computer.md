---
section: getting_help
order: 93
icon: jsc:guide_to_operations
---
# Help on a computer

This manual is not only in your hands: every computer can read it too. On a desktop you read it in the Help program, and at a prompt with a command. Neither has to be installed.

## On a desktop

Every desktop has a Help program, under a name of its own, among its programs. It reads the manuals of the series, and beside them the manual pages of the machine's own commands. It opens on the book of the computer's own system, and the other books follow ([](jsc:library)).

{{table}} shows what the help is called on each desktop.

Table: Help on each desktop

| Desktop | Its Help is called |
| --- | --- |
| Frames 95 | Help |
| Frames XP and 7 | Help and Support |
| Frames 10, 11 and 12 | Get Help |
| KDE | Help Center |
| GNOME and Cinnamon | Help |
| CDE and OpenWindows | Help Viewer |
| CTWM | xman |
| ChromoOS | Explore |
| The Quince System and Quince OS 9 | Help Center |
| Quince OS X and quinceOS | Help Viewer |

## At a prompt

Several commands give you help at a prompt, and which ones you have depends on the system. {{table}} shows where to start.

Table: Which help command to use

| On this system | Type this | What you get |
| --- | --- | --- |
| MC-DOS and MC-NET | `help` | The list of commands, on the whole screen |
| Frames and Linux | `help` | The list of commands, printed as text |
| Linux, UNIX System V and the BSDs | `man ls` | The manual page of the command ls |
| Linux | `info` | Every manual, as a tree of pages |

Type help alone to list the commands, or help and a command's name to see how that command is used. It works on every system except the BSDs ([](jsc:help_command)).

The man command opens the manual page of a command, on Linux and on every Unix: UNIX System V, the BSDs, Solarix, PK-UX, and Quince's systems from Quince OS X on. An entry of this manual opens too, by its name: man graphics-cards reads the entry on graphics cards, as a page of section 7 ([](jsc:man_pages)). When you do not know the name of a command, apropos and a word finds it, and whatis says in one line what a command does ([](jsc:whatis_and_apropos)).

On Linux the info command reads the manuals as a tree of nodes. With no name after it, it opens the directory of every manual. Its keys are these:

Table: Keys of info

| Key | What it does |
| --- | --- |
| `n` | Goes to the next node. |
| `p` | Goes to the previous node. |
| `u` | Goes up to the node above. |
| `l` | Goes back to the node you were at. |
| `Tab` | Picks a link. |
| `Enter` | Follows the picked link. |
| `m` | Goes to a menu item, by its name. |
| `s` | Searches the manuals. |
| `h` | Shows the keys. |
| `q` | Leaves info. |

## Tab at a prompt

At any prompt you type commands at, [[Tab]] finishes the word you have begun, so it is also a way to see what may come next. On an empty line it goes round the commands this computer has. After a command it offers what that command takes: folders after cd, files, packages, services, the other computers of the network, the items the network holds.

When several names fit, press [[Tab]] again for the next one and [[Shift]]+[[Tab]] for the one before. [[Esc]] puts back what you had typed. Linux, the BSDs, UNIX, Quince and MC-NET show the names under the line as you go; Frames and MC-DOS show them one at a time ([](jsc:prompt_window), [](jsc:dos_prompt), [](jsc:shell_prompt)). Nothing is offered that the command would refuse, and when nothing fits the line stays as it is.

## If something goes wrong

> [!PROBLEM] man says "No manual entry for" and a name.
> Check the name. For the entry on graphics cards, type man graphics-cards, not man graphics.

> [!PROBLEM] help does not work on FreeBSD, OpenBSD or NetBSD.
> The BSDs have no help command. Use man instead ([](jsc:man_pages)).

> [!PROBLEM] info does not work on your system.
> info is for Linux only. Use man instead ([](jsc:man_pages)).

> [!SEE] jsc:library, jsc:finding_help_overview, jsc:help_command, jsc:info_keys
