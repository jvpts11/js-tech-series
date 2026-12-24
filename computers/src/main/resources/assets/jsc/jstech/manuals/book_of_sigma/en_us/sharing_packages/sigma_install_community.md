---
section: sharing_packages
order: 497
---
# Installing a package other players published

Players can publish packages for anyone on the network. You install one like any other program: with the install command of your system's package manager and the package's name, such as apt install mypkg on a Debian or Ubuntu system ([](jsc:software_commands)), or pckmgr install mypkg on Frames. Your computer has to be on a network with a Mirror that serves it ([](jsc:mirror)).

A package that runs a listing, a file ending in .asm, needs the Sigma Runtime on your computer ([](jsc:sigma_installing)). Without it, the install stops and says to install sigma first. A package of a program built into an .exe or an .app needs nothing more.

The game unpacks each package into a folder of its own, where your system keeps its programs. {{table}} shows where. The folder holds only that package's files, so two packages cannot overwrite each other. The package then shows on the desktop with its icon, and opening it runs the program.

Table: Where a package goes

| System | Folder |
| --- | --- |
| Frames | `C:\Program Files\mypkg` |
| Linux, the BSDs and the UNIXes | `/opt/mypkg` |
| Any other, and a desktop environment on every system | `PROGRAMS`, then the package's name, at the top of the disk |

1. Type the install command of your package manager, with the package's name.
2. Read the answer: installed mypkg 1.0.0 into, and the folder.
3. Open the program from the desktop.

The author's next version comes with your package manager's upgrade, as every program's does.

To remove a package, type the remove command of your package manager, with its name, such as apt remove mypkg. The game deletes the package's folder with everything in it, and answers removed mypkg. What the program itself wrote into that folder goes too, so copy out any file you want to keep.

Is it safe? A package is plain text, and its files stay in its own folder when it is installed. But the program in it can do on your computer whatever a program of yours can, from its files to its Operations on the network. Install what comes from players you trust.

## If something goes wrong

> [!PROBLEM] The install says this system installs programs from install media, not a package manager.
> Install the program from the install media of the system instead ([](jsc:installing)).

> [!PROBLEM] The install says the Mirror's copy of this package is not readable.
> Ask the player who published it to publish it again from a built file.

> [!PROBLEM] The install says mypkg is a Σ# program; install sigma first.
> Install the Sigma runtime on this computer ([](jsc:sigma_installing)), then install again.

> [!PROBLEM] The install says this is an operating system, or an app for telephones.
> A system starts from the firmware, over the network ([](jsc:network_boot)). An app comes from the store of a phone ([](jsc:phone_apps_made)).

> [!PROBLEM] The install says no system disk to install onto.
> Put a system disk in the computer, then install again.

> [!PROBLEM] The install says this system has no folders to install into.
> Check the system disk, then install again.

> [!SEE] jsc:software_commands, jsc:sigma_installing, jsc:sigma_sharing_errors
