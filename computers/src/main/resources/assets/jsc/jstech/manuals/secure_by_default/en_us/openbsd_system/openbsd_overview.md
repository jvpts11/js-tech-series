---
section: openbsd_basics
order: 400
---
# OpenBSD on this computer

OpenBSD is a UNIX-like system made by the Blowfish Project, and it is secure by default: it starts at its terminal with only what it needs switched on, and everything else waits for you to switch it on. Its mark is Puffy, the blowfish.

Why would you choose it? It is small, it asks for an old machine, and it does nothing you did not tell it to, which is what you want of a server that other people's networks reach. For a first computer with a desktop, another system is less work ([](jsc:the_systems)).

> [!DEFINE] Secure by default
> A system that comes up with as little running as it can, so nothing runs that you did not ask for.

OpenBSD needs Legacy hardware or newer. It takes 1,024 MB of disk space, less when you leave sets out at the installer, and 12 MB of memory while it runs.

```table
{"caption": "OpenBSD at a glance", "rows": [[{"words": "Minimum hardware era"}, {"words": "Legacy"}], [{"words": "Disk space of the installed system"}, {"amount": 1024, "unit": "MB"}], [{"words": "Memory while it runs"}, {"amount": 12, "unit": "MB"}], [{"words": "Release"}, {"words": "OpenBSD 7.5"}], [{"words": "Kernel"}, {"words": "GENERIC#79"}], [{"words": "Shell"}, {"words": "ksh"}], [{"words": "Package manager"}, {"words": "pkg_add"}], [{"words": "Console"}, {"words": "ttyC0"}]]}
```

## How this book goes

The chapters follow what you do with a new OpenBSD machine, in order: you find its CD, you install it, you watch it come up the first time, you switch on what it should run, you add programs and patches, and you learn the tools that look after it. The last chapter is for the day its kernel stops.

> [!SEE] jsc:the_systems, jsc:openbsd_getting_it, jsc:openbsd_installer
