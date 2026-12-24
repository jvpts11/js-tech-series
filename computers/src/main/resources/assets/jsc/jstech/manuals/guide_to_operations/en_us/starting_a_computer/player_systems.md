---
section: starting_a_computer
order: 8
icon: jsc:floppy_disk
---
# Systems that players write

A player can write an operating system of their own in Sigma#, and a desktop of their own to go with it. It then runs on a computer as Frames or Linux does. The language and every call are in [The Book of Sigma](jsc:system_os_library). This page is about you installing and sharing one.

## Sharing one you wrote

You need a computer with Sigma installed on it ([](jsc:sigma_installing)), and a blank medium.

1. Write the system in a folder, with the desktop and its services beside it.
2. Type sigma build --os and the folder's name, with a blank medium in a drive: the installer is written onto it.
3. Type sigma build --desktop and the desktop's name to make its package.
4. Type sgpack --publish and the folder's name to put both on the network's Mirror.

## Installing one

A player's system installs as any other: from its medium through the firmware ([](jsc:installing)), or through the network ([](jsc:network_boot)). The boot manager lists it by its name. It runs on any computer, a server in a rack too, whose drives keep the network's items whatever system it runs. Its desktop comes with it the first time the system starts it, and the package managers of the mod's systems install the desktop from the Mirror by its name.

A system shows its own page while it comes up, and its own page when it goes down: the message at the top, the error with its lines, the system, its author, the process and the memory, and at the foot when it restarts.

## Whose a system is

A system belongs to the player who built it first. The game knows it by its author, its name and its version, and a desktop by its name. Its builder can build it again as often as they like. Nobody else can build one under the same author, name and version, since every machine the system is installed on runs from what was built.

What others can do is install it, from its medium or from the Mirror, and build a system of their own under another author, name or version. A desktop cannot take the name of one that comes with the mod, such as KDE Plasma.

## If something goes wrong

> [!PROBLEM] The machine goes down on the system's own page.
> Read the error and its line on the page, fix the system, build it again and install it again. Restart the machine from its power button when the page says so.

> [!PROBLEM] The build says no blank medium can be written.
> Put a blank floppy, CD or USB stick of the system's era in a drive. The system is kept anyway, and sgpack --publish can still put it on the Mirror.

> [!PROBLEM] The build says "<system> is another player's system: build yours under another author, name or version".
> Change the Author, the Name or the Version your system declares, and build it again.

> [!SEE] jsc:network_boot, jsc:system_os_library, jsc:the_systems
