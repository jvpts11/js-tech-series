---
section: wrk_iron_parts
order: 756
---
# Zones, or walls without a floor

Solarix from version 10 on has a cheaper trick. A zone looks like a machine from inside and from the network, with its own name, address and files, and underneath it all there is one system, doing the work of several and hoping nobody notices.

> [!DEFINE] Zone
> An environment of its own on a Solarix server, which shares the server's system and costs 128 MB.

1. `zonecfg -z shop create` makes it.
2. `zonecfg -z shop set capped-memory=2G` says the most its programs may hold. Skip it, and the zone may eat the server.
3. `zonecfg -z shop set cpu-shares=20` says how loudly it may ask for the processors when everybody does. A zone with 20 shares gets twice what one with 10 shares gets.
4. `zoneadm -z shop install`, then `zoneadm -z shop boot`.
5. `zlogin shop` puts you inside, until you type exit.

You could make dozens of them on one server. People did. Then the server was switched off for a minute, and everybody found out together what had been living on it.

> [!PROBLEM] zlogin says "login allowed only to running zones".
> The zone is installed and asleep. Boot it with zoneadm.

> [!SEE] jsc:solarix_zones, jsc:virtual_machines
