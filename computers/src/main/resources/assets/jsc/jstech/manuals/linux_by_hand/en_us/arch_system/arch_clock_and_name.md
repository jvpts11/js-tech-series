---
section: arch_system
order: 312
icon: jsc:cd_rom
---
# The clock and the machine's name

Two settings make the new system yours: the clock and the machine's name. You may leave both out: the reboot asks for them only when the server setting Every step of Arch is on ([](jsc:installing)). It is still worth naming the machine here, since the name is what the other computers of your network see.

The command hwclock --systohc copies the system's clock into the hardware clock, so the time is kept while the computer is off.

> [!DEFINE] hardware clock
> The clock on the motherboard, which keeps the time while the computer is off.

1. Type hwclock --systohc and press [[Enter]]. It prints nothing.
2. Type echo jarch > /etc/hostname, with your own name in place of jarch, and press [[Enter]].
3. Type hostname and press [[Enter]]. It prints the name you chose.

You can also name the machine in one step, with hostname and the name: hostname jarch.

Table: The rules for the machine's name

| Rule | What it says |
| --- | --- |
| Length | At most 15 characters. |
| First character | A letter or a digit. |
| Other characters | Letters, digits and hyphens. |
| Not allowed | Dots, underscores and spaces. |

The name goes with the new system when the install finishes. The installed machine keeps it, and the network shows it. Its prompt shows it too: with the name above, it reads player@jarch ~ %.

## If something goes wrong

> [!PROBLEM] The screen says "hostname: you cannot change the host name of the live medium".
> You are on the live medium, not in the new system. Step in with arch-chroot /mnt first ([](jsc:arch_chroot)).

> [!PROBLEM] The screen says "hostname: the specified hostname is invalid".
> The name breaks a rule in the table, or it has more than one word. Use letters, digits and hyphens, at most 15 characters, starting with a letter or a digit.

> [!PROBLEM] You wrote /etc/hostname, but hostname still prints archiso.
> The name in the file breaks a rule in the table, or the file was written outside the new system. The echo line does not check the name: write it again by the rules, inside the new system.

> [!SEE] jsc:arch_mkinitcpio
