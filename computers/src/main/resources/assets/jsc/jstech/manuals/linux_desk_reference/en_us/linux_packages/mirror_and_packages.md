---
section: linux_packages
order: 293
---
# The Mirror and the packages on it

The Mirror is the network's package server: the place apt, dnf and the installers fetch programs and desktops from. It is the Mirror Server, a program on one of the network's computers, and it holds only what you brought to it ([](jsc:mirror_servers)). Without one, a Linux still runs, and you install programs from their own discs with install ([](jsc:programs)).

A Linux computer reaches the Mirror over the network, by its data cable or by Wi-Fi. When a Mirror answers, the boot of a computer prints "Found package mirror on" and the name of the Mirror's computer.

## Making a Linux computer the Mirror

Any computer from the Legacy on will do. The Mirror Server takes 128 MB of disk, and each package it holds takes room besides.

1. Find the disc of the Mirror Server, in an abandoned building or at a Programmer ([](jsc:mirror)). Put it in a drive joined to the computer, and type install mirror-server.
2. Put the disc of your distribution in the drive, and type mirror upload to see what it carries.
3. Type mirror upload and the repository, as in mirror upload debian. The distribution's desktops come with it, and a part of its programs.
4. Do the same with the disc of each program you want on the network.

The repository is debian for Debian, Ubuntu and ChromoOS, mint for Linux Mint, fedora for Fedora, arch for Arch Linux and CachyOS, gentoo for Gentoo and nixos for NixOS.

Type mirror at any time to see what it holds, and mirror missing debian to see what it lacks and where to get it. It worked when apt search, on another computer of the network, lists the packages.

## What there is to install

The tables below list everything Linux can install, once the Mirror holds it. The name in the first column is the one you type after install. Programs that come with every desktop, such as Files and the settings, are not in them.

The era is the oldest one that runs the program. The memory is what it holds on a Legacy computer. A newer one holds more: twice as much on a Transition computer, 4 times on a Standard one, 8 times on an Advanced one and 16 times on an Exa one.

A desktop is what gives a distribution its windows ([](jsc:desktops)).

Table: Desktops

| Command | Program | Disk and RAM | From the era |
| --- | --- | --- | --- |
| `kde-plasma` | KDE Plasma | 256 MB disk, 80 MB RAM | Legacy |
| `gnome` | GNOME | 192 MB disk, 72 MB RAM | Legacy |
| `cinnamon` | Cinnamon | 160 MB disk, 56 MB RAM | Standard |
| `cde` | CDE | 32 MB disk, 8 MB RAM | Legacy |

These work at the prompt, or help you write programs.

Table: At the prompt, and for writing programs

| Command | Program | Disk and RAM | From the era |
| --- | --- | --- | --- |
| `vim` | Vim, an editor | 8 MB disk, 4 MB RAM | Legacy |
| `emacs` | Emacs, an editor | 24 MB disk, 12 MB RAM | Legacy |
| `screenfetch` | screenfetch, the system's identity with its logo | 4 MB disk, 1 MB RAM | Legacy |
| `scc` | Σ Compiler | 4 MB disk, 2 MB RAM | Legacy |
| `sgsc` | Σ# Compiler | 8 MB disk, 16 MB RAM | Legacy |
| `sigma` | Sigma Runtime, a service that runs Σ# programs | 12 MB disk, 24 MB RAM | Legacy |
| `virtualcode` | Virtual Studio Code | 128 MB disk, 48 MB RAM | Legacy |
| `exposure` | Exposure, an editor | 192 MB disk, 64 MB RAM | Legacy |
| `knot` | Knot, for versions of your files | 48 MB disk, 32 MB RAM | Legacy |
| `postie` | Postie, which tries a server's routes | 90 MB disk, 64 MB RAM | Standard |
| `framer` | Framer, which runs Frames programs | 140 MB disk, 64 MB RAM | Legacy |

These are the programs of every day, and the games. They need a desktop.

Table: For every day

