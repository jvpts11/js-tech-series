---
section: openbsd_install_steps
order: 403
---
# The disk and how it is laid out

The installer lists the disks it found, wd0, wd1 for IDE disks and sd0, sd1 for SATA ones, and asks Which disk is the root disk?: the disk the system will start from.

```drawing jsc:installer 97 The root disk asked for, the disks found listed above the question.
{"system":"jsc:openbsd","page":"disk","zoom":2,"zoom_y":45}
```

## Whole disk, or beside what it holds

Use (W)hole disk or (E)dit the MBR? decides what happens to what the disk already holds. w takes the whole disk for OpenBSD and erases it. e keeps what is there and puts OpenBSD in the free room beside it, so the disk must have 1,024 MB free.

> [!WARNING]
> w erases every system and every file on the disk.

## The layout

The installer then lays the disk out itself and shows the auto-allocated layout. Enter takes it, a.

Table: The auto-allocated layout

| Partition | What it holds |
| --- | --- |
| `a` | The system, mounted at /, in the FFS file system. |
| `b` | Swap: as much as the memory, but never more than a quarter of the disk. |
| `c` | The whole disk, which no file system uses. |

> [!DEFINE] Partition
> A part of a disk set apart for one use, such as the system or swap. OpenBSD names each by a letter after the disk's name: wd0a is the system's.

When the computer has more disks, the installer asks Which disk do you wish to initialize? for each: done, the default, leaves them as they are.

> [!SEE] jsc:openbsd_installer, jsc:openbsd_disks, jsc:disks_and_partitions
