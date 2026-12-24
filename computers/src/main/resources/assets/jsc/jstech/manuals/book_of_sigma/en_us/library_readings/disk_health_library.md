---
section: library_readings
order: 458
---
# DiskHealth: what happened to the disks

A program can read the health of its machine's drives as the Defrag reads it: whether a disk died, how much of it is corrupted, its bad sectors, and when a Defrag pass last ended on it. With that, it can warn you while there is still something to save. You read it through DiskHealth, a built-in type of System.Machine: write using System.Machine.\*; at the top of the file. DiskHealth came with Sigma# 3 ([](jsc:sigma_version_three)).

{{table}} shows the members of DiskHealth. You ask Of and All of the type itself, and each disk they give has the rest.

Table: DiskHealth members

| Member | What it gives |
| --- | --- |
| `DiskHealth.Of(drive)` | The health of the disk in that drive, named by its letter as "C", in either case, or null when no disk is there. |
| `DiskHealth.All()` | A List with the health of every drive with a disk in it, in letter order. |
| `DiskHealth.Drive` | The drive's letter. |
| `DiskHealth.Dead` | True when the disk died and holds nothing any more. |
| `DiskHealth.DamagePercent` | How much of what the disk holds is corrupted, from 0 to 100. |
| `DiskHealth.BadSectorsPercent` | How much of the disk bad sectors have taken, from 0 to 100. |
| `DiskHealth.CorruptedItems` | How many corrupted items and files wait on the disk for the Defrag. |
| `DiskHealth.LastDefragTick` | The world tick a Defrag pass last ended on the disk, which you compare with Time.Tick, or -1 when none has. |

Run the Defrag as soon as a disk shows corrupted items. A disk with over 50% of damage gets bad sectors, and one with over 90% dies ([](jsc:corruption_and_the_defrag)).

> [!DEFINE] Bad sector
> A part of a disk that no longer holds what is written to it. Each Defrag pass mends a quarter of those left.

These lines go inside a method of a program, and name each disk that needs the Defrag:

```sgs Health.sgs
foreach (DiskHealth disk in DiskHealth.All()) {
    if (disk.CorruptedItems > 0) {
        Console.PrintLine(disk.Drive + ": run the Defrag");
    }
}
```

## If something goes wrong

> [!PROBLEM] DiskHealth.Of gives null.
> No disk is in that drive. Check the letter with Computer.Disks(), whose Mount is the drive's letter.

> [!PROBLEM] The program stops and says there is nothing here to reach into.
> It read a member of the null that DiskHealth.Of gave. Compare the answer with null first.

> [!PROBLEM] DiskHealth.LastDefragTick gives -1.
> No Defrag pass has ended on that disk on this machine. A pass run on another computer does not count.

> [!SEE] jsc:corruption_and_the_defrag, jsc:disks, jsc:computer_info
