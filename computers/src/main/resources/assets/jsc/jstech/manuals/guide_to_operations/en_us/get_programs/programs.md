---
section: get_programs
order: 79
icon: jsc:cd_rom
---
# Programs

A program is software that does one job for you, such as drawing a picture, playing a game or keeping a list of files. Every system comes with some programs, and you can install others. Each program has a name, runs on some kinds of system, and needs some disk space and memory.

> [!DEFINE] Program
> Software that a system runs for you, in a window or at a prompt.

There are two ways to install a program. You can install it from install media: the disc or stick the program ships on, such as a CD (compact disc), a DVD (digital versatile disc) or a USB (universal serial bus) stick. Or you can install it from [the Mirror](jsc:mirror), by name, with no media at all.

## Where to find one

Programs are not crafted. Their install media lie in the chests of the abandoned buildings, each building holding programs of its era ([](jsc:abandoned_buildings)), and a Programmer, a villager, sells them for emeralds, a new era with each level ([](jsc:computer_villagers)). The medium's tooltip says which program it installs.

Look for the era of the program, not of your computer. A program made in the Vintage era comes on a floppy disk even if you put it on an Advanced computer, so that computer needs a Floppy Drive for it.

{{table}} shows the install media of each era.

Table: Install media by era

| Era of the program | Medium | Drive you use |
| --- | --- | --- |
| Vintage | Floppy | Floppy Drive |
| Legacy | CD | CD Drive |
| Transition | DVD | DVD Drive |
| Standard | USB stick for a service that runs in the background, DVD for the rest | Dock Station for the stick, DVD Drive for the disc |
| Advanced and Exa | USB stick for a service that runs in the background, Blu-ray for the rest | Dock Station for the stick, Blu-ray Drive for the disc |

The systems come on the same media, by their era: a Vintage system on a floppy, a Legacy system on a CD, a Transition system on a DVD, and a Standard, Advanced or Exa system on a USB stick. A newer drive reads the discs of the older ones, and the USB port on the front of a case takes a stick too. Read more about the drives on their own page ([](jsc:drives)).

## Installing from media

1. Put the program's install medium in a linked drive of the computer. A linked drive is one joined to it by a peripheral cable, standing against it, or in a bay of its case.
2. At a prompt, type install and the program's name, then press [[Enter]]. The computer answers with a line that starts with Setting up, then the program's name, then from and the medium, such as the floppy or the CD.
3. When the setup ends, start the program: from the desktop's menu, or by typing its name at the prompt.

On a Frames desktop you can also open This PC, double-click the drive with the disc, and double-click its setup.

> [!DEFINE] Desktop
> The graphical face of a system: its windows, icons, menus and the programs you start from it.

You may take the medium out once the program is installed, and use it on another computer: installing does not use it up.

### Programs that come in parts

Some programs open a setup of their own, which asks what you want. The Midsoft IQL Server is an engine, and with it come a studio, an example database and more; Virtual Studio asks which kinds of project you make. Tick the parts you want. The setup says how much of the disk they take and how much is left.

Changed your mind? Run the setup again from the disc. It shows what is installed, and you add the parts you left out or take some off.

At a prompt of Frames, a word after the setup's name does the choosing for you, as {{table}} shows.

Table: What a setup takes at the prompt

| Type | What it does |
| --- | --- |
| `setup /S` | Installs the usual parts and asks nothing. |
| `setup /S /ALL` | Installs every part. |
| `setup /ADD:<part>` | Adds a part to a program that is installed. |
| `setup /REMOVE:<part>` | Takes a part off. |
| `setup /?` | Lists the parts by name. |

On a Quince, you drag the program into Applications instead, and there is nothing to choose.

## Installing from the Mirror

From the Mirror you install by name, and the computer needs a network with one. The Mirror is the network's package service: a Mirror Server on one of its computers, filled from what you find in the world ([](jsc:mirror)). Each computer installs from it with its package manager.

> [!DEFINE] Package
> A program as the network's repository keeps it, ready to install by name.

> [!DEFINE] Package manager
> The program that fetches a package and records what is installed on the computer, such as apt, dnf, pacman, emerge, pkg or pckmgr.

{{table}} shows the package manager of each system, and what to type to install a package.

Table: Package managers by system

| System | Package manager | To install a package |
| --- | --- | --- |
| Ubuntu, Debian, Linux Mint and ChromoOS | `apt` | `apt install <package>` |
| Fedora | `dnf` | `dnf install <package>` |
| Arch Linux and CachyOS | `pacman` | `pacman -S <package>` |
| Gentoo | `emerge` | `emerge <package>` |
| NixOS | `nix-env` | `nix-env -iA nixos.<package>` |
| FreeBSD | `pkg` | `pkg install <package>` |
| OpenBSD | `pkg_add` | `pkg_add <package>` |
| NetBSD | `make` | `make install`, in the package's folder of `/usr/pkgsrc` |
| Solarix, up to 10 | `pkgadd` | `pkgadd -d <package>` |
| Solarix, from 11 | `pkg` | `pkg install <package>` |
| PK-UX | `swinstall` | `swinstall -s <depot> <package>` |
| Frames | `pckmgr` | `pckmgr install <package>` |
| Quince OS X and the systems after it, from the Standard era | `keg` | `keg install <package>` |
| MC-DOS, MC-NET, UNIX System V, NonStop OS, Quince System and Quince OS 9 | None: these systems install programs from media only. | `install <program>`, with its disc in a drive |

