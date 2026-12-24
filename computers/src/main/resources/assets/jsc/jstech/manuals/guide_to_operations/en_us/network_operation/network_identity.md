---
section: network_operation
order: 102
icon: jsc:mainframe
---
# Network identity, conflicts and a network's end

Every network has an identity, which tells it apart from every other network. You never type that identity; the network shows a short form of it, over the tabs of the Network Manager on its Mainframe ([](jsc:network_manager)). What you need to know of it is one rule: one network, one Mainframe that runs it.

A Mainframe with no network yet lays down a new network of its own. A Mainframe that is wired into a segment already on a network adopts that network. A segment is the cables joined through a Mainframe, bridged into one.

{{table}} says how to read a Mainframe's assembly screen.

Table: Words on the Mainframe's screen

| Word | What it means |
| --- | --- |
| `ONLINE` | The Mainframe is running. |
| `OFFLINE` | The build is not valid, so it cannot run. |
| `READY` | The build is valid, and it is not running yet. |
| `THROTTLED` | It runs, but it is too hot and slows down ([](jsc:cooling)). |
| `STANDBY` | It is a failover member, waiting ([](jsc:failover)). |
| `CONFLICT` | The network is in conflict, shown in red. |
| `LINKED` | The Mainframe is joined to a network. |
| `--` | The Mainframe has no network. |

## Two Mainframes on one network

Two running Mainframes on one segment are a conflict. The network collapses until they are pulled apart: both stop being the network's owner. Only a running Mainframe counts as a rival; one that is switched off does not, and neither does a standby or a Subframe.

> [!WARNING] A conflict costs you: what the Operations were carrying at that moment is lost, and a tenth of what both networks store is corrupted, on the servers and on the public part of the Personal Computers. A Defrag of each disk gives most of it back ([](jsc:corruption_and_the_defrag)).

So before you wire a second Mainframe in, decide what it is to be. It can be a standby ([](jsc:failover)) or a Subframe ([](jsc:subframes)). Or it can keep a network of its own, which works with the first through gateways ([](jsc:wan_gateways)). A server can turn the cost off, in jscomputers-server.toml, with network_conflict under [item_loss].

When a conflict starts, the chat reads "[J's Computers] NETWORK_CONFLICT: two Mainframes share one network near", followed by the position of the Mainframe. When the conflict is over, the chat reads "[J's Computers] Network conflict resolved near" and the position.

Once the second Mainframe is gone from the segment, the one that is left runs the network again, and the conflict clears.

## When a network ends

When the last Mainframe of a network is broken, the network ends: its identity, its name, its addresses and its domains are freed. The storage stays where it is, and the servers keep their files, so when you plug a new Mainframe in, it lays down a new network that finds them. The new network has a name and addresses of its own; rename it to take the old name back. Switching a Mainframe off does not end its network: the data stops passing through it.

## The name of a network

A network's name is its own on the whole server: no two networks share one. You give it with Rename..., in the Network Manager, or with net name "a name" at the Mainframe's prompt, up to 32 letters. When you rename a network to a name another network holds, the Rename network dialog says so, and which network holds it.

> [!DEFINE] Failover
> A Mainframe that backs up the owner of its network, and takes over when that owner is gone.

> [!DEFINE] Standby
> A failover Mainframe that waits, powered and ready, without running the network.

## If something goes wrong

> [!PROBLEM] The screen says CONFLICT, and both Mainframes stop.
> Two Mainframes share one segment. Remove the cable that joins their segments, so that each network has one Mainframe. Then run the Defrag on the disks of both networks ([](jsc:corruption_and_the_defrag)).

> [!PROBLEM] Items are missing after a conflict.
> Those on their way were lost, and the event log says which. The corrupted ones are still on their disks, waiting for the Defrag ([](jsc:network_manager)).

> [!PROBLEM] The network is gone after you broke a Mainframe.
> That Mainframe was the last one of its network, so the network ended. Plug a new Mainframe in: it lays down a new network, which finds the storage and the servers' files. Rename it to take the old name back.

> [!PROBLEM] Renaming the network says the name is taken.
> Another network of the server holds that name. Choose another, or rename that network first.

> [!SEE] jsc:failover, jsc:network_manager, jsc:corruption_and_the_defrag
