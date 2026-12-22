---
section: linux_packages
order: 293
---
# The Mirror and the packages on it

The Mirror is the network's package server. It holds the programs and desktops that apt and dnf fetch. It is a Mirror Server, a program on one of the network's computers, and it holds what you brought to it ([](jsc:mirror_servers)). A Linux computer reaches it through its data cable. The Guide to Operations has its own page on the Mirror ([](jsc:mirror)).

## Making a Linux computer the Mirror

1. Put the disc of the Mirror Server in a drive joined to the computer, and type install mirror-server.
2. Put the disc of your distribution in the drive, and type mirror upload to see what it carries.
3. Type mirror upload and the repository, as in mirror upload debian. The distribution's desktops come with it, and a part of its programs.
4. Do the same with the disc of each program you want on the network.

Type mirror at any time to see what it holds, and mirror missing debian to see what it lacks. If you see "could not resolve mirror://", check that its computer is on.

When a Mirror answers, the boot of a computer prints "Found package mirror on" and its name.

## What there is to install

The table lists the programs that apt and dnf offer on Linux, once the Mirror holds them. For each one it gives the disk it takes, the memory it holds while it runs, and the oldest era that can run it. The name in the first column is the one you type after install. Programs that come with every system, such as the Files program and the settings, are not in the table.

Table: Programs the Mirror offers to Linux

| Command | Program | Disk and RAM | Minimum era |
| --- | --- | --- | --- |
| `kde-plasma` | KDE Plasma desktop | 256 MB disk, 224 MB RAM | Legacy |
| `gnome` | GNOME desktop | 192 MB disk, 256 MB RAM | Legacy |
| `cinnamon` | Cinnamon desktop | 160 MB disk, 160 MB RAM | Standard |
| `vim` | Vim editor | 8 MB disk, 4 MB RAM | Vintage |
| `emacs` | Emacs editor | 24 MB disk, 12 MB RAM | Vintage |
| `screenfetch` | screenfetch, the system's identity with its logo | 4 MB disk, 1 MB RAM | Vintage |
| `sgsc` | Sigma# compiler | 8 MB disk, 16 MB RAM | Legacy |
| `scc` | Sigma compiler | 4 MB disk, 2 MB RAM | Vintage |
| `sigma` | Sigma runtime, a background service | 12 MB disk, 24 MB RAM | Legacy |
| `mirror-server` | Mirror Server | 128 MB disk, 64 MB RAM | Legacy |
| `mines` | Minesweeper | 16 MB disk, 1 MB RAM | Vintage |
| `solitaire` | Solitaire | 16 MB disk, 1 MB RAM | Vintage |
| `snake` | Snake | 8 MB disk, 1 MB RAM | Vintage |
| `ark` | 67ark, the archiver | 24 MB disk, 16 MB RAM | Vintage |
| `paint` | Paint | 48 MB disk, 32 MB RAM | Vintage |
| `soundfoundry` | Soundfoundry, for music | 4 MB disk, 16 MB RAM | Legacy |
| `exceed` | Exceed, the sheet of cells | 64 MB disk, 64 MB RAM | Vintage |
| `messenger` | Midsoft Messenger | 48 MB disk, 32 MB RAM | Vintage |
| `knot` | Knot, the repository tool | 48 MB disk, 32 MB RAM | Vintage |
| `insights` | Storage Insights | 64 MB disk, 64 MB RAM | Vintage |
| `planner` | Craft Planner | 64 MB disk, 64 MB RAM | Vintage |
| `autoeng` | Automation Engine, a service | 32 MB disk, 64 MB RAM | Vintage |
| `msgsvc` | Messenger Service, a service | 48 MB disk, 8 MB RAM | Vintage |
| `iqlengine` | IQL engine, Mainframe only | 32 MB disk, 24 MB RAM | Vintage |
| `nextgreiql` | NextgreIQL engine, Mainframe only | 32 MB disk, 48 MB RAM | Legacy |
| `youriql` | Prophet YourIQL engine, Mainframe only | 32 MB disk, 24 MB RAM | Legacy |
| `prophetdb` | Prophet Database engine, Mainframe only | 64 MB disk, 96 MB RAM | Vintage |

The numbers are the game's own, not exact requirements. A program installs only on a computer that has the disk and the hardware for it. The install time is the program's size divided by 8 MB a second, multiplied by the era's factor: 1 on Vintage, 2 on Legacy, 3 on Transition, 4 on Standard, 8 on Advanced, 16 on Exa and 32 on Singularity. The time stays between 3 and 90 seconds.

Removing a program takes a fifth of the time that installing takes. Programs that players publish to the Mirror install the same way. A player's program written in Sigma# needs the Sigma# runtime first: apt install sigma. Publishing is described in [](jsc:sigma_publish_mirror).

## If something goes wrong

> [!PROBLEM] E: could not resolve mirror:// - connect this computer to a network with a Mirror
> Connect the computer's data cable to the network. If the network has no Mirror yet, make one of its computers the Mirror, as above.

> [!PROBLEM] unable to locate package
> The Mirror does not hold it yet. Upload the disc it comes on: mirror missing debian says which.

> [!PROBLEM] this computer cannot store installed programs
> This computer has no store for installed programs. Install the program on a computer with a disk.

> [!SEE] jsc:apt, jsc:dnf, jsc:mirror, jsc:mainframes
