---
section: disks_and_partitions
order: 32
icon: jsc:disk_vaultis_trench_20m
---
# Snapshots

A snapshot keeps a partition as it is at one moment, so that you can return to it when something goes wrong: a file changed by mistake, an update you regret, items corrupted ([](jsc:corruption_and_the_defrag)). Only two file systems keep them ([](jsc:partitions)): btrfs, which Fedora installs itself on from the Standard on, and ZFS, which FreeBSD and Solarix 10 and later use. Take one before you change something you may want back.

Rolling back returns the files as they were: changed ones go back, deleted ones return, and new ones go. The items are another matter, since an item is never in two places. The corrupted ones come back good, as many as the partition held at the time; those you took out since stay out, and those you put in stay in.

A snapshot is taken at once and weighs nothing. Later it weighs what only it keeps: the old version of each file you changed or deleted since, and a good copy of each item corrupted since. That takes room on the disk. Delete a snapshot you no longer need, to give the room back. A partition keeps 64 snapshots at most.

> [!DEFINE] Snapshot
> A partition kept as it was at one moment, sharing everything that did not change since.

## btrfs, on Linux

btrfs subvolume snapshot takes one under a path you name. The rollback waits for the next start: set-default picks the snapshot, and the machine mounts it as / when it starts again.

```session
{"lines": [{"prompt": "[player@fedora ~]$ ", "text": "btrfs subvolume snapshot / /.snapshots/day4", "typed": true}, {"text": "Create a snapshot of '/' in '/.snapshots/day4'"}, {"prompt": "[player@fedora ~]$ ", "text": "btrfs subvolume list /", "typed": true}, {"text": "ID 256 gen 1842 top level 5 path root"}, {"text": "ID 257 gen 1842 top level 5 path home"}, {"text": "ID 258 gen 1842 top level 5 path .snapshots/day4"}, {"prompt": "[player@fedora ~]$ ", "text": "btrfs subvolume set-default 258 /", "typed": true}], "look": "jsc:guide/terminal/bash", "title": "Fedora"}
```

btrfs filesystem du -s shows what a snapshot keeps, and in Exclusive what only it keeps: the room that deleting it gives back. btrfs subvolume delete deletes one, by its path. Another partition is named by its device, such as /dev/sdb1.

## ZFS, on FreeBSD and Solarix

zfs snapshot takes one of a pool, named after an at sign, and zfs rollback returns to it at once. While later snapshots are kept, rollback refuses, and -r lets them go.

```session
{"lines": [{"prompt": "root@freebsd:~ # ", "text": "zfs snapshot zroot/usr/home@day4", "typed": true}, {"prompt": "root@freebsd:~ # ", "text": "zfs list -t snapshot", "typed": true}, {"text": "NAME                    USED  AVAIL  REFER  MOUNTPOINT"}, {"text": "zroot/usr/home@day4       0B      -  41.2G  -"}, {"prompt": "root@freebsd:~ # ", "text": "zfs rollback zroot/usr/home@day4", "typed": true}], "look": "jsc:guide/terminal/sh", "title": "FreeBSD"}
```

The system's own pool is zroot on FreeBSD and rpool on Solarix; another is named by its partition's label. zfs destroy deletes a snapshot. On Solarix, the Snapshots tab of ZFS Administration does the same in a window, with Take Snapshot and Roll Back.

## If something goes wrong

> [!PROBLEM] The disk fills up after a snapshot.
> It keeps the old version of every file you changed or deleted since. Delete the snapshots you do not need.

> [!PROBLEM] You rolled back, and the items you had taken out did not return.
> They are where you took them. A snapshot brings back only the items that were corrupted.

> [!PROBLEM] The command says the partition is not btrfs.
> Only btrfs and ZFS keep snapshots. Name the partition by its device if it is not the root.

```command
id: jsc:command/linux/btrfs
```

```command
id: jsc:command/freebsd/zfs
```

> [!SEE] jsc:zfs_mirrors, jsc:corruption_and_the_defrag
