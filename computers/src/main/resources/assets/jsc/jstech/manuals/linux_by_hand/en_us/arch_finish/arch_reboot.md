---
section: arch_finish
order: 316
icon: jsc:cd_rom
---
# Checking and rebooting

Before it reboots, the installer checks that the new system can start. If a part is missing, the machine lists what is missing, and it refuses to reboot until you add the part.

When the check passes, the installer copies the new system onto the disk that holds /mnt. Then the machine reboots into it. The copy also takes the file system table you wrote, the boot list, the name you chose, and the programs you asked for with pacman -S.

1. Type exit and press [[Enter]]. The prompt shows the live medium again.
2. Type umount -R /mnt and press [[Enter]]. It prints nothing.
3. Type reboot and press [[Enter]].

It worked when the screen says "Installation complete. Rebooting into the new system ...". The computer runs its self-test, GRUB shows Arch Linux, and the system comes up at a prompt with the name you gave the machine. From now on it starts from its own disk, so you can take the CD out.

{{table}} shows what the check looks for.

Table: What the check looks for

| Missing part | The message it prints |
| --- | --- |
| The base system | `no base system installed (pacstrap)` |
| The file system table | `no filesystem table (genfstab -U /mnt >> /mnt/etc/fstab)` |
| The boot loader | `no bootloader (grub-install)` |
| The boot list | `nothing for the bootloader to start (grub-mkconfig -o /boot/grub/grub.cfg)` |

The boot images are not on this list. If the server setting Every step of Arch is on, the list also checks the hardware clock and the machine's name ([](jsc:arch_clock_and_name)).

If a part is missing, the reboot stops and lists what is missing:

```session
{"lines": [{"prompt": "root@archiso ~ # ", "text": "reboot", "typed": true}, {"text": "The new system will not boot:"}, {"text": "  - no bootloader (grub-install)"}, {"text": "  - nothing for the bootloader to start (grub-mkconfig -o /boot/grub/grub.cfg)"}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

After a refusal, do each listed step, in this chapter, and then reboot again.

## What to do next

Your Arch Linux starts at a prompt, with no windows. From here you can install a desktop ([](jsc:install_a_desktop)) and other programs with pacman ([](jsc:arch_pacman_in_system)), once the computer is on a network with a Mirror. The chapter [The shell](jsc:shell) teaches the prompt itself.

## If something goes wrong

> [!PROBLEM] The screen says "reboot: you are inside the new system. exit first."
> You are still inside the new system. Type exit, then reboot.

> [!PROBLEM] The screen says "The new system will not boot:" and lists the missing parts.
> Do each listed step, then reboot again.

> [!PROBLEM] The screen says "The installation could not be written to the disk (no space or no disk)."
> The disk that holds /mnt has less than 2,048 MB free, or it is no longer in the computer. Put the disk back, or move items off it, then type reboot again.

> [!SEE] jsc:when_reboot_refuses
