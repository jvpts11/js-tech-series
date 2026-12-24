---
section: clusters
order: 67
icon: jsc:server_rack
---
# Virtual machines and zones

A hypervisor splits one server into virtual machines, each with a system of its own, and each a computer of your network. One strong server can then do the work of several, with their sites, services and programs kept apart. It costs you no more hardware, but it gives you no more either: what one guest has, nobody else does.

> [!DEFINE] Guest
> A virtual machine: a system running inside a server, on the processors and memory the server gives it.

Each family of systems brings its own hypervisor, with nothing to install ({{table}}). A computer runs guests as a server in a rack does.

Table: The hypervisors

| Hypervisor | Where it runs | What the host keeps for itself | What a guest pays to run |
| --- | --- | --- | --- |
| Integrity VM | PK-UX, on an Itanic server | 1 core and 1.5 GB | 8% of its processors |
| Logical Domains | Solarix, on a SPARC T server | an eighth of the threads and 4 GB | about 2%: the firmware does the splitting |
| KVM | Linux, from the Transition era | 1 core and 1 GB | 6% of its processors |

So a server with 4 cores and 8 GB has 3 cores and 7 GB for KVM's guests, less what its own programs hold.

## Making a guest

1. At the server's prompt, make the guest with its processors and its memory ({{table}}). With no figures it gets 1 core and 2 GB, and with no system named it runs the server's own, or Debian on Linux. There is no disc to put in.
2. Start it. It is given its processors and memory now, and gives them back when it stops.
3. See that it runs, with the command that lists them.
4. Reach it by its name from any computer of the network, with ssh ([](jsc:remote_access)). Install programs and services in it as on any computer.

Table: The commands of each hypervisor

| To | PK-UX | Solarix | Linux |
| --- | --- | --- | --- |
| Make one | `hpvmcreate -P web -c 1 -r 2G` | `ldm add-domain web` | `virt-install --name web --vcpus 1 --memory 1024 --os-variant debian` |
| Start it | `hpvmstart -P web` | `ldm start web` | `virsh start web` |
| List them | `hpvmstatus` | `ldm list` | `virsh list --all` |
| Stop it | `hpvmstop -P web` | `ldm stop web` | `virsh shutdown web` |
| Change its size, stopped | `hpvmmodify -P web -c 2 -r 4G` | `ldm set-vcpu 2 web` and `ldm set-memory 4G web` | `virsh setvcpus web 2 --config` and `virsh setmem web 4G --config` |
| Remove it, stopped | `hpvmremove -P web` | `ldm remove-domain web` | `virsh undefine web` |
| See its screen | `hpvmconsole -P web` | none | `virsh console web` |

A server holds 16 guests at most. A guest you start that asks more than is free does not start, and says what it lacks. Guests stop when their server starts again: start them once it is up.

> [!DEFINE] Integrity VM Manager
> PK-UX's window of its guests, with each one's processors over the last hour, where you make, start and stop them.

> [!DEFINE] Virtual Machine Console
> The window that shows a guest's own screen: its firmware as it starts, then its login.

## On the network

Every running guest, a zone or a virtual machine, is a computer of its own on the network. It has its own address and hostname, and its own files, kept in a folder of its server's disk. The programs and services you start in it answer there, a site, a port or ssh, as a machine's do, so two guests can serve two sites on the same port. Switched off, it is gone from the network until you start it again.

## Zones

From Solarix 10 on, a server also holds zones: environments with their own name and services, on the same system. They cost less than a virtual machine, since they share the system; a running zone holds 128 MB for its own services.

1. Make it: `zonecfg -z web create`.
2. Set its limits if you want any: `zonecfg -z web set cpu-shares=20` and `zonecfg -z web set capped-memory=2G`.
3. Install it: `zoneadm -z web install`.
4. Start it: `zoneadm -z web boot`. `zoneadm list -cv` shows it running.
5. Get in: `zlogin web` gives you a shell inside it, until you type exit ([](jsc:solarix_zones)).

A zone's CPU shares say what part of the busy processors it gets beside the others; its memory cap is the most its programs may hold.

> [!DEFINE] Solaris Container Manager
> Solarix's web console of its zones: their use against their shares and caps, and their alarms.

## If something goes wrong

> [!PROBLEM] A guest does not start.
> The server has too few free cores or too little free memory: stop another guest, or give this one less.

> [!PROBLEM] The hypervisor's commands are not found, or the answer is "This machine cannot run virtual machines."
> Each runs on its own family and hardware: Integrity VM on PK-UX, Logical Domains on Solarix on a SPARC T, KVM on Linux from the Transition era.

> [!PROBLEM] A guest is not on the network any more.
> Its server started again, and its guests stopped with it. Start it again.

> [!SEE] jsc:containers_and_helmsman, jsc:datacenters, jsc:remote_access
