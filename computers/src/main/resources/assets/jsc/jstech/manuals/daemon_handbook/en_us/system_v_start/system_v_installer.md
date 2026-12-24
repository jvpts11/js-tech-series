---
section: system_v_start
order: 350
---
# The installer

You install UNIX System V from its floppy, with the System V installer. It asks two things, the disk and the name of the computer, then copies the system onto the disk. It fills the terminal, with a banner in reverse video at the top the whole way through.

You need a computer of the Vintage era or newer, a Floppy Drive in it or linked to it, and a disk with at least 10 MB of free space. The floppy has no recipe: look for it in the chests of the abandoned buildings, or buy it from the Programmer ([](jsc:installing)). When you finish, the disk holds UNIX System V, and the computer starts it after the reboot.

1. Put the System V floppy in the Floppy Drive, turn the computer on, and choose the floppy in the firmware's Setup or in its Boot Menu ([](jsc:firmware)).
2. On the settings page, press [[Up]] or [[Down]] to choose the disk.
3. Type the name of the computer. It appears after "Computer name:".
4. If the disk already holds a system, press [[1]] to erase it or [[2]] to keep it. With room for both, it is kept unless you say otherwise.
5. Press [[Enter]] to go on, and wait for the copy. Closing the monitor does not stop it.
6. On the last page, take the floppy out and press [[Enter]] to reboot. The computer starts UNIX System V.

```drawing jsc:installer 97 The installer asks for the disk, at the terminal.
{"system":"jsc:unix","page":"welcome","zoom":2}
```

{{table}} shows the three pages. The line at the bottom of each says which keys work there.

Table: The three pages

| Page | What it shows |
| --- | --- |
| Settings | The question of the disk, the list of disks and the name of the computer. |
| Copy | Four steps, each with done, copying or waiting beside it: Base system, Utilities, On-line help and Manual pages. |
| Done | The name, the space used and, when you installed beside a system, the boot order. |

The settings page asks "Choose the disk to install the UNIX System V on:" and shows each disk on a line. A line starts with the number of the disk's slot and its label, and ends with what it holds, or "Nothing", and its free space.

> [!DEFINE] Disk slot
> The place in the computer where a disk sits. The installer shows the place as a number.

[[F3]] on this page leaves the installation, and nothing has been written yet.

## Beside another system

A disk that already holds a system asks you first: "<disk label> holds <what it holds>. What should happen to it?" The arrow marks the choice that is taken.

{{table}} shows the two choices.

Table: Your choice on a disk that holds a system

| Choice | What happens |
| --- | --- |
| `1  Erase <disk> and install the UNIX System V` | The disk is wiped, and the new system goes on it alone. |
| `2  Install the UNIX System V beside <what it holds>` | The new system goes on the same disk, next to the old one. This choice is dimmed when the disk has no room for it. |

> [!WARNING] The first choice erases everything on the disk, not only the old system.

UNIX has no menu that asks which system to start: the computer starts the active partition, or the one you choose in the firmware's Boot Menu ([](jsc:two_systems_on_a_disk)).

## If something goes wrong

> [!PROBLEM] The settings page says "No room here. Erase this disk, or choose another."
> The disk has too little free space for the system. Choose another disk from the list, with at least 10 MB free.

> [!PROBLEM] The settings page says "No disk in this machine has room for it."
> Put in a disk with at least 10 MB free, then start from the floppy again.

> [!PROBLEM] The computer starts its old system, and not the floppy.
> Its disk is ahead of the floppy in the boot order. Restart it, and choose the floppy in the Boot Menu ([](jsc:firmware)).

> [!SEE] jsc:installpkg, jsc:firmware, jsc:two_systems_on_a_disk