| Command | Program | Disk and RAM | From the era |
| --- | --- | --- | --- |
| `chrome` | Chromo, a browser | 120 MB disk, 96 MB RAM | Standard |
| `messenger` | Midsoft Messenger | 48 MB disk, 32 MB RAM | Legacy |
| `exceed` | Exceed, a spreadsheet | 64 MB disk, 64 MB RAM | Legacy |
| `paint` | Paint | 48 MB disk, 32 MB RAM | Legacy |
| `ark` | 67ark, the archiver | 24 MB disk, 16 MB RAM | Legacy |
| `soundfoundry` | Soundfoundry, for music | 4 MB disk, 16 MB RAM | Legacy |
| `teampeeker` | TeamPeeker, for a partner's screen | 40 MB disk, 48 MB RAM | Legacy |
| `mines` | Minesweeper | 16 MB disk, 1 MB RAM | Legacy |
| `solitaire` | Solitaire | 16 MB disk, 1 MB RAM | Legacy |
| `snake` | Snake | 8 MB disk, 1 MB RAM | Legacy |
| `kubiki` | Kubiki | 8 MB disk, 1 MB RAM | Legacy |

These look after the network and the machines on it. Some go only on the kind of computer named beside them.

Table: For the network and its machines

| Command | Program | Disk and RAM | From the era |
| --- | --- | --- | --- |
| `mirror-server` | Mirror Server | 128 MB disk, 64 MB RAM | Legacy |
| `insights` | Storage Insights | 64 MB disk, 64 MB RAM | Legacy |
| `studio` | Pattern Studio | 96 MB disk, 24 MB RAM | Legacy |
| `planner` | Craft Planner | 64 MB disk, 64 MB RAM | Legacy |
| `craftmgr` | Crafting Manager | 128 MB disk, 32 MB RAM | Legacy |
| `workshop` | Workshop | 64 MB disk, 16 MB RAM | Legacy |
| `automgr` | Automation Manager | 64 MB disk, 96 MB RAM | Legacy |
| `remotectl` | Remote Control | 48 MB disk, 48 MB RAM | Legacy |
| `gatewaymgr` | Gateway Manager | 96 MB disk, 32 MB RAM | Legacy |
| `borderlink` | Nouvell BorderLink | 24 MB disk, 4 MB RAM | Legacy |
| `clustermgr` | Cluster Manager | 96 MB disk, 96 MB RAM | Legacy |
| `backup` | Backup Console | 48 MB disk, 32 MB RAM | Legacy |
| `litho` | Midsoft Lithography, for the chain's machines | 2 MB disk, 1 MB RAM | Legacy |
| `beacon` | Beacon, a dashboard of the network | 96 MB disk, 240 MB RAM | Transition |
| `courier-play` | Courier, one job on many machines | 60 MB disk, 64 MB RAM | Transition |
| `courier-tower` | Courier Tower | 90 MB disk, 128 MB RAM | Transition |
| `harborer` | Harborer, for containers | 160 MB disk, 64 MB RAM | Transition |
| `harborer-desktop` | Harborer Desktop | 220 MB disk, 256 MB RAM | Transition |
| `helmsman` | Helmsman, containers over many machines | 180 MB disk, 256 MB RAM | Transition |
| `helmsman-dashboard` | Helmsman Dashboard | 40 MB disk, 128 MB RAM | Transition |
| `slurry` | Slurry, the supercomputers' queue | 12 MB disk, 16 MB RAM | Legacy |
| `weather` | Weather | 24 MB disk, 48 MB RAM | Legacy |
| `seisview` | Seismic Viewer | 64 MB disk, 128 MB RAM | Legacy |
| `isms` | IQL Server Management Studio | 128 MB disk, 128 MB RAM | Legacy |
| `sqldev` | Prophet IQL Developer | 128 MB disk, 128 MB RAM | Legacy |
| `prophet` | Prophet Reactive Console | 96 MB disk, 64 MB RAM | Legacy |
| `nextgre` | Nextgre Planner Studio | 96 MB disk, 96 MB RAM | Legacy |

These run in the background and serve the network, most of them on a server.

Table: For a Mainframe or a server

