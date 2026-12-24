---
section: pk_ux_section
order: 380
---
# The PK-UX editions and Integrity VM

PK-UX is Pakard's Unix, for servers that must not stop. It runs on an Itanic processor alone, so you need one of Pakard's machines, or a server with that processor ([](jsc:workstation_computers), [](jsc:processors)). It comes up at CDE, in Pakard's colours ([](jsc:cde)).

There are three editions ({{table}}). Take the newest your computer's era allows.

```table
{"caption": "The PK-UX editions", "heads": ["Edition", "From the era", "Disk it takes", "Memory while it runs"], "rows": [[{"words": "PK-UX 11i v1.5"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "PK-UX 11i v2"}, {"words": "Legacy"}, {"amount": 6144, "unit": "MB"}, {"amount": 384, "unit": "MB"}], [{"words": "PK-UX 11i v3"}, {"words": "Transition"}, {"amount": 10240, "unit": "MB"}, {"amount": 1024, "unit": "MB"}]]}
```

> [!DEFINE] PK-UX 11i v1.5
> The first PK-UX for the Itanic, of the Legacy era.

> [!DEFINE] PK-UX 11i v2
> The second PK-UX of the Legacy era.

> [!DEFINE] PK-UX 11i v3
> The PK-UX of the Transition era.

## Installing it

You install it from its disc, which you get as any other system's ([](jsc:installing)), or over the network from an Ignis-UX server ([](jsc:pk_ux_admin)). The installer asks everything on one page.

1. Start the computer from the disc.
2. Choose the disk with UP and DOWN. If it holds another system, press 1 to erase it, or 2 to install beside it.
3. Type the computer's name, and press [[Enter]].
4. Wait for the copy, take the disc out, and press [[Enter]] to restart.

It worked when CDE comes up. The System Administration Manager, in its Applications, leads you to every setting, area by area.

## Integrity VM

Integrity VM splits an Itanic server into virtual machines, each a computer of its own on the network ([](jsc:virtual_machines)). It comes with PK-UX. The server keeps 1 core and 1.5 GB of memory for itself, and each guest pays 8% of its processors to run.

1. Make a guest: hpvmcreate -P web -c 1 -r 2G gives it the name web, 1 core and 2 GB.
2. Start it: hpvmstart -P web.
3. Type hpvmstatus. It worked when the guest is listed as running.

hpvmconsole opens the guest's own screen, hpvmstop stops it, hpvmmodify gives it other cores or memory while it is stopped, and hpvmremove takes it away. The Integrity VM Manager does the same in a window.

```command
id: jsc:command/pk_ux/hpvmstatus
```

```command
id: jsc:command/pk_ux/hpvmcreate
```

```command
id: jsc:command/pk_ux/hpvmstart
```

```command
id: jsc:command/pk_ux/hpvmstop
```

```command
id: jsc:command/pk_ux/hpvmmodify
```

```command
id: jsc:command/pk_ux/hpvmremove
```

```command
id: jsc:command/pk_ux/hpvmconsole
```

## If something goes wrong

> [!PROBLEM] The installer says PK-UX needs other hardware.
> The processor is not an Itanic, or the computer is older than the edition. No other processor runs it.

> [!PROBLEM] A guest does not start.
> It asks for more cores or memory than the server has free. Stop another guest, or give this one less with hpvmmodify.

> [!SEE] jsc:pk_ux_admin, jsc:virtual_machines, jsc:the_systems
