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
starts again. They are not machines of the network: they live inside their host and are reached through it.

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
`helmsman-agent`), and a container of it is given a memory limit (`-m`) and may publish a port (`-p 8080:80`):

- A running container holds what its program holds, up to its limit, and keeps its share of a core busy; the engine
  holds a little of its own while any runs.
- A program that asks more than its limit is stopped by the system at once, with the code a killed program ends
  with, 137.
- Two running containers cannot publish the same port.
- Containers stop when the machine starts again.

`harborer run`, `ps`, `stats`, `images`, `logs`, `stop`, `start` and `rm` work at the prompt; Harborer Desktop shows
the containers, their status, ports and processors, and runs a new one of any image on the registry.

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

- A guest as a machine of its own on the network, with its own address.
- Pods that hold memory on the nodes they run on.
- Volumes and images built on a machine.
