---
section: shell_software
order: 259
---
# Installing and removing software

A Unix system comes with its commands and little else, so the first thing you do on one is add programs. There are two ways. A package manager brings a package by its name from the Mirror, the network service that keeps them ([](jsc:mirror)). And install sets a program up from its disc in a drive, with no network at all.

Which way to use depends on what you have. With a Mirror on your network, use the package manager. With only a disc, found in an abandoned building or bought from a Programmer, use install ([](jsc:programs)).

## By name, from the Mirror

Each system has a package manager of its own, already installed, and it works on that system only. {{table}} shows them and what you type.

Table: Package managers

| System | Manager | Its verbs |
| --- | --- | --- |
| Ubuntu, Debian, Linux Mint and ChromoOS | `apt` | install, remove, search, list, update and upgrade |
| Fedora | `dnf` | The same verbs as apt, and check-update |
| Arch Linux and CachyOS | `pacman` | \-S to install, -R to remove, -Ss to search, -Q to list, -Syu to upgrade |
| Gentoo | `emerge` | A name to install, --unmerge to remove, --search, --sync and --update @world |
| NixOS | `nix-env` | \-iA to install, -e to remove, -qa to search, -q to list, -u to upgrade |
| FreeBSD | `pkg` | install, delete, search, info, update and upgrade |
| OpenBSD | `pkg_add` | A name to install, pkg_delete to remove, pkg_info to list, pkg_add -u to upgrade |
| Quince OS X and newer | `keg` | install, uninstall, search, list, outdated and upgrade |
| UNIX System V | `none` | No package manager on this system: programs come from their discs |

So apt install vim brings Vim to an Ubuntu computer, and apt remove vim takes it away. Each manager has its own page: apt and dnf in the Linux Desk Reference ([](jsc:apt), [](jsc:dnf)), pacman ([](jsc:arch_pacman_in_system)), pkg ([](jsc:pkg)) and pkg_add ([](jsc:openbsd_packages)).

## From a disc

1. Put the install disc of the program in a drive joined to the computer.
2. Type install and the program's name, such as install screenfetch. The answer says it is setting the program up.
3. Type programs when it is done, and check that yours is there.

store lists every program there is, one line each, with what to type to install it. The list is the same on every computer, so a program in it may still refuse yours, and then install says why.

```command
id: jsc:command/linux/install
```

```command
id: jsc:command/linux/store
```

```command
id: jsc:command/linux/programs
```

## Removing one

Removing software on these systems is the package manager's job, even for a program that came from a disc: there is no uninstall command here, because uninstall is a DOS command. On a desktop, the Programs page of Settings removes one too. If you are not sure how a command got here, type which, and it says whether the system or a package put it there ([](jsc:system_commands)).

## Two that show the system

The screenfetch program prints a short summary of the system beside its logo, with labels such as OS, Kernel, Uptime, Packages and Shell. You install it first, like any program.

> [!DEFINE] screenfetch
> A program that prints your system's logo beside a summary of the machine: its system, kernel, uptime, packages and shell.

```command
id: jsc:command/linux/screenfetch
```

The later systems, NixOS, Linux Mint and CachyOS among them, also come with fetch, with nothing to install. It takes the whole terminal and turns your system's logo in three dimensions, shaded with characters, beside the same kind of summary. Any key gives the terminal back.

> [!DEFINE] fetch
> A program of the systems of the Transition era and after that turns the system's logo in three dimensions beside a summary of the machine, until you press a key.

```command
id: jsc:command/linux/fetch
```

## If something goes wrong

> [!PROBLEM] The install command says no such program.
> The name is not one it knows. store lists them all.

> [!PROBLEM] The install command says the program needs its install disc in a linked drive.
> Put the disc in a drive joined to the computer, then run install again. If your network has a Mirror, the package manager needs no disc.

> [!PROBLEM] A package command says it could not resolve mirror.
> Connect the computer to a network with a Mirror ([](jsc:mirror)).

> [!PROBLEM] A package command says it is unable to locate the package.
> The Mirror does not hold it, or the name is another one. Search for it with the manager's own verb, as in apt search vim.

> [!PROBLEM] The shell says screenfetch is not found.
> Install screenfetch first, then type its name again.

> [!SEE] jsc:programs, jsc:mirror, jsc:apt, jsc:dnf, jsc:arch_pacman_in_system, jsc:pkg
