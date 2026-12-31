---
section: mint_system
order: 297
---
# Making the partitions yourself

You can give a folder of Linux a partition of its own. The one worth having is /home, where your files are: install the system again over its own partition, and /home is as you left it. A folder on its own partition also cannot fill the disk of the others.

> [!DEFINE] Mount point
> The folder a partition is seen as. The one at / holds the system, and everything no other partition holds.

In Linux Mint's installer, choose Something else on the first page and press Continue. You get a table of every disk, with its partitions and its free space.

{{table}} shows the folders that can be on their own.

Table: The folders that can have a partition

| Mount point | What is in it |
| --- | --- |
| `/` | The system. Nothing is installed without it. |
| `/home` | Your files. |
| `/boot` | What starts the system. |
| `/var` | Logs, mail and databases. |
| `/srv` | What the computer serves to the network. |

1. Click a line that says free space, and press +.
2. Type the size in megabytes. Leave it to use all of the free space.
3. Open Use as, and choose the file system. Ext4 is a good choice.
4. Open Mount point, and choose / for the first partition. The list says which folders are taken, and by which partition.
5. Press OK, and do the same for /home.
6. Press Install Now.

It worked when df shows a line that ends in /home, after the computer starts from its own disk.

A partition is made or deleted the moment you press OK or -, as in the other installers. Revert only forgets the mount points.

All the folders are on the disk the system is on. A partition of another disk is a drive of its own, under /media.

> [!NOTE]
> To install again and keep your files, choose the same partition for /home, press Change... and leave Format the partition without a tick.

## If something goes wrong

> [!PROBLEM] Install Now does nothing, and a line in red shows under the table.
> No partition is mounted at /. Choose one, press Change... and give it the mount point /.

> [!PROBLEM] Mount point is grey.
> The partition is used as swap, FAT32 or the EFI partition, which hold no folder of Linux. Choose Ext4 in Use as.

> [!PROBLEM] The files in /home are gone after installing again.
> Format the partition was ticked for it.

> [!SEE] jsc:mint_install, jsc:nixos_by_hand
