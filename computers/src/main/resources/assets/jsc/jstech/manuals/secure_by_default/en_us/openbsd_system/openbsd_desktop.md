---
section: openbsd_running
order: 408
---
# A desktop on OpenBSD

OpenBSD takes the same desktops FreeBSD takes: KDE Plasma, GNOME and Cinnamon, from the Mirror with pkg_add ([](jsc:openbsd_packages)), and CDE. Every desktop hangs the same picture of the sea, with Puffy swimming in it.

```drawing jsc:desktop 97 KDE Plasma on OpenBSD.
{"system":"jsc:openbsd","desktop":"jsc:kde_plasma"}
```

A desktop installed still comes up at the terminal: its display manager, xenodm, starts it, and xenodm is a daemon that ships switched off.

1. Type pkg_add kde-plasma, or the desktop you want.
2. Type rcctl enable xenodm, so the desktop starts with the computer.
3. Type rcctl start xenodm to bring it up now, or reboot.

The desktop's programs, its windows and its Wi-Fi are those of the desktop itself ([](jsc:unix_desktops)).

## If something goes wrong

> [!PROBLEM] A desktop is installed and the computer still starts at the terminal.
> xenodm is off, which is how OpenBSD ships. Type rcctl enable xenodm, and rcctl start xenodm to bring it up now.

> [!SEE] jsc:openbsd_daemons, jsc:unix_desktops
