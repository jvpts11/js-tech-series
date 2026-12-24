---
section: gentoo_base
order: 319
---
# The stage 3 archive

A stage 3 is a ready-made archive of a base Gentoo system: the basic files, the tools and the libraries, before the kernel and before any program you chose. It is on the installation CD, and you unpack it onto the new system's disk, so you do not build the base from source yourself.

> [!DEFINE] stage 3
> A tar archive of a base Gentoo system, ready to unpack in place of building it.

> [!DEFINE] make.conf
> The file of build settings that Portage reads before it compiles a program.

Its name tells you what it holds. In stage3-vel64-openrc.tar.xz, vel64 is the processor architecture, and openrc is the init system, the program that starts the services at boot.

The root must be mounted at /mnt/gentoo first ([](jsc:mounting)), and it needs 1,024 MB or more. The CD is mounted at /mnt/cdrom, and the archive is in its stages folder. The archive unpacks into the folder you stand in, and the live medium starts you in /root, so you move to /mnt/gentoo first.

## Unpacking

1. Type cd /mnt/gentoo and press [[Enter]].
2. Type tar xpvf /mnt/cdrom/stages/stage3-\*.tar.xz --xattrs-include='\*.\*' and press [[Enter]].
3. Wait for the prompt to come back. Unpacking takes longer on a slow disk.
4. Type ls and press [[Enter]]. It worked when the folders of a system are listed, such as etc, boot and usr.

```session
{"lines": [{"prompt": "livecd /mnt/gentoo # ", "text": "ls /mnt/cdrom/stages", "typed": true}, {"text": "stage3-vel64-openrc.tar.xz"}, {"prompt": "livecd /mnt/gentoo # ", "text": "tar xpvf /mnt/cdrom/stages/stage3-*.tar.xz --xattrs-include='*.*'", "typed": true}, {"text": "./"}], "look": "jsc:guide/terminal/bash", "title": "Gentoo"}
```

The letters after tar matter. x unpacks the archive, p keeps the file permissions, and f names the archive that follows. The v letter prints each path as it is unpacked. Without v, the screen stays quiet until the unpacking ends. --xattrs-include keeps the extra file information that some programs need.

When the unpacking ends, the new system has its folders, among them /etc, /boot, /usr and /var. It also has two starting files: /etc/portage/make.conf, and an /etc/fstab that holds only a header. In /var/cache/distfiles are the package tree and the sources of the kernel and the boot loader, which the CD brings too, so those steps download nothing. Unpacking the archive again undoes every later step, so the checklist asks for them again.

If your network has a Mirror, you can take the archive from it instead, as the handbook does: in /mnt/gentoo, type wget mirror://network/gentoo/stage3-vel64-openrc.tar.xz, and then tar xpvf stage3-\*.tar.xz. The root then holds the archive as well, so it needs 1,280 MB.

## If something goes wrong

> [!PROBLEM] tar says "Cowardly refusing to create an empty archive".
> The command names no stage 3 file. Type the whole command, with stage3 in the file name.

> [!PROBLEM] tar says "Cannot open: No such file or directory".
> The command names the archive without its folder. Type the whole path, /mnt/cdrom/stages/stage3-\*.tar.xz.

> [!PROBLEM] tar says "refusing to unpack a whole system over the live medium".
> The disk is not mounted at /mnt/gentoo, or you are not in that folder. Mount it ([](jsc:mounting)), then type cd /mnt/gentoo.

> [!PROBLEM] tar says "Cannot write: No space left on device".
> The root partition is too small for the base. Make a bigger one ([](jsc:partitioning_with_fdisk)), or use a bigger disk.

> [!SEE] jsc:mounts_and_chroot, jsc:make_conf, jsc:installing
