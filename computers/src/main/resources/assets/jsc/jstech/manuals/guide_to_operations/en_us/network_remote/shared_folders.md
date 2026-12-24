---
section: network_remote
order: 110
icon: jsc:server
---
# Shared folders

A folder on your computer can be shared with the other computers of the network, so a file you leave in it is within reach of all of them, with no floppy or USB stick to carry. Only files are shared this way: the items of the network have their own storage ([](jsc:items_as_data)).

A shared folder is seen by its path, which starts with two backslashes, then the computer's name, then the share's name: \\\\computer\\name. On Linux, a BSD or another UNIX the same folder is /net/computer/name.

## Sharing a folder

On a desktop, open Settings, go to the Network page, type the folder under Shared folders, such as C:\\pub, and press Share read-only or Share for writing. In Files, Frames has it at hand as well: Share this folder on Frames XP, Share with on Frames 7, and the Share tab on Frames 10. At a prompt you use the config command, on any system that keeps files.

Table: The share commands

| Command | What it does |
| --- | --- |
| `config share <folder> [read\|write]` | Shares the folder. Read only, unless you say write. |
| `config unshare <name>` | Closes that share. |
| `config` | Lists the shares, or none when there are none, among the computer's settings. |
| `config netshare <0-1000>` | Sets the public share of the system disk, from 0 to 1000 permille: how much of the items on it the network may take. |

A share takes its name from the last part of its folder's path, and a drive root such as C: is named c. So C:\\docs\\plans is shared as plans. Two folders cannot share one name, and a computer shares at most 16 folders. To change a share from reading to writing, share the same folder again.

The netshare is another thing: it has to do with items, not files, and has its own page ([](jsc:local_storage)).

## Opening one

In Files, the network's place in the tree (Network, or My Network Places and Network Neighborhood on the older Frames) lists the computers that share something, and each opens to its folders. At a prompt, use the path where you would use a folder of your own, as in dir \\\\vault\\pub or ls /net/vault/pub.

The path below a share is followed on the owner's computer, exactly as it would be at that computer's own prompt. That computer has to be on, and nobody can go above the shared folder.

## If something goes wrong

> [!PROBLEM] The share is refused, with a message that it has no such folder.
> The folder does not exist. Check its name, and share a folder that exists.

> [!PROBLEM] Another folder is already shared under that name.
> Two folders cannot share one name. Unshare the other one with config unshare first.

> [!PROBLEM] This computer already shares 16 folders.
> Unshare one of them with config unshare first.

> [!PROBLEM] The answer is "machine is powered off", or "host not found on this network".
> The computer that shares is off, or its name is another. Type ssh alone to see the names ([](jsc:remote_access)).

> [!PROBLEM] The answer is "connection timed out", or the folder is not seen on the network.
> A firewall closes the port of shared folders: 445 for a Frames computer, 2049 for a Linux, a BSD or another UNIX. Let it in on the computer that shares, and out on yours ([](jsc:firewalls)).

> [!PROBLEM] A write is refused.
> The share was opened for reading only. Ask its owner to share it with write.
