---
section: supercomputing
order: 80
icon: jsc:cluster_management_computer
---
# Groups of servers

The Cluster Manager runs any server the network reaches, not only those of a cluster ([](jsc:cluster_manager)). Put the servers that do one job in a group, such as your web servers or your storage, and you watch them, get their alerts and install on them together. The ones you add to a group are managed.

> [!DEFINE] Admin password
> What a server's admin sets with passwd --admin at its prompt; a Cluster Manager must give it to add the server. A server without one takes anyone's management.

> [!DEFINE] Standalone servers
> The group of servers added by hand without a group's name.

## Making a group

1. In the Inventory tab, press New group... and give it a name.
2. In "Add a server", type the server's name or address, its admin password if it has one, and the group.
3. Press Add. The server moves into the group, and counts as managed from then on. Take out takes it off again.

A server is in one group at a time. One of a federated network joins too, as long as its network allows yours BorderLink's "call" right.

If you share the network with other players, give your servers a password, or any of them can manage yours. At the server's prompt type passwd --admin and the password; with nothing after it, passwd --admin clears it. The command is on Linux, the BSDs and the UNIX systems, and Frames has none.

## The other tabs

Table: The other tabs

| Tab | What it does |
| --- | --- |
| Jobs | Slurry's queue on the network's supercomputers, the newest job first ([](jsc:slurry)). "Submit job..." sends one; when Slurry does not take it, the dialog stays open and says why. |
| Images | The systems and programs the network's Mirrors hold, its own and federated ones. "Install on a group..." puts one on every machine of a group or a cluster, a few at a time by the card's lanes: a system by network boot, from the Mirror at the cable's speed, a program by its package manager. "Update" writes the Mirror's version over the machines that have it; "Remove" takes a program off. |
| Monitoring | A card for each managed machine: processor, memory, video memory and disk in use, its heat and draw, red when it throttles. |
| Alerts | What needs a look, newest first: heat, disks, refused connections, installs, finished or failed jobs, calls, each with the machine it is about. A managed server's disk is told of when it is 90% full, and again at 98%. "Settle" marks one seen; "Alert me on..." picks what alerts, and hides the rest. |
| Research | With J's Industrial only: the research groups whose experiments a supercomputer simulates, and which one simulates them. |

The groups, Monitoring, Alerts and Jobs work on a Cluster Management Computer with no card. Installing from Images needs a Cluster Interface Card, whose lanes say how many machines are written at once ([](jsc:cluster_installs)), and a Mirror Server on the network ([](jsc:mirror_servers)). A machine that cannot take the install is passed over, and the network's log says why.

## If something goes wrong

> [!PROBLEM] "Not added: no server called ... on the networks reached from here".
> Check the name or address in the list of all machines. A server of another network needs a BorderLink to it, with the "call" right.

> [!PROBLEM] "Not added: that is not the admin password of ...".
> Type the password set with passwd --admin on that server.

> [!PROBLEM] The Images tab says "No Mirror Server on the network".
> The tab lists only what a Mirror holds. Start one and fill it ([](jsc:mirror)), or install from a disc instead ([](jsc:cluster_installs)).

> [!PROBLEM] Monitoring says no machine is managed yet.
> It shows only the servers of your groups. Add some in Inventory.

> [!SEE] jsc:cluster_manager, jsc:slurry, jsc:mirror_servers
