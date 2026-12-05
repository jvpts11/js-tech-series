---
section: mc_net_terminal
order: 114
---
# The Data Compressor at the MC-NET terminal

The Data Compressor works the same on an MC-NET machine as anywhere else, and you ask it how it stands from the terminal.

datacomp says what the Data Compressor is doing on a storage server. The Data Compressor is a package you install on a server: it packs the items kept on the server's bay drives, a fifth more on each drive, at two more ticks for every read. Type datacomp status to see whether it is packing, which drives it acts on and how much it has packed so far. On a server with no drive bays it is installed all the same and stays idle, and installing it there says so.

```command
id: jsc:command/mc_net/datacomp
```
