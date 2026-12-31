---
section: desktop_apps
order: 88
icon: jsc:monitor
---
# Sun's and Pakard's tools

Two houses of big machines wrote their own systems, and each system brings tools that no other has: Solarix, by Sun, and PK-UX, by Pakard. This page is a tour of them: what each tool is for, and how you open it. To install the systems themselves, see the page of the systems ([](jsc:the_systems)).

All of these tools come with their system but one: StellarOffice Writer is installed from its own CD of the Legacy era ([](jsc:programs)). You open their windows from the desktop's menu, or by typing their name at the prompt: smc, zfsadm, chime, sam.

## On Solarix

DTrace lets you count what each program does. `dtrace -n 'syscall:::entry { @[execname] = count(); }'` counts the system calls by program; the io, ip and profile providers count the disk, the network and the processor's samples. Chime shows the same live, in a window. DTrace runs on Solarix 10 and newer, and on FreeBSD; Chime on Solarix 10 and newer ([](jsc:process_tools)).

StellarOffice Writer writes documents: paragraphs in a style (Default, Heading, Subheading, List), in bold, italic or underlined, aligned left, centred, right or justified, saved as a .sdw file. It takes 180 megabytes (MB) of disk space, and Solarix 8 or newer.

Its Edit menu undoes and does again ([[Ctrl]]+[[Z]] and [[Ctrl]]+[[Y]]), chooses the whole document ([[Ctrl]]+[[A]]) and finds words ([[Ctrl]]+[[F]]). In the strip that comes up, [[Enter]] goes to the next place they stand, [[Shift]]+[[Enter]] to the one before, and [[Esc]] puts it away. With everything chosen, a style, bold or an alignment goes to every paragraph.

ZFS Administration, in the Sun Java Web Console, shows the storage pools, their health, their file systems and their snapshots, takes a snapshot and rolls one back. It is on Solarix 10 and newer, whose disks are ZFS. `zfs` and `zpool` do the same at the prompt ([](jsc:zfs_mirrors)).

`share` shares a folder over the Network File System (NFS): the other computers of the network reach it at /net/<host>/<folder>. `dfshares` and `showmount` say what is shared and who has it mounted; the Solaris Management Console shows it in a window, from Solarix 8 on.

JumpStart installs this server's Solarix on other machines over the network, with nobody at their keyboards:

1. Type `setup_install_server` to make this machine the install server.
2. Type `add_install_client <host>` for each machine to install.
3. Start the named machine from the network, in its firmware ([](jsc:network_boot)).

Its screen shows the OpenBoot ok prompt, `boot net - install`, the rules and the profile it found on the install server, then the packages as they go in. It is done when the machine starts from its own disk ([](jsc:solarix_network)).

## On PK-UX

Ignis-UX installs PK-UX over the network on each client you name, and shows how far each has got. `make_depots` makes this machine the install server, and `add_new_client <host>` names a client ([](jsc:pk_ux_admin)).

`glance` prints how busy the processors, the disk and the memory are, and every process; GlancePlus (`gpm`) shows the same as graphs.

The System Administration Manager (`sam`) administers the machine area by area: each area opens its program, or says the command that does its work. It is a good place to start when you do not know the command.

Two more things are the hardware's. A memory module pulled from a running Itanic machine is taken out of service instead of crashing it, as long as the rest is enough. And a Pakard Hyperdome Mainframe runs as two partitions: when one crashes, the standby partition takes over ([](jsc:failover)). Its window draws a box round each partition's boards, the running one in its accent colour and the standby amber, with the legend under the case, and its service panel names the standby partition where other Mainframes show their failover switch.

## The windows

> [!DEFINE] StellarOffice Writer
> Solarix's word processor, which saves .sdw documents.

> [!DEFINE] ZFS Administration
> The page of the Sun Java Web Console with the storage pools, their file systems and their snapshots.

> [!DEFINE] Solaris Management Console
> Solarix's console of the machine, where you see and change its shared folders.

> [!DEFINE] Ignis-UX
> Pakard's install server, which installs PK-UX on the machines you name.

> [!DEFINE] GlancePlus
> glance as graphs in a window, opened with gpm.

> [!DEFINE] System Administration Manager
> SAM, PK-UX's window of the machine's areas, each opening its program or naming its command.

## If something goes wrong

> [!PROBLEM] The prompt does not know dtrace.
> Only Solarix 10 and newer, and FreeBSD, have it. See which Solarix you run with `uname -a`.

> [!PROBLEM] A machine started from the network says no JumpStart server names it.
> Name it with `add_install_client` on the install server, and check that the two are on the same network.

> [!PROBLEM] Ignis-UX says this server is no install server yet.
> Type `make_depots` at the prompt first, then name the clients.

> [!SEE] jsc:virtual_machines, jsc:courier_and_beacon
