---
section: starting_a_computer
order: 7
icon: jsc:mainframe
---
# Starting through the network

From the Legacy era on, the firmware can start the installer of a system through the network. You need no medium in a drive: the installer comes over the cable, and the install runs as it does from a medium. Sun's machines do it from the Vintage on, from a Solarix server. It saves you from carrying a stick from computer to computer.

What it needs is a Mirror on the network with the boot images of the systems you want ([](jsc:mirror)). A Mirror has a system's boot image once you have uploaded that system's disc to it.

{{table}} shows the network boot of each era.

Table: Network boot in each era

| Era | Where you find it | What it opens |
| --- | --- | --- |
| Vintage | Only on Sun's machines: NET, the last of the Boot Sequence | The install of the JumpStart server that names the machine, with no menu ([](jsc:solarix_network)). |
| Legacy | Boot From the Network, on the Setup's menu, or Network (PXE), the last of its Boot Devices | The network card's agent, then the Mirror's menu in the BIOS's blue. |
| Transition | Network (PXE), the last of the devices on the Setup's Boot tab | The same agent and menu. |
| Standard, Advanced and Exa | HTTP Boot, the last of the devices the Setup starts from | The Mirror's list on the firmware's own page, with INSTALL and BACK. |

1. Join the computer to a network with a Mirror, and switch it on.
2. Press [[DEL]] during the self-test to open the Setup ([](jsc:setup_utility)).
3. Choose Network (PXE) or HTTP Boot, and press [[Enter]].
4. Choose a system with the arrow keys, and press [[Enter]]. The computer restarts into its installer ([](jsc:installing)).

The menu lists only the systems this machine runs, for its era and its processor, each with its house. A system a player wrote shows its author and the word community. Boot from the local disk is always the last entry.

Quince's computers start their own way, and have no network boot ([](jsc:quince_computers)).

> [!DEFINE] PXE
> Preboot Execution Environment: the way a BIOS starts a program it gets from the network.

> [!DEFINE] Community
> What a system or a desktop a player wrote is marked with, beside its author.

## If something goes wrong

> [!PROBLEM] It says "No Mirror answered on the network".
> This machine's network has no Mirror with systems to start. Connect the machine to the network, and upload the disc of a system into the boot repository of a Mirror Server ([](jsc:mirror)).

> [!PROBLEM] A system is not in the list.
> It does not run on this machine: check the system's era and processor against the machine's. Or the network's Mirror Server does not hold its boot image yet.

> [!SEE] jsc:boot_menu, jsc:player_systems, jsc:mirror
