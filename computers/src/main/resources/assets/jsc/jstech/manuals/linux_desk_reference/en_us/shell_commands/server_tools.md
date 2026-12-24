---
section: shell_commands
order: 262
---
# Virtual machines, containers and arrays

These are the commands of a Linux server that does the work of several: virtual machines with KVM, containers with Harborer, clusters of machines with Helmsman, disks that mirror each other with mdadm, and many machines set up at once with Courier. Each has a page of its own in the Guide to Operations, which explains the idea and goes through it step by step; here are the commands as you type them.

{{table}} says what each needs before you can type it.

Table: What each command needs

| Command | What it is for | Where it comes from |
| --- | --- | --- |
| `virsh, virt-install` | Virtual machines ([](jsc:virtual_machines)) | The system, on a computer from the Transition era on |
| `harborer` | Containers ([](jsc:containers_and_helmsman)) | The program Harborer |
| `helmsman` | A cluster that runs containers ([](jsc:containers_and_helmsman)) | The program Helmsman |
| `mdadm` | RAID 1 arrays ([](jsc:md_raid)) | The system |
| `courier-play` | The same setup on many machines ([](jsc:courier_and_beacon)) | The program Courier |

You install a program from its disc or by its name from the Mirror ([](jsc:software_commands)).

## Virtual machines

virsh lists the KVM guests and starts, stops and removes one; virt-install makes a new guest with the cores and the memory you give it.

```command
id: jsc:command/linux/virsh
```

```command
id: jsc:command/linux/virt-install
```

## Containers and clusters

harborer runs containers from images and lists them; helmsman joins machines into a cluster and keeps deployments running over it.

```command
id: jsc:command/linux/harborer
```

```command
id: jsc:command/linux/helmsman
```

## Mirrored disks, and many machines

mdadm makes RAID 1 arrays of two disks, puts a disk in place of one that failed, and stops an array; courier-play runs a playbook over the machines of an inventory.

```command
id: jsc:command/linux/mdadm
```

```command
id: jsc:command/linux/courier-play
```

## If something goes wrong

> [!PROBLEM] The shell does not find virsh.
> KVM needs Linux on a computer of the Transition era or newer. PK-UX and Solarix have hypervisors of their own ([](jsc:virtual_machines)).

> [!PROBLEM] The shell does not find harborer, helmsman or courier-play.
> The program is not installed on this computer. Install it first ([](jsc:software_commands)).

> [!SEE] jsc:virtual_machines, jsc:containers_and_helmsman, jsc:md_raid, jsc:courier_and_beacon
