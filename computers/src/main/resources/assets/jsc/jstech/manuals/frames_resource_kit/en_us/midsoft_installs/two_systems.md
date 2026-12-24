---
section: midsoft_installs
order: 200
icon: jsc:cd_rom
---
# Two systems on one computer

A computer can hold more than one system, and you choose which one starts each time you turn it on: Frames XP for an old program and Frames 11 for the rest, or a Frames and a Linux. Why choose, when you can have both?

There are two ways to do it. The easy one is a disk for each system. The other is one disk with a partition for each, which needs some free space on the disk ([](jsc:two_systems_on_a_disk)).

## Installing the second system

1. Put a second disk in the computer ([](jsc:disks)), or leave free space on the first when you install the first system.
2. Start the installer of the second system from its medium ([](jsc:installing)).
3. On its disk page, choose the empty disk or the free space. The installer already proposes the first place that has room.
4. Finish the install, and restart.

The installer leaves the first system where it is, unless you erase its disk or delete its partition yourself. A disk holds up to 16 systems, as long as it has room for each one, and one disk with the old partition table (MBR) has only four partitions.

The system you install last becomes the default, the one the computer starts by itself. To change that, put the other disk first in the boot order of the firmware's Setup ([](jsc:firmware), [](jsc:setup_utility)).

Installing a system that is already on the disk does not add a second copy. It writes the system's own files again and leaves yours, and that is how a damaged system is repaired.

## Choosing one as the computer starts

What asks you depends on the system that starts by default:

Table: What asks which system to start

| The default system | What asks you |
| --- | --- |
| Frames | The Midsoft Boot Manager, when there are two Frames or more. It lists only Frames. |
| Linux | GRUB, which lists every system, the Frames too. |
| FreeBSD, OpenBSD | Their own loader, which starts only their own system. |

So with a Frames and a Linux, let the Linux be the default, and GRUB lists both ([](jsc:midsoft_boot_manager)). Whatever is installed, [[F12]] during the self-test opens the firmware's Boot Menu, which has one line for every system ([](jsc:boot_menu)).

A server can turn the boot managers off, and then the computer starts its default system at once, with no list. The setting is boot.show_boot_menu, in the file jscomputers-server.toml.

> [!DEFINE] Boot manager
> The program that lists the systems on a computer, so you can pick one to start.

> [!DEFINE] Midsoft Boot Manager
> The list of the Frames on a machine, which it shows as it starts when there are two or more.

> [!DEFINE] Boot order
> The order the firmware tries the disks in when the computer starts. The first disk with a system on it starts.

## If something goes wrong

> [!PROBLEM] The computer starts into the wrong system.
> Pick the system you want at the boot manager or in the Boot Menu, or change the boot order in the firmware ([](jsc:firmware)).

> [!PROBLEM] The installer says there is not room for the second system.
> The first one took the whole disk. Install the second on another disk, or make room by shrinking the first one's partition with a disk tool ([](jsc:disk_tools_of_each_system)).

> [!PROBLEM] The computer starts at once, with no list, although it has two systems.
> A Frames lists only other Frames, so use [[F12]] for the rest. If both are Frames, the server's setting boot.show_boot_menu is off.

> [!SEE] jsc:midsoft_boot_manager, jsc:two_systems_on_a_disk, jsc:installing, jsc:firmware
