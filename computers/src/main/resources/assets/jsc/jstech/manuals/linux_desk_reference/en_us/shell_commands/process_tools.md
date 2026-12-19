---
section: shell_commands
order: 261
---
# Processes as a tree, and their priority

Beside ps and kill, every Unix and Linux has tools that show you the processes with their figures and change how much of the processors each gets.

htop prints a meter for each core of the processor, the memory and the swap, then every process as the tree it makes from the first process down, each with its user, its priority, its nice, its memory and its share of a processor. pstree prints the tree alone. Both print once, as top does here. On a Mainframe, htop ends with the network's engine and the index it keeps in memory: how much of it fits, and, when memory is short, what share waits on the disk and what gives it more room.

> [!DEFINE] Nice
> A process's place in the queue for the processors, from -20 for the most favoured to 19 for the least.

renice gives a running process another nice: `renice 10 -p 1234` gives that process a smaller share of the processors. killall ends every running process of a name, as kill ends one by its number, and killall -l lists the signals you can send. On Gentoo, rc-status lists the services OpenRC starts and whether each is started.

```command
id: jsc:command/linux/htop
```

```command
id: jsc:command/linux/pstree
```

```command
id: jsc:command/linux/renice
```

```command
id: jsc:command/linux/killall
```

```command
id: jsc:command/linux/rc-status
```

On FreeBSD, top -S shows the system's own processes too: idle, the kernel's threads and the interrupts. On Solarix 10 and newer and on FreeBSD, DTrace counts what each program does: dtrace -n with a probe counts the system calls of each program, and dtrace -l says how many probes there are.

```command
id: jsc:command/freebsd/top
```

```command
id: jsc:command/freebsd/dtrace
```

> [!SEE] jsc:processes_and_jobs
