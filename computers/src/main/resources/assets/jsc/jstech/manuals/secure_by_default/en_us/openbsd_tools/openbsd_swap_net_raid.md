---
section: openbsd_tools
order: 415
---
# swapctl, sysctl, netstat, bioctl and the Data Compressor

swapctl lists the swap devices and how much of each is used: swapctl -l lists them, swapctl -s sums them up, and -k gives the sizes in kilobytes, as you would read them on any OpenBSD machine.

```command
id: jsc:command/openbsd/swapctl
```

sysctl reads the kernel's figures by name, written name=value: sysctl hw.physmem is the memory the machine has, in bytes, and sysctl vm.swap_total the room its swap has.

```command
id: jsc:command/openbsd/sysctl
```

netstat lists the machine's network connections: each line has its protocol, its queues, the local and the foreign address and its state. An ssh session you are in shows as ESTABLISHED, and netstat -a also lists sshd waiting for connections, as LISTEN.

```command
id: jsc:command/openbsd/netstat
```

bioctl says how a softraid volume stands: bioctl softraid0 lists its volumes with their status, size and device. On a machine with no softraid volume it tells you it cannot locate one.

```command
id: jsc:command/openbsd/bioctl
```

datacomp says what the Data Compressor is doing on a storage server. The Data Compressor is a package you install on a server: it packs the items kept on the server's bay drives, a fifth more on each drive, at two more ticks for every read. Type datacomp status to see whether it is packing, which drives it acts on and how much it has packed so far. On a server with no drive bays it is installed all the same and stays idle, and installing it there says so.

```command
id: jsc:command/openbsd/datacomp
```

> [!SEE] jsc:openbsd_disks, jsc:openbsd_wifi
