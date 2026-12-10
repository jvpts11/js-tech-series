---
section: openbsd_boot_steps
order: 405
---
# What it prints as it comes up

Started, OpenBSD prints what it does, a line at a time: first the kernel, which finds the machine, then rc, the script that brings the system up.

```drawing jsc:boot 97 OpenBSD coming up on a Legacy machine.
{"system":"jsc:openbsd","name":"puffy","zoom":2}
```

## The kernel's lines

Table: What the kernel says

| Line | What it means |
| --- | --- |
| `booting hd0a:/bsd` | The kernel, bsd, is read from the first partition of the first disk. |
| `OpenBSD 7.5 (GENERIC) #79` | The release, and the kernel's name and number. |
| `real mem, avail mem` | The memory the machine has, and what is left once the kernel holds its share. |
| `cpu0` | The processor, its speed and its cores. |
| `wd0, sd0, cd0` | Each disk with its name and its size, and the CD Drive. |
| `em0` | The network card, when a cable joins the machine to a network. |
| `root on wd0a` | Where the system's files are, and where its swap is. |

## rc's lines

rc checks the file systems, switches pf on, starts the network, then starts what the system runs in the background in three rounds: the early ones (syslogd, pflogd), the network ones (sshd, when you said yes to it) and the local ones (cron, and xenodm once you switch it on). The last line is the date, in UTC. Then the login prompt comes ([](jsc:openbsd_first_login)).

> [!SEE] jsc:openbsd_daemons, jsc:openbsd_boot_prompt
