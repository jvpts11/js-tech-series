---
section: disks_and_partitions
order: 30
icon: jsc:disk_vaultis_trench_20m
---
# The disk tools

A disk tool makes, formats, resizes and deletes the partitions of a disk ([](jsc:partitions)). Most systems bring their own, already installed. They all read the same disks, so they never disagree about them. You need one only to change a disk yourself: an installer prepares the disk it uses ([](jsc:installing)).

{{table}} shows the tools by system.

Table: The tools by system

| System | In a window | At the prompt |
| --- | --- | --- |
| MC-DOS | \- | `FDISK` |
| Frames 95 | \- | `diskpart` |
| Frames XP to 12 | Disk Management | `diskpart` |
| Linux with KDE | KDE Partition Manager | `fdisk -l, lsblk, mkfs` |
| Other Linux desktops | Disks | `fdisk -l, lsblk, mkfs` |
| UNIX System V | \- | `fdisk` |
| FreeBSD | \- | `gpart show` |
| OpenBSD | \- | `fdisk, disklabel -h` |
| Solarix 10 and later | ZFS Administration, for ZFS pools alone | `zpool, zfs` |
| Quince System and Quince OS 9 | Erase Disk, in the Special menu | \- |

FreeBSD's gpart show and OpenBSD's tools only show the disks. On a system with no tool, change the disk from another system, on this computer or with the disk in another one.

Disk Management shows each volume in a list and each disk as a bar. Right-click a volume to format, shrink, extend or delete it, and free space to make a new one. On Frames XP it cannot resize a volume, and it calls the new volume a New Partition.

New Simple Volume is a wizard of three pages. The first asks for the size, between the most and the least the free space allows. The second asks whether to format the volume, and with which file system, label and quick format. The last one, Completing the New Simple Volume Wizard, lists what you chose, and Finish makes the volume. Back and Next move between the pages. Shrink Volume shows the total size before, the room that can be freed, the amount you type, and the total size after. Format and Delete are greyed on the volume the system runs from and on the EFI partition, because those are never formatted or deleted. The KDE Partition Manager keeps your changes as pending operations, and writes them only when you press Apply. Disks shows one disk at a time, with its volumes as a bar.

## What every tool refuses

The partition the running system runs from, and a swap it swaps to, are never deleted or formatted. A partition never shrinks below what it holds, and each file system resizes by its own rules, in the table on [](jsc:partitions): an ext4 partition in use only grows. A disk changes from MBR to GPT, or back, only when it is empty, and a new partition table erases the whole disk.

> [!WARNING] Formatting a partition, deleting it or writing a new table erases what it holds, the items the network keeps there included.

## Making room for a new volume

1. Open Disk Management, or the tool of your system.
2. Right-click the volume, and choose Shrink Volume.
3. Type how many megabytes to free, read the total size after, and press Shrink.
4. Right-click the free space, and make a new volume in it.

## At the prompt

FDISK on MC-DOS and fdisk on UNIX open a menu: make a partition, set the active one, delete one, or show them. diskpart on Frames takes commands at its own prompt: "list disk", "select disk 1", "list volume" for every volume of every disk, "select volume 0" and "detail volume" for the capacity and the free space of the one you picked, then "create partition primary", "format fs=ntfs quick", and "exit". It also has "extend", "shrink", "active", "convert" and "delete partition". On Linux, mkfs.ext4 /dev/sdb1 formats one partition, and refuses the one the system runs from.

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "mkfs.ext4 /dev/sda1", "typed": true}, {"text": "/dev/sda1 is mounted; will not make a filesystem here!"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

## If something goes wrong

> [!PROBLEM] The tool says the volume is in use.
> It is the system's own partition, or its swap. Change it from a live medium or another system.

> [!PROBLEM] Convert to GPT is greyed out.
> The disk still has partitions. Delete them first, or write a new table, which erases the disk.

```command
id: jsc:command/frames/diskpart
```

```command
id: jsc:command/mc_dos/fdisk
```

```command
id: jsc:command/linux/fdisk
```

```command
id: jsc:command/linux/lsblk
```

```command
id: jsc:command/linux/mkfs.ext4
```

```command
id: jsc:command/unix/fdisk
```

```command
id: jsc:command/freebsd/gpart
```

```command
id: jsc:command/openbsd/disklabel
```

> [!SEE] jsc:partitions, jsc:two_systems_on_a_disk
