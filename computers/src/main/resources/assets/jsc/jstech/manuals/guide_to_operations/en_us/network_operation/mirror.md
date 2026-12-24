---
section: network_operation
order: 105
icon: jsc:server
---
# The Mirror

The Mirror is where the computers of your network get packages by name, with no disc in a drive: programs, desktops, updates, the apps of your phones, and what players publish. A network has a Mirror once one of its computers runs the Mirror Server program. It serves what you bring to it and nothing else, so filling it is how your network gets its software.

> [!DEFINE] The Mirror
> The package service of a network: one or more Mirror Servers, each serving the packages it holds.

## Your first Mirror

Any computer of the Legacy era or later can be the Mirror, the Mainframe too, on Linux, Frames, a BSD or Solarix. The program takes 128 megabytes (MB) of disk and 64 MB of random-access memory (RAM).

1. Find the disc of the Mirror Server, in an abandoned building ([](jsc:abandoned_buildings)) or sold by a Programmer ([](jsc:computer_villagers)), and put it in a drive joined to the computer ([](jsc:drives)).
2. Type install mirror-server at the computer's prompt.
3. Put in the drive the disc of the system your computers run. It carries the system's desktops, a part of its programs, and its boot image.
4. Type mirror upload to see what the disc can bring, then name the repository, as in mirror upload arch. A repository is the packages of one system, and has a short name ({{table}}).
5. Type mirror alone to see how much of each repository the mirror holds, and what it is still filling. When it is done, install by name on any computer of the network, with that computer's own package manager ([](jsc:programs)).

The other programs of a system come on discs of their own: put each in the drive and upload it the same way. The Mirror answers while its computer is on. A network can have several, and each computer finds what any of them holds.

On a computer with a desktop, you do the same in the window of the Mirror Server, which has its own page ([](jsc:mirror_servers)).

Table: The repositories, by the name the command takes

| Name | Whose packages |
| --- | --- |
| `debian` | Debian, Ubuntu and ChromoOS |
| `mint` | Linux Mint |
| `fedora` | Fedora |
| `arch` | Arch Linux and those that use pacman |
| `gentoo` | Gentoo |
| `nixos` | NixOS |
| `freebsd`, `openbsd`, `netbsd` | Each of the BSDs |
| `solarix` | Solarix |
| `pkux` | PK-UX |
| `midsoft` | Every Frames |
| `quince` | Quince OS X and the systems after it |
| `boot` | The boot images, to start and install a computer over the network ([](jsc:network_boot)) |

At the prompt of that computer, the `mirror` command does everything the window does.

Table: The mirror command, on the computer that runs the Mirror Server

| Command | What it does |
| --- | --- |
| `mirror` | Shows each repository, how much of it the mirror holds, and what it is filling now. |
| `mirror upload` | Lists what the disc in the drive and the computers of the network can bring. |
| `mirror upload arch` | Brings what the disc carries of that repository. |
| `mirror upload arch desk` | Brings what the computer named desk installed of it. |
| `mirror sync mirror.lighthouse.fed` | Copies what another mirror holds and this one lacks. With no address, it asks the last one again. |
| `mirror restore` | Restores a whole repository from its backup tape in a tape library. |
| `mirror missing arch` | Lists the packages the repository lacks, and where to get each. |
| `mirror new alex` | Makes ppa/alex, a repository where the players of the network publish. |

## What players publish

You publish a package of your own with the sgpack command: build it with sgpack build, then publish it with sgpack publish. It goes into the first players' repository of the network that lets you publish. Publishing a name that is already there replaces that package, which is how you release a fix. Take a package back with sgpack unpublish.

## If something goes wrong

> [!PROBLEM] could not resolve mirror://
> This computer is not on a network with a Mirror. Connect it to one, or start a Mirror Server on your network.

> [!PROBLEM] unable to locate package
> The Mirror does not hold that package yet. Type mirror missing and the repository, on the mirror, to see where to get it. Check the name too: each system names its packages its own way.

> [!PROBLEM] the Mirror Server is not serving
> Its computer is on no network, or the service is stopped. Join its data cable, and start the service again.

> [!PROBLEM] it stopped filling a repository: this computer's disk may be full
> Every package takes room on the mirror's disk. Free some, or give the computer a larger disk, then upload again: only what is still missing is copied.

> [!PROBLEM] no disc in this computer's drives carries packages of that repository
> Put in the drive the disc of a system of that repository, or of a program that runs on it.

> [!PROBLEM] no Mirror Server of this network keeps a player's repository you may publish to
> Make one with mirror new and a name, on the mirror.

> [!PROBLEM] this is not a package
> Build the package with sgpack build first.

> [!SEE] jsc:mirror_servers, jsc:programs, jsc:network_boot
