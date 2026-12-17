---
section: netbsd_section
order: 390
---
# NetBSD's pkgsrc, swap and desktop

NetBSD runs on an x86, a 68k, a PowerPC, a SPARC or an ARM. Its packages come built from the network's mirror, or you build them from pkgsrc, the tree of their recipes under /usr/pkgsrc: cvs checkout pkgsrc fetches the tree, and make install in a package's folder builds it.

```command
id: jsc:command/netbsd/cvs
```

swapctl -l lists each swap area the machine has, with how much of it is used, and swapctl -s gives you their total.

```command
id: jsc:command/netbsd/swapctl
```

> [!DEFINE] CTWM
> The window manager NetBSD's X starts: its workspaces, its icon manager, and X's own clients, xterm, xedit, xcalc and xman.
