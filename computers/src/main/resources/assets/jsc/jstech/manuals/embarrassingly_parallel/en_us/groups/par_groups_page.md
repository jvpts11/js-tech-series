---
section: par_groups_parts
order: 640
---
# Running many servers

Past the third server, walking to each one stops being fun. The Cluster Manager runs any server the network reaches from one desk. It is a program for the Cluster Management Computer alone ([](jsc:cluster_management_computers)), and its Inventory tab is where you begin.

1. Press "New group..." and name the group.
2. Press "Add a server", and give its name or address and its admin password, the one set with passwd --admin at its prompt. A server without a password takes anyone's management, so set one.
3. On a federated network, the server's own network must also give yours BorderLink's "call" right ([](jsc:fed_rights_table)).

The Images tab installs a system or a program from the network's Mirrors on a whole group, a few machines at a time by the card's lanes; a system goes by network boot, no disc in any drive. Monitoring shows each managed machine's processor, memory, video memory, disk, heat and draw, in red when it slows from the heat. Alerts lists what needs a look and what you are alerted on.

> [!PROBLEM] The server is not added.
> No server answers to that name or address, or its admin password is another. Check both at the server's own prompt.

> [!SEE] jsc:server_groups, jsc:cluster_manager, jsc:mirror_servers