Some desktops have a window for it too: Linux Mint its Software Manager ([](jsc:mint_software_manager)), and Quince's later systems the Quince Store ([](jsc:quince_programs)). Droidix has no package manager to type at, and takes its apps from its own store.

Gentoo builds each program from its source code. When the computer has room for the build, the install runs as a script in front of the terminal, and the answer comes later.

## Finding, listing and removing

These commands work at the prompt of every system:

Table: The commands for programs

| Command | What it does |
| --- | --- |
| `programs` | Lists the programs installed on this computer. |
| `store` or `available` | Lists every program that is not preinstalled, one line each, with the install command beside it. |
| `install <program>` | Installs a program from the medium in a linked drive. |
| `uninstall <program>` | Removes a program from this computer, on MC-DOS and Frames. A Unix system removes it with its package manager ([](jsc:software_commands)). |

The store list does not depend on your computer: a program in the list may still refuse to install here, and the install says why. When nothing is left, store answers "nothing else to install".

You can also remove a program on the Programs page of Settings, or with your package manager. On Frames, the pckmgr command has the verbs install, remove, search, list, update and source. The list verb with --available shows every program the Mirror offers, and source says which mirrors it asks ([](jsc:mirror_servers)).

Some programs are services that run on a Mainframe. When you install one there, the service switches on, and the Mainframe keeps a record of its version. Some programs also need an IQL engine on the network ([](jsc:engines)).

You can publish your own packages to the Mirror, for other players to install, with the Sigma package tool ([](jsc:sigma_publish_mirror)).

The programs of the other chapters have their own pages: the Crafting Manager ([](jsc:crafting_manager)), the Pattern Studio ([](jsc:pattern_studio)) and the Workshop ([](jsc:workshop)). The desktop programs follow on the next pages: the Network window, This PC, Files, the Editor, Settings, the System Monitor, the Task Manager, a Calculator, Paint, Exceed, and the games. The books of the series, one for each family of systems, go deeper into install and use ([](jsc:library)).

## Updates

When the Mirror has a newer version of a program you installed, Settings marks it on its Programs page, on every desktop. Under the program's name you read update available, then the new version and the one you have, and its Update button installs the new version. At the top, the page says how many updates the Mirror has. A package another player published again under the same name is an update too.

Your package manager does the same at the prompt. {{table}} shows how each lists the updates, installing nothing, and how it installs them all. Installing updates never brings a program you did not have. On UNIX System V, you see the updates in Settings only. On OpenBSD, syspatch -c lists the patches of the system itself ([](jsc:openbsd_patches)).

Table: The commands for updates

| Manager | Lists them | Installs them |
| --- | --- | --- |
| `apt` | `apt list --upgradable` | `apt upgrade` |
| `dnf` | `dnf check-update` | `dnf upgrade` |
| `pacman` | `pacman -Qu` | `pacman -Syu` |
| `emerge` | `emerge -pvuD @world` | `emerge --update @world` |
| `pkg` | `pkg version -vRL=` | `pkg upgrade` |
| `pkg_add` | `pkg_add -un` | `pkg_add -u` |
| `keg` | `keg outdated` | `keg upgrade` |
| `nix-env` | in Settings only | `nix-env -u` |
| `pckmgr` | in Settings only | `pckmgr update` |

## If something goes wrong

> [!PROBLEM] The install says that the program needs its install disc in a linked drive.
> Put the disc of that program in a linked drive of the same computer, then install again.

> [!PROBLEM] The disc does not go into the drive.
> The drive is of an older kind than the disc. The table above says which drive each era's media take.

> [!PROBLEM] The install says that the program needs a later era of hardware.
> The computer's hardware is older than the program allows. Install it on a newer computer.

> [!PROBLEM] The install says that the program only installs on one kind of computer, such as the Mainframe.
> Install it on the kind of computer the message names.

> [!PROBLEM] The install says there is no free disk space, the processor is too slow or there is not enough video memory.
> The message gives what the computer has and what the program needs, as in "no free disk space: 0 MB of 8 MB". Give it what is missing, then install again.

> [!PROBLEM] The install says could not resolve mirror://.
> Connect the computer to a network with a Mirror ([](jsc:mirror)).

> [!PROBLEM] The install says this system installs programs from install media, not a package manager.
> Put the program's install medium in a linked drive, and install from it.

> [!PROBLEM] The install says unable to locate package, followed by a name.
> The Mirror does not hold that package yet, or the name is another. Look the name up with your package manager's search, and see on the Mirror what is missing ([](jsc:mirror)).

> [!PROBLEM] The install says this computer is still setting up a program.
> Wait for that setup to end before you start another install.

> [!PROBLEM] The install says the installation could not be written to the disk.
> There is no space on the disk, or there is no disk. Free some space, or put a disk in the computer, then install again.

> [!PROBLEM] The install says a program is already the newest version.
> Nothing needs doing: the program is installed and up to date.

> [!SEE] jsc:installing, jsc:the_systems, jsc:drives, jsc:mirror
