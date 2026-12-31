---
section: quince_systems_section
order: 356
---
# Installing a Quince system

A Quince comes with no system, so the first thing you do with a new one is to install it. You need the system of its era and its processor ([](jsc:quince_systems)), and a drive that reads its medium. Few of Quince's machines have a drive of their own, so join one to it with a peripheral cable ([](jsc:drives), [](jsc:quince_computers)).

1. Put the medium in the drive, and switch the computer on.
2. If it has a system already, it starts that one. Then switch it on while you sneak: it stops at its start-up choices, and you pick the medium there.
3. Follow the installer. It looks like Quince's desktop: a window on the grey or blue ground.

It worked when the computer comes up at its desktop, with its disk on it.

## The Quince System, from three floppies

The Quince System comes on three floppy disks: Install 1, System Tools and Utilities. Each floppy's tooltip says which of the three it is. Put the first in a Floppy Drive and press Install. When the installer has copied what is on it, it asks for the next one and puts the first out of the drive: put the next in, and the copy goes on by itself.

> [!DEFINE] Easy Install
> The Quince System's installer page, which installs the whole system onto the disk it shows.

## The others, from one disc

Every later system comes on one medium: Quince OS 9 and Quince OS X on a CD, Quince OS X Server on a DVD, and quinceOS on a USB Flash Drive. Their installer goes through its pages in order: a welcome, what to read first, the license, the disk to install on and, from Quince OS X, the kind of installation. Press Continue on each, Agree on the license, and Install once you have chosen the disk.

```drawing jsc:installer 97 Quince OS X's installer, on its Introduction.
{"system":"jsc:quince_os_x","page":"welcome"}
```

## quinceOS and its recovery

On a computer with one of Quince's chips, press Options on the start-up screen. It opens quinceOS's recovery, which offers four things: Reinstall quinceOS puts a fresh copy of the system on the disk, Disk Utility checks the startup disk with First Aid, Startup Disk chooses the disk the computer starts from, and Startup Security Utility says which systems it may start ([](jsc:house_firmware)).

> [!DEFINE] Recovery
> The utilities quinceOS opens from the start-up screen's Options.

## If something goes wrong

> [!PROBLEM] The installer keeps asking for the next floppy.
> The floppy in the drive is not the one asked for. Put in the floppy the page names.

> [!PROBLEM] The copy stops with the medium taken out.
> Leave each medium in its drive until the installer asks for the next or the copy is done.

> [!PROBLEM] The installer says "No disk here has room for" the system.
> Put in a bigger disk, or erase the one there. The page of the systems says how much each takes ([](jsc:quince_systems)).

> [!PROBLEM] The Russet 128K never stops at any choices.
> It has none. It starts from its disk, and from a floppy when the disk holds no system.

> [!SEE] jsc:quince_systems, jsc:installing
