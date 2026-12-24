---
section: sigma_start
order: 406
---
# Installing the compilers and the runtime

Sigma and Sigma# do not come with the computer. You install up to three packages, all made by the Sigma Foundation: the Σ Compiler (scc), the Σ# Compiler (sgsc) and the Sigma Runtime (sigma). A package is installed by its name, the way every program is ([](jsc:programs)).

> [!DEFINE] Σ Compiler
> The package scc, which turns your Sigma source into a listing.

> [!DEFINE] Σ# Compiler
> The package sgsc, which turns your Sigma# source into a listing. The debugger sgdb comes with it.

> [!DEFINE] Sigma Runtime
> The package sigma, which gives the computer the sigma command that runs your listings, and the packaging tool sgpack.

You need the compiler of the language you write in, and nothing else to begin: a computer runs what it compiled by its name, runtime or no runtime ([](jsc:sigma_run)). The runtime is worth having all the same, on every computer that takes it, since the sigma command gives a program more memory, lists what is running and builds for other computers.

The Sigma compiler is the smallest of the three. It is the only one a Vintage computer can hold, because the Sigma# compiler and the runtime need a Legacy computer or later.

{{table}} shows the three packages.

Table: The three packages

| Package | Name | Earliest era | Disk and memory |
| --- | --- | --- | --- |
| `scc` | Σ Compiler | Vintage | 4 MB of disk, 2 MB of memory while it runs |
| `sgsc` | Σ# Compiler | Legacy | 8 MB of disk, 16 MB of memory while it runs |
| `sigma` | Sigma Runtime | Legacy | 12 MB of disk, 24 MB of memory while it runs |

The memory in the table is what each takes on a Legacy computer. As every program does, it takes less on a Vintage one, and twice as much on each era from the Transition on.

On Frames, the edition matters too. Frames 95 can install the Sigma compiler only: the Sigma# compiler and the runtime need Frames XP or later.

There are two ways to install them: from the Mirror, by name, or from the disc the package comes on.

## From the Mirror

The Mirror is the network's package repository: a Mirror Server on one of the network's computers, so your computer must be on a network with one. It serves only what somebody brought to it, so the first time, the disc of each package has to be uploaded there ([](jsc:mirror)).

{{table}} shows how you install from the Mirror.

Table: Installing from the Mirror

| System | Command to type |
| --- | --- |
| Frames | `pckmgr install <name>` |
| Debian and Ubuntu | `apt install <name>` |
| Fedora | `dnf install <name>` |
| Arch | `pacman -S <name>` |
| Gentoo, which builds each package from source | `emerge <name>` |
| FreeBSD | `pkg install <name>` |
| OpenBSD | `pkg_add <name>` |
| Quince OS X and the systems after it | `keg install <name>` |

The name is the package's own name, such as scc or sgsc.

1. Open a prompt: the Command Prompt on Frames, a terminal on the other systems.
2. Type the command of your system with the name scc or sgsc, such as pckmgr install sgsc, and press [[Enter]].
3. Do the same with the name sigma, if your computer is a Legacy one or later.
4. Type the name of the compiler alone, such as sgsc. It answers with its usage line, so it is ready.

## From a disc

MC-DOS, MC-NET, UNIX System V and Quince's first systems install programs from install media only, not from the Mirror, so on a Vintage computer this is the way. The Σ Compiler comes on a floppy, and the other two on a CD. You find the discs in abandoned buildings ([](jsc:abandoned_buildings)), or buy them from a Programmer: a Novice sells the floppies, an Apprentice the CDs ([](jsc:computer_villagers)).

1. Put the disc in a drive joined to the computer: a Floppy Drive for the floppy, a CD Drive for the CD ([](jsc:drives)).
2. At the prompt, type install and the package's name, such as install scc, and press [[Enter]].

## What the prompt gains

Once a package is installed, its command appears at the prompt. The prompt is the line where you type a command, and the system answers there. Each command word is a verb: a word the system knows, such as install or run.

> [!DEFINE] prompt
> The line where you type a command, and where the system answers it.

> [!DEFINE] verb
> A command word the system knows, such as install or run.

Until a package is installed, its verbs do not exist at the prompt. {{table}} shows which package brings each one.

Table: The verbs each package brings

| Package | Verbs |
| --- | --- |
| `scc` | `scc` |
| `sgsc` | `sgsc`, `sgdb` |
| `sigma` | `sigma`, `sgpack` |

sgdb is the debugger ([](jsc:sigma_debugging)), and sgpack packs a program for other players to install ([](jsc:sigma_sharing)).

## If something goes wrong

> [!PROBLEM] "sgsc needs Legacy hardware or later" appears.
> Install the Sigma compiler, scc, on this Vintage computer. Or use a Legacy computer or later.

> [!PROBLEM] "unable to locate package sgsc" appears.
> The Mirror does not hold the package for this computer's system yet. Upload its disc on the Mirror Server ([](jsc:mirror)). On Frames, search for the name with pckmgr search.

> [!PROBLEM] "could not resolve mirror:// - connect this computer to a network with a Mirror" appears.
> Connect this computer to a network with a Mirror, or install from the disc.

> [!PROBLEM] "this system installs programs from install media, not a package manager" appears.
> Put the disc of the package in a drive joined to the computer, and type install and its name.

> [!PROBLEM] "unmet requirements (hardware or free disk space)" appears.
> The computer lacks the era or the free disk space the package needs. Free some disk space, or use a computer of a newer era.

> [!PROBLEM] "this verb needs a package name" appears after pckmgr install.
> Type the name of the package after install, for example pckmgr install scc.

> [!SEE] jsc:programs, jsc:mirror, jsc:sigma_first_program
