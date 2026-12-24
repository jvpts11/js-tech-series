---
section: choosing_a_distribution
order: 286
---
# NixOS, CachyOS and Droidix

Two more distributions install from a live desktop, a system you can use straight off its medium before anything is written to a disk. The program that installs them is Calamares, the "Installer" icon on that desktop. Doodle's phone system, Droidix, runs on a computer too.

Both take a disk whole, or go beside a system that is there already: choose "Erase disk" or "Install alongside" on the Partitions page. Nothing on the disk changes until you press Install on the Summary page. When it says "All done.", choose "Restart now" and take the medium out.

You get their media as you get any other system's ([](jsc:installing)).

## NixOS

> [!DEFINE] NixOS
> A distribution of the Transition era that builds the whole machine from one file. Every change it makes becomes a generation you can start again at boot.

NixOS comes up at GNOME. The file that declares the machine is /etc/nixos/configuration.nix.

You add a program with nix-env, as in nix-env -iA nixos.vim. Then nixos-rebuild switch keeps the machine as it is, with the programs it has, as a new generation, and answers with its number.

The boot menu lists the generations, the newest first. Start an older one, and the machine goes back to the programs it had then; start the newest again, and the newer programs are back. So a change that went wrong is one restart away from undone.

```command
id: jsc:command/linux/nix-env
```

```command
id: jsc:command/linux/nixos-rebuild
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

## Droidix on a computer

> [!DEFINE] Droidix
> Doodle's phone system, which also runs on a computer of the Exa era: a shelf of apps along the bottom and a launcher of every app.

> [!DEFINE] Your phone
> The Droidix program on a computer that shows the Droidix phone you carry: its name, its battery and whether it is on the network, and its Messenger and Wallet, which open on the computer.

Droidix takes 16,384 MB of disk and holds 4,096 MB of memory. Its programs are the apps of the Droidix Store, the same as on the phones ([](jsc:portable_apps)), so what is made for the other Linux systems does not run on it. It has no prompt to work at either.

## If something goes wrong

> [!PROBLEM] The Desktop page of the installer offers only what the system comes with.
> No Mirror answers on the network. NixOS still brings GNOME, and CachyOS still brings KDE Plasma.

> [!PROBLEM] A program is gone after a restart on NixOS.
> You started an older generation. Restart, and choose the newest one, at the top of the boot menu.

> [!SEE] jsc:chromo_os, jsc:distributions
