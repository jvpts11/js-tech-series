---
section: disk_tools
order: 307
---
# Mounting the disks

You cannot reach a file system's files until it is mounted: attached to a folder, so that you can reach its files through that folder. The new system is built inside /mnt on Arch, or inside /mnt/gentoo on Gentoo, and the disks are mounted there.

Mount the root first. A mount that works prints nothing at all, which is how the tool says yes. Its form is mount, the partition, then the folder: the /dev/ in front of the name is optional.

Table: The places a mount can go

| Partition | Mount point, on Arch | Mount point, on Gentoo |
| --- | --- | --- |
| The root | `/mnt` | `/mnt/gentoo` |
| The EFI system partition | `/mnt/boot` | `/mnt/gentoo/efi` |

These are the places the walkthrough uses. The EFI system partition may go to the boot, boot/efi or efi folder under the root, on either system, and it has to be mounted after the root. Remember which one you chose: the boot loader is installed there. Write each folder exactly as shown, with no slash at the end.

## The steps on Arch

1. Type mount /dev/sda2 /mnt and press [[Enter]], to mount the root.
2. Type mount --mkdir /dev/sda1 /mnt/boot and press [[Enter]], to mount the EFI system partition.

## The steps on Gentoo

1. Type mount /dev/sda2 /mnt/gentoo and press [[Enter]], to mount the root.
2. Type mount /dev/sda1 /mnt/gentoo/efi and press [[Enter]], to mount the EFI system partition.

On a computer with a BIOS there is only the root, and it is the whole disk: type mount /dev/sda /mnt on Arch, or mount /dev/sda /mnt/gentoo on Gentoo, and leave out the second step.

The tool makes the folder of the EFI system partition anyway, so you can leave out --mkdir. It takes -o and the option word after it, such as noatime, and does nothing with them.

Type lsblk to check. Each folder must stand at the end of its partition's row ([](jsc:seeing_the_disks)).

## Binding the medium's own folders

The Gentoo handbook binds four folders of the live medium into the new system before you step into it: /proc, /sys, /dev and /run. A real system needs them while it is set up. Here the reboot asks for them only when the setting Every step of Gentoo is on ([](jsc:the_walkthrough)).

A bind goes after the root is mounted, and it names the folder of the medium first, then the same folder in the new system. Each bind is silent when it works.

1. Type mount --types proc /proc /mnt/gentoo/proc and press [[Enter]].
2. Type mount --rbind /sys /mnt/gentoo/sys and press [[Enter]].
3. Type mount --rbind /dev /mnt/gentoo/dev and press [[Enter]].
4. Type mount --rbind /run /mnt/gentoo/run and press [[Enter]].

> [!DEFINE] Bind mount
> A folder of the running medium that appears again inside the new system, with the same contents.

## If something goes wrong

> [!PROBLEM] mount: bad usage
> You gave fewer than two words. Type mount /dev/sda2 /mnt, with the partition and the folder.

> [!PROBLEM] mount: unrecognized option '--rbind/sys'
> A space is missing between two words, or the option does not exist. Type mount --rbind /sys /mnt/gentoo/sys, with a space after each word.

> [!PROBLEM] mount: /mnt/boot: mount point does not exist.
> The root is not mounted yet, and the EFI system partition comes after it. Mount the root first with mount /dev/sda2 /mnt.

> [!PROBLEM] mount: /mnt/boot: wrong fs type on /dev/sda1.
> That partition is not the FAT partition the tool expects. Run mkfs.fat -F 32 /dev/sda1 first, and check the name.

> [!PROBLEM] mount: /mnt: wrong fs type, bad option, bad superblock on /dev/sda2.
> The root is not formatted as ext4 yet. Run mkfs.ext4 /dev/sda2 first.

> [!PROBLEM] mount: /mnt/gentoo: mount point does not exist.
> You tried to bind a folder before mounting the root. Mount the root first, then bind.

> [!PROBLEM] mount: /mnt/data: mount point does not exist.
> That folder is not a place a disk can go here. Use /mnt on Arch or /mnt/gentoo on Gentoo, or the boot, boot/efi or efi folder under it.

> [!PROBLEM] mount: /mnt: /dev/sdb1 already mounted or mount point busy.
> Another partition is the root, and the base system is already on it. Go on with that one. To use another, begin a new install by choosing the CD again in the firmware's list.

> [!PROBLEM] You mounted the wrong partition as the root.
> While no base system is on it, mount the right one at the same folder, and it takes its place. Then mount the EFI system partition again.

> [!SEE] jsc:arch_chroot, jsc:arch_fstab, jsc:when_a_tool_refuses
