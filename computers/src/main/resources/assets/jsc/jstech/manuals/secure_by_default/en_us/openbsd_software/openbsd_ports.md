---
section: openbsd_programs
order: 410
---
# The ports tree

The ports tree is the recipe of every program, to build on your own computer rather than fetch built. On OpenBSD you fetch the tree with cvs, and build a port with make, which needs the comp set ([](jsc:openbsd_getting_it)).

1. Type cvs -q checkout -P ports to lay the tree out under /usr/ports.
2. Go to a port's folder, such as cd /usr/ports/sysutils/screenfetch.
3. Type make install clean to build it, install it and clean up.
4. Later, type cvs -q update -Pd in /usr/ports to bring the tree up to date.

```command
id: jsc:command/openbsd/cvs
```

```command
id: jsc:command/openbsd/make
```

## If something goes wrong

> [!PROBLEM] The prompt says ksh: make: not found.
> The comp set was left out at the installer. Install the system again with it, or fetch the package with pkg_add.

> [!SEE] jsc:openbsd_packages
