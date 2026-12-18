---
section: desktop_apps
order: 88
icon: jsc:monitor
---
# Sun's and Pakard's tools

## On Solarix

- DTrace lets you count what each program does. `dtrace -n 'syscall:::entry { @[execname] = count(); }'` counts the system calls by program; the io, ip and profile providers count the disk, the network and the processor's samples. Chime shows the same live, in a window. DTrace runs on Solarix 10 and newer, and on FreeBSD.
- StellarOffice Writer writes documents: paragraphs in a style (Default, Heading, Subheading, List), in bold, italic or underlined, aligned left, centred, right or justified, saved as a .sdw file.
- ZFS Administration, in the Sun Java Web Console, shows the storage pools, their health, their file systems and their snapshots, takes a snapshot and rolls one back. `zfs` and `zpool` do the same at the prompt.
- `share` shares a folder over NFS: the other computers of the network reach it at /net/<host>/<folder>. `dfshares` and `showmount` say what is shared and who has it mounted; the Solaris Management Console shows it in a window.
- JumpStart installs this server's Solarix over the network: `setup_install_server` makes the server, `add_install_client <host>` names each machine to install. A named machine started from the network in its firmware is installed with nobody at its keyboard: its screen shows the OpenBoot ok prompt, `boot net - install`, the rules and the profile it found on the install server, then the packages as they go in, and the machine starts from its disk when it is done.

## On PK-UX

- A memory module pulled from a running Itanic machine is taken out of service instead of crashing it, as long as the rest is enough.
- Ignis-UX installs PK-UX over the network on each client named with `add_new_client`, and shows how far each has got.
- `glance` prints how busy the processors, the disk and the memory are, and every process; GlancePlus (`gpm`) shows the same as graphs.
- SAM administers the machine area by area: each area opens its program, or says the command that does its work.
- A Hyperdome Mainframe runs as two partitions: when one crashes, the standby partition takes over. Its card draws a box round each partition's boards, the running one in its accent colour and the standby amber, with the legend under the case, and its service panel names the standby partition where other Mainframes show their failover switch.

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

> [!SEE] jsc:virtual_machines, jsc:courier_and_beacon
