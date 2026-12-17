---
section: solarix_section
order: 371
---
# Zones and logical domains

From Solarix 10 on, you split one server into zones: environments with their own name and services on the same system ([](jsc:virtual_machines)). zonecfg makes a zone and sets its CPU shares and its memory cap; zoneadm installs it, boots it and halts it, and lists the zones with list -cv.

```command
id: jsc:command/solarix/zonecfg
```

```command
id: jsc:command/solarix/zoneadm
```

On a SPARC T server, the firmware splits the machine into logical domains, each a whole system: ldm adds a domain, gives it threads and memory, starts it and stops it.

```command
id: jsc:command/solarix/ldm
```
