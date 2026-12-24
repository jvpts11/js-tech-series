---
section: starting_a_computer
order: 9
icon: jsc:floppy_disk
---
# When nothing will boot

Sometimes the firmware finds nothing it can start: no disk with a system, and no medium with an installer. Then it says so on the screen and waits for you. A new computer always does this until you install a system on it, so it does not mean that something broke.

The words depend on the era of the motherboard. {{table}} shows what the screen says.

Table: What the screen says

| Era | What the screen says |
| --- | --- |
| Vintage | "Non-system disk or disk error", then "Replace and press any key when ready". |
| Legacy and Transition | "DISK BOOT FAILURE, INSERT SYSTEM DISK AND PRESS ENTER". |
| Standard, Advanced and Exa | "No bootable device found", then "Press any key to enter Setup". |

The screen lists each disk and drive it knows. When there are more than it can show, the last line says how many more there are. An empty list says "No disk and no drive is attached to this computer."

## What to do

1. Put an install medium into a drive that is joined to the computer ({{table}}). The computer notices it by itself in about a second, and opens the Setup.
2. Pick the medium there and press [[Enter]] to start its installer ([](jsc:setup_utility)).
3. Follow the installer ([](jsc:installing)).

Any key on this screen opens the Setup too, with or without a medium.

Table: Which drive reads which medium

| Medium | Drive that reads it |
| --- | --- |
| Floppy Disk | Floppy Drive. |
| CD-ROM | CD Drive, DVD Drive or Blu-ray Drive. |
| DVD-ROM | DVD Drive or Blu-ray Drive. |
| USB Flash Drive | Dock Station, or the USB port on the front of a case from the Transition on. |

## When a system is broken

A disk can also hold a system that is missing a file it needs to start: its boot loader, its kernel, or another of the files the real system could not start without. That system's own complaint then replaces the firmware's text and names the file, and the screen adds "Put in an installation medium and install over it to repair."

How does a file go missing? A system lets you delete its files, after a warning. One it does not need to start takes away what it did: without the shell there is no desktop, without the network driver no network, without the video driver only the basic display, without the sound files no sound, without a drive's driver no drive, and without a program's files the program does not open. Installing the system or the program again puts the files back, and so does the Rescue Stick ([](jsc:rescue_stick)).

## If something goes wrong

> [!PROBLEM] The screen says that no bootable device was found.
> No disk has a system yet, and no install medium is in a drive. Put one in ([](jsc:installing)).

> [!PROBLEM] A medium is in a drive, but the screen does not list it.
> The medium is in the wrong kind of drive, or the drive is not joined to the computer. See {{table:-1}} ([](jsc:drives)).

> [!PROBLEM] The screen says "No disk and no drive is attached to this computer."
> Join a drive, or a disk, to the computer ([](jsc:drives)).

> [!SEE] jsc:installing, jsc:drives, jsc:boot_menu