| Command | Program | Disk and RAM | From the era |
| --- | --- | --- | --- |
| `iqlengine` | Midsoft IQL Server, an engine | 32 MB disk, 24 MB RAM | Legacy |
| `nextgreiql` | NextgreIQL, an engine | 32 MB disk, 48 MB RAM | Legacy |
| `youriql` | Prophet YourIQL, an engine | 32 MB disk, 24 MB RAM | Legacy |
| `prophetdb` | Prophet Database, an engine | 64 MB disk, 96 MB RAM | Legacy |
| `autoeng` | Automation Engine | 32 MB disk, 64 MB RAM | Legacy |
| `backupsvc` | Backup Service | 48 MB disk, 32 MB RAM | Legacy |
| `msgsvc` | Messenger Service | 48 MB disk, 8 MB RAM | Legacy |
| `knothub` | KnotHub, for shared Knot repositories | 64 MB disk, 16 MB RAM | Legacy |
| `sfserver` | Soundfoundry Server | 32 MB disk, 16 MB RAM | Legacy |
| `loadbal` | Load Balancer | 32 MB disk, 16 MB RAM | Legacy |
| `predcache` | Predictive Cache | 32 MB disk, 128 MB RAM | Legacy |
| `integrity` | Integrity Monitor | 32 MB disk, 32 MB RAM | Legacy |
| `datacomp` | Data Compressor | 32 MB disk, 64 MB RAM | Legacy |
| `miningpool` | Mining Pool | 32 MB disk, 32 MB RAM | Transition |
| `stakingpool` | Staking Pool | 32 MB disk, 32 MB RAM | Transition |
| `opensouk` | OpenSouk, a market | 96 MB disk, 64 MB RAM | Standard |

These are for the coins of this world ([](jsc:teracoin)).

Table: For Teracoin and Ethera

| Command | Program | Disk and RAM | From the era |
| --- | --- | --- | --- |
| `wallet` | Crypto Wallet | 32 MB disk, 64 MB RAM | Transition |
| `miner` | Blockwright miner | 16 MB disk, 8 MB RAM | Transition |
| `miningpanel` | Mining Panel | 48 MB disk, 48 MB RAM | Transition |
| `stakingpanel` | Staking Panel | 48 MB disk, 48 MB RAM | Transition |
| `lightkeep` | Lightkeep, Ethera's validator | 24 MB disk, 16 MB RAM | Transition |
| `shopmgr` | Shop Manager | 40 MB disk, 32 MB RAM | Standard |

These train models, run them, or use a quantum computer ([](jsc:ai_frameworks)).

Table: For artificial intelligence and research

| Command | Program | Disk and RAM | From the era |
| --- | --- | --- | --- |
| `neuralmgr` | Neural Manager | 16 MB disk, 16 MB RAM | Legacy |
| `neurosim` | NeuroSim, a framework | 2 MB disk, 2 MB RAM | Legacy |
| `lantern` | Lantern, a framework | 8 MB disk, 16 MB RAM | Legacy |
| `theia` | Theia, a framework | 32 MB disk, 64 MB RAM | Transition |
| `espresso` | Espresso, a framework | 128 MB disk, 256 MB RAM | Standard |
| `tensorstream` | TensorStream, a framework | 512 MB disk, 512 MB RAM | Standard |
| `pylantern` | PyLantern, a framework | 1,024 MB disk, 1,024 MB RAM | Advanced |
| `opencompute` | OpenCompute, for graphics cards of any maker | 64 MB disk, 32 MB RAM | Transition |
| `tensorserve` | TensorServe, a service for models | 256 MB disk, 256 MB RAM | Standard |
| `vserve` | vServe, a service for models | 256 MB disk, 512 MB RAM | Advanced |
| `quizkit` | Quizkit, for quantum computers | 512 MB disk, 1,024 MB RAM | Exa |

The Mirror also serves the ready-made websites, whose packages start with ores- ([](jsc:websites)), CachyOS Hello for CachyOS, and what players publish ([](jsc:sigma_publish_mirror)). A player's program written in Sigma# needs the Sigma Runtime first: apt install sigma.

## How long an install takes

An install takes the program's size divided by 8 MB a second, and a newer computer is faster: 2 times on a Legacy one, 3 times on a Transition one, 4 times on a Standard one, 8 times on an Advanced one and 16 times on an Exa one. It never takes less than 3 seconds or more than 90 seconds. Removing a program takes a fifth of the time that installing it takes.

## If something goes wrong

> [!PROBLEM] E: could not resolve mirror:// - connect this computer to a network with a Mirror
> No Mirror answers. Check that the computer is on the network, and that the Mirror's computer is on. If the network has no Mirror yet, make one of its computers the Mirror, as above.

> [!PROBLEM] unable to locate package
> The Mirror does not hold it yet. Upload the disc it comes on: mirror missing debian says which.

> [!PROBLEM] The message says the program "only installs on" another kind of computer.
> Install it there. The tables name the computer beside the program.

> [!PROBLEM] this computer cannot store installed programs
> This computer has no store for installed programs. Install the program on a computer with a disk.

> [!SEE] jsc:apt, jsc:dnf, jsc:mirror, jsc:mainframes
