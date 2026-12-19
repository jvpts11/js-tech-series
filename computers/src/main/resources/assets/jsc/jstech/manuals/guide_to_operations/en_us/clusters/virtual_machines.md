---
section: clusters
order: 67
icon: jsc:server_rack
---
# Virtual machines and zones

A hypervisor splits one server into virtual machines, each with a system of its own. Each family brings its own: Integrity VM on PK-UX, on an Itanic server; Logical Domains on Solarix, on a SPARC T server; and KVM on Linux, from the Transition era.

A guest is given its processors and its memory while it runs, and nobody else has them. The host keeps some for itself: Integrity VM keeps a core and 1.5 GB, Logical Domains an eighth of the threads and 4 GB, KVM a core and 1 GB. A guest also pays a part of its processors to run: 8 percent on Integrity VM, 6 on KVM, almost nothing on Logical Domains, whose firmware does the splitting. A guest you start that asks more than is free does not start, and says what it lacks.

> [!DEFINE] Guest
> A virtual machine: a system running inside a server, on the processors and memory the server gives it.

At the prompt, PK-UX has `hpvmstatus`, `hpvmcreate`, `hpvmstart`, `hpvmstop`, `hpvmmodify`, `hpvmremove` and `hpvmconsole`; Solarix has `ldm`; Linux has `virsh` and `virt-install`.

> [!DEFINE] Integrity VM Manager
> PK-UX's window of its guests, with each one's processors over the last hour, where you make, start and stop them.

> [!DEFINE] Virtual Machine Console
> The window that shows a guest's own screen: its firmware as it starts, then its login.

Guests stop when their server starts again. They live inside it: they are not machines of the network.

## Zones

From Solarix 10 on, a server holds zones: environments with their own name and services, on the same system. `zonecfg -z <zone> create` makes one, `zoneadm -z <zone> install` and `boot` start it. A zone's CPU shares say what part of the busy processors it gets beside the others; its memory cap is the most its programs may hold. A running zone holds 128 MB for its own services.

Every running guest, a zone or a virtual machine, is a computer of its own on the network: it has its own address, and the programs and services you start in it answer there, a site, a port or ssh, as a machine's do. zlogin and a zone's name give you a shell inside the zone ([](jsc:solarix_zones)).

> [!DEFINE] Solaris Container Manager
> Solarix's web console of its zones: their use against their shares and caps, and their alarms.

## If something goes wrong

> [!PROBLEM] A guest does not start.
> The server has too few free cores or too little free memory: stop another guest, or give this one less.

> [!PROBLEM] The hypervisor's commands are not found.
> Each runs on its own family and hardware: Integrity VM on PK-UX, Logical Domains on Solarix on a SPARC T, KVM on Linux from the Transition era.

> [!SEE] jsc:containers_and_helmsman, jsc:datacenters
