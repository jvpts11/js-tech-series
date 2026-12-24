---
section: openbsd_updates
order: 411
---
# syspatch, the system's own patches

OpenBSD stays at release 7.5: what changes is its patches, the fixes the Blowfish Project makes to the release, which syspatch fetches for you from the network's Mirror and installs. The release has two, 001_ksh and 002_sshd.

Table: What syspatch does

| Command | What it does |
| --- | --- |
| `syspatch -c` | Lists the patches not installed yet. |
| `syspatch` | Installs them, and links the kernel anew. |
| `syspatch -l` | Lists the patches installed. |
| `syspatch -r` | Takes the last patch installed back off. |

1. Type syspatch -c to see what is waiting.
2. Type syspatch to install it all.
3. Type syspatch -l to check.

A patch fixes the system; the programs you added with pkg_add come up to date with pkg_add -u ([](jsc:openbsd_packages)).

```command
id: jsc:command/openbsd/syspatch
```

## If something goes wrong

> [!PROBLEM] syspatch says there is no route to the Mirror.
> The computer is not on a network with a Mirror ([](jsc:mirror)).

> [!PROBLEM] syspatch says nothing.
> There is nothing left to install: every patch is in.

> [!SEE] jsc:openbsd_packages
