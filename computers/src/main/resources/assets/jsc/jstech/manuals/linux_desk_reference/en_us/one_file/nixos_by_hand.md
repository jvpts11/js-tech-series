---
section: one_file
order: 302
---
# Installing NixOS by hand

NixOS comes on two discs. One starts a desktop with an installer on it, as Linux Mint's does ([](jsc:nixos_and_cachyos)). The other starts at a prompt, and you lay the disk out and write the machine's file yourself. Both end in the same machine.

You need the disc that starts at a prompt, a computer of the Transition era or later, and a network with a Mirror if you want programs that are not on the disc ([](jsc:installing)).

This page is for a computer of the Standard era or later. It names the disk sda; on a computer with an NVMe drive, write nvme0n1 instead, and nvme0n1p1 for its first partition. Type lsblk to see the names.

## The disk

1. Type parted /dev/sda -- mklabel gpt and press [[Enter]]. The disk gets an empty table, and what was on it is lost.
2. Type parted /dev/sda -- mkpart ESP fat32 1MB 512MB, for the partition the firmware reads.
3. Type parted /dev/sda -- mkpart root ext4 512MB 100%, for the system.
4. Type parted /dev/sda -- set 1 esp on.
5. Type mkfs.fat -F 32 -n boot /dev/sda1.
6. Type mkfs.ext4 -L nixos /dev/sda2.

The names after -n and -L are labels, and you mount the partitions by them:

1. Type mount /dev/disk/by-label/nixos /mnt.
2. Type mount --mkdir /dev/disk/by-label/boot /mnt/boot.

## The file

1. Type nixos-generate-config --root /mnt and press [[Enter]]. It writes the two files of the new system.
2. Type nano /mnt/etc/nixos/configuration.nix and press [[Enter]].
3. Change the name of the computer, and take the # off the lines you want. The page about the file tells what each does ([](jsc:nixos_configuration)).
4. Press [[Ctrl+O]], [[Enter]] and [[Ctrl+X]].

## The system

1. Type nixos-install and press [[Enter]]. It reads the file, fetches the programs and writes the system.
2. Type reboot and press [[Enter]], and take the disc out.

It worked when the computer starts by the name you gave it. That machine is its first generation.

> [!NOTE]
> Type nixos-help at any time to open the page about the file.

## If something goes wrong

> [!PROBLEM] nixos-install says /mnt is not mounted.
> Mount the system's partition at /mnt first, then the boot partition at /mnt/boot.

> [!PROBLEM] nixos-install says there is no configuration.nix.
> Type nixos-generate-config --root /mnt after the partitions are mounted.

> [!PROBLEM] nixos-install says there is no space left.
> The system's partition is too small for what the file asks for. Make it bigger, or take programs out of the file.

> [!PROBLEM] The restart says NixOS is not installed on the disk yet.
> nixos-install did not get to the end. Read what it said last, correct it, and type it again.

> [!SEE] jsc:nixos_configuration, jsc:own_partitions
