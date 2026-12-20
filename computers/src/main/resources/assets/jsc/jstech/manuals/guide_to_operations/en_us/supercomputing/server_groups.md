---
section: supercomputing
order: 80
icon: jsc:cluster_management_computer
---
# Groups of servers

The Cluster Manager runs any server the network reaches, not only those of a cluster: the ones you add to a group are managed ([](jsc:cluster_manager)).

> [!DEFINE] Admin password
> What a server's admin sets with passwd --admin at its prompt; a Cluster Manager must give it to add the server. A server without one takes anyone's management.

> [!DEFINE] Standalone servers
> The group of servers added by hand without a group's name.

In the Inventory tab, "New group..." makes a group; "Add a server" takes a server by its name or address and its admin password into the group named. A server is in one group at a time. On a federated network, the server's network must allow BorderLink's "call" right.

Table: The other tabs

| Tab | What it does |
| --- | --- |
| Jobs | Slurry's queue on the network's supercomputers ([](jsc:slurry)). |
| Images | The systems and programs the network's Mirrors hold, its own and federated ones. "Install on a group..." puts one on every machine of a group or a cluster, a few at a time by the card's lanes: a system by network boot, from the Mirror at the cable's speed, a program by its package manager. "Update" writes the Mirror's version over the machines that have it; "Remove" takes a program off. |
| Monitoring | A card for each managed machine: processor, memory, video memory and disk in use, its heat and draw, red when it throttles. |
| Alerts | What needs a look, newest first: heat, disks, refused connections, installs, finished jobs, calls. "Settle" marks one seen; "Alert me on..." picks what alerts. |
| Research | With J's Industrial only: its research groups and the supercomputer that simulates their experiments. |

> [!PROBLEM] "Not added: no such server, or its admin password is not that one".
> Check the name or address, and the password set with passwd --admin on that server.

> [!SEE] jsc:cluster_manager, jsc:slurry, jsc:mirror_servers
