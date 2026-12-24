---
section: psg_computer_first
order: 2
icon: jsc:mono_i_monitor
---
# Putting it together

1. Have the Preinstaller write the firmware onto your motherboard, as the next section says.
2. Place the case, and open it: its window has a place for each part.
3. Put in the motherboard, the processor and its cooler, the memory, the graphics card, the disk and the power supply ([](jsc:first_computer)).
4. Place the monitor against the case, and the Floppy Drive beside it.
5. Join the case to your energy.

## The firmware

> [!DEFINE] Firmware
> The small program written on the motherboard itself, which tests the parts when you switch the computer on and starts the system from a disk.

A motherboard made at your bench comes with no firmware: the computer powers its fans and nothing more, and its window shows NO FIRMWARE. The Preinstaller writes it: lay the loose board in its Board Fixture before you put it in the case, or put the whole computer in its Cradle. The Preinstaller is a small machine of the chain, made of Vintage materials; its console's screen is a tube screen from the Display Line ([](jsc:computer_making_machines)).

A board you bought or found has its firmware already.

## The first system

Software is never made: a system comes on an install floppy that you find or buy ([](jsc:psg_shortcuts)). The floppy is never used up, so one installs every computer you build.

1. Put the system's floppy in the Floppy Drive.
2. Press the power button on the front of the case.
3. Press [[F12]] while it starts, choose the floppy in the Boot Menu, and follow the installer ([](jsc:installing)).

MC-DOS needs 4 MB of disk and 1 MB of memory; UNIX System V needs 10 MB of disk and 2 MB of memory. The 20 MB disk and the SIMM-4 hold either. Take the floppy out at the end: the computer starts from its own disk, and a prompt waits for you.

## If something goes wrong

> [!PROBLEM] The window says NO FIRMWARE.
> The board has none yet. Take it out and have the Preinstaller write it.

> [!PROBLEM] The switch goes on, but the computer does not run.
> The build is refused: a part does not fit another. The window's checks name it ([](jsc:build_refusals)).

> [!PROBLEM] The computer starts, and says it finds no system.
> The floppy is not in the drive, or the drive does not touch the case and has no cable to it. Join it, and start again ([](jsc:no_bootable_device)).

> [!SEE] jsc:first_computer, jsc:installing, jsc:computer_making_machines
