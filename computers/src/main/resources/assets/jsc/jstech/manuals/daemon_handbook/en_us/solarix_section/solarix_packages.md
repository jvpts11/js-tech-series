---
section: solarix_section
order: 373
---
# Packages on Solarix

You add programs to Solarix by their names, as on the other systems, from the network's Mirror. It has to hold Solarix's packages: upload the Solarix disc to it as solarix ([](jsc:mirror)). The tools changed with the edition ({{table}}).

Table: The tools of each edition

| To | Up to Solarix 10 | From Prophet Solarix 11 on |
| --- | --- | --- |
| install a program | `pkgadd -d <package>` | `pkg install <package>` |
| remove it | `pkgrm <package>` | `pkg uninstall <package>` |
| list what is installed | `pkginfo` | `pkg list` |
| look for one | `pkginfo -l <term>` | `pkg search <term>` |
| bring all up to date | none | `pkg update` |

The first ones handle SVR4 packages, the kind Unix used from System V on. The later pkg is the Image Packaging System's.

> [!DEFINE] SVR4 package
> A program packed as UNIX System V Release 4 packed it, which pkgadd installs.

```command
id: jsc:command/solarix/pkgadd
```

```command
id: jsc:command/solarix/pkgrm
```

```command
id: jsc:command/solarix/pkginfo
```

The programs are those of the other Unixes, and some of Sun's own: StellarOffice Writer, a word processor, and Sun Ray Server Software ([](jsc:sun_ray)), both from Solarix 8 on.

## Watching your programs with DTrace

DTrace, from Solarix 10, counts what your programs do while they run: their calls to the system, their disk, their network. Its page is with the other process tools ([](jsc:process_tools)). Chime, in the desktop's menu, shows the same in a window.

```command
id: jsc:command/solarix/dtrace
```

## If something goes wrong

> [!PROBLEM] could not resolve mirror://
> The computer is not on a network with a Mirror that is on. Connect it to one, or install the program from its disc ([](jsc:programs)).

> [!PROBLEM] unable to locate package
> The name is wrong, or the Mirror does not hold it yet. Upload the disc the program comes on.

> [!PROBLEM] command not found: pkgadd
> This is Prophet Solarix 11 or later. Use pkg install.

> [!SEE] jsc:solarix_editions, jsc:mirror, jsc:programs
