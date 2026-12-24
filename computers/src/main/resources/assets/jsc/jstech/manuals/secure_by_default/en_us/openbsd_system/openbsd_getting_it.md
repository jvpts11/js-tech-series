---
section: openbsd_basics
order: 401
---
# The machine, the CD and the sets

OpenBSD runs on a Personal Computer, a server or a Mainframe of the Legacy or a newer era. The machine needs a disk with 1,024 MB free, at least 12 MB of memory, and a CD Drive joined to it for the installer.

## Where the CD comes from

OpenBSD ships on a CD, as the systems of the Legacy do. The Programmer, a villager, sells the systems of each era, the Legacy's from the second level of his trades ([](jsc:computer_villagers)). Each Programmer offers a system picked by chance among its era's, so you may have to ask more than one. The abandoned buildings of the Legacy hold another system, Frames XP, so do not look for this one there. One CD installs as many computers as you like.

You may not need the CD at all: a computer on a network whose Mirror holds the system's boot image starts its installer over the network ([](jsc:network_boot)).

## The sets

The system comes in five sets: files the installer copies onto the disk. The CD holds them all; the installer can also fetch them from the Mirror of the network the computer stands on.

Table: The sets

| Set | What it holds | Left out |
| --- | --- | --- |
| `bsd` | The kernel. | Always installed. |
| `bsd.rd` | The kernel that repairs a system. | Saves its room. |
| `base75.tgz` | The base system. | Always installed. |
| `comp75.tgz` | The compiler and its tools. | Saves its room, and make goes with it. |
| `man75.tgz` | The manual's pages. | Saves its room, and man and apropos go with it. |

> [!DEFINE] Set
> One of the files an OpenBSD install is made of: the kernel, the base system, the compiler, the manual. You choose which ones the installer copies.

> [!SEE] jsc:installing, jsc:mirror, jsc:openbsd_installer
