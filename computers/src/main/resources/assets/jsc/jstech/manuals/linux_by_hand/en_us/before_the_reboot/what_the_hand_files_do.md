---
section: before_the_reboot
order: 330
---
# Which typed files reach the installed system

Much of a hand install happens in the live shell, in files you type or edit: the table, the name, the kernel, the bootloader's list. The installed system does not get all of them. The reboot checklist records the steps you ran, and on Gentoo it also reads the table you wrote.

While you work, the files you type go under the new system's root folder in the live session: /mnt on Arch, and /mnt/gentoo on Gentoo.

## What reaches the disk

Table: What the installation copies to the disk

| File | Copied to the disk? |
| --- | --- |
| The machine's name | Yes: the name you chose. |
| The packages you asked for | Yes. |
| `/etc/fstab` | Yes: the table of what to mount. |
| `/etc/portage/make.conf` | Yes: the build options (Gentoo). |
| `/boot/grub/grub.cfg` | Yes: the bootloader's list. |
| The kernel file you installed (/boot/vmlinuz-6.11.5-gentoo-x86_64 on Gentoo, /boot/vmlinuz-linux on Arch) | No: the installed system has its own, below. |
| Any other file you wrote | No: write it again once the system runs. |

Then the installation lays down the system's own files, the same whatever you typed. Its kernel stands there as /boot/vmlinuz, and the small system it starts with as /boot/initrd.img.

You can read the copied files on the system you installed. Type cat /etc/fstab, or cat /boot/grub/grub.cfg, and you find what you wrote by hand. Take care not to delete those two: the system needs both to start ([](jsc:after_reboot_checks)).
