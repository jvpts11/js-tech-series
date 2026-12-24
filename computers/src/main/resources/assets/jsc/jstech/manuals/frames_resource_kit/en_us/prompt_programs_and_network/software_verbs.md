---
section: prompt_programs_and_network
order: 244
---
# Installing and removing programs

You can install and remove programs at the prompt without opening a window. A program reaches the computer in two ways: from its own medium, such as a disc in a drive joined to the computer, or from the Mirror, the network's package service ([](jsc:programs)). install works from a medium, on every system. pckmgr works from the Mirror, on the Frames editions.

> [!DEFINE] Mirror
> The network's package service, which offers programs that you can install.

> [!DEFINE] Package
> A program that the Mirror offers, ready to fetch and set up.

Table: Verbs for programs

| Verb | Words after it, and what it does |
| --- | --- |
| `programs (apps)` | No words. Lists the programs installed on this computer, each with its id. |
| `store (available)` | No words. Lists every program there is to install, with the line that installs it. |
| `install` | A program's name. Installs the program from its medium. |
| `uninstall` | A program's name. Removes an installed program. |
| `pckmgr` | install, remove, search, list, update or source, and a name. Works from the Mirror, on the Frames editions only. |

## Installing from a medium

The media of programs lie in the chests of abandoned buildings ([](jsc:abandoned_buildings)), and a Programmer sells them ([](jsc:computer_villagers)).

1. Put the program's disc in a drive joined to the computer ([](jsc:drives)).
2. Type install, a space and [[Tab]]: the prompt offers the programs that the discs in the drives hold.
3. Press [[Enter]]. The line says Setting up, the program and the medium, and a percentage climbs.
4. Leave the disc in until the line says that the program is installed.

[[Ctrl]]+[[C]] cancels a setup that is running, and then nothing is installed. The computer sets up one program at a time. Once a program is installed, open it from the desktop, or type its name if it works at the prompt.

store does not look at your computer: it lists every program, those that your system or your hardware cannot run too. install tells you when that is the case, and why.

```command
id: jsc:command/mc_dos/programs
```

```command
id: jsc:command/mc_dos/install
```

```command
id: jsc:command/mc_dos/store
```

```command
id: jsc:command/mc_dos/uninstall
```

## pckmgr on the Frames editions

pckmgr fetches packages from the Mirror, with no disc at all. It comes with every Frames. What it needs is a network with a Mirror Server on it, which somebody has to install and fill first ([](jsc:mirror)). MC-NET calls the same manager netgetter. MC-DOS has no manager: it installs programs from media only.

Table: Verbs of pckmgr

| Verb | What it does |
| --- | --- |
| `install NAME` | Fetches and sets up a package. |
| `remove NAME` | Uninstalls a package. |
| `search [text]` | Finds the packages that the Mirror offers. With no text, it lists what is offered. |
| `list [--available]` | Lists the installed packages, or everything on offer with --available. |
| `update` | Brings the installed packages to the current build. |
| `source list` | Lists the Mirrors this computer asks, in order. source add, a name and an address puts one in; source remove and its name takes it out. |

A package marked community was published by another player ([](jsc:sigma_publish_mirror)). With no source listed, pckmgr asks the Mirror Servers of its own network, which is what most computers need.

```command
id: jsc:command/frames/pckmgr
```

## screenfetch on the Frames editions

screenfetch is a small program for the Frames editions. Once you install it, typing screenfetch at the Command Prompt prints the logo of Frames, with a summary of your machine beside it: the system, its kernel, its uptime, its packages and its shell.

```command
id: jsc:command/frames/screenfetch
```

## fetch from Frames 7 on

Frames 7 and every edition after it come with fetch, with nothing to install. Typing fetch takes the whole Command Prompt and turns the logo of Frames in three dimensions, shaded with characters, beside who is signed in and a readout of the machine. Any key gives the prompt back.

```command
id: jsc:command/frames/fetch
```

## If something goes wrong

> [!PROBLEM] no such program: NAME
> Type programs or store to see the names, and check the spelling.

> [!PROBLEM] NAME needs its install disc in a linked drive
> Put the program's own disc in a drive joined to this computer ([](jsc:drives)). Without the disc, get the program from the Mirror with pckmgr install.

> [!PROBLEM] NAME needs Transition hardware or newer. This computer is Legacy.
> The program is newer than the computer. Install it on a computer of the era the message names ([](jsc:eras)).

> [!PROBLEM] NAME runs on one system, not on another.
> The program was not made for this system. The message names the ones it runs on.

> [!PROBLEM] could not resolve mirror://
> The computer is not on a network with a Mirror. Connect it to one ([](jsc:mirror)).

> [!PROBLEM] unable to locate package NAME, or No package matches NAME.
> The Mirror of your network does not hold it. Type pckmgr search with no text to list what it offers.

> [!PROBLEM] pckmgr: this verb needs a package name
> Type a package name after install or remove.

> [!PROBLEM] This computer is still setting up NAME.
> Wait for that setup to end, or cancel it with [[Ctrl]]+[[C]].

> [!PROBLEM] NAME needs 200 MB free on the disk. There are 40 MB.
> Free some space on the disk, or use a larger disk.

> [!SEE] jsc:programs, jsc:mirror, jsc:programs_by_name
