---
section: solarix_section
order: 371
---
# Zones and logical domains

A server with more power than one job needs can do the work of several. From Solarix 10 on, you split it into zones: environments with their own name, address and services, on the same system ([](jsc:virtual_machines)). A zone costs less than a virtual machine, because it shares the system: a running one holds 128 MB for its own services.

1. Make the zone: zonecfg -z web create.
2. Set its limits, if you want any: zonecfg -z web set cpu-shares=20, and zonecfg -z web set capped-memory=2G.
3. Install it: zoneadm -z web install.
4. Start it: zoneadm -z web boot. It worked when zoneadm list -cv shows it running.

The CPU shares say what part of the busy processors a zone gets beside the others. The memory cap is the most its programs may hold. zoneadm also halts a zone, boots it again and uninstalls it, and zonecfg deletes it.

```command
id: jsc:command/solarix/zonecfg
```

```command
id: jsc:command/solarix/zoneadm
```

A running zone is a computer of its own on the network, with its own address: the programs and services you start in it answer there, a site, a port or ssh, as a machine's do. zlogin and the zone's name give you a shell inside it, its files the zone's own under its zonepath, until you type exit.

```command
id: jsc:command/solarix/zlogin
```

With a desktop, the Solaris Container Manager shows the zones in a window, with what each one uses against its shares and its cap.

## Logical domains

On a SPARC T server, the firmware splits the machine into logical domains, each with a whole system of its own. The first one, primary, is the server's, and keeps an eighth of the threads and 4 GB of memory. ldm list shows them all.

1. Add a domain: ldm add-domain web.
2. Give it threads and memory: ldm set-vcpu 16 web, and ldm set-memory 8G web.
3. Bind it and start it: ldm bind web, then ldm start web.

```command
id: jsc:command/solarix/ldm
```

## If something goes wrong

> [!PROBLEM] zlogin says "login allowed only to running zones".
> The zone is installed and not started. Type zoneadm -z and its name, then boot.

> [!PROBLEM] zlogin says the zone is unknown.
> There is no zone of that name. zoneadm list -cv lists them all.

> [!PROBLEM] ldm does nothing on your server.
> Only a SPARC T server has logical domains. Use zones, which every machine with Solarix 10 or later has.

> [!SEE] jsc:virtual_machines, jsc:solarix_editions, jsc:workstation_computers
