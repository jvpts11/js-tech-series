---
section: mc_net_terminal
order: 114
---
# The Data Compressor at the MC-NET terminal

The Data Compressor is a service that makes the drives of a storage server hold more: a fifth more items on each bay drive, at two more ticks for every read. That is worth it on a hard disk, and a poor trade on an NVMe, whose reads are quick ([](jsc:network_services)). It works the same on an MC-NET machine as anywhere else, and the datacomp command tells you how it stands.

It is a program of the Standard era, made by Vaultis, that you install on the server itself ([](jsc:network_services)). There is nothing to set: it packs from the moment it is installed.

Type datacomp status at the server's prompt to see whether it is packing, which drives it acts on and how much it has packed so far. It packs only the drives in the server's bays. On a server with no bays it is installed all the same, says so, and stays idle.

```command
id: jsc:command/mc_net/datacomp
```
