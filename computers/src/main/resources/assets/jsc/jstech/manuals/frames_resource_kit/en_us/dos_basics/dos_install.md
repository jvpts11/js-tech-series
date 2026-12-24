---
section: dos_basics
order: 204
---
# Installing MC-DOS

MC-DOS is the Vintage system that works at the prompt ([](jsc:the_systems)). You install it from a medium only: a floppy disk, put in a Floppy Drive. The installer copies the system to a disk you choose, and then the computer starts from that disk.

{{table}} shows what you need.

```table
{"caption": "What you need", "rows": [[{"words": "Computer"}, {"words": "Any with an x86 processor, of the Vintage era or newer ([](jsc:eras))."}], [{"words": "Install medium"}, {"words": "The MC-DOS floppy disk."}], [{"words": "Drive"}, {"words": "A Floppy Drive joined to the computer ([](jsc:drives))."}], [{"words": "Room on the disk"}, {"words": "4 megabytes (MB) free on the disk you install on."}], [{"words": "Random-access memory (RAM)"}, {"words": "1 megabyte (MB) while MC-DOS runs."}]]}
```

In survival, you buy the floppy from a Programmer, who may sell it from the first level on ([](jsc:computer_villagers)). In the creative menu it is in the tab J's Computers - Vintage, which also has a disk with MC-DOS already on it.

The firmware is the program on the motherboard that starts the computer ([](jsc:firmware)).

1. Put the MC-DOS floppy disk in the Floppy Drive.
2. Turn the computer on, press [[F12]] during the self-test, and pick the floppy in the Boot Menu ([](jsc:boot_menu)).
3. Read the page "Welcome to Setup." and press [[Enter]].
4. Move the cursor to a disk with the arrow keys. The line under the list says what Setup does with that disk.
5. Look at the name on the line "Computer name:", type another if you want one, then press [[Enter]].
6. Wait while the bar fills. The page says "Setup is copying MC-DOS to the disk."
7. Read "MC-DOS Setup is complete.", and press [[Enter]] to restart.

{{table}} shows the four pages of Setup.

```table
{"caption": "The four pages of Setup", "heads": ["Page", "Heading on the screen", "Keys at the foot"], "rows": [[{"words": "Welcome"}, {"words": "Welcome to Setup."}, {"literal": "ENTER=Continue  F3=Exit"}], [{"words": "Settings"}, {"words": "Setup will use the following settings:"}, {"literal": "ENTER=Continue  F3=Exit"}], [{"words": "Copy"}, {"words": "Setup is copying MC-DOS to the disk."}, {"words": "none"}], [{"words": "Done"}, {"words": "MC-DOS Setup is complete."}, {"literal": "ENTER=Restart"}]]}
```

The settings page lists the disks of the computer, each with what it holds and what it has free, and starts on the first one with room. A disk that holds nothing is taken whole. On a disk that already holds something, MC-DOS goes in its free space, beside what is there.

As the computer starts, the screen prints a line for each disk, such as Drive C:, and then the version line, MC-DOS Version 1.0. You are then at the prompt ([](jsc:dos_prompt)), and that is how you know it worked.

> [!DEFINE] Firmware
> The program on the motherboard that starts the computer. It runs before any system does.

## If something goes wrong

> [!PROBLEM] Nothing starts from the floppy.
> The Floppy Drive is not joined to the computer, or the firmware does not find it. Join the drive, then check the firmware ([](jsc:firmware)).

> [!PROBLEM] The first page says "No disk in this machine has room for it."
> The computer has no disk, or none with 4 megabytes (MB) free. Put a disk in one of its slots ([](jsc:disks)).

> [!PROBLEM] The screen says "No room here. Erase this disk, or choose another."
> The disk you picked has less than 4 megabytes (MB) free. This Setup has no key that erases a disk, so pick another one with the arrow keys, or press [[F3]] and put in a disk with room ([](jsc:disks)).

> [!PROBLEM] Pressing [[Enter]] does nothing on the settings page.
> The disk picked has no room, or the line "Computer name:" is empty. Pick a disk with room, and give the computer a name.

> [!PROBLEM] Pressing [[F3]] does nothing.
> The copy has begun, and [[F3]] works only before it. Wait for the last page.

> [!PROBLEM] The copy stops, and the screen says "The medium was taken out before the system was written."
> Put the floppy back in the drive and start the installer again. Leave it in until the last page.

> [!SEE] jsc:dos_system_files, jsc:frames_which_machine
