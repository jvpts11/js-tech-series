---
section: sharing_knot
order: 500
---
# KnotHub

KnotHub is the service that keeps what you save with Knot: every file of every repository, and every revision of each one ([](jsc:knot)). You need one for the whole network. It has no window of its own: you install it once, and Knot does the rest.

It is installed on a Server, one of the computers in a Server Rack ([](jsc:server_racks)). It does not run on the Mainframe or on a desktop. To start one:

1. Put a Server in a Server Rack that is on the network, install a system on it ([](jsc:installing)), and switch it on.
2. Install KnotHub on it. It comes on a USB stick of the Standard era, or from a Mirror that holds it, as knothub ([](jsc:knot_and_knothub)). It takes 64 megabytes (MB) of disk.
3. Leave the Server on. Open Knot on any computer of the network: its status line says "KnotHub on" and the Server's name.

Each Server keeps its own repositories, and the source is saved with that Server item. If you take the Server out of the rack, its history goes with it. Knot uses the first running KnotHub it finds on the network, in the order the network lists its Servers. So keep only one: with two, the second is never asked.

A network with no KnotHub of its own uses one on a network it is federated with. The port of the KnotHub's network decides what yours may do there: with leave to see, you read and pull, and with leave to send, you commit ([](jsc:fed_rights_table)).

A KnotHub on a Server that is switched off does not answer. The window then shows no commits, and its status line reads "No KnotHub reaches this network".

> [!WARNING] Uninstalling KnotHub deletes all its source: every file and every revision. Its numbering starts again at revision 1.

## If something goes wrong

> [!PROBLEM] The window says No KnotHub reaches this network, and it shows no commits.
> Put a Server with KnotHub installed in a Server Rack, and switch the Server on ([](jsc:server_racks)).

> [!PROBLEM] The repositories are gone, and the KnotHub answers.
> Knot found another KnotHub first, or this one was uninstalled and starts anew. The status line names the Server it is on. Switch off the KnotHub you do not want.

> [!PROBLEM] Commit or Pull says No system disk.
> Put a system disk in the computer you are at ([](jsc:knot)).

> [!PROBLEM] knot pull says a file has no revision of that number.
> The revision was dropped, since a file keeps the last 64 revisions, or the KnotHub was reset. Pick another from knot log.

> [!SEE] jsc:knot, jsc:server_racks
