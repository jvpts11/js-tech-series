# NixOS

NixOS is the system whose machine is written down. One file says what the computer is called, what runs on it, which
ports are open and which programs it has; the system makes the machine what the file says, and keeps every machine it
has been, so going back is always possible. It comes from the Transition on, on every architecture the other Linux
systems run on. Every number on this page is a first estimate.

## The one file

- `/etc/nixos/configuration.nix` holds the machine. Beside it, `hardware-configuration.nix` holds what the tools found
  in the case: the disks and where they are mounted, the kernel's modules, the processor. The first imports the
  second, and may import more files of the same folder.
- **What the file sets:** `networking.hostName`; the firewall (`networking.firewall.enable`, `allowedTCPPorts`,
  `allowedUDPPorts`); a desktop (`services.desktopManager.<name>.enable`); any service the network knows
  (`services.<name>.enable`, the engine's databases with `ensureDatabases`, the containers of a container engine);
  ssh and cron; the programs, with `environment.systemPackages`, `programs.<name>.enable` or
  `users.users.player.packages`; and the groups of the one account every machine has, `player`.
- **What the file may say that sets nothing here** (the time zone, the keyboard, a sound server) is read, taken and
  told as a warning: a file copied from a real machine still works.
- Nothing said of the firewall leaves it as it is. Ports listed close all the others, and ssh opens its own.
- A database asked for is made when it is missing and never dropped: no file throws a player's data away.
- The group `wheel` is what lets `sudo` work. Taken out of it, `sudo` is refused.
- The language is the part of Nix a configuration uses: sets, nested and dotted names, lists, text, numbers, `with
  pkgs;`, comments and imports. No function is written by the player.

## Rebuilding

- `nixos-rebuild switch` reads the file, says what it makes of it, fetches from the network's Mirror what is missing,
  and makes the machine what the file says: programs come and go, services start and stop, the name changes.
- A file that says something wrong changes nothing. The answer names the line, shows it, says what is wrong and what
  was probably meant, and says which generation the machine still is.
- `boot` prepares it for the next start; `test` makes it now and forgets it at the next start; `build` only says that
  it can be made; `dry-activate` says what would change.
- A program installed with `nix-env` is the player's own and no rebuild takes it out.
- `nix-shell -p <program>` has a program for as long as that shell is open.

## Generations

- Each machine that was made is a generation: its number, its day, and all the file said. The menu of the firmware's
  loader lists them, the newest first, with what differs from the newest beside the one in hand. One started from
  there is for that start alone; `d` keeps it as the one that starts.
- `nixos-rebuild --rollback` goes back to the one before. Nothing is fetched: what an old generation needs is still on
  the disk, and weighs there, until `nix-collect-garbage -d` lets the old ones go.
- A machine from before it had a file is given one, from what it has, by `nixos-generate-config`.

## Installing it

- It comes on two discs. The first starts the desktop with its installer; the second starts at a prompt.
- **By hand:** the disk is laid out (`parted`, `fdisk` or `cfdisk`), its partitions made and named (`mkfs.ext4 -L`),
  the new system's place mounted (by device, or by label under `/dev/disk/by-label`), the two files written by
  `nixos-generate-config --root /mnt`, the first of them edited with `nano`, and `nixos-install` builds the machine
  the file says, as generation 1. The disc has a Mirror's programs only when the network has a Mirror.
- `nano` colours the file, numbers its lines and ends an option's name with Tab, as far as it is certain.
- The graphical installer writes the same two files, so both roads end in the same machine.
