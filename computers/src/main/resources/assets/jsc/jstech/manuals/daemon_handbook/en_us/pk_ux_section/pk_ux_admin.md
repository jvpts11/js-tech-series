---
section: pk_ux_section
order: 381
---
# Depots, packages and clusters on PK-UX

Once PK-UX runs, its prompt does four jobs for you: it installs PK-UX on other machines, it adds programs, it shows how busy the machine is, and it keeps a cluster's services running. Each has a window too, in CDE's Applications.

## Installing over the network with Ignis-UX

Ignis-UX installs this machine's PK-UX on other Itanic machines, with nobody at their keyboards.

1. Type make_depots. It makes this machine an install server.
2. Type add_new_client and the name of the machine to install: the one you gave it in its window, or its hostname when it has a system already.
3. Start that machine from the network, in its firmware ([](jsc:network_boot)). It finds the server and installs by itself.

remove_client forgets a machine.

> [!WARNING] The install goes on the machine's disk with no question asked, so name only machines you want to install.

```command
id: jsc:command/pk_ux/make_depots
```

```command
id: jsc:command/pk_ux/add_new_client
```

```command
id: jsc:command/pk_ux/remove_client
```

## Adding programs

You add programs as Software Distributor packages, which PK-UX calls bundles. swinstall installs one from the network's Mirror, which PK-UX calls the depot, swremove removes it, and swlist lists what is installed. The Mirror has to hold PK-UX's packages: upload the PK-UX disc to it as pkux ([](jsc:mirror)).

```command
id: jsc:command/pk_ux/swinstall
```

```command
id: jsc:command/pk_ux/swremove
```

```command
id: jsc:command/pk_ux/swlist
```

## Seeing how busy it is

glance shows how busy the processors, the disk and the memory are, then every process. GlancePlus shows the same as graphs.

```command
id: jsc:command/pk_ux/glance
```

## Knowing the machine

Six commands say what a PK-UX machine is made of, and none of them changes anything. machinfo prints its processors, its memory, its board and its system. ioscan lists every device with the driver that has it, and ioscan -C disk only the disks. bdf says how full each file system is, in kilobytes; df says it in larger units.

```command
id: jsc:command/pk_ux/machinfo
```

```command
id: jsc:command/pk_ux/ioscan
```

```command
id: jsc:command/pk_ux/bdf
```

parstatus shows the hard partitions the machine is cut into, which is one for a machine of one board. kctune lists the kernel's limits, how many processes and open files there may be, and they grow with the memory. setboot says which disk the machine starts from, and which it tries when that one fails; you choose them in the firmware's setup ([](jsc:firmware)).

```command
id: jsc:command/pk_ux/parstatus
```

```command
id: jsc:command/pk_ux/kctune
```

```command
id: jsc:command/pk_ux/setboot
```

## Keeping a cluster's services running

Serviceward keeps a cluster's packages running: when the server that runs one falls, the next one takes it ([](jsc:courier_and_beacon)). A package here is a service, such as the Backup Service, installed on two servers or more.

1. Type cmapplyconf, the cluster's name and the hostnames of its nodes in the order you want, as in cmapplyconf web pk-1 pk-2.
2. Type cmmakepkg and the service's full name, as in cmmakepkg backup_service.
3. Type cmviewcl. It worked when the package says up, running, and the node it is on.

cmdeleteconf takes the cluster apart. The services stay installed.

```command
id: jsc:command/pk_ux/cmapplyconf
```

```command
id: jsc:command/pk_ux/cmmakepkg
```

```command
id: jsc:command/pk_ux/cmviewcl
```

```command
id: jsc:command/pk_ux/cmdeleteconf
```

## If something goes wrong

> [!PROBLEM] The machine to install waits, and no server answers.
> Its name is not in the server's list, or the two are not on the same network. Type add_new_client and its hostname on the server.

> [!PROBLEM] cmviewcl says "no cluster on this node; cmapplyconf makes one."
> Make the cluster first, with cmapplyconf.

> [!PROBLEM] cmviewcl shows a package down.
> No node that answers has that service installed, or its name was typed wrong: write it whole, in small letters with underscores.

> [!SEE] jsc:pk_ux_editions, jsc:courier_and_beacon, jsc:network_boot
