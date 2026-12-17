---
section: choosing_a_distribution
order: 286
---
# NixOS, CachyOS and Droidix

Two more distributions install from a live desktop with the Calamares installer, and Doodle's phone system runs on a computer too.

> [!DEFINE] NixOS
> A distribution of the Transition era that builds the whole machine from one file. Every change it makes becomes a generation you can start again at boot.

You add a program for yourself with nix-env, and you change the machine with nixos-rebuild switch, which builds the next generation and starts it.

```command
id: jsc:command/linux/nix-env
```

```command
id: jsc:command/linux/nixos-rebuild
```

> [!DEFINE] CachyOS
> A distribution of the Advanced era, on Arch's packages, built for the level of the x86-64 line your processor runs.

> [!DEFINE] CachyOS Hello
> The window CachyOS opens on its first start, to keep it up to date and to show you around it.

CachyOS installs with pacman, as Arch does, from repositories built for each level of the x86-64 line.

```command
id: jsc:command/linux/pacman
```

## Droidix on a computer

> [!DEFINE] Droidix
> Doodle's phone system, which also runs on a computer of the Exa era: a shelf of apps along the bottom and a launcher of every app.

> [!DEFINE] Your phone
> The Droidix program on a computer that shows the Droidix phone you carry: its name, its battery and whether it is on the network, and its Messenger and Wallet, which open on the computer.

> [!SEE] jsc:distributions
