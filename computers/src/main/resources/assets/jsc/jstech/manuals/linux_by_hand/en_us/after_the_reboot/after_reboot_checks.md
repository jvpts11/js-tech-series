---
section: after_the_reboot
order: 331
---
# What the machine checks when it starts

When the machine starts, it runs the power-on self-test (POST) first. At the end of the test, the machine checks the system disk once, and then it decides what to do next.

The check looks for the files a Linux system cannot start without. A system you have just installed has them all, so you meet this page only if one is deleted later. The machine reads them in order, and stops at the first one that is gone.

Table: The files a Linux system needs to start

| File | What it is |
| --- | --- |
| `/boot/grub/grub.cfg` | The boot loader's list. |
| `/boot/vmlinuz` | The kernel. |
| `/boot/initrd.img` | The small system the kernel starts with. |
| `/sbin/init` | The first program the kernel runs. |
| `/lib/ld-linux.so.2`, `/lib/libc.so.6` | The libraries every program needs. |
| `/bin/sh` | A shell. |
| `/etc/fstab` | The table of what to mount. |
| `/etc/passwd` | The list of accounts. |

{{table}} shows how the machine decides.

Table: How the machine decides

| What the check finds on the disk | What you see | What happens |
| --- | --- | --- |
| Every file is there. | GRUB's menu, and then the system's own start. | The machine starts the system. |
| There is no system on the disk, or its whole boot folder is gone, and no installation medium is in a drive. | The firmware's no-device lines, below. | The machine stops at the self-test and waits. |
| A file of the boot folder is gone, and no installation medium is in a drive. | `error: file '/boot/vmlinuz' not found. Entering rescue mode... grub rescue>`, with the name of the file that is gone. | The machine stops at the self-test and waits, with the repair line below. |
| Another file of the table is gone, and no installation medium is in a drive. | `Kernel panic - not syncing: No working init found.` | The machine stops at the self-test and waits, with the repair line below. |

## The firmware's lines when nothing starts

The lines depend on the look of the machine's firmware, which follows its era. Linux systems start on Legacy machines and later.

{{table}} shows the firmware's look.

Table: The firmware's look

| Firmware look | What the screen shows |
| --- | --- |
| Vintage | "Non-system disk or disk error", then "Replace and press any key when ready" |
| Legacy and Transition | `DISK BOOT FAILURE, INSERT SYSTEM DISK AND PRESS ENTER` |
| Standard, Advanced and Exa | "No bootable device found", then "Press any key to enter Setup" |

When the machine stops with a complaint, the big header on the screen shows the complaint. Without a complaint, the header reads "No bootable device". With a complaint, the screen also shows the line "Put in an installation medium and install over it to repair."

## A machine that stops

A stopped machine keeps its message on the screen, and a monitor you open later still shows it. The machine checks the disk again once a second. It starts again by itself when the disk is whole, or when an installation medium is in a drive.

On a computer of the Standard era or later, try the Rescue Stick first. Its tool Mend the start-up puts the missing files back, and nothing else on the disk changes ([](jsc:rescue_stick)).

Without one, put the system's CD in a drive, and install over the system: go through the steps of this book again, on the same disk. The install puts back every file the system needs, so the machine can start again. The items on the disk stay where they are.

If you take the installation medium out of the drive that the machine started from, the machine restarts, and starts from its own disk if there is a system on it.

> [!DEFINE] Self-test (POST)
> The start-up test that the firmware runs first each time the computer starts, before any system starts.

A computer can also refuse to start for lack of power, which is a different refusal ([](jsc:power_supplies)).

## If something goes wrong

> [!PROBLEM] The screen says "error: file '/boot/vmlinuz' not found", or "Kernel panic - not syncing: No working init found.", and waits.
> A file the system needs is gone from the disk. Mend it with the Rescue Stick ([](jsc:rescue_stick)), or install over the system from an installation medium ([](jsc:installing)).

> [!PROBLEM] The screen shows the firmware's no-device lines and waits.
> The disk has no system, or its folder boot is gone. Install a system on the disk from an installation medium ([](jsc:installing)).

> [!SEE] jsc:firmware, jsc:installing, jsc:two_systems, jsc:disks
