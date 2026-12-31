# Virtual machines, zones, containers and clusters

One server can be many. A hypervisor splits it into virtual machines, each with its own system; a Solarix server
splits itself into zones that share one system; a Linux machine runs containers that share its system too; and a
cluster spreads work over many machines so that one of them stopping does not stop the work. All four are real
costs and real savings: what a guest is given, nobody else has.

## Hypervisors and guests

Each family brings its own hypervisor:

| Hypervisor | Runs on | What the host keeps | What a guest pays to run |
|---|---|---|---|
| Integrity VM | PK-UX on an Itanic server | one core and 1.5 GB | 8 % of its processors |
| Logical Domains | Solarix on a SPARC T server | an eighth of the threads and 4 GB (the control domain) | almost nothing: the firmware splits |
| KVM | Linux, from the Transition era | one core and 1 GB | 6 % of its processors |

A guest has a name, a system, its virtual processors and its memory. It is given them when it starts and gives them
back when it stops; a guest that asks more than is free does not start, and says why. Guests stop when their host
starts again.

Each running guest, and each running zone, is a computer of the network of its own
([The internet of the world](internet.md)): its own address and hostname, its own programs and services, and its own
files, kept in a folder of its host's disk that is its root (a zone's zonepath root, the hypervisor's folder for a
virtual machine). What it serves
answers at its own address, so two guests serve two different sites on the same port. A guest is reached with `ssh` by
its name, a zone also with `zlogin` from its host; every line after runs inside it, until exit. Its programs run on its
share of the host's processors: a guest on its virtual processors, a zone on its CPU shares. The servers of a rack run
guests as any server does.

The tools are the real ones' parodies: `hpvmstatus`, `hpvmcreate`, `hpvmstart`, `hpvmstop`, `hpvmmodify`,
`hpvmremove` and `hpvmconsole` on PK-UX; `ldm` on Solarix; `virsh` and `virt-install` on Linux. The Integrity VM
Manager shows the same in a window, with each guest's processors over the last hour, and the Virtual Machine Console
shows a guest's own screen: its firmware's boot manager, then its login line.

## Zones

From Solarix 10 on, a server can hold zones: environments with their own name and services on the same system.
`zonecfg` makes and sizes them, `zoneadm` installs, boots and halts them. Each zone's CPU shares say what part of the
busy processors it gets beside the others, its memory cap the most its programs may hold; a running zone holds 128 MB
for its own services. The Solaris Container Manager shows them, their use and their alarms.

## Containers: Harborer

On Linux, Harborer runs programs from images in containers that share the machine's own system, so there is no
second system to pay for. An image comes from the network registry (`webshop`, `itemindex`, `beacon`, `mirror`,
`helmsman-agent`), or is the player's own: `harborer build` reads a **Harborfile** (FROM, COPY, EXPOSE, CMD) and makes
an image of a program or a site, `push` puts it on the network's Mirror and `pull` brings it to another machine. A
container of one runs that program with a disk and ports of its own. A container is given a memory limit (`-m`) and may
publish a port (`-p 8080:80`), where what it runs answers the rest of the network:

- A running container holds what its program holds, up to its limit, and keeps its share of a core busy; the engine
  holds a little of its own while any runs.
- A program that asks more than its limit is stopped by the system at once, with the code a killed program ends
  with, 137.
- Two running containers cannot publish the same port.
- Containers stop when the machine starts again.

`harborer run`, `ps`, `stats`, `images`, `logs`, `stop`, `start`, `rm`, `build`, `push`, `pull` and `rmi` work at the
prompt; Harborer Desktop shows the containers, their status, ports and processors, the images and the builds, and runs
a new one of any image. Helmsman runs the registry's images only.

## Clusters: Helmsman

Helmsman keeps deployments running over a cluster of the network's machines. One machine is the control plane
(`helmsman init`); the others join it as nodes (`helmsman join`). A deployment asks so many copies of an image; its
pods are spread over the nodes in turn. A node is ready while its machine answers: when one stops, its pods move to
the next node that answers, and go back home when it is ready again. The cluster writes down what happened, and the
Helmsman Dashboard shows the deployments, the nodes with their load and the events.

## Clusters: Serviceward

On PK-UX, a Serviceward cluster names its nodes and its packages. A package runs on the first node of the cluster's
order that answers and has its service installed; when that node falls, the next one takes it, and the network
reaches it there.

## What is left for later

- Pods that hold memory on the nodes they run on.
- Volumes and images built on a machine.
