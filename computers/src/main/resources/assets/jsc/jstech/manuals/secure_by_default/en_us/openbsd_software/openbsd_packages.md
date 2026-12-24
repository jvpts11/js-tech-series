---
section: openbsd_programs
order: 409
---
# Packages with pkg_add

OpenBSD's package manager is three commands. pkg_add fetches a package from the network's Mirror and installs it, pkg_info lists what is installed, and pkg_delete takes a package off. pkg_add also installs a program from its CD, when you put the CD in a drive joined to the computer.

Table: The three tools

| Command | What it does |
| --- | --- |
| `pkg_add <package>` | Installs a package from the Mirror. |
| `pkg_add -u` | Brings every installed package up to the Mirror's version. |
| `pkg_add -un` | Lists what pkg_add -u would bring up, each package with its two versions, and installs nothing. |
| `pkg_info` | Lists the installed packages. |
| `pkg_info -Q <term>` | Searches the Mirror. |
| `pkg_delete <package>` | Takes a package off. |

1. Type pkg_info -Q and a word, such as pkg_info -Q screen, to find a package's name.
2. Type pkg_add and the name, such as pkg_add screenfetch.
3. Type the program's name to run it.

A package that holds a daemon installs it switched off ([](jsc:openbsd_daemons)).

```command
id: jsc:command/openbsd/pkg_add
```

```command
id: jsc:command/openbsd/pkg_info
```

```command
id: jsc:command/openbsd/pkg_delete
```

## If something goes wrong

> [!PROBLEM] pkg_add cannot find the package.
> The Mirror does not hold it, or it goes by another name. Look for it with pkg_info -Q and a part of the name; if it is not there, put its CD in a linked drive, or bring it to the Mirror ([](jsc:mirror)).

> [!PROBLEM] The service you installed does not run.
> It came switched off. Type rcctl enable and its name, then rcctl start and its name.

> [!SEE] jsc:openbsd_ports, jsc:mirror
