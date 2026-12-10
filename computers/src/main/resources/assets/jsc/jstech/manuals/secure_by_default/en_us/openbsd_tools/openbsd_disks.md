---
section: openbsd_tools
order: 414
---
# The disks: fdisk and disklabel

An OpenBSD disk is laid out twice: the disk's own table, the MBR, gives OpenBSD a part of it, and OpenBSD's label divides that part into its partitions, a to p ([](jsc:openbsd_install_disk)). One tool reads each, and neither changes anything, so you can run both on a disk in use.

{{table}} shows the two tools.

Table: The two tools

| Command | What it shows |
| --- | --- |
| `fdisk wd0` | The disk's MBR: its geometry, and the four entries of its table, OpenBSD's marked with a star when it is the one that starts. |
| `disklabel -h wd0` | OpenBSD's label on the disk: its type, its model, its sectors, and each partition with its size, its offset and its file system. |

Name the disk as the kernel does: wd0 for the first IDE disk, sd0 for the first SATA one ([](jsc:openbsd_boot_log)).

```command
id: jsc:command/openbsd/fdisk
```

```command
id: jsc:command/openbsd/disklabel
```

## If something goes wrong

> [!PROBLEM] fdisk answers usage: fdisk disk.
> It needs the disk to read. Type its name after it, such as fdisk wd0.

> [!SEE] jsc:openbsd_install_disk, jsc:openbsd_swap_net_raid
