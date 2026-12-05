---
section: prompt_system
order: 244
---
# hostname and the Data Compressor

hostname prints the name of the computer you are at: the name it was given when its system was installed, which is the PC's own name. Other machines on the network know it by that name.

```command
id: jsc:command/frames/hostname
```

datacomp says what the Data Compressor is doing on a storage server. The Data Compressor is a package you install on a server: it packs the items kept on the server's bay drives, a fifth more on each drive, at two more ticks for every read. Type datacomp status to see whether it is packing, which drives it acts on and how much it has packed so far. On a server with no drive bays it is installed all the same and stays idle, and installing it there says so.

```command
id: jsc:command/frames/datacomp
```
