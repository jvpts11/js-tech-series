---
section: shell_commands
order: 261
---
# Processes as a tree, and their priority

Beside ps and kill ([](jsc:processes_and_jobs)), these tools show you every process with its figures, the windows of the desktop included, and change how much of the processors each gets. Use them when a computer is slow and you want to know what is taking it. They come with the system.

htop prints a meter for each core of the processor, 8 cores at most, and one for the memory, then every process as the tree it makes from the first process down, each with its user, its priority, its nice, its memory and its share of a processor. pstree prints the tree of names alone. Both print once and give the prompt back, as top does here: type the command again for new figures.

On a Mainframe, htop ends with the network's engine and the index it keeps in memory: how much of it fits, and, when memory is short, what share waits on the disk and what gives it more room.

{{table}} shows which systems have each tool.

Table: Where each tool is

| Tool | Systems |
| --- | --- |
| `htop` | Linux, FreeBSD, OpenBSD and NetBSD |
| `pstree` | Linux |
| `renice` | Every Unix system |
| `killall` | Linux, FreeBSD, OpenBSD and NetBSD |
| `rc-status` | Gentoo |
| `top` | Linux and FreeBSD |
| `dtrace` | FreeBSD, and Solarix 10 and newer |

> [!DEFINE] Nice
> A process's place in the queue for the processors, from -20 for the most favoured to 19 for the least.

To make room for the work that matters:

1. Type htop and look for the process with the biggest share of a processor. Its number is in the first column.
2. Type renice 10 -p and that number. The process goes on, with a smaller share.
3. If you do not need it at all, end it with kill and its number, or with killall and its name.

killall ends every running process of a name, and killall -l lists the signals you can send. On Gentoo, rc-status lists the services that OpenRC, its first process's helper, starts and whether each is started; the other distributions have systemctl ([](jsc:root_services_and_compressor)).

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

## On FreeBSD and Solarix

On FreeBSD, top -S shows the system's own processes too: idle, the kernel's threads and the interrupts. On Solarix 10 and newer and on FreeBSD, DTrace counts what each program does: dtrace -n with a probe counts the system calls of each program, and dtrace -l says how many probes there are.

```command
id: jsc:command/freebsd/top
```

```command
id: jsc:command/freebsd/dtrace
```

## If something goes wrong

> [!PROBLEM] renice says "No such process".
> The process has ended, or the number is another one. Type htop and take the number from its first column.

> [!PROBLEM] killall says no process was found.
> Type the name as htop writes it in its last column, without the folder before it.

> [!SEE] jsc:processes_and_jobs
