---
section: shell_commands
order: 256
---
# Disks, swap and snapshots

These commands show how the disks of a computer are divided, give a partition a file system, show the swap, and keep snapshots. You need them for a second disk, for a computer with no desktop, or to see why the memory is short. Each system has its own, already installed: what a partition and a file system are is on [](jsc:partitions).

## Linux

lsblk lists the disks with their partitions in a tree, each with its size and the folder it is in; lsblk -f shows each one's file system instead. fdisk -l prints each disk's partition table in full. Neither changes anything. To make, resize or delete partitions, use the KDE Partition Manager or Disks on a desktop ([](jsc:disk_tools_of_each_system)).

To format a partition at the prompt:

1. Type lsblk and find the partition, such as sdb1, the first of the second disk.
2. Take what you want to keep out of it, because formatting erases all of it.
3. Type the mkfs of the file system you want and the partition, as in mkfs.ext4 /dev/sdb1.
4. Type lsblk -f to see its new file system.

```command
id: jsc:command/linux/fdisk
```

```command
id: jsc:command/linux/lsblk
```

Each mkfs formats one partition with the file system in its name, and refuses the one the system runs from. ext4 is the usual one for Linux ([](jsc:file_commands)), btrfs the one that keeps snapshots, and vfat, exfat and ntfs the ones Frames reads too.

```command
id: jsc:command/linux/mkfs.ext3
```

```command
id: jsc:command/linux/mkfs.ext2
```

```command
id: jsc:command/linux/mkfs.xfs
```

```command
id: jsc:command/linux/mkfs.btrfs
```

```command
id: jsc:command/linux/mkfs.vfat
```

```command
id: jsc:command/linux/mkfs.exfat
```

```command
id: jsc:command/linux/mkfs.ntfs
```

free -h shows the memory and the swap, swapon --show the swap partitions, and top what is running and how much of it is in the swap ([](jsc:swap)). btrfs takes and keeps a btrfs partition's snapshots ([](jsc:snapshots)).

```command
id: jsc:command/linux/free
```

```command
id: jsc:command/linux/swapon
```

```command
id: jsc:command/linux/top
```

```command
id: jsc:command/linux/btrfs
```

## FreeBSD and Solarix

gpart show prints the partition tables. zfs takes, lists and rolls back the snapshots of a ZFS pool, and zpool scrubs a pool and shows what its mirror repaired ([](jsc:zfs_mirrors)). Solarix has the last two as well, from Solarix 10 on. swapinfo and sysctl vm.swap_total show the swap.

```command
id: jsc:command/freebsd/gpart
```

```command
id: jsc:command/freebsd/zfs
```

```command
id: jsc:command/freebsd/zpool
```

```command
id: jsc:command/freebsd/swapinfo
```

```command
id: jsc:command/freebsd/sysctl
```

## OpenBSD and UNIX

On OpenBSD, fdisk prints the Master Boot Record and disklabel -h the system's own partitions inside it. On UNIX System V, fdisk opens a menu that makes and deletes partitions and sets the active one, the one the machine starts from. Nothing is written until you choose Exit.

```command
id: jsc:command/openbsd/fdisk
```

```command
id: jsc:command/openbsd/disklabel
```

```command
id: jsc:command/unix/fdisk
```

## If something goes wrong

> [!PROBLEM] mkfs says the partition is mounted and it will not make a filesystem there.
> It is the one the system runs from, or its swap. Format another, or start the computer from a live medium.

> [!PROBLEM] mkfs says the file does not exist and no size was specified.
> There is no partition of that name. Type lsblk, and give one it lists: a partition ends in a number, as sdb1 does.

> [!PROBLEM] A new disk is in lsblk with no partition under it.
> It is blank. Make a partition on it with your desktop's disk tool first ([](jsc:disk_tools_of_each_system)).

> [!PROBLEM] btrfs says a partition is not a btrfs filesystem.
> Only btrfs partitions keep snapshots. lsblk -f shows the file system of each.

> [!PROBLEM] zfs says the dataset does not exist.
> Name the pool as zpool status shows it: zroot for the system's own.

> [!SEE] jsc:partitions, jsc:disk_tools_of_each_system, jsc:file_commands
