---
section: openbsd_guards
order: 413
---
# doas, a command as another user

doas runs a command as another user, root unless -u names one: doas pkg_add screenfetch installs a package with root's rights, doas -u player ls lists a folder as player.

Its one rule, permit persist :wheel in /etc/doas.conf, lets the wheel group do it, and root is in the wheel group. Until there are accounts you are root, so doas runs what you give it.

Table: What doas takes

| Typed | What it does |
| --- | --- |
| `doas <command>` | Runs the command as root. |
| `doas -u <user> <command>` | Runs it as that user. |
| `doas -C /etc/doas.conf <command>` | Says whether the rules permit it, without running it. |

```command
id: jsc:command/openbsd/doas
```

> [!SEE] jsc:openbsd_pf
