---
section: get_programs
order: 80
icon: jsc:cd_rom
---
# Mirror Servers and software sources

A Mirror Server is a program on a server that hosts repositories of packages for the network, so its computers install by name with no media ([](jsc:programs)). It runs on Linux, Frames and the BSDs, from the Legacy era on. A mirror starts empty and fills as you bring it what you find in the world, or copy it from another mirror. The Mirror's own page says how to start your first one, at a prompt ([](jsc:mirror)).

> [!DEFINE] Mirror Server
> The server program that hosts the network's repositories of packages, filled from media, from other mirrors and from tapes.

## The window

Its table lists each repository it hosts: the packages of a system, a maker's updates, a store, boot images, or a players' repository. Each row says how complete the repository is against everything that system has, and its last change. Click a row to open it: you can search the missing packages and filter them by section, and each missing package says where to get it, on which media of the network it is, or that only media carry it.

## Filling a mirror

- Upload from media... copies into a repository what the disc in the server's drive carries, or what a computer of the network installed from media. The disc of a system carries every desktop of it and a part of its programs; the disc of a program, that program. The dialog says how many packages are new to the mirror and how complete it is after.
- Sync from... copies a repository from another mirror, of your network or of a federated one, by its address, as `mirror.lighthouse.fed`. Sync now asks it again later, and Sync the N, in an open row, copies only what is missing. A mirror that others may sync serves them the same way.
- Restore from tape... restores a whole repository at once from a backup tape of a complete mirror. Such tapes are found in abandoned datacenters; load one in a tape library linked to the network. The packages already in the mirror are not read again.

Stop ends what the mirror is doing.

## Players' repositories

New repository... makes a repository for programs players publish in Sigma#. Give it a name, say who may publish to it, and whether other mirrors may sync it. The dialog shows the source line each system adds to install from it. Virtual Studio publishes into it, and a player who adds the source gets its programs and their updates from the package manager.

## Where a computer installs from

With no sources listed, a computer asks the Mirror Servers of its network. So does an installer: it offers the desktops they hold, and the firmware starts over the network the boot images they hold ([](jsc:network_boot)). To ask others, list them in the system's own sources:

Table: The sources of each system

| System | Where its sources are |
| --- | --- |
| Debian, Ubuntu, Mint | `/etc/apt/sources.list`, one `deb http://host/...` line each |
| Arch | the `Server =` lines of `/etc/pacman.d/mirrorlist` |
| Gentoo | the `GENTOO_MIRRORS="http://host/gentoo"` line of `/etc/portage/make.conf` |
| FreeBSD | the repository files of `pkg` |
| Frames | `pckmgr source list`, `pckmgr source add <name> <address>`, `pckmgr source remove <name>` |

`apt update` prints a Hit line for each source that answered and an Err line for one that did not, and says how many of the system's packages each holds and where the rest come from.

On Linux Mint, Software Sources picks the mirrors in a window. Its Official Repositories page lists the mirrors of your network and of the federated ones, fastest first, each with how complete it is; click the Main or the Base field, then a mirror, to use it. Optional components adds the source code and the debug symbols, and Update the cache reads the sources again.

> [!DEFINE] Software Sources
> Linux Mint's window that picks the mirrors the package manager installs from.

## If something goes wrong

> [!PROBLEM] The Mirror Server says it is not running on this computer.
> Start it from the server's services, or open it again.

> [!PROBLEM] A package says only media carry it.
> No mirror of the network has it yet. Find its disc in the world and upload it, or sync from a mirror that has it.

> [!PROBLEM] apt update prints Err for a source.
> Nothing answered at that address. Check the name in the sources, and that the mirror's server is running.

> [!PROBLEM] Restore from tape says no tape is in a tape library.
> Load the tape of a complete mirror in a tape library linked to the network first.

> [!SEE] jsc:programs, jsc:mirror, jsc:websites
