---
section: choosing_a_distribution
order: 285
---
# What a distribution is, and which to choose

A Linux system comes in many versions, and each version is called a distribution. A distribution bundles the Linux kernel, the programs that run on it, its own installer and its own package manager. They all take the same commands and run the same programs, so choosing one is choosing how it installs, what it brings and how much room it takes.

{{table}} shows every distribution you can install. The numbers are the game's own, not the exact requirements of a real machine.

```table
{"caption": "The distributions", "heads": ["Distribution", "From the era", "Disk it takes", "RAM while it runs", "Package manager", "Starts at"], "rows": [[{"words": "Ubuntu"}, {"words": "Legacy"}, {"amount": 8192, "unit": "MB"}, {"amount": 48, "unit": "MB"}, {"literal": "apt"}, {"words": "a prompt"}], [{"words": "Debian"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 24, "unit": "MB"}, {"literal": "apt"}, {"words": "a prompt"}], [{"words": "Fedora"}, {"words": "Legacy"}, {"amount": 8192, "unit": "MB"}, {"amount": 48, "unit": "MB"}, {"literal": "dnf"}, {"words": "a prompt"}], [{"words": "Linux Mint"}, {"words": "Standard"}, {"amount": 12288, "unit": "MB"}, {"amount": 64, "unit": "MB"}, {"literal": "apt"}, {"words": "Cinnamon"}], [{"words": "ChromoOS"}, {"words": "Standard"}, {"amount": 6144, "unit": "MB"}, {"amount": 768, "unit": "MB"}, {"literal": "apt"}, {"words": "its own desktop"}], [{"words": "NixOS"}, {"words": "Transition"}, {"amount": 6144, "unit": "MB"}, {"amount": 96, "unit": "MB"}, {"literal": "nix-env"}, {"words": "GNOME"}], [{"words": "CachyOS"}, {"words": "Advanced"}, {"amount": 12288, "unit": "MB"}, {"amount": 96, "unit": "MB"}, {"literal": "pacman"}, {"words": "KDE Plasma"}], [{"words": "Arch Linux"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 12, "unit": "MB"}, {"literal": "pacman"}, {"words": "a prompt"}], [{"words": "Gentoo"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 12, "unit": "MB"}, {"literal": "emerge"}, {"words": "a prompt"}]]}
```

The era is the oldest hardware that takes the distribution: it installs on that era and on every newer one. The disk figure is the room the system takes for itself, before any program or desktop, and the random-access memory (RAM) is what it holds before a desktop or a program opens. A disk with less free room than that cannot take the system: see [](jsc:installing_linux_keys).

## Which one to take

- For a desktop at once, on a Standard computer or newer: Linux Mint ([](jsc:mint_overview)), or ChromoOS for a notebook ([](jsc:chromo_os)).
- For a server, or a computer with little disk: Debian, the smallest of those with a guided installer.
- For a Legacy computer: Debian, Ubuntu or Fedora, with a desktop added if you want one.
- To undo any change to the machine at the next start: NixOS ([](jsc:nixos_and_cachyos)).
- To learn how a system is put together: Arch Linux or Gentoo, which you install by hand ([](jsc:book_linux_by_hand)).

This chapter installs Ubuntu, Debian and Fedora. All three run the same kernel, 6.8-jsc, so what sets them apart is the disk they take, the memory they hold and the package manager.

You find the install medium of a system in abandoned buildings, or buy it from a Programmer ([](jsc:installing)).

## Adding a desktop

Ubuntu, Debian and Fedora start at their text console, a screen with a prompt. A desktop, the graphical screen with windows and menus, is a package you add: during the install, or later. {{table}} shows the desktops Linux takes.

```table
{"caption": "Desktops you can add", "heads": ["Desktop", "Package", "From the era", "Disk to install", "RAM on a Legacy computer", "RAM on a Standard computer"], "rows": [[{"words": "KDE Plasma"}, {"literal": "kde-plasma"}, {"words": "Legacy"}, {"amount": 256, "unit": "MB"}, {"amount": 80, "unit": "MB"}, {"amount": 320, "unit": "MB"}], [{"words": "GNOME"}, {"literal": "gnome"}, {"words": "Legacy"}, {"amount": 192, "unit": "MB"}, {"amount": 72, "unit": "MB"}, {"amount": 288, "unit": "MB"}], [{"words": "Cinnamon"}, {"literal": "cinnamon"}, {"words": "Standard"}, {"amount": 160, "unit": "MB"}, {"words": "does not run"}, {"amount": 224, "unit": "MB"}], [{"words": "CDE"}, {"literal": "cde"}, {"words": "Legacy"}, {"amount": 32, "unit": "MB"}, {"amount": 8, "unit": "MB"}, {"amount": 32, "unit": "MB"}]]}
```

A desktop, like any program, holds more memory on a newer computer: twice as much on a Transition computer as on a Legacy one, 4 times on a Standard one, 8 on an Advanced one and 16 on an Exa one.

Desktops come from the network's Mirror, so the computer has to be on a network that has one, and the Mirror has to hold the desktop ([](jsc:mirror_and_packages)). [](jsc:install_a_desktop) goes through it step by step.

> [!DEFINE] Distribution
> One Linux system, packaged with its own installer, its own package manager and its own sizes.

> [!DEFINE] Package manager
> The command that fetches and installs programs for a distribution, from the Mirror.

> [!DEFINE] Mirror
> The package server of the network: a computer that runs the Mirror Server program. Installers and package managers fetch from it.

> [!DEFINE] Kernel
> The core of the system, the part that runs the programs and talks to the machine. Here it is named 6.8-jsc.

## If something goes wrong

> [!PROBLEM] The installer's desktop page offers only "None, the terminal only".
> The installer came over the network, from a Mirror that holds no desktop for this system. Install from the disc, or without one and add it later ([](jsc:install_a_desktop)).

> [!PROBLEM] Cinnamon is missing from the desktop list.
> The computer is older than the Standard era. Choose KDE Plasma, GNOME or CDE, or use a Standard computer.

> [!SEE] jsc:installing_linux_keys, jsc:install_ubuntu, jsc:apt, jsc:dnf
