---
section: shell_commands
order: 262
---
# Virtual machines, containers and arrays

A Linux server from the Transition era runs virtual machines with KVM, containers with Harborer and clusters with Helmsman, and mirrors its disks with mdadm. Each is described in the Guide to Operations ([](jsc:virtual_machines), [](jsc:containers_and_helmsman), [](jsc:md_raid), [](jsc:courier_and_beacon)); here are their commands as you type them.

virsh lists the KVM guests and starts, stops and removes one; virt-install makes a new guest with the cores and the memory you give it.

```command
id: jsc:command/linux/virsh
```

```command
id: jsc:command/linux/virt-install
```

harborer runs containers from images and lists them; helmsman joins machines into a cluster and keeps deployments running over it.

```command
id: jsc:command/linux/harborer
```

```command
id: jsc:command/linux/helmsman
```

mdadm makes, grows and stops RAID 1 arrays of two disks; courier-play runs a playbook over the machines of an inventory.

```command
id: jsc:command/linux/mdadm
```

```command
id: jsc:command/linux/courier-play
```
