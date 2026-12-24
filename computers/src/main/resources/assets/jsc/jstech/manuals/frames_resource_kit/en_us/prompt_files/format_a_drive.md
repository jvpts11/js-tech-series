---
section: prompt_files
order: 237
---
# Formatting a drive

Formatting erases everything on a drive, so that you can use it again as if it were new: a second disk of the computer, a disk in a Dock Station, or a medium you can write to in its drive ([](jsc:drives)). Use it on a disk whose contents you no longer need. A disk that only lacks room does not need it: delete a few files instead ([](jsc:working_with_files)).

> [!DEFINE] Format
> To erase everything on a drive and prepare the drive again.

> [!DEFINE] Volume
> The disk as the machine sees it, with what is on it.

> [!WARNING] Formatting erases every file on the drive, the system on it if there is one, and the items the network keeps there, and there is no undo. Check the drive letter before you run the line.

1. Type dir and the drive, such as dir D:, and look at what is there.
2. Type format, a space, the drive letter and a colon, such as format D:.
3. Read the warning. It names the drive that will be erased.
4. Type the same line with /y at the end, such as format D: /y, to start the format.

format asks for /y before it does anything. Without it, format prints the warning in red, then the dim line that shows the line to type.

```session
{"lines": [{"prompt": "C:\\> ", "text": "format D:", "typed": true}, {"text": "WARNING: ALL DATA ON DRIVE D: WILL BE LOST!"}, {"text": "Run 'format D: /y' to proceed."}], "look": "jsc:guide/terminal/dos", "title": "MC-DOS"}
```

Table: The messages of format

| Message | What it means |
| --- | --- |
| usage: format <drive>: [/y] | You typed format with no drive. |
| format: invalid drive: NAME | The first word is not a drive letter. |
| format: drive D: drive not ready | No disk is in that drive. |
| format: drive D: not found | This computer has no drive of that letter. |
| format: cannot format drive C: - the running system lives on it | The system disk cannot be formatted from its own prompt. |
| Formatting drive D: ... done | The drive is formatted. The next line says: All data on the volume was erased. |

format erases a drive as it stands. To divide a disk, or to choose its file system, use the disk tool of your system ([](jsc:prompt_partitions)). A new disk needs neither before you install a system on it: the installer prepares it ([](jsc:installing)).

```command
id: jsc:command/mc_dos/format
```

## If something goes wrong

> [!PROBLEM] format says it cannot format drive C:.
> C: holds the running system. To start the computer over from nothing, install a system again and let its installer erase the disk ([](jsc:installing)).

> [!PROBLEM] format says the drive is not ready.
> Put a disk in that drive ([](jsc:drives)), then try again.

> [!PROBLEM] format says the drive is not found.
> No drive of the computer has that letter. This PC on Frames shows each drive with its letter ([](jsc:this_pc)).

> [!SEE] jsc:prompt_partitions, jsc:disks, jsc:drives
