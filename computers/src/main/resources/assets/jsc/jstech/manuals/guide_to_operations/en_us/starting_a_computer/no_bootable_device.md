---
section: starting_a_computer
order: 9
icon: jsc:floppy_disk
---
# When nothing will boot

Sometimes the firmware finds nothing it can start. Then it says so on the screen and waits for you. The words depend on the era of the motherboard.

{{table}} shows what the screen says.

Table: What the screen says

| Era | What the screen says |
| --- | --- |
| Vintage | "Non-system disk or disk error", then "Replace and press any key when ready". |
| Legacy and Transition | "DISK BOOT FAILURE, INSERT SYSTEM DISK AND PRESS ENTER". |
| Standard and Advanced | "No bootable device found", then "Press any key to enter Setup". |

When a disk holds a system missing a file it needs to start (its boot loader, its kernel, or another of the files the real system could not start without), that system's own complaint replaces the firmware's text and names the file. The screen then adds "Put in an installation medium and install over it to repair."

A system's files can all be deleted, after the warning the system gives. One the system does not need to start takes away what it did: without the shell there is no desktop, without the network driver no network, without the video driver only the basic display, without the sound files no sound, without a drive's driver no drive, and without a program's files the program does not open. Installing the system or the program again puts the files back.

The screen lists each disk and drive it knows. When there are more than it can show, the last line says how many more there are. An empty list says "No disk and no drive is attached to this computer."

The hint reads "Insert installation media and press Enter, or DEL for Setup". Press any other key, and the screen says Entering Setup and opens the Setup ([](jsc:setup_utility)).

1. Put an install medium into a drive that is joined to the computer.
2. Press Enter on this screen to start from it, or press DEL to go to the Setup.
3. Follow the installer ([](jsc:installing)).

Table: Which drive reads which medium

| Medium | Drive that reads it |
| --- | --- |
| Floppy Disk | Floppy Drive. |
| CD-ROM | CD Drive, DVD Drive or Blu-ray Drive. |
| DVD-ROM | DVD Drive or Blu-ray Drive. |
| USB Flash Drive | Dock Station, or the USB port on the front of a case from the Transition on. |

## If something goes wrong

> [!PROBLEM] The screen says that no bootable device was found.
> No disk has a system yet, and no install medium is in a drive. Put one in ([](jsc:installing)).

> [!PROBLEM] A medium is in a drive, but the screen does not list it.
> The medium is in the wrong kind of drive, or the drive is not joined to the computer. See {{table:-1}} ([](jsc:drives)).

> [!PROBLEM] The screen says "No disk and no drive is attached to this computer."
> Join a drive, or a disk, to the computer ([](jsc:drives)).

> [!SEE] jsc:installing, jsc:drives, jsc:boot_menu
