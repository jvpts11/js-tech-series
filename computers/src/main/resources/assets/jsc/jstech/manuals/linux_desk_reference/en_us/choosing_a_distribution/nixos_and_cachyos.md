---
section: choosing_a_distribution
order: 286
---
# NixOS and CachyOS

Two more distributions install from a live desktop, a system you can use straight off its medium before anything is written to a disk. The program that installs them is Calamares, the "Installer" icon on that desktop.

Both take a disk whole, or go beside a system that is there already: choose "Erase disk" or "Install alongside" on the Partitions page. Nothing on the disk changes until you press Install on the Summary page. When it says "All done.", choose "Restart now" and take the medium out.

You get their media as you get any other system's ([](jsc:installing)).

## NixOS

> [!DEFINE] NixOS
> A distribution of the Transition era that builds the whole machine from one file. Every change it makes becomes a generation you can start again at boot.

NixOS comes up at GNOME. The file that says what the machine is, /etc/nixos/configuration.nix, is where you change its name, its programs and its services: write it down, type nixos-rebuild switch, and the machine becomes that ([](jsc:nixos_configuration)).

The boot menu lists the generations, the newest first. Start an older one, and the machine is again what it was then. So a change that went wrong is one restart away from undone ([](jsc:nixos_generations)).

A program you want for yourself, without writing it in the file, comes with nix-env, as in nix-env -iA nixos.vim. No rebuild takes it out.

NixOS has a second disc, which starts at a prompt instead of a desktop, for laying the disk out and writing the file yourself ([](jsc:nixos_by_hand)).

```command
id: jsc:command/linux/nix-env
```

## CachyOS

> [!DEFINE] CachyOS
> A distribution of the Advanced era, on Arch's packages, built for the level of the x86-64 line your processor runs.

> [!DEFINE] CachyOS Hello
> The window CachyOS opens on its first start, to keep it up to date and to show you around it.

CachyOS comes up at KDE Plasma, and its shell is fish. It installs with pacman, as Arch does, from repositories built for each level of the x86-64 line. A newer level runs faster on a processor that has it, and the installer picks the highest one yours runs. Keep that in mind when you move the disk: a system built for a new level refuses to start on an old processor.

CachyOS Hello has buttons to update the system and to install programs. Untick "Show this at start" and it stays away.

```command
id: jsc:command/linux/pacman
```

## If something goes wrong

> [!PROBLEM] The Desktop page of the installer offers only what the system comes with.
> The installer came over the network, from a Mirror with no other desktop. NixOS still brings GNOME, and CachyOS still brings KDE Plasma.

> [!PROBLEM] A program is gone after a restart on NixOS.
> You started an older generation. Restart, and choose the newest one, at the top of the boot menu.

> [!SEE] jsc:nixos_configuration, jsc:chromo_os, jsc:droidix_pc, jsc:distributions
